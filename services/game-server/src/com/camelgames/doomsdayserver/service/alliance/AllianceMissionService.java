package com.camelgames.doomsdayserver.service.alliance;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.AlliMissionType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMission;
import com.camelgames.doomsdayserver.bean.AllianceMissionUser;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.configs.AllianceMissionConf;
import com.camelgames.doomsdayserver.configs.AllianceMissionRatioConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldStage;
import com.camelgames.doomsdayserver.world.WorldStageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class AllianceMissionService {

    public static AllianceMissionService instance;
    protected GameStorageManager storageManager;

    public AllianceMissionService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createMission(AllianceMission t) {
        this.storageManager.create(t);
    }

    public void updateMission(AllianceMission t) {
        this.storageManager.update(t);
    }

    public void createMissionUser(AllianceMissionUser u) {
        this.storageManager.create(u);
    }

    public void updateMissionUser(AllianceMissionUser u) {
        this.storageManager.update(u);
    }

    public List<AllianceMission> getAllianceMissions(long allianceId) {
        return this.storageManager.query(AllianceMission.class, allianceId);
    }

    public List<AllianceMissionUser> getAllianceMissionUsers(long userId) {
        return this.storageManager.query(AllianceMissionUser.class, userId);
    }

    public AllianceMission getAllianceMission(long allianceId, int gid) {
        if (allianceId != AllianceInfo.NO_ALLIANCE) {
            List<AllianceMission> techs = getAllianceMissions(allianceId);
            for (AllianceMission tech : techs) {
                if (tech.getGid() == gid) {
                    return tech;
                }
            }
        }
        return null;
    }

    public AllianceMissionUser getAllianceMissionUser(long userId, int gid) {
        List<AllianceMissionUser> list = this.getAllianceMissionUsers(userId);
        for (AllianceMissionUser l : list) {
            if (l.getGid() == gid) {
                return l;
            }
        }
        return null;
    }

    public void processLogin(UserInfo user) {
        refreshMission(user);

        recordSignIn(user);
    }

    public void refreshMission(UserInfo user) {
        checkOpenAlliMission(user.getAllianceId());
        refreshAllianceMissionUser(user);

        recordSignIn(user);
    }

    public void refreshAllianceMissionUser(UserInfo user) {
        if (!user.hasAlliance())
            return;
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        if (alliance.isAlliMissionOpen() && Time.isSameDay(alliance.getAlliMissionRefreshTime() * Time.Second, Time.nowLong())) {
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
            if (ext == null || Time.isSameDay(Time.nowLong(), ext.getAlliMissionRefreshTime() * Time.Second))
                return;
            ext.setAlliMissionRefreshTime(Time.nowInt());
            AccountExtService.instance.update(ext);

            List<AllianceMissionUser> missionUsers = getAllianceMissionUsers(user.getId());
            for (int gid : ConfigManager.getInstance().getAllianceMissionConfMap().keySet()) {
                AllianceMissionUser missionUser = null;
                for (AllianceMissionUser m : missionUsers) {
                    if (m.getGid() == gid) {
                        missionUser = m;
                        break;
                    }
                }
                if (missionUser == null) {
                    missionUser = new AllianceMissionUser();
                    missionUser.setUserId(user.getId());
                    missionUser.setGid(gid);
                    this.createMissionUser(missionUser);
                } else {
                    missionUser.setReward1(false);
                    missionUser.setReward2(false);
                    missionUser.setReward3(false);
                    this.updateMissionUser(missionUser);
                }
            }
        }
    }

    public void refreshAllianceMission(long allianceId) {
        if (allianceId == AllianceInfo.NO_ALLIANCE)
            return;
        AllianceMissionRatioConf ratioConf = this.getAlliMissionRatioConf(allianceId);
        if (ratioConf == null)
            return;
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        if (Time.isSameDay(alliance.getAlliMissionRefreshTime() * Time.Second, Time.nowLong())) {
            return;
        }
        alliance.setAlliMissionRefreshTime(Time.nowInt());
        AllianceService.instance.update(alliance);

        Set<Integer> missionGidList = Sets.newHashSet();
        
        //世界阶段1不刷几个特殊的联盟任务
        Set<Integer> notOpenGidInStage1 = Sets.newHashSet();
        notOpenGidInStage1.add(AlliMissionType.FarmIron.id());
        notOpenGidInStage1.add(AlliMissionType.RobIron.id());
        notOpenGidInStage1.add(AlliMissionType.RecruitArcher.id());
        WorldStage worldStage = WorldStageManager.getInstance().getStageRead();

        Map<Integer, AllianceMissionConf> confMap = ConfigManager.getInstance().getAllianceMissionConfMap();
        for (AllianceMissionConf conf : confMap.values()) {
            if (conf.getTaskType() == 0) {
                missionGidList.add(conf.getGid());
            }
        }
        for (int num = 0; num < GlobalConf.instance.getAlliMissionRandomNum(); num++) {
            RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
            for (AllianceMissionConf conf : confMap.values()) {
                if (missionGidList.contains(conf.getGid()) || (worldStage.getStageLevel() == 1 && notOpenGidInStage1.contains(conf.getGid())))
                    continue;
                factory.add(conf.getGid(), 1000);
            }
            missionGidList.add(factory.get());
        }

        List<AllianceMission> missions = this.getAllianceMissions(allianceId);
        for (AllianceMissionConf conf : confMap.values()) {
            AllianceMission mission = null;
            for (AllianceMission m : missions) {
                if (m.getGid() == conf.getGid()) {
                    mission = m;
                    break;
                }
            }
            if (mission == null) {
                mission = new AllianceMission();
                mission.setAllianceId(allianceId);
                mission.setGid(conf.getGid());
                mission.setCurrentNum(0);
                mission.setValid(missionGidList.contains(conf.getGid()));
                mission.setTarget1((long) Math.ceil(ratioConf.getRatio() * conf.getTarget1()));
                mission.setTarget2((long) Math.ceil(ratioConf.getRatio() * conf.getTarget2()));
                mission.setTarget3((long) Math.ceil(ratioConf.getRatio() * conf.getTarget3()));
                mission.clearSigninUsers();
                this.createMission(mission);
            } else {
                mission.setCurrentNum(0);
                mission.setValid(missionGidList.contains(conf.getGid()));
                mission.setTarget1((long) Math.ceil(ratioConf.getRatio() * conf.getTarget1()));
                mission.setTarget2((long) Math.ceil(ratioConf.getRatio() * conf.getTarget2()));
                mission.setTarget3((long) Math.ceil(ratioConf.getRatio() * conf.getTarget3()));
                mission.clearSigninUsers();
                this.updateMission(mission);
            }
        }
    }

    private AllianceMission queryUnfinishedMission(long allianceId, AlliMissionType type) {
        AllianceMission mission = this.getAllianceMission(allianceId, type.id());
        return mission != null && mission.isValid() ? mission : null;
    }

    public void recordSignIn(UserInfo user) {
        if (!user.hasAlliance())
            return;
        if (!isOldMemberInAlli(user.getId())) {
            return;
        }
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        if (alliance != null && alliance.isAlliMissionOpen()) {
            AllianceMission mission = this.queryUnfinishedMission(user.getAllianceId(), AlliMissionType.SignIn);
            if (mission == null || mission.getSigninUsers().contains(user.getId()))
                return;
            long oldNum = mission.getCurrentNum();
            mission.addSignInUser(user.getId());
            this.updateMission(mission);
            tryUpdateTipForAlliAfterRecord(oldNum, mission);
        }
    }

    public void recordFarmRes(long userId, long allianceId, int gid, int num) {
        if (gid == GlobalType.food.id()) {
            recordMissionValue(userId, allianceId, AlliMissionType.FarmFood, num);
        } else if (gid == GlobalType.oil.id()) {
            recordMissionValue(userId, allianceId, AlliMissionType.FarmOil, num);
        } else if (gid == GlobalType.iron.id()) {
            recordMissionValue(userId, allianceId, AlliMissionType.FarmIron, num);
        } else if (gid == GlobalType.rareEarth.id()) {
            recordMissionValue(userId, allianceId, AlliMissionType.FarmRareEarth, num);
        }
    }

    public void recordKillEnemy(Map<Long, Map<Integer, Integer>> killSoliderMap) {
        for (long userId : killSoliderMap.keySet()) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            long num = 0;
            for (int n : killSoliderMap.get(userId).values()) {
                num += n;
            }
            recordMissionValue(wu.getId(), wu.getAllianceId(), AlliMissionType.KillEnemy, num);
        }
    }

    public void recordRobRes(Map<Long, List<Integer>> robResMap) {
        for (long userId : robResMap.keySet()) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            Map<Integer, Integer> robMap = GameUtility.convertIntListToMap(robResMap.get(userId));
            for (int gid : robMap.keySet()) {
                if (gid == GlobalType.food.id()) {
                    recordMissionValue(wu.getId(), wu.getAllianceId(), AlliMissionType.RobFood, robMap.get(gid));
                } else if (gid == GlobalType.oil.id()) {
                    recordMissionValue(wu.getId(), wu.getAllianceId(), AlliMissionType.RobOil, robMap.get(gid));
                } else if (gid == GlobalType.iron.id()) {
                    recordMissionValue(wu.getId(), wu.getAllianceId(), AlliMissionType.RobIron, robMap.get(gid));
                } else if (gid == GlobalType.rareEarth.id()) {
                    recordMissionValue(wu.getId(), wu.getAllianceId(), AlliMissionType.RobRareEarth, robMap.get(gid));
                }
            }
        }
    }

    public void recordRecruitSoliders(long userId, long allianceId, Map<Integer, Integer> recruitMap) {
        Map<Integer, Integer> soliderTypeMap = Maps.newHashMap();
        soliderTypeMap.put(GlobalType.cityBarracks.id(), 0);
        soliderTypeMap.put(GlobalType.cityMachineBarrack.id(), 0);
        soliderTypeMap.put(GlobalType.cityHightechBarrack.id(), 0);

        for (Entry<Integer, Integer> ent : recruitMap.entrySet()) {
            int soliderPopulation = ent.getValue() * WarriorConfManager.getInstance().getWarriorPopulation(ent.getKey());
            WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
            int buildingGid = warriorConf.getRecruitBuilding();
            if (soliderTypeMap.containsKey(buildingGid)) {
                soliderTypeMap.put(buildingGid, soliderTypeMap.get(buildingGid) + soliderPopulation);
            }
        }
        
        long addInfantry = 0;
        long addCavalry = 0;
        long addArcher = 0;

        for (Entry<Integer, Integer> ent : soliderTypeMap.entrySet()) {
            if (ent.getKey() == GlobalType.cityBarracks.id()) {
                addInfantry += ent.getValue();
            } else if (ent.getKey() == GlobalType.cityMachineBarrack.id()) {
                addCavalry += ent.getValue();
            } else if (ent.getKey() == GlobalType.cityHightechBarrack.id()) {
                addArcher += ent.getValue();
            } 
        }
        recordMissionValue(userId, allianceId, AlliMissionType.RecruitInfantry, addInfantry);
        recordMissionValue(userId, allianceId, AlliMissionType.RecruitCavalry, addCavalry);
        recordMissionValue(userId, allianceId, AlliMissionType.RecruitArcher, addArcher);
    }

    public AllianceMissionRatioConf getAlliMissionRatioConf(long allianceId) {
        int allianceMemberCount = AllianceService.instance.getAllianceMembers(allianceId).size();
        List<AllianceMissionRatioConf> list = ConfigManager.getInstance().getAllianceMissionRatioConfList();
        for (AllianceMissionRatioConf conf : list) {
            if (conf.getMin() <= allianceMemberCount && allianceMemberCount <= conf.getMax()) {
                return conf;
            }
        }
        return list.get(0);
    }

    public void recordMissionValue(long userId, long allianceId, AlliMissionType type, long addValue) {
        if (!isOldMemberInAlli(userId)) {
            return;
        }
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        if (alliance != null && alliance.isAlliMissionOpen()) {
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
            if (ext != null && Time.isSameDay(Time.nowLong(), ext.getAlliMissionRefreshTime() * Time.Second)) {
                AllianceMission mission = this.queryUnfinishedMission(allianceId, type);
                if (mission == null || addValue <= 0)
                    return;
                long oldNum = mission.getCurrentNum();
                mission.addCurrentNum(addValue);
                this.updateMission(mission);
                tryUpdateTipForAlliAfterRecord(oldNum, mission);
            }
        }
    }

    private void tryUpdateTipForAlliAfterRecord(long oldNum, AllianceMission mission) {
        if ((oldNum < mission.getTarget1() && mission.getTarget1() <= mission.getCurrentNum()) || (oldNum < mission.getTarget2() && mission.getTarget2() <= mission.getCurrentNum())
                || (oldNum < mission.getTarget3() && mission.getTarget3() <= mission.getCurrentNum())) {
            updateTipForAlli(mission.getAllianceId());
        }
    }

    public int getTipNum(long userId, long allianceId) {
        int tip = -1;
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        if (alliance != null && alliance.isAlliMissionOpen()) {
            tip = 0;
            List<AllianceMission> missions = this.getAllianceMissions(allianceId);
            for (AllianceMission mission : missions) {
                if (mission.isValid()) {
                    AllianceMissionUser missionUser = this.getAllianceMissionUser(userId, mission.getGid());
                    if (missionUser == null)
                        continue;
                    if (mission.getCurrentNum() >= mission.getTarget1() && !missionUser.isReward1()) {
                        tip++;
                    }
                    if (mission.getCurrentNum() >= mission.getTarget2() && !missionUser.isReward2()) {
                        tip += 1;
                    }
                    if (mission.getCurrentNum() >= mission.getTarget3() && !missionUser.isReward3()) {
                        tip += 1;
                    }
                }
            }
        }
        return tip;
    }

    public void addRewardMissionLog(UserInfo user, int gid, int index, List<Reward> rewards) {
        try {
            for (Reward reward : rewards) {
                RewardLog log = new RewardLog(reward.getId(), reward.getLevel(), reward.getCount(), String.valueOf(gid), String.valueOf(index), String.valueOf(user.getAllianceId()));
                log.setLogName("reward_alli_mission");
                RequestContext.addRewardLog(user.getId(), log);
            }
        } catch (Exception e) {
            LoggerService.error("add reward alli mission log error");
        }
    }

    private void updateTipForAlli(long allianceId) {
        Set<Long> users = AllianceService.instance.getAllianceMemberIdList(allianceId);
        for (long userId : users) {
            updateTipForUser(userId, allianceId);
        }
    }

    public void updateTipForUser(long userId, long allianceId) {
        CommonResponse.getUpdate(userId).alliMissionTip = getTipNum(userId, allianceId);
    }

    public void checkOpenAlliMission(long allianceId) {
        if (allianceId == AllianceInfo.NO_ALLIANCE)
            return;
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        if (alliance == null || alliance.isAlliMissionOpen())
            return;
        if (AllianceTechService.instance.getAllianceTechTotalLevel(allianceId) >= GlobalConf.instance.getAlliMissionOpen()) {
            alliance.setAlliMissionOpen(true);
            AllianceService.instance.update(alliance);

            updateTipForAlli(allianceId);
        }
    }

    public boolean isOldMemberInAlli(long userId) {
        return AllianceService.instance.getJoinAllianceTime(userId) + GlobalConf.instance.getAlliMissionCD() <= Time.nowInt();
    }

}
