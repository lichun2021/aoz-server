package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MonopolyMailType;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyActInfo;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf.MonopolyMapNode;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf.MonopolyNodeType;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf.MonopolyTask;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf.MonopolyTaskStatus;
import com.camelgames.doomsdayserver.bean.activity.user.UserMonopolyActInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.monopoly.ViewMonopolyMap;
import com.camelgames.doomsdayserver.messagepack.messages.view.monopoly.ViewMonopolyNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.monopoly.ViewMonopolyStage;
import com.camelgames.doomsdayserver.messagepack.messages.view.monopoly.ViewMonopolyTask;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.MonopolyManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class MonopolyService {
    public static MonopolyService instance;

    public MonopolyService() {
        instance = this;
    }

    private GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public UserMonopolyActInfo getOrCreateActInfo(long userId, long activityId) {
        UserMonopolyActInfo info = ActivityService.instance.getUserActivityByActivityId(UserMonopolyActInfo.class, userId, activityId);
        if (info == null) {
            info = new UserMonopolyActInfo();
            info.setUserId(userId);
            info.setActivityId(activityId);
            info.setEnterTime(Time.nowLong());
            info.setHits(Lists.newArrayList(1));
            info.setNodeId(1);
            info.setTurn(1);
            ActivityService.instance.create(info);
            // 首次进活动赠送一个骰子
            UserInfo user = AccountService.instance.getUserInfo(userId);
            RewardService.getInstance().giveReward(user, GlobalType.monopolyNormalDice.id(), 1);
        }
        return info;
    }

    public MonopolyActInfo getOrCreateMonopolyActInfo(long activityId) {
        MonopolyActInfo info = storageManager.get(MonopolyActInfo.class, activityId);
        if (info == null) {
            info = new MonopolyActInfo();
            info.setActId(activityId);
            storageManager.create(info);
        }
        return info;
    }

    public ViewMonopolyMap getMapView(UserMonopolyActInfo info, List<MonopolyMapNode> nodes, MonopolyConf conf) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(info.getUserId());
        ViewMonopolyMap map = new ViewMonopolyMap();
        if (nodes != null) {
            for (MonopolyMapNode node : nodes) {
                ViewMonopolyNode view = new ViewMonopolyNode();
                view.id = node.getNid();
                view.type = node.getType().id();
                view.rewards = node.getRewards();
                if (node.getType() == MonopolyNodeType.Task) {
                    MonopolyTask taskConf = conf.getTasks().get(node.getNodeId());
                    ViewMonopolyTask taskView = new ViewMonopolyTask();
                    taskView.target = taskConf.getTarget();
                    taskView.detail = conf.getBase().getl10nText(String.valueOf(taskConf.getType()), user.getLanguage());
                    view.task = taskView;
                }
                map.nodes.add(view);
            }
        }
        map.hits = info.getHits();
        return map;
    }

    public List<ViewMonopolyTask> getTaskViews(MonopolyConf conf, UserMonopolyActInfo info) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(info.getUserId());
        List<ViewMonopolyTask> tasks = Lists.newArrayList();
        for (int nodeId : info.getTasks().keySet()) {
            int count = info.getTasks().get(nodeId);
            MonopolyTask taskConf = conf.getTasks().get(nodeId);
            int status = info.getStatus().getOrDefault(nodeId, 0);
            if (status == MonopolyTaskStatus.notFinish.id() && MonopolyMapNode.getCid(nodeId) == info.getTurn()) {
                ViewMonopolyTask view = getTaskView(conf, nodeId, count, status, user.getLanguage());
                tasks.add(view);
            }
        }
        return tasks;
    }

    public ViewMonopolyTask getTaskView(MonopolyConf conf, int nodeId, int count, int status, GameLanguage lan) {
        MonopolyTask taskConf = conf.getTasks().get(nodeId);
        ViewMonopolyTask view = new ViewMonopolyTask();
        view.id = nodeId;
        view.type = taskConf.getType();
        view.target = taskConf.getTarget();
        view.count = count;
        if (status == MonopolyTaskStatus.finish.id()) {
            view.status = RewardStatus.received.id();
        } else if (status == MonopolyTaskStatus.giveUp.id()){
            view.status = RewardStatus.giveUp.id();
        } else {
            view.status = count < taskConf.getTarget() ? RewardStatus.locked.id() : RewardStatus.notReceived.id();
        }
        view.rewards = taskConf.getRewards();
        view.jump = taskConf.getJump();
        view.detail = conf.getBase().getl10nText(String.valueOf(taskConf.getType()), lan);
        return view;
    }


    public List<Integer> getBuffView(UserMonopolyActInfo info) {
        List<Integer> buff = Lists.newArrayList();
        if (info.getBuff().size() > 0) {
            for (Entry<Integer, Integer> entry : info.getBuff().entrySet()) {
                buff.add(entry.getKey());
                buff.add(entry.getValue());
            }
        }
        return buff;
    }

    public List<ViewMonopolyStage> getStageView(UserMonopolyActInfo info, MonopolyConf conf) {
        Set<Integer> newTipsSet = conf.getNewTipsSet();
        List<ViewMonopolyStage> views = Lists.newArrayList();
        Map<Integer, List<Reward>> stageRewards = conf.getPointRewards();
        for (int point : stageRewards.keySet()) {
            List<Reward> rewards = stageRewards.get(point);
            ViewMonopolyStage view = new ViewMonopolyStage();
            view.point = point;
            view.rewards = rewards;
            if (info.getScore() < point) {
                view.status = RewardStatus.locked.id();
            } else {
                int status = info.getStageStatus().getOrDefault(point, 0);
                if (status == 0) {
                    view.status = RewardStatus.notReceived.id();
                } else {
                    view.status = RewardStatus.received.id();
                }
            }
            if (conf.isShowNewTip() && newTipsSet.contains(point)) {
                view.isNew = !info.getFinishNewTips().contains(point);
            } else {
                view.isNew = false;
            }
            views.add(view);
        }
        return views;
    }

    public int getStageRewardCount(long userId, MonopolyConf conf) {
        if (conf == null) {
            return 0;
        }
        int count = 0;
        UserMonopolyActInfo info = this.getOrCreateActInfo(userId, conf.getBase().getId());
        Map<Integer, List<Reward>> stageRewards = conf.getPointRewards();
        for (int point : stageRewards.keySet()) {
            if (info.getScore() >= point) {
                int status = info.getStageStatus().getOrDefault(point, 0);
                if (status == 0) {
                    count++;
                }
            }
        }
        return count;
    }

    public int getUnFinishTaskCount(long userId, MonopolyConf conf) {
        if (conf == null) {
            return 0;
        }
        int count = 0;
        UserMonopolyActInfo info = this.getOrCreateActInfo(userId, conf.getBase().getId());
        for (int nodeId : info.getTasks().keySet()) {
            if (MonopolyMapNode.getCid(nodeId) == info.getTurn()) {
                int status = info.getStatus().getOrDefault(nodeId, 0);
                if (status == MonopolyTaskStatus.notFinish.id()) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * 普通骰子roll点
     * @param nodes
     * @param nid 当前在的位置 从0开始
     * @return
     */
    public int getRoll(List<MonopolyMapNode> nodes, int nid) {
        int maxCount = 6;
        RandomElementFactory<Integer> factory = new RandomElementFactory<>();
        int number = 0;
        while (maxCount > 0) {
            number++;
            nid = (nid + 1) % nodes.size();
            MonopolyMapNode node = nodes.get(nid);
            factory.add(number, node.getWeight());
            maxCount--;
        }
        return factory.get();
    }

    public void logReward(long userId, int gid, int level, int count, String logName, String... params) {
        RewardLog log = new RewardLog(gid, level, count, params);
        log.setLogName(logName);
        RequestContext.addRewardLog(userId, log);
    }

    public void recordTask(long userId, TaskTypeEnum type, int count) {
        MonopolyConf conf = MonopolyManager.instance.getCurrentActivityConf();
        if (conf == null) {
            return;
        }
        UserMonopolyActInfo info = this.getOrCreateActInfo(userId, conf.getBase().getId());
        Map<Integer, Integer> tasks = info.getTasks();
        for (int nodeId : tasks.keySet()) {
            int tcount = tasks.get(nodeId);
            MonopolyTask taskConf = conf.getTasks().get(nodeId);
            if (taskConf.getType() != type.id()) {
                continue;
            }
            int status = info.getStatus().getOrDefault(nodeId, 0);
            if (status == MonopolyTaskStatus.notFinish.id() && MonopolyMapNode.getCid(nodeId) == info.getTurn()) {
                if (tcount < taskConf.getTarget()) {
                    tasks.put(nodeId, Math.min(tcount + count, taskConf.getTarget()));
                    if (tcount + count >= taskConf.getTarget()) {
                        logReward(userId, nodeId, 0, 0, "monopoly_task_finished");
                    }
                }
            }
        }
        ActivityService.instance.update(info);
    }

    public List<UserMonopolyActInfo> getUserMonopolyActInfo(long activityId) {
        return storageManager.getDbTool().queryList("select * from " + UserMonopolyActInfo.EntryTableName + " where activity_id=?;",
                UserMonopolyActInfo.class, new Object[] { activityId });
    }

    public void settleActivity(long activityId) {
        MonopolyConf conf = MonopolyManager.instance.getActivityConf(activityId);
        if (conf == null) {
            return;
        }
        List<UserMonopolyActInfo> lst = getUserMonopolyActInfo(activityId);
        int count = 0;
        for (UserMonopolyActInfo info : lst) {
            long userId = info.getUserId();
            int score = info.getScore();
            Map<Integer, Integer> tasks = info.getTasks();
            Map<Integer, Integer> status = info.getStatus();
            Map<Integer, Integer> stageStatus = info.getStageStatus();
            List<Reward> rewards = Lists.newArrayList();
            for (int nodeId : tasks.keySet()) {
                if (MonopolyMapNode.getCid(nodeId) == info.getTurn() && status.getOrDefault(nodeId, 0) == 0) {
                    int taskCount = tasks.getOrDefault(nodeId, 0);
                    MonopolyTask taskConf = conf.getTasks().get(nodeId);
                    if (taskCount >= taskConf.getTarget()) {
                        rewards = RewardUtil.combine(rewards, taskConf.getRewards());
                        status.put(nodeId, 1);
                    }
                }
            }
            Map<Integer, List<Reward>> stageRewards = conf.getPointRewards();
            for (int point : stageRewards.keySet()) {
                if (score >= point && stageStatus.getOrDefault(point, 0) == 0) {
                    rewards = RewardUtil.combine(rewards, stageRewards.get(point));
                    stageStatus.put(point, 1);
                }
            }
            if (rewards.size() > 0) {
                LoggerService.debug("MonopolyActivitySettleEvent send mail to user {} rewards {}", userId, rewards);
                sendSettleMail(userId, conf, rewards);
                ActivityService.instance.update(info);
                count++;
            }
        }
        LoggerService.debug("MonopolyActivitySettleEvent send mail total count {}", count);
    }

    public void sendSettleMail(long userId, MonopolyConf conf, List<Reward> rewards) {
        long activityId = conf.getBase().getId();
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        String title = conf.getBase().getContent3("101", wu.getLanguage());
        String content = conf.getBase().getContent3("102", wu.getLanguage());
        Mails.sendMonopolyMail(MonopolyMailType.Settle, userId, activityId, rewards, title, content);
    }

    public void removeNewTips(long userId, List<Integer> removeIds) {
        MonopolyConf conf = MonopolyManager.instance.getCurrentActivityConf();
        if (conf != null && conf.isShowNewTip()) {
            UserMonopolyActInfo userAct = getOrCreateActInfo(userId, conf.id());
            Set<Integer> newTipsSet = conf.getNewTipsSet();
            Set<Integer> finishNewTips = userAct.getFinishNewTips();
            for (Integer removeId : removeIds) {
                if (newTipsSet.contains(removeId)) {
                    finishNewTips.add(removeId);
                }
            }
            getStorageManager().update(userAct);
        }
    }
}
