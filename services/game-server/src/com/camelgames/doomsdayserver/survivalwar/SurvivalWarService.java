package com.camelgames.doomsdayserver.survivalwar;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.GameEnums.SurvivalTaskStatus;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarBuyLog;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarLog;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarRoundStage;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AllianceRelation;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.SurvivalWarItem;
import com.camelgames.doomsdayserver.bean.SurvivalWarUserScore;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.activity.common.SurvivalWarActivityConf;
import com.camelgames.doomsdayserver.bean.mail.SpyEquip;
import com.camelgames.doomsdayserver.bean.mail.SpyFighter;
import com.camelgames.doomsdayserver.bean.mail.SpyHero;
import com.camelgames.doomsdayserver.bean.mail.SpyTitan;
import com.camelgames.doomsdayserver.bean.oplog.OperateSurvivalWarLog;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarItemConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarPayStageRewardConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarStageRewardConf;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarFightTime;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarRoundInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarStatus;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSurvivalWarGoal;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AcademyTechService;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.ArmamentService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.EquipService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MatrixService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UserTechService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WallService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.common.SurvivalWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRelationService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalActServer;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAlliLadder;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagTask;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarUserLadder;
import com.camelgames.doomsdayserver.survivalwar.bean.gamedb.SurvivalWarItemBuy;
import com.camelgames.doomsdayserver.survivalwar.bean.gamedb.SurvivalWarUser;
import com.camelgames.doomsdayserver.survivalwar.bean.gamedb.SurvivalWarUserInspire;
import com.camelgames.doomsdayserver.survivalwar.schedules.CheckSurvivalWarEvent;
import com.camelgames.doomsdayserver.survivalwar.schedules.SurvivalWarUpdateRankEvent;
import com.camelgames.doomsdayserver.survivalwar.schedules.UpdateSurvivalActServerEvent;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWEnterData;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWItem;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class SurvivalWarService {

    public static SurvivalWarService instance = new SurvivalWarService();

    public SurvivalWarService() {
        instance = this;
    }

    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(SurvivalWarUserInspire survivalWarUserInspire) {
        this.storageManager.create(survivalWarUserInspire);
    }

    public void update(SurvivalWarUserInspire survivalWarUserInspire) {
        this.storageManager.update(survivalWarUserInspire);
    }

    public SurvivalWarUserInspire getUserInspire(long userId, long warId) {
        List<SurvivalWarUserInspire> userInsList = this.storageManager.query(SurvivalWarUserInspire.class, userId);
        return userInsList.stream().filter(userIns -> userIns.getWarId() == warId).findFirst().orElse(null);
    }

    public SurvivalWarUserInspire getOrCreateUserInspire(long userId, long warId, long activityId, int round, long allianceId) {
        SurvivalWarUserInspire userInspire = getUserInspire(userId, warId);
        if (userInspire == null) {
            userInspire = new SurvivalWarUserInspire();
            userInspire.setUserId(userId);
            userInspire.setWarId(warId);
            userInspire.setRoundId(round);
            userInspire.setActivityId(activityId);
            userInspire.setAllianceId(allianceId);
            create(userInspire);
        }
        return userInspire;
    }

    public void create(SurvivalWarUserScore survivalWarUser) {
        this.storageManager.create(survivalWarUser);
    }

    public void delete(SurvivalWarUserScore survivalWarUser) {
        this.storageManager.delete(survivalWarUser);
    }

    public void update(SurvivalWarUserScore survivalWarUser) {
        this.storageManager.update(survivalWarUser);
    }

    private List<SurvivalWarUserScore> getSurvivalWarUserScoreList(long userId) {
        return this.storageManager.query(SurvivalWarUserScore.class, userId);
    }

    public SurvivalWarUserScore getSurvivalWarUserScore(long userId, long activityId, int roundId) {
        return getSurvivalWarUserScoreList(userId).stream()
                .filter(user -> user.getActivityId() == activityId && user.getRoundId() == roundId)
                .findFirst().orElse(null);
    }

    public SurvivalWarUserScore getOrCreateSurvivalWarUserScore(long userId, long activityId, int roundId) {
        SurvivalWarUserScore userScore = getSurvivalWarUserScore(userId, activityId, roundId);
        if (userScore == null) {
            userScore = new SurvivalWarUserScore();
            userScore.setUserId(userId);
            userScore.setActivityId(activityId);
            userScore.setRoundId(roundId);
            create(userScore);
        }
        return userScore;
    }

    public void create(SurvivalWarUserLadder survivalWarAlliLadder) {
        SurvivalWarDbToolManager.instance.getWriteDbTool().save(survivalWarAlliLadder);
    }

    public void update(SurvivalWarUserLadder survivalWarAlliLadder) {
        SurvivalWarDbToolManager.instance.getWriteDbTool().update(survivalWarAlliLadder);
    }

    public SurvivalWarUserLadder findSurvivalWarUserLadder(long userId, long activityId) {
        List<SurvivalWarUserLadder> ladders = SurvivalWarDbToolManager.instance.getReadDbTool().findBy(SurvivalWarUserLadder.class, new String[] {"user_id", "activity_id"}, new Object[] {userId, activityId});
        return ladders.stream().findFirst().orElse(null);
    }

    public void create(SurvivalWarAlliLadder survivalWarAlliLadder) {
        SurvivalWarDbToolManager.instance.getWriteDbTool().save(survivalWarAlliLadder);
    }

    public void update(SurvivalWarAlliLadder survivalWarAlliLadder) {
        SurvivalWarDbToolManager.instance.getWriteDbTool().update(survivalWarAlliLadder);
    }

    public SurvivalWarAlliLadder findSurvivalWarAlliLadder(long allianceId, long activityId) {
        List<SurvivalWarAlliLadder> ladders = SurvivalWarDbToolManager.instance.getReadDbTool().findBy(SurvivalWarAlliLadder.class, new String[] {"alliance_id", "activity_id"}, new Object[] {allianceId, activityId});
        return ladders.stream().findFirst().orElse(null);
    }

    public List<SurvivalWarAlliLadder> findSurvivalWarAlliLadderList(long allianceId) {
        return SurvivalWarDbToolManager.instance.getReadDbTool().findBy(SurvivalWarAlliLadder.class, new String[] {"alliance_id"}, new Object[] {allianceId});
    }

    public List<SurvivalWarAlliLadder> findSurvivalWarAlliLadderList(JdbcDBTool dbTool, long allianceId, int count) {
        return dbTool.queryList("select * from " + SurvivalWarAlliLadder.EntryTableName
                + " where alliance_id=? order by season_idx desc limit ?", SurvivalWarAlliLadder.class, new Object[] {allianceId, count});
    }

    public void create(SurvivalWarUser survivalWarUser) {
        this.storageManager.create(survivalWarUser);
    }

    public void update(SurvivalWarUser survivalWarUser) {
        this.storageManager.update(survivalWarUser);
    }

    public SurvivalWarUser getSurvivalWarUser(long userId) {
        return this.storageManager.getCross(SurvivalWarUser.class, userId);
    }

    public SurvivalWarUser getOrCreateSurvivalWarUser(long userId) {
        SurvivalWarUser survivalWarUser = getSurvivalWarUser(userId);
        if (survivalWarUser == null) {
            survivalWarUser = new SurvivalWarUser();
            survivalWarUser.setId(userId);
            create(survivalWarUser);
        }
        return survivalWarUser;
    }

    public void onBootstrap() {
        loadInitData();
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckSurvivalWarEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateSurvivalActServerEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new SurvivalWarUpdateRankEvent(), Time.Minute, Time.Minute);
    }

    public void loadInitData() {
        SurvivalWarDataManager.instance.loadServerConfigMap();
        SurvivalWarDataManager.instance.loadWarMap();
        SurvivalWarDataManager.instance.loadWarAlliMap();
        SurvivalWarDataManager.instance.loadAct();
    }

    public void syncAct() {
        List<Long> users = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : users) {
            syncAct(userId);
        }
    }

    public void syncAct(long userId) {
        List<ActivityExhibitionItem> items = SurvivalWarActivityManager.instance.getValidActivityExhibitionItems(userId);
        for (ActivityExhibitionItem item : items) {
            CommonResponse.addUpdateView(userId, item);
        }
    }

    public void processLogin(UserInfo user) {
        this.refreshSurvivalWarData(user.getId());
        this.checkS0Item(user);
    }

    // 扣除先锋赛季的部分道具
    private void checkS0Item(UserInfo user) {
        SurvivalWarUser swUser = getOrCreateSurvivalWarUser(user.getId());
        if (swUser.isRecycleItem()) {
            return;
        }
        swUser.setRecycleItem(true);
        update(swUser);
        SurvivalWarItem item = findItem(user.getId(), GlobalType.itemSurvivalTroopExpend1.id());
        if (item == null) {
            return;
        }
        RewardService.getInstance().pay(user, item.getGid(), item.getLevel(), item.getCount());
        log("recycle_item", user.getId(), item.getGid(), item.getLevel(), item.getCount(), "", "", "", "");
        ArrayList<Reward> rewards = Lists.newArrayList(new Reward(GlobalType.survivalCoupons, item.getCount() * 120));
        SurvivalWarMailManager.sendRecycleS0ItemMail(user.getId(), rewards, item.getGid(), item.getCount());
    }

    public boolean isAllianceJoinWar(long allianceId) {
        if (allianceId == AllianceInfo.NO_ALLIANCE)
            return false;
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            SurvivalWar war = this.getCurrentWar(member.getUserId());
            if (war != null && war.getStartTime() <= Time.nowLong() && Time.nowLong() <= war.getEndTime()) {
                return true;
            }
        }
        return GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + AllianceMember.EntryTableName + " m, " + UserInfoExt.EntryTableName
                + " u where m.alliance_id=" + allianceId + " and m.user_id=u.id and u.survival_war_id>0") > 0;
    }

    /*
     * 刷新玩家的地格战斗数据，若玩家参与的地格战斗不存在或地格战斗已经结束，则玩家退出地格战斗
     */
    private void refreshSurvivalWarData(long userId) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        if (ext != null && ext.getSurvivalWarId() > 0) {
            SurvivalWar war = SurvivalWarDataManager.instance.findWar(ext.getSurvivalWarId());
            // 若玩家参与的地格战斗不存在，或战斗结束，玩家撤出战斗
            if (war != null && war.inFight()) {
                return;
            } else {
                leaveWar(userId);
            }
        }
    }

    public void leaveWar(long userId) {
        // 更新玩家的地格战斗数据
        AccountExtService.instance.updateSurvivalWar(userId, 0, 0);
        // 更新玩家的数据
        CommonResponse.updateUserSimpleView(userId);
    }

    public long getSurvivalWarId(long userId) {
        this.refreshSurvivalWarData(userId);
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        return ext == null || ext.getSurvivalWarId() == 0 ? 0 : ext.getSurvivalWarId();
    }

    public ViewSurvivalWarRoundInfo getRoundInfo(long userId, long activityId) {
        SurvivalAct currentAct = SurvivalWarDataManager.instance.getActById(activityId);
        if (currentAct == null) {
            return null;
        }
        // SurvivalWar currentWar = getCurrentWar(userId);
        // if (currentWar == null) {
        //     return null;
        // }
        return currentAct.toRoundInfoView(userId);
    }

    /**
     * 获取活动状态
     */
    public ViewSurvivalWarStatus getSurvivalWarStatus(long userId) {
//        UserInfo user = AccountService.instance.getUserInfo(userId);
//        this.refreshSurvivalWarData(userId);
//        SurvivalWarActivityConf conf = SurvivalWarActivityManager.instance.getCurAct();
//        if (conf == null) {
//            return null;
//        }
//        long now = Time.nowLong();
//        long mondayStart = SurvivalWarTimeManager.getCurMonday(Time.nowLong());
//        long sundayEnd = mondayStart + Time.Week;
//
//        // 为了开发服测试的方便,先处理有战斗,再处理无战斗的情况
//        SurvivalWar war = this.getCurrentWar(userId);
//        if (war != null) {
//            long seasonId = conf.getSeasonIdx(war.getConfId());
//            long loopId = conf.getLoopIdx(war.getConfId(), war.getWarTime());
//
//            // 战斗准备
//            long prepareEnd = war.getStartTime();
//            if (now <= prepareEnd) {
//                return ViewSurvivalWarStatus.of(4, prepareEnd, war.getWarTime(), war.getId(), war.getConfId(), seasonId, loopId);
//            }
//            // 战斗中
//            long fightStart = war.getStartTime();
//            long fightEnd = war.getEndTime();
//            if (fightStart <= now && now <= fightEnd) {
//                return ViewSurvivalWarStatus.of(5, fightEnd, war.getWarTime(), war.getId(), war.getConfId(), seasonId, loopId);
//            }
//            // 战斗结束
//            long finishStart = war.getEndTime();
//            long finishEnd = sundayEnd;
//            if (finishStart <= now && now <= finishEnd) {
//                return ViewSurvivalWarStatus.of(6, finishEnd, war.getWarTime(), war.getId(), war.getConfId(), seasonId, loopId);
//            }
//        }
//        SurvivalWarFlagAct act = this.findCurAct();
//        if (act != null) {
//            long seasonId = conf.getSeasonIdx(act.getConfId());
//            long loopId = conf.getLoopIdx(act.getConfId(), act.getWarTime());
//
//            // 报名前
//            long preRegisterEnd = act.getRegisterStart();
//            if (mondayStart <= now && now <= preRegisterEnd) {
//                return ViewSurvivalWarStatus.of(1, preRegisterEnd, 0, null, null, seasonId, loopId);
//            }
//            // 报名阶段
//            long registerStart = act.getRegisterStart();
//            long registerEnd = act.getMatchStart();
//            if (registerStart <= now && now <= registerEnd) {
//                return ViewSurvivalWarStatus.of(2, registerEnd, act.getWarTime(), null, null, seasonId, loopId);
//            }
//            // 匹配阶段
//            long matchStart = act.getMatchStart();
//            long matchEnd = act.getFightStart();
//            if (matchStart <= now && now <= matchEnd && SurvivalWarDataManager.instance.isAlliRegister(user.getAllianceId())) {
//                return ViewSurvivalWarStatus.of(3, matchEnd, act.getWarTime(), null, null, seasonId, loopId);
//            }
//            return ViewSurvivalWarStatus.of(6, sundayEnd, act.getWarTime(), null, null, seasonId, loopId);
//        }
        return null;
    }


    public SurvivalWarFlagAct findCurAct() {
//        for (SurvivalWarFlagAct f : SurvivalWarDataManager.instance.getActMap().values()) {
//            if (SurvivalWarTimeManager.isCurWeekWar(f.getWarTime())) {
//                return f;
//            }
//        }
        return null;
    }

    public void addSoldiers(final long userId, final Map<Integer, Integer> soldiersMap) {
//        final long SurvivalWarId = this.getSurvivalWarId(userId);
//        if (SurvivalWarId > 0 && soldiersMap != null && soldiersMap.size() > 0) {
//            ScheduleEventManager.instance.submit(new ScheduleEvent() {
//                @Override
//                public void exec() {
//                    SurvivalWarRouter.routeAddSoliders(userId, SurvivalWarId, soldiersMap);
//                }
//
//                @Override
//                public String getId() {
//                    return "survival_war_add_solider" + SurvivalWarId + "_" + userId + "_" + UUID.randomUUID().toString();
//                }
//            });
//        }
    }

    public void syncEnterWildMap(final long userId) {
        final long SurvivalWarId = this.getSurvivalWarId(userId);
        if (SurvivalWarId > 0) {
            ScheduleEventManager.instance.submit(new ScheduleEvent() {
                @Override
                public void exec() {
                    SurvivalWarRouter.routeEnterWildMap(userId, SurvivalWarId);
                }

                @Override
                public String getId() {
                    return "survival_war_enter_wild_map" + SurvivalWarId + "_" + userId + "_" + UUID.randomUUID().toString();
                }
            });
        }
    }

    public void recordLog(long userId, long warId, int gid, int level, int count, int costMojo) {
        try {
            RewardLog log = new RewardLog(gid, level, count, String.valueOf(costMojo), String.valueOf(warId));
            log.setLogName("survival_war_item");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add legend_war_item log error");
        }
    }

    public void recordLog(long userId, long warId, int gid, int level, int count, int costMojo, String v3) {
        try {
            RewardLog log = new RewardLog(gid, level, count, String.valueOf(costMojo), String.valueOf(warId), v3);
            log.setLogName("survival_war_item");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add legend_war_item log error");
        }
    }

    public void recordUseItemLog(long userId, int gid, int level, int count, int costMojo, int costCoupon, String desc) {
        try {
            ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
            RewardLog log = new RewardLog(gid, level, count, String.valueOf(conf == null ? 0 : conf.getMojo() * count), String.valueOf(costMojo), String.valueOf(costCoupon), desc);
            log.setLogName("survival_war_detail");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add legend_war_detail log error");
        }
    }

    public ViewSurvivalAlliInfo createSurvivalAlliInfo(long allianceId) {
        ViewSurvivalAlliInfo info = null;
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        if (alliance != null) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            info = new ViewSurvivalAlliInfo();
            info.id = allianceId;
            info.name = alliance.getName();
            info.shortName = alliance.getShortName();
            info.language = alliance.getLanguage().id();
            info.flag = alliance.getFlag();
            info.customFlag = alliance.getCustomFlag();
            info.customFlagEffect = alliance.getCustomFlagEffect();
            info.power = worldAlliance.getPower();
            info.serverId = ConstantConfig.server_id;
            info.demolish = false;
            info.memberCount = AllianceService.instance.getAllianceMembers(allianceId).size();
            info.dismiss = false;
            List<AllianceRelation> familyList = AllianceRelationService.instance.getAllianceFamily(allianceId);
            for (AllianceRelation family : familyList) {
                info.familys.add(family.getTargetAllianceId());
            }
            
            int cityLevel = 0;
            AllianceBuildingInfo mainCity = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity);
            cityLevel = mainCity == null ? 0:mainCity.getLevel();
            info.mainCityLevel = cityLevel;
            if(worldAlliance.getAllianceCitySkin() > 0 && worldAlliance.getAllianceCitySkinLeftTime() > 0) {
            	info.citySkinEffect = worldAlliance.getAllianceCitySkin();
            }else {
            	info.citySkinEffect = 0;
			}
            info.serverOpenTime = ActivityConfManager.instance.getServerLoopOpenDay();
        }
        return info;
    }

    /**
     * 玩家所在的联盟参加的战斗,战斗是已经生成了的
     */
    public SurvivalWar getCurrentWar(long userId) {
        // 刷新玩家的地格战斗数据
        refreshSurvivalWarData(userId);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user.hasAlliance()) {
            // 线上正常的业务逻辑
            for (SurvivalWar war : SurvivalWarDataManager.instance.getWarMap().values()) {
                if (SurvivalWarTimeManager.isCurWeekWar(war.getStartTime()) && SurvivalWarDataManager.instance.isAlliInWar(war.getId(), user.getAllianceId())) {
                    return war;
                }
            }
            // 开发服测试的业务逻辑
//            for (SurvivalWar war : SurvivalWarDataManager.instance.getWarMap().values()) {
//                if (war.inFight() && SurvivalWarDataManager.instance.isAlliInWar(war.getId(), user.getAllianceId())) {
//                    return war;
//                }
//            }
        }
        return null;
    }

    public long getLastWar(SurvivalAct survivalAct, long userId) {
        long lastWar = 0L;
        if (survivalAct == null || survivalAct.getRound() <= 1) {
            return lastWar;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user.hasAlliance()) {
            SurvivalAlliInfo alliInfo = SurvivalWarDbToolManager.instance.findAlliInfo(user.getAllianceId());
            if (alliInfo != null) {
                lastWar = alliInfo.getWarId(survivalAct.getRound() - 1);
            }
        }
        return lastWar;
    }

    public ViewSWEnterData createEnterData(UserInfo user) {
        ViewSWEnterData view = new ViewSWEnterData();
        int cityLevel = CityService.instance.getCityLevel(user.getId());

        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d current survival war is null", user.getId());
        Assertion.isTrue(war.inFight(), RPCErrorType.ErrorDataError, "user %d current survival war %d not in fight", user.getId(), war.getId());
        view.warId = war.getId();
        view.userId = user.getId();
        view.soldiers = ArmyService.instance.getSpecialWarSolider(user, false);
        view.battleEffects = BattleService.instance.getBattleEffects4CrossBattle(user.getId());
        view.cityLevel = cityLevel;
        view.towerLevel = CityService.instance.getTowerLevel(user.getId());
        MapNode cityNode = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        view.maxReinforce = TroopService.instance.getReforcementSoliderMaxCount(cityNode, null);
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        view.maxRallyTroop = alliance != null ? AllianceRallyService.instance.getMaxRallyTroopCount(alliance) : 0;
        view.maxRallySolider = AllianceRallyService.instance.getMaxRallySoldierCount(user);

        view.academyTechs = AcademyTechService.instance.getTech(user.getId());
        view.userTechs = UserTechService.instance.getDefaultTech(user.getId());
        view.equipTechs = EquipService.instance.toWearList(user);

        CityBuff shieldBuff = CityBuffService.instance.findBuff(user.getId(), GlobalType.itemProtect);
        view.shield = shieldBuff != null ? shieldBuff.getExpireTime() : 0;

        CityBuff fogBuff = CityBuffService.instance.findBuff(user.getId(), GlobalType.itemFog);
        view.fog = fogBuff != null ? fogBuff.getExpireTime() : 0;
        view.maxHp = WallService.instance.getWallInfo(user).maxHp();

        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        view.cityEffect = wu.getCityEffect();
        view.cityDecorationEffect = wu.getCityDecorationEffect();
        view.marchEffect = wu.getMarchEffect();
        view.titleEffect = wu.getTitleEffect();
        view.viewAlli = createSurvivalAlliInfo(user.getAllianceId());
        view.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());
        List<SpyHero> spyHeros = HeroService.instance.getSpyHeros(user.getId());
        view.heros = JSON.toJSONString(spyHeros);
        List<SpyEquip> spyEquips = EquipService.instance.getSpyEquips(user.getId());
        view.equips = JSON.toJSONString(spyEquips);
        List<SpyTitan> spyTitans = TitanService.instance.getSpyTitanList(user.getId());
        view.spyTitans = JSON.toJSONString(spyTitans);
        view.matrix = MatrixService.instance.getUserMatrixLevel(user.getId());
        view.titans = ViewService.instance.createAllTitanView4CrossWar(user.getId());
        view.armamentBattleInfo = ArmamentService.instance.getSkillBattleInfo(user.getId());
        List<SpyFighter> spyFighters = FighterService.instance.getSpyFighterList(user.getId());
        view.spyFighters = JSON.toJSONString(spyFighters);
        view.fighters = FighterService.instance.createAllFighterView4CrossWar(user.getId());
        view.fighterSkins = FighterService.instance.createAllFighterSkinView4CrossWar(user.getId());
        view.fighterSkills = ViewService.instance.createFighterSkillView(user.getId());
        return view;
    }


    public void recordAirdropLog(long userId, int gid, int level, int count, int cost, int warStatus) {
        try {
            RewardLog log = new RewardLog(gid, level, count, String.valueOf(cost), String.valueOf(warStatus));
            log.setLogName("survival_war_airdrop_buy");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add survival_war_airdrop_buy log error");
        }
    }

    public void paySuccess(long userId, int add, SurvivalAct survivalAct) {
        SurvivalWarActivityConf conf = SurvivalWarActivityManager.instance.getActById(survivalAct.getActId());
        if (conf == null) {
            return;
        }
        SurvivalWarUserScore score = getOrCreateSurvivalWarUserScore(userId, survivalAct.getActId(), survivalAct.getRound());
        score.addCoin(add);
        update(score);
        CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
    }

    public int getUserPayScoreRewardCount(long userId, long activityId, int roundId) {
        int count = 0;
        SurvivalWarUserScore userScore = getSurvivalWarUserScore(userId, activityId, roundId);
        if (userScore == null) {
            // 有免费奖励没领
            return ++count;
        }
        List<SurvivalWarPayStageRewardConf> payStageRewardConfs = ConfigManager.getInstance().getSurvivalWarPayStageRewardConfs();
        for (SurvivalWarPayStageRewardConf conf : payStageRewardConfs) {
            if (ConfigManager.getInstance().checkSWPayStageRewardUnlock(conf.getIndex(), userScore.getCoin()) && !userScore.getStage().contains(conf.getIndex())) {
                count++;
            }
        }
        return count;
    }

    public List<ViewStageReward> getViewPayStageRewards(SurvivalWarUserScore swUser) {
        List<SurvivalWarPayStageRewardConf> payStageRewardConfs = ConfigManager.getInstance().getSurvivalWarPayStageRewardConfs();
        List<ViewStageReward> viewStageRewards = Lists.newArrayList();
        int score = swUser != null ? swUser.getCoin() : 0;
        for (SurvivalWarPayStageRewardConf stageConf : payStageRewardConfs) {
            ViewStageReward view = stageConf.toView();
            boolean unlock = ConfigManager.getInstance().checkSWPayStageRewardUnlock(stageConf.getIndex(), score);
            if (!unlock) {
                view.state = RewardStatus.locked.id();
            } else {
                view.state = swUser.getStage().contains(stageConf.getIndex()) ? RewardStatus.received.id() : RewardStatus.notReceived.id();
            }
            viewStageRewards.add(view);
        }
        return viewStageRewards;
    }

    public void returnItemBuy(long warId, long userId, int gid) {
        SurvivalWarItemConf itemConf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(gid);
        if (itemConf != null) {
            SurvivalWar war = SurvivalWarDataManager.instance.findWar(warId);
            SurvivalWarItemBuy itemBuy = getOrCreateItemBuy(war.getActivityId(), war.getRound(), userId);
            int useCount = itemBuy.getItemCountUsed(gid);
            if (useCount > 0) {
                // itemBuy.recordBuy(gid, -1);
                itemBuy.recordUse(gid, -1);
                update(itemBuy);
            }
        }
    }
    
    public List<ViewSurvivalWarFightTime> chooseTime(UserInfo user, SurvivalAlliInfo alliInfo, SurvivalAct survivalAct) {
        SurvivalWarConstantConf constConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
        Assertion.notNull(constConf, RPCErrorType.ErrorActivityEnded, "user %d constConf is null", user.getId());
        if (alliInfo == null) {
            alliInfo = SurvivalWarDbToolManager.instance.findAlliInfo(user.getAllianceId());
        }
        List<ViewSurvivalWarFightTime> setTime = Lists.newArrayList();
        for (int idx = 0; idx < constConf.getFightTime().size(); idx++) {
            ViewSurvivalWarFightTime view = new ViewSurvivalWarFightTime();
            view.id = idx;
            view.startTime = constConf.getFightTime().get(idx);
            view.serverTime = (int) (Time.changeHour(survivalAct.getFightTime(), view.startTime) / Time.Second);
            view.selected = alliInfo != null && alliInfo.getChooseTime().contains(view.startTime);
            setTime.add(view);
        }
        return setTime;
    }

    public boolean isUserJoinWar(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        return user.getSurvivalWarId() > 0;
    }
    
    public Set<Long> getJoinWarMembers(long allianceId) {
    	Set<Long> result = new HashSet<>();
    	Set<Long> members = AllianceService.instance.getAllianceMemberIdList(allianceId);
    	for(long member: members) {
    		if(isUserJoinWar(member)) {
    			result.add(member);
    		}
    	}
    	return result;
    }
    public Set<Long> getJoinWarMembersWithOutSender(long allianceId,long senderId) {
    	Set<Long> result = new HashSet<>();
    	Set<Long> members = AllianceService.instance.getAllianceMemberIdList(allianceId);
    	for(long member: members) {
    		if(senderId != member && isUserJoinWar(member)) {
    			result.add(member);
    		}
    	}
    	return result;
    }

    public long getSurvialWarId(long userId) {
        this.refreshSurvivalWarData(userId);
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        return ext == null || ext.getSurvivalWarId() == 0 ? 0 : ext.getSurvivalWarId();
    }

    public void testGenRank(UserInfo user, Long warId, RPCTestAny.Response response) {
        // SurvivalWar war = null;
        // if (user != null) {
        //     war = SurvivalWarService.instance.getCurrentWar(user.getId());
        //     if (war == null) {
        //         response.result = user.getName() + "没有比赛信息";
        //         return;
        //     }
        // } else if (warId > 0) {
        //     war = SurvivalWarDataManager.instance.findWar(warId);
        //     if (war == null) {
        //         response.result = "warId=" + warId + "不存在";
        //         return;
        //     }
        // }
        // if (war == null) {
        //     response.result = "比赛信息不存在";
        //     return;
        // }
        // SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        // // 只生成本服的玩家数据
        // SurvivalActServer survivalActServer = SurvivalWarDbToolManager.instance.findSurvivalActServer(survivalAct.getActId(), ConstantConfig.server_id);
        // Set<Long> allianceIds = new HashSet<>();
        // Set<Long> userIds = new HashSet<>();
        // Map<Long, SurvivalWarFlagAlli> flagAlliMap = SurvivalWarDbToolManager.instance.findFlagAlliMap(war.getId());
        // Map<Long, SurvivalWarFlagUser> flagUserMap = SurvivalWarDbToolManager.instance.findFlagUserMap(war.getId());
        // for (Long allianceId : war.getAlliances()) {
        //     if (!survivalActServer.getTopAlliances().contains(allianceId)) {
        //         // 不是本服的联盟
        //         continue;
        //     }
        //     // 生成联盟领地积分
        //     WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        //     if (alliance == null) {
        //         continue;
        //     }
        //     if (!flagAlliMap.containsKey(allianceId)) {
        //         SurvivalWarFlagAlli flagAlli = new SurvivalWarFlagAlli();
        //         flagAlli.setActivityId(survivalAct.getActId());
        //         flagAlli.setSeasonId(survivalAct.getSeason());
        //         flagAlli.setRoundId(survivalAct.getRound());
        //         flagAlli.setWarId(war.getId());
        //         flagAlli.setAllianceId(allianceId);
        //         flagAlli.setServerId(ConstantConfig.server_id);
        //         flagAlli.setTerriScore(RandomUtils.nextInt(9999999));
        //         SurvivalWarDbToolManager.instance.getWriteDbTool().save(flagAlli);
        //     }
        //     allianceIds.add(allianceId);
        //     // 生成联盟成员杀敌积分
        //     List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        //     for (AllianceMember member : members) {
        //         if (!flagUserMap.containsKey(member.getUserId())) {
        //             SurvivalWarFlagUser flagUser = new SurvivalWarFlagUser();
        //             flagUser = new SurvivalWarFlagUser();
        //             flagUser.setUserId(member.getUserId());
        //             flagUser.setWarId(war.getId());
        //             flagUser.setServerId(ConstantConfig.server_id);
        //             flagUser.setAllianceId(member.getAllianceId());
        //             flagUser.setGoal(RandomUtils.nextInt(9999999));
        //             SurvivalWarDbToolManager.instance.getWriteDbTool().save(flagUser);
        //         }
        //         userIds.add(member.getUserId());
        //     }
        // }
        // updateAlliInfo(allianceIds);
        // updateUserInfo(userIds);
    }

    private void updateAlliInfo(Set<Long> allianceIds) {
        Map<Long, SurvivalAlliInfo> alliInfoMap = SurvivalWarDbToolManager.instance.findAlliMap(allianceIds);
        for (Long allianceId : allianceIds) {
            if (alliInfoMap.containsKey(allianceId)) {
                continue;
            }
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            if (alliance == null) {
                continue;
            }
            SurvivalAlliInfo alliInfo = new SurvivalAlliInfo();
            alliInfo.setId(alliance.getId());
            alliInfo.setName(alliance.getName());
            alliInfo.setShortName(alliance.getShortName());
            alliInfo.setLanguage(alliance.getLanguage());
            alliInfo.setFlag(alliance.getFlag());
            alliInfo.setCustomFlag(alliance.getCustomFlag());
            alliInfo.setCustomFlagEffect(alliance.getCustomFlagEffect());
            alliInfo.setPower(alliance.getPower());
            alliInfo.setServerId(ConstantConfig.server_id);
            alliInfo.setMemberCount(alliance.getMemberCount());
            SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
            List<Integer> confFightTime = constantConf.getFightTime();
            List<Integer> randomTimes = selectRandomElements(confFightTime, 1);
            alliInfo.setChooseTime(randomTimes);//初始创建的时候随机选择战斗时间
            SurvivalWarDbToolManager.instance.getWriteDbTool().save(alliInfo);
        }
    }

    private void updateUserInfo(Set<Long> userIds) {
        Map<Long, SurvivalUserInfo> userInfoMap = SurvivalWarDbToolManager.instance.findUserMap(userIds);
        for (Long userId : userIds) {
            if (userInfoMap.containsKey(userId)) {
                continue;
            }
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            if (user == null) {
                continue;
            }
            SurvivalUserInfo userInfo = new SurvivalUserInfo();
            userInfo.setId(user.getId());
            userInfo.setName(user.getName());
            userInfo.setLanguage(user.getLanguage());
            userInfo.setAllianceId(user.getAllianceId());
            userInfo.setSystemIcon(user.getSystemIcon());
            userInfo.setCustomIcon(user.getCustomIcon());
            userInfo.setServerId(ConstantConfig.server_id);
            userInfo.setPower(user.getPower());
            userInfo.setUserLevel(user.getLevel());
            userInfo.setIconBox(user.getIconBox());
            userInfo.setCityLevel(user.getCityLevel());
            SurvivalWarDbToolManager.instance.getWriteDbTool().save(userInfo);
        }
    }

    private List<Integer> selectRandomElements(List<Integer> list, int numToSelect) {
        List<Integer> resultList = new ArrayList<>();
        List<Integer> tempList = new ArrayList<>(list);
        Random random = new Random();
        for (int i = 0; i < numToSelect; i++) {
            int randomIndex = random.nextInt(tempList.size());
            resultList.add(tempList.remove(randomIndex));
        }
        return resultList;
    }

    // 修改当前轮次阶段的时间
    public void testChBigStageTime(RPCTestAny.Request request, RPCTestAny.Response response) {
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        if (survivalAct == null) {
            response.result = "活动不存在";
            return;
        }
        SurvivalWarActivityConf activityConf = SurvivalWarActivityManager.instance.getActById(survivalAct.getActId());
        if (activityConf == null) {
            response.result = "活动" + survivalAct.getActId() + "配置不存在";
            return;
        }
        int stageId = request.v4.intValue();
        if (stageId == -1) {
            response.result = survivalAct.toString();
            Map<Long, SurvivalWar> warMap = SurvivalWarDataManager.instance.getWarMap();
            String warIds = "";
            for(SurvivalWar war : warMap.values()) {
            	if(war.getActivityId() == survivalAct.getActId()) {
            		warIds += war.getId()+",";
            	}
            }
            response.result += "WarIds:"+warIds;
            return;
        }
        if(stageId == 7) {//匹配阶段前1天多5分钟
        	chStageTime(survivalAct, activityConf, Time.startOfDay(Time.nowLong()) - (activityConf.getDays1()-1) * Time.Day-6*Time.Minute);
        	return;
        }
        switch (IdEnum.get(SurvivalWarRoundStage.class, stageId)) {
            case unknown: {
            	List<SurvivalWar> wars = SurvivalWarDbToolManager.instance.findSurvivalWarListByActIdAndRound(survivalAct.getActId(),survivalAct.getRound());
            	for(SurvivalWar war : wars) {
            		war.setStartTime(Time.nowLong() - Time.Week);
            		war.setEndTime(war.getStartTime() + Time.Hour);
            		war.setWeekStart(Time.mondayOfWeek(war.getStartTime()));
            		SurvivalWarDbToolManager.instance.updateSurvivalWar(war);
                }
                chNextRound(survivalAct, activityConf);
                break;
            }
            case chooseTime: {
                chStageTime(survivalAct, activityConf, Time.startOfDay(Time.nowLong()));
                break;
            }
            case prepare: {
                chStageTime(survivalAct, activityConf, Time.startOfDay(Time.nowLong()) - activityConf.getDays1() * Time.Day);
                break;
            }
            case fight: {
                chStageTime(survivalAct, activityConf, Time.startOfDay(Time.nowLong()) - activityConf.getDays1() * Time.Day - activityConf.getDays2() * Time.Day);
                break;
            }
            case show: {
                chStageTime(survivalAct, activityConf, Time.startOfDay(Time.nowLong()) - activityConf.getDays1() * Time.Day - activityConf.getDays2() * Time.Day - activityConf.getDays3() * Time.Day);
                break;
            }
            case end: {
                chStageTime(survivalAct, activityConf, Time.startOfDay(Time.nowLong()) - activityConf.getDays1() * Time.Day - activityConf.getDays2() * Time.Day - activityConf.getDays3() * Time.Day - activityConf.getDays4() * Time.Day);
                survivalAct.setActEndTime(survivalAct.getEndviewTime());
                SurvivalWarDbToolManager.instance.getWriteDbTool().update(survivalAct);
                List<SurvivalWar> wars = SurvivalWarDbToolManager.instance.findSurvivalWarListByActIdAndRound(survivalAct.getActId(),survivalAct.getRound());
            	for(SurvivalWar war : wars) {
            		war.setStartTime(Time.nowLong() - Time.Week);
            		war.setEndTime(war.getStartTime() + Time.Hour);
            		war.setWeekStart(Time.mondayOfWeek(war.getStartTime()));
            		SurvivalWarDbToolManager.instance.updateSurvivalWar(war);
                }
                break;
            }
        }
        response.result = survivalAct.toString();
    }

    private void chNextRound(SurvivalAct survivalAct, SurvivalWarActivityConf activityConf) {
        long beginTime = Time.nowLong();
        survivalAct.setChooseTime(beginTime);
        survivalAct.setPrepareTime(survivalAct.getChooseTime() + activityConf.getDays1() * Time.Day);
        survivalAct.setFightTime(survivalAct.getPrepareTime() + activityConf.getDays2() * Time.Day);
        survivalAct.setFightEndTime(survivalAct.getFightTime() + activityConf.getDays3() * Time.Day);
        survivalAct.setEndviewTime(survivalAct.getFightEndTime() + activityConf.getDays4() * Time.Day);
        survivalAct.setRound(survivalAct.getRound() + 1);
        SurvivalWarDbToolManager.instance.getWriteDbTool().update(survivalAct);
    }

    private void chStageTime(SurvivalAct survivalAct, SurvivalWarActivityConf activityConf, long begin) {
        if (begin > 0L) {
            survivalAct.setChooseTime(begin);
            survivalAct.setPrepareTime(survivalAct.getChooseTime() + activityConf.getDays1() * Time.Day);
            survivalAct.setFightTime(survivalAct.getPrepareTime() + activityConf.getDays2() * Time.Day);
            survivalAct.setFightEndTime(survivalAct.getFightTime() + activityConf.getDays3() * Time.Day);
            survivalAct.setEndviewTime(survivalAct.getFightEndTime() + activityConf.getDays4() * Time.Day);
            // survivalAct.setRound(survivalAct.getRound() + 1);
            if (Time.isSameDay(Time.nowLong(), survivalAct.getPrepareTime())) {
                survivalAct.setMatchTime(0L);
            }
            SurvivalWarDbToolManager.instance.getWriteDbTool().update(survivalAct);
        }
    }

    /**
     * 查询玩家所在联盟war
     *
     * @param request
     * @param response
     */
    public void testFindUserWar(RPCTestAny.Request request, RPCTestAny.Response response, UserInfo user,Long warId) {
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        if (survivalAct == null) {
            response.result = "活动不存在";
            return;
        }
        SurvivalWarActivityConf activityConf = SurvivalWarActivityManager.instance.getActById(survivalAct.getActId());
        if (activityConf == null) {
            response.result = "活动" + survivalAct.getActId() + "配置不存在";
            return;
        }
        if(user != null) {
        	long userId = user.getId();
            SurvivalWar war = SurvivalWarService.instance.getCurrentWar(userId);
            if (war == null) {
                response.result = "当前所在联盟没有战争";
                return;
            }
            response.result = war.toString();
        }else {
        	SurvivalWar war = SurvivalWarDataManager.instance.findWar(warId);
        	if (war == null) {
                response.result = warId + "不存在";
                return;
            }
        	response.result = war.toString();
		}
    }

    public List<ViewSurvivalWarGoal> toQueryViewSurvivalWarGoals(long activityId, long userId) {
        List<ViewSurvivalWarGoal> goals = new ArrayList<>();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null) {
            return goals;
        }
        boolean isQualified = true;
        int serverOpenTime = 0;
        if (user.hasAlliance()) {
            SurvivalAlliInfo alliInfo = SurvivalWarDbToolManager.instance.findAlliInfo(user.getAllianceId());
            if (alliInfo != null) {
                serverOpenTime = alliInfo.getServerOpenTime();
            } else {
                isQualified = false;
            }
        } else {
            isQualified = false;
        }
        if (!isQualified){
            // 没有参赛资格的玩家
            SurvivalActServer actServer = SurvivalWarDbToolManager.instance.findSurvivalActServer(activityId, ConstantConfig.server_id);
            if (actServer != null) {
                Long allianceId = actServer.getTopAlliances().isEmpty() ? null : actServer.getTopAlliances().get(0);
                if (allianceId != null) {
                    SurvivalAlliInfo alliInfo = SurvivalWarDbToolManager.instance.findAlliInfo(allianceId);
                    if (alliInfo != null) {
                        serverOpenTime = alliInfo.getServerOpenTime();
                    }
                }
            }
        }
        int idx = 0;
        Map<Long, SurvivalWarStageRewardConf> stageReConfMap = SurvivalWarConfManager.getSurvivalStageRewardConfMapByOpenTime(serverOpenTime);
        for (SurvivalWarStageRewardConf conf : stageReConfMap.values()) {
            ViewSurvivalWarGoal goal = new ViewSurvivalWarGoal();
            goal.max = conf.getScore();
            goal.index = ++idx;
            goal.rewards = conf.getRewards();
            goals.add(goal);
        }
        return goals;
    }

    public List<ViewSurvivalWarGoal> toViewSurvivalWarGoals(long userId, long warId) {
        List<SurvivalWarFlagTask> tasks = SurvivalWarDbToolManager.instance.findSurvivalWarFlagTaskList(userId, warId);
        List<ViewSurvivalWarGoal> goals = new ArrayList<>();
        int idx = 0;
        UserInfo user = AccountService.instance.getUserInfo(userId);
        SurvivalAlliInfo alliInfo = SurvivalWarDbToolManager.instance.findAlliInfo(user.getAllianceId());
        if(alliInfo != null) {
        	for (SurvivalWarFlagTask task : tasks) {
                ViewSurvivalWarGoal goal = new ViewSurvivalWarGoal();
                goal.status = 0;
                if (task.getStatus() == SurvivalTaskStatus.Finish) {
                    goal.status = 1;
                }
                if (task.getStatus() == SurvivalTaskStatus.Reward) {
                    goal.status = 2;
                }
                goal.cur = Math.min(task.getCur(), task.getMax());
                goal.max = task.getMax();
                goal.index = ++idx;
                SurvivalWarStageRewardConf conf = SurvivalWarConfManager.getStageRewardConfByScoreAndOpenTime(task.getMax(), alliInfo.getServerOpenTime());
                goal.rewards = conf.getRewards();
                goals.add(goal);
            }
        }
        
        return goals;
    }

    public void create(SurvivalWarItem item) {
        this.storageManager.create(item);
        updateItem(item.getUserId());
    }

    public void delete(SurvivalWarItem item) {
        this.storageManager.delete(item);
        updateItem(item.getUserId());
    }

    public void update(SurvivalWarItem item) {
        this.storageManager.update(item);
        updateItem(item.getUserId());
    }

    public List<SurvivalWarItem> findItems(long userId) {
        return this.storageManager.query(SurvivalWarItem.class, userId);
    }

    public SurvivalWarItem findItem(long userId, int gid) {
        return findItems(userId).stream().filter(item -> item.getGid() == gid).findFirst().orElse(null);
    }

    public void create(SurvivalWarItemBuy item) {
        this.storageManager.create(item);
        updateItem(item.getUserId());
    }

    public void delete(SurvivalWarItemBuy item) {
        this.storageManager.delete(item);
        updateItem(item.getUserId());
    }

    public void update(SurvivalWarItemBuy item) {
        this.storageManager.update(item);
        updateItem(item.getUserId());
    }

    public List<SurvivalWarItemBuy> findItemBuys(long userId) {
        return this.storageManager.query(SurvivalWarItemBuy.class, userId);
    }

    public SurvivalWarItemBuy findItemBuy(long warId, long userId) {
        return findItemBuys(userId).stream().filter(item -> item.getWarId() == warId).findFirst().orElse(null);
    }

    public SurvivalWarItemBuy findItemBuy(long activityId, long roundId, long userId) {
        return findItemBuys(userId).stream().filter(item -> item.getActivityId() == activityId && item.getRoundId() == roundId).findFirst().orElse(null);
    }

    public SurvivalWarItemBuy getOrCreateItemBuy(long activityId, int roundId, long userId) {
        SurvivalWarItemBuy itemBuy = findItemBuy(activityId, roundId, userId);
        if (itemBuy == null) {
            itemBuy = new SurvivalWarItemBuy();
            itemBuy.setWarId(0);
            itemBuy.setActivityId(activityId);
            itemBuy.setRoundId(roundId);
            itemBuy.setUserId(userId);
            create(itemBuy);
        }
        return itemBuy;
    }
    // public SurvivalWarItemBuy getOrCreateItemBuy(long warId, long userId) {
    //     SurvivalWarItemBuy itemBuy = findItemBuy(warId, userId);
    //     if (itemBuy == null) {
    //         itemBuy = new SurvivalWarItemBuy();
    //         itemBuy.setWarId(warId);
    //         itemBuy.setUserId(userId);
    //         create(itemBuy);
    //     }
    //     return itemBuy;
    // }

    public void updateItem(long userId) {
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        if (survivalAct == null) {
            LoggerService.error("user {} SurvivalAct is null, update survival war item error.", userId);
            return;
        }
        List<SurvivalWarItem> items = findItems(userId);
        List<ViewSWItem> swItems = Lists.newArrayList();
        for (SurvivalWarItem item : items) {
            swItems.add(item.toView());
        }
        CommonResponse.getUpdate(userId).swItems = swItems;
        SurvivalWarItemBuy itemBuy = getOrCreateItemBuy(survivalAct.getActId(), survivalAct.getRound(), userId);
        List<ViewSWItem> swItemBuy = Lists.newArrayList();
        for (int gid : itemBuy.getItemBuy().keySet()) {
            ViewSWItem view = new ViewSWItem();
            view.gid = gid;
            view.buyCount = itemBuy.getItemCountPurchased(gid);
            swItemBuy.add(view);
        }
        CommonResponse.getUpdate(userId).swItemBuy = swItemBuy;
        List<ViewSWItem> swItemUse = Lists.newArrayList();
        for (int gid : itemBuy.getItemUse().keySet()) {
            ViewSWItem view = new ViewSWItem();
            view.gid = gid;
            view.useCount = itemBuy.getItemCountUsed(gid);
            swItemUse.add(view);
        }
        CommonResponse.getUpdate(userId).swItemUse = swItemUse;
    }

    public void recordBuyItem(long userId, int gid, int count, int type, int cost, long activityId, int roundId) {
        log("swBuyItem", userId, gid, 0, count, String.valueOf(type), String.valueOf(cost), String.valueOf(activityId), String.valueOf(roundId));
    }

    // public void recordCoinLog(long userId, int gid, int count, String type, long activityId, int roundId) {
    //     log("swCoinPay", userId, gid, 0, count, type, activityId, roundId);
    // }

    public void log(String name, long userId, int gid, int level, int count, String v1, String v2, String v3, String v4) {
        try {
            RewardLog log = new RewardLog(gid, level, count, v1, v2, v3, v4);
            log.setLogName(name);
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("user {} survival war log {} error", userId, name);
        }
    }

    /**
     * 记录使用道具的数量
     *
     * @param gid   道具ID
     * @param count 使用数量
     */
    public void payItem(long warId, UserInfo user, int gid, int count) {
        SurvivalWar war = SurvivalWarDataManager.instance.findWar(warId);
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d SurvivalWar is null, error war id %d", user.getId(), warId);
        SurvivalWarItemBuy itemBuy = getOrCreateItemBuy(war.getActivityId(), war.getRound(), user.getId());
        itemBuy.recordUse(gid, count);
        update(itemBuy);
        RewardService.getInstance().pay(user, gid, count);
        logUseItem(user.getId(), gid, 0, count);
    }

    public void logUseItem(long userId, int gid, int level, int count) {
        log(SurvivalWarLog.useItem, userId, gid, 0, count, null, 0);
    }

    public void log(SurvivalWarLog type, long userId, int count, SurvivalWarBuyLog costType, int cost) {
        log(type, userId, 0, 0, count, costType, cost);
    }

    public void log(SurvivalWarLog type, long userId, Reward reward, SurvivalWarBuyLog costType, int cost) {
        log(type, userId, reward.getId(), reward.getLevel(), reward.getCount(), costType, cost);
    }

    public void log(SurvivalWarLog type, long userId, List<Reward> rewards, SurvivalWarBuyLog costType, int cost) {
        for (Reward reward : rewards) {
            log(type, userId, reward.getId(), reward.getLevel(), reward.getCount(), costType, cost);
        }
    }

    public void log(SurvivalWarLog type, long userId, int gid, int level, int count, SurvivalWarBuyLog buyType, int cost) {
        OperateSurvivalWarLog log = null;
        switch (type) {
            case buyItem:
            case useItem: {
                log = getOperateLog(SurvivalWarLog.buyItem, userId, gid, level);
                break;
            }
            default:{
                log = getOperateLog(type, userId, gid, level);
            };
        }
        if (log == null) {
            return;
        }
        switch (type) {
            case buyItem:
            case spy:
            case airDrop:
            case healHospital:
            case healSpeedUp:
            case marchSpeedUp:
            case inspire:
            case restitution:
            case recall: {
                switch (buyType) {
                    case forFree: {
                        log.incForFree(count);
                        break;
                    }
                    case costAozCoin: {
                        log.incByAozCoin(count, cost);
                        break;
                    }
                    case costMojo: {
                        log.incByGold(count, cost);
                        break;
                    }
                    case costCoin: {
                        log.incByCoin(count, cost);
                        break;
                    }
                }
                break;
            }
            case useItem: {
                log.dec(count);
                break;
            }
        }
        OperateLogService.instance.updateLog(log);
    }

    public OperateSurvivalWarLog getOperateLog(GameEnums.SurvivalWarLog type, long userId, int gid, int level) {
        OperateSurvivalWarLog log = null;
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        if (survivalAct == null) {
            LoggerService.debug("");
            return log;
        }
        long activityId = survivalAct.getActId();
        int roundId = survivalAct.getRound();
        long warId = 0;
        int matchId = 0;
        SurvivalWar currentWar = SurvivalWarService.instance.getCurrentWar(userId);
        if (currentWar != null) {
            warId = currentWar.getId();
            matchId = (int) (currentWar.getStartTime() / Time.Second);
        }
        return OperateLogService.instance.tryCreateSwLog(type, activityId, roundId, matchId, warId, userId, gid, level);
    }
    
    public String getTop10UserStr(List<Long> userIds) {
        Map<Long, SurvivalUserInfo> userMap = Maps.newHashMap();
        Map<Long, SurvivalAlliInfo> alliMap = Maps.newHashMap();
        Set<Long> allianceIds = Sets.newHashSet();
        if (userIds.size() > 0) {
            List<SurvivalUserInfo> userList = SurvivalWarDbToolManager.instance.getReadDbTool().queryList("select * from " + SurvivalUserInfo.EntryTableName + " where id in (" + GameUtility
                    .convertListToString(userIds) + ")", SurvivalUserInfo.class, new Object[] {});
            for (SurvivalUserInfo user : userList) {
                userMap.put(user.getId(), user);
                allianceIds.add(user.getAllianceId());
            }
        }
        if (allianceIds.size() > 0) {
            List<SurvivalAlliInfo> alliList = SurvivalWarDbToolManager.instance.getReadDbTool().queryList("select * from " + SurvivalAlliInfo.EntryTableName + " where id in (" + GameUtility
                    .convertListToString(allianceIds) + ")", SurvivalAlliInfo.class, new Object[] {});
            for (SurvivalAlliInfo alli : alliList) {
                alliMap.put(alli.getId(), alli);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (long userId : userIds) {
        	SurvivalUserInfo user = userMap.get(userId);
            if (user == null) {
                continue;
            }
            sb.append("#" + user.getServerId() + " ");
            if (user.hasAlliance()) {
            	SurvivalAlliInfo alli = alliMap.get(user.getAllianceId());
                if (alli != null) {
                    sb.append("(" + alli.getShortName() + ")");
                }
            }
            sb.append(user.getName());
            sb.append("\n");
        }
        return sb.toString();
    }
}
