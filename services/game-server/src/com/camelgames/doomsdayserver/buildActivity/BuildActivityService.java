package com.camelgames.doomsdayserver.buildActivity;

import com.camelgames.doomsdayserver.GameEnums.BuildActivityMailType;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActUserBuildLog;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActUserShop;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActUserTask;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf.BuildActivityShop;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf.BuildActivityTask;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf.PageStatus;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf.RankRewardConf;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildAct;
import com.camelgames.doomsdayserver.buildActivity.schedules.BuildActUpdateCrossUserInfoEvent;
import com.camelgames.doomsdayserver.buildActivity.schedules.LoadBuildActivityInitDataEvent;
import com.camelgames.doomsdayserver.buildActivity.schedules.UpdateBuildActivityEvent;
import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityShopItem;
import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityShopPage;
import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityStage;
import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityTaskItem;
import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityTaskPage;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity.RPCBuildActivityUpdateUserInfo;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.activity.common.BuildActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;

public class BuildActivityService {
    public static BuildActivityService instance = new BuildActivityService();

    protected GameStorageManager storageManager;

    public BuildActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void onBootstrap() {
        BuildActivityDataManager.instance.loadInitData();
        ScheduleEventManager.instance.submitWithFixedDelay(new LoadBuildActivityInitDataEvent(), Time.Minute,
                Time.Minute);
//        ScheduleEventManager.instance.submitWithFixedDelay(new BuildActRankTickerEvent(), Time.Minute, Time.Minute * 10);
        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateBuildActivityEvent(), Time.Minute, Time.Minute);
    }

    public void updateCrossUserInfo(UserInfo user) {
        RPCBuildActivityUpdateUserInfo.Request r = new RPCBuildActivityUpdateUserInfo.Request();
        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        if (wu != null) {
            r.userId = wu.getId();
            r.name = wu.getName();
            r.serverId = wu.getFromServerId();
            r.systemIcon = wu.getSystemIcon();
            r.customIcon = wu.getCustomIcon();
            r.iconBox = wu.getIconBox();
            if (wu.hasAlliance()) {
                WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
                if (wa != null) {
                    r.allianceName = wa.getName();
                    r.allianceShortName = wa.getShortName();
                }
            }
        }

        BuildActUpdateCrossUserInfoEvent ent = new BuildActUpdateCrossUserInfoEvent(Time.Second * 3, user.getId(), r);
        if (ScheduleEventManager.instance.hasFuture(ent.getId())) {
            return;
        }
        ScheduleEventManager.instance.submit(ent);

    }

    public BuildActUserShop getUserShop(long userId, long actId) {
        List<BuildActUserShop> shops = this.storageManager.query(BuildActUserShop.class, userId);
        for (BuildActUserShop s : shops) {
            if (s.getActId() == actId) {
                return s;
            }
        }
        return null;
    }

    public BuildActUserShop getOrCreateUserShop(long userId, long actId) {
        BuildActUserShop shop = getUserShop(userId, actId);
        if (shop == null) {
            shop = new BuildActUserShop();
            shop.setUserId(userId);
            shop.setActId(actId);
            shop.setBuyCount(Maps.newHashMap());
            this.storageManager.create(shop);
            // 首次进入活动发送一个道具
            UserInfo user = AccountService.instance.getUserInfo(userId);
            RewardService.getInstance().giveReward(user, GlobalType.buildActivityCoin.id(), 1);
        }
        return shop;
    }

    public void update(BuildActUserShop shop) {
        this.storageManager.update(shop);
    }

    public BuildActUserTask getUserTask(long userId, long actId) {
        List<BuildActUserTask> tasks = this.storageManager.query(BuildActUserTask.class, userId);
        for (BuildActUserTask t : tasks) {
            if (t.getActId() == actId) {
                return t;
            }
        }
        return null;
    }

    public BuildActUserTask getOrCreateUserTask(long userId, long actId) {
        BuildActUserTask task = getUserTask(userId, actId);
        if (task == null) {
            task = new BuildActUserTask();
            task.setUserId(userId);
            task.setActId(actId);
            BuildActivityConf conf = BuildActivityManager.instance.getActivityConf(actId);
            Map<Integer, Integer> pageReward = Maps.newHashMap();
            pageReward.put(conf.getMinTaskPage(), PageStatus.open.id());
            task.setPageReward(pageReward);
            Map<Integer, Integer> userTasks = Maps.newHashMap();
            List<BuildActivityTask> taskConfs = conf.getTaskConfs().get(conf.getMinTaskPage());
            for (BuildActivityTask taskConf : taskConfs) {
                if (taskConf.getType() == TaskTypeEnum.LOGIN.id()) {
                    userTasks.put(taskConf.getId(), 1);
                } else if (taskConf.getType() == TaskTypeEnum.USE_TITAN_EQUIP_MATERIAL.id()) {
                    if (TitanService.instance.titanEquipPartMax(userId)) {
                        userTasks.put(taskConf.getId(), taskConf.getTarget());
                    }
                } else if (taskConf.getType() == TaskTypeEnum.USE_TITAN_XP.id()) {
                    if (TitanService.instance.titanLevelMax(userId)) {
                        userTasks.put(taskConf.getId(), taskConf.getTarget());
                    }
                }
            }
            task.setTasks(userTasks);
            task.setTaskReward(Maps.newHashMap());
            this.storageManager.create(task);
        }
        return task;
    }

    public void update(BuildActUserTask task) {
        this.storageManager.update(task);
    }

    public void recordTask(long userId, TaskTypeEnum type, int count) {
        recordTask(userId, type, count, 0);
    }

    public void recordTask(long userId, TaskTypeEnum type, int count, int gid) {
        BuildAct act = BuildActivityDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        LoggerService.debug("BuildActivityService recordTask act id : {}", act.getActId());
        BuildActivityConf conf = act.getActConf();
        BuildActUserTask userTask = this.getOrCreateUserTask(userId, act.getActId());
        Map<Integer, Integer> tasks = userTask.getTasks();
        for (int page : conf.getTaskConfs().keySet()) {
            if (userTask.getPageReward().getOrDefault(page, PageStatus.close.id()) == PageStatus.open.id()) {
                List<BuildActivityTask> taskConfs = conf.getTaskConfs().get(page);
                boolean finish = true;
                for (BuildActivityTask taskConf : taskConfs) {
                    if (taskConf.getType() == type.id()) {
                        if (type == TaskTypeEnum.GET_ITEM && taskConf.getTargetId() != gid) {
                            continue;
                        }
                        boolean taskChange = false;
                        if (!tasks.containsKey(taskConf.getId())) {
                            tasks.put(taskConf.getId(), Math.min(count, taskConf.getTarget()));
                            taskChange = true;
                        } else if (tasks.get(taskConf.getId()) < taskConf.getTarget()) {
                            tasks.put(taskConf.getId(), Math.min(taskConf.getTarget(), tasks.get(taskConf.getId()) + count));
                            taskChange = true;
                        }
                        if (taskChange && taskConf.getTarget() == tasks.get(taskConf.getId())) {
                            logReward(userId, taskConf.getId(), taskConf.getType(), 1, "build_activity_task_finish");
                        }
                    }
                    if (!tasks.containsKey(taskConf.getId()) || tasks.get(taskConf.getId()) < taskConf.getTarget()) {
                        finish = false;
                    }
                }
                if (finish) {
                    userTask.getPageReward().put(page, PageStatus.reward.id());
                    if (page + 1 <= conf.getMaxTaskPage()) {
                        userTask.getPageReward().put(page + 1, PageStatus.open.id());
                        List<BuildActivityTask> nextTaskConfs = conf.getTaskConfs().get(page + 1);
                        for (BuildActivityTask nextTaskConf : nextTaskConfs) {
                            if (nextTaskConf.getType() == TaskTypeEnum.USE_TITAN_EQUIP_MATERIAL.id()) {
                                if (TitanService.instance.titanEquipPartMax(userId)) {
                                    tasks.put(nextTaskConf.getId(), nextTaskConf.getTarget());
                                }
                            } else if (nextTaskConf.getType() == TaskTypeEnum.USE_TITAN_XP.id()) {
                                if (TitanService.instance.titanLevelMax(userId)) {
                                    tasks.put(nextTaskConf.getId(), nextTaskConf.getTarget());
                                }
                            }
                        }
                    }
                    logReward(userId, page, 0, 1, "build_activity_task_page_finish");
                }
                break;
            }
        }
        this.storageManager.update(userTask);
        CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
    }

    public void processLogin(UserInfo userInfo) {
        recordTask(userInfo.getId(), TaskTypeEnum.LOGIN, 1);
    }

    public void sendPersonalRankMail(BuildActivityConf conf) {
        List<ViewUserSimple> userRanks = BuildActivityDbToolManager.instance.queryRank(conf.getBase().getId(),
                conf.getServerGroupMap().get(ConstantConfig.server_id), conf.getPersonalRankMax(), conf.getRankLimit(), false);
        List<RankRewardConf> rankConfs = conf.getPersonalRankRewards();
        for (int i = 0; i < userRanks.size(); i++) {
            ViewUserSimple user = userRanks.get(i);
            if (WorldUserManager.getInstance().isLocalUser(user.id)) {
                for (RankRewardConf rankConf : rankConfs) {
                    if (rankConf.isCurrentReward(user.commonRankIndex)) {
                        List<Reward> rewards = rankConf.getRewards();
                        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.id);
                        if (wu != null && wu.isLocalUser()) {
                            String title = conf.getBase().getContent3("200", wu.getLanguage());
                            String content = conf.getBase().getl10nTextNull("201", wu.getLanguage(),
                                    user.commonRankIndex);
                            Mails.sendBuildActivityMail(BuildActivityMailType.PersonalRank, user.id,
                                    conf.getBase().getId(), rewards, user.commonRankIndex, title, content);
                        }
                        break;
                    }
                }
            }
        }
    }

    public void sendUnrecieveTaskRewardMail(BuildActivityConf conf) {
        List<BuildActUserTask> userTasks = this.storageManager.getDbTool().getList(
                "select * from " + BuildActUserTask.EntryTableName + " where act_id = ?",
                new Object[] { conf.getBase().getId() }, BuildActUserTask.class);
        if (userTasks == null || userTasks.size() == 0) {
            return;
        }
        Map<Integer, List<Reward>> pageReward = conf.getTaskPageRewards();
        Map<Integer, BuildActivityTask> taskConfs = conf.getTaskGidConfs();
        Map<Long, List<Reward>> userRewards = Maps.newHashMap();
        for (BuildActUserTask userTask : userTasks) {
            List<Reward> rewards = Lists.newArrayList();
            Map<Integer, Integer> pageStatus = userTask.getPageReward();
            for (int page : pageStatus.keySet()) {
                int status = pageStatus.get(page);
                if (status == PageStatus.reward.id()) {
                    List<Reward> realReward = Lists.newArrayList();
                    List<Reward> pr = pageReward.get(page);
                    for (Reward r : pr) {
                        if (r.getId() == GlobalType.buildActivityCoin.id() || r.getId() == GlobalType.buildActivityShopCoin.id()) {
                            realReward.add(new Reward(GlobalType.itemExpiredBox.id(), 0, r.getCount()));
                        } else {
                            realReward.add(r);
                        }
                    }
                    rewards = RewardUtil.combine(rewards, realReward);
                    pageStatus.put(page, PageStatus.finish.id());
                }
            }
            Map<Integer, Integer> tasks = userTask.getTasks();
            Map<Integer, Integer> taskRewards = userTask.getTaskReward();
            for (int gid : tasks.keySet()) {
                BuildActivityTask taskConf = taskConfs.get(gid);
                if (tasks.get(gid) >= taskConf.getTarget() && taskRewards.getOrDefault(gid, 0) == 0) {
                    List<Reward> tr = taskConf.getRewards();
                    List<Reward> realReward = Lists.newArrayList();
                    for (Reward r : tr) {
                        if (r.getId() == GlobalType.buildActivityCoin.id() || r.getId() == GlobalType.buildActivityShopCoin.id()) {
                            realReward.add(new Reward(GlobalType.itemExpiredBox.id(), 0, r.getCount()));
                        } else {
                            realReward.add(r);
                        }
                    }
                    rewards = RewardUtil.combine(rewards, realReward);
                    taskRewards.put(gid, 1);
                }
            }
            if (rewards.size() > 0) {
                this.update(userTask);
                userRewards.put(userTask.getUserId(), rewards);
            }
        }
        List<BuildActUserShop> shops = this.storageManager.getDbTool().getList(
                "select * from " + BuildActUserShop.EntryTableName + " where act_id = ?",
                new Object[] { conf.getBase().getId() }, BuildActUserShop.class);
        Map<Integer, List<Reward>> stageRewards = conf.getScoreRewards();
        for (BuildActUserShop shop : shops) {
            Map<Integer, Integer> stageStatus = shop.getStageStatus();
            int score = shop.getScore();
            List<Reward> rewards = Lists.newArrayList();
            for (int cScore : stageRewards.keySet()) {
                if (score >= cScore && stageStatus.getOrDefault(cScore, 0) == 0) {
                    rewards = RewardUtil.combine(rewards, stageRewards.get(cScore));
                    stageStatus.put(cScore, 1);
                }
            }
            if (rewards.size() > 0) {
                this.update(shop);
                if (userRewards.containsKey(shop.getUserId())) {
                    rewards = RewardUtil.combine(rewards, userRewards.get(shop.getUserId()));
                }
                userRewards.put(shop.getUserId(), rewards);
            }
        }
        for (Entry<Long, List<Reward>> entry : userRewards.entrySet()) {
            long userId = entry.getKey();
            List<Reward> rewards = entry.getValue();
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu != null && wu.isLocalUser()) {
                String title = conf.getBase().getContent3("100", wu.getLanguage());
                String content = conf.getBase().getContent3("101", wu.getLanguage());
                Mails.sendBuildActivityMail(BuildActivityMailType.PersonalTask, userId,
                        conf.getBase().getId(), rewards, 0, title, content);
            }
        }


    }

    public void logReward(long userId, int gid, int level, int count, String logName, String... params) {
        RewardLog log = new RewardLog(gid, level, count, params);
        log.setLogName(logName);
        RequestContext.addRewardLog(userId, log);
    }

    public String logBuild(long userId, int count) {
        String token = UUID.randomUUID().toString();
        BuildActUserBuildLog log = new BuildActUserBuildLog();
        log.setUserId(userId);
        log.setToken(token);
        log.setCount(count);
        log.setLogTime(Time.nowLong());
        this.create(log);
        return token;
    }

    public void create(BuildActUserBuildLog log) {
        this.storageManager.create(log);
    }

    public void delete(BuildActUserBuildLog log) {
        this.storageManager.delete(log);
    }

    public List<BuildActUserBuildLog> findBuildLogs(long userId) {
        return this.storageManager.query(BuildActUserBuildLog.class, userId);
    }

    public BuildActUserBuildLog findBuildLog(long userId, String token) {
        List<BuildActUserBuildLog> logs = findBuildLogs(userId);
        for (BuildActUserBuildLog log : logs) {
            if (log.getToken().equals(token)) {
                return log;
            }
        }
        return null;
    }

    public void checkBuildLog(UserInfo user) {
        List<BuildActUserBuildLog> logs = findBuildLogs(user.getId());
        int count = 0;
        for (BuildActUserBuildLog log : logs) {
            if (log.getLogTime() + Time.Minute * 10 < Time.nowLong()) {
                count += log.getCount();
                LoggerService.error("BuildActivityService userId {} use item failed! turn back count {}", user.getId(), log.getCount());
                this.delete(log);
            }
        }
        if (count > 0) {
            RewardService.getInstance().giveReward(user, GlobalType.buildActivityCoin.id(), count);
        }
    }

    public List<ViewBuildActivityShopPage> getShopViews(BuildActivityConf conf, BuildActUserShop shop) {
        Map<Integer, List<BuildActivityShop>> shopConfs = conf.getShopConfs();
        List<ViewBuildActivityShopPage> shopViews = Lists.newArrayList();
        for (Entry<Integer, List<BuildActivityShop>> entrySet : shopConfs.entrySet()) {
            int page = entrySet.getKey();
            List<BuildActivityShop> confs = entrySet.getValue();
            ViewBuildActivityShopPage view = new ViewBuildActivityShopPage();
            view.page = page;
            boolean isNew = false;
            List<ViewBuildActivityShopItem> items = Lists.newArrayList();
            for (BuildActivityShop shopConf : confs) {
                ViewBuildActivityShopItem itemView = new ViewBuildActivityShopItem();
                itemView.id = shopConf.getId();
                itemView.wares = shopConf.getWares();
                itemView.cost = shopConf.getCost();
                itemView.left = Math.max(0, shopConf.getLimit() - shop.getBuyCount().getOrDefault(shopConf.getId(), 0));
                itemView.unlockBuy = shopConf.getUnlockBuy();
                if (shopConf.isNew() && !shop.getPageShow().getOrDefault(page, false)) {
                    itemView.isNew = true;
                    isNew = true;
                } else {
                    itemView.isNew = false;
                }
                items.add(itemView);
            }
            view.isNew = isNew;
            view.items = items;
            shopViews.add(view);
        }
        return shopViews;
    }

    public List<ViewBuildActivityStage> getStageViews(BuildActivityConf conf, BuildActUserShop shop) {
        List<ViewBuildActivityStage> views = Lists.newArrayList();
        Map<Integer, List<Reward>> stageRewards = conf.getScoreRewards();
        for (int score : stageRewards.keySet()) {
            List<Reward> rewards = stageRewards.get(score);
            ViewBuildActivityStage view = new ViewBuildActivityStage();
            view.score = score;
            view.rewards = rewards;
            if (shop.getScore() < score) {
                view.status = RewardStatus.locked.id();
            } else {
                int status = shop.getStageStatus().getOrDefault(score, 0);
                if (status == 0) {
                    view.status = RewardStatus.notReceived.id();
                } else {
                    view.status = RewardStatus.received.id();
                }
            }
            views.add(view);
        }
        return views;
    }

    public List<ViewBuildActivityTaskPage> getTaskViews(UserInfo user, BuildActivityConf conf, BuildActUserTask task) {
        Map<Integer, List<BuildActivityTask>> taskConfs = conf.getTaskConfs();
        List<ViewBuildActivityTaskPage> taskView = Lists.newArrayList();
        for (Entry<Integer, List<BuildActivityTask>> entrySet : taskConfs.entrySet()) {
            int page = entrySet.getKey();
            List<BuildActivityTask> confs = entrySet.getValue();
            ViewBuildActivityTaskPage view = new ViewBuildActivityTaskPage();
            view.page = page;
            view.status = task.getPageReward().getOrDefault(page, PageStatus.close.id());
            view.rewards = conf.getTaskPageRewards().get(page);
            List<ViewBuildActivityTaskItem> items = Lists.newArrayList();
            for (BuildActivityTask taskConf : confs) {
                ViewBuildActivityTaskItem itemView = new ViewBuildActivityTaskItem();
                itemView.id = taskConf.getId();
                itemView.detail = conf.getBase().getl10nText(taskConf.getType() + "_d", user.getLanguage());
                itemView.count = task.getTasks().getOrDefault(taskConf.getId(), 0);
                itemView.target = taskConf.getTarget();
                itemView.jump = taskConf.getJump();
                itemView.rewards = taskConf.getRewards();
                itemView.status = itemView.count < itemView.target ? 0 : (task.getTaskReward().getOrDefault(taskConf.getId(), 0) == 0 ? 1 : 2);
                items.add(itemView);
            }
            view.tasks = items;
            taskView.add(view);
        }
        return taskView;
    }

}
