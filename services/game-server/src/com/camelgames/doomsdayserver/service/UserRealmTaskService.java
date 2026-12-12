package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.RealmTaskActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.RealmTaskActivityConf.RealmTaskRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmTaskAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmTaskIdx;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.RealmTaskActivityManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class UserRealmTaskService {

    public static UserRealmTaskService instance;

    protected GameStorageManager storageManager;

    public UserRealmTaskService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createAct(UserRealmTaskAct act) {
        this.storageManager.create(act);
    }

    public UserRealmTaskAct findAct(long activityId) {
        return this.storageManager.get(UserRealmTaskAct.class, activityId);
    }

    public void createTask(UserRealmTaskIdx task) {
        this.storageManager.create(task);
    }

    public void updateTask(UserRealmTaskIdx task) {
        this.storageManager.update(task);
    }

    public List<UserRealmTaskIdx> findTaskIdxsOnly(long userId, long activityId) {
        List<UserRealmTaskIdx> ret = Lists.newArrayList();
        List<UserRealmTaskIdx> list = this.storageManager.query(UserRealmTaskIdx.class, userId);
        for (UserRealmTaskIdx l : list) {
            if (l.getActivityId() == activityId) {
                ret.add(l);
            }
        }
        Collections.sort(ret, new Comparator<UserRealmTaskIdx>() {
            @Override
            public int compare(UserRealmTaskIdx t1, UserRealmTaskIdx t2) {
                if (t1.getStartTime() - t2.getStartTime() == 0) {
                    return Integer.compare(t1.getTaskId(), t2.getTaskId());
                }
                return Long.compare(t1.getStartTime(), t2.getStartTime());
            }
        });
        return ret;
    }

    public List<UserRealmTaskIdx> findOrCreateTaskIdxs(long userId, long activityId) {
        List<UserRealmTaskIdx> ret = findTaskIdxsOnly(userId, activityId);
        if (ret.size() == 0) {
            this.processLogin(AccountService.instance.getUserInfo(userId));
            return findTaskIdxsOnly(userId, activityId);
        } else {
            return ret;
        }
    }

    private List<UserRealmTaskIdx> findCurTask(long userId, RealmTaskType taskType) {
        long now = Time.nowLong();
        List<UserRealmTaskIdx> ret = Lists.newArrayList();
        List<RealmTaskActivityConf> actConfs = RealmTaskActivityManager.instance.getCurActs();
        for (RealmTaskActivityConf actConf : actConfs) {
            List<UserRealmTaskIdx> tasks = this.findOrCreateTaskIdxs(userId, actConf.getId());
            long maxTime = 0;
            for (UserRealmTaskIdx task : tasks) {
                maxTime = Math.max(maxTime, task.getEndTime());
            }
            for (UserRealmTaskIdx task : tasks) {
                if (task.isReward() || task.isComplete() || now >= maxTime || now < task.getStartTime()) {
                    continue;
                }
                RealmTaskRewardConf conf = actConf.getConfMap().get(task.getTaskId());
                if (conf == null || conf.getTargetType() != taskType) {
                    continue;
                }
                ret.add(task);
            }
        }
        return ret;
    }

    public void onBootstrap() {
        ScheduleEventManager.instance.submitatFixedRate(new ScheduleEvent() {
            @Override
            public void exec() {
                int dateId = getDateId(Time.nowLong() - 30 * Time.Day);
                JdbcDBTool dbTool = UserRealmTaskService.instance.getStorageManager().getDbTool();
                List<Long> ids = dbTool.getJdbcTemplate().queryForList(
                        "select id from " + UserRealmTaskIdx.EntryTableName + " where date_id<" + dateId + " and user_id>0 limit 1000", Long.class);
                if (ids.size() > 0) {
                    dbTool.getJdbcTemplate().execute("update " + UserRealmTaskIdx.EntryTableName + " set user_id=0 where id in (" + GameUtility.convertListToString(ids) + ")");
                }
            }

            @Override
            public String getId() {
                return UserRealmTaskService.class.getSimpleName();
            }
        }, Time.Minute * 10, Time.Minute * 10);
    }

    public void processLogin(UserInfo user) {
        List<RealmTaskActivityConf> actConfs = RealmTaskActivityManager.instance.getCurActs();
        for (RealmTaskActivityConf actConf : actConfs) {
            UserRealmTaskAct actInfo = UserRealmTaskService.instance.findAct(actConf.getId());
            if (actInfo == null) {
                continue;
            }
            List<UserRealmTaskIdx> actTasks = this.findTaskIdxsOnly(user.getId(), actInfo.getActivityId());
            if (actTasks.size() > 0) {
                continue;
            }
            long now = Time.nowLong();
            long actStartTime = actConf.getBase().getBeginTime() * Time.Second;
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            // 开三五天的活动, 所有的任务直接根据活动结束时间显示结束, 开服活动则根据(旧逻辑)所有任务最大的结束时间结束
            boolean openServerActivity = actConf.getBase().isOpenServerActivityIncurrentServer();
            for (RealmTaskRewardConf conf : actConf.getConfMap().values()) {
                if (conf.getMinLvl() <= cityLevel && cityLevel <= conf.getMaxLvl() && conf.getMinDays() <= actInfo.getDays() && actInfo.getDays() <= conf.getMaxDays()) {
                    long taskStartTime = actStartTime + conf.getResetCD() * Time.Hour;
                    UserRealmTaskIdx task = new UserRealmTaskIdx();
                    task.setUserId(user.getId());
                    task.setActivityId(actInfo.getActivityId());
                    task.setEnterTime(now);
                    task.setStartTime(taskStartTime);
                    if (!openServerActivity) {
                        task.setEndTime(actConf.getBase().getEndTime()*Time.Second);
                    } else {
                        task.setEndTime(taskStartTime + Time.Day);
                    }
                    task.setTaskId(conf.getIdx());
                    task.setCurVal(0);
                    if (conf.getTargetType() == RealmTaskType.UseTitanXp && TitanService.instance.titanLevelMax(user.getId())) {
                        task.setCurVal(conf.getTargetCount());
                    } else if (conf.getTargetType() == RealmTaskType.UseTitanEquipMaterial && TitanService.instance.titanEquipPartMax(user.getId())) {
                        task.setCurVal(conf.getTargetCount());
                    } else if (conf.getTargetType() == RealmTaskType.UseTitanEquipChip && TitanService.instance.titanEquipSkillMax(user.getId())) {
                        task.setCurVal(conf.getTargetCount());
                    } else if (conf.getTargetType() == RealmTaskType.UseTitanSkillXP && TitanService.instance.titanSkillMax(user.getId())) {
                        task.setCurVal(conf.getTargetCount());
                    } else if (conf.getTargetType() == RealmTaskType.UseTitanEvolveMaterial && TitanService.instance.titanUpgradeMax(user.getId())) {
                        task.setCurVal(conf.getTargetCount());
                    } else if (conf.getTargetType() == RealmTaskType.UseZombiePetIntimacyItem && ZombiePetService.instance.zombiePetIntimacyMax(user.getId())) {
                        task.setCurVal(conf.getTargetCount());
                    }
                    task.setTarVal(conf.getTargetCount());
                    task.setRewardTime(0);
                    task.setUid(user.getId());
                    task.setDateId(getDateId(taskStartTime));
                    this.createTask(task);
                }
            }
        }
    }

    public void recordLog(long userId, RealmTaskType taskType, Integer addCount) {
        if (addCount == null || addCount.intValue() == 0) {
            return;
        }
        List<Long> oldTips = this.getActTips(userId);
        List<UserRealmTaskIdx> tasks = findCurTask(userId, taskType);
        for (UserRealmTaskIdx task : tasks) {
            task.addCur(addCount);
            this.updateTask(task);
        }
        List<Long> newTips = this.getActTips(userId);
        if (!isSame(oldTips, newTips)) {
            CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
        }
    }

    private boolean isSame(List<Long> oldTips, List<Long> newTips) {
        if (oldTips != null && newTips != null) {
            if (oldTips.size() != newTips.size()) {
                return false;
            } else {
                for (int i = 0; i < oldTips.size(); ++i) {
                    if (!oldTips.get(i).equals(newTips.get(i))) {
                        return false;
                    }
                }
                return true;
            }
        } else if (oldTips == newTips) {
            return true;
        } else {
            return false;
        }
    }

    public void recordFarmRes(long userId, int gid, int count) {
        if (gid == GlobalType.mojo.id() || gid == GlobalType.freeMojo.id()) {
            return;
        }
        List<Long> oldTips = this.getActTips(userId);
        List<UserRealmTaskIdx> tasks = findCurTask(userId, RealmTaskType.FarmRes);
        for (UserRealmTaskIdx task : tasks) {
            task.addCur(count * GlobalConf.instance.getResChangeRateMap().get(gid));
            this.updateTask(task);
        }
        List<Long> newTips = this.getActTips(userId);
        if (!isSame(oldTips, newTips)) {
            CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
        }
    }

    public void recordSoldierWithCountMap(long userId, RealmTaskType taskType, Map<Integer, Integer> soldierMap) {
        Map<Integer, Integer> popMap = new HashMap<Integer, Integer>();
        for (Entry<Integer, Integer> entry : soldierMap.entrySet()) {
            int gid = entry.getKey();
            popMap.put(gid, WarriorConfManager.getInstance().getWarriorPopulation(gid) * entry.getValue());
        }
        recordSolider(userId, taskType, popMap);
    }

    public void recordSolider(long userId, RealmTaskType taskType, Map<Integer, Integer> soldierMap) {
        List<Long> oldTips = this.getActTips(userId);
        List<UserRealmTaskIdx> tasks = findCurTask(userId, taskType);
        for (UserRealmTaskIdx task : tasks) {
            RealmTaskActivityConf actConf = RealmTaskActivityManager.instance.getActById(task.getActivityId());
            RealmTaskRewardConf rwdConf = actConf.getConfMap().get(task.getTaskId());
            int addCount = 0;
            for (Entry<Integer, Integer> ent : soldierMap.entrySet()) {
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
                if (conf != null && conf.getLevel() + 1 >= rwdConf.getTargetLvl()) {
                    addCount += ent.getValue();
                }
            }
            task.addCur(addCount);
            this.updateTask(task);
        }
        List<Long> newTips = this.getActTips(userId);
        if (!isSame(oldTips, newTips)) {
            CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
        }
    }

    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        List<RealmTaskActivityConf> curActs = RealmTaskActivityManager.instance.getCurActs();
        for (RealmTaskActivityConf curAct : curActs) {
            long size = 0;
            List<UserRealmTaskIdx> tasks = findTaskIdxsOnly(userId, curAct.getId());
            for (UserRealmTaskIdx task : tasks) {
                if (task.isComplete() && !task.isReward()) {
                    size += 1;
                }
            }
            if (size > 0) {
                list.add(curAct.getId());
                list.add(size);
            }
        }
        return list;
    }

    public int getDateId(long time) {
        return Integer.parseInt(new SimpleDateFormat("yyyyMMdd").format(new Date(time)).replace("-", ""));
    }

}
