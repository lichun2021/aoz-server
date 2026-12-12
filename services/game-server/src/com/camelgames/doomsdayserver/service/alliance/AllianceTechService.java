package com.camelgames.doomsdayserver.service.alliance;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.AllianceTaskType;
import com.camelgames.doomsdayserver.GameEnums.DeviceXpType;
import com.camelgames.doomsdayserver.GameEnums.DiligenceType;
import com.camelgames.doomsdayserver.GameEnums.OpenServerStarType;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.AlliMissionType;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AllianceTech;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserDailyTaskLog;
import com.camelgames.doomsdayserver.bean.UserDonateInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.AllianceTechConf;
import com.camelgames.doomsdayserver.configs.AllianceTechConf.AllianceTechLevelConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDonate;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceTechData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceTechData.ViewUserDonateData;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceDonateLogService;
import com.camelgames.doomsdayserver.service.AllianceStageTaskService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.NewBattlePassService;
import com.camelgames.doomsdayserver.service.OpenServerActivityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserCityCodeXpService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.doomsdayserver.service.UserDeviceXpService;
import com.camelgames.doomsdayserver.service.UserDiligenceService;
import com.camelgames.doomsdayserver.service.UserDonateLogService;
import com.camelgames.doomsdayserver.service.UserRealmExciteService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UserPromoteTaskActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class AllianceTechService {
    public static AllianceTechService instance;
    protected GameStorageManager storageManager;

    public AllianceTechService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(AllianceTech t) {
        this.storageManager.create(t);
    }

    public void delete(AllianceTech t) {
        this.storageManager.delete(t);
    }

    public void update(AllianceTech t) {
        this.storageManager.update(t);
    }

    public List<AllianceTech> getAllianceTechs(long allianceId) {
        List<AllianceTech> techs = this.storageManager.query(AllianceTech.class, allianceId);
        return techs;
    }

    public AllianceTech getAllianceTech(long allianceId, int gid) {
        List<AllianceTech> techs = getAllianceTechs(allianceId);
        for (AllianceTech tech : techs) {
            if (tech.getGid() == gid) {
                return tech;
            }
        }
        return null;
    }

    public AllianceTech createAllianceTech(long allianceId, int gid) {
        AllianceTech tech = new AllianceTech();
        tech.setAllianceId(allianceId);
        tech.setGid(gid);
        tech.setLevel(AllianceTech.NOT_OPEN);
        create(tech);
        return tech;
    }

    public static class AllianceDonateOperate {
        private long allianceId;
        private long userId;
        private int techGid;
        private boolean useMojo;
        private int count;

        public AllianceDonateOperate(long allianceId, long userId, int techGid, boolean useMojo, int count) {
            this.allianceId = allianceId;
            this.userId = userId;
            this.techGid = techGid;
            this.useMojo = useMojo;
            this.count = count;
        }

        public long getAllianceId() {
            return allianceId;
        }

        public long getUserId() {
            return userId;
        }

        public int getTechGid() {
            return techGid;
        }

        public boolean isUseMojo() {
            return useMojo;
        }

        public int getCount() {
            return count;
        }
    }

    private Map<Long, AllianceDonateOperate> donateOperateMap = new ConcurrentHashMap<>();
    private static final AtomicLong donateIdx = new AtomicLong(0);

    private Object[] processDonateScore(UserDonateInfo donateInfo, boolean useMojo, int count, AllianceTechLevelConf levelConf, boolean async) {
        boolean check = checkAndSetDonateCd(donateInfo, useMojo, count, async);
        Reward payReward = null;
        int score = 0;// 个人贡献, 联盟科技经验, 联盟积分
        if (check) {
            if (useMojo) {
                payReward = new Reward(GlobalType.mojo, count * levelConf.getSingleDonateMojo());
                score = count * levelConf.getSingleDonateMojo() * GlobalConf.instance.getResChangeRateMap().get(GlobalType.mojo.id()) / 1000;
            } else {
                payReward = new Reward(levelConf.getNeedResourceGid(), count * levelConf.getSingleDonateRes());
                score = count * levelConf.getSingleDonateRes() * GlobalConf.instance.getResChangeRateMap().get(levelConf.getNeedResourceGid()) / 1000;
            }
        }
        return new Object[] { check, payReward, score };
    }

    private void donateUserRecord(long userId, int score) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RewardService.getInstance().giveReward(user, GlobalType.allianceScore.id(), score);
        UserStageTaskService.instance.recordStageTask(userId, StageTaskType.AllianceBuild, score);
        UserDiligenceService.instance.record(userId, DiligenceType.AllianceDonate, score);
        AllianceService.instance.addAlliancePointLog(userId, GlobalType.alliancePoint.id(), score, "donate");
        AllianceMissionService.instance.recordMissionValue(userId, user.getAllianceId(), AlliMissionType.DonateScore, score);
        AllianceDonateLogService.instance.donate(user.getAllianceId(), userId, score);
        UserDonateLogService.instance.donate(userId, score);
    }

    private void donateAllianceRecord(long allianceId, int score) {
        AllianceService.instance.changeAlliancePoint(allianceId, score);
        AllianceStageTaskService.instance.recordStageTask(allianceId, AllianceTaskType.DonateScore, score);
        AllianceTaskService.instance.doDonateTask(allianceId, score);
    }

    private void donateUserTaskRecord(UserInfo user, int count) {
        for (int i = 0; i < count; i++) {
            UserDailyTaskService.instance.record(user, DailyTaskType.AllianceDonate, UserDailyTaskLog.DefaultTimes);
            OpenServerActivityService.instance.recordAllianceHelpAndDonationStar(user.getId(), OpenServerStarType.Three);
        }
        UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(user, UserPromoteActiveTaskType.allianceDonate, count);
        UserDeviceXpService.instance.logDeviceXp(user.getId(), DeviceXpType.Donate, null, count);
        UserCityCodeXpService.instance.logCityCodeXp(user.getId(), DeviceXpType.Donate, null, count);
        UserRealmExciteService.instance.recordAllianceTechDonate(user.getId(), count);
        NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.AllianceDonate, count);
        AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.allianceContribute.id(), count);
        EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.allianceContribute, count);
        //黑五捐献
        ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.ALLIANCE_DONATE.id(), count);
        //新手活动合集
        AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.ALLIANCE_DONATE.id(), count);
        BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.ALLIANCE_DONATE, count);
        ActivityService.instance.recordAnniCakeTask(user.getId(), TaskTypeEnum.ALLIANCE_DONATE, count);
        UserRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.AllianceDonate, count);
        ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.ALLIANCE_DONATE, count);
    }

    public void doDonateProcess() {
        Map<Long, AllianceDonateOperate> processMap = new ConcurrentHashMap<>(donateOperateMap);
        if (processMap.size() == 0) {
            return;
        }
        List<Long> processKey = new ArrayList<>(processMap.keySet());
        processKey.sort(Comparator.naturalOrder());
        Map<Long, Map<Integer, AllianceTech>> techMap = new HashMap<>();
        Map<Long, Map<Integer, AllianceTech>> userTechMap = new HashMap<>();
        Map<Long, Integer> techLevelMap = new HashMap<>();
        Map<Long, UserDonateInfo> userDonateInfoMap = new HashMap<>();
        Map<Long, Integer> userScore = new HashMap<>();
        Map<Long, Integer> allianceScore = new HashMap<>();
        Map<Long, Boolean> allianceLevelUp = new HashMap<>();
        Map<Long, Integer> donateCount = new HashMap<>();
        for (long idx : processKey) {
            AllianceDonateOperate operate = processMap.get(idx);
            long allianceId = operate.getAllianceId();
            int techGid = operate.getTechGid();
            long userId = operate.getUserId();
            int count = operate.getCount();
            boolean useMojo = operate.isUseMojo();

            try {
                Map<Integer, AllianceTech> map = techMap.computeIfAbsent(allianceId, k -> new HashMap<>());
                AllianceTech tech = map.computeIfAbsent(techGid, gid -> {
                    AllianceTech allianceTech = getAllianceTech(allianceId, gid);
                    if (allianceTech == null) {
                        allianceTech = createAllianceTech(allianceId, gid);
                    }
                    return allianceTech;
                });
                userTechMap.computeIfAbsent(userId, k -> new HashMap<>()).put(techGid, tech);
                AllianceTechConf conf = ConfigManager.getInstance().getAllianceTechConfMap().get(techGid);
                AllianceTechLevelConf levelConf = conf.getLevelConfs().get(tech.getLevel() + 1);
                if (levelConf == null) {
                    continue;
                }
                int totalDonateLevel = techLevelMap.computeIfAbsent(allianceId, k -> AllianceTechService.instance.getAllianceTechTotalLevel(allianceId));
                if (levelConf.getMinDonateLevel() > totalDonateLevel) {
                    LoggerService.debug("alliance {} , tech {} , level {} , total level {} , min donate level {}", allianceId, techGid, levelConf.getLevel(), totalDonateLevel,
                            levelConf.getMinDonateLevel());
                    continue;
                }
                UserDonateInfo donateInfo = userDonateInfoMap.computeIfAbsent(userId,  k-> AllianceService.instance.getUserDonate(k));
                UserInfo user = AccountService.instance.getUserInfo(userId);
                Object[] results = processDonateScore(donateInfo, useMojo, count, levelConf, true);
                boolean check = (boolean) results[0];
                Reward payReward = (Reward) results[1];
                int score = (int) results[2];
                if (!check) {
                    LoggerService.debug("user {} donate checkAndSetDonateCd false", user.getId());
                    continue;
                }
                try {
                    RewardService.getInstance().pay(user, payReward);
                } catch (Exception e) {
                    LoggerService.debug("user {} pay reward gid {} level {} count {} not enough", user.getId(), payReward.getId(), payReward.getLevel(), payReward.getCount());
                    continue;
                }
                userScore.merge(userId, score, Integer::sum);
                allianceScore.merge(allianceId, score, Integer::sum);
                donateCount.merge(userId, count, Integer::sum);
                tech.setXp(tech.getXp() + score);
                boolean levelUp = false;
                int oldLevel = tech.getLevel();
                if (tech.getXp() >= levelConf.getXp()) {
                    tech.setLevel(tech.getLevel() + 1);
                    if (tech.getLevel() == conf.getLevelConfs().size() - 1) {
                        tech.setXp(0);
                    } else {
                        tech.setXp(tech.getXp() - levelConf.getXp());
                    }
                    levelUp = true;
                }
                update(tech);
                if (levelUp) {
                    allianceLevelUp.put(allianceId, true);
                    techLevelMap.merge(allianceId, tech.getLevel() - oldLevel, Integer::sum);
                    AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
                    if (alliance.getRecommendTech() == techGid) {
                        alliance.setRecommendTech(0);
                        AllianceService.instance.update(alliance);
                    }
                }
                AllianceTreasureActivityManager.instance.updateDonateQuestInfo(userId, count);
            } catch (Exception e) {
                LoggerService.debug("doDonateProcess error allianceId {} techGid {} userId {} count {} useMojo {}", allianceId, techGid, userId, count, useMojo);
            }
        }
        for (Entry<Long, Integer> entry : userScore.entrySet()) {
            long userId = entry.getKey();
            int score = entry.getValue();
            donateUserRecord(userId, score);
        }
        for (Entry<Long, Integer> entry : allianceScore.entrySet()) {
            long allianceId = entry.getKey();
            int score = entry.getValue();
            donateAllianceRecord(allianceId, score);
        }
        for (long allianceId : allianceLevelUp.keySet()) {
            refreshAllianceEffects(allianceId);
            updateTotalLevel(allianceId);
        }
        for (long allianceId : techLevelMap.keySet()) {
            AllianceMissionService.instance.checkOpenAlliMission(allianceId);
        }
        for (Entry<Long, Integer> entry : donateCount.entrySet()) {
            long userId = entry.getKey();
            int count = entry.getValue();
            UserInfo user = AccountService.instance.getUserInfo(userId);
            donateUserTaskRecord(user, count);

            RPCDonate.Response response = new RPCDonate.Response();
            response.donateInfo = AllianceTechService.instance.buildViewDonateData(user.getId());
            Map<Integer, AllianceTech> techs = userTechMap.get(userId);
            for (AllianceTech tech : techs.values()) {
                response.tech.add(tech.getGid());
                response.tech.add(tech.getLevel());
                response.tech.add(tech.getXp());
            }

            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            response.score = alliance.getScoreLong();
            response.recommendTech = alliance.getRecommendTech();
            response.sid = 0;
            response.success = true;
            response.error = RPCErrorType.Success.id();
            WorldMessageManager.instance.send(userId, response);
        }

        for (long idx : processKey) {
            donateOperateMap.remove(idx);
        }
    }

    public void donateAsync(long allianceId, long userId, int techGid, boolean useMojo, int count) {
        AllianceDonateOperate operate = new AllianceDonateOperate(allianceId, userId, techGid, useMojo, count);
        this.donateOperateMap.put(donateIdx.incrementAndGet(), operate);
    }

    public void donate(long allianceId, long userId, int techGid, boolean useMojo, int count) {
        AllianceTech tech = getAllianceTech(allianceId, techGid);
        if (tech == null) {
            tech = createAllianceTech(allianceId, techGid);
        }
        AllianceTechConf conf = ConfigManager.getInstance().getAllianceTechConfMap().get(techGid);
        AllianceTechLevelConf levelConf = conf.getLevelConfs().get(tech.getLevel() + 1);
        if (levelConf == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        int totalDonateLevel = AllianceTechService.instance.getAllianceTechTotalLevel(allianceId);
        Assertion.isTrue(levelConf.getMinDonateLevel() <= totalDonateLevel, RPCErrorType.ErrorDataError, "alliance %d , tech %d , level %d , total level %d , min donate level :", allianceId, techGid,
                levelConf.getLevel(), totalDonateLevel, levelConf.getMinDonateLevel());
        UserDonateInfo donateInfo = AllianceService.instance.getUserDonate(userId);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        Object[] results = processDonateScore(donateInfo, useMojo, count, levelConf, false);
        Reward payReward = (Reward) results[1];
        int score = (int) results[2];
        RewardService.getInstance().pay(user, payReward);
        donateUserRecord(userId, score);
        donateAllianceRecord(allianceId, score);

        AllianceTreasureActivityManager.instance.updateDonateQuestInfo(userId, count);

        tech.setXp(tech.getXp() + score);
        boolean levelUp = false;
        if (tech.getXp() >= levelConf.getXp()) {
            tech.setLevel(tech.getLevel() + 1);
            if (tech.getLevel() == conf.getLevelConfs().size() - 1) {
                tech.setXp(0);
            } else {
                tech.setXp(tech.getXp() - levelConf.getXp());
            }
            levelUp = true;
        }
        update(tech);
        if (levelUp) {
            refreshAllianceEffects(allianceId);

            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
            if (alliance.getRecommendTech() == techGid) {
                alliance.setRecommendTech(0);
                AllianceService.instance.update(alliance);
            }

            updateTotalLevel(allianceId);
        }
        AllianceMissionService.instance.checkOpenAlliMission(allianceId);
        donateUserTaskRecord(user, count);
    }

    public void refreshAllianceEffects(long allianceId) {
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            UserInfo user = AccountService.instance.getUserInfo(member.getUserId());
            CityService.instance.refreshUserEffects(user);
        }
    }

    private void tryInitCd(UserDonateInfo donateInfo) {
        boolean change = false;
        if (donateInfo.getResTimes() < GlobalConf.instance.getAllianceDonateTimes()) {
            int increaseTimes = (Time.nowInt() - donateInfo.getResRefreshTime()) / GlobalConf.instance.getAllianceDonateProduceCD();
            if (increaseTimes > 0) {
                int times = Math.min(donateInfo.getResTimes() + increaseTimes, GlobalConf.instance.getAllianceDonateTimes());
                donateInfo.setResTimes(times);
                donateInfo.setResRefreshTime(Time.nowInt());

                change = true;
            }
        }

        if (donateInfo.getMojoTimes() < GlobalConf.instance.getAllianceDonateTimes()) {
            int increaseTimes = (Time.nowInt() - donateInfo.getMojoRefreshTime()) / GlobalConf.instance.getAllianceDonateProduceCD();
            if (increaseTimes > 0) {
                int times = Math.min(donateInfo.getMojoTimes() + increaseTimes, GlobalConf.instance.getAllianceDonateTimes());
                donateInfo.setMojoTimes(times);
                donateInfo.setMojoRefreshTime(Time.nowInt());

                change = true;
            }
        }

        if (change)
            AllianceService.instance.update(donateInfo);
    }

    private boolean checkAndSetDonateCd(UserDonateInfo donateInfo, boolean useMojo, int count, boolean async) {
        tryInitCd(donateInfo);
        if (useMojo) {
            if (donateInfo.getMojoTimes() == 0 || donateInfo.getMojoTimes() < count) {
                if (async) {
                    return false;
                } else {
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                }
            }
            donateInfo.setMojoTimes(donateInfo.getMojoTimes() - count);
            donateInfo.setMojoRefreshTime(Time.nowInt());
        } else {
            if (donateInfo.getResTimes() == 0 || donateInfo.getResTimes() < count) {
                if (async) {
                    return false;
                } else {
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                }
            }
            donateInfo.setResTimes(donateInfo.getResTimes() - count);
            donateInfo.setResRefreshTime(Time.nowInt());
        }
        AllianceService.instance.update(donateInfo);
        return true;
    }

    public ViewUserDonateData buildViewDonateData(long userId) {
        UserDonateInfo donateInfo = AllianceService.instance.getUserDonate(userId);
        tryInitCd(donateInfo);
        ViewUserDonateData view = new ViewUserDonateData();
        view.resLeftTimes = donateInfo.getResTimes();
        view.resRefreshTime = donateInfo.getResRefreshTime();
        view.mojoLeftTimes = donateInfo.getMojoTimes();
        view.mojoRefreshTime = donateInfo.getMojoRefreshTime();
        return view;
    }

    public ViewAllianceTechData buildViewAllianceTechData(long allianceId, long userId) {
        ViewAllianceTechData view = new ViewAllianceTechData();
        view.donateInfo = buildViewDonateData(userId);
        GlobalType[] types = new GlobalType[] { GlobalType.mapAllianceTechBuilding1, GlobalType.mapAllianceTechBuilding2, GlobalType.mapAllianceTechBuilding3 };
        for (GlobalType type : types) {
            AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(allianceId, type);
            if (building != null) {
                view.techBuildings.add(new ViewAllianceBuilding(building));
            }
        }
        List<AllianceTech> techs = this.getAllianceTechs(allianceId);
        for (AllianceTech tech : techs) {
            view.techs.add(tech.getGid());
            view.techs.add(tech.getLevel());
            view.techs.add(tech.getXp());
        }
        return view;
    }

    public int getTechEffectValue(UserInfo user, TechEffectType effectType) {
        if (user.hasAlliance()) {
            return getTechEffectValue(user.getAllianceId(), effectType);
        } else {
            return 0;
        }
    }

    public Map<Integer, Integer> getTechEffectMap(long allianceId) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        List<AllianceTech> techs = this.getAllianceTechs(allianceId);
        for (AllianceTech tech : techs) {
            if (tech.getLevel() != AllianceTech.NOT_OPEN) {
                AllianceTechConf conf = ConfigManager.getInstance().getAllianceTechConfMap().get(tech.getGid());
                AllianceTechLevelConf levelConf = conf.getLevelConfs().get(tech.getLevel());
                GameUtility.addAnyValue(map, levelConf.getEffGid(), levelConf.getEffValue());
            }
        }
        return map;
    }

    public int getTechEffectValue(long allianceId, TechEffectType effectType) {
        int value = 0;
        List<AllianceTech> techs = this.getAllianceTechs(allianceId);
        for (AllianceTech tech : techs) {
            if (tech.getLevel() != AllianceTech.NOT_OPEN) {
                AllianceTechConf conf = ConfigManager.getInstance().getAllianceTechConfMap().get(tech.getGid());
                AllianceTechLevelConf levelConf = conf.getLevelConfs().get(tech.getLevel());
                if (levelConf.getEffGid() == effectType.getId()) {
//                    AllianceBuildingInfo buildingInfo = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.get(conf.getBuildGid()));
                    value = levelConf.getEffValue();
//                    if (buildingInfo == null || buildingInfo.isDemolished()) {
//                        value *= GlobalConf.instance.getDebuffAllianceBuildingDestroy() / 1000.0;
//                    }
                }
            }
        }
        return value;
    }

    public int getAllianceTechTotalLevel(long allianceId) {
        int level = 0;
        if (allianceId != AllianceInfo.NO_ALLIANCE) {
            List<AllianceTech> techs = this.getAllianceTechs(allianceId);
            for (AllianceTech tech : techs) {
                level += tech.getLevel() + 1;
            }
        }
        return level;
    }

    public int getAllianceTechLevel(long allianceId, int gid) {
        AllianceTech tech = this.getAllianceTech(allianceId, gid);
        if (tech != null) {
            return tech.getLevel();
        }
        return AllianceTech.NOT_OPEN;
    }

    public int getResDonateTimes(long userId) {
        UserDonateInfo donateInfo = AllianceService.instance.getUserDonate(userId);
        if (donateInfo == null) {
            return 0;
        }
        tryInitCd(donateInfo);
        return donateInfo.getResTimes();
    }

    public void updateTotalLevel(long allianceId) {
        int totalLevel = this.getAllianceTechTotalLevel(allianceId);
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember mem : members) {
            CommonResponse.getUpdate(mem.getUserId()).allianceTechLevel = totalLevel;
        }
    }

}
