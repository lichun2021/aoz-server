package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.MainCityBPActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.NewBattlePassActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.NewBattlePassActivityConf.NewBattlePassTaskConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewBattlePassActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewBattlePassTask;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewBattlePassTaskLog;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNewBattlePassTask;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.MainCityBPActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.NewBattlePassActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class NewBattlePassService {

    public static NewBattlePassService instance;

    private GameStorageManager storageManager;

    public NewBattlePassService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserNewBattlePassActivity userNewBattlePassActivity) {
        this.storageManager.create(userNewBattlePassActivity);
    }

    public void update(UserNewBattlePassActivity userNewBattlePassActivity) {
        this.storageManager.update(userNewBattlePassActivity);
    }

    public void create(UserNewBattlePassTask task) {
        this.storageManager.create(task);
    }
    
    public void update(UserNewBattlePassTask task) {
        this.storageManager.update(task);
    }

    public void create(UserNewBattlePassTaskLog userNewBattlePassTaskLog) {
        this.storageManager.create(userNewBattlePassTaskLog);
    }
    
    public void processLogin(UserInfo user) {
        List<UserNewBattlePassActivity> activitys = this.getUserNewBattlePassList(user.getId());
        for (UserNewBattlePassActivity activity : activitys) {
            if (activity.isFinish()) {
                continue;
            }
            NewBattlePassActivityConf conf = NewBattlePassActivityManager.instance.getActivity(activity.getActivityId());
            if (conf == null) {
                continue;
            }
            if (Time.nowInt() < (user.getCreateTime() + conf.getValidDay() * 24 * 3600L)) {
                continue;
            }
            finishActivity(conf, user);
        }
    }
    public UserNewBattlePassActivity findUserNewBattlePass(long userId, long activityId) {
        List<UserNewBattlePassActivity> list = this.storageManager.query(UserNewBattlePassActivity.class, userId);
        for (UserNewBattlePassActivity l : list) {
            if (l.getActivityId() == activityId) {
                return l;
            }
        }
        MainCityBPActivityConf mainCityBPActivityConf = MainCityBPActivityManager.instance.getCurrentActivityConf();
        if (mainCityBPActivityConf != null) {
            return null;
        }
        UserNewBattlePassActivity battlePass = new UserNewBattlePassActivity();
        battlePass.setActivityId(activityId);
        battlePass.setUserId(userId);
        battlePass.setEnterTime(Time.nowLong());
        battlePass.setBuyBattlePass(false);
        this.create(battlePass);
        return battlePass;
    }

    public List<UserNewBattlePassActivity> getUserNewBattlePassList(long userId) {
        List<UserNewBattlePassActivity> list = this.storageManager.query(UserNewBattlePassActivity.class, userId);
        
        return list;
    }
    
    public Map<Integer, UserNewBattlePassTask> queryTaskMap(long userId, long activityId) {
        List<UserNewBattlePassTask> list = this.storageManager.query(UserNewBattlePassTask.class, userId);
        Map<Integer, UserNewBattlePassTask> map = new TreeMap<Integer, UserNewBattlePassTask>();
        for (UserNewBattlePassTask task : list) {
            if (task.getActivityId() == activityId) {
                map.put(task.getTaskId(), task);
            }
        }
        return map;
    }

    public UserNewBattlePassTask findUserNewBattlePassTask(long userId, long activityId,int taskId) {
        List<UserNewBattlePassTask> list = this.storageManager.query(UserNewBattlePassTask.class, userId);
        for (UserNewBattlePassTask task : list) {
            if (task.getActivityId() == activityId && task.getTaskId() == taskId) {
                return task;
            }
        }
        return null;
    }
    
    public List<ViewNewBattlePassTask> createTaskViews(UserInfo user, NewBattlePassActivityConf conf) {
        UserNewBattlePassActivity activity = this.findUserNewBattlePass(user.getId(), conf.getId());
        Map<Integer, UserNewBattlePassTask> taskMap = this.queryTaskMap(user.getId(), conf.getId());
        List<ViewNewBattlePassTask> views = Lists.newArrayList();
        for (NewBattlePassTaskConf taskConf : conf.getTaskConfs()) {
            ViewNewBattlePassTask view = new ViewNewBattlePassTask();
            view.id = taskConf.getTaskId();
            view.groupId = taskConf.getGroupId();
            view.requireType = taskConf.getRequireType();
            view.targetGid = taskConf.getTargetGid();
            view.targetLevel = taskConf.getTargetLevel();
            view.target = taskConf.getTargetCount();
            UserNewBattlePassTask userTask = taskMap.get(view.id);
            if(userTask == null){
                userTask = new UserNewBattlePassTask();
                userTask.init(user.getId(), conf.getId(), taskConf.getTaskId());
                this.create(userTask);
            }
            view.finish = userTask.isFinish();
            if (view.finish) {
                view.progress = view.target;
            } else {
                view.progress = userTask.getCurVal();
            }
            if(!view.finish){
                view.commonReward = false;
                view.seniorReward = false;
            }else{
                view.commonReward = !userTask.isCommonReward();
                if(!activity.isBuyBattlePass()){
                    view.seniorReward = false;
                }else{
                    view.seniorReward = !userTask.isSeniorReward();
                }
            }
            view.groupTitleId = taskConf.getGroupTitleId();
            view.taskName = taskConf.getTaskName();
            view.taskContent = taskConf.getTaskContent();
            view.reward_1 = taskConf.getReward_1();
            view.reward_2 = taskConf.getReward_2();
            views.add(view);
        }
        return views;
    }

    public void asynRecord(final UserInfo user, final NewBattlePassTaskType taskType, final int count) {
        if (user.getId() != UserInfo.ADMIN_USER && user.getId() != UserInfo.NO_USER && user.getId() != UserInfo.NPC_USER) {
            final NewBattlePassActivityConf conf = NewBattlePassActivityManager.instance.getCurrentActivity(user.getCreateTime());
            if (conf != null) {
                final long startTime = RequestContext.getCurrentStartTime();
                final String name = RequestContext.getCurrentContextName();
                final String threadName = Thread.currentThread().getName();
                ScheduleEventManager.instance.submit(new ScheduleEvent() {
                    @Override
                    public void exec() {
                        LoggerService.debug("record new battle pass user {}, taskType {}, count {} contextName {} threadName {} startTime {} ", user.getId(),
                                taskType.toString(), count, name, threadName, startTime);
                        if (MapNodeManager.getInstance().lockUser(user.getId())) {
                            record(user, conf, taskType, count);
                        } else {
                            LoggerService.error(
                                    "record new battle pass error, can not find user! user {}, taskType {}, count {} contextName {} threadName {} startTime {} ",
                                    user.getId(), taskType.toString(), count, name, threadName, startTime);
                        }
                    }
                });
            }
        }
    }

    protected void record(UserInfo user, NewBattlePassActivityConf conf, NewBattlePassTaskType taskType, int count) {
        UserNewBattlePassActivity userNewBattlePassActivity = findUserNewBattlePass(user.getId(), conf.getId());
        if (userNewBattlePassActivity == null) {
            return;
        }
        List<NewBattlePassTaskConf> taskConfs = conf.getRequireTypeTaskMap().get(taskType.id());
        if (taskConfs == null) {
            return;
        }
        Map<Integer, UserNewBattlePassTask> userTaskMap = this.queryTaskMap(user.getId(), conf.getId());
        for (NewBattlePassTaskConf taskConf : taskConfs) {
            UserNewBattlePassTask userNewBattlePassTask = findBattlePassTask(user, userTaskMap, conf.getId(), taskConf);
            if (userNewBattlePassTask.isFinish()) {
                continue;
            }

            switch (taskType) {
            case DailyTaskScore: //直接用count代替数据库里面的数值
                if (userNewBattlePassTask.getCurVal() > count) {
                    // 很可能同一个事务抛出了多个事件，时序问题导致会出错，先注释掉这个消息
                    //                    LoggerService.error("record battle pass value error!old value>= new value!user={}, taskType={}, taskIndex={}, old value={}, new value={}",
                    //                            user.getId(), taskType.toString(), taskConf.getId(), userBattlePassTask.getTargetCount(), count);
                    continue;
                } else if (userNewBattlePassTask.getCurVal() == count) {
                    continue;
                }
                userNewBattlePassTask.setCurVal(count);
                break;

            case HeroUpLevel: 
            case HeroUpStar:
            case UpLevelVIP:
            case DiligenceScore:
                int oldTarget = userNewBattlePassTask.getCurVal();
                if(oldTarget < count){
                    userNewBattlePassTask.setCurVal(count);
                }
                break;
            case ComposeHeroSkill:
            case EquipHeroSkill:
            case ActiveVIP:
            case OpenGoldQueue:
            case BindAccount:
            case ChangeName:
            case UseSkill:
            case UseOneKeySpeedUp:
            case ExchangeGood:
            case RallyRunis:
            case AllianceGarrison:
                userNewBattlePassTask.setCurVal(userNewBattlePassTask.getCurVal() + 1);
                break;
            case RecruitHero:
            case AllianceHelp:
            case AllianceDonate:
            case AllianceTransResources:
                userNewBattlePassTask.setCurVal(userNewBattlePassTask.getCurVal() + count);
                break;
            default:
                throw new RuntimeException("not support taskType! type=" + taskType.toString());

            }
            if (userNewBattlePassTask.getCurVal() >= taskConf.getTargetCount()) {
                userNewBattlePassTask.setFinish(true);
                //tasklog
                UserNewBattlePassTaskLog log = new UserNewBattlePassTaskLog();
                log.setUserId(user.getId());
                log.setActivityId(userNewBattlePassTask.getActivityId());
                log.setTaskIndex(userNewBattlePassTask.getTaskId());
                log.setFinishTime(Time.nowInt());
                this.create(log);
            }
            this.update(userNewBattlePassTask);
            if(checkTierRewardState(user.getId(),conf)){
                CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
            }
        }
        
    }

    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if(user == null){
            return list;
        }
        final NewBattlePassActivityConf conf = NewBattlePassActivityManager.instance.getCurrentActivity(user.getCreateTime());
        if(conf != null){
            long size = 0;
            UserNewBattlePassActivity userNewBattlePassActivity = findUserNewBattlePass(userId, conf.getId());
            if (userNewBattlePassActivity != null) {
                for (NewBattlePassTaskConf taskConf : conf.getTaskConfs()) {
                    UserNewBattlePassTask task = findUserNewBattlePassTask(userId, conf.getId(), taskConf.getTaskId());
                    if(task == null){
                        continue;
                    }
                    if(!task.isFinish()){
                        continue;
                    }
                    if(!task.isCommonReward()){
                        size += 1;
                        continue;
                    }
                    if(!task.isSeniorReward() && userNewBattlePassActivity.isBuyBattlePass()){
                        size += 1;
                    }
                }
            }
            list.add(conf.getId());
            list.add(size);
        }
        return list;
    }
    
    public boolean checkTierRewardState(long userId,NewBattlePassActivityConf conf){
        UserNewBattlePassActivity userNewBattlePassActivity = findUserNewBattlePass(userId, conf.getId());
        if (userNewBattlePassActivity == null) {
            return false;
        }
        for (NewBattlePassTaskConf taskConf : conf.getTaskConfs()) {
            UserNewBattlePassTask task = findUserNewBattlePassTask(userId, conf.getId(), taskConf.getTaskId());
            if(task == null){
                continue;
            }
            if(!task.isFinish()){
                continue;
            }
            if(!task.isCommonReward()){
                return true;
            }
            if(!task.isSeniorReward() && userNewBattlePassActivity.isBuyBattlePass()){
                return true;
            }
        }
        return false;
    }
    
    public UserNewBattlePassTask findBattlePassTask(UserInfo user, Map<Integer, UserNewBattlePassTask> userTaskMap, long activityId, NewBattlePassTaskConf taskConf) {
        UserNewBattlePassTask userNewBattlePassTask = userTaskMap.get(taskConf.getTaskId());
        if (userNewBattlePassTask == null) {
            userNewBattlePassTask = new UserNewBattlePassTask();
            userNewBattlePassTask.init(user.getId(), activityId, taskConf.getTaskId());
            this.create(userNewBattlePassTask);
        }
        return userNewBattlePassTask;
    }

    private void finishActivity(NewBattlePassActivityConf conf, UserInfo user) {
        UserNewBattlePassActivity userNewBattlePass = findUserNewBattlePass(user.getId(), conf.getId());
        if (userNewBattlePass == null || userNewBattlePass.isFinish()) {
            return;
        }
        List<Reward> rewards = Lists.newArrayList();
        for(NewBattlePassTaskConf taskConf:conf.getTaskConfs()){
            UserNewBattlePassTask task = this.findUserNewBattlePassTask(user.getId(), conf.getId(), taskConf.getTaskId());
            if (task == null) {
                continue;
            }
            if(!task.isFinish()){
                continue;
            }
            if(task.getCurVal() < taskConf.getTargetCount()){
                continue;
            }
            
            LoggerService.debug("finish new battle pass activity {} , user {}, taskid {} ", conf.getId(), user.getId(), taskConf.getTaskId());
            if(!task.isCommonReward()){
                for (Reward r : taskConf.getReward_1()) {
                    RewardUtil.combine(rewards, r);
                }
                task.setCommonReward(true);
                task.setCommonRewardTime(Time.nowLong());
                this.update(task);
            }
            if (!task.isSeniorReward() && userNewBattlePass.isBuyBattlePass()) {
                for (Reward r : taskConf.getReward_2()) {
                    RewardUtil.combine(rewards, r);
                }
                task.setSeniorReward(true);
                task.setSeniorRewardTime(Time.nowLong());
                this.update(task);
            }
            
        }

        if (rewards.size() > 0) {
            Mails.sendNewBattlePassExpiredMail(user, conf, rewards);
            
            LoggerService.debug("finish new battle pass activity {} user {}, expired rewards {}", conf.getId(), user.getId(), RewardUtil.to(rewards));
        } else {
            LoggerService.debug("finish new battle pass activity {} user {}, no expired rewards!", conf.getId(), user.getId());
        }
        userNewBattlePass.setFinish(true);
        userNewBattlePass.setFinishTime(Time.nowInt());
        this.update(userNewBattlePass);
    }

    /**
     * 业务调整，后续所有BP都不再支持增加建筑队列功能
     */
    @Deprecated
    public void addBuildQueue(long userId, NewBattlePassActivityConf activityConf) {
        if (activityConf.getAddQueueDay() == 0) {
            return;
        }
        boolean firstUse = true;
        long duration = activityConf.getAddQueueDay() * Time.Day;
        List<CityBuff> buffList = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
        for (CityBuff buff : buffList) {
            if (buff.getGid() == GlobalType.itemBuildQueue.id()) {
                buff.setExpireTime(buff.getExpireTime() + duration);
                CityBuffService.instance.update(buff);
                firstUse = false;
                break;
            }
        }

        if (firstUse) {
            long expireTime = Time.nowLong() + duration;
            CityBuffService.instance.createBuff(userId, GlobalType.itemBuildQueue.id(), 0, expireTime);
        }
        CommonResponse.getUpdate(userId).newBattlePassBuildQueue = NewBattlePassService.instance.getBuildQueueDay(userId);
    }
    public int getBuildQueueDay(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        NewBattlePassActivityConf conf = NewBattlePassActivityManager.instance.getCurrentActivity(user.getCreateTime());
        if (conf == null || !conf.isValid() || conf.getAddQueueDay() == 0) {
            return 0;
        }
        UserNewBattlePassActivity userBattlePass = this.findUserNewBattlePass(userId, conf.getId());
        if (userBattlePass == null) {
            return 0;
        } else {
            return !userBattlePass.isBuyBattlePass() ? conf.getAddQueueDay() : 0;
        }
    }
}
