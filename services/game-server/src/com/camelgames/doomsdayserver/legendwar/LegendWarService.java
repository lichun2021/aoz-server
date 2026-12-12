package com.camelgames.doomsdayserver.legendwar;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AllianceRelation;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.activity.common.LegendWarActivityConf;
import com.camelgames.doomsdayserver.bean.mail.SpyEquip;
import com.camelgames.doomsdayserver.bean.mail.SpyFighter;
import com.camelgames.doomsdayserver.bean.mail.SpyHero;
import com.camelgames.doomsdayserver.bean.mail.SpyTitan;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.LegendWarGoalConfManger;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagTask;
import com.camelgames.doomsdayserver.legendwar.schedules.UpdateLegendAlliUserEvent;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWEnterData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWStatus;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWTask;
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
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UserBadgeBuffService;
import com.camelgames.doomsdayserver.service.UserTechService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WallService;
import com.camelgames.doomsdayserver.service.activity.common.LegendWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRelationService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class LegendWarService {

    public static LegendWarService instance = new LegendWarService();

    public void onBootstrap() {
        loadInitData();

        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateLegendAlliUserEvent(), Time.Second * 5, Time.Minute * 5);
        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                loadInitData();
                loadSchData();
            }

            @Override
            public String getId() {
                return LegendWarService.class.getSimpleName();
            }
        }, Time.Second * 5, Time.Minute);
    }

    private void loadInitData() {
        LegendWarDataManager.instance.loadWarMap();
        LegendWarDataManager.instance.loadServerConfigMap();
        LegendWarDataManager.instance.loadServerInfoMap();
    }

    private void loadSchData() {
        LegendWarMailManager.checkWar();
        LegendWarTickerManager.checkWar();
    }

    public LegendWar getCurrentWar() {
        long weekStart = Time.startOfWeek(Time.nowLong());
        LegendWar currentWar = null;
        for (LegendWar war : LegendWarDataManager.instance.getWarMap().values()) {
            if (weekStart - Time.Day * 2 <= war.getFight1() * Time.Second && war.getFight1() * Time.Second <= weekStart + Time.Week && war.getStatus() != LegendWarStatus.Cancel) {
                if (currentWar == null) {
                    currentWar = war;
                } else if (war.getStatus() != LegendWarStatus.Cancel && war.getStatus() != LegendWarStatus.Finish) {
                    if (currentWar.getStatus() == LegendWarStatus.Finish || currentWar.getStatus() == LegendWarStatus.Cancel) {
                        currentWar = war;
                    }
                }
            }
        }
        return currentWar;
    }

    public void processLogin(UserInfo user) {
        refreshLegendWarData(user.getId());
    }

    public boolean isUserJoinWar(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        return user != null && user.getLegendWar() > 0;
    }

    private void refreshLegendWarData(long userId) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        if (ext != null && ext.getLegendWarId() > 0) {
            LegendWar war = LegendWarDataManager.instance.getWarMap().get(ext.getLegendWarId());
            if (war != null && war.inFight()) {
                return;
            } else {
                leaveWar(userId);
            }
        }
    }

    public void leaveWar(long userId) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        ext.setLegendWarId(0);
        ext.setLegendWarX(0);
        ext.setLegendWarY(0);
        AccountExtService.instance.update(ext);

        WorldUserManager.getInstance().refreshUser(userId);
        CommonResponse.updateUserSimpleView(userId);

        UserInfo user = AccountService.instance.getUserInfo(userId);
        int x = 0;
        int y = 0;
        if (user.isJumpedCrossWar()) {
            x = MapNode.idToX(user.getJumpedCityNodeId());
            y = MapNode.idToY(user.getJumpedCityNodeId());
        } else {
            x = MapNode.idToX(user.getCityNodeId());
            y = MapNode.idToY(user.getCityNodeId());
        }
        CommonResponse.getUpdate(userId).setPosition(x, y);
    }

    public long getLegendWarId(long userId) {
        refreshLegendWarData(userId);
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        return ext == null || ext.getLegendWarId() == 0 ? 0 : ext.getLegendWarId();
    }

    public ViewLWStatus getLWStatus(long userId) {
        refreshLegendWarData(userId);

        ViewLWStatus view = null;
        LegendWar war = this.getCurrentWar();
        LegendWarActivityConf legendWarActivityConf = LegendWarActivityManager.instance.getCurrentViewValidActivity();
        if (war != null && legendWarActivityConf != null && legendWarActivityConf.getId() == war.getActivityId()  && war.getStartTime() * Time.Second - 2 * Time.Day <= Time.nowLong()) {
            view = new ViewLWStatus();
            view.warId = war.getId();
            view.activityId = war.getActivityId();
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
            if (ext == null || ext.getLegendWarId() == 0) {
                view.join = 0;
            } else {
                view.join = 1;
            }
            view.status = war.getStatus().id();
            int endTime = 0;
            switch (war.getStatus()) {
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
            case Wait4:
                endTime = war.getFight4();
                break;
            case Fight4:
                endTime = war.getFight4End();
                break;
            case WaitFinish:
                endTime = war.getEndTime();
                break;
            default:
                break;
            }
            view.timeLeft = endTime - Time.nowInt();
            view.endTime = endTime;
            view.serverId = war.getBattleServerId();
            view.activityFinishTime = war.getEndTime();
            view.freeJoin = LegendService.instance.isFreeJoin(war.getId(), userId) ? 1 : 0;
            view.joinNum = LegendService.instance.getJoinNum(war.getId(), userId);
        }
        return view;
    }

    public void syncAct() {
        List<Long> users = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : users) {
            List<ActivityExhibitionItem> items = LegendWarActivityManager.instance.getValidActivityExhibitionItems(userId);
            for (ActivityExhibitionItem item : items) {
                CommonResponse.addUpdateView(userId, item);
            }
        }
    }

    public ViewLWEnterData createEnterData(UserInfo user) {
        ViewLWEnterData view = new ViewLWEnterData();
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        
        long serverOpenTime = GameUtility.getServerOpenTime();
        List<Integer> legendWarCityLeve = GlobalConf.instance.getLegendWarCityLevel();
        int cityLevelLimit = 0;
        if(Time.nowLong()-serverOpenTime> legendWarCityLeve.get(0) * Time.Day) {
        	cityLevelLimit = legendWarCityLeve.get(1);
        }else if(Time.nowLong() - serverOpenTime > legendWarCityLeve.get(2)* Time.Day) {
        	cityLevelLimit = legendWarCityLeve.get(3);
        }else if(Time.nowLong()- serverOpenTime > legendWarCityLeve.get(4)* Time.Day) {
        	cityLevelLimit = legendWarCityLeve.get(5);
        }

        Assertion.isTrue(cityLevel+1 >= cityLevelLimit, RPCErrorType.ErrorDataError, "user %d city level is less than legend war min level", user.getId());

        LegendWar war = LegendWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d current legend war is null", user.getId());
        Assertion.isTrue(war.inFight(), RPCErrorType.ErrorDataError, "user %d current legend war %d not in fight", user.getId(), war.getId());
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
        view.badgeTechs = UserBadgeBuffService.instance.getSpyBadgeBuffList(user.getId());
        view.firstJoin = LegendService.instance.isFirstJoin(war.getId(), user.getId());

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
        view.viewAlli = createLegendAlliInfo(user.getAllianceId());
        view.viewUser = createLegendUserInfo(user.getId());
//        view.statues = StatueConfManager.toString(UserStatueService.instance.getStatueView(user.getId(), false));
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

    public ViewLWTask createViewTask(LegendWar war, long userId) {
        ViewLWTask view = new ViewLWTask();
        int idx = 1;
        List<LegendWarFlagTask> tasks = LegendWarDbToolManager.instance.findUserTasks(war.getId(), userId, war.getStatus());
        for (LegendWarFlagTask task : tasks) {
            view.current = task.getCurrent();
            view.max = task.getMax();
            view.rewards = LegendWarGoalConfManger.instance.getGoalConf(task.getCityLevel()).getGoals().get(task.getMax()).getClientRewards();
            if (task.getCurrent() < task.getMax()) {
                view.status = 0;
            } else {
                view.status = 1;
            }
            if (task.getReward() > 0) {
                view.status = 2;
            }
            view.index = idx;
            idx++;
            if (task.getReward() == 0)
                break;
        }
        view.total = tasks.size();
        return view;
    }

    public int getTaskTimeLeft(LegendWar war) {
        int endTime = Time.nowInt();
        switch (war.getStatus()) {
        case Fight1:
            endTime = war.getFight1End();
            break;
        case Fight2:
            endTime = war.getFight2End();
            break;
        case Fight3:
            endTime = war.getFight3End();
            break;
        case Fight4:
            endTime = war.getFight4End();
            break;
        }
        return endTime - Time.nowInt();
    }

    public boolean isAllianceJoinWar(long allianceId) {
        if (allianceId == AllianceInfo.NO_ALLIANCE)
            return false;
        return GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + AllianceMember.EntryTableName + " m, " + UserInfoExt.EntryTableName
                + " u where m.alliance_id=" + allianceId + " and m.user_id=u.id and u.legend_war_id>0") > 0;
    }

    public void addSoldiers(final long userId, final Map<Integer, Integer> soldiersMap) {
        final long legendWarId = this.getLegendWarId(userId);
        if (legendWarId > 0 && soldiersMap != null && soldiersMap.size() > 0) {
            ScheduleEventManager.instance.submit(new ScheduleEvent() {
                @Override
                public void exec() {
                    LegendWarRouter.routeAddSoliders(userId, legendWarId, soldiersMap);
                }

                @Override
                public String getId() {
                    return "legend_war_add_solider" + legendWarId + "_" + userId + "_" + UUID.randomUUID().toString();
                }
            });
        }
    }

    public void syncCitySkin(final long userId) {
        final long legendWarId = this.getLegendWarId(userId);
        if (legendWarId > 0) {
            ScheduleEventManager.instance.submit(new ScheduleEvent() {
                @Override
                public void exec() {
                    LegendWarRouter.routeSyncCitySkin(userId, legendWarId);
                }

                @Override
                public String getId() {
                    return "legend_war_sync_city_skin" + legendWarId + "_" + userId + "_" + UUID.randomUUID().toString();
                }
            });
        }
    }

    public void syncEnterWildMap(final long userId) {
        final long legendWarId = this.getLegendWarId(userId);
        if (legendWarId > 0) {
            ScheduleEventManager.instance.submit(new ScheduleEvent() {
                @Override
                public void exec() {
                    LegendWarRouter.routeEnterWildMap(userId, legendWarId);
                }

                @Override
                public String getId() {
                    return "legend_war_enter_wild_map" + legendWarId + "_" + userId + "_" + UUID.randomUUID().toString();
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

    public ViewLegendAlliInfo createLegendAlliInfo(long allianceId) {
        ViewLegendAlliInfo info = null;
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        if (alliance != null) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            info = new ViewLegendAlliInfo();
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
        }
        return info;
    }

    public ViewLegendUserInfo createLegendUserInfo(long userId) {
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
                view.allianceRank = wu.hasAlliance() ? AllianceService.instance.getAllianceMemberRank(wu.getAllianceId(), userId) : 0;
                view.iconBox = wu.getIconBox();
                view.cityLevel = wu.getCityLevel();
                view.kingdomHelperGid = KingdomService.instance.getKingdomHelperGid(userId);
                view.queen = KingdomService.instance.isCurrentKing(userId) && KingdomService.instance.getKigndomQueen() ? 1:0;
            }
        }
        return view;
    }

    public void recordLog(long userId, int gid, int level, int count) {
        try {
            RewardLog log = new RewardLog(gid, level, count);
            log.setLogName("legend_war_item");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add legend_war_item log error");
        }
    }

    public void recordLog(long userId, List<Reward> rewards, long warId, int status) {
        try {
            for (Reward reward : rewards) {
                RewardLog log = new RewardLog(reward.getId(), reward.getLevel(), reward.getCount(), String.valueOf(warId), String.valueOf(status));
                log.setLogName("legend_war_task");
                RequestContext.addRewardLog(userId, log);
            }
        } catch (Exception e) {
            LoggerService.error("add legend_war_item log error");
        }
    }

    public void recordUseItemLog(long userId, int gid, int level, int count, int costMojo, int costCoupon, String desc) {
        try {
            ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
            RewardLog log = new RewardLog(gid, level, count, String.valueOf(conf == null ? 0 : conf.getMojo() * count), String.valueOf(costMojo), String.valueOf(costCoupon), desc);
            log.setLogName("legend_war_detail");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add legend_war_detail log error");
        }
    }

}
