package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.BattleCharacter;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogSource;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivitySlaughterCarnivalState;
import com.camelgames.doomsdayserver.bean.activity.common.SlaughterCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SlaughterCarnivalActivityConf.LevelRewardConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.ActivityRankRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserSlaughterCarnivalActivity;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.BattleSceneConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishSlaughterCarnivalActivityEvent;
import com.camelgames.doomsdayserver.schedule.FinishSlaughterCarnivalCureHintEvent;
import com.camelgames.doomsdayserver.schedule.ReturnSlaughterCarnivalSoldierEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SlaughterCarnivalActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

public class SlaughterCarnivalActivityService {

    public static SlaughterCarnivalActivityService instance;

    protected GameStorageManager storageManager;

    /**
     * key: 活动id
     */
    private final ConcurrentHashMap<Long, Ranking> rankMap = new ConcurrentHashMap<Long, Ranking>();
    public static int broadcast_valid_time = 3600 * 24;

    private Set<Integer> pvpMapNodeSet;

    public SlaughterCarnivalActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }


    public void create(UserSlaughterCarnivalActivity userSlaughter) {
        this.storageManager.create(userSlaughter);
    }

    public void update(UserSlaughterCarnivalActivity userSlaughter) {
        this.storageManager.update(userSlaughter);
    }

    public void create(ActivitySlaughterCarnivalState state) {
        this.storageManager.create(state);
    }

    public void update(ActivitySlaughterCarnivalState state) {
        this.storageManager.update(state);
    }

    public ActivitySlaughterCarnivalState getSlaughterCarnivalState(long id) {
        return this.storageManager.get(ActivitySlaughterCarnivalState.class, id);
    }

    public UserSlaughterCarnivalActivity findUserSlaughterInfo(long userId, long activityId) {
        List<UserSlaughterCarnivalActivity> list = this.storageManager.query(UserSlaughterCarnivalActivity.class, userId);
        for (UserSlaughterCarnivalActivity l : list) {
            if (l.getActivityId() == activityId) {
                if (l.getTaskLevel() == 0) {
                    initTaskLevel(l);
                    this.update(l);
                }
                return l;
            }
        }
        UserSlaughterCarnivalActivity userSlaughter = new UserSlaughterCarnivalActivity();
        userSlaughter.setActivityId(activityId);
        userSlaughter.setUserId(userId);
        userSlaughter.setEnterTime(Time.nowLong());
        initTaskLevel(userSlaughter);
        this.create(userSlaughter);
        return userSlaughter;
    }

    public List<UserSlaughterCarnivalActivity> findUserSlaughterList(long userId) {
        List<UserSlaughterCarnivalActivity> list = this.storageManager.query(UserSlaughterCarnivalActivity.class, userId);
        return list;
    }

    public boolean canJumpServer(long userId) {
        List<UserSlaughterCarnivalActivity> list = this.storageManager.query(UserSlaughterCarnivalActivity.class, userId);
        for (UserSlaughterCarnivalActivity userSlaughter : list) {
            if (userSlaughter.hasSoldier()) {
                return false;
            }
        }
        return true;
    }


    private void initTaskLevel(UserSlaughterCarnivalActivity userSlaughter) {
        int cityLevel = CityService.instance.getCityLevel(userSlaughter.getUserId());
        SlaughterCarnivalActivityConf conf = SlaughterCarnivalActivityManager.instance.getActivity(userSlaughter.getActivityId());
        userSlaughter.setUserCityLevel(cityLevel);
        userSlaughter.setTaskLevel(conf.getTaskLevel(cityLevel));
    }

    public void onBootstrap() {
        this.rankMap.clear();
        SlaughterCarnivalActivityConf conf = SlaughterCarnivalActivityManager.instance.getCurrentActivity();
        if (conf != null) {
            loadAndGetRankData(conf.getId());
        }
        initPvpMapNodeSet();
    }

    private void initPvpMapNodeSet() {
        this.pvpMapNodeSet = new HashSet<Integer>();
        for (BattleSceneConf conf : ConfigManager.getInstance().getBattleSceneConfMap().values()) {
            if (conf.getCharacter() == BattleCharacter.attack && conf.getBattleType() == 0 && conf.isPvp()) {
                pvpMapNodeSet.add(conf.getGid());
            }
        }
    }

    public boolean isPvpNode(int gid) {
        return pvpMapNodeSet.contains(gid);
    }

    public synchronized Ranking loadAndGetRankData(long activityId) {
        if (this.rankMap.containsKey(activityId)) {
            return rankMap.get(activityId);
        }

        Ranking ranking = new Ranking(RankInfoType.SlaughterCarnivalActivityRank);
        List<Map> resultMap = this.storageManager.getDbTool().getList(
                "select user_id, score from  " + UserSlaughterCarnivalActivity.EntryTableName + " where activity_id=? and score > 0",
                new Object[] { activityId });
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            long score = ((Number) row.get("score")).longValue();
            ranking.recordRanking(userId, score, userId);
        }
        rankMap.put(activityId, ranking);
        return ranking;
    }


    public void checkActivityConf(SlaughterCarnivalActivityConf conf) {
        ActivitySlaughterCarnivalState state = this.getSlaughterCarnivalState(conf.getId());
        if (state == null) {
            state = new ActivitySlaughterCarnivalState();
            state.setActivityId(conf.getId());
            this.create(state);
        }
        if (!state.isSendRankMail()) {
            state.setStartTime(conf.getBase().getBeginTime());
            state.setFinishTime(conf.getBase().getEndTime());
            this.update(state);
            if (conf.getBase().isEnable() && Time.nowLong() - conf.getBase().getEndTime() * 1000L < 7L * Time.Day) {//保险系统，已经结束7天以上的活动就不考虑相关邮件发送了
                long delay = Math.max(0, conf.getBase().getEndTime() * 1000L - Time.nowLong() + 5 * 60 * 1000L);
                ScheduleEventManager.instance.submit(new FinishSlaughterCarnivalActivityEvent(conf.getId(), delay));
            }
        }

        if (!state.isReturnWoundSoldier()) {
            state.setStartTime(conf.getBase().getBeginTime());
            state.setFinishTime(conf.getBase().getEndTime());
            this.update(state);
            if (conf.getBase().isEnable() && Time.nowLong() - conf.getBase().getEndTime() * 1000L < 7L * Time.Day) {//保险系统，已经结束7天以上的活动就不考虑相关邮件发送了
                //加一个1分钟延时主要是避免和玩家的手工操作冲突
                long delay = Math.max(0, conf.getViewEndTime() * Time.Second - Time.nowLong() + 1 * Time.Minute);
                ScheduleEventManager.instance.submit(new ReturnSlaughterCarnivalSoldierEvent(conf.getId(), delay));
            }
        }
    }

    public void addWoundedSoldiers(UserInfo userInfo, long slaughterCarnivalId, Map<Integer, Integer> woundedSoldiers) {
        MapNodeManager.getInstance().lockUser(userInfo.getId());
        UserSlaughterCarnivalActivity userSlaughter = this.findUserSlaughterInfo(userInfo.getId(), slaughterCarnivalId);
        boolean needRefresh = !userSlaughter.hasSoldier();
        userSlaughter.addWounds(woundedSoldiers);
        this.update(userSlaughter);
        if (needRefresh) {
            SlaughterCarnivalActivityConf conf = SlaughterCarnivalActivityManager.instance.getActivity(slaughterCarnivalId);
            SlaughterCarnivalActivityManager.instance.sendActivity(conf, userInfo);
        }
    }

    public void recordKillSoldier(UserInfo user, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackers, Set<Long> defenders, float globalKillRate, boolean isUserRateLimit,
            long slaughterCarnivalId, Map<Long, Map<Integer, Double>> specialDamageMap, boolean isAllianceCarnivalCity) {
        try {
            UserSlaughterCarnivalActivity userSlaughter = this.findUserSlaughterInfo(user.getId(), slaughterCarnivalId);
            Map<Long, Float> cycleActivityKillRates = new HashMap<Long, Float>(getKillPointRatio(userSlaughter.getAttackRecordMap()));
            Map<String, Float> cycleActivityIpRates = this.getKillPointIpRatio(userSlaughter.getIpMap());
            Map<String, Float> cycleActivityDeviceIdRates = this.getKillPointDeviceIdRatio(userSlaughter.getDeviceMap());

            Map<Integer, Integer> allDeathSoldiers = new HashMap<Integer, Integer>();
            float rate = KillScoreManager.calcKillSoliderRate(user.getId(), killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders,
                    globalKillRate, allDeathSoldiers, isUserRateLimit, cycleActivityKillRates, cycleActivityIpRates, cycleActivityDeviceIdRates);
            recordKillSoldier(user, allDeathSoldiers, rate, userSlaughter, attackers.contains(user.getId()), specialDamageMap.getOrDefault(user.getId(), new HashMap<>()) , isAllianceCarnivalCity);
        } catch (Exception e) {
            LoggerService.error("slaughter carnival activity .recordKillSolider error.", e);
        }
    }

    private void recordKillSoldier(UserInfo user, Map<Integer, Integer> allDeathSoldiers, float rate, UserSlaughterCarnivalActivity userSlaughter,
            boolean isAttack, Map<Integer, Double> specialDamageMap, boolean isAllianceCarnivalCity) {
        SlaughterCarnivalActivityConf conf = SlaughterCarnivalActivityManager.instance.getActivity(userSlaughter.getActivityId());
        if (conf != null) {
        	float defPer = isAllianceCarnivalCity ? 1.0f : GlobalConf.instance.getSlaughterCarnivalDefenceScorePercent();
            long originalAddScore = (long) (conf.getScore(allDeathSoldiers) * rate);
            long addScore = isAttack ? originalAddScore : (long) (originalAddScore * defPer);
            long specialDamageScore = (long) (conf.getSpecialDamageScore(specialDamageMap) * rate);
            addScore += (isAttack ? specialDamageScore : (long) (specialDamageScore * defPer));
            userSlaughter.setScore(userSlaughter.getScore() + addScore);
            if (isAttack) {
                userSlaughter.setAttackScore(userSlaughter.getAttackScore() + addScore);
            } else {
                userSlaughter.setDefenceScore(userSlaughter.getDefenceScore() + addScore);
            }
            this.update(userSlaughter);
            checkActivityGoal(conf, userSlaughter);
            addActivityScoreLog(user.getId(), allDeathSoldiers, rate, userSlaughter.getScore(), conf);
            LoggerService.debug("slaughter carnival add score!user={}, soldiers={}, specialDamage={}, rate={}, isAttack={}, originalAddScore={}, specialDamageScore={}, addScore={}, totalScore={}",
                    user.getId(), JsonUtils.toString(allDeathSoldiers), JsonUtils.toString(specialDamageMap), rate, isAttack, originalAddScore, specialDamageScore, addScore, userSlaughter.getScore());
            this.updateRanking(userSlaughter.getActivityId(), userSlaughter.getUserId(), userSlaughter.getScore());
        }
    }

    private void addActivityScoreLog(long userId, Map<Integer, Integer> soldiers, float rate, long total, SlaughterCarnivalActivityConf conf) {
        try {
            for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
                Map<Integer, Integer> singleMap = new HashMap<Integer, Integer>();
                singleMap.put(entry.getKey(), entry.getValue());
                long score = conf.getScore(singleMap);
                RewardLog log = new RewardLog(entry.getKey(), entry.getValue(), String.valueOf(score), String.valueOf(rate), String.valueOf(total));
                log.setLogName("slaughter_carnival_score");
                RequestContext.addRewardLog(userId, log);
                singleMap.clear();
            }
        } catch (Exception e) {
            LoggerService.error("slaughter carnival add score log error!", e);
        }
    }

    private void checkActivityGoal(SlaughterCarnivalActivityConf conf, UserSlaughterCarnivalActivity userSlaughter) {
        LevelRewardConf levelRewardConf = conf.getTaskRewardConf(userSlaughter.getTaskLevel());
        for (int i = 0; i < levelRewardConf.getStageCount(); ++i) {
            if (!userSlaughter.isFinishTarget(i) && userSlaughter.getScore() >= levelRewardConf.getStageRewardConf(i).target) {
                Mails.sendFinishSlaughterCarnivalStageMail(AccountService.instance.getUserInfo(userSlaughter.getUserId()), conf, userSlaughter.getScore(),
                        levelRewardConf.getStageRewardConf(i).rewards);
                userSlaughter.addFinishTarget(i);
                this.update(userSlaughter);
                int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(levelRewardConf.getStageRewardConf(i).rewards);
                if(rewardPopularity > 0) {
                    WorldUser wu = WorldUserManager.getInstance().getUserRead(userSlaughter.getUserId());
                    if (wu != null) {
                        PopularityService.instance.log(userSlaughter.getUserId(), wu.getAllianceId(), PopularityLogType.user, PopularityLogSource.slaughter, rewardPopularity, rewardPopularity);
                    }
                }
            }
        }
    }

    private Map<Long, Float> getKillPointRatio(Map<Long, Integer> attackRecordMap) {
        Map<Long, Float> map = new HashMap<Long, Float>();
        for (Entry<Long, Integer> entry : attackRecordMap.entrySet()) {
            int value = entry.getValue() - 1;
            if (value < 0) {
                value = 0;
            }
            Float limit = 1.0f;
            if (value < GlobalConf.instance.getKillPointRatio().size()) {
                limit = GlobalConf.instance.getKillPointRatio().get(value);
            } else {
                limit = GlobalConf.instance.getKillPointRatio().get(GlobalConf.instance.getKillPointRatio().size() - 1);
            }
            map.put(entry.getKey(), limit);
        }
        return map;
    }

    private Map<String, Float> getKillPointIpRatio(Map<String, Integer> ipMap) {
        Map<String, Float> map = new HashMap<String, Float>();
        if (GlobalConf.instance.getKillPointIpRatio() == null || GlobalConf.instance.getKillPointIpRatio().size() == 0) {
            return map;
        }
        for (Entry<String, Integer> entry : ipMap.entrySet()) {
            int value = entry.getValue() - 1;
            if (value < 0) {
                value = 0;
            }
            Float limit = 1.0f;
            if (value < GlobalConf.instance.getKillPointIpRatio().size()) {
                limit = GlobalConf.instance.getKillPointIpRatio().get(value);
            } else {
                limit = GlobalConf.instance.getKillPointIpRatio().get(GlobalConf.instance.getKillPointIpRatio().size() - 1);
            }
            map.put(entry.getKey(), limit);
        }
        return map;
    }

    public Map<String, Float> getKillPointDeviceIdRatio(Map<String, Integer> deviceMap) {
        Map<String, Float> map = new HashMap<String, Float>();
        if (GlobalConf.instance.getKillPointDeviceIdRatio() == null || GlobalConf.instance.getKillPointDeviceIdRatio().size() == 0) {
            return map;
        }
        for (Entry<String, Integer> entry : deviceMap.entrySet()) {
            int value = entry.getValue() - 1;
            if (value < 0) {
                value = 0;
            }
            Float limit = 1.0f;
            if (value < GlobalConf.instance.getKillPointDeviceIdRatio().size()) {
                limit = GlobalConf.instance.getKillPointDeviceIdRatio().get(value);
            } else {
                limit = GlobalConf.instance.getKillPointDeviceIdRatio().get(GlobalConf.instance.getKillPointDeviceIdRatio().size() - 1);
            }
            map.put(entry.getKey(), limit);
        }
        return map;
    }

    public void updateAttackRecord(Set<Long> attackers, Set<Long> defenders, long mainSefUserId, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap, long slaughterCarnivalId) {
        try {
            for (Long attackerUserId : attackers) {
                if (attackerUserId == UserInfo.NO_USER) {
                    continue;
                }
                UserInfo user = AccountService.instance.getUserInfo(attackerUserId);
                if (!user.isLocalUser()) {
                    continue;
                }
                UserSlaughterCarnivalActivity userSlaughter = this.findUserSlaughterInfo(attackerUserId, slaughterCarnivalId);
                boolean update = false;
                for (Long defanceUserId : defenders) {
                    if (defanceUserId == UserInfo.NO_USER) {
                        continue;
                    }
                    if (defanceUserId == mainSefUserId
                            || CycleGroupRankActManager.getDefenceSolderPopCount(defanceUserId, woundedSoliderMap, deathSoliderMap) >= GlobalConf.instance
                                    .getAssistDefenseMinTroops()) {
                        userSlaughter.addAttackRecord(defanceUserId, 1);
                        userSlaughter.addIp(AccountExtService.instance.getUserIp(defanceUserId));
                        userSlaughter.addDevice(AccountExtService.instance.getCurrentDeviceId(defanceUserId));
                        update = true;
                    }
                }
                if (update) {
                    this.update(userSlaughter);
                }
            }
        } catch (Exception e) {
            LoggerService.error("slaughter carnival update attack record error.", e);
        }
    }

    public void cureTroop(UserSlaughterCarnivalActivity userSlaughter, List<Integer> soldierList, boolean directComplete) {
        List<BuildingProduction> newProdList = Lists.newArrayList();
        for (int i = 0; i < soldierList.size(); i += 2) {
            newProdList.add(new BuildingProduction(soldierList.get(i), soldierList.get(i + 1)));
        }
        Map<Integer, Integer> woundedMap = userSlaughter.getWoundMap();
        Map<Integer, Integer> cureMap = new HashMap<Integer, Integer>();
        for (BuildingProduction bp : newProdList) {
            Integer totalWounded = woundedMap.get(bp.getProductionType());
            if (totalWounded == null || totalWounded < bp.getProductionCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
            Assertion.isTrue(!cureMap.containsKey(bp.getProductionType()), "soldier duplicated!user=%d, soldiers=%s", userSlaughter.getUserId(),
                    JsonUtils.toString(soldierList));
            cureMap.put(bp.getProductionType(), bp.getProductionCount());
        }

        int useTime = WarriorConfManager.getInstance().calcFinishTime(newProdList);
        UserInfo user = AccountService.instance.getUserInfo(userSlaughter.getUserId());
        Building building = CityService.instance.getBuilding(user, GlobalType.cityHospital.id());
        useTime = CityService.instance.getAllUpRecruit(user, building.getGid(), building.getLevel(), useTime);
        useTime = (int) (useTime * GlobalConf.instance.getSlaughterCarnivalCureTimePercent());

        userSlaughter.setCureMap(cureMap);
        if (directComplete) {
            int mojo = RewardService.getInstance().getMojoByTime(user, useTime);
            LoggerService.debug("directComplete produce  time {} cost mojo={}", useTime, mojo);
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojo);
            userSlaughter.setCureFinishTime(Time.nowLong());
            harvestTroop(userSlaughter);
        } else {
            userSlaughter.setCureFinishTime(Time.nowLong() + useTime * Time.Second);
        }
        this.update(userSlaughter);
        addCureHintEvent(userSlaughter);
    }

    private void addCureHintEvent(UserSlaughterCarnivalActivity userSlaughter) {
        if (userSlaughter.getCureMap().size() > 0) {
            long delay = userSlaughter.getCureFinishTime() - Time.nowLong() + 1;
            if (delay > 0) {
                ScheduleEventManager.instance.submit(new FinishSlaughterCarnivalCureHintEvent(userSlaughter.getUserId(), userSlaughter.getActivityId(), delay));
            }
        }
    }

    public void harvestTroop(UserSlaughterCarnivalActivity userSlaughter) {
        UserInfo user = AccountService.instance.getUserInfo(userSlaughter.getUserId());

        ArmyService.instance.addSoldiers(user, userSlaughter.getCureMap(), "slaughterCarnivalHarvest");
        userSlaughter.removeCuredSoldiers();
        this.update(userSlaughter);
        UserStatisticService.instance.refreshTroop(user);
    }

    public void speedUp(UserSlaughterCarnivalActivity userSlaughter, int gid, int level, int count, boolean useMojo) {
        int needTime = Math.max(0, (int) ((userSlaughter.getCureFinishTime() - Time.nowLong()) / 1000));
        if (needTime <= 0) {
            return;
        }

        UserInfo user = AccountService.instance.getUserInfo(userSlaughter.getUserId());
        if (useMojo) {
            int mojo = RewardService.getInstance().getMojoByTime(user, needTime);
            LoggerService.debug("directComplete produce  time {} cost mojo={}", needTime, mojo);
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojo);
            userSlaughter.setCureFinishTime(Time.nowLong());
            harvestTroop(userSlaughter);
        } else {
            int realCount = 0;
            int itemTime = ItemConfManager.getInstance().getItemLevelConf(gid, level).getEffectValue1();
            for (int i = 1; i <= count; i++) {
                realCount = i;
                if (realCount * itemTime >= needTime) {
                    break;
                }
            }
            RewardService.getInstance().pay(user, gid, realCount, level);
            userSlaughter.setCureFinishTime(userSlaughter.getCureFinishTime() - realCount * itemTime * Time.Second);
            this.update(userSlaughter);
            addCureHintEvent(userSlaughter);
        }
    }
    
    public void speedUp(UserSlaughterCarnivalActivity userSlaughter, boolean useMojo,List<Integer> speedUpItems) {
        int needTime = Math.max(0, (int) ((userSlaughter.getCureFinishTime() - Time.nowLong()) / 1000));
        if (needTime <= 0) {
            return;
        }

        UserInfo user = AccountService.instance.getUserInfo(userSlaughter.getUserId());
        if (useMojo) {
            int mojo = RewardService.getInstance().getMojoByTime(user, needTime);
            LoggerService.debug("directComplete produce  time {} cost mojo={}", needTime, mojo);
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojo);
            userSlaughter.setCureFinishTime(Time.nowLong());
            harvestTroop(userSlaughter);
            UserRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.SpeedUp, needTime / 60);
            AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.healingSpeedUp.id(), needTime / 60);
            EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.healingSpeedUp, needTime / 60);
            //黑五加速
            ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), needTime / 60);
            BigHitActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), needTime / 60);

            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), needTime / 60);
            BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.SPEED_UP, needTime / 60);
            ActivityService.instance.recordAnniCakeTask(user.getId(), TaskTypeEnum.SPEED_UP, needTime / 60);
            UraniumWishCardActivityService.instance.recordTask(user.getId(), TaskTypeEnum.SPEED_UP, needTime / 60);
            SurpriseBoxService.getInstance().recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP, needTime / 60);

        } else {
        	int speedTime = 0;
	    	for (int i = 0; i < speedUpItems.size(); i += 3) {
	    		 int gid = speedUpItems.get(i);
	    		 int level = speedUpItems.get(i+1);
	    		 int count = speedUpItems.get(i+2);
	    		 int realCount = 0;
	    		 int time = 0;
	             int itemTime = ItemConfManager.getInstance().getItemLevelConf(gid, level).getEffectValue1();
	             for (int j = 1; j <= count; j++) {
	            	 realCount = j;
	            	 time =  realCount * itemTime;
	            	 if(time >= needTime) {
	            		 break;
	            	 }
	             }
	             speedTime += time;
                RewardService.getInstance().pay(user, gid, realCount, level);
                if (speedTime >= needTime) {
                    break;
                }
            }
            userSlaughter.setCureFinishTime(userSlaughter.getCureFinishTime() - speedTime * Time.Second);
            this.update(userSlaughter);
            addCureHintEvent(userSlaughter);
            UserRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.SpeedUp, speedTime / 60);
            AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.healingSpeedUp.id(), speedTime / 60);
            EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.healingSpeedUp, speedTime / 60);
            //黑五加速
            ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), needTime / 60);
            BigHitActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), needTime / 60);
            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), needTime / 60);
            BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.SPEED_UP, needTime / 60);
            ActivityService.instance.recordAnniCakeTask(user.getId(), TaskTypeEnum.SPEED_UP, needTime / 60);
            UraniumWishCardActivityService.instance.recordTask(user.getId(), TaskTypeEnum.SPEED_UP, needTime / 60);
            SurpriseBoxService.getInstance().recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP, needTime / 60);
            ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.SPEED_UP, needTime / 60);
        }
    }

    private void updateRanking(long activityId, long userId, long score) {
        Ranking rank = this.loadAndGetRankData(activityId);
        rank.recordRanking(userId, score, userId);
    }

    public void finishRankReward(ActivitySlaughterCarnivalState state) {
        SlaughterCarnivalActivityConf conf = SlaughterCarnivalActivityManager.instance.getActivity(state.getActivityId());
        if (conf == null) {
            LoggerService.error("slaughterCarnival send reward mail error! can not find conf!id=", state.getActivityId());
        } else {
            Ranking rank = this.loadAndGetRankData(state.getActivityId());
            sendRankReward(state.getActivityId(), conf, rank);
            broadcastRankMail(rank, conf);
            state.setSendRankMail(true);
            state.setSendRankTime(Time.nowInt());
            this.update(state);
            LoggerService.debug("finish slaughterCarnivalActivity reward mail!id=", state.getActivityId());
        }

    }

    public Map<Long, Long> getRankMap(long activityId, int limitCnt) {
        Map<Long, Long> map = new LinkedHashMap<Long, Long>();
        List<Map> rows = GameStorageManager.getInstance().getDbTool().getList("select user_id, score from  " + UserSlaughterCarnivalActivity.EntryTableName
                + " where activity_id=? and score > 0 order by score desc , user_id asc limit " + limitCnt, new Object[]{activityId});
        for (Map row : rows) {
            map.put(((Number) row.get("user_id")).longValue(), ((Number) row.get("score")).longValue());
        }
        return map;
    }

    private void broadcastRankMail(Ranking ranking, SlaughterCarnivalActivityConf conf) {
        int rankEnd = 10;
        if (ranking.size() == 0) {
            LoggerService.error("broadcase slaughter carnival rank size is 0!id={}", conf.getId());
        }

        // 大循环循环次数
        List<RankUnit> ranks = ranking.topN(rankEnd);
        String[] rankNames = new String[rankEnd];
        for (int i = 0; i < ranks.size(); i++) {
            RankUnit rankUnit = ranks.get(i);
            UserInfo user = AccountService.instance.getUserInfo(rankUnit.getId());
            if (user == null) {
                LoggerService.error(String.format("slaughter carnival activity user %d is invalid ", rankUnit.getId()));
                rankNames[i] = "";
            } else {
                rankNames[i] = user.getName();
                if (user.getAllianceId() > 0) {
                    AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
                    if (alliance != null) {
                        rankNames[i] = "(" + alliance.getShortName() + ")" + user.getName();
                    }
                }
            }
        }

        for (int i = ranks.size(); i < rankNames.length; ++i) {
            rankNames[i] = "";
        }

        if (conf.getBase().getl10nTextNull(SlaughterCarnivalActivityConf.broadcast_title, GameLanguage.en_US) == null
                || conf.getBase().getl10nTextNull(SlaughterCarnivalActivityConf.broadcast_content, GameLanguage.en_US) == null) {
            LoggerService.error("broadcast slaughter carnival rank error, title or content is null ");
            return;
        }

        MailText titleText = new MailText();
        titleText.setType(MailTextType.Title);
        titleText.setDefaultLan(GameLanguage.en_US);

        MailText contentText = new MailText();
        contentText.setDefaultLan(GameLanguage.en_US);
        contentText.setType(MailTextType.Content);
        TextService.instance.create(titleText);
        TextService.instance.create(contentText);
        for (GameLanguage lan : GameLanguage.values()) {
            String mailTitle = conf.getBase().getTitle(lan);
            String title = conf.getBase().getl10nTextNull(SlaughterCarnivalActivityConf.broadcast_title, lan);
            String content = conf.getBase().getl10nTextNull(SlaughterCarnivalActivityConf.broadcast_content, lan, mailTitle, rankNames[0], rankNames[0],
                    rankNames[1], rankNames[2], rankNames[3], rankNames[4], rankNames[5], rankNames[6], rankNames[7], rankNames[8], rankNames[9]);
            if (content != null) {
                TextService.instance.addMailLanguageText(contentText, lan, content);
            }
            if (title != null) {
                TextService.instance.addMailLanguageText(titleText, lan, title);
            }
        }
        TextService.instance.loadMailLanguageTextList(UserInfo.ADMIN_USER, titleText);
        TextService.instance.loadMailLanguageTextList(UserInfo.ADMIN_USER, contentText);
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setTitleId(titleText.getId());
        broadcast.setContentId(contentText.getId());
        broadcast.setSendTime(Time.nowInt());
        broadcast.setStart(Time.nowInt());
        broadcast.setEnd(Time.nowInt() + broadcast_valid_time);
        broadcast.setMailType(MailType.SysAnno);
        MailService.instance.create(broadcast);
    }

    private void sendRankReward(long activityId, SlaughterCarnivalActivityConf conf, Ranking rank) {
        List<ActivityRankRewardConf> confs = conf.getRankConfList();
        List<Long> userList = rank.greatThan(0);
        LoggerService.debug("send slaughter carnival activity rank reward!activity id={}, usercount={}, confcount={}", activityId, userList.size(),
                confs.size());
        for (int index = 0, confIndex = 0; index < userList.size() && confIndex < confs.size(); index++) {
            long userId = userList.get(index);
            int rankNumber = index;
            while (confIndex < confs.size() && !confs.get(confIndex).isCurrentReward(rankNumber + 1)) {
                confIndex++;
            }
            if (confIndex < confs.size()) {
                List<Reward> rewards = confs.get(confIndex).getRewards();
                Mails.sendSlaughterCarnivalActivityRankMail(AccountService.instance.getUserInfo(userId), conf, rankNumber + 1, rewards);
                int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
                if(rewardPopularity > 0) {
                    WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                    if (wu != null) {
                        PopularityService.instance.log(userId, wu.getAllianceId(), PopularityLogType.user, PopularityLogSource.slaughter, rewardPopularity, rewardPopularity);
                    }
                }
                LoggerService.debug("send slaughter carnival activity rank reward!user = {}, activity id={}, rankNumber={}, rewards={}", userId, activityId,
                        rankNumber, JsonUtils.toString(rewards));
            }
        }

    }

    public void returnWoundSoldiers(final ActivitySlaughterCarnivalState state) {
        List<UserSlaughterCarnivalActivity> userSlaughters = this.storageManager.getDbTool().queryList(
                "select * from " + UserSlaughterCarnivalActivity.EntryTableName + " where activity_id=? and return_wound_soldier=0",
                UserSlaughterCarnivalActivity.class, new Object[] { state.getActivityId() });
        boolean needNext = false;
        for (final UserSlaughterCarnivalActivity userSlaughter : userSlaughters) {
            if (WorldUserManager.getInstance().isLocalUser(userSlaughter.getUserId())) {
                if (userSlaughter.hasSoldier()) {
                    needNext = true;
                    ScheduleEventManager.instance.submit(new ScheduleEvent() {
                        @Override
                        public void exec() { //因为访问Army要锁点,所以单独拆出来
                            SlaughterCarnivalActivityService.instance.returnWoundSoldiers(state.getActivityId(), userSlaughter.getUserId());
                        }
                    });
                } else {
                    userSlaughter.finishReturn();
                    this.update(userSlaughter);
                }
            }
        }
        if (!needNext) {
            state.setReturnWoundSoldier(true);
            state.setReturnWoundTime(Time.nowInt());
            this.update(state);
        }
    }

    protected void returnWoundSoldiers(long activityId, long userId) {
        MapNodeManager.getInstance().lockUser(userId);
        UserSlaughterCarnivalActivity userSlaughter = this.findUserSlaughterInfo(userId, activityId);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (userSlaughter.getWoundMap().size() > 0) {
            ArmyService.instance.addSoldiers(user, userSlaughter.getWoundMap(), "return_slaughter");
        }
        LoggerService.debug("return slaughter carnival soldiers!activityid={}, user={}, wound={}, cure={}", activityId, userId,
                JsonUtils.toString(userSlaughter.getWoundMap()), JsonUtils.toString(userSlaughter.getCureMap()));
        userSlaughter.finishReturn();
        this.update(userSlaughter);
        SlaughterCarnivalActivityConf conf = SlaughterCarnivalActivityManager.instance.getActivity(activityId);
        Mails.sendSlaughterCarnivalReturnSoldierMail(user, conf);
    }

    public void autoFinishCure(UserSlaughterCarnivalActivity userSlaughter) {
        if (userSlaughter.hasSoldier()) {
            Map<Integer, Integer> cureMap = new TreeMap<Integer, Integer>(userSlaughter.getWoundMap());
            userSlaughter.setCureMap(cureMap);
            userSlaughter.setCureFinishTime(Time.nowLong() - 1);
            this.update(userSlaughter);
            LoggerService.debug("activity {} has finished! auto cure all troop! user={}", userSlaughter.getActivityId(), userSlaughter.getUserId());
        }
    }
}
