package com.camelgames.doomsdayserver.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameEnums.RandomTaskStatus;
import com.camelgames.doomsdayserver.GameEnums.RandomTaskType;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.SystemConfig;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserRandomTask;
import com.camelgames.doomsdayserver.bean.UserRandomTaskCycle;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.RandomTaskConf;
import com.camelgames.doomsdayserver.configs.RandomTaskManager;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserRandomTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserRandomTaskItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class RandomTaskService {
    public static RandomTaskService instance;

    protected GameStorageManager storageManager;

    public RandomTaskService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends EntryObject> void create(T t) {
        this.storageManager.create(t);
    }

    public <T extends EntryObject> void delete(T t) {
        this.storageManager.delete(t);
    }

    public <T extends EntryObject> void update(T t) {
        this.storageManager.update(t);
    }

    public <T extends EntryObject> T findById(Class<T> clazz, long id) {
        return this.storageManager.getCross(clazz, id);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }

    public int getCurrentRandomCycleTime() {
        SystemConfig conf = SystemConfigService.instance.getRandomTaskCycle();
        if (conf == null) {
            return 0;
        } else {
            return conf.getIntValue1();
        }
    }

    public UserRandomTaskCycle getRandomTaskStatus(long userId) {
        return this.findById(UserRandomTaskCycle.class, userId);
    }

    public List<UserRandomTask> getValidUserRandomTaskList(long userId) {
        if (CityService.instance.getCityLevel(userId) < GlobalConf.instance.getRandomTaskOpenLevel()) {
            return new ArrayList<UserRandomTask>();
        }
        int currentRandomCycleTime = getCurrentRandomCycleTime();
        if (currentRandomCycleTime == 0) {
            return new ArrayList<UserRandomTask>();
        }
        UserRandomTaskCycle status = this.getRandomTaskStatus(userId);
        if (status == null || !status.isTimeValid() || status.isWait()) {
            return new ArrayList<UserRandomTask>();
        }
        return this.getUserRandomTaskList(userId);
    }

    public List<UserRandomTask> getUserRandomTaskList(long userId) {
        List<UserRandomTask> list = this.findByOwnerId(UserRandomTask.class, userId);
        for (int i = 0; i < list.size(); i++) {
            UserRandomTask task = list.get(i);
            RandomTaskConf conf = RandomTaskManager.getInstance().getRandomTaskConf(task.getTaskId());
            if (conf == null) {
                this.delete(task);
                list.remove(i);
                i--;
            }
        }
        return list;
    }

    public void checkResetRandomCycle() {
        if (!RandomTaskManager.getInstance().isRandomTaskConf()) {
            return;
        }
        SystemConfig conf = SystemConfigService.instance.getRandomTaskCycle();
        if (conf == null) {
            conf = SystemConfigService.instance.createRandomTaskCycle();
        } else {
            int currentTime = Time.nowInt();
            if (currentTime - conf.getIntValue1() > GlobalConf.instance.getRandomTaskCycle()) {
                conf.setIntValue1(conf.getIntValue1() + GlobalConf.instance.getRandomTaskCycle());

                if (conf.getIntValue1() + GlobalConf.instance.getRandomTaskCycle() < currentTime) {
                    conf.setIntValue1(currentTime - currentTime % 3600);
                }
                SystemConfigService.instance.update(conf);
            }
        }
    }

    public void processLogin(UserInfo user) {
//        int cityLevel = CityService.instance.getCityLevel(user.getId());
//        if (cityLevel < GlobalConf.instance.getRandomTaskOpenLevel()) {
//            return;
//        }
//        checkAndResetUserRandomTask(user, cityLevel, 0);
    }

    public void checkAndResetUserRandomTask(UserInfo user, int cityLevel, int setStartTime) {
        if (!RandomTaskManager.getInstance().isRandomTaskConf()) {
            return;
        }
        int cycleStartTime = this.getCurrentRandomCycleTime();
        if (cycleStartTime > 0) {
            checkRandomTaskReward(user);
            int currentTime = Time.nowInt();
            if(ConstantConfig.isTest){
                currentTime = cycleStartTime;
            }
            int userCycleTimeLimit = cycleStartTime + GlobalConf.instance.getRandomTaskTriggerInterval();
            if (currentTime < userCycleTimeLimit) {
                UserRandomTaskCycle status = this.getRandomTaskStatus(user.getId());
                // 本期随机任务已生成
                if (status != null && status.getStartTime() > cycleStartTime) {
                    if(status.isWait()){
                        status.setStatus(RandomTaskStatus.unfinished);
                        status.setStartTime(currentTime);
                        this.update(status);
                    }
                    return;
                }
                int nextStartTime = new Random().nextInt(userCycleTimeLimit - currentTime);
                nextStartTime = currentTime + nextStartTime;
                if (setStartTime > 0) {
                    nextStartTime = setStartTime;
                }
                if (status == null) {
                    status = new UserRandomTaskCycle();
                    status.setUserId(user.getId());
                    status.setStatus(RandomTaskStatus.wait);
                    status.setStartTime(nextStartTime);
                    this.create(status);
                } else {
                    status.setStatus(RandomTaskStatus.wait);
                    status.setStartTime(nextStartTime);
                }
                List<Integer> newTaskIds = RandomTaskManager.getInstance().getRandomTask(cityLevel, status.getLastTask());
                List<UserRandomTask> oldTaskList = getUserRandomTaskList(user.getId());
                for (UserRandomTask oldTask : oldTaskList) {
                    this.delete(oldTask);
                }
                for (Integer taskId : newTaskIds) {
                    createUserRandomTask(user.getId(), taskId);
                }
                int rewardId = RandomTaskManager.getInstance().getRandomExtRewardId();
                status.setRewardId(rewardId);
                this.update(status);
            }
        }

    }

    private UserRandomTask createUserRandomTask(long userId, Integer taskId) {
        UserRandomTask task = new UserRandomTask();
        task.setUserId(userId);
        task.setStatus(RandomTaskStatus.unfinished);
        RandomTaskConf conf = RandomTaskManager.getInstance().getRandomTaskConf(taskId);
        task.setTargetValue(conf.getTargetCount());
        task.setTaskId(taskId);
        this.create(task);
        return task;
    }

    public UserRandomTask getRandomTask(long userId, int taskId) {
        List<UserRandomTask> list = this.getUserRandomTaskList(userId);
        for (UserRandomTask task : list) {
            if (task.getTaskId() == taskId) {
                return task;
            }
        }
        return null;
    }

    public List<Reward> giveTaskItmeReward(UserInfo user, int taskId) {
        UserRandomTask task = RandomTaskService.instance.getRandomTask(user.getId(), taskId);
        Assertion.notNull(task, RPCErrorType.ErrorDataError, "get UserRandomTask reward error, user task %d not exist", taskId);
        Assertion.isTrue(!task.isReward(), RPCErrorType.ErrorDataError, "get UserRandomTask reward error, user task %d reward is grant", taskId);
        Assertion.isTrue(task.isFinished(), RPCErrorType.ErrorDataError, "get UserRandomTask reward error, user task %d not finished", taskId);

        RandomTaskConf conf = RandomTaskManager.getInstance().getRandomTaskConf(task.getTaskId());
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "UserRandomTask reward is  config error, user task %d not exist", taskId);

        List<Reward> rewards = conf.getRewards();
        RewardService.getInstance().giveRewards(user, rewards);
        task.setStatus(RandomTaskStatus.reward);
        this.update(task);
        return rewards;
    }

    public List<Reward> giveCycleReward(UserInfo user) {
        int cycleStartTime = this.getCurrentRandomCycleTime();
        UserRandomTaskCycle randomTaskStatuObj = this.getRandomTaskStatus(user.getId());
        Assertion.isFalse(cycleStartTime == 0, RPCErrorType.ErrorDataError, "get Random cycle reward error, cycleStartTime is 0");
        Assertion.notNull(randomTaskStatuObj, RPCErrorType.ErrorDataError, "get Random cycle reward error, cycle status is not init");

        Assertion.isTrue(randomTaskStatuObj.getStartTime() > cycleStartTime, RPCErrorType.ErrorDataError, "get Random cycle reward error, cycle start time is time out");
        Assertion.isTrue(randomTaskStatuObj.getStatus() == RandomTaskStatus.finished, RPCErrorType.ErrorDataError, "get Random cycle reward error, cycle not finished");

        List<Reward> rewards = RandomTaskManager.getInstance().getRandomExtReward(randomTaskStatuObj.getRewardId());
        RewardService.getInstance().giveRewards(user, rewards);
        randomTaskStatuObj.setStatus(RandomTaskStatus.reward);
        this.update(randomTaskStatuObj);
        return rewards;
    }

    private void checkRandomTaskReward(UserInfo user) {
        int cycleStartTime = this.getCurrentRandomCycleTime();
        UserRandomTaskCycle randomTaskStatuObj = this.getRandomTaskStatus(user.getId());
        // 本期随机任务已生成
        if (cycleStartTime == 0 || randomTaskStatuObj == null) {
            return;
        }
        if (Time.nowInt() > randomTaskStatuObj.getStartTime() + GlobalConf.instance.getRandomTaskInterval()) {
            List<UserRandomTask> tasks = this.getUserRandomTaskList(user.getId());
            boolean isAllFinished = true;
            List<Reward> totalRewards = new ArrayList<Reward>();
            for (UserRandomTask task : tasks) {
                if (task.isFinished() && !task.isReward()) {
                    RandomTaskConf conf = RandomTaskManager.getInstance().getRandomTaskConf(task.getTaskId());
                    if (conf != null) {
                        totalRewards = RewardUtil.combine(totalRewards, conf.getRewards());
                    }
                    task.setStatus(RandomTaskStatus.reward);
                    this.update(task);
                } else if (task.isUnfinished()) {
                    isAllFinished = false;
                }

            }
            if (randomTaskStatuObj.getStatus() == RandomTaskStatus.finished || (isAllFinished && randomTaskStatuObj.getStatus() != RandomTaskStatus.reward)) {
                List<Reward> rewards = RandomTaskManager.getInstance().getRandomExtReward(randomTaskStatuObj.getRewardId());
                totalRewards = RewardUtil.combine(totalRewards, rewards);
                randomTaskStatuObj.setStatus(RandomTaskStatus.reward);
                this.update(randomTaskStatuObj);
            }
            Mails.sendRandomTaskMail(user, isAllFinished, totalRewards);

        } else {
            List<UserRandomTask> tasks = this.getUserRandomTaskList(user.getId());
            boolean isAllFinished = true;
            for (UserRandomTask task : tasks) {
                if (task.isUnfinished()) {
                    isAllFinished = false;
                    break;
                }

            }
            if (randomTaskStatuObj.getStatus() == RandomTaskStatus.unfinished && isAllFinished) {
                randomTaskStatuObj.setStatus(RandomTaskStatus.finished);
                this.update(randomTaskStatuObj);
            }

        }

    }

    public ViewUserRandomTask createUserRandomTaskView(long userId) {
        ViewUserRandomTask viewTask = new ViewUserRandomTask();
        if (!RandomTaskManager.getInstance().isRandomTaskConf()) {
            viewTask.timeLeft = 0;
            return viewTask;
        }
        if (CityService.instance.getCityLevel(userId) < GlobalConf.instance.getRandomTaskOpenLevel()) {
            viewTask.timeLeft = 0;
            return viewTask;
        }
        int cycleStartTime = this.getCurrentRandomCycleTime();
        if (cycleStartTime == 0) {
            viewTask.timeLeft = 0;
            return viewTask;
        }
        UserRandomTaskCycle randomTaskStatuObj = this.getRandomTaskStatus(userId);

        // 本期随机任务已生成
        if (randomTaskStatuObj == null || !randomTaskStatuObj.isTimeValid() || randomTaskStatuObj.isWait()) {
            viewTask.timeLeft = 0;
            return viewTask;
        }
        List<UserRandomTask> tasks = this.getValidUserRandomTaskList(userId);
        if (tasks.size() == 0) {
            viewTask.timeLeft = 0;
            return viewTask;
        }
        viewTask.extStatus = randomTaskStatuObj.getStatus().id();

        boolean isAllTaskReward = true;
        List<ViewUserRandomTaskItem> viewList = new ArrayList<ViewUserRandomTaskItem>();
        if (tasks.size() > 0) {
            for (UserRandomTask task : tasks) {
                ViewUserRandomTaskItem vt = new ViewUserRandomTaskItem();
                vt.id = task.getId();
                vt.taskId = task.getTaskId();
                vt.status = task.getStatus().id();
                vt.finishedValue = task.getFinishedValue();
                if (task.getStatus() != RandomTaskStatus.reward) {
                    isAllTaskReward = false;
                }
                viewList.add(vt);
            }
        }
        if (isAllTaskReward && randomTaskStatuObj.getStatus() == RandomTaskStatus.reward) {
            viewTask.timeLeft = 0;
            return viewTask;
        } else {
            viewTask.timeLeft = (randomTaskStatuObj.getStartTime() + GlobalConf.instance.getRandomTaskInterval()) - Time.nowInt();
            viewTask.rewardId = randomTaskStatuObj.getRewardId();
            viewTask.taskList = viewList;
            return viewTask;
        }

    }

    private void finishedRandomTask(long userId, RandomTaskType type, int value) {
        finishedRandomTask(userId, type, 0, 0, value);
    }

    private void finishedRandomTask(long userId, RandomTaskType type, int gid, int level, int value) {
        if (!RandomTaskManager.getInstance().isRandomTaskConf()) {
            return;
        }
        UserRandomTaskCycle status = this.getRandomTaskStatus(userId);
        if (status == null || status.isWait() || status.getStartTime() > Time.nowInt() || Time.nowInt() > status.getStartTime() + GlobalConf.instance.getRandomTaskInterval())
            return;
        List<UserRandomTask> tasks = this.getValidUserRandomTaskList(userId);
        for (UserRandomTask task : tasks) {
            if (task.isFinished()) {
                continue;
            }
            RandomTaskConf conf = RandomTaskManager.getInstance().getRandomTaskConf(task.getTaskId());
            if (conf.getType() == type.id()) {
                int finishedValue = task.getFinishedValue();
                switch (type) {
                case plunder:
                    if (gid == conf.getTargetGid()) {
                        finishedValue += value;
                    }
                    break;
                case synthesis:
                    if (conf.getTargetLevel() == level) {
                        finishedValue += value;
                    }
                    break;
                case collectionFood:
                case collectionOil:
                case collectionIron:
                case collectionRareEarth:
                case killSoldier:
                case productionFoodDouble:
                case productionOilDouble:
                case productionIronDouble:
                case productionRareEarthDouble:
                case power:
                case exploreRuins:
                case luckDraw:
                case sellInSeaShop:
                case buyInSeaShop:
                case recruitArcher:
                case recruitCavalry:
                case recruitInfantry:
//                case recruitMage:
                case attackNpcWin:
                case attackCityWin:
                    finishedValue += value;
                    break;
                }
                finishedValue = Math.min(finishedValue, conf.getTargetCount());
                task.setFinishedValue(finishedValue);
                if (task.getFinishedValue() >= conf.getTargetCount()) {
                    task.setStatus(RandomTaskStatus.finished);
                }
                this.update(task);
            }
        }
        if (status.getStatus() == RandomTaskStatus.unfinished) {
            boolean isAllFinished = true;
            for (UserRandomTask task : tasks) {
                if (task.isUnfinished()) {
                    isAllFinished = false;
                }
            }
            if (isAllFinished) {
                status.setStatus(RandomTaskStatus.finished);
                this.update(status);
            }
        }
        CommonResponse.getMessage(userId).getUpdate().randomTask = RandomTaskService.instance.createUserRandomTaskView(userId);
    }

    public void recordPowerChange(long userId, int powerChange) {
        if (powerChange > 0)
            finishedRandomTask(userId, RandomTaskType.power, powerChange);
    }

    public void recordFarmResource(long userId, int resourceGid, int value) {
        if (GlobalType.food.id() == resourceGid) {
            finishedRandomTask(userId, RandomTaskType.collectionFood, value);
        } else if (GlobalType.oil.id() == resourceGid) {
            finishedRandomTask(userId, RandomTaskType.collectionOil, value);
        } else if (GlobalType.rareEarth.id() == resourceGid) {
            finishedRandomTask(userId, RandomTaskType.collectionRareEarth, value);
        } else if (GlobalType.iron.id() == resourceGid) {
            finishedRandomTask(userId, RandomTaskType.collectionIron, value);
        }
    }

    public void recordRecruitSolider(long userId, Map<Integer, Integer> soliders) {
        Map<WarriorType, Integer> soliderTypeMap = Maps.newHashMap();
        soliderTypeMap.put(WarriorType.warrior, 0);
        soliderTypeMap.put(WarriorType.knight, 0);
        soliderTypeMap.put(WarriorType.archer, 0);
        soliderTypeMap.put(WarriorType.mage, 0);

        for (Entry<Integer, Integer> ent : soliders.entrySet()) {
            WarriorType wtype = WarriorConfManager.getInstance().getWarriorConf(ent.getKey()).getWtype();
            if (soliderTypeMap.containsKey(wtype)) {
                soliderTypeMap.put(wtype, soliderTypeMap.get(wtype) + ent.getValue());
            }
        }

        for (Entry<WarriorType, Integer> ent : soliderTypeMap.entrySet()) {
            if (ent.getValue() == 0)
                continue;
            if (ent.getKey() == WarriorType.warrior)
                finishedRandomTask(userId, RandomTaskType.recruitInfantry, ent.getValue());
            else if (ent.getKey() == WarriorType.knight)
                finishedRandomTask(userId, RandomTaskType.recruitCavalry, ent.getValue());
            else if (ent.getKey() == WarriorType.archer)
                finishedRandomTask(userId, RandomTaskType.recruitArcher, ent.getValue());
//            else if (ent.getKey() == WarriorType.mage)
//                finishedRandomTask(userId, RandomTaskType.recruitMage, ent.getValue());
        }
    }

    public void recordRobRes(Map<Long, List<Integer>> robResMap) {
        for (long userId : robResMap.keySet()) {
            Map<Integer, Integer> res = GameUtility.convertIntListToMap(robResMap.get(userId));
            for (Entry<Integer, Integer> ent : res.entrySet()) {
                finishedRandomTask(userId, RandomTaskType.plunder, ent.getKey(), 0, ent.getValue());
            }
            UserAchieveService.instance.recordAch(userId, AchieveCate.RobRes, null, null, res);
        }
    }

    public void recordKillSolider(long userId, Map<Integer, Integer> soliders) {
        int count = 0;
        for (int c : soliders.values())
            count += c;
        finishedRandomTask(userId, RandomTaskType.killSoldier, count);
    }

    public void recordAttackMonsterSuccess(long userId) {
        finishedRandomTask(userId, RandomTaskType.attackNpcWin, 1);
    }

    public void recordExploreRuins(long userId) {
        finishedRandomTask(userId, RandomTaskType.exploreRuins, 1);
    }

    public void recordSynthesisMaterial(long userId, int level, int count) {
        finishedRandomTask(userId, RandomTaskType.synthesis, 0, level, count);
    }

    public void recordLuckDraw(long userId) {
        finishedRandomTask(userId, RandomTaskType.luckDraw, 1);
    }

    public void recordUseProductionAddItem(long userId, GlobalType resSpeedUp) {
        if (GlobalType.itemFoodProductionAdd == resSpeedUp) {
            finishedRandomTask(userId, RandomTaskType.productionFoodDouble, 1);
        } else if (GlobalType.itemOilProductionAdd == resSpeedUp) {
            finishedRandomTask(userId, RandomTaskType.productionOilDouble, 1);
        } else if (GlobalType.itemIronProductionAdd == resSpeedUp) {
            finishedRandomTask(userId, RandomTaskType.productionIronDouble, 1);
        } else if (GlobalType.itemRareEarthProductionAdd == resSpeedUp) {
            finishedRandomTask(userId, RandomTaskType.productionRareEarthDouble, 1);
        }
    }

    public void recordAttackCityWin(long userId) {
        finishedRandomTask(userId, RandomTaskType.attackCityWin, 1);
    }

    public void recordSellInSeaShop(long userId) {
        finishedRandomTask(userId, RandomTaskType.sellInSeaShop, 1);
    }

    public void recordBuyInSeaShop(long userId) {
        finishedRandomTask(userId, RandomTaskType.buyInSeaShop, 1);
    }

}
