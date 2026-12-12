package com.camelgames.doomsdayserver.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.ExciteType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.bean.activity.common.RealmExciteActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.RealmExciteActivityConf.ExciteStageConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmExciteAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmExciteAlli;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmExciteContribute;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmExciteUser;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.CheckRealmExciteActEvent;
import com.camelgames.doomsdayserver.schedule.CheckRealmExciteAlliEvent;
import com.camelgames.doomsdayserver.schedule.CheckRealmExciteRewardEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.RealmExciteActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class UserRealmExciteService {

    public static UserRealmExciteService instance;

    protected GameStorageManager storageManager;

    public UserRealmExciteService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createAct(UserRealmExciteAct act) {
        this.storageManager.create(act);
    }

    public void updateAct(UserRealmExciteAct act) {
        this.storageManager.update(act);
    }

    public UserRealmExciteAct findAct(long activityId) {
        return this.storageManager.get(UserRealmExciteAct.class, activityId);
    }

    public void createAlliTask(UserRealmExciteAlli alliTask) {
        this.storageManager.create(alliTask);
    }

    public void updateAlliTask(UserRealmExciteAlli alliTask) {
        this.storageManager.update(alliTask);
    }

    public UserRealmExciteAlli findAlliTask(long allianceId, long activityId) {
        if (allianceId != AllianceInfo.NO_ALLIANCE) {
            List<UserRealmExciteAlli> list = this.storageManager.query(UserRealmExciteAlli.class, allianceId);
            for (UserRealmExciteAlli l : list) {
                if (l.getActivityId() == activityId) {
                    return l;
                }
            }
        }
        return null;
    }

    public void createUserTask(UserRealmExciteUser userTask) {
        this.storageManager.create(userTask);
    }

    public void updateUserTask(UserRealmExciteUser userTask) {
        this.storageManager.update(userTask);
    }

    public UserRealmExciteUser findUserTask(long userId, long activityId) {
        List<UserRealmExciteUser> list = this.storageManager.query(UserRealmExciteUser.class, userId);
        for (UserRealmExciteUser l : list) {
            if (l.getActivityId() == activityId) {
                return l;
            }
        }
        return null;
    }

    public void createContribute(UserRealmExciteContribute contribute) {
        this.storageManager.create(contribute);
    }

    public void updateContribute(UserRealmExciteContribute contribute) {
        this.storageManager.update(contribute);
    }

    public UserRealmExciteContribute findContribute(long userId, long activityId, long allianceId) {
        List<UserRealmExciteContribute> list = this.storageManager.query(UserRealmExciteContribute.class, userId);
        for (UserRealmExciteContribute l : list) {
            if (l.getActivityId() == activityId && l.getAllianceId() == allianceId) {
                return l;
            }
        }
        return null;
    }

    public void onBootstrap() {
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckRealmExciteActEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckRealmExciteAlliEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckRealmExciteRewardEvent(), Time.Minute, Time.Minute);
    }

    public void processLogin(UserInfo user) {
        refreshTaskUser(user.getId());
    }

    public void refreshTaskAlli(long allianceId, long activityId) {
        UserRealmExciteAlli t = UserRealmExciteService.instance.findAlliTask(allianceId, activityId);
        if (t == null) {
            t = new UserRealmExciteAlli();
            t.setAllianceId(allianceId);
            t.setActivityId(activityId);
            t.setScore(0);
            UserRealmExciteService.instance.createAlliTask(t);
        }
    }

    public void refreshTaskUser(long userId) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        UserRealmExciteAct taskAct = this.findAct(actConf.getId());
        if (taskAct == null) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserRealmExciteUser taskUser = this.findUserTask(user.getId(), actConf.getId());
        if (taskUser == null) {
            taskUser = new UserRealmExciteUser();
            taskUser.setUserId(user.getId());
            taskUser.setActivityId(actConf.getId());
            taskUser.setCityLvl(CityService.instance.getCityLevel(user.getId()));
            taskUser.setScore(0);
            UserPowerStatistic ups = UserStatisticService.instance.getPowerStatByUid(user.getId());
            if (ups != null) {
                taskUser.setMinTechPower(ups.getAcademyTech());
                taskUser.setMinBuildPower(ups.getBuilding());
            }
            this.createUserTask(taskUser);
        }
    }

    public void recordFarm(long userId, int resGid, int resCount) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        long addScore = actConf.getAddScore(ExciteType.Farm, resGid, 0, resCount);
        recordLog(userId, actConf, addScore);
    }

    public void recordSpaceWarKillSolider(UserInfo user, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackers, Set<Long> defenders) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        Set<Integer> servers = Sets.newHashSet();
        List<Long> allUsers = Lists.newArrayList();
        allUsers.addAll(attackers);
        allUsers.addAll(defenders);
        for (long userId : allUsers) {
            if (userId != UserInfo.NO_USER) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                servers.add(wu.getFromServerId());
            }
        }
        if (servers.size() <= 1)
            return;
        Map<Integer, Integer> allDeathSoldiers = new HashMap<Integer, Integer>();
        KillScoreManager.calcKillSoliderRate(user.getId(), killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders, 1.0f, allDeathSoldiers, false);
        long addScore = 0;
        for (Entry<Integer, Integer> ent : allDeathSoldiers.entrySet()) {
            WarriorConf warrior = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
            if (warrior != null) {
                addScore += actConf.getAddScore(ExciteType.SpaceWarKill, 0, warrior.getLevel() + 1, ent.getValue());
            }
        }
        recordLog(user.getId(), actConf, addScore);
    }

    public void recordChallengeNpc4(long userId) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        long addScore = actConf.getAddScore(ExciteType.challengeNpc4, 0, 0, 1);
        recordLog(userId, actConf, addScore);
    }

    public void recordRallyRuins(long userId) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        long addScore = actConf.getAddScore(ExciteType.RallyRuins, 0, 0, 1);
        recordLog(userId, actConf, addScore);
    }

    public void recordKillArtifactBoss(long userId, int level) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        long addScore = actConf.getAddScore(ExciteType.KillArtifactBoss, 0, level + 1, 1);
        recordLog(userId, actConf, addScore);
    }

    public void recordKillMonster(long userId, int level) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        long addScore = actConf.getAddScore(ExciteType.KillMonster, 0, level + 1, 1);
        recordLog(userId, actConf, addScore);
    }

    public void recordRecruit(long userId, Map<Integer, Integer> soldierMap) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        long addScore = 0;
        for (Entry<Integer, Integer> ent : soldierMap.entrySet()) {
            WarriorConf warrior = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
            if (warrior != null) {
                addScore += actConf.getAddScore(ExciteType.RecruitPowerUp, 0, warrior.getLevel() + 1, ent.getValue() * warrior.getPopulation());
            }
        }
        recordLog(userId, actConf, addScore);
    }

    public void recordAllianceTechDonate(long userId, int donateCount) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        long addScore = actConf.getAddScore(ExciteType.AllianceTechDonate, 0, 0, donateCount);
        recordLog(userId, actConf, addScore);
    }

    public void recordPrayerCardDonate(long userId, int prayerCardCount) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        long addScore = actConf.getAddScore(ExciteType.PrayerCardDonate, 0, 0, prayerCardCount);
        recordLog(userId, actConf, addScore);
    }

    public void recordAllianceHelpRequest(long userId) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        long addScore = actConf.getAddScore(ExciteType.AllianceHelp, 0, 0, 1);
        recordLog(userId, actConf, addScore);
    }

    public void recordSeaShopBuy(long userId) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        long addScore = actConf.getAddScore(ExciteType.SeaShopBuy, 0, 0, 1);
        recordLog(userId, actConf, addScore);
    }

    public void recordBuyAlliancePackage(long userId) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        long addScore = actConf.getAddScore(ExciteType.BuyAlliancePackage, 0, 0, 1);
        recordLog(userId, actConf, addScore);
    }

    public void recordBuildOrResearchPowerUp(UserInfo user) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        UserRealmExciteAlli taskAlli = this.findAlliTask(user.getAllianceId(), actConf.getId());
        if (taskAlli == null) {
            return;
        }
        UserRealmExciteUser taskUser = this.findUserTask(user.getId(), actConf.getId());
        if (taskUser == null) {
            return;
        }
        UserPowerStatistic ups = UserStatisticService.instance.getPowerStatByUid(user.getId());
        if (ups == null) {
            return;
        }
        if (taskUser.getMinBuildPower() <= ups.getBuilding()) {
            long addScore = actConf.getAddScore(ExciteType.BuildPowerUp, 0, 0, ups.getBuilding() - taskUser.getMinBuildPower());
            if (addScore > 0) {
                recordLog(user.getId(), actConf, addScore);
                taskUser.setMinBuildPower(ups.getBuilding());
                this.updateUserTask(taskUser);
            }
        }

        if (taskUser.getMinTechPower() < ups.getAcademyTech()) {
            long addScore = actConf.getAddScore(ExciteType.ResearchPowerUp, 0, 0, ups.getAcademyTech() - taskUser.getMinTechPower());
            if (addScore > 0) {
                recordLog(user.getId(), actConf, addScore);
                taskUser.setMinTechPower(ups.getAcademyTech());
                this.updateUserTask(taskUser);
            }
        }

    }

    public void recordUseMojo(long userId, int mojo) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        long addScore = actConf.getAddScore(ExciteType.UseMojo, 0, 0, mojo);
        recordLog(userId, actConf, addScore);
    }

    public void recordSynthMaterial(long userId, int rank, int count) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        long addScore = actConf.getAddScore(ExciteType.SynthMaterial, 0, rank, count);
        recordLog(userId, actConf, addScore);
    }

    public void recordRemKill(long userId) {
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return;
        }
        long addScore = actConf.getAddScore(ExciteType.RemKill, 0, 0, 1);
        recordLog(userId, actConf, addScore);
    }

    private void recordLog(long userId, RealmExciteActivityConf actConf, long addScore) {
        this.refreshTaskUser(userId);
        if (addScore == 0) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user.hasAlliance()) {
            UserRealmExciteAct taskAct = this.findAct(actConf.getId());
            if (taskAct == null) {
                return;
            }
            UserRealmExciteAlli taskAlli = this.findAlliTask(user.getAllianceId(), actConf.getId());
            if (taskAlli == null) {
                return;
            }
            UserRealmExciteUser taskUser = this.findUserTask(user.getId(), actConf.getId());
            if (taskUser == null) {
                return;
            }
            Set<Long> oldTips = Sets.newHashSet(this.getActTips(userId));
            taskUser.addScore(addScore);
            this.updateUserTask(taskUser);
            taskAlli.addScore(addScore);
            this.updateAlliTask(taskAlli);
            Set<Long> newTips = Sets.newHashSet(this.getActTips(userId));
            if (!oldTips.containsAll(newTips) || !newTips.containsAll(oldTips)) {
                CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
            }
            UserRealmExciteContribute contribute = this.findContribute(user.getId(), actConf.getId(), user.getAllianceId());
            if (contribute == null) {
                contribute = new UserRealmExciteContribute();
                contribute.setUserId(user.getId());
                contribute.setActivityId(actConf.getId());
                contribute.setAllianceId(user.getAllianceId());
                contribute.addScore(addScore);
                contribute.setMinContribute(actConf.findMinContribute(taskUser.getCityLvl()));
                this.createContribute(contribute);
            } else {
                contribute.addScore(addScore);
                this.updateContribute(contribute);
            }
        }
    }

    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        if (actConf == null) {
            return list;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserRealmExciteAct taskAct = this.findAct(actConf.getId());
        if (taskAct == null) {
            return list;
        }
        UserRealmExciteUser taskUser = this.findUserTask(user.getId(), actConf.getId());
        if (taskUser == null) {
            return list;
        }
        long count = 0;
        for (ExciteStageConf conf : actConf.findStageListByCityLvl(taskUser.getCityLvl())) {
            if (taskUser.hasFinishStage(conf.getTarVal()) && !taskUser.hasRewardStage(conf.getStageId())) {
                count += 1;
            }
        }
        if (count > 0) {
            list.add(actConf.getId());
            list.add(count);
        }
        return list;
    }

    public int getAlliRank(long activityId, long allianceId) {
        int rank = -1;
        UserRealmExciteAlli alli = this.findAlliTask(allianceId, activityId);
        if (alli != null && alli.getScore() > 0) {
            String sql = "select count(1) from " + UserRealmExciteAlli.EntryTableName + " where ((activity_id=" + activityId + " and score>" + alli.getScore()
                    + ") or (activity_id=" + activityId + " and score=" + alli.getScore() + " and alliance_id<" + allianceId + "))";
            sql += " and alliance_id in (select id from " + AllianceInfo.EntryTableName + ")";
            rank = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt(sql) + 1;
        }
        return rank;
    }

    public long getAlliScore(long activityId, long allianceId) {
        UserRealmExciteAlli alli = this.findAlliTask(allianceId, activityId);
        return alli != null && alli.getScore() > 0 ? alli.getScore() : -1l;
    }

    public int getUserRank(long activityId, long userId) {
        int rank = -1;
        UserRealmExciteUser user = this.findUserTask(userId, activityId);
        if (user != null && user.getScore() > 0) {
            rank = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + UserRealmExciteUser.EntryTableName + " where (activity_id="
                    + activityId + " and score>" + user.getScore() + ") or (activity_id=" + activityId + " and score=" + user.getScore() + " and user_id<" + userId + ")") + 1;
        }
        return rank;
    }

    public long getCurContribute(long userId, long activityId, long allianceId) {
        UserRealmExciteContribute contribute = this.findContribute(userId, activityId, allianceId);
        return contribute == null ? 0 : contribute.getScore();
    }

    public long getUserScore(long activityId, long userId) {
        UserRealmExciteUser user = this.findUserTask(userId, activityId);
        return user != null && user.getScore() > 0 ? user.getScore() : -1l;
    }

}
