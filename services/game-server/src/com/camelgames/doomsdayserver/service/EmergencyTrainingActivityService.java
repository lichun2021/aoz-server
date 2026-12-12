package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingEventType;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingItemType;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingLog;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingNodeType;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingTaskType;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingTip;
import com.camelgames.doomsdayserver.GameEnums.TaskStatus;
import com.camelgames.doomsdayserver.GameEnums.TipShape;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.PaymentRecord;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityEmergencyTrainingState;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingArmy;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingEffect;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingItem;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingMap;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingNode;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingReport;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingTask;
import com.camelgames.doomsdayserver.bean.oplog.OperateEtActivityLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateEtMapLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateEtTaskLog;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ETGraphConf;
import com.camelgames.doomsdayserver.configs.ETGraphConfManager;
import com.camelgames.doomsdayserver.configs.ETNodeConf;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.TrailBoxConf;
import com.camelgames.doomsdayserver.configs.TrailBuffConf;
import com.camelgames.doomsdayserver.configs.TrailItemConf;
import com.camelgames.doomsdayserver.configs.TrailMonsterConf;
import com.camelgames.doomsdayserver.configs.TrailRandomEventConf;
import com.camelgames.doomsdayserver.configs.TrailRandomEventValueConf;
import com.camelgames.doomsdayserver.configs.TrailRandomEventValueConf.SkillConf;
import com.camelgames.doomsdayserver.configs.TrailSoldierConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode.Response;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEmergencyTrainingTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewETReport;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewEmergencyMonster;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewEmergencyNode;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.EmergencyTrainingStageMailEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.doomsdayserver.service.emergency.ETBombOperator;
import com.camelgames.doomsdayserver.service.emergency.ETSoldierReduceOperator;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

public class EmergencyTrainingActivityService {

    public static EmergencyTrainingActivityService instance;
    protected GameStorageManager gameStorageManager;

    public EmergencyTrainingActivityService() {
        instance = this;
    }

    public void processLogin(UserInfo user) {
        EmergencyTrainingActivityConf currentConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (currentConf == null) {
            return;
        }
        clearExpiredItems(user, currentConf);
    }

    private void clearExpiredItems(UserInfo user, EmergencyTrainingActivityConf currentConf) {
        List<UserEmergencyTrainingItem> items = findItem(user.getId());
        for (UserEmergencyTrainingItem item : items) {
            if (item.getActivityId() != currentConf.id()) {
                delete(item);
            }
        }
    }

    public void onBootstrap() {

    }

    public GameStorageManager getStorageManager() {
        return gameStorageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.gameStorageManager = storageManager;
    }

    public void create(ActivityEmergencyTrainingState activityEmergencyTrainingState) {
        gameStorageManager.create(activityEmergencyTrainingState);
    }

    public void create(UserEmergencyTrainingActivity userEmergencyTrainingActivity) {
        gameStorageManager.create(userEmergencyTrainingActivity);
    }

    public void create(UserEmergencyTrainingTask userEmergencyTrainingTask) {
        gameStorageManager.create(userEmergencyTrainingTask);
    }

    public void delete(ActivityEmergencyTrainingState activityEmergencyTrainingState) {
        gameStorageManager.delete(activityEmergencyTrainingState);
    }

    public void delete(UserEmergencyTrainingActivity userEmergencyTrainingActivity) {
        gameStorageManager.delete(userEmergencyTrainingActivity);
    }

    public void delete(UserEmergencyTrainingTask userEmergencyTrainingTask) {
        gameStorageManager.delete(userEmergencyTrainingTask);
    }

    public void update(ActivityEmergencyTrainingState activityEmergencyTrainingState) {
        gameStorageManager.update(activityEmergencyTrainingState);
    }

    public void update(UserEmergencyTrainingActivity userEmergencyTrainingActivity) {
        gameStorageManager.update(userEmergencyTrainingActivity);
    }

    public void update(UserEmergencyTrainingTask userEmergencyTrainingTask) {
        gameStorageManager.update(userEmergencyTrainingTask);
    }

    public ActivityEmergencyTrainingState getActivityState(long activityId) {
        return gameStorageManager.get(ActivityEmergencyTrainingState.class, activityId);
    }

    public UserEmergencyTrainingActivity findUserActivity(long userId, long activityId) {
        List<UserEmergencyTrainingActivity> userETActivityList = gameStorageManager.query(UserEmergencyTrainingActivity.class, userId);
        return userETActivityList.stream().filter(o -> o.getActivityId() == activityId).findAny().orElse(null);
    }

    public UserEmergencyTrainingActivity findOrCreateUserActivity(long userId, long activityId) {
        UserEmergencyTrainingActivity userAct = findUserActivity(userId, activityId);
        if (userAct == null) {
            EmergencyTrainingActivityConf conf = EmergencyTrainingActivityManager.instance.getConfById(activityId);
            Assertion.isTrue(conf.isLevelValid(userId), RPCErrorType.ErrorCheckCodeLevel, "user %d create et-act level not enough", userId);
            userAct = new UserEmergencyTrainingActivity(userId, activityId);
            userAct.setActionPower(conf.getInitialActionPower());
            userAct.setStartRecoveryTime(Time.nowInt());
            create(userAct);
            clearBattleReport(userId);
        }
        return userAct;
    }

    public List<UserEmergencyTrainingTask> findTaskList(long userId) {
        return gameStorageManager.query(UserEmergencyTrainingTask.class, userId);
    }

    public UserEmergencyTrainingTask findTasks(long userId, long activityId) {
        List<UserEmergencyTrainingTask> userTaskList = findTaskList(userId);
        return userTaskList.stream().filter(tasks -> tasks.getActivityId() == activityId).findAny().orElse(null);
        // UserEmergencyTrainingTask userTask = userTaskList.stream().filter(tasks -> tasks.getActivityId() == activityId).findAny().orElse(null);
        // if (userTask != null) {
        //     long now = Time.nowLong();
        //     if (!Time.isSameDay(now, userTask.getDailyRefreshTime())) {
        //         userTask.setDailyRefreshTime(now);
        //         userTask.setRefreshCount(0);
        //         update(userTask);
        //     }
        //     List<ViewEmergencyTrainingTask> tasks = Lists.newArrayList();
        //     EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getConfById(activityId);
        //     buildAllTaskView(tasks, userTask, activityConf);
        //     任务过期
        //     if (userTask.isExpired(activityConf.getTaskAutoRefreshInterval())) {
        //         userTask.clear();
        //         userTask.setRefreshTime(now);
        //         activityConf.autoRefreshTask(tasks, now, userTask.getHistoryTaskIdMap());
        //         for (ViewEmergencyTrainingTask task : tasks) {
        //             userTask.add(task);
        //         }
        //         update(userTask);
        //         logTask(userId, activityConf.id(), "reset", userTask);
        //     }
        // }
        // return userTask;
    }

    public UserEmergencyTrainingTask findOrCreateTask(long userId, long activityId) {
        UserEmergencyTrainingTask userTask = findTasks(userId, activityId);
        if (userTask == null) {
            userTask = new UserEmergencyTrainingTask(userId, activityId);
            EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getConfById(activityId);
            if (activityConf != null) {
                // 展示所有任务
                for (EmergencyTrainingActivityConf.Task taskConf : activityConf.getTaskMap().values()) {
                    userTask.add(taskConf.toView());
                }
            } else {
                LoggerService.error("user {} create UserEmergencyTrainingTask failed, error activity id {}", userId, activityId);
            }
            create(userTask);
        }
        return userTask;
    }

    // 放弃任务后刷新出一个新的任务
    public ViewEmergencyTrainingTask refreshTask(UserInfo user, int taskId, long activityId) {
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getConfById(activityId);
        UserEmergencyTrainingTask userActTask = findOrCreateTask(user.getId(), activityConf.id());
        int refreshIndex = userActTask.getTaskIdList().indexOf(taskId);
        ViewEmergencyTrainingTask viewTask = activityConf.getTaskConf(taskId).toView();
        viewTask.index = refreshIndex;
        Integer finishCount = userActTask.getHistoryTaskIdMap().getOrDefault(viewTask.id, 0);
        if (finishCount >= activityConf.getTaskConf(viewTask.id).getLimitedCount()) {
            viewTask.state = TaskStatus.unknown.id();
        }
        activityConf.addText(viewTask, user.getLanguage());
        userActTask.update(refreshIndex, viewTask);
        update(userActTask);
        return viewTask;
    }

    public List<ViewEmergencyTrainingTask> buildUserTaskVied(UserInfo user, UserEmergencyTrainingTask userActTask, EmergencyTrainingActivityConf activityConf) {
        List<ViewEmergencyTrainingTask> tasks = Lists.newArrayList();
        buildAllTaskView(tasks, userActTask, activityConf);
        List<ViewEmergencyTrainingTask> rmTasks = Lists.newArrayList();
        for (ViewEmergencyTrainingTask task : tasks) {
            if (task.state == TaskStatus.rewarded.id() && userActTask.getHistoryTaskIdMap().getOrDefault(task.id, 0) >= activityConf.getTaskConf(task.id).getLimitedCount()) {
                rmTasks.add(task);
                continue;
            }
            activityConf.addText(task, user.getLanguage());
        }
        tasks.removeAll(rmTasks);
        return tasks;
    }

    public void buildAllTaskView(List<ViewEmergencyTrainingTask> tasks, UserEmergencyTrainingTask userActTask, EmergencyTrainingActivityConf activityConf) {
        if (tasks == null) {
            return;
        }
        boolean ch = false;
        for (Integer tid : userActTask.getTaskIdList()) {
            EmergencyTrainingActivityConf.Task taskConf = activityConf.getTaskConf(tid);
            // if (userActTask.isState(tid, TaskStatus.rewarded) && userActTask.getHistoryTaskIdMap().getOrDefault(tid, 0) >= taskConf.getLimitedCount()) {
            //     userActTask.changeState(tid, TaskStatus.unknown);
            //     ch = true;
            // }
            ViewEmergencyTrainingTask view = taskConf.toView();
            view.index = userActTask.getTaskIdList().indexOf(tid);
            view.count = userActTask.getCount(tid);
            view.mustTaskId = userActTask.getType(tid);
            // view.expire = userActTask.getRemainingTime(tid, activityConf.getTaskLimitedTime(tid));
            view.acceptTime = userActTask.getAcceptTime(tid);
            view.state = userActTask.getState(tid).id();
            tasks.add(view);
        }
        // if (ch) {
        //     update(userActTask);
        // }
        // for (ViewEmergencyTrainingTask task : tasks) {
        //     task.state = userActTask.getState(task.id).id();
            // 任务过期
            // if (userActTask.isState(task.id, TaskStatus.active) && task.expire <= 0) {
            //     task.state = TaskStatus.unknown.id();
            //     userActTask.changeState(task.id, TaskStatus.unknown);
            //     userActTask.setAcceptTime(task.id, 0L);
            //     update(userActTask);
            //     log(userActTask.getUserId(), EmergencyTrainingLog.EXPIRE_TASK, task.id, 1);
            // }
        // }
    }

    // 今日可领取任务的数量
    public Integer taskRemainingCount(UserEmergencyTrainingTask userActTask, EmergencyTrainingActivityConf activityConf) {
        if (userActTask == null || activityConf == null) {
            return 0;
        }
        return activityConf.getTaskFreeCount() - userActTask.getFreeCountUsed() + userActTask.getBuyCount() - userActTask.getBuyCountUsed();
    }

    public void checkActivityState(CommonActivityConf conf) {
        if (!conf.getBase().isFinished()) {
            ActivityEmergencyTrainingState activityState = getActivityState(conf.id());
            if (activityState == null) {
                activityState = new ActivityEmergencyTrainingState();
                activityState.setActivityId(conf.id());
                activityState.setStartTime(conf.getBase().getBeginTime() * Time.Second);
                activityState.setEndTime(conf.getBase().getEndTime() * Time.Second);
                EmergencyTrainingActivityConf activityConf = (EmergencyTrainingActivityConf) conf;
                List<Integer> mapIdList = activityState.getMapIdList();
                if (mapIdList.isEmpty() || mapIdList.size() < activityConf.getStageNum()) {
                    Integer[] idArr = new Integer[activityConf.getStageNum()];
                    Arrays.fill(idArr, 0);
                    for (Map.Entry<Integer, RandomElementFactory<Integer>> randomConf : activityConf.getStageMapIds().entrySet()) {
                        idArr[randomConf.getKey() - 1] = randomConf.getValue().get();
                    }
                    activityState.setMapIdList(Arrays.asList(idArr));
                }
                create(activityState);
            }
        }
        // 需要的话可以支持更新时间
        // 发奖
        long endTime = conf.getBase().getEndTime() * Time.Second;
        long delay = Math.max(0, endTime - Time.nowLong()) + 5 * Time.Minute;
        LoggerService.debug("EmergencyTrainingActivityService checkActivityState. activity id {} endTime {} delay {}", conf.id(), endTime, delay);
        ScheduleEventManager.instance.submit(new EmergencyTrainingStageMailEvent(conf.getBase().getId(), delay));
    }

    /**
     * 记录任务进度
     *
     * @param type  任务类型
     * @param count 任务数值
     */
    public void recordTask(long userId, EmergencyTrainingTaskType type, int count) {
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            return;
        }
        if (!activityConf.isLevelValid(userId)) {
            return;
        }
        UserEmergencyTrainingTask userActTask = findTasks(userId, activityConf.id());
        if (userActTask == null) {
            return;
        }
        Integer activeTaskId = userActTask.getActiveTask();
        EmergencyTrainingActivityConf.Task taskConf = activityConf.getTaskConf(activeTaskId);
        if (taskConf != null && activityConf.getTaskType(type.id()).equals(taskConf.getTypeId()) && !userActTask.isState(activeTaskId, TaskStatus.unRewarded)) {
            Integer oldCount = userActTask.getCount(activeTaskId);
            count = Math.min(count, taskConf.getTarget() - oldCount);
            if (count > 0) {
                userActTask.addCount(activeTaskId, count);
                update(userActTask);
                LoggerService.debug("record et task. activity id {} user {} taskId {} old count {} add {} new count {}.", activityConf.id(), userId, activeTaskId, oldCount, userActTask.getCount(activeTaskId));
                if (userActTask.getCount(activeTaskId) >= taskConf.getTarget()) {
                    userActTask.changeState(activeTaskId, TaskStatus.unRewarded);
                    userActTask.addHistory(activeTaskId);
                    userActTask.setAcceptTime(activeTaskId, 0L);
                    update(userActTask);
                    log(userId, EmergencyTrainingLog.COMPLETE_TASK, activeTaskId, 1);
                    CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
                    LoggerService.debug("record et task complete. activity id {} user {} taskId {}.", activityConf.id(), userId, activeTaskId);
                }
            }
        }
    }

    // 通关一整个章节
    public void passStage(long userId, int stageId) {
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            LoggerService.debug("user %d pass et stage %d activity is end.", userId, stageId);
            return;
        }
        UserEmergencyTrainingActivity userAct = findOrCreateUserActivity(userId, activityConf.id());
        if (userAct.getCurrentStage() >= stageId) {
            LoggerService.debug("activity id %d user %d already passed et stage %d.", activityConf.id(), userId, stageId);
            return;
        }
        userAct.setCurrentStage(stageId);
        update(userAct);

    }

    public void create(UserEmergencyTrainingMap map) {
        this.gameStorageManager.create(map);
    }

    public void update(UserEmergencyTrainingMap map) {
        this.gameStorageManager.update(map);
    }

    public List<UserEmergencyTrainingMap> findMaps(long userId) {
        return this.gameStorageManager.query(UserEmergencyTrainingMap.class, userId);
    }

    public UserEmergencyTrainingMap findMap(long userId, long activityId) {
        List<UserEmergencyTrainingMap> maps = findMaps(userId);
        return maps.stream().filter(m -> m.getActivityId() == activityId).findAny().orElse(null);
    }

    public UserEmergencyTrainingMap getOrCreateMap(long userId, long activityId) {
        UserEmergencyTrainingMap map = findMap(userId, activityId);
        if (map == null) {
            map = new UserEmergencyTrainingMap(userId, activityId);
            this.create(map);
        }
        return map;
    }

    public void create(UserEmergencyTrainingNode node) {
        this.gameStorageManager.create(node);
    }

    public void update(UserEmergencyTrainingNode node) {
        this.gameStorageManager.update(node);
    }

    public List<UserEmergencyTrainingNode> findNodes(long userId, long activityId, int stageId) {
        return this.gameStorageManager.getDbTool().findBy(UserEmergencyTrainingNode.class, new String[] {"user_id", "activity_id", "stage_id"}, new Object[] {userId, activityId,
                stageId});
    }

    public UserEmergencyTrainingNode findNode(List<UserEmergencyTrainingNode> nodes, int nodeId) {
        return nodes.stream().filter(n -> n.getNodeId() == nodeId).findFirst().orElse(null);
    }

    public List<UserEmergencyTrainingNode> createNodes(UserEmergencyTrainingMap map, int stageId) {
        List<UserEmergencyTrainingNode> nodes = Lists.newArrayList();
        ActivityEmergencyTrainingState state = getActivityState(map.getActivityId());
        int mapId = state.getMapId(stageId);
        ETGraphConf graphConf = ETGraphConfManager.instance.getGraphConfMap().get(mapId);
        LoggerService.debug("EmergencyTrainingActivityService stageId {} mapId {} graphConf {}", stageId, mapId, graphConf != null);
        for (Entry<Integer, ETNodeConf> entry : graphConf.getGraphs().entrySet()) {
            ETNodeConf nodeConf = entry.getValue();
            UserEmergencyTrainingNode node = new UserEmergencyTrainingNode();
            node.setUserId(map.getUserId());
            node.setActivityId(map.getActivityId());
            node.setMid(mapId);
            node.setStageId(stageId);
            node.setNodeId(nodeConf.getId());
            node.setType(nodeConf.getNodeType());
            if (nodeConf.getId() == graphConf.getStart()) {
                map.setLastNodeId(nodeConf.getId());
                map.setLastMapId(stageId);
                node.setPass(true);
            }
            LoggerService.debug("EmergencyTrainingActivityService createNodes getTrailMonsterConfMap {}", ConfigManager.getInstance().getTrailMonsterConfMap().size());
            if (nodeConf.getNodeType() == EmergencyTrainingNodeType.MONSTER) {
                int dataId = nodeConf.getDataGid();
                LoggerService.debug("EmergencyTrainingActivityService createNodes node {} dataId {}", nodeConf.getId(), dataId);
                TrailMonsterConf monsterConf = ConfigManager.getInstance().getTrailMonsterConfMap().get(dataId);
                Map<Integer, Integer> soldiers = monsterConf.randomSoldiers();
                node.addSoldiers(soldiers);
                node.setOriSoldierMap(soldiers);
                node.setEffects(monsterConf.getEffect());
                node.setTitanConfigGid(monsterConf.getTitans());
                node.setWarplaneConfigGid(monsterConf.getWarplane());
                node.setStar(monsterConf.getStar());
                node.setShowPower(monsterConf.getPower());
                Random r = new Random();
                node.setIcon(r.nextInt(GlobalConf.instance.getInitialPic()) + 1);
            }
            this.create(node);
            nodes.add(node);
        }
        map.initMap(stageId);
        this.update(map);
        return nodes;
    }

    public List<Integer> getPassNodeId(List<UserEmergencyTrainingNode> nodes, int stageId) {
        return nodes.stream().filter(n -> n.getStageId() == stageId && n.isPass()).map(UserEmergencyTrainingNode::getNodeId).collect(Collectors.toList());
    }

    public List<UserEmergencyTrainingItem> findItem(long userId) {
        return this.gameStorageManager.query(UserEmergencyTrainingItem.class, userId);
    }

    public List<UserEmergencyTrainingItem> findItem(long userId, long activityId) {
        return findItem(userId).stream().filter(i -> i.getActivityId() == activityId).collect(Collectors.toList());
    }

    public UserEmergencyTrainingItem findItem(long userId, long activityId, int gid, int level) {
        return findItem(userId, activityId).stream().filter(item -> item.getGid() == gid && item.getLevel() == level).findFirst().orElse(null);
    }

    public void create(UserEmergencyTrainingItem item) {
        this.gameStorageManager.create(item);
    }

    public void update(UserEmergencyTrainingItem item) {
        this.gameStorageManager.update(item);
    }

    public void delete(UserEmergencyTrainingItem item) {
        this.gameStorageManager.delete(item);
    }

    public void create(BattleReport report) {
        this.gameStorageManager.create(report);
    }

    public void create(UserEmergencyTrainingReport report) {
        this.gameStorageManager.create(report);
    }

    public ViewEmergencyNode toStatusView(UserEmergencyTrainingNode node, List<Integer> passed) {
        ViewEmergencyNode view = new ViewEmergencyNode();
        view.stageId = node.getStageId();
        view.nodeId = node.getNodeId();
        view.isChallenged = node.isChallenged();
        if (passed.contains(node.getNodeId())) {
            view.status = 2;
        } else if (ETGraphConfManager.instance.isNodeOpen(node.getMid(), node.getNodeId(), passed)) {
            view.status = 1;
        } else {
            view.status = 0;
        }
        return view;
    }

    public ViewEmergencyNode toView(UserEmergencyTrainingNode node, List<Integer> passed) {
        ViewEmergencyNode view = toStatusView(node, passed);
        switch (node.getType()) {
            case MONSTER: {
                ViewUserSimple userView = new ViewUserSimple();
                userView.icon = node.getIcon();
                ViewEmergencyMonster monster = new ViewEmergencyMonster();
                monster.user = userView;
                monster.soldiers = GameUtility.convertMapToIntList(node.getSoldierMap());
                monster.oriSoldierPop = WarriorConfManager.getInstance().getWarriorPopulation(node.getOriSoldierMap());
                monster.effects = GameUtility.convertMapToIntList(node.getEffects());
                if (node.getTitanConfigGid() != null && !node.getTitanConfigGid().isEmpty()) {
                    monster.titanConfigGid = node.getTitanConfigGid();
                }
                if (node.getWarplaneConfigGid() > 0) {
                    monster.warplaneConfigGid = node.getWarplaneConfigGid();
                }
                monster.star = node.getStar();
                monster.showPower = node.getShowPower();
                monster.reduceItemCount = node.getReduceItemCount();
                view.monster = monster;
                break;
            }
            case RANDOM_EVENT: {
                if (node.isPass()) {
                    view.eventType = node.getEventType(0).id();
                }
                break;
            }
        }
        return view;
    }

    public void useItem(UserInfo user, long activityId, Integer gid, Integer level, Integer val1, Integer val2, RPCETUseItem.Response response) {
        TrailItemConf itemConf = ConfigManager.getInstance().getTrailItemConfMap().get(gid);
        Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "user %d et-item gid %d maybe error.", user.getId(), gid);
        Assertion.notNull(itemConf.getLevelConf(level), RPCErrorType.ErrorDataError, "user %d et-item gid %d level %d maybe error.", user.getId(), gid, level);
        EmergencyTrainingItemType itemType = IdEnum.get(EmergencyTrainingItemType.class, itemConf.getType());
        switch (itemType) {
            case BOMB: {
                int stageId = val1;
                int nodeId = val2;
                UserEmergencyTrainingMap map = getOrCreateMap(user.getId(), activityId);
                Assertion.isTrue(map.checkMapOpen(stageId), RPCErrorType.ErrorDataError, "user %d et-item bomb target stage %d not open", user.getId(), stageId);
                List<UserEmergencyTrainingNode> nodes = findNodes(user.getId(), activityId, stageId);
                UserEmergencyTrainingNode node = findNode(nodes, nodeId);
                RPCETChallengeNode.Response nodeResp = new RPCETChallengeNode.Response();
                ETBombOperator operator = new ETBombOperator(node);
                operator.execute(nodeResp);
                response.nodes = nodeResp.nodes;
                response.heroSkills = nodeResp.heroSkills;
                response.rewardSoldiers = nodeResp.rewardSoldiers;
                response.randomEventRewards = nodeResp.randomEventRewards;
                response.randomEventRewardSoldiers = nodeResp.randomEventRewardSoldiers;
                response.randomEventType = nodeResp.randomEventType;
                response.randomEventText1 = nodeResp.randomEventText1;
                response.randomEventText2 = nodeResp.randomEventText2;
                RewardService.getInstance().pay(user, new Reward(gid, level, 1));
                log(node.getUserId(), EmergencyTrainingLog.USE_ITEM, itemType, node.getMid(), node.getNodeId(), gid, 1);
                break;
            }
            case BUFF: {
                int buffGroupId = val1 == null ? 0 : val1;
                UserEmergencyTrainingActivity userAct = findOrCreateUserActivity(user.getId(), activityId);
                if (buffGroupId > 0) {
                    List<Integer> itemEffects = Lists.newArrayList(userAct.getItemEffects());
                    Integer type = itemEffects.remove(0);
                    Assertion.isTrue(EmergencyTrainingItemType.BUFF.id() == type, RPCErrorType.ErrorDataError, "user %d et-item buff type %d error.", user.getId(), type);
                    if (itemEffects.contains(buffGroupId)) {
                        userAct.getItemEffects().clear();
                        update(userAct);
                        List<Integer> buffs = ConfigManager.getInstance().getTrailBuffGroupConfMap().get(buffGroupId).getEffect();
                        UserEmergencyTrainingEffect effect = EmergencyTrainingArmyService.instance.getOrCreateEffect(user.getId(), activityId);
                        effect.addPermanentBuff(buffs);
                        EmergencyTrainingArmyService.instance.update(effect);
                        RewardService.getInstance().pay(user, new Reward(gid, level, 1));
                        response.buffGroups = Lists.newArrayList(buffGroupId);
                        response.effects = effect.getPermanent();
                    }
                } else if (!userAct.getItemEffects().isEmpty()) {
                    List<Integer> itemEffects = Lists.newArrayList(userAct.getItemEffects());
                    Integer type = itemEffects.remove(0);
                    if (type == itemConf.getType()) {
                        response.buffGroups = itemEffects;
                    }
                } else {
                    List<Integer> buffGroups = (List<Integer>) itemConf.getValue(level);
                    userAct.setItemEffects(itemConf.getType(), buffGroups);
                    update(userAct);
                    response.buffGroups = buffGroups;
                }
                break;
            }
            case SOLDIER_INCREASE: {
                RewardService.getInstance().pay(user, new Reward(gid, level, 1));
                List<Integer> addSoldiers = EmergencyTrainingArmyService.instance.addSoldier(user.getId(), activityId, val1, (int) itemConf.getValue(level));
                response.rewardSoldiers = GameUtility.add(response.rewardSoldiers, addSoldiers);
                break;
            }
            case SOLDIER_INCREASE_PREFERENCE: {
                RewardService.getInstance().pay(user, new Reward(gid, level, 1));
                List<Integer> values = (List<Integer>) itemConf.getValue(level);
                int enlargeGid = values.get(0);
                int soldierCount = values.get(1);
                TrailSoldierConf conf = ConfigManager.getInstance().getTrailSoldierConfMap().get(enlargeGid);
                int preference = val1;
                if (preference == 0) {
                    preference = 1;
                }
                Map<Integer, Integer> soldier = conf.randomSoldiers(preference - 1, soldierCount);
                UserEmergencyTrainingArmy army = EmergencyTrainingArmyService.instance.findArmy(user.getId(), activityId);
                army.addSoldiers(soldier);
                EmergencyTrainingArmyService.instance.update(army);
                response.rewardSoldiers = GameUtility.add(response.rewardSoldiers, GameUtility.convertMapToIntList(soldier));
                break;
            }
            case SOLDIER_REDUCTION: {
                int stageId = val1;
                int nodeId = val2;
                RewardService.getInstance().pay(user, new Reward(gid, level, 1));
                UserEmergencyTrainingMap map = getOrCreateMap(user.getId(), activityId);
                Assertion.isTrue(map.checkMapOpen(stageId), RPCErrorType.ErrorDataError, "user %d et-item bomb target stage %d not open", user.getId(), stageId);
                List<UserEmergencyTrainingNode> nodes = findNodes(user.getId(), activityId, stageId);
                UserEmergencyTrainingNode node = findNode(nodes, nodeId);
                ETSoldierReduceOperator operator = new ETSoldierReduceOperator(node, (List<Integer>) itemConf.getValue(level));
                RPCETChallengeNode.Response challengeResponse = new RPCETChallengeNode.Response();
                operator.execute(challengeResponse);
                response.nodes = challengeResponse.nodes;
                log(node.getUserId(), EmergencyTrainingLog.USE_ITEM, itemType, node.getMid(), node.getNodeId(), gid, 1);
                break;
            }
            case BUFF_ENHANCE_FORCE: {
                // int stageId = val1;
                // int nodeId = val2;
                // // stageId和nodeId用于标记此道具可能生效的点位
                // Reward reward = new Reward(gid, level, 1);
                // UserEmergencyTrainingItem item = findItem(user.getId(), activityId, gid, level);
                // Assertion.isTrue(item != null && item.getCount() > 0, "user %d has not enough item %d level %d", user.getId(), gid, level);
                // List<UserEmergencyTrainingNode> nodes = findNodes(user.getId(), activityId, stageId);
                // UserEmergencyTrainingNode node = findNode(nodes, nodeId);
                // if (node.getUseItem().stream().filter(i -> i.getId() == reward.getId() && i.getLevel() == reward.getLevel()).findAny().isPresent()) {
                //     Integer buffGroupId = (Integer) itemConf.getValue(level);
                //     response.buffGroups = Lists.newArrayList(buffGroupId);
                //     break;
                // }
                // Integer buffGroupId = (Integer) itemConf.getValue(level);
                // List<Integer> buffs = ConfigManager.getInstance().getTrailBuffGroupConfMap().get(buffGroupId).getEffect();
                // UserEmergencyTrainingEffect effect = EmergencyTrainingArmyService.instance.getOrCreateEffect(user.getId(), activityId);
                // effect.addTemporary(buffs);
                // EmergencyTrainingArmyService.instance.update(effect);
                // node.setUseItem(reward);
                // update(node);
                // response.buffGroups = Lists.newArrayList(buffGroupId);
                break;
            }
            case BUFF2: {
                RewardService.getInstance().pay(user, new Reward(gid, level, 1));
                Integer preferenceBuffGroupId = (Integer) itemConf.getValue(level);
                TrailBuffConf conf = ConfigManager.getInstance().getTrailBuffConfMap().get(preferenceBuffGroupId);
                UserEmergencyTrainingActivity userAct = EmergencyTrainingActivityService.instance.findUserActivity(user.getId(), activityId);
                int buffGroupId = conf.getRandomBuff(Math.max(0, userAct.getPreference() - 1));
                List<Integer> buffs = ConfigManager.getInstance().getTrailBuffGroupConfMap().get(buffGroupId).getEffect();
                UserEmergencyTrainingEffect effect = EmergencyTrainingArmyService.instance.getOrCreateEffect(user.getId(), activityId);
                effect.addPermanentBuff(buffs);
                EmergencyTrainingArmyService.instance.update(effect);
                response.buffGroups = Lists.newArrayList(buffGroupId);
                break;
            }
        }
        switch (itemType) {
            case BOMB:
            case SOLDIER_INCREASE:
            case SOLDIER_REDUCTION: {
                EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getConfById(activityId);
                UserEmergencyTrainingArmy army = EmergencyTrainingArmyService.instance.findArmy(user.getId(), activityId);
                response.soldiers = GameUtility.convertMapToIntList(army.getSoldierMap());
                response.wounded = GameUtility.convertMapToIntList(army.getWoundedMap());
                int finishTime = EmergencyTrainingArmyService.instance.calcFinishTime(army.getWoundedMap(), activityConf.getRecruitWarriorTimeRate());
                long startCureTime = army.getStartCureTime();
                response.finishCureTime = (int) ((startCureTime + finishTime * Time.Second) / Time.Second);
                response.minCureTime = Math.min(response.finishCureTime, (int) ((startCureTime + activityConf.getCureCollectPopulation() * Time.Second) / Time.Second));
                response.startCureTime = (int) (startCureTime / Time.Second);
                break;
            }
        }
    }

    public void checkAndUseItem(Integer gid, Integer level, UserEmergencyTrainingNode node) {
        if (gid == null || level == null || !node.getType().equals(EmergencyTrainingNodeType.MONSTER)) {
            return;
        }
        TrailItemConf itemConf = ConfigManager.getInstance().getTrailItemConfMap().get(gid);
        long userId = node.getUserId();
        long activityId = node.getActivityId();
        Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "user %d TrailItemConf is null, item %d level %d", userId, gid, level);
        UserEmergencyTrainingItem item = findItem(userId, activityId, gid, level);
        if (item == null || item.getCount() <= 0) {
            LoggerService.debug("user {} has not enough et-item {} level {}", userId, gid, level);
            return;
        }
        // Assertion.isTrue(item != null && item.getCount() > 0, RPCErrorType.ErrorDataError, "user %d has not enough item %d level %d", userId, gid, level);
        Reward reward = new Reward(gid, level, 1);
        if (node.getUseItem().stream().filter(i -> i.getId() == reward.getId() && i.getLevel() == reward.getLevel()).findAny().isPresent()) {
            return;
        }
        node.setUseItem(reward);
        update(node);
        Integer buffGroupId = (Integer) itemConf.getValue(level);
        List<Integer> buffs = ConfigManager.getInstance().getTrailBuffGroupConfMap().get(buffGroupId).getEffect();
        UserEmergencyTrainingEffect effect = EmergencyTrainingArmyService.instance.getOrCreateEffect(userId, activityId);
        effect.addTemporaryBuff(buffs, node);
        EmergencyTrainingArmyService.instance.update(effect);
        LoggerService.debug("user {} use item for enhance force. item gid {} level {} effect is {}", userId, gid, level, GameUtility.convertListToString(buffs));
    }

    public List<Long> getTips(UserInfo user) {
        List<Long> tips = Lists.newArrayList();
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            return tips;
        }
        if (!taskTips(user.getId(), activityConf.id()).isEmpty() || !stageBoxTips(user.getId(), activityConf.id()).isEmpty()) {
            tips.add(activityConf.id());
            tips.add(1L);
            return tips;
        }
        if (!passStageBeginNode(user.getId(), activityConf.id())) {
            // 未通过第一章第一个挑战节点
            tips.add(activityConf.id());
            tips.add(1L);
            return tips;
        }
        return tips;
    }

    private boolean passStageBeginNode(long userId, long activityId) {
        UserEmergencyTrainingActivity userActivity = findUserActivity(userId, activityId);
        if (userActivity != null) {
            return userActivity.getChallengeCount() > 0;
        }
        return false;
    }

    public List<Integer> stageBoxTips(long userId, long activityId) {
        UserEmergencyTrainingMap userMap = findMap(userId, activityId);
        if (userMap == null) {
            return Lists.newArrayList();
        }
        UserEmergencyTrainingActivity userActivity = findUserActivity(userId, activityId);
        if (userActivity == null) {
            return Lists.newArrayList();
        }
        List<Integer> tips = Lists.newArrayList();
        userMap.getMapStatus().forEach((mid, status) -> {
            if (!userActivity.getStageRewardList().contains(mid) && mid <= userActivity.getCurrentStage()) {
                tips.add(mid);
                return;
            }
        });
        return tips;
    }

    public List<Integer> taskTips(long userId, long activityId) {
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getConfById(activityId);
        if (activityConf == null) {
            return Lists.newArrayList();
        }
        Map<Integer, Integer> tips = Maps.newHashMap();
        UserEmergencyTrainingTask userTask = findTasks(userId, activityId);
        if (userTask != null) {
            if (userTask.getStateList().indexOf(TaskStatus.unRewarded.id()) > -1) {
                tips.put(EmergencyTrainingTip.taskRewards.id(), TipShape.box.id());
            }
        }
        return GameUtility.convertMapToIntList(tips);
    }

    public void log(long userId, EmergencyTrainingLog type, int count) {
        OperateEtActivityLog log = OperateLogService.instance.tryCreateEtActivityLog(userId);
        switch (type) {
            case REFRESH_TASK:
                log.setRefreshTaskCount(log.getRefreshTaskCount() + count);
                break;
            case UPGRADE_WARPLANE:
                log.setUpgradeWarplane(log.getUpgradeWarplane() + count);
                break;
            case UPGRADE_TITAN:
                log.setUpgradeTitan(log.getUpgradeTitan() + count);
                break;
        }
        OperateLogService.instance.updateLog(log);
    }

    // 地图操作, 如: 击杀镜像、在点位上使用道具log
    public void log(long userId, EmergencyTrainingLog type, EmergencyTrainingItemType itemType, int mapId, int nodeId, int gid, int count) {
        OperateEtMapLog log = OperateLogService.instance.tryCreateEtMapLog(userId, mapId);
        switch (type) {
            case USE_ITEM:
                log.addItem(nodeId, gid, count);
                if (itemType != null && itemType.equals(EmergencyTrainingItemType.BOMB)) {
                    log.setKillCount(log.getKillCount() + 1);
                }
                break;
            case KILL_MONSTER:
                log.setKillCount(log.getKillCount() + count);
                break;
        }
        OperateLogService.instance.updateLog(log);
    }

    // 任务完成情况统计
    public void log(long userId, EmergencyTrainingLog type, int taskId, int count) {
        OperateEtTaskLog log = OperateLogService.instance.tryCreateEtTaskLog(userId, taskId);
        switch (type) {
            case ACCEPT_TASK:
                log.setAccept(log.getAccept() + count);
                break;
            case COMPLETE_TASK:
                log.setComplete(log.getComplete() + count);
                break;
            case EXPIRE_TASK:
                log.setExpire(log.getExpire() + count);
                break;
            case GIVE_UP_TASK:
                log.setGiveUp(log.getGiveUp() + count);
                break;
        }
        OperateLogService.instance.updateLog(log);
    }

    public void logTask(long userId, long activityId, String oprName, UserEmergencyTrainingTask userTask) {
        try {
            String ids = GameUtility.convertListToString(userTask.getTaskIdList());
            RewardLog log = new RewardLog(Long.valueOf(activityId).intValue(), 0, oprName, ids);
            log.setLogName("etActTask");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("user {} activityId {} add log error. oprName={} soldierMap {}.", userId, activityId, oprName);
        }
    }

    public void logBuff(long userId, long activityId, String desc, List<Integer> buffs, List<Integer> all, UserEmergencyTrainingNode node) {
        try {
            if (node != null) {
                desc += (" " + node.getStageId() + "-" + node.getNodeId());
            }
            RewardLog log = new RewardLog(Long.valueOf(activityId).intValue(), 0, desc, GameUtility.convertListToString(buffs), GameUtility.convertListToString(all));
            log.setLogName("etActBuff");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("user {} activityId {} add log error. type={}, add buffs {}.", userId, activityId, desc, GameUtility.convertListToString(buffs));
        }
    }

    public void logNode(UserEmergencyTrainingNode node) {
        long userId = node.getUserId();
        int activityId = (int) node.getActivityId();
        try {
            RewardLog log = new RewardLog(activityId, node.getMid(), node.getNodeId());
            log.setLogName("etActNode");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("user {} activityId {} add logNode error. node={}", userId, activityId, node.getMid(), node.getNodeId());
        }
    }

    public void recordChallenge(UserEmergencyTrainingNode node) {
        UserEmergencyTrainingActivity userActivity = findUserActivity(node.getUserId(), node.getActivityId());
        if (userActivity != null) {
            userActivity.setChallengeCount(userActivity.getChallengeCount() + 1);
            update(userActivity);
        }
    }

    /**
     * 判断能否触发保底机制，如果没有触发保底，则返回null
     */
    public TrailRandomEventConf breakEvent(UserEmergencyTrainingActivity userActivity, UserEmergencyTrainingNode node) {
        TrailRandomEventConf eventConf = null;
        if (userActivity.getStageMiniSet().contains(node.getStageId())) {
            return eventConf;
        }
        // 玩家已通过的[随机事件]节点
        // Set<UserEmergencyTrainingNode> passedRandomEventNodes = findNodes(node.getUserId(), node.getActivityId(), node.getStageId()).stream()
        //         .filter(n -> n.getType().equals(EmergencyTrainingNodeType.RANDOM_EVENT) && n.isPass())
        //         .collect(Collectors.toSet());
        // 玩家已通过的附带[随机事件]的节点
        List<UserEmergencyTrainingNode> passedNodes = findNodes(node.getUserId(), node.getActivityId(), node.getStageId()).stream()
                .filter(n -> !n.getEventType().isEmpty() && !n.getEventType().contains(EmergencyTrainingEventType.UNKNOWN) && n.isPass())
                .collect(Collectors.toList());
        // isMin是否触发过保底
        boolean isMin = false;
        for (UserEmergencyTrainingNode passedNode : passedNodes) {
            if (passedNode.getEventType().contains(EmergencyTrainingEventType.HERO_SKILL)) {
                isMin = true;
                if (!userActivity.getStageMiniSet().contains(node.getStageId())) {
                    userActivity.addStageMini(node.getStageId());
                }
                update(userActivity);
                LoggerService.debug("user {} already triggers HERO_SKILL event. map {} node {}", userActivity.getUserId(), node.getMid(), node.getNodeId());
                break;
            }
        }
        if (isMin) {
            return eventConf;
        }
        // 本章地图上所有的附带[随机事件]的节点
        Set<Integer> eventNodeIds = ETGraphConfManager.instance.getGraphConfMap().get(node.getMid()).getEventNodeIds();
        eventNodeIds.removeAll(passedNodes.stream().map(UserEmergencyTrainingNode::getNodeId).collect(Collectors.toSet()));
        if (eventNodeIds.size() == 1) {
            // 本章节地图的最后一个随机事件. 触发保底
            eventConf = ConfigManager.getInstance().getTrailRandomEventConfMap().values().stream()
                    .filter(TrailRandomEventConf::isMin)
                    .findFirst().orElse(null);
            userActivity.addStageMini(node.getStageId());
            update(userActivity);
        }
        return eventConf;
    }

    public void randomEvent(Response response, int eventGroupId, UserEmergencyTrainingNode node, ETNodeConf nodeConf) {
        UserEmergencyTrainingActivity userActivity = EmergencyTrainingActivityService.instance.findUserActivity(node.getUserId(), node.getActivityId());
        TrailRandomEventConf eventConf = EmergencyTrainingActivityService.instance.breakEvent(userActivity, node);
        int eventId = 0;
        if (eventConf == null) {
            eventConf = ConfigManager.getInstance().getTrailRandomEventConfMap().get(eventGroupId);
            eventId = eventConf.getEventId(userActivity.getStageMiniSet(), node.getStageId());
            LoggerService.debug("user {} random et event id = {} stage {} node {}", node.getUserId(), eventId, node.getStageId(), node.getNodeId());
        } else {
            eventId = eventConf.getEventId();
            LoggerService.debug("user {} random et break-event id = {} stage {} node {}", node.getUserId(), eventId, node.getStageId(), node.getNodeId());
        }
        randomEvent(response, eventId, node, nodeConf, true);
    }

    public void randomEvent(Response response, int eventId, UserEmergencyTrainingNode node, ETNodeConf nodeConf, boolean fromRandomEventId) {
        if (eventId <= 0) {
            LoggerService.debug("user {} random et randomEvent event id = 0, stage {} node {}", node.getUserId(), node.getStageId(), node.getNodeId());
            return;
        }
        TrailRandomEventValueConf eventValueConf = ConfigManager.getInstance().getTrailRandomEventValueConfMap().get(eventId);
        response.randomEventType = eventValueConf.getType();
        response.randomEventText1 = eventValueConf.getText1();
        response.randomEventText2 = eventValueConf.getText2();
        EmergencyTrainingEventType type = IdEnum.get(EmergencyTrainingEventType.class, eventValueConf.getType());
        switch (type) {
            case HERO_SKILL: {
                // 副官技能
                UserEmergencyTrainingEffect effect = EmergencyTrainingArmyService.instance.getOrCreateEffect(node.getUserId(), node.getActivityId());
                Map<Integer, Integer> userSkills = GameUtility.convertIntListToMap(effect.getHeroSkill());
                List<SkillConf> skillConfs = (List<SkillConf>) eventValueConf.getValue();
                if (userSkills.size() >= skillConfs.size()) {
                    // 走到这里, 可能是配置不符合需求
                    LoggerService.debug("user {} already has all the emergency training hero skills, size={}", node.getUserId(), userSkills.size());
                    break;
                }
                RandomElementFactory<SkillConf> random = new RandomElementFactory<>();
                for (SkillConf skillConf : skillConfs) {
                    if (userSkills.containsKey(skillConf.getGid())) {
                        continue;
                    }
                    random.add(skillConf, skillConf.getWeight());
                }
                SkillConf effects = random.get();
                effect.addHeroSkill(effects.toList(), node);
                EmergencyTrainingArmyService.instance.update(effect);
                response.heroSkills = effects.toList();
                break;
            }
            case ITEM: {
                Integer boxGid = (Integer) eventValueConf.getValue();
                TrailBoxConf conf = ConfigManager.getInstance().getTrailBoxConfMap().get(boxGid);
                List<Reward> rewards = conf.randomBox();
                UserInfo user = AccountService.instance.getUserInfo(node.getUserId());
                RewardService.getInstance().giveRewards(user, rewards);
                response.randomEventRewards = rewards;
                break;
            }
            case SOLDIER_INCREASE: {
                response.randomEventRewardSoldiers = EmergencyTrainingArmyService.instance.addSoldier(node.getUserId(), node.getActivityId(), (int) eventValueConf.getValue());
                break;
            }
            case SOLDIER_REDUCTION: {
                UserEmergencyTrainingArmy army = EmergencyTrainingArmyService.instance.findArmy(node.getUserId(), node.getActivityId());
                int population = 0;
                for (Map.Entry<Integer, Integer> soldier : army.getSoldierMap().entrySet()) {
                    population += soldier.getValue() * WarriorConfManager.getInstance().getWarriorConf(soldier.getKey()).getPopulation();
                }
                int popCount = (int) eventValueConf.getValue();
                if (population > popCount) {
                    response.randomEventRewardSoldiers = EmergencyTrainingArmyService.instance.reduceSoldier(node.getUserId(), node.getActivityId(), popCount);
                    EmergencyTrainingActivityManager.instance.updateCureSoldierTime(node.getUserId());
                } else {
                    // 兵不够扣, 换一个事件
                    UserEmergencyTrainingActivity userActivity = findUserActivity(node.getUserId(), node.getActivityId());
                    TrailRandomEventConf eventConf = EmergencyTrainingActivityService.instance.breakEvent(userActivity, node);
                    if (eventConf != null) {
                        // 触发保底事件会跳到HERO_SKILL分支, 不会发生循环调用
                        LoggerService.debug("user {} random et SOLDIER_REDUCTION break-event id = {} stage {} node {}", node.getUserId(), eventId, node.getStageId(), node.getNodeId());
                        randomEvent(response, eventConf.getEventId(), node, nodeConf, fromRandomEventId);
                        return;
                    }
                    int gid = nodeConf.getDataGid();
                    if (fromRandomEventId) {
                        gid = nodeConf.getRandomEventGroupId();
                    }
                    eventConf = ConfigManager.getInstance().getTrailRandomEventConfMap().get(gid);
                    Map<Integer, Integer> valMap = eventConf.getValMapCopy();
                    // 移除[副官技能]和[减员]的事件, 确保不会发生循环调用
                    Set<Integer> removeEventId = Sets.newHashSet();
                    for (Integer id : valMap.keySet()) {
                        TrailRandomEventValueConf conf = ConfigManager.getInstance().getTrailRandomEventValueConfMap().get(id);
                        EmergencyTrainingEventType eventType = IdEnum.get(EmergencyTrainingEventType.class, conf.getType());
                        if (eventType.equals(EmergencyTrainingEventType.SOLDIER_REDUCTION)
                                || (userActivity.getStageMiniSet().contains(node.getStageId()) && eventType.equals(EmergencyTrainingEventType.HERO_SKILL))) {
                            removeEventId.add(id);
                        }
                    }
                    for (Integer id : removeEventId) {
                        valMap.remove(id);
                    }
                    RandomElementFactory<Integer> randomSubEvent = new RandomElementFactory<>();
                    for (Map.Entry<Integer, Integer> v : valMap.entrySet()) {
                        randomSubEvent.add(v.getKey(), v.getValue());
                    }
                    eventId = randomSubEvent.get();
                    randomEvent(response, eventId, node, nodeConf, fromRandomEventId);
                    return;
                }
                break;
            }
            case EXPANDED_MAP: {
                break;
            }
        }
        node.addEventType(type);
        update(node);
        switch (type) {
            case SOLDIER_INCREASE:
            case SOLDIER_REDUCTION: {
                EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getConfById(node.getActivityId());
                UserEmergencyTrainingArmy army = EmergencyTrainingArmyService.instance.findArmy(node.getUserId(), node.getActivityId());
                response.soldiers = GameUtility.convertMapToIntList(army.getSoldierMap());
                response.wounded = GameUtility.convertMapToIntList(army.getWoundedMap());
                int finishTime = EmergencyTrainingArmyService.instance.calcFinishTime(army.getWoundedMap(), activityConf.getRecruitWarriorTimeRate());
                response.finishCureTime = (int) ((army.getStartCureTime() + finishTime * Time.Second) / Time.Second);
                response.minCureTime = Math.min(response.finishCureTime, (int) ((army.getStartCureTime() + activityConf.getCureCollectPopulation() * Time.Second) / Time.Second));
                response.startCureTime = (int) (army.getStartCureTime() / Time.Second);
                break;
            }
        }
    }

    public void testChoosePreference(UserInfo user, long activityId, long preference, RPCTestAny.Response response) {
        if (preference < 1 || preference > 3) {
            response.result = "选择偏好错误";
            return;
        }
        UserEmergencyTrainingActivity userAct = findUserActivity(user.getId(), activityId);
        if (userAct == null) {
            response.result = "活动数据尚未初始化";
            return;
        }
        userAct.setPreference((int) preference);
        update(userAct);
        response.result = "操作成功";
    }

    public void testAddBuff(UserInfo user, long activityId, int buffId, RPCTestAny.Response response) {
        if (!ConfigManager.getInstance().getTrailBuffGroupConfMap().containsKey(buffId)) {
            response.result = "buffId输入错误";
            return;
        }
        List<Integer> effects = ConfigManager.getInstance().getTrailBuffGroupConfMap().get(buffId).getEffect();
        UserEmergencyTrainingEffect effect = EmergencyTrainingArmyService.instance.getOrCreateEffect(user.getId(), activityId);
        effect.addPermanentBuff(effects);
        EmergencyTrainingArmyService.instance.update(effect);
        response.result = "操作成功";
    }

    public void sendStageRewardMail(long activityId) {
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getConfById(activityId);
        if (activityConf == null) {
            LoggerService.debug("activity id {} EmergencyTrainingActivityConf is null.", activityId);
            return;
        }
        long now = Time.nowLong();
        //     String sql = "SELECT * FROM " + UserCatchFishAct.EntryTableName + " WHERE activity_id = ? AND score > 0 AND LOCATE(?,mail_type) = 0";
        //         List<UserCatchFishAct> userList = storageManager.getDbTool().queryList(sql, UserCatchFishAct.class, new Object[] { aid, mailType.id()});
        String sql = "SELECT * FROM user_et_activity WHERE activity_id = ? AND curr_stage > 0 AND stage_reward_time <= 0";
        List<UserEmergencyTrainingActivity> userActivityList = this.gameStorageManager.getDbTool().queryList(sql, UserEmergencyTrainingActivity.class, new Object[] {activityId});
        for (UserEmergencyTrainingActivity userAct : userActivityList) {
            Set<Integer> stageIds = Sets.newHashSet();
            List<Reward> rewards = Lists.newArrayList();
            for (int stageId = 1; stageId <= userAct.getCurrentStage(); stageId++) {
                if (userAct.getStageRewardList().contains(stageId)) {
                    continue;
                }
                List<Reward> stageRewards = activityConf.getStagePassRewardsMap().get(stageId);
                if (stageRewards == null) {
                    continue;
                }
                rewards = RewardUtil.combine(rewards, stageRewards);
                stageIds.add(stageId);
            }
            userAct.setStageRewardTime(now);
            // update(userAct); 不要用这个去update DbTool获取的数据
            this.gameStorageManager.getDbTool().update(userAct);
            if (!rewards.isEmpty()) {
                Mails.sendEmergencyTrainingStageRewardMail(userAct.getUserId(), activityId, rewards, stageIds);
                LoggerService.debug("EmergencyTraining activity id {} user {} sendStageRewardMail stage id: {}", activityId, userAct.getUserId(), GameUtility.convertListToString(stageIds));
            }
        }
    }

    public UserEmergencyTrainingReport createBattleReport(long userId, long activityId, int stageId, int nodeId, int star, boolean win,
                                                          Map<Long, Map<Integer, Integer>> surviveSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
                                                          Map<Long, Map<Integer, Integer>> deadSoliderMap, Map<Long, Map<Integer, Integer>> killSoldierMap, int fightTime,
                                                          int itemId, long playbackId) {
        UserEmergencyTrainingReport report = new UserEmergencyTrainingReport();
        report.setUserId(userId);
        report.setActivityId(activityId);
        report.setStageId(stageId);
        report.setNodeId(nodeId);
        report.setStar(star);
        report.setWin(win);
        report.setTimestamp(fightTime);
        report.setPlayBackId(playbackId);
        report.setItemId(itemId);
        for (long uid : surviveSoldierMap.keySet()) {
            int pop = WarriorConfManager.getInstance().getWarriorPopulationIncludeTitan(surviveSoldierMap.get(uid));
            if (uid == userId) {
                report.setAtkSurvive(pop);
            } else {
                report.setDefSurvive(pop);
            }
        }
        for (long uid : killSoldierMap.keySet()) {
            int pop = killSoldierMap.get(uid).values().stream().mapToInt(Integer::intValue).sum();
            if (uid == userId) {
                report.setAtkKill(pop);
            } else {
                report.setDefKill(pop);
            }
        }
        for (long uid : woundedSoliderMap.keySet()) {
            int pop = WarriorConfManager.getInstance().getWarriorPopulationIncludeTitan(woundedSoliderMap.get(uid));
            if (uid == userId) {
                report.setAtkWound(pop);
            } else {
                report.setDefWound(pop);
            }
        }
        for (long uid : deadSoliderMap.keySet()) {
            int pop = WarriorConfManager.getInstance().getWarriorPopulationIncludeTitan(deadSoliderMap.get(uid));
            if (uid == userId) {
                report.setAtkDead(pop);
            } else {
                report.setDefDead(pop);
            }
        }
        EmergencyTrainingActivityService.instance.create(report);
        return report;
    }

    public List<UserEmergencyTrainingReport> findReports(long userId) {
        return this.gameStorageManager.query(UserEmergencyTrainingReport.class, userId);
    }

    public List<UserEmergencyTrainingReport> findReports(long userId, long activityId) {
        return findReports(userId).stream().filter(r -> r.getActivityId() == activityId).collect(Collectors.toList());
    }

    public List<ViewETReport> queryReport(long userId, long activityId, int stage) {
        List<ViewETReport> lst = new ArrayList<>();
        String sql = "select * from " + UserEmergencyTrainingReport.EntryTableName + " where user_id = ? and activity_id=? and stage_id=? order by timestamp desc";
        List<UserEmergencyTrainingReport> reports = gameStorageManager.getDbTool().queryList(sql, UserEmergencyTrainingReport.class, new Object[] {userId, activityId, stage});
        for (UserEmergencyTrainingReport report : reports) {
            lst.add(report.toView());
        }
        return lst;
    }

    public void clearBattleReport(long userId) {
        String sql = "delete from " + UserEmergencyTrainingReport.EntryTableName + " where user_id = ?";
        gameStorageManager.getDbTool().executeUpdate(sql, new Object[] {userId});
    }

    public void refreshActionPower(UserInfo user) {
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            return;
        }
        UserEmergencyTrainingActivity info = findUserActivity(user.getId(), activityConf.id());
        if (info == null) {
            return;
        }
        if (Time.nowInt() < info.getStartRecoveryTime() + activityConf.getActionPowerCd()) {
            return;
        }
        int count = (Time.nowInt() - info.getStartRecoveryTime()) / activityConf.getActionPowerCd();
        info.setActionPower(info.getActionPower() + count);
        info.setStartRecoveryTime(info.getStartRecoveryTime() + count * activityConf.getActionPowerCd());
        this.update(info);
        CommonResponse.getUpdate(user.getId()).etActionPower = info.getActionPower();
        CommonResponse.getUpdate(user.getId()).etStartRecoveryTime = info.getStartRecoveryTime();
    }

    public void clearPaymentRecord(long userId, long activityId) {
        String sql = "delete from " + PaymentRecord.EntryTableName + " where user_id = ? and package_activity = ? and `type` = ?";
        gameStorageManager.getDbTool().executeUpdate(sql, new Object[] {userId, activityId, GameEnums.PaymentType.emergencyTraining.id()});
    }
}
