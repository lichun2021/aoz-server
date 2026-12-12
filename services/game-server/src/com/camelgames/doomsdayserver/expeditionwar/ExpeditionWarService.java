package com.camelgames.doomsdayserver.expeditionwar;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.ExpeditionWarItem;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.activity.common.SurvivalWarActivityConf;
import com.camelgames.doomsdayserver.bean.mail.SpyEquip;
import com.camelgames.doomsdayserver.bean.mail.SpyFighter;
import com.camelgames.doomsdayserver.bean.mail.SpyHero;
import com.camelgames.doomsdayserver.bean.mail.SpyTitan;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ExpeditionWarItemConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarTimeManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagUser;
import com.camelgames.doomsdayserver.expeditionwar.schedules.ExpeditionWarBetTickEvent;
import com.camelgames.doomsdayserver.expeditionwar.schedules.ExpeditionWarSuitMailEvent;
import com.camelgames.doomsdayserver.expeditionwar.schedules.ExpeditionWarSyncPrepareEvent;
import com.camelgames.doomsdayserver.expeditionwar.schedules.UpdateExpeditionServerInfoEvent;
import com.camelgames.doomsdayserver.expeditionwar.schedules.UpdateExpeditionStarEvent;
import com.camelgames.doomsdayserver.expeditionwar.view.ViewEWItem;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWBet;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWEnterData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPopBet;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWServerSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWStatus;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AcademyTechService;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmamentService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.EquipService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MatrixService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UserBadgeBuffService;
import com.camelgames.doomsdayserver.service.UserTechService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WallService;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SurvivalWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDataManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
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

public class ExpeditionWarService {

    public static ExpeditionWarService instance;
    
    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    public ExpeditionWarService() {
        instance = this;
    }

    public void onBootstrap() {
        loadInitData();

        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateExpeditionServerInfoEvent(), Time.Second * 5, Time.Minute * 5);
        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateExpeditionStarEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new ExpeditionWarBetTickEvent(), Time.Minute * 2, Time.Minute * 2);
        ScheduleEventManager.instance.submitWithFixedDelay(new ExpeditionWarSuitMailEvent(), Time.Minute * 5, Time.Minute * 5);
        ScheduleEventManager.instance.submitWithFixedDelay(new ExpeditionWarSyncPrepareEvent(), Time.Minute * 1, Time.Second * 30);
        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {

            @Override
            public void exec() {
                if (Bootstrap.isStarted()) {
                    loadInitData();
                    loadSchData();
                }
            }

            @Override
            public String getId() {
                return ExpeditionWarService.class.getSimpleName();
            }

        }, Time.Second * 5, Time.Minute);

    }

    private void loadInitData() {
        ExpeditionWarDataManager.instance.loadWarMap();
        ExpeditionWarDataManager.instance.loadInfoMap();
        ExpeditionWarDataManager.instance.loadConfMap();
        ExpeditionWarDataManager.instance.loadInfoExtMap();
        ExpeditionWarDataManager.instance.loadStarMap();
        ExpeditionWarDataManager.instance.loadFlagServerMap();
    }

    private void loadSchData() {
        ExpeditionWarMailManager.checkWar();
        ExpeditionWarTickerManager.checkWar();
    }

    public void syncAct() {
        List<Long> users = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : users) {
            List<ActivityExhibitionItem> items = ExpeditionWarActivityManager.instance.getValidActivityExhibitionItems(userId);
            for (ActivityExhibitionItem item : items) {
                CommonResponse.addUpdateView(userId, item);
            }
        }
    }

    /**
     * 本周新远征
     */
    public ExpeditionWar getCurrentWar() {
        long weekStart = CrossKingdomWarTimeManager.monday(Time.nowLong()); // 周日为第一天
        for (ExpeditionWar war : ExpeditionWarDataManager.instance.getWarMap().values()) {
            if (war.getWarStatus() != ExpeditionWarStatus.Cancel && weekStart <= war.getFight1() && war.getFight1() <= weekStart + Time.Week) {
                return war;
            }
        }
        return null;
    }

    /**
     * 本周或者下周新远征,仅用于展示活动面板
     */
    public ExpeditionWar getCurrentOrNextWar() {
        long weekStart = CrossKingdomWarTimeManager.monday(Time.nowLong()); // 周日为第一天
        for (ExpeditionWar war : ExpeditionWarDataManager.instance.getWarMap().values()) {
            if (war.getWarStatus() != ExpeditionWarStatus.Cancel && weekStart <= war.getFight1() && war.getFight1() <= weekStart + 2 * Time.Week) {
                return war;
            }
        }
        return null;
    }
    
    /**
     * 下周远征 仅用于弹板
     */
    public ExpeditionWar getNextWar() {
        long nextWeekStart = CrossKingdomWarTimeManager.monday(Time.nowLong()) + Time.Week; // 周日为第一天
        for (ExpeditionWar war : ExpeditionWarDataManager.instance.getWarMap().values()) {
            if (war.getWarStatus() != ExpeditionWarStatus.Cancel && nextWeekStart <= war.getFight1() && war.getFight1() <= nextWeekStart + 2 * Time.Week) {
                return war;
            }
        }
        return null;
    }

    public boolean isUserJoinWar(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        return user.getExpeditionWarId() > 0;
    }

    public void processLogin(UserInfo user) {
        this.refreshLegendWarData(user.getId());
        ExpeditionWarMailManager.tryCreateFirstOpenMail(user.getId());
    }

    private void refreshLegendWarData(long userId) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        if (ext != null && ext.getExpeditionWarId() > 0) {
            ExpeditionWar war = ExpeditionWarDataManager.instance.findWar(ext.getExpeditionWarId());
            if (war != null && war.inFight()) {
                return;
            } else {
                leaveWar(userId);
            }
        }
    }

    public void leaveWar(long userId) {
        AccountExtService.instance.updateExpeditionWar(userId, 0, 0, 0);
        CommonResponse.updateUserSimpleView(userId);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        int x = user.isJumpedCrossWar() ? MapNode.idToX(user.getJumpedCityNodeId()) : MapNode.idToX(user.getCityNodeId());
        int y = user.isJumpedCrossWar() ? MapNode.idToY(user.getJumpedCityNodeId()) : MapNode.idToY(user.getCityNodeId());
        CommonResponse.getUpdate(userId).setPosition(x, y);
    }

    public long getExpeditionWarId(long userId) {
        this.refreshLegendWarData(userId);
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        return ext == null || ext.getExpeditionWarId() == 0 ? 0 : ext.getExpeditionWarId();
    }

    public ViewEWStatus getEWStatus(long userId) {
        this.refreshLegendWarData(userId);

        if (ExpeditionWarDataManager.instance.getInfoExt() == null || !ExpeditionWarDataManager.instance.getInfoExt().isOpenExpedition()) {
            return null;
        }
        ViewEWStatus view = new ViewEWStatus();
        ExpeditionWar war = this.getCurrentWar();
        if (war != null && war.getWarStatus() != ExpeditionWarStatus.Finish) {
            view.warId = war.getId();
            view.activityId = war.getActivityId();
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
            if (ext == null || ext.getExpeditionWarId() == 0) {
                view.join = 0;
            } else {
                view.join = 1;
            }
            view.warStatus = war.getWarStatus().id();
            long endTime = 0;
            switch (war.getWarStatus()) {
            case Wait1:
                endTime = war.getFight1();
                break;
            case Fight1:
                endTime = war.getFight1End();
                break;
            case Wait2:
                endTime = war.getFight2();
                break;
            case Fight2:
                endTime = war.getFight2End();
                break;
            case Wait3:
                endTime = war.getFight3();
                break;
            case Fight3:
                endTime = war.getFight3End();
                break;
            case WaitFinish:
                endTime = war.getEndTime();
                break;
            default:
                break;
            }
            view.timeLeft = (int) ((endTime - Time.nowLong()) / Time.Second);
            view.endTime = (int) (endTime / Time.Second);
            view.serverId = war.getBattleServerId();
        } else {
            view.warId = 0l;
        }
        return view;
    }

    public ViewEWEnterData createEnterData(UserInfo user) {
        ViewEWEnterData view = new ViewEWEnterData();
        int cityLevel = CityService.instance.getCityLevel(user.getId());

        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d current legend war is null", user.getId());
        Assertion.isTrue(war.inFight(), RPCErrorType.ErrorDataError, "user %d current legend war %d not in fight", user.getId(), war.getId());
        view.warId = war.getId();
        view.userId = user.getId();
        view.soldiers = ArmyService.instance.getSpecialWarSolider(user, false);
        view.puppets = ArmyService.instance.getSpecialWarSolider(user, true);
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
        view.badgeTechs = UserBadgeBuffService.instance.getSpyBadgeBuffList(user.getId());

        CityBuff shieldBuff = CityBuffService.instance.findBuff(user.getId(), GlobalType.itemProtect);
        view.shield = shieldBuff != null ? shieldBuff.getExpireTime() : 0;

        CityBuff fogBuff = CityBuffService.instance.findBuff(user.getId(), GlobalType.itemFog);
        view.fog = fogBuff != null ? fogBuff.getExpireTime() : 0;
        view.maxHp = WallService.instance.getWallInfo(user).maxHp();

        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        view.cityEffect = wu.getCityEffect();
        view.cityDecorationEffect = wu.getCityDecorationEffect();
        view.marchEffect = wu.getValidMarchEffect();
        view.titleEffect = wu.getTitleEffect();
        view.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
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

	public ViewEWServerSimple createViewEWSvr(int serverId) {
        ViewEWServerSimple view = null;
        ExpeditionServerInfo svr = ExpeditionWarDataManager.instance.findInfo(serverId);
        if (svr != null) {
            view = new ViewEWServerSimple();
            view.id = svr.getId();
            view.kingName = svr.getKingName();
            view.kingdomName = svr.getKingdomName();
            view.kingdomFlag = svr.getKingdomFlag();
            view.power = svr.getKingAlliPower();
        }
        return view;
    }

    public boolean isAllianceJoinWar(long allianceId) {
        if (allianceId == AllianceInfo.NO_ALLIANCE)
            return false;
        return GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + AllianceMember.EntryTableName + " m, " + UserInfoExt.EntryTableName
                + " u where m.alliance_id=" + allianceId + " and m.user_id=u.id and u.expedition_war_id>0") > 0;
    }

    public void addSoldiers(final long userId, final Map<Integer, Integer> soldiersMap) {
        final long expeditionWarId = this.getExpeditionWarId(userId);
        if (expeditionWarId > 0 && soldiersMap != null && soldiersMap.size() > 0) {
            ScheduleEventManager.instance.submit(new ScheduleEvent() {
                @Override
                public void exec() {
                    ExpeditionWarRouter.routeAddSoliders(userId, expeditionWarId, soldiersMap);
                }

                @Override
                public String getId() {
                    return "expedition_war_add_solider" + expeditionWarId + "_" + userId + "_" + UUID.randomUUID().toString();
                }
            });
        }
    }

    public void syncCitySkin(final long userId) {
        final long expeditionWarId = this.getExpeditionWarId(userId);
        if (expeditionWarId > 0) {
            ScheduleEventManager.instance.submit(new ScheduleEvent() {
                @Override
                public void exec() {
                    ExpeditionWarRouter.routeSyncCitySkin(userId, expeditionWarId);
                }

                @Override
                public String getId() {
                    return "expedition_war_sync_city_skin" + expeditionWarId + "_" + userId + "_" + UUID.randomUUID().toString();
                }
            });
        }
    }

    public void syncEnterWildMap(final long userId) {
        final long expeditionWarId = this.getExpeditionWarId(userId);
        if (expeditionWarId > 0) {
            ScheduleEventManager.instance.submit(new ScheduleEvent() {
                @Override
                public void exec() {
                    ExpeditionWarRouter.routeEnterWildMap(userId, expeditionWarId);
                }

                @Override
                public String getId() {
                    return "expedition_war_enter_wild_map" + expeditionWarId + "_" + userId + "_" + UUID.randomUUID().toString();
                }
            });
        }
    }

    public void checkAlliSameSvr(long allianceIdA, long allianceIdB) {
        AllianceInfo a = AllianceService.instance.getAllianceInfo(allianceIdA);
        AllianceInfo b = AllianceService.instance.getAllianceInfo(allianceIdB);
        Assertion.isTrue(a != null && b != null && a.getFromServerId() == b.getFromServerId(), RPCErrorType.ErrorLegendWarRelamLimit, "alliance %d and alliance %d not in the same server", allianceIdA,
                allianceIdB);
    }

    public void recordLog(long userId, int gid, int level, int count, int costMojo) {
        try {
            ExpeditionWar war = this.getCurrentWar();
            RewardLog log = new RewardLog(gid, level, count, String.valueOf(costMojo), war == null ? "0" : war.getWarStatus().name());
            log.setLogName("expedition_war_item");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add legend_war_item log error");
        }
    }

    public ViewLegendAlliInfo createEmpireAlliInfo(long allianceId) {
        ViewLegendAlliInfo info = null;
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        if (alliance != null) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            info = new ViewLegendAlliInfo();
            info.id = allianceId;
            info.name = alliance.getName();
            info.shortName = alliance.getShortName();
            info.language = alliance.getLanguage().id();
            info.flag = worldAlliance.getAllianceCustomFlagStr();
            info.power = worldAlliance.getPower();
            info.serverId = ConstantConfig.server_id;
            info.memberCount = AllianceService.instance.getAllianceMembers(allianceId).size();
        }
        return info;
    }

    public ViewLegendUserInfo createEmpireUserInfo(long userId) {
        ViewLegendUserInfo view = null;
        if (WorldUserManager.getInstance().isLocalUser(userId)) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu != null) {
                view = new ViewLegendUserInfo();
                view.id = userId;
                view.name = wu.getName();
                view.language = wu.getLanguage().id();
                view.allianceId = wu.getAllianceId();
                view.systemIcon = wu.getSystemIcon();
                view.customIcon = wu.getCustomIcon();
                view.serverId = ConstantConfig.server_id;
                view.kingdomMemberGid = KingdomService.instance.getKingdomMemberGid(userId);
                view.power = wu.getPower();
                view.userLevel = wu.getLevel();
                view.allianceRank = wu.hasAlliance() ? 0 : AllianceService.instance.getAllianceMemberRank(wu.getAllianceId(), userId);
                view.iconBox = wu.getIconBox();
                view.cityLevel = wu.getCityLevel();
                view.kingdomHelperGid = KingdomService.instance.getKingdomHelperGid(userId);
            }
        }
        return view;
    }

    public List<Integer> findTopSvrs(JdbcDBTool dbTool, String sql) {
        List<Integer> topSvrs = Lists.newArrayList();
        dbTool.getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    try {
                        int serverId = rs.getInt("server_id");
                        topSvrs.add(serverId);
                    } catch (Exception exp) {
                        LoggerService.error("load white_list_word error.", exp);
                    }
                }
                return null;
            }
        });
        return topSvrs;
    }
    
    public int getFinalWinServer(ExpeditionWar war) {
    	int winServer = 0;
    	JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
        List<Integer> topSvrs = findTopSvrs(dbTool, "select server_id, sum(war_score) totalWarScore, sum(score1+score2+score3) totalScore from "
                + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + war.getSeasonIdx() + " and war_type="
                + ExpeditionWarType.Finals.id() + " and activity_id=" + war.getActivityId() + " and no_use=0 "
                + " group by server_id order by totalWarScore desc, totalScore desc ");

		if(topSvrs.size() > 0) {
			winServer = topSvrs.get(0);
		}
    	
    	return winServer;
    }

	public List<ViewEWServerSimple> getPopRankServers(ExpeditionWar curWeekWar) {
		JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
		long seasonIndex = curWeekWar.getSeasonIdx();
		List<ViewEWServerSimple> viewEWServerSimples = Lists.newArrayList();
		//小组赛结束 获取半决赛信息 16强
		if(curWeekWar.getLoopIdx() == 3) {
			List<Integer> topSvrs = dbTool.getJdbcTemplate().queryForList("select server_id from " + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + seasonIndex
            + " and activity_id=" + curWeekWar.getActivityId() + " and war_type=" + ExpeditionWarType.Semi.id() + " and no_use=false", Integer.class);
		    if (topSvrs.isEmpty()) {
		        return null;
		    }
		    
		    for(Integer serverId : topSvrs) {
		    	ViewEWServerSimple vierEwServerSimple = createViewEWSvr(serverId);
		    	viewEWServerSimples.add(vierEwServerSimple);
		    }
		}else if(curWeekWar.getLoopIdx() == 4) {//半决赛结束 获取晋级决赛服务器信息
			List<Integer> finals = dbTool.getJdbcTemplate().queryForList("select server_id from " + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + curWeekWar.getSeasonIdx()
            + " and activity_id=" + curWeekWar.getActivityId() + " and war_type=" + ExpeditionWarType.Finals.id() + " and no_use=false", Integer.class);
			for(Integer serverId : finals) {
		    	ViewEWServerSimple vierEwServerSimple = createViewEWSvr(serverId);
		    	viewEWServerSimples.add(vierEwServerSimple);
		    }
		}else if(curWeekWar.getLoopIdx() == 5) {//决赛结束 弹出冠军信息
			List<ExpeditionWar> wars = ExpeditionWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ExpeditionWar.EntryTableName + " where war_type=" + ExpeditionWarType.Finals
                    .id() + " and season_idx=" + curWeekWar.getSeasonIdx() + " and activity_id=" + curWeekWar.getActivityId() + " and win_server>0", ExpeditionWar.class, new Object[] {});
			if (wars.size() > 0) {
				ExpeditionWar finalWar = wars.get(0);
				ViewEWServerSimple vierEwServerSimple = createViewEWSvr(finalWar.getWinServer());
				viewEWServerSimples.add(vierEwServerSimple);
			}else {
				return null;
			}
		}
		
		return viewEWServerSimples;
		
	}

	public ViewEWPopBet getPopBet(ExpeditionWar curWeekWar) {
		int warType = 0;
        int timeLeft = 0;
        List<ViewEWBet> betViews = Lists.newArrayList();

        long now = Time.nowLong();
        JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
        List<ExpeditionWar> wars = dbTool.queryList("select * from " + ExpeditionWar.EntryTableName + " where season_idx=? and activity_id=? and war_type=?", ExpeditionWar.class, new Object[] {
        		curWeekWar.getSeasonIdx(), curWeekWar.getActivityId(), curWeekWar.getWarType().id() });
        List<ExpeditionWarFlagServer> svrs = dbTool.queryList("select * from " + ExpeditionWarFlagServer.EntryTableName + " where season_idx=? and activity_id=? and war_type=? and no_use=0",
                ExpeditionWarFlagServer.class, new Object[] { curWeekWar.getSeasonIdx(), curWeekWar.getActivityId(), curWeekWar.getWarType().id() });
        if (!wars.isEmpty()) {
            List<Long> warIds = Lists.newArrayList();
            for (ExpeditionWar war : wars) {
                warIds.add(war.getId());
            }
        }

        List<Map> scoreList = dbTool.getList("select server_id, score1+score2+score3 as score from " + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + curWeekWar.getSeasonIdx()
                + " and war_type=" + curWeekWar.getWarType().id(), new Object[] {});
        Map<Integer, Long> scoreMaps = Maps.newHashMap();
        for (Map row : scoreList) {
            int server_id = ((Number) row.get("server_id")).intValue();
            long score = ((Number) row.get("score")).longValue();
            scoreMaps.put(server_id, score);
        }

        if (!svrs.isEmpty()) { // 匹配完成
            for (ExpeditionWar war : wars) {
                ViewEWBet viewBet = new ViewEWBet();
                viewBet.warId = war.getId();
                for (ExpeditionWarFlagServer svr : svrs) {
                    if (svr.getWarId() == war.getId()) {
                        ViewEWServerSimple viewSvr = ExpeditionWarService.instance.createViewEWSvr(svr.getServerId());
                        if (viewSvr != null) {
                            viewSvr.score = scoreMaps.containsKey(svr.getServerId()) ? scoreMaps.get(svr.getServerId()) : 0;
                            viewBet.realmList.add(viewSvr);
                        }
                    }
                }
                Collections.sort(viewBet.realmList, new Comparator<ViewEWServerSimple>() {
                    @Override
                    public int compare(ViewEWServerSimple o1, ViewEWServerSimple o2) {
                        return Integer.compare(o1.id, o2.id);
                    }
                });
                betViews.add(viewBet);
            }
            timeLeft = Math.max(0, (int) ((curWeekWar.getFight1() - GlobalConf.instance.getExpeditionWarBetTime() * Time.Second - now) / Time.Second));
        }
        
        Collections.sort(betViews, new Comparator<ViewEWBet>() {
            @Override
            public int compare(ViewEWBet arg0, ViewEWBet arg1) {
                return Long.compare(arg0.warId, arg1.warId);
            }
        });
        
        ViewEWPopBet viewEWPopBet = new ViewEWPopBet();
        viewEWPopBet.warType = warType;
        viewEWPopBet.timeLeft = timeLeft;
        viewEWPopBet.bets = betViews;
        
        return viewEWPopBet;
	}
	
	public void create(ExpeditionWarItem item) {
        this.storageManager.create(item);
        updateItem(item.getUserId());
    }

    public void delete(ExpeditionWarItem item) {
        this.storageManager.delete(item);
        updateItem(item.getUserId());
    }

    public void update(ExpeditionWarItem item) {
        this.storageManager.update(item);
        updateItem(item.getUserId());
    }
    
    public void updateItem(long userId) {
        ExpeditionWar war = getCurrentWar();
        if (war == null) {
            LoggerService.error("expeditionWar is null, update war item error.");
            return;
        }
        List<ExpeditionWarItem> items = findItems(userId);
        List<ViewEWItem> ewItems = Lists.newArrayList();
        for (ExpeditionWarItem item : items) {
            ewItems.add(item.toView());
        }
        CommonResponse.getUpdate(userId).ewItems = ewItems;
        
        ExpeditionWarFlagUser flagUser = ExpeditionWarDbToolManager.instance.findExpeditionWarFlagUser(userId, war.getId());
        if(flagUser != null) {
        	List<ViewEWItem> ewItemUse = Lists.newArrayList();
            for (int gid : flagUser.getItemUse().keySet()) {
                ViewEWItem view = new ViewEWItem();
                view.gid = gid;
                view.useCount = flagUser.getItemCountUsed(gid);
                ewItemUse.add(view);
            }
            CommonResponse.getUpdate(userId).ewItemUse = ewItemUse;
        }
    }

    public List<ExpeditionWarItem> findItems(long userId) {
        return this.storageManager.query(ExpeditionWarItem.class, userId);
    }

    public ExpeditionWarItem findItem(long userId, int gid) {
        return findItems(userId).stream().filter(item -> item.getGid() == gid).findFirst().orElse(null);
    }
    
    public void payItem(long warId, UserInfo user, int gid, int count) {
        ExpeditionWar war = ExpeditionWarDataManager.instance.findWar(warId);
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d ExpeditionWar is null, error war id %d", user.getId(), warId);
        RewardService.getInstance().pay(user, gid, count);
        ExpeditionWarFlagUser flagUser = ExpeditionWarDbToolManager.instance.findExpeditionWarFlagUser(user.getId(), warId);
        flagUser.recordUse(gid, count);
        ExpeditionWarDbToolManager.instance.updateUserFlag(flagUser);
    }
    
    public void returnItemUse(ExpeditionWar war, long userId, int gid) {
        ExpeditionWarItemConf itemConf = ConfigManager.getInstance().getExpeditionItemConfMap().get(gid);
        if (itemConf != null && war != null) {
        	ExpeditionWarFlagUser flagUser = ExpeditionWarDbToolManager.instance.findExpeditionWarFlagUser(userId, war.getId());
        	if(flagUser != null) {
        		int useCount = flagUser.getItemCountUsed(gid);
        		if (useCount > 0) {
        			flagUser.recordUse(gid, -1);
                    ExpeditionWarDbToolManager.instance.updateUserFlag(flagUser);
        		}
        	}
        }
    }

    
    //************测试消息**************
    
    /**
            * 查询当前war
     *
     * @param request
     * @param response
     */
    public void testFindCurrentWar(RPCTestAny.Request request, RPCTestAny.Response response) {
    	
    	ExpeditionWar currentWar = ExpeditionWarService.instance.getCurrentOrNextWar();
    	if(currentWar == null) {
    		response.result = "当前没有战斗";
            return;
    	}
    	String flagServers = "";
    	String sql = "select * from " + ExpeditionWarFlagServer.EntryTableName + " where war_id = "+currentWar.getId();
        List<ExpeditionWarFlagServer> flags = ExpeditionWarDbToolManager.instance.findFlagServerList(sql);
        if(flags.size() == 0) {
        	flagServers = "没有对应的flagservers";
        }else {
			for(ExpeditionWarFlagServer flagServer : flags) {
				flagServers += String.valueOf(flagServer.getServerId()) + ",";
			}
		}
    	response.result = currentWar.toString() + "==============对应的flagServers:"+flagServers;
    }
}
