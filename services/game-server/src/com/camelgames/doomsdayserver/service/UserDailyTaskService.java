package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.bean.OnlineReward;
import com.camelgames.doomsdayserver.bean.UserDailyTask;
import com.camelgames.doomsdayserver.bean.UserDailyTaskLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.oplog.OperationDailyTaskLog;
import com.camelgames.doomsdayserver.bean.oplog.OperationDailyTaskRewardLog;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.DailyTaskConf;
import com.camelgames.doomsdayserver.configs.DailyTaskConfManager;
import com.camelgames.doomsdayserver.configs.DailyTaskScoreConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class UserDailyTaskService {

    public static UserDailyTaskService instance;

    protected GameStorageManager storageManager;

    public UserDailyTaskService() {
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

    public UserDailyTaskLog findDailyTaskLog(long userId, int index) {
        List<UserDailyTaskLog> logs = this.findByOwnerId(UserDailyTaskLog.class, userId);
        UserDailyTaskLog log = null;
        for (UserDailyTaskLog temp : logs) {
            if (temp.getIndex() == index) {
                log = temp;
                break;
            }
        }
        return log;
    }

    public void processLogin(UserInfo user) {
        UserDailyTask task = this.findById(UserDailyTask.class, user.getId());
        if (task == null) {
            task = new UserDailyTask();
            task.setUserId(user.getId());
            this.create(task);
        }

        for (int index : ConfigManager.getInstance().getDailyTaskConfMap().keySet()) {
            UserDailyTaskLog log = findDailyTaskLog(user.getId(), index);
            if (log == null) {
                log = new UserDailyTaskLog();
                log.setUserId(user.getId());
                log.setIndex(index);

                this.create(log);
            }
        }

        this.refreshAllDailyTask(user);

        OnlineReward online = OnlineRewardService.instance.findByUserId(user.getId());
        if (Time.isSameDay(Time.nowLong(), online.getSignInRewardTime())) {
            UserDailyTaskService.instance.record(user, DailyTaskType.DailySignIn, UserDailyTaskLog.DefaultTimes);
        }
    }

    public void refreshAllDailyTask(UserInfo user) {
        UserDailyTask task = this.findById(UserDailyTask.class, user.getId());
        if (task != null && task.needClear()) {
            task.clear();
            this.update(task);
        }

        List<UserDailyTaskLog> logs = this.findByOwnerId(UserDailyTaskLog.class, user.getId());
        for (UserDailyTaskLog log : logs) {
            if (log.needClear()) {
                log.clear();
                this.update(log);
            }
        }
    }

    public int getDailyScore(UserInfo user) {
        int currentScore = 0;
        List<UserDailyTaskLog> logs = UserDailyTaskService.instance.findByOwnerId(UserDailyTaskLog.class, user.getId());
        for (UserDailyTaskLog temp : logs) {
            currentScore += temp.getScore();
        }
        return currentScore;
    }

    public int getUnRewardBoxSize(UserInfo user) {
        UserDailyTask dailyTask = this.findById(UserDailyTask.class, user.getId());
        if (dailyTask == null) {
            return 0;
        }

        Map<Integer, DailyTaskScoreConf> map = ConfigManager.getInstance().getDailyTaskScoreConfMap();

        Set<Integer> boxes = Sets.newHashSet();
        int currentScore = this.getDailyScore(user);
        for (DailyTaskScoreConf conf : map.values()) {
            if (currentScore >= conf.getScoreGear()) {
                boxes.add(conf.getScoreGear());
            }
        }

        for (int index : dailyTask.getIndexList()) {
            int scoreLevel = map.get(index).getScoreGear();
            boxes.remove(scoreLevel);
        }

        return boxes.size();
    }

    public void recordProduceSolider(UserInfo user, Map<Integer, Integer> map) {
        Map<Integer, Integer> soliderTypeMap = Maps.newHashMap();
        soliderTypeMap.put(GlobalType.cityBarracks.id(), 0);
        soliderTypeMap.put(GlobalType.cityMachineBarrack.id(), 0);
        soliderTypeMap.put(GlobalType.cityHightechBarrack.id(), 0);

        for (Entry<Integer, Integer> ent : map.entrySet()) {
            int soliderPopulation = ent.getValue() * WarriorConfManager.getInstance().getWarriorPopulation(ent.getKey());
            WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
            int buildingGid = warriorConf.getRecruitBuilding();
            if (soliderTypeMap.containsKey(buildingGid)) {
                soliderTypeMap.put(buildingGid, soliderTypeMap.get(buildingGid) + soliderPopulation);
            }
        }

        for (Entry<Integer, Integer> ent : soliderTypeMap.entrySet()) {
            if (ent.getKey() == GlobalType.cityBarracks.id()){
                record(user, DailyTaskType.RecruitWarrior, ent.getValue());
            }
            else if (ent.getKey() == GlobalType.cityMachineBarrack.id()){
                record(user, DailyTaskType.RecruitArcher, ent.getValue());
            }
            else if (ent.getKey() ==  GlobalType.cityHightechBarrack.id()){
                record(user, DailyTaskType.RecruitKnight, ent.getValue());
            }
        }
    }
    
    public void recordUpgradeSolider(UserInfo user, Map<Integer, Integer> map){
        int soliderPopulation = 0;
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            soliderPopulation += ent.getValue() * WarriorConfManager.getInstance().getWarriorPopulation(ent.getKey());
        }
        
        record(user, DailyTaskType.UpgradeSolider, soliderPopulation);
    }

    public void recordFarmResource(UserInfo user, int gid, int count) {
        if (gid == GlobalType.oil.id()) {
            record(user, DailyTaskType.FarmOil, count);
        } else if (gid == GlobalType.food.id()) {
            record(user, DailyTaskType.FarmFood, count);
        } else if (gid == GlobalType.iron.id()) {
            record(user, DailyTaskType.FarmIron, count);
        } else if (gid == GlobalType.rareEarth.id()) {
            record(user, DailyTaskType.FarmRareEarth, count);
        }
    }

    public void record(UserInfo user, DailyTaskType type, int count) {
        if (type == null)
            return;
        if (count == 0)
            return;
        DailyTaskConf conf = DailyTaskConfManager.getDailyTaskConfByType(type);
        if (conf == null)
            return;

        this.refreshAllDailyTask(user);

        UserDailyTaskLog log = this.findDailyTaskLog(user.getId(), conf.getId());
        if (log == null)
            return;
        if (log.getFinishTimes() >= conf.getTotalTimes()) {
            return;
        }

        boolean change = true;

        int targetCount = 0;
        int finishTimes = 0;
        int score = 0;
        int oldScore = log.getScore();

        if (type == DailyTaskType.DailySignIn || type == DailyTaskType.CureWounded || type == DailyTaskType.AllianceDonate || type == DailyTaskType.UpgradeAcademyTech
                || type == DailyTaskType.AllianceHelp || type == DailyTaskType.AttackMonster || type == DailyTaskType.RecruitHero
                || type == DailyTaskType.UpgradeHeroXP || type == DailyTaskType.UpgradeBuild || type == DailyTaskType.WorshipAllianceFlag || type == DailyTaskType.PetAttack
                || type == DailyTaskType.RemAttack || type == DailyTaskType.AllianceDailyBoss
                || type == DailyTaskType.ZcoinBusiness || type == DailyTaskType.SeaShopBusiness || type == DailyTaskType.MaterialCompound || type == DailyTaskType.VisitIsland) {
            finishTimes = Math.min(conf.getValue1(), log.getFinishTimes() + 1);
            targetCount = finishTimes;
            score = Math.min(conf.getTotalTimes(), finishTimes) * conf.getOnceScore();
        } else if (type == DailyTaskType.TransportResource || type == DailyTaskType.ReinforceSolider) {
            targetCount = Math.min(conf.getValue1(), log.getTargetCount() + count);
            finishTimes = targetCount / conf.getValue1();
            score = finishTimes * conf.getOnceScore();
        } else if (type == DailyTaskType.RecruitWarrior || type == DailyTaskType.RecruitArcher || type == DailyTaskType.RecruitKnight //|| type == DailyTaskType.RecruitMage
                || type == DailyTaskType.FarmFood || type == DailyTaskType.FarmOil || type == DailyTaskType.FarmIron || type == DailyTaskType.FarmRareEarth || type == DailyTaskType.HieronDonate
                ||  type == DailyTaskType.HighEnergeOreFarm || type == DailyTaskType.UpgradeSolider) {
            targetCount = Math.min(conf.getValue1(), log.getTargetCount() + count);
            finishTimes = targetCount / conf.getValue2();
            score = finishTimes * conf.getOnceScore();
        } else {
            change = false;
        }

        if (change) {
            log.setTargetCount(targetCount);
            log.setFinishTimes(finishTimes);
            log.setScore(score);

            this.update(log);

            OperationDailyTaskLog task = findOrCreatOperationDailyTask(user.getId(), log.getIndex());
            task.setScore(log.getScore());
            task.setTargetCount(log.getTargetCount());
            task.setFinishTimes(finishTimes);
            this.update(task);



            if (oldScore != log.getScore()) {
                BattlePassService.instance.asynRecord(user, BattlePassTaskType.DailyTaskScore, this.getDailyScore(user));
                NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.DailyTaskScore, this.getDailyScore(user));
            }
        }

        CommonResponse.getUpdate(user.getId()).dailyTaskBox = UserDailyTaskService.instance.getUnRewardBoxSize(user);
    }

    public OperationDailyTaskLog findOrCreatOperationDailyTask(long userId, int index) {
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        List<OperationDailyTaskLog> tasks = this.findByOwnerId(OperationDailyTaskLog.class, userId);
        OperationDailyTaskLog task = null;
        for (OperationDailyTaskLog t : tasks) {
            if (t.getIndex() == index && t.getDateId() == dateId) {
                task = t;
                break;
            }
        }
        if (task == null) {
            task = new OperationDailyTaskLog();
            task.setUid(userId);
            task.setUserId(userId);
            task.setDateId(dateId);
            task.setIndex(index);
            this.create(task);
        }
        return task;
    }

    public OperationDailyTaskRewardLog findOrCreatOperationDailyTaskReward(long userId) {
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        List<OperationDailyTaskRewardLog> tasks = this.findByOwnerId(OperationDailyTaskRewardLog.class, userId);
        OperationDailyTaskRewardLog task = null;
        for (OperationDailyTaskRewardLog t : tasks) {
            if (t.getDateId() == dateId) {
                task = t;
                break;
            }
        }
        if (task == null) {
            task = new OperationDailyTaskRewardLog();
            task.setUid(userId);
            task.setUserId(userId);
            task.setDateId(dateId);
            this.create(task);
        }
        return task;
    }

    public int computeRewardScoreGearCount(List<Integer> rewardList) {
        Set<Integer> countSet = Sets.newHashSet();
        for (DailyTaskScoreConf value : ConfigManager.getInstance().getDailyTaskScoreConfMap().values()) {
            if (rewardList.contains(value.getId())) {
                countSet.add(value.getScoreGear());
            }
        }
        return countSet.size();
    }

}
