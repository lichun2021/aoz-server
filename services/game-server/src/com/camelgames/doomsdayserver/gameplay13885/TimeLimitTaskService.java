package com.camelgames.doomsdayserver.gameplay13885;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.TimeLimitTaskConf;
import com.camelgames.doomsdayserver.configs.TimeLimitTaskGroupConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTimeLimitGroupTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTimeLimitGroupTask.ViewTimeLimitTask;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Official TimeLimitGroupTask Service (泰坦计划倒计时 / 解救蕾拉).
 * Loads verbatim official t_l_t_c.json & t_l_t_g_c.json and persists user progress in
 * user_time_limit_group_task.
 */
public class TimeLimitTaskService {

    public static final TimeLimitTaskService instance = new TimeLimitTaskService();

    public static final int TASK_TYPE_TITAN = 1;

    private volatile boolean confLoaded = false;
    private final List<TimeLimitTaskConf> taskConfs = new ArrayList<TimeLimitTaskConf>();
    private final List<TimeLimitTaskGroupConf> groupConfs = new ArrayList<TimeLimitTaskGroupConf>();
    private final Map<Integer, TimeLimitTaskGroupConf> groupConfByType = new LinkedHashMap<Integer, TimeLimitTaskGroupConf>();
    private final Map<Integer, List<TimeLimitTaskConf>> taskConfsByType = new LinkedHashMap<Integer, List<TimeLimitTaskConf>>();

    private JdbcTemplate jdbc() {
        JdbcTemplate tpl = (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
        if (tpl == null) {
            throw new IllegalStateException("Spring bean 'jdbcTemplate' is not initialized");
        }
        return tpl;
    }

    private static String readFileUtf8(File f) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (InputStreamReader r = new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8)) {
            char[] buf = new char[4096];
            int n;
            while ((n = r.read(buf)) > 0) {
                sb.append(buf, 0, n);
            }
        }
        return sb.toString();
    }

    private static List<Reward> parseRewards(JSONArray arr) {
        List<Reward> out = new ArrayList<Reward>();
        if (arr == null) return out;
        for (int i = 0; i < arr.size(); i++) {
            JSONObject o = arr.getJSONObject(i);
            if (o != null) {
                out.add(new Reward(o.getIntValue("t"), o.getIntValue("l"), o.getIntValue("c")));
            }
        }
        return out;
    }

    public synchronized void ensureConfsLoaded() {
        if (confLoaded) return;
        taskConfs.clear();
        groupConfs.clear();
        groupConfByType.clear();
        taskConfsByType.clear();

        try {
            File tcFile = new File("conf/t_l_t_c.json");
            if (tcFile.exists()) {
                JSONArray arr = JSON.parseArray(readFileUtf8(tcFile));
                if (arr != null) {
                    for (int i = 0; i < arr.size(); i++) {
                        JSONObject o = arr.getJSONObject(i);
                        TimeLimitTaskConf c = new TimeLimitTaskConf();
                        c.requireType = o.getIntValue("r_t");
                        c.taskId = o.getIntValue("t_i");
                        c.taskRewards = parseRewards(o.getJSONArray("t_r"));
                        c.text = o.getString("t_x") != null ? o.getString("t_x") : "";
                        c.targetGid = o.getIntValue("t_g");
                        c.targetLevel = o.getIntValue("t_l");
                        c.taskType = o.getIntValue("t_t");
                        taskConfs.add(c);
                        taskConfsByType.computeIfAbsent(c.taskType, k -> new ArrayList<TimeLimitTaskConf>()).add(c);
                    }
                }
            }

            File gcFile = new File("conf/t_l_t_g_c.json");
            if (gcFile.exists()) {
                JSONArray arr = JSON.parseArray(readFileUtf8(gcFile));
                if (arr != null) {
                    for (int i = 0; i < arr.size(); i++) {
                        JSONObject o = arr.getJSONObject(i);
                        TimeLimitTaskGroupConf g = new TimeLimitTaskGroupConf();
                        g.groupRewards = parseRewards(o.getJSONArray("g_r"));
                        g.time = o.getIntValue("t");
                        g.emphasizeTime = o.getIntValue("e_t");
                        g.taskType = o.getIntValue("t_t");
                        groupConfs.add(g);
                        groupConfByType.put(g.taskType, g);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Guaranteed fallback defaults matching official 1.3.885 t_l_t_c/t_l_t_g_c if conf files absent
        if (taskConfs.isEmpty()) {
            TimeLimitTaskConf t1 = new TimeLimitTaskConf();
            t1.requireType = 117440780; t1.taskId = 1; t1.text = "timelimit_Task_tips1"; t1.targetLevel = 2; t1.taskType = 1;
            TimeLimitTaskConf t2 = new TimeLimitTaskConf();
            t2.requireType = 117440780; t2.taskId = 2; t2.text = "timelimit_Task_tips2"; t2.targetLevel = 2; t2.taskType = 1;
            taskConfs.add(t1); taskConfs.add(t2);
            taskConfsByType.computeIfAbsent(1, k -> new ArrayList<TimeLimitTaskConf>()).add(t1);
            taskConfsByType.get(1).add(t2);
        }
        if (groupConfs.isEmpty()) {
            TimeLimitTaskGroupConf g1 = new TimeLimitTaskGroupConf();
            g1.taskType = 1; g1.time = 3600; g1.emphasizeTime = 0;
            g1.groupRewards.add(new Reward(67239980, 4, 1));
            g1.groupRewards.add(new Reward(67240274, 0, 2));
            g1.groupRewards.add(new Reward(67240272, 1, 1));
            g1.groupRewards.add(new Reward(67240142, 2, 1));
            groupConfs.add(g1);
            groupConfByType.put(1, g1);
        }
        confLoaded = true;
    }

    public List<TimeLimitTaskConf> getTaskConfs() {
        ensureConfsLoaded();
        return taskConfs;
    }

    public List<TimeLimitTaskGroupConf> getGroupConfs() {
        ensureConfsLoaded();
        return groupConfs;
    }

    private List<ViewTimeLimitTask> buildInitialSubtasks(int taskType) {
        ensureConfsLoaded();
        List<ViewTimeLimitTask> out = new ArrayList<ViewTimeLimitTask>();
        List<TimeLimitTaskConf> confs = taskConfsByType.get(taskType);
        if (confs != null) {
            for (TimeLimitTaskConf c : confs) {
                ViewTimeLimitTask vt = new ViewTimeLimitTask();
                vt.taskId = c.taskId;
                vt.currentCount = 0;
                vt.targetCount = Math.max(1, c.targetLevel);
                vt.rewardStatus = 1;
                out.add(vt);
            }
        }
        return out;
    }

    private static String serializeSubtasks(List<ViewTimeLimitTask> list) {
        JSONArray arr = new JSONArray();
        for (ViewTimeLimitTask t : list) {
            JSONObject o = new JSONObject();
            o.put("t_i", t.taskId);
            o.put("c_c", t.currentCount);
            o.put("t_c", t.targetCount);
            o.put("r_s", t.rewardStatus);
            arr.add(o);
        }
        return arr.toJSONString();
    }

    private static List<ViewTimeLimitTask> deserializeSubtasks(String json) {
        List<ViewTimeLimitTask> list = new ArrayList<ViewTimeLimitTask>();
        if (json == null || json.isEmpty()) return list;
        JSONArray arr = JSON.parseArray(json);
        if (arr == null) return list;
        for (int i = 0; i < arr.size(); i++) {
            JSONObject o = arr.getJSONObject(i);
            ViewTimeLimitTask t = new ViewTimeLimitTask();
            t.taskId = o.getIntValue("t_i");
            t.currentCount = o.getIntValue("c_c");
            t.targetCount = Math.max(1, o.getIntValue("t_c"));
            t.rewardStatus = o.getIntValue("r_s");
            if (t.rewardStatus <= 0) t.rewardStatus = 1;
            list.add(t);
        }
        return list;
    }

    private static int recomputeGroupStatus(int currentStatus, List<ViewTimeLimitTask> subtasks) {
        if (currentStatus == 3) return 3;
        boolean allDone = !subtasks.isEmpty();
        for (ViewTimeLimitTask t : subtasks) {
            if (t.currentCount >= t.targetCount) {
                if (t.rewardStatus < 2) t.rewardStatus = 2;
            } else {
                allDone = false;
            }
        }
        return allDone ? 2 : 1;
    }

    private void saveRow(long userId, ViewTimeLimitGroupTask g) {
        long now = System.currentTimeMillis() / 1000L;
        String json = serializeSubtasks(g.tasks);
        jdbc().update(
            "INSERT INTO user_time_limit_group_task (user_id, task_type, create_time, reward_status, subtasks_json, updated_at) " +
            "VALUES (?, ?, ?, ?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE create_time = VALUES(create_time), reward_status = VALUES(reward_status), " +
            "subtasks_json = VALUES(subtasks_json), updated_at = VALUES(updated_at)",
            new Object[] { userId, g.taskType, g.createTime, g.rewardStatus, json, now }
        );
    }

    public List<ViewTimeLimitGroupTask> getOrInitUserGroupTasks(long userId) {
        ensureConfsLoaded();
        List<ViewTimeLimitGroupTask> result = new ArrayList<ViewTimeLimitGroupTask>();
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT task_type, create_time, reward_status, subtasks_json FROM user_time_limit_group_task WHERE user_id = ? ORDER BY task_type ASC",
                new Object[] { userId }
            );
            boolean hasTitan = false;
            for (Map<String, Object> row : rows) {
                ViewTimeLimitGroupTask g = new ViewTimeLimitGroupTask();
                g.taskType = ((Number) row.get("task_type")).intValue();
                g.createTime = ((Number) row.get("create_time")).longValue();
                g.rewardStatus = ((Number) row.get("reward_status")).intValue();
                g.tasks = deserializeSubtasks((String) row.get("subtasks_json"));
                if (g.tasks.isEmpty()) {
                    g.tasks = buildInitialSubtasks(g.taskType);
                }
                if (g.taskType == TASK_TYPE_TITAN) {
                    hasTitan = true;
                    // Refresh countdown window if an incomplete Titan Plan task expired so HUD & modal timer stay live
                    long nowSec = System.currentTimeMillis() / 1000L;
                    TimeLimitTaskGroupConf gc = groupConfByType.get(g.taskType);
                    long duration = (gc != null && gc.time > 0) ? gc.time : 3600L;
                    if (g.rewardStatus == 1 && (g.createTime <= 0 || g.createTime + duration <= nowSec)) {
                        g.createTime = nowSec;
                        saveRow(userId, g);
                    }
                }
                // Official protocol: once claimed (reward_status == 3), exclude from active list
                // so client hides the countdown banner seamlessly.
                if (g.rewardStatus != 3) {
                    result.add(g);
                }
            }
            if (!hasTitan && !isTlozDelayedTitanUser(userId)) {
                ViewTimeLimitGroupTask titan = new ViewTimeLimitGroupTask();
                titan.taskType = TASK_TYPE_TITAN;
                titan.createTime = System.currentTimeMillis() / 1000L;
                titan.tasks = buildInitialSubtasks(TASK_TYPE_TITAN);
                titan.rewardStatus = recomputeGroupStatus(1, titan.tasks);
                saveRow(userId, titan);
                result.add(titan);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    private ViewTimeLimitGroupTask loadGroupTask(long userId, int taskType) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
            "SELECT task_type, create_time, reward_status, subtasks_json FROM user_time_limit_group_task WHERE user_id = ? AND task_type = ?",
            new Object[] { userId, taskType }
        );
        if (!rows.isEmpty()) {
            Map<String, Object> row = rows.get(0);
            ViewTimeLimitGroupTask g = new ViewTimeLimitGroupTask();
            g.taskType = ((Number) row.get("task_type")).intValue();
            g.createTime = ((Number) row.get("create_time")).longValue();
            g.rewardStatus = ((Number) row.get("reward_status")).intValue();
            g.tasks = deserializeSubtasks((String) row.get("subtasks_json"));
            if (g.tasks.isEmpty()) {
                g.tasks = buildInitialSubtasks(taskType);
            }
            return g;
        }
        ViewTimeLimitGroupTask g = new ViewTimeLimitGroupTask();
        g.taskType = taskType;
        g.createTime = System.currentTimeMillis() / 1000L;
        g.tasks = buildInitialSubtasks(taskType);
        g.rewardStatus = 1;
        saveRow(userId, g);
        return g;
    }

    private boolean isTlozDelayedTitanUser(long userId) {
        try {
            int idx = com.camelgames.doomsdayserver.service.AccountExtService.instance.getUserTutorialIndex(userId);
            return idx == 6 || idx == 8 || idx == 9 || idx == 10;
        } catch (Exception e) {
            return false;
        }
    }

    public ViewTimeLimitGroupTask activateTitanTask(long userId) {
        ensureConfsLoaded();
        ViewTimeLimitGroupTask g = loadGroupTask(userId, TASK_TYPE_TITAN);
        pushUpdateToClient(userId);
        return g;
    }

    public void pushUpdateToClient(long userId) {
        try {
            List<ViewTimeLimitGroupTask> active = getOrInitUserGroupTasks(userId);
            CommonResponse.getUpdate(userId).timeLimitGroupTasks = active;
        } catch (Exception e) {
            // Safe when called outside active RPC request context
        }
    }

    public void onMiniGameLevelPassed(UserInfo user) {
        onMiniGameLevelPassed(user, -1);
    }

    /**
     * Advance Titan Plan (taskType=1) aligned with official 1.3.885 DD_FP_TLOZTitanTask & TLOZ_BattlePart_2:
     *   - taskId=1 (target=2): Lv9 -> 1/2, Lv11 -> 2/2
     *   - taskId=2 (target=2): Lv12 -> 2/2 (completes group for reward claim)
     * When stage < 0 (legacy/non-stage callers), falls back to +1 on first incomplete subtask.
     */
    public void onMiniGameLevelPassed(UserInfo user, int stage) {
        if (user == null) return;
        synchronized (Batch2GameplayService.instance.lockFor(user.getId())) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT task_type FROM user_time_limit_group_task WHERE user_id = ? AND task_type = ?",
                new Object[] { user.getId(), TASK_TYPE_TITAN }
            );
            if (rows.isEmpty()) {
                return;
            }
            ViewTimeLimitGroupTask g = loadGroupTask(user.getId(), TASK_TYPE_TITAN);
            if (g.rewardStatus == 3) return;
            boolean progressed = false;
            if (stage > 0) {
                for (ViewTimeLimitTask t : g.tasks) {
                    int desired = t.currentCount;
                    if (t.taskId == 1) {
                        if (stage >= 11) {
                            desired = Math.max(desired, Math.min(t.targetCount, 2));
                        } else if (stage >= 9) {
                            desired = Math.max(desired, Math.min(t.targetCount, 1));
                        }
                    } else if (t.taskId == 2) {
                        if (stage >= 12) {
                            desired = Math.max(desired, t.targetCount);
                        }
                    }
                    if (desired > t.currentCount) {
                        t.currentCount = desired;
                        if (t.currentCount >= t.targetCount) {
                            t.rewardStatus = 2;
                        }
                        progressed = true;
                    }
                }
            } else {
                for (ViewTimeLimitTask t : g.tasks) {
                    if (t.currentCount < t.targetCount) {
                        t.currentCount = Math.min(t.targetCount, t.currentCount + 1);
                        if (t.currentCount >= t.targetCount) {
                            t.rewardStatus = 2;
                        }
                        progressed = true;
                        break;
                    }
                }
            }
            if (progressed) {
                g.rewardStatus = recomputeGroupStatus(g.rewardStatus, g.tasks);
                saveRow(user.getId(), g);
                pushUpdateToClient(user.getId());
            }
        }
    }

    public void operate(UserInfo user, Integer taskTypeObj, Integer taskIdObj, Integer opObj) {
        ensureConfsLoaded();
        int taskType = (taskTypeObj != null && taskTypeObj.intValue() > 0) ? taskTypeObj.intValue() : TASK_TYPE_TITAN;
        int op = (opObj != null) ? opObj.intValue() : 1;

        synchronized (Batch2GameplayService.instance.lockFor(user.getId())) {
            ViewTimeLimitGroupTask g = loadGroupTask(user.getId(), taskType);
            if (op == 1) {
                // Advance specific subtask (or first incomplete subtask)
                if (g.rewardStatus != 3) {
                    for (ViewTimeLimitTask t : g.tasks) {
                        boolean match = (taskIdObj != null && taskIdObj.intValue() > 0)
                            ? (t.taskId == taskIdObj.intValue())
                            : (t.currentCount < t.targetCount);
                        if (match) {
                            t.currentCount = Math.min(t.targetCount, t.currentCount + 1);
                            if (t.currentCount >= t.targetCount) {
                                t.rewardStatus = 2;
                            }
                            break;
                        }
                    }
                    g.rewardStatus = recomputeGroupStatus(g.rewardStatus, g.tasks);
                    saveRow(user.getId(), g);
                }
            } else if (op == 2) {
                // Claim group rewards (DD_FP_TLOZTitanTask.InitGetReward calls ServerAPI:TimeLimitTaskOperate(1, nil, 2))
                Assertion.isTrue(g.rewardStatus != 3, RPCErrorType.ErrorDataError, "泰坦计划奖励已领取");
                g.rewardStatus = recomputeGroupStatus(g.rewardStatus, g.tasks);
                Assertion.isTrue(g.rewardStatus == 2, RPCErrorType.ErrorDataError, "泰坦计划任务尚未全部完成");
                TimeLimitTaskGroupConf gConf = groupConfByType.get(taskType);
                if (gConf != null && gConf.groupRewards != null && !gConf.groupRewards.isEmpty()) {
                    RewardService.getInstance().giveRewards(user, gConf.groupRewards);
                }
                for (ViewTimeLimitTask t : g.tasks) {
                    t.rewardStatus = 3;
                }
                g.rewardStatus = 3;
                saveRow(user.getId(), g);
            } else if (op == 3) {
                // Reset timer/state (admin/QA restart)
                g.createTime = System.currentTimeMillis() / 1000L;
                g.tasks = buildInitialSubtasks(taskType);
                g.rewardStatus = 1;
                saveRow(user.getId(), g);
            }
            pushUpdateToClient(user.getId());
        }
    }
}
