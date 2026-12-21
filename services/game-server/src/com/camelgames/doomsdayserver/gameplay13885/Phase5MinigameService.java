package com.camelgames.doomsdayserver.gameplay13885;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserStageTaskNew;
import com.camelgames.doomsdayserver.bean.newminigame.UserNewMiniGame;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.StageTaskConf;
import com.camelgames.doomsdayserver.configs.TowerConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameTalentConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUser;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.newminigame.UserNewMiniGameService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Phase 5 Service:
 *   Uncharted 2.0 / TLOUS / TLOZ / TLOUSUncharted / TLOZHero / TowerDefence 2.0.
 *
 * Responsibilities:
 *   1. DirectFinishStageTask (810042): directly finish stage task, persist to MySQL
 *      (user_stage_task_new + user_phase5_stage_direct), grant rewards via RewardService,
 *      push updated stageTaskFlag (s_t) and TimeLimitGroupTask (t_i_g_t when tid == 1).
 *   2. RemoveMoveFigureNew (810065) & ViewUser.m_f_n: persist & clear dynamic icon NEW
 *      badges in doomsday_game1.user_phase5_move_figure_new and push updated m_f_n.
 *   3. UnchartedTalent (PaymentType=62) sandbox fulfillment: unlock super talent 3001..3005,
 *      persist in user_phase5_uncharted_talent_pay + user_unrivaled_talent, grant talent points
 *      (67174451) + Gold + high recruits, push u_talent & u_tpoint.
 *   4. Static Conf & GlobalConf & ViewUser alignment for all 6 Phase 5 modules:
 *      - Conf: m_u_o_c / m_u_o_c_1 / m_u_o_c_2 / m_u_o_c_3, g_l_c / g_l_c1,
 *              tda_const, td_t2, td_t2_skin, stage_task_c2..c5
 *      - GlobalConf: t_t_s1, t_h_a, t_h_a1, t_h_h, t_h_h1
 *      - ViewUser: m_f_n, nmmt, ntmt, ngmt, tda_lc
 */
public class Phase5MinigameService {

    public static final Phase5MinigameService instance = new Phase5MinigameService();

    // UnchartedTalent (PaymentType=62) synthetic sandbox GIDs mapped to super talents 3001..3005
    public static final int UNCHARTED_TALENT_PAY_GID_BASE = 62001; // 62001..62005 -> talentId 3001..3005
    public static final int UNCHARTED_TALENT_PAY_GID_MAX = 62005;
    public static final int UNCHARTED_TALENT_SUPER_ID_BASE = 3001;
    public static final int ITEM_UNCHARTED_TALENT_POINT = 67174451; // GlobalType.UnrivaledTalent
    public static final int ITEM_HIGH_RECRUIT = 67240179;
    public static final int ITEM_SPEEDUP_5M = 67240036;
    public static final int TD_ARENA_RANDOM_BOSS_ID = 268501002;

    private final ConcurrentHashMap<Long, Object> userLocks = new ConcurrentHashMap<Long, Object>();

    private Object lockFor(long userId) {
        Object lock = userLocks.get(userId);
        if (lock == null) {
            Object created = new Object();
            Object prev = userLocks.putIfAbsent(userId, created);
            lock = (prev != null) ? prev : created;
        }
        return lock;
    }

    private JdbcTemplate jdbc() {
        return (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
    }

    // =========================================================================
    // 1. DirectFinishStageTask (810042)
    // =========================================================================

    public static class DirectFinishStageResult {
        public int taskId;
        public boolean finished;
        public int groupId;
        public boolean groupFinish;
        public List<Reward> rewards = new ArrayList<Reward>();
        public List<ViewStageTask> tasks = new ArrayList<ViewStageTask>();
    }

    public DirectFinishStageResult directFinishStageTask(UserInfo user, int taskId) {
        int tid = (taskId > 0) ? taskId : 1;
        synchronized (lockFor(user.getId())) {
            DirectFinishStageResult res = new DirectFinishStageResult();
            res.taskId = tid;
            res.finished = true;

            List<Reward> granted = new ArrayList<Reward>();
            int resolvedGroupId = 1;
            boolean matchedStageTask = false;
            boolean alreadyRewarded = isDirectStageTaskRewarded(user.getId(), tid);

            // Step 1: Try matching real UserStageTaskNew in user's current stage task group
            try {
                List<UserStageTaskNew> tasks = UserStageTaskService.instance.findCurrentGroupTask(user.getId());
                if (tasks != null && !tasks.isEmpty()) {
                    UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
                    int tutIdx = (ext != null) ? ext.getTutorialIndex() : 0;
                    Map<Integer, StageTaskConf> confMap = ConfigManager.getInstance().getStageTaskConfMap(tutIdx);

                    for (UserStageTaskNew task : tasks) {
                        resolvedGroupId = task.getGroupId();
                        if (task.getTaskId() == tid) {
                            matchedStageTask = true;
                            StageTaskConf conf = (confMap != null) ? confMap.get(task.getTaskId()) : null;
                            long targetCnt = (conf != null && conf.getTargetCount() > 0) ? conf.getTargetCount() : 1L;
                            if (task.getCurrentValue() < targetCnt) {
                                task.setCurrentValue(targetCnt);
                            }
                            task.setGuide(true);
                            if (!task.isTaskRewards()) {
                                task.setTaskRewards(true);
                                if (conf != null && conf.getTaskRewards() != null && !conf.getTaskRewards().isEmpty()) {
                                    granted.addAll(conf.getTaskRewards());
                                }
                            }
                            UserStageTaskService.instance.updateTask(task);
                            break;
                        }
                    }

                    // Rebuild ViewStageTask list for updated stage task view
                    boolean allComplete = true;
                    for (UserStageTaskNew task : tasks) {
                        StageTaskConf conf = (confMap != null) ? confMap.get(task.getTaskId()) : null;
                        int targetCnt = (conf != null && conf.getTargetCount() > 0) ? conf.getTargetCount() : 1;
                        ViewStageTask view = new ViewStageTask();
                        view.taskId = task.getTaskId();
                        view.current = Math.min(task.getCurrentValue(), targetCnt);
                        view.target = (long) targetCnt;
                        view.status = 0;
                        if (task.isComplete(targetCnt)) {
                            view.status = 1;
                        } else {
                            allComplete = false;
                        }
                        if (task.isTaskRewards()) {
                            view.status = 2;
                            view.current = (long) targetCnt;
                        }
                        if (conf != null) {
                            view.taskRewards = conf.getTaskRewards();
                            view.guide = conf.getGuide();
                            if (task.isComplete(targetCnt) || task.isTaskRewards()
                                    || StringUtil.isNullOrTrimEmpty(conf.getGuide())) {
                                view.guide = null;
                            }
                            view.processType = conf.getRequireType();
                            view.targetGid = conf.getTargetGid();
                            view.targetLevel = conf.getTargetLevel();
                        }
                        res.tasks.add(view);
                        resolvedGroupId = task.getGroupId();
                    }
                    res.groupFinish = allComplete;
                }
            } catch (Exception e) {
                LoggerService.info("[Phase5] DirectFinishStageTask UserStageTaskNew lookup fallback uid={} tid={}: {}",
                        user.getId(), tid, e.getMessage());
            }

            // Step 2: If tid did not match an active UserStageTaskNew (e.g. TLOZ OnClickTitanDead tid=1
            // or a direct task id), grant standard stage completion rewards once & persist.
            if (tid == 1) {
                TimeLimitTaskService.instance.activateTitanTask(user.getId());
            }
            if (!matchedStageTask && !alreadyRewarded) {
                granted.add(new Reward(GlobalType.freeMojo, 100));
                granted.add(new Reward(ITEM_UNCHARTED_TALENT_POINT, 0, 1));
                granted.add(new Reward(ITEM_SPEEDUP_5M, 0, 2));
            }

            if (!granted.isEmpty()) {
                granted = RewardUtil.combine(granted);
                RewardService.getInstance().giveRewards(user, granted);
                res.rewards.addAll(granted);
            }

            // Step 3: Persist direct finish record in user_phase5_stage_direct
            persistDirectStageTask(user.getId(), tid, resolvedGroupId, true);

            // Step 4: Push updated stageTaskFlag (s_t) & TimeLimitGroupTask (t_i_g_t for TLOZ tid=1)
            try {
                UserStageTaskService.instance.tryUpdateStageTaskFlag(user.getId());
            } catch (Exception e) {
                LoggerService.info("[Phase5] tryUpdateStageTaskFlag skipped uid={}: {}", user.getId(), e.getMessage());
            }
            if (tid == 1) {
                try {
                    TimeLimitTaskService.instance.pushUpdateToClient(user.getId());
                } catch (Exception e) {
                    LoggerService.info("[Phase5] TimeLimitTask push skipped uid={}: {}", user.getId(), e.getMessage());
                }
            }

            // Ensure tasks list always contains at least a view entry for the directly finished task
            if (res.tasks.isEmpty()) {
                ViewStageTask fallbackView = new ViewStageTask();
                fallbackView.taskId = tid;
                fallbackView.current = 1L;
                fallbackView.target = 1L;
                fallbackView.status = 2;
                fallbackView.taskRewards = new ArrayList<Reward>(res.rewards);
                res.tasks.add(fallbackView);
                res.groupFinish = true;
            }

            res.groupId = resolvedGroupId;
            LoggerService.info("[Phase5] DirectFinishStageTask(810042) uid={} tid={} group={} matched={} rewards={}",
                    user.getId(), tid, resolvedGroupId, matchedStageTask, res.rewards.size());
            return res;
        }
    }

    private boolean isDirectStageTaskRewarded(long userId, int taskId) {
        try {
            JdbcTemplate tpl = jdbc();
            if (tpl == null) return false;
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = tpl.queryForList(
                    "SELECT rewarded FROM doomsday_game1.user_phase5_stage_direct WHERE user_id = ? AND task_id = ?",
                    new Object[] { userId, taskId });
            if (rows != null && !rows.isEmpty()) {
                Object v = rows.get(0).get("rewarded");
                if (v instanceof Boolean) {
                    return ((Boolean) v).booleanValue();
                }
                if (v instanceof Number) {
                    return ((Number) v).intValue() != 0;
                }
                return v != null && !"0".equals(String.valueOf(v)) && !"false".equalsIgnoreCase(String.valueOf(v));
            }
        } catch (Exception e) {
            LoggerService.info("[Phase5] isDirectStageTaskRewarded query skipped: {}", e.getMessage());
        }
        return false;
    }

    private void persistDirectStageTask(long userId, int taskId, int groupId, boolean rewarded) {
        try {
            JdbcTemplate tpl = jdbc();
            if (tpl == null) return;
            long nowSec = System.currentTimeMillis() / 1000L;
            tpl.update(
                    "INSERT INTO doomsday_game1.user_phase5_stage_direct (user_id, task_id, group_id, rewarded, finished_at) "
                            + "VALUES (?, ?, ?, ?, ?) "
                            + "ON DUPLICATE KEY UPDATE group_id = VALUES(group_id), rewarded = GREATEST(rewarded, VALUES(rewarded)), "
                            + "finished_at = VALUES(finished_at)",
                    new Object[] { userId, taskId, groupId, rewarded ? 1 : 0, nowSec });
        } catch (Exception e) {
            LoggerService.error("[Phase5] persistDirectStageTask failed uid={} tid={}: {}", userId, taskId, e.getMessage());
        }
    }

    // =========================================================================
    // 2. RemoveMoveFigureNew (810065) & ViewUser.m_f_n
    // =========================================================================

    public static class MoveFigureNewResult {
        public List<Integer> remainingGids = new ArrayList<Integer>();
        public List<Integer> removedGids = new ArrayList<Integer>();
    }

    private static List<Integer> parseIntJsonList(String json) {
        List<Integer> out = new ArrayList<Integer>();
        if (json == null || json.trim().isEmpty()) {
            return out;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    Object item = arr.get(i);
                    if (item instanceof Number) {
                        out.add(Integer.valueOf(((Number) item).intValue()));
                    } else if (item != null) {
                        try {
                            out.add(Integer.valueOf(Integer.parseInt(String.valueOf(item))));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    public List<Integer> getMoveFigureNewGids(long userId) {
        try {
            JdbcTemplate tpl = jdbc();
            if (tpl == null) return new ArrayList<Integer>();
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = tpl.queryForList(
                    "SELECT active_gids_json FROM doomsday_game1.user_phase5_move_figure_new WHERE user_id = ?",
                    new Object[] { userId });
            if (rows != null && !rows.isEmpty()) {
                return parseIntJsonList((String) rows.get(0).get("active_gids_json"));
            }
        } catch (Exception e) {
            LoggerService.info("[Phase5] getMoveFigureNewGids fallback uid={}: {}", userId, e.getMessage());
        }
        return new ArrayList<Integer>();
    }

    public void addMoveFigureNewGid(long userId, int gid) {
        if (gid <= 0) return;
        synchronized (lockFor(userId)) {
            List<Integer> active = getMoveFigureNewGids(userId);
            List<Integer> removed = getRemovedMoveFigureGids(userId);
            if (!active.contains(Integer.valueOf(gid))) {
                active.add(Integer.valueOf(gid));
                saveMoveFigureState(userId, active, removed);
            }
            try {
                CommonResponse resp = CommonResponse.get(userId);
                if (resp != null) {
                    resp.getMessage().getUpdate().moveFigureNewGids = new ArrayList<Integer>(active);
                }
            } catch (Exception ignored) {
            }
        }
    }

    private List<Integer> getRemovedMoveFigureGids(long userId) {
        try {
            JdbcTemplate tpl = jdbc();
            if (tpl == null) return new ArrayList<Integer>();
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = tpl.queryForList(
                    "SELECT removed_gids_json FROM doomsday_game1.user_phase5_move_figure_new WHERE user_id = ?",
                    new Object[] { userId });
            if (rows != null && !rows.isEmpty()) {
                return parseIntJsonList((String) rows.get(0).get("removed_gids_json"));
            }
        } catch (Exception ignored) {
        }
        return new ArrayList<Integer>();
    }

    private void saveMoveFigureState(long userId, List<Integer> activeGids, List<Integer> removedGids) {
        try {
            JdbcTemplate tpl = jdbc();
            if (tpl == null) return;
            String activeJson = JSON.toJSONString(activeGids != null ? activeGids : Collections.emptyList());
            String removedJson = JSON.toJSONString(removedGids != null ? removedGids : Collections.emptyList());
            tpl.update(
                    "INSERT INTO doomsday_game1.user_phase5_move_figure_new (user_id, active_gids_json, removed_gids_json) "
                            + "VALUES (?, ?, ?) "
                            + "ON DUPLICATE KEY UPDATE active_gids_json = VALUES(active_gids_json), "
                            + "removed_gids_json = VALUES(removed_gids_json)",
                    new Object[] { userId, activeJson, removedJson });
        } catch (Exception e) {
            LoggerService.error("[Phase5] saveMoveFigureState failed uid={}: {}", userId, e.getMessage());
        }
    }

    public MoveFigureNewResult removeMoveFigureNew(UserInfo user, List<Integer> reqGids) {
        synchronized (lockFor(user.getId())) {
            List<Integer> active = getMoveFigureNewGids(user.getId());
            List<Integer> historyRemoved = getRemovedMoveFigureGids(user.getId());
            Set<Integer> historySet = new LinkedHashSet<Integer>(historyRemoved);
            List<Integer> removedNow = new ArrayList<Integer>();

            if (reqGids == null || reqGids.isEmpty()) {
                removedNow.addAll(active);
                historySet.addAll(active);
                active.clear();
            } else {
                Set<Integer> removeTargets = new LinkedHashSet<Integer>();
                for (Integer g : reqGids) {
                    if (g != null && g.intValue() > 0) {
                        removeTargets.add(g);
                    }
                }
                List<Integer> kept = new ArrayList<Integer>();
                for (Integer existing : active) {
                    if (removeTargets.contains(existing)) {
                        removedNow.add(existing);
                    } else {
                        kept.add(existing);
                    }
                }
                for (Integer target : removeTargets) {
                    historySet.add(target);
                    if (!removedNow.contains(target)) {
                        removedNow.add(target);
                    }
                }
                active = kept;
            }

            saveMoveFigureState(user.getId(), active, new ArrayList<Integer>(historySet));

            try {
                CommonResponse.getUpdate(user.getId()).moveFigureNewGids = new ArrayList<Integer>(active);
            } catch (Exception ignored) {
            }

            MoveFigureNewResult res = new MoveFigureNewResult();
            res.remainingGids = active;
            res.removedGids = removedNow;
            LoggerService.info("[Phase5] RemoveMoveFigureNew(810065) uid={} removed={} remaining={}",
                    user.getId(), removedNow, active);
            return res;
        }
    }

    // =========================================================================
    // 3. UnchartedTalent (PaymentType=62) Sandbox Payment Fulfillment
    // =========================================================================

    public static boolean isUnchartedTalentPayGid(int gid) {
        return gid == 62
                || (gid >= UNCHARTED_TALENT_PAY_GID_BASE && gid <= UNCHARTED_TALENT_PAY_GID_MAX)
                || (gid >= 134227221 && gid <= 134227285);
    }

    public static float getUnchartedTalentPayPrice(int gid) {
        int tier = resolveTalentTier(gid);
        if (tier == 1) return 2.99f;
        if (tier == 2) return 4.99f;
        if (tier == 3) return 9.99f;
        if (tier == 4) return 14.99f;
        return 19.99f;
    }

    private static int resolveTalentTier(int gid) {
        if (gid >= UNCHARTED_TALENT_PAY_GID_BASE && gid <= UNCHARTED_TALENT_PAY_GID_MAX) {
            return (gid - UNCHARTED_TALENT_PAY_GID_BASE) + 1;
        }
        if (gid >= 134227221 && gid <= 134227285) {
            return ((gid - 134227221) % 5) + 1;
        }
        return 1;
    }

    public static int resolveSuperTalentId(int rawIdOrGid) {
        if (rawIdOrGid >= 3001 && rawIdOrGid <= 3005) {
            return rawIdOrGid;
        }
        if (rawIdOrGid >= 2001 && rawIdOrGid <= 2005) {
            UnrivaledGameTalentConf direct = ConfigManager.getInstance().getUnrivaledGameTalentConf(rawIdOrGid);
            if (direct != null) {
                return rawIdOrGid;
            }
            UnrivaledGameTalentConf shifted = ConfigManager.getInstance().getUnrivaledGameTalentConf(rawIdOrGid + 1000);
            if (shifted != null) {
                return rawIdOrGid + 1000;
            }
            return rawIdOrGid + 1000;
        }
        int tier = resolveTalentTier(rawIdOrGid);
        return UNCHARTED_TALENT_SUPER_ID_BASE + (tier - 1);
    }

    public List<Reward> onUnchartedTalentPurchased(UserInfo user, int gid, String orderId) {
        synchronized (lockFor(user.getId())) {
            int tier = resolveTalentTier(gid);
            int talentId = resolveSuperTalentId(gid);

            // 1. Unlock super talent in UserNewMiniGameService (idempotent & safe)
            try {
                UserNewMiniGameService.instance.paySuccessSafe(user.getId(), talentId);
            } catch (Exception e) {
                LoggerService.info("[Phase5] UnchartedTalent unlock note uid={} talentId={}: {}",
                        user.getId(), talentId, e.getMessage());
            }

            // 2. Persist purchase audit in user_phase5_uncharted_talent_pay
            try {
                JdbcTemplate tpl = jdbc();
                if (tpl != null) {
                    tpl.update(
                            "INSERT INTO doomsday_game1.user_phase5_uncharted_talent_pay "
                                    + "(user_id, talent_id, pay_gid, purchase_count, last_order_id) "
                                    + "VALUES (?, ?, ?, 1, ?) "
                                    + "ON DUPLICATE KEY UPDATE pay_gid = VALUES(pay_gid), "
                                    + "purchase_count = purchase_count + 1, last_order_id = VALUES(last_order_id)",
                            new Object[] { user.getId(), talentId, gid, orderId != null ? orderId : "" });
                }
            } catch (Exception e) {
                LoggerService.error("[Phase5] persist UnchartedTalent pay failed uid={} talentId={}: {}",
                        user.getId(), talentId, e.getMessage());
            }

            // 3. Grant talent bundle items + Gold via RewardService
            int goldAmount;
            int talentPoints;
            int highRecruits;
            if (tier == 1) { goldAmount = 300; talentPoints = 5; highRecruits = 2; }
            else if (tier == 2) { goldAmount = 600; talentPoints = 10; highRecruits = 4; }
            else if (tier == 3) { goldAmount = 1200; talentPoints = 20; highRecruits = 8; }
            else if (tier == 4) { goldAmount = 2000; talentPoints = 30; highRecruits = 12; }
            else { goldAmount = 3000; talentPoints = 50; highRecruits = 20; }

            List<Reward> rewards = new ArrayList<Reward>();
            rewards.add(new Reward(GlobalType.freeMojo, goldAmount));
            rewards.add(new Reward(ITEM_UNCHARTED_TALENT_POINT, 0, talentPoints));
            rewards.add(new Reward(ITEM_HIGH_RECRUIT, 0, highRecruits));
            RewardService.getInstance().giveRewards(user, rewards);

            // 4. Push updated u_talent & u_tpoint to CommonResponse
            try {
                CommonResponse.getUpdate(user.getId()).unrivaledTalents =
                        UserNewMiniGameService.instance.getUnrivaledTalent(user.getId());
                CommonResponse.getUpdate(user.getId()).unrivaledPoint =
                        UserNewMiniGameService.instance.getTalentPoint(user.getId());
            } catch (Exception ignored) {
            }

            LoggerService.info("[Phase5] UnchartedTalent(62) fulfilled uid={} gid={} talentId={} gold={} pts={}",
                    user.getId(), gid, talentId, goldAmount, talentPoints);
            return rewards;
        }
    }

    // =========================================================================
    // 4. ViewUser Login Population & Live Progress Helpers
    // =========================================================================

    public int computeNewMiniGameMaxTask(long userId) {
        try {
            UserNewMiniGame u = UserNewMiniGameService.instance.getUserNewMineGame(userId);
            if (u != null && u.getPassedTask() != null && !u.getPassedTask().isEmpty()) {
                int max = -1;
                for (Integer lv : u.getPassedTask()) {
                    if (lv != null && lv.intValue() > max) {
                        max = lv.intValue();
                    }
                }
                return max;
            }
        } catch (Exception ignored) {
        }
        return -1;
    }

    public int computeHighestBitStage(int mask) {
        if (mask <= 0) return -1;
        int max = -1;
        // Stage3GameplayService sets bit 0 for opening level -1 (ntmt = 0)
        // and bit S (1 << S) for main/glevel stage S (1..30).
        for (int bit = 0; bit <= 30; bit++) {
            if ((mask & (1 << bit)) != 0) {
                max = bit;
            }
        }
        return max;
    }

    public int[] queryTlousMaxTasks(long userId) {
        int[] res = new int[] { -1, -1 }; // [ntmt, ngmt]
        try {
            JdbcTemplate tpl = jdbc();
            if (tpl == null) return res;
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = tpl.queryForList(
                    "SELECT main_max_stage, main_passed_mask, glevel_passed_mask FROM doomsday_game1.user_tlous WHERE user_id = ?",
                    new Object[] { userId });
            if (rows != null && !rows.isEmpty()) {
                Map<String, Object> r = rows.get(0);
                int mainMax = r.get("main_max_stage") != null ? ((Number) r.get("main_max_stage")).intValue() : 0;
                int mainMask = r.get("main_passed_mask") != null ? ((Number) r.get("main_passed_mask")).intValue() : 0;
                int gMask = r.get("glevel_passed_mask") != null ? ((Number) r.get("glevel_passed_mask")).intValue() : 0;
                int fromMask = computeHighestBitStage(mainMask);
                res[0] = Math.max(mainMax > 0 ? mainMax : -1, fromMask);
                res[1] = computeHighestBitStage(gMask);
            }
        } catch (Exception ignored) {
        }
        return res;
    }

    public int queryTdArenaLeftChallenges(long userId) {
        try {
            JdbcTemplate tpl = jdbc();
            if (tpl == null) return Batch5GameplayBService.TD_ARENA_DAILY_CHALLENGES;
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = tpl.queryForList(
                    "SELECT left_challenges FROM doomsday_game1.user_td_arena WHERE user_id = ? ORDER BY updated_at DESC LIMIT 1",
                    new Object[] { userId });
            if (rows != null && !rows.isEmpty() && rows.get(0).get("left_challenges") != null) {
                return Math.max(0, ((Number) rows.get(0).get("left_challenges")).intValue());
            }
        } catch (Exception ignored) {
        }
        return Batch5GameplayBService.TD_ARENA_DAILY_CHALLENGES;
    }

    public void populateLoginViewUser(UserInfo user, ViewUser view) {
        if (user == null || view == null) return;
        long uid = user.getId();
        view.moveFigureNewGids = getMoveFigureNewGids(uid);
        view.newMiniGameMaxTask = Integer.valueOf(computeNewMiniGameMaxTask(uid));
        int[] tlousMax = queryTlousMaxTasks(uid);
        view.newTLOUSMaxTask = Integer.valueOf(tlousMax[0]);
        view.newTLOUSUnchartedMaxTask = Integer.valueOf(tlousMax[1]);
        view.towerDefenseArenaLeftCount = Integer.valueOf(queryTdArenaLeftChallenges(uid));
    }

    // =========================================================================
    // 5. Phase 5 Static Configurations (Conf & GlobalConf)
    // =========================================================================

    private static RPCPhase5.ConfTLOUSUIOpen makeUiOpen(int id, int area, String icon, String show, int type, Integer... data) {
        RPCPhase5.ConfTLOUSUIOpen c = new RPCPhase5.ConfTLOUSUIOpen();
        c.id = Integer.valueOf(id);
        c.area = Integer.valueOf(area);
        c.icon = icon;
        c.show = show;
        c.type = Integer.valueOf(type);
        c.data = new ArrayList<Integer>(Arrays.asList(data));
        return c;
    }

    private final ConcurrentHashMap<String, List<RPCPhase5.ConfTLOUSUIOpen>> uiOpenConfCache =
            new ConcurrentHashMap<String, List<RPCPhase5.ConfTLOUSUIOpen>>();
    private final ConcurrentHashMap<String, List<RPCPhase5.ConfGLevel>> gLevelConfCache =
            new ConcurrentHashMap<String, List<RPCPhase5.ConfGLevel>>();

    public void clearStaticConfCaches() {
        uiOpenConfCache.clear();
        gLevelConfCache.clear();
    }

    private static java.io.File resolveOfficial13885File(String fileName) {
        String loaderPath = com.camelgames.doomsdayserver.configs.XMLConfigLoader.path;
        if (loaderPath != null && !loaderPath.isEmpty()) {
            String base = (loaderPath.endsWith("/") || loaderPath.endsWith(java.io.File.separator))
                    ? loaderPath : (loaderPath + java.io.File.separator);
            java.io.File f1 = new java.io.File(base + "official_13885" + java.io.File.separator + fileName);
            if (f1.exists()) {
                return f1;
            }
            java.io.File f2 = new java.io.File(base + fileName);
            if (f2.exists()) {
                return f2;
            }
        }
        java.io.File f3 = new java.io.File("conf/official_13885/" + fileName);
        if (f3.exists()) {
            return f3;
        }
        return new java.io.File("conf/" + fileName);
    }

    /**
     * Load verbatim official AOZ 1.3.885 m_u_o_c / m_u_o_c_1 / m_u_o_c_2 / m_u_o_c_3 JSON
     * (parsed by configs/tlousuiopenconfigs.txt & ui/mainui_tlous_open.txt).
     */
    public List<RPCPhase5.ConfTLOUSUIOpen> getTlousUIOpenConfs(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            fileName = "m_u_o_c.json";
        }
        List<RPCPhase5.ConfTLOUSUIOpen> cached = uiOpenConfCache.get(fileName);
        if (cached != null) {
            return cached;
        }
        List<RPCPhase5.ConfTLOUSUIOpen> list = new ArrayList<RPCPhase5.ConfTLOUSUIOpen>();
        try {
            java.io.File f = resolveOfficial13885File(fileName);
            if (f.exists()) {
                String raw = new String(java.nio.file.Files.readAllBytes(f.toPath()), java.nio.charset.StandardCharsets.UTF_8);
                JSONArray arr = JSON.parseArray(raw);
                if (arr != null) {
                    for (int i = 0; i < arr.size(); i++) {
                        com.alibaba.fastjson.JSONObject o = arr.getJSONObject(i);
                        if (o == null) continue;
                        RPCPhase5.ConfTLOUSUIOpen c = new RPCPhase5.ConfTLOUSUIOpen();
                        c.id = Integer.valueOf(o.getIntValue("id"));
                        c.area = Integer.valueOf(o.getIntValue("ar"));
                        c.icon = o.getString("ic");
                        c.show = o.getString("s") != null ? o.getString("s") : "";
                        c.type = Integer.valueOf(o.getIntValue("ty"));
                        List<Integer> da = new ArrayList<Integer>();
                        JSONArray daArr = o.getJSONArray("da");
                        if (daArr != null) {
                            for (int j = 0; j < daArr.size(); j++) {
                                da.add(Integer.valueOf(daArr.getIntValue(j)));
                            }
                        }
                        c.data = da;
                        list.add(c);
                    }
                }
                LoggerService.info("[Phase5] Loaded official {} entries={}", fileName, list.size());
            } else {
                LoggerService.info("[Phase5] Missing official UI open config file: {}", fileName);
            }
        } catch (Exception e) {
            LoggerService.error("[Phase5] Failed to load official " + fileName, e);
        }
        List<RPCPhase5.ConfTLOUSUIOpen> ro = Collections.unmodifiableList(list);
        uiOpenConfCache.put(fileName, ro);
        return ro;
    }

    public List<RPCPhase5.ConfTLOUSUIOpen> getTlousUIOpenConfs() {
        return getTlousUIOpenConfs("m_u_o_c.json");
    }

    private static RPCPhase5.ConfGLevel makeGLevel(int id, int group, int levelType, int modeType, int typeLevel,
            int requireCastleLv, int preLevel, List<Reward> rewards) {
        RPCPhase5.ConfGLevel g = new RPCPhase5.ConfGLevel();
        g.id = Integer.valueOf(id);
        g.group = Integer.valueOf(group);
        g.levelType = Integer.valueOf(levelType);
        g.type = Integer.valueOf(modeType);
        g.typeLevel = Integer.valueOf(typeLevel);
        g.reward = new ArrayList<Reward>(rewards);
        List<Integer> ul = new ArrayList<Integer>();
        if (preLevel > 0) {
            ul.add(Integer.valueOf(0)); // EnterLevel
            ul.add(Integer.valueOf(preLevel));
        }
        ul.add(Integer.valueOf(1)); // CityLevel
        ul.add(Integer.valueOf(requireCastleLv));
        g.unlockData = ul;
        return g;
    }

    /**
     * TLOUSUncharted mixed mode levels (g_l_c / g_l_c1): loads verbatim official 1.3.885 JSON
     * (47 entries: id=-1 and 1..46) from conf/official_13885/{g_l_c,g_l_c1}.json with fallback.
     */
    public List<RPCPhase5.ConfGLevel> getTlousUnchartedLevelConfs(boolean isBlockMode) {
        String fileName = isBlockMode ? "g_l_c1.json" : "g_l_c.json";
        List<RPCPhase5.ConfGLevel> cached = gLevelConfCache.get(fileName);
        if (cached != null) {
            return cached;
        }
        List<RPCPhase5.ConfGLevel> loaded = loadOfficialGLevelJson(fileName);
        if (!loaded.isEmpty()) {
            List<RPCPhase5.ConfGLevel> ro = Collections.unmodifiableList(loaded);
            gLevelConfCache.put(fileName, ro);
            return ro;
        }
        List<RPCPhase5.ConfGLevel> list = new ArrayList<RPCPhase5.ConfGLevel>();
        int count = 34;
        for (int i = 1; i <= count; i++) {
            int group = (i <= 6) ? 1 : (i <= 12 ? 2 : (i <= 22 ? 3 : 4));
            int levelType = (i % 4 == 0 || i == 6 || i == 12 || i == 34) ? 1 : 0;
            int modeType = (i % 2 == 1) ? 0 : 1; // 0: TLOUS barrel, 1: Uncharted mowing
            int castleLv = (i <= 7) ? 1 : Math.min(13, 1 + (i - 6) / 2);
            int preLv = (i > 1) ? (i - 1) : 0;
            int resCount = 10000 + i * 1000;
            List<Reward> rw = new ArrayList<Reward>();
            if (i == 3 && isBlockMode) {
                rw.add(new Reward(218103832, 0, 1)); // BigDog hero
            }
            rw.add(new Reward(67174409, 0, resCount)); // food
            rw.add(new Reward(67174403, 0, resCount)); // oil
            if (levelType == 1) {
                rw.add(new Reward(ITEM_SPEEDUP_5M, 0, 2));
            }
            list.add(makeGLevel(i, group, levelType, modeType, i, castleLv, preLv, rw));
        }
        return list;
    }

    private static List<RPCPhase5.ConfGLevel> loadOfficialGLevelJson(String fileName) {
        List<RPCPhase5.ConfGLevel> list = new ArrayList<RPCPhase5.ConfGLevel>();
        try {
            java.io.File f = resolveOfficial13885File(fileName);
            if (!f.exists()) {
                LoggerService.info("[Phase5] Missing official g_l_c config file: {}", fileName);
                return list;
            }
            String raw = new String(java.nio.file.Files.readAllBytes(f.toPath()), java.nio.charset.StandardCharsets.UTF_8);
            JSONArray arr = JSON.parseArray(raw);
            if (arr == null) {
                return list;
            }
            for (int i = 0; i < arr.size(); i++) {
                com.alibaba.fastjson.JSONObject o = arr.getJSONObject(i);
                if (o == null) continue;
                RPCPhase5.ConfGLevel g = new RPCPhase5.ConfGLevel();
                g.id = Integer.valueOf(o.getIntValue("id"));
                g.group = Integer.valueOf(o.getIntValue("grp"));
                g.levelType = Integer.valueOf(o.getIntValue("l_t"));
                g.type = Integer.valueOf(o.getIntValue("ty"));
                g.typeLevel = Integer.valueOf(o.getIntValue("t_l"));
                List<Reward> reList = new ArrayList<Reward>();
                JSONArray reArr = o.getJSONArray("re");
                if (reArr != null) {
                    for (int j = 0; j < reArr.size(); j++) {
                        com.alibaba.fastjson.JSONObject ro = reArr.getJSONObject(j);
                        if (ro == null) continue;
                        reList.add(new Reward(ro.getIntValue("t"), ro.getIntValue("l"), ro.getIntValue("c")));
                    }
                }
                g.reward = reList;
                List<Integer> ulList = new ArrayList<Integer>();
                JSONArray ulArr = o.getJSONArray("ul");
                if (ulArr != null) {
                    for (int j = 0; j < ulArr.size(); j++) {
                        ulList.add(Integer.valueOf(ulArr.getIntValue(j)));
                    }
                }
                g.unlockData = ulList;
                list.add(g);
            }
            LoggerService.info("[Phase5] Loaded official {} entries={}", fileName, list.size());
        } catch (Exception e) {
            LoggerService.error("[Phase5] Failed to load official " + fileName, e);
        }
        return list;
    }

    /**
     * TowerDefence Arena extra constants (tda_const).
     */
    public RPCPhase5.ConfTDArenaConst getTdArenaConst() {
        RPCPhase5.ConfTDArenaConst c = new RPCPhase5.ConfTDArenaConst();
        c.randomBossId = Integer.valueOf(TD_ARENA_RANDOM_BOSS_ID);
        return c;
    }

    /**
     * TowerDefence 2.0 Skin Tower Mapping (td_t2_skin).
     * Matches official TowerDefence/TDGlobal.txt TowerType2SkinGid verbatim.
     */
    public List<RPCPhase5.ConfTDTowerSkinMap> getTdTower2SkinMap() {
        List<RPCPhase5.ConfTDTowerSkinMap> list = new ArrayList<RPCPhase5.ConfTDTowerSkinMap>();
        int[][] pairs = new int[][] {
                { 1, 67829806 }, // Gun
                { 2, 67829807 }, // Rocket
                { 3, 67829808 }, // Tesla
                { 4, 67829809 }  // Laser
        };
        for (int[] p : pairs) {
            RPCPhase5.ConfTDTowerSkinMap m = new RPCPhase5.ConfTDTowerSkinMap();
            m.towerType = Integer.valueOf(p[0]);
            m.skinGid = Integer.valueOf(p[1]);
            list.add(m);
        }
        return list;
    }

    /**
     * TowerDefence 2.0 Skin-enhanced tower configs (td_t2), derived from base td_t with +25% damage boost.
     */
    public List<TowerConf> buildTdTower2Confs(List<TowerConf> baseTowers) {
        List<TowerConf> out = new ArrayList<TowerConf>();
        if (baseTowers == null || baseTowers.isEmpty()) {
            return out;
        }
        for (TowerConf src : baseTowers) {
            if (src == null) continue;
            out.add(TowerConf.createSkinVariant(src, 1.25f));
        }
        return out;
    }

    // Official 1.3.885 global.json TLOZ/TLOUS combat formula parameters
    public List<Integer> getDefaultTlozTitanSkill1Param() {
        return Arrays.asList(Integer.valueOf(1), Integer.valueOf(1000), Integer.valueOf(100), Integer.valueOf(10));
    }

    public List<Float> getDefaultTlozHeroAttackPurple() {
        return Arrays.asList(Float.valueOf(2.0f), Float.valueOf(0.05f));
    }

    public List<Float> getDefaultTlozHeroAttackGold() {
        return Arrays.asList(Float.valueOf(5.0f), Float.valueOf(0.10f));
    }

    public List<Float> getDefaultTlozHeroHpPurple() {
        return Arrays.asList(Float.valueOf(10.0f), Float.valueOf(0.10f));
    }

    public List<Float> getDefaultTlozHeroHpGold() {
        return Arrays.asList(Float.valueOf(20.0f), Float.valueOf(0.20f));
    }
}
