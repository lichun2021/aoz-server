package com.camelgames.doomsdayserver.supercycle.schedules;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogSource;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf.SuperCycleTaskConf;
import com.camelgames.doomsdayserver.bean.mail.ActivityMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.OpeningSettlementLedger;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.activity.common.SuperCycleActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.supercycle.SuperCycleDbToolManager;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleGroup;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleReward;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.doomsdayserver.supercycle.SuperCycleTicketService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleUuidManager;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarAlli;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarRealm;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarUser;
import com.camelgames.doomsdayserver.supercycle.bean.gamedb.SuperCycleBatchOperation;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

public class SuperCycleBatchOperationEvent extends ScheduleEvent {

    private static final AtomicLong AutoIdx = new AtomicLong(1);
    private static final int STAGE_BATCH_LIMIT = 100;
    private static final int MAX_RANK_DRAIN_ROUNDS = 50;

    private List<Long> activeUserIds = Lists.newArrayList();

    private long lastGetActiveUserTime = 0;
    public synchronized List<Long> getActiveUserIds() {
        if (this.activeUserIds.isEmpty() || lastGetActiveUserTime + 30 * Time.Minute < Time.nowLong()) {
            activeUserIds = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
            LoggerService.debug("SuperCycleBatchOperationEvent, get active user!count={}", activeUserIds.size());
            lastGetActiveUserTime = Time.nowLong();
        }
        return this.activeUserIds;
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        // 由于从dbTool的update会覆盖原有数据,所以修改SuperCycleWarRealm,SuperCycleWarAlli,SuperCycleWarUser的操作都采取单线程的方式修改
        if (AutoIdx.incrementAndGet() % 600 == 0) {
            syncRankRewardMail();// 十分钟执行一次,实时性要求不高
        } else {
            syncStageMail(); // 每秒钟执行一次,实时性要求较高
        }
    }

    private static boolean isWarStarted(SuperCycleWar war, long now) {
        if (war == null || war.getWeekStartTime() <= 0 || war.getWeekStartTime() > now) {
            return false;
        }
        long earliestStageStart = Long.MAX_VALUE;
        long[] starts = new long[] {
                war.getPowerStartTime(), war.getRecruitStartTime(), war.getFarmStartTime(),
                war.getNpcStartTime(), war.getKillStartTime(), war.getCarnival1StartTime()
        };
        for (long st : starts) {
            if (st > 0 && st < earliestStageStart) {
                earliestStageStart = st;
            }
        }
        return earliestStageStart == Long.MAX_VALUE || earliestStageStart <= now;
    }

    private boolean applyAndConsumeStageBatch(SuperCycleWar war, SuperCycleActivityConf conf,
            JdbcDBTool gameDBbTool, List<SuperCycleBatchOperation> batchList) {
        for (SuperCycleBatchOperation op : batchList) {
            if (op.getWarId() != war.getId()) {
                throw new IllegalStateException("Cycle batch changed");
            }
        }

        Map<Long, WorldUser> localUsers = Maps.newHashMap();
        Map<Long, Map<SuperCycleType, SuperCycleTaskConf>> localUserTaskConfs = Maps.newHashMap();
        for (SuperCycleBatchOperation oper : batchList) {
            long uid = oper.getUserId();
            if (!localUserTaskConfs.containsKey(uid)) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(uid);
                if (wu != null && wu.isLocalUser()) {
                    localUsers.put(uid, wu);
                    Map<SuperCycleType, SuperCycleTaskConf> typeConfs = Maps.newHashMap();
                    for (SuperCycleType st : SuperCycleDbToolManager.STAGE_BOX_TYPES) {
                        SuperCycleTaskConf tc = conf.getTaskConf(war, st, uid);
                        if (tc != null) {
                            typeConfs.put(st, tc);
                        }
                    }
                    localUserTaskConfs.put(uid, typeConfs);
                } else {
                    localUserTaskConfs.put(uid, Collections.<SuperCycleType, SuperCycleTaskConf>emptyMap());
                }
            }
            LoggerService.debug("super_cycle_batch_event warId={},oper={},user={},war={},alli={},server={},lvl={},0={}+{}+{}+{}+{}+{}", oper.getWarId(),
                    oper.getUuidStr(), oper.getUserId(), oper.getWarId(), oper.getAllianceId(), oper.getServerId(), oper.getCityLvl(), oper.getPowerScore(),
                    oper.getRecruitScore(), oper.getKillScore(), oper.getFarmScore(), oper.getNpcScore(), oper.getCarnival1Score());
        }

        // 先在独立跨服库事务内原子且幂等地写入批次台账、三类积分与箱位；跨服确认前绝不删除游戏库批次或发信。
        SuperCycleDbToolManager.StageBatchApplyResult applied = SuperCycleDbToolManager.instance.applyStageBatch(
                war.getId(), ConstantConfig.server_id, batchList, localUserTaskConfs);
        if (applied == null) {
            LoggerService.error("Missing realm, review warId={}", war.getId());
            return false;
        }

        // 跨服库已确认入账，在游戏库同一事务内完成本地宝箱发信（含防重账本）、时空门票、UUID 登记与批次消费删除。
        if (!applied.realmSpaceWarTicket) {
            checkSpaceWarTicket(war);
        }
        deliverStageBoxMails(war, conf, applied.userUnlockedMasks, localUsers, localUserTaskConfs);
        SuperCycleUuidManager.instance.checkDuplicate(batchList);

        // 删除游戏服每条积分记录
        List<Long> deleteIds = Lists.newArrayList();
        for (SuperCycleBatchOperation b : batchList) {
            deleteIds.add(b.getId());
        }
        int removed = gameDBbTool.getJdbcTemplate().update("DELETE FROM " + SuperCycleBatchOperation.EntryTableName
                + " WHERE war_id=? AND id IN (" + GameUtility.convertListToString(deleteIds) + ")", new Object[] { war.getId() });
        if (removed != batchList.size()) {
            throw new IllegalStateException("Cycle batch changed");
        }
        return true;
    }

    /**
     * 单线程同步玩家,联盟,王国积分数据,同时检查阶段任务是否完成
     */
    public void syncStageMail() {
        JdbcDBTool gameDBbTool = GameStorageManager.getInstance().getDbTool();
        List<Long> pendingWarIds = gameDBbTool.getJdbcTemplate().queryForList(
                "select distinct war_id from " + SuperCycleBatchOperation.EntryTableName + " order by war_id asc",
                Long.class);
        if (pendingWarIds.isEmpty()) {
            return;
        }
        long now = Time.nowLong();
        Map<Long, SuperCycleWar> serverWars = SuperCycleService.instance.resolveServerWars(pendingWarIds);
        for (Long warId : pendingWarIds) {
            SuperCycleWar war = serverWars.get(warId);
            if (war == null || !war.getRealmMap().containsKey(ConstantConfig.server_id) || !isWarStarted(war, now)) {
                continue;
            }
            SuperCycleActivityConf conf = war.periodConfig();
            if (conf == null || !conf.hasValidStageRewards()) {
                continue;
            }
            List<SuperCycleBatchOperation> batchList = gameDBbTool.queryList(
                    "select * from " + SuperCycleBatchOperation.EntryTableName + " WHERE war_id=? ORDER BY id LIMIT " + STAGE_BATCH_LIMIT + " FOR UPDATE",
                    SuperCycleBatchOperation.class, new Object[] { war.getId() });
            if (batchList.isEmpty()) {
                continue;
            }
            applyAndConsumeStageBatch(war, conf, gameDBbTool, batchList);
        }
    }

    private static long getTaskTarget(SuperCycleTaskConf conf, int tier) {
        switch (tier) {
        case 1: return conf.getTarget1();
        case 2: return conf.getTarget2();
        case 3: return conf.getTarget3();
        case 4: return conf.getTarget4();
        case 5: return conf.getTarget5();
        default: return 0;
        }
    }

    private static List<Reward> getTaskReward(SuperCycleTaskConf conf, int tier) {
        switch (tier) {
        case 1: return conf.getReward1();
        case 2: return conf.getReward2();
        case 3: return conf.getReward3();
        case 4: return conf.getReward4();
        case 5: return conf.getReward5();
        default: return Collections.emptyList();
        }
    }

    /**
     * 按跨服持久凭据还原的箱位掩码发阶段奖励（在跨服确认入账后于本地事务内投递并由 OpeningSettlementLedger 防重）
     */
    private void deliverStageBoxMails(SuperCycleWar war, SuperCycleActivityConf conf,
            Map<Long, Integer> userUnlockedMasks, Map<Long, WorldUser> localUsers,
            Map<Long, Map<SuperCycleType, SuperCycleTaskConf>> localUserTaskConfs) {
        if (conf == null || userUnlockedMasks == null || userUnlockedMasks.isEmpty()) {
            return;
        }
        for (Map.Entry<Long, Integer> entry : userUnlockedMasks.entrySet()) {
            long userId = entry.getKey();
            int mask = entry.getValue();
            if (mask == 0) {
                continue;
            }
            WorldUser user = localUsers.get(userId);
            if (user == null || !user.isLocalUser()) {
                continue;
            }
            Map<SuperCycleType, SuperCycleTaskConf> typeConfs = localUserTaskConfs.get(userId);
            if (typeConfs == null || typeConfs.isEmpty()) {
                continue;
            }
            for (int typeIdx = 0; typeIdx < SuperCycleDbToolManager.STAGE_BOX_TYPES.length; typeIdx++) {
                SuperCycleType type = SuperCycleDbToolManager.STAGE_BOX_TYPES[typeIdx];
                SuperCycleTaskConf taskConf = typeConfs.get(type);
                if (taskConf == null || !taskConf.hasValidRewards()) {
                    continue;
                }
                for (int tier = 1; tier <= 5; tier++) {
                    if ((mask & SuperCycleDbToolManager.stageBoxBit(typeIdx, tier)) == 0) {
                        continue;
                    }
                    long target = getTaskTarget(taskConf, tier);
                    List<Reward> rewards = getTaskReward(taskConf, tier);
                    if (target > 0 && rewards != null && !rewards.isEmpty()) {
                        sendStageRewardMail(war, conf, user, type, tier, target, rewards);
                        LoggerService.debug("super_cycle_batch_event warId={} user={} {}#{} target={} rewards={}", war.getId(), userId, type.name(), tier, target,
                                RewardUtil.convertListToStr(rewards));
                    }
                }
            }
        }
    }

    private void sendStageRewardMail(SuperCycleWar war, SuperCycleActivityConf conf, WorldUser user, SuperCycleType type, int boxTier, long target, List<Reward> rewards) {
        if (!OpeningSettlementLedger.claimDelivery(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), user.getId(), "stage_box_" + type.id(), boxTier)) {
            return;
        }
        SuperCycleGroup groupType = SuperCycleGroup.getGroup(war);
        String title = conf.getStageTitle(groupType, type, user.getLanguage());
        String content = conf.getStageRewardMailContent(groupType, type, user.getLanguage(), target);

        ActivityMail mail = new ActivityMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        mail.setValue1(type.id());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        mail.setValue2((int) target);
        MailService.instance.createRewardMail(mail);
        
        int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
        if(rewardPopularity > 0) {
        	PopularityService.instance.log(user.getId(), user.getAllianceId(), PopularityLogType.user, PopularityLogSource.superCycle, rewardPopularity, rewardPopularity);
        }
    }

    private static final class PendingCrossFlags {
        final long warId;
        final int serverId;
        final List<String> flags;

        PendingCrossFlags(long warId, int serverId, List<String> flags) {
            this.warId = warId;
            this.serverId = serverId;
            this.flags = flags;
        }
    }

    private enum DrainOutcome {
        NO_PENDING,
        DRAINED,
        BLOCKED
    }

    private DrainOutcome drainStageBatchesForWar(SuperCycleWar war, SuperCycleActivityConf conf, long now) {
        JdbcDBTool gameDBbTool = GameStorageManager.getInstance().getDbTool();
        boolean drainedAny = false;
        for (int round = 0; round < MAX_RANK_DRAIN_ROUNDS; round++) {
            List<SuperCycleBatchOperation> batchList = gameDBbTool.queryList(
                    "select * from " + SuperCycleBatchOperation.EntryTableName + " WHERE war_id=? ORDER BY id LIMIT " + STAGE_BATCH_LIMIT + " FOR UPDATE",
                    SuperCycleBatchOperation.class, new Object[] { war.getId() });
            if (batchList.isEmpty()) {
                return drainedAny ? DrainOutcome.DRAINED : DrainOutcome.NO_PENDING;
            }
            if (!war.getRealmMap().containsKey(ConstantConfig.server_id) || !isWarStarted(war, now)
                    || conf == null || !conf.hasValidStageRewards()) {
                LoggerService.error("Cannot drain stage batches for unstarted or invalid warId={}, deferring rank settlement", war.getId());
                return DrainOutcome.BLOCKED;
            }
            if (!applyAndConsumeStageBatch(war, conf, gameDBbTool, batchList)) {
                return DrainOutcome.BLOCKED;
            }
            drainedAny = true;
        }
        List<SuperCycleBatchOperation> remaining = gameDBbTool.queryList(
                "select * from " + SuperCycleBatchOperation.EntryTableName + " WHERE war_id=? ORDER BY id LIMIT 1 FOR UPDATE",
                SuperCycleBatchOperation.class, new Object[] { war.getId() });
        if (!remaining.isEmpty()) {
            LoggerService.error("Pending stage batches remain for warId={} after {} drain rounds, deferring rank settlement",
                    war.getId(), MAX_RANK_DRAIN_ROUNDS);
            return DrainOutcome.BLOCKED;
        }
        return drainedAny ? DrainOutcome.DRAINED : DrainOutcome.NO_PENDING;
    }

    private JdbcDBTool getCrossRankQueryDbTool(boolean preferPrimary) {
        if (preferPrimary) {
            JdbcDBTool primary = GameStorageManager.getInstance().getStandaloneCrossKingdomWarDbTool();
            if (primary != null) {
                return primary;
            }
        }
        return SuperCycleDbToolManager.instance.getReadDbTool();
    }

    private void settleStageRank(SuperCycleActivityConf conf, SuperCycleWar war, SuperCycleWarRealm realm,
            SuperCycleType type, String flagCol, List<String> settledFlags, JdbcDBTool rankDbTool) {
        String stageKind = "rank_" + type.name();
        if (!OpeningSettlementLedger.lockStageAndIsGameCommitted(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), stageKind)) {
            LoggerService.debug("super_cycle_batch_event warId={}, top_{}_rank", war.getId(), type.name());
            List<Map> topNameRows = checkRankReward(conf, war, realm, type, SuperCycleReward.Stage, rankDbTool);
            checkNextMail(conf, war, realm, topNameRows, type, war.getCurType());
            OpeningSettlementLedger.markStageGameCommitted(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), stageKind);
        }
        settledFlags.add(flagCol);
    }

    /**
     * 检查阶段结束后,各个阶段排名和最终排名奖励邮件
     */
    public void syncRankRewardMail() {
        long now = Time.nowLong();
        long time = now - Time.Minute * 10;
        JdbcDBTool dbTool = SuperCycleDbToolManager.instance.getReadDbTool();
        List<Long> warIds = dbTool.getJdbcTemplate().queryForList("select distinct war_id from " + SuperCycleWarRealm.EntryTableName + " where server_id=" + ConstantConfig.server_id
                        + " and (power_reward=0 or recruit_reward=0 or farm_reward=0 or npc_reward=0 or kill_reward=0 or total_reward=0 or carnival1_reward=0) order by war_id asc",
                Long.class);
        if (warIds.isEmpty()) {
            return;
        }
        Collections.sort(warIds);
        ConcurrentMap<Long, SuperCycleWar> warMap = SuperCycleDbToolManager.instance.loadSpecifyWars(warIds);
        final List<PendingCrossFlags> pendingCrossUpdates = new ArrayList<PendingCrossFlags>();
        for (Long warId : warIds) {
            SuperCycleWar war = warMap.get(warId);
            if (war == null) {
                continue;
            }
            SuperCycleActivityConf conf = war.periodConfig();
            if (conf == null) {
                LoggerService.error("Unbound cycle requires reconciliation, warId={}", war.getId());
                continue;
            }
            SuperCycleWarRealm realm = war.getRealmMap().get(ConstantConfig.server_id);
            if (realm==null) {
                LoggerService.error("Missing settlement realm, review warId={}",war.getId());
                continue;
            }
            boolean duePower = !realm.isPowerReward() && war.getPowerStartTime() > 0 && war.getPowerEndTime() > 0 && war.getPowerEndTime() < time;
            boolean dueRecruit = !realm.isRecruitReward() && war.getRecruitStartTime() > 0 && war.getRecruitEndTime() > 0 && war.getRecruitEndTime() < time;
            boolean dueFarm = !realm.isFarmReward() && war.getFarmStartTime() > 0 && war.getFarmEndTime() > 0 && war.getFarmEndTime() < time;
            boolean dueNpc = !realm.isNpcReward() && war.getNpcStartTime() > 0 && war.getNpcEndTime() > 0 && war.getNpcEndTime() < time;
            boolean dueKill = !realm.isKillReward() && war.getKillStartTime() > 0 && war.getKillEndTime() > 0 && war.getKillEndTime() < time;
            boolean dueCarnival1 = !realm.isCarnival1Reward() && war.getCarnival1StartTime() > 0 && war.getCarnival1EndTime() > 0 && war.getCarnival1EndTime() < time;
            boolean dueTotal = !realm.isTotalReward() && war.getMaxEndTime() > 0 && war.getMaxEndTime() < time;
            if (!duePower && !dueRecruit && !dueFarm && !dueNpc && !dueKill && !dueCarnival1 && !dueTotal) {
                continue;
            }
            DrainOutcome drainOutcome = drainStageBatchesForWar(war, conf, now);
            if (drainOutcome == DrainOutcome.BLOCKED) {
                continue;
            }
            JdbcDBTool rankDbTool = getCrossRankQueryDbTool(drainOutcome == DrainOutcome.DRAINED);
            List<String> settledFlags = new ArrayList<String>();
            if (duePower) {
                settleStageRank(conf, war, realm, SuperCycleType.power_score, "power_reward", settledFlags, rankDbTool);
            }
            if (dueRecruit) {
                settleStageRank(conf, war, realm, SuperCycleType.recruit_score, "recruit_reward", settledFlags, rankDbTool);
            }
            if (dueFarm) {
                settleStageRank(conf, war, realm, SuperCycleType.farm_score, "farm_reward", settledFlags, rankDbTool);
            }
            if (dueNpc) {
                settleStageRank(conf, war, realm, SuperCycleType.npc_score, "npc_reward", settledFlags, rankDbTool);
            }
            if (dueKill) {
                settleStageRank(conf, war, realm, SuperCycleType.kill_score, "kill_reward", settledFlags, rankDbTool);
            }
            if (dueCarnival1) {
                settleStageRank(conf, war, realm, SuperCycleType.carnival1_score, "carnival1_reward", settledFlags, rankDbTool);
            }
            if (dueTotal) {
                String stageKind = "rank_total";
                if (!OpeningSettlementLedger.lockStageAndIsGameCommitted(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), stageKind)) {
                    LoggerService.debug("super_cycle_batch_event warId={}, top_user_rank", war.getId());
                    List<Map> topNameRows = checkRankReward(conf, war, realm, null, SuperCycleReward.User, rankDbTool);

                    checkNextMail(conf, war, realm, topNameRows, null, null);

                    LoggerService.debug("super_cycle_batch_event warId={}, top_alli_rank", war.getId());
                    checkTopAlli(conf, war, rankDbTool);
                    LoggerService.debug("super_cycle_batch_event warId={}, top_realm_rank", war.getId());
                    checkTopRealm(conf, war, rankDbTool);
                    OpeningSettlementLedger.markStageGameCommitted(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), stageKind);
                }
                settledFlags.add("total_reward");
            }
            if (!settledFlags.isEmpty()) {
                pendingCrossUpdates.add(new PendingCrossFlags(war.getId(), ConstantConfig.server_id, settledFlags));
            }
        }
        if (!pendingCrossUpdates.isEmpty()) {
            RequestContext.onAfterCommit(new Runnable() {
                @Override
                public void run() {
                    for (PendingCrossFlags item : pendingCrossUpdates) {
                        SuperCycleDbToolManager.instance.markRealmRewardFlags(item.warId, item.serverId, item.flags);
                    }
                }
            });
        }
    }

    public void checkTopAlli(SuperCycleActivityConf conf, SuperCycleWar war) {
        checkTopAlli(conf, war, SuperCycleDbToolManager.instance.getReadDbTool());
    }

    private void checkTopAlli(SuperCycleActivityConf conf, SuperCycleWar war, JdbcDBTool rankDbTool) {
        SuperCycleGroup groupType = SuperCycleGroup.getGroup(war);
        List<String> titleIds = conf.getTopAlliContent(groupType);
        if (titleIds.isEmpty()) {
            return;
        }
        int limitCnt = conf.getRewardConfLimit(SuperCycleGroup.getGroup(war), SuperCycleReward.Alli, null);
        String sql = "select alliance_id, server_id, alli_name from " + SuperCycleWarAlli.EntryTableName + " where war_id=" + war.getId() + " order by total_score desc, alliance_id asc limit "
                + limitCnt;

        List<Map> rows = rankDbTool.getList(sql, new Object[] {});
        if (rows.isEmpty()) {
            return;
        }

        List<String> topNames = Lists.newArrayList();
        for (Map row : rows) {
            topNames.add(row.get("alli_name").toString());
        }
        List<String> contentParams = Lists.newArrayList();
        contentParams.add(topNames.get(0));
        for (int i = 1; i <= 10; i++) {
            contentParams.add(topNames.size() >= i ? topNames.get(i - 1) : "");
        }

        LoggerService.debug("SuperCycleBatchOperationEvent.checkTopAlli. war={}, alliance={}", war.getId(), JsonUtils.toString(contentParams));

        Map<Long, List<Reward>> rewardMap = Maps.newHashMap();
        Map<Long, Integer> rankTierMap = Maps.newHashMap();
        for (long userId : this.getActiveUserIds()) {
            rewardMap.put(userId, new ArrayList<Reward>());
            rankTierMap.put(userId, 0);
        }
        int rankIdx = 0;
        for (Map row : rows) {
            rankIdx += 1;
            long allianceId = ((Number) row.get("alliance_id")).longValue();
            int serverId = ((Number) row.get("server_id")).intValue();
            if (serverId != ConstantConfig.server_id) {
                continue;
            }
            Set<Long> userIds = AllianceService.instance.getAllianceMemberIdList(allianceId);
            for (long uid : userIds) {
                rewardMap.put(uid, conf.getRewardRankList(SuperCycleGroup.getGroup(war), SuperCycleReward.Alli, rankIdx, null));
                rankTierMap.put(uid, rankIdx);
            }
        }

        for (long userId : rewardMap.keySet()) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            if (user == null || !user.isLocalUser()) {
                LoggerService.error("SuperCycleBatch AlliReward {} not exist", userId);
                continue;
            }
            List<Reward> rewards = rewardMap.get(userId);
            int userTier = rankTierMap.containsKey(userId) ? rankTierMap.get(userId) : 0;
            String rewardKind = rewards.size() > 0 ? "rank_total_alli" : "anno_total_alli";
            if (!OpeningSettlementLedger.claimDelivery(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), userId, rewardKind, userTier)) {
                continue;
            }
            String title = conf.getTextById(titleIds.get(0), user.getLanguage());
            String content = MessageFormat.format(conf.getTextById(titleIds.get(1), user.getLanguage()), contentParams.toArray(new String[0]));

            ActivityMail mail = new ActivityMail();
            mail.setReceiver(userId);
            mail.setUserId(userId);
            mail.setMailType(MailType.ActivityAnno);
            mail.setReward(RewardUtil.toList(rewards));
            mail.setActivityId(conf.getId());
            if (title != null) {
                MailText titleText = new MailText();
                titleText.setDefaultLan(user.getLanguage());
                titleText.setText(user.getLanguage(), title);
                titleText.setType(MailTextType.Title);
                TextService.instance.create(titleText);
                mail.setTitle(titleText.getId());
            }
            if (content != null) {
                MailText contentText = new MailText();
                contentText.setDefaultLan(user.getLanguage());
                contentText.setText(user.getLanguage(), content);
                contentText.setType(MailTextType.Content);
                TextService.instance.create(contentText);
                mail.setContent(contentText.getId());
            }
            if (rewards.size() > 0) {
                MailService.instance.createRewardMail(mail);
            } else {
                MailService.instance.createNewMail(mail);
            }
            LoggerService.debug("SuperCycleBatchOperationEvent.checkTopAlli. war={}, user={}, reward={}", war.getId(), userId, RewardUtil.to(rewards));
        }
    }

    public void checkTopRealm(SuperCycleActivityConf conf, SuperCycleWar war) {
        checkTopRealm(conf, war, SuperCycleDbToolManager.instance.getReadDbTool());
    }

    private void checkTopRealm(SuperCycleActivityConf conf, SuperCycleWar war, JdbcDBTool rankDbTool) {
        SuperCycleGroup groupType = SuperCycleGroup.getGroup(war);
        List<String> titleIds = conf.getTopRealmContent(groupType);
        if (titleIds.isEmpty()) {
            return;
        }
        String sql = "select server_id from " + SuperCycleWarRealm.EntryTableName + " where war_id=" + war.getId() + " order by total_score desc, server_id asc";
        List<Integer> rows = rankDbTool.getJdbcTemplate().queryForList(sql, Integer.class);
        if (rows.isEmpty()) {
            return;
        }
        int rankIdx = 0;
        for (int serverId : rows) {
            rankIdx += 1;
            if (serverId != ConstantConfig.server_id) {
                continue;
            }
            for (long userId : this.getActiveUserIds()) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                if (user == null || !user.isLocalUser()) {
                    LoggerService.error("SuperCycleBatch RealmReward {} not exist", userId);
                    continue;
                }
                String title = conf.getTextById(rankIdx == 1 ? titleIds.get(0) : titleIds.get(2), user.getLanguage());
                String content = conf.getTextById(rankIdx == 1 ? titleIds.get(1) : titleIds.get(3), user.getLanguage());
                List<Reward> rewards = conf.getRewardRankList(SuperCycleGroup.getGroup(war), SuperCycleReward.Realm, rankIdx, null);
                String rewardKind = rewards.size() > 0 ? "rank_total_realm" : "anno_total_realm";
                if (!OpeningSettlementLedger.claimDelivery(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), userId, rewardKind, rankIdx)) {
                    continue;
                }
                ActivityMail mail = new ActivityMail();
                mail.setReceiver(userId);
                mail.setUserId(userId);
                mail.setMailType(MailType.ActivityAnno);
                mail.setReward(RewardUtil.toList(rewards));
                mail.setActivityId(conf.getId());
                if (title != null) {
                    MailText titleText = new MailText();
                    titleText.setDefaultLan(user.getLanguage());
                    titleText.setText(user.getLanguage(), title);
                    titleText.setType(MailTextType.Title);
                    TextService.instance.create(titleText);
                    mail.setTitle(titleText.getId());
                }
                if (content != null) {
                    MailText contentText = new MailText();
                    contentText.setDefaultLan(user.getLanguage());
                    contentText.setText(user.getLanguage(), content);
                    contentText.setType(MailTextType.Content);
                    TextService.instance.create(contentText);
                    mail.setContent(contentText.getId());
                }
                if (rewards.size() > 0) {
                    MailService.instance.createRewardMail(mail);
                } else {
                    MailService.instance.createNewMail(mail);
                }
                LoggerService.debug("SuperCycleBatchOperationEvent.checkTopRealm. war={}, user={}, reward={}", war.getId(), userId, RewardUtil.to(rewards));
            }
        }
    }

    /**
     * 阶段排名奖励, 最强领主排名奖励
     */
    private List<Map> checkRankReward(SuperCycleActivityConf conf, SuperCycleWar war, SuperCycleWarRealm realm, SuperCycleType cycleType,
            SuperCycleReward rewardType, JdbcDBTool rankDbTool) {
        SuperCycleGroup groupType = SuperCycleGroup.getGroup(war);
        int limitCnt = conf.getRewardConfLimit(groupType, rewardType, cycleType);
        String scoreName = cycleType == null ? "total_score" : cycleType.name();
        String sql = "select user_id, server_id, " + scoreName + " as score, user_name as un from " + SuperCycleWarUser.EntryTableName + " where war_id=" + war.getId() + " and " + scoreName
                + ">0 order by " + scoreName + " desc, user_id asc limit " + limitCnt;

        List<Map> rows = rankDbTool.getList(sql, new Object[] {});
        int rankIdx = 1;

        for (Map row : rows) {
            long userId = ((Number) row.get("user_id")).longValue();
            int serverId = ((Number) row.get("server_id")).intValue();
            long score = Math.min(Integer.MAX_VALUE, ((Number) row.get("score")).longValue());
            if (serverId == realm.getServerId()) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                if (user == null || !user.isLocalUser()) {
                    LoggerService.error("SuperCycleBatch RankReward {} not exist", userId);
                } else {
                    String title = "";
                    String content = "";
                    if (cycleType != null) {
                        title = conf.getRankRewardMailTitle(groupType, user.getLanguage());
                        content = conf.getRankRewardMailContent(groupType, cycleType, user.getLanguage(), rankIdx);
                    } else {
                        title = conf.getTopTitle(groupType, user.getLanguage());
                        content = conf.getTotalRewardMailContent(groupType, user.getLanguage(), rankIdx);
                    }
                    String rewardKind = cycleType == null ? "rank_total_user" : ("rank_stage_" + cycleType.id());
                    if (OpeningSettlementLedger.claimDelivery(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), user.getId(), rewardKind, rankIdx)) {
                        List<Reward> rewards = conf.getRewardRankList(groupType, rewardType, rankIdx, cycleType);
                        sendRankRewardMail(conf, user, cycleType, rankIdx, score, rewards, title, content);
                        if (cycleType == null && rewardType == SuperCycleReward.User && war.getCarnival1StartTime() > 0 && war.getCarnival1EndTime() > 0) {
                            UserAchieveService.instance.recordAch(user.getId(), GameEnums.AchieveCate.GodOfScWar, rankIdx, null, null);
                            UserAchieveService.instance.recordAch(user.getId(), GameEnums.AchieveCate.SilverGodOfScWar, rankIdx, null, null);
                        } else if (cycleType == null && rewardType == SuperCycleReward.User && war.getKillStartTime() > 0 && war.getKillEndTime() > 0) {
                            UserAchieveService.instance.recordAch(user.getId(), GameEnums.AchieveCate.GodOfSpWar, rankIdx, null, null);
                            UserAchieveService.instance.recordAch(user.getId(), GameEnums.AchieveCate.SilverGodOfSpWar, rankIdx, null, null);
                        }
                    }
                }
            }
            rankIdx += 1;
        }
        return rows;
    }

    private void sendRankRewardMail(SuperCycleActivityConf conf, final WorldUser user, SuperCycleType type, int rankIdx, long score, List<Reward> rewards,
            String title, String content) {
        ActivityMail mail = new ActivityMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.ActivityAnno);

        if (type == null) { //只有总排名阶段才做称号的特殊处理
            final List<Reward> titleRewards = Lists.newArrayList();
            final List<Reward> noTitleRewards = Lists.newArrayList();
            for (Reward r : rewards) {
                if (GlobalType.isTitleSkin(r.getId())) {
                    titleRewards.add(r);
                } else {
                    noTitleRewards.add(r);
                }
            }

            rewards = noTitleRewards;
            if (titleRewards.size() > 0) {
                RequestContext.onAfterCommit(new Runnable() {
                    @Override
                    public void run() {
                        ScheduleEventManager.instance.exeuteEvent(new ScheduleEvent() {
                            @Override
                            public void exec() {
                                for (Reward r : titleRewards) {
                                    CityBuffService.instance.addTitleSkinBuff(AccountService.instance.getUserInfo(user.getId()), GlobalType.get(r.getId()),
                                            r.getLevel());
                                }
                            }
                        });
                    }
                });
            }
        }

        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        mail.setValue1((int) score);
        mail.setValue1(rankIdx);
        mail.setValue4(type == null ? 19920316 : type.id());
        if (rewards.size() > 0) {
            MailService.instance.createRewardMail(mail);
        } else {
            MailService.instance.createNewMail(mail);
        }
        LoggerService.debug("SuperCycleBatchOperationEvent.sendRankRewardMail user={}, type={}, rankIndex={}, score={}, reward={} ", user.getId(),
                (type != null ? type.toString() : "null"), rankIdx, score, RewardUtil.to(rewards));
        
        int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
        if(rewardPopularity > 0) {
        	PopularityService.instance.log(user.getId(), user.getAllianceId(), PopularityLogType.user, PopularityLogSource.superCycle, rewardPopularity, rewardPopularity);
        }
    }

    public void checkNextMail(SuperCycleActivityConf conf, SuperCycleWar war, SuperCycleWarRealm realm, List<Map> topNameRows, SuperCycleType oldType, SuperCycleType newType) {
        List<String> topNames = Lists.newArrayList();
        for (Map row : topNameRows) {
            topNames.add(row.get("un").toString());
        }
        if (topNames.isEmpty()) {
            return;
        }
        SuperCycleGroup groupType = SuperCycleGroup.getGroup(war);
        for (long userId : getActiveUserIds()) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            if (user == null || !user.isLocalUser()) {
                continue;
            }
            String rewardKind = oldType == null ? "anno_next_total" : ("anno_next_" + oldType.id());
            if (!OpeningSettlementLedger.claimDelivery(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), user.getId(), rewardKind, 0)) {
                continue;
            }
            String title = conf.getTopTitle(groupType, user.getLanguage());
            String content = "";
            List<String> contentParams = Lists.newArrayList();
            if (oldType == null) { // 最强领主排名 222
                content = conf.getTotalTop10Content(groupType, user.getLanguage());
                contentParams.add(topNames.get(0));
            } else {
                if (newType == null) { // 没有下一阶段219
                    content = conf.getStageTop10Content(groupType, user.getLanguage());
                    contentParams.add("" + getStageIdx(war, oldType));
                    contentParams.add(conf.getStageTitle(groupType, oldType, user.getLanguage()));
                } else { // 有下一阶段220
                    content = conf.getLastStageTop10Content(groupType, user.getLanguage());
                    contentParams.add("" + getStageIdx(war, oldType));
                    contentParams.add(conf.getStageTitle(groupType, oldType, user.getLanguage()));
                    contentParams.add("" + getStageIdx(war, newType));
                    contentParams.add(conf.getStageTitle(groupType, newType, user.getLanguage()));
                    contentParams.add("" + getStageIdx(war, oldType));
                    contentParams.add(conf.getStageTitle(groupType, oldType, user.getLanguage()));
                }
            }
            for (int i = 1; i <= 10; i++) {
                contentParams.add(topNames.size() >= i ? topNames.get(i - 1) : "");
            }
            content = MessageFormat.format(content, contentParams.toArray(new String[0]));

            ActivityMail mail = new ActivityMail();
            mail.setReceiver(user.getId());
            mail.setUserId(user.getId());
            mail.setMailType(MailType.ActivityAnno);
            mail.setActivityId(conf.getId());
            if (title != null) {
                MailText titleText = new MailText();
                titleText.setDefaultLan(user.getLanguage());
                titleText.setText(user.getLanguage(), title);
                titleText.setType(MailTextType.Title);
                TextService.instance.create(titleText);
                mail.setTitle(titleText.getId());
            }
            if (content != null) {
                MailText contentText = new MailText();
                contentText.setDefaultLan(user.getLanguage());
                contentText.setText(user.getLanguage(), content);
                contentText.setType(MailTextType.Content);
                TextService.instance.create(contentText);
                mail.setContent(contentText.getId());
            }
            MailService.instance.createNewMail(mail);
        }
    }

    private int getStageIdx(SuperCycleWar war, SuperCycleType type) {
        final Map<SuperCycleType, Long> map = Maps.newHashMap();
        if (war.getPowerStartTime() > 0) {
            map.put(SuperCycleType.power_score, war.getPowerStartTime());
        }
        if (war.getRecruitStartTime() > 0) {
            map.put(SuperCycleType.recruit_score, war.getRecruitStartTime());
        }
        if (war.getFarmStartTime() > 0) {
            map.put(SuperCycleType.farm_score, war.getFarmStartTime());
        }
        if (war.getNpcStartTime() > 0) {
            map.put(SuperCycleType.npc_score, war.getNpcStartTime());
        }
        if (war.getKillStartTime() > 0) {
            map.put(SuperCycleType.kill_score, war.getKillStartTime());
        }
        if (war.getCarnival1StartTime() > 0) {
            map.put(SuperCycleType.carnival1_score, war.getCarnival1StartTime());
        }
        List<SuperCycleType> list = Lists.newArrayList(map.keySet());
        Collections.sort(list, new Comparator<SuperCycleType>() {
            @Override
            public int compare(SuperCycleType arg0, SuperCycleType arg1) {
                return Long.compare(map.get(arg0), map.get(arg1));
            }
        });
        return list.indexOf(type) + 1;
    }

    private void checkSpaceWarTicket(final SuperCycleWar cycleWar) {
        SpaceWar spaceWar = SpaceWarService.instance.getCurrentWar();
        if (spaceWar == null || !spaceWar.isFight()) {
            return;
        }
        if (cycleWar.getCurType() != SuperCycleType.kill_score) {
            return;
        }
        String stageKind = "space_war_ticket";
        if (!OpeningSettlementLedger.lockStageAndIsGameCommitted(OpeningSettlementLedger.ACT_SUPER_CYCLE, cycleWar.getId(), stageKind)) {
            List<Long> activeUserIds = this.getActiveUserIds();
            for (long userId : activeUserIds) {
                if (OpeningSettlementLedger.claimDelivery(OpeningSettlementLedger.ACT_SUPER_CYCLE, cycleWar.getId(), userId, stageKind, 0)) {
                    SuperCycleTicketService.instance.logSpaceWarTicket(userId, spaceWar.getId());
                }
            }
            OpeningSettlementLedger.markStageGameCommitted(OpeningSettlementLedger.ACT_SUPER_CYCLE, cycleWar.getId(), stageKind);
        }
        RequestContext.onAfterCommit(new Runnable() {
            @Override
            public void run() {
                SuperCycleDbToolManager.instance.markRealmRewardFlags(cycleWar.getId(), ConstantConfig.server_id,
                        Collections.singletonList("space_war_ticket"));
            }
        });
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
