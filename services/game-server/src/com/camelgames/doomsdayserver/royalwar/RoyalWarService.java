package com.camelgames.doomsdayserver.royalwar;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf.RoyalWarPayReward;
import com.camelgames.doomsdayserver.bean.mail.SpyEquip;
import com.camelgames.doomsdayserver.bean.mail.SpyFighter;
import com.camelgames.doomsdayserver.bean.mail.SpyHero;
import com.camelgames.doomsdayserver.bean.mail.SpyTitan;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarItemBuy;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarUserPayScore;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.RoyalWarItemConf;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.schedules.CheckRoyalDataEvent;
import com.camelgames.doomsdayserver.royalwar.schedules.RoyalWarRankRefreshEvent;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWEnterData;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWStatus;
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
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UserBadgeBuffService;
import com.camelgames.doomsdayserver.service.UserTechService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WallService;
import com.camelgames.doomsdayserver.service.activity.common.RoyalWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.UUID;

public class RoyalWarService {
    public static RoyalWarService instance;

    protected GameStorageManager storageManager;

    public RoyalWarService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void onBootstrap() {
        loadInitData(true);

//        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateRoyaleAlliUserEvent(), Time.Second * 5, Time.Minute * 5);
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckRoyalDataEvent(), Time.Second * 5, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new RoyalWarRankRefreshEvent(), Time.Minute, Time.Minute);
    }

    public void loadInitData(boolean bootstrap) {
        RoyalWarDataManager.instance.loadWarMap();
        RoyalWarDataManager.instance.loadServerConfigMap();
        if (!bootstrap) {
            RoyalWarMailManager.checkWar();
            RoyalWarTickerManager.checkWar();
        }
    }

    /**
     * GVG吃鸡活动开始前展示给玩家,活动结束后展示一天
     */
    public RoyalWar getCurrentWar() {
        int nowInt = Time.nowInt();
        for (RoyalWar war : RoyalWarDataManager.instance.getWarMap().values()) {
            if (war.getPreviewTime() <= nowInt && nowInt <= war.getEndviewTime()) {
                return war;
            }
        }
        return null;
    }


    private void refreshRoyalWarData(long userId) {
        UserInfoExt info = AccountExtService.instance.findUserInfoExt(userId);
        if (info != null && info.getRoyalWarId() > 0) {
            RoyalWar war = RoyalWarDataManager.instance.getWarMap().get(info.getRoyalWarId());
            if (war == null || !war.inFight()) {
                leaveWar(userId);
            }
        }
    }

    public void leaveWar(long userId) {
        UserInfoExt info = AccountExtService.instance.findUserInfoExt(userId);
        info.setRoyalWarId(0);
        info.setRoyalBattleField(0);
        info.setRoyalWarX(0);
        info.setRoyalWarY(0);
        info.setJoinRoyalWar(false);
        AccountExtService.instance.update(info);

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

    public boolean isUserJoinWar(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        return user != null && user.getRoyalWarId() > 0;
    }

    public ViewRWStatus getRwStatus(long userId) {
        refreshRoyalWarData(userId);

        ViewRWStatus view = null;
        RoyalWar war = this.getCurrentWar();
        if (war != null) {
            view = new ViewRWStatus();
            RoyalWarStatus status = war.getStatus();
            view.warId = war.getId();
            view.activityId = war.getActivityId();
            view.status = status.id();
            view.startTime = war.getStartTime();
            UserInfoExt info = AccountExtService.instance.findUserInfoExt(userId);
            boolean isJoin = info != null && info.getRoyalWarId() > 0;
            view.join = isJoin ? 1 : 0;
            view.endTime = war.getCurRWEndtime(status);
            view.serverId = war.getBattleServerId();
            view.activityFinishTime = war.getEndTime();
            view.joinMojo = RoyalService.instance.getJoinMojo(war.getId(), userId);
            view.nextFightStartTime = war.getNextFightStartTime(status);
            view.fightCount = RoyalService.instance.getJoinFightCount(war.getId(), userId);
            view.currentFightJoined = !RoyalService.instance.isFirstJoin(war, userId);
        }
        return view;
    }

    public ViewRWEnterData createEnterData(UserInfo user) {
        ViewRWEnterData view = new ViewRWEnterData();
        int cityLevel = CityService.instance.getCityLevel(user.getId());

        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d current royal war is null", user.getId());
        Assertion.isTrue(war.inFight(), RPCErrorType.ErrorDataError, "user %d current royal war %d not in fight", user.getId(), war.getId());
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
        view.firstJoin = RoyalService.instance.isFirstJoin(war, user.getId());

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
        view.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        view.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());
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

    public long getRoyalWarId(long userId) {
        refreshRoyalWarData(userId);
        UserInfoExt info = AccountExtService.instance.findUserInfoExt(userId);
        return (info == null || info.getRoyalWarId() == 0 || !info.isJoinRoyalWar()) ? 0 : info.getRoyalWarId();
    }

    public void syncEnterWildMap(final long userId) {
        final long royalWarId = this.getRoyalWarId(userId);
        if (royalWarId > 0) {
            ScheduleEventManager.instance.submit(new ScheduleEvent() {
                @Override
                public void exec() {
                    RoyalWarRouter.routeEnterWildMap(userId, royalWarId);
                }

                @Override
                public String getId() {
                    return "royal_war_enter_wild_map" + royalWarId + "_" + userId + "_" + UUID.randomUUID().toString();
                }
            });
        }
    }

//    public void recordLog(long userId, int gid, int level, int count,int warStatus) {
//        try {
//            RewardLog log = new RewardLog(gid, level, count,String.valueOf(warStatus));
//            log.setLogName("royal_war_item");
//            RequestContext.addRewardLog(userId, log);
//        } catch (Exception e) {
//            LoggerService.error("add royal_war_item log error");
//        }
//    }
    
    public void recordAirdropLog(long userId, int gid, int level, int count, int cost, int warStatus) {
        try {
            RewardLog log = new RewardLog(gid, level, count, String.valueOf(cost), String.valueOf(warStatus));
            log.setLogName("royal_war_airdrop_buy");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add royal_war_airdrop_buy log error");
        }
    }

    public void recordLog(long userId, List<Reward> rewards, long warId, int status) {
        try {
            for (Reward reward : rewards) {
                RewardLog log = new RewardLog(reward.getId(), reward.getLevel(), reward.getCount(), String.valueOf(warId), String.valueOf(status));
                log.setLogName("royal_war_task");
                RequestContext.addRewardLog(userId, log);
            }
        } catch (Exception e) {
            LoggerService.error("add royal_war_task log error");
        }
    }

//    public void recordLog(long userId, long warId, int gid, int level, int count, int costMojo, String v3) {
//        try {
//            RewardLog log = new RewardLog(gid, level, count, String.valueOf(costMojo), String.valueOf(warId), v3);
//            log.setLogName("royal_war_item");
//            RequestContext.addRewardLog(userId, log);
//        } catch (Exception e) {
//            LoggerService.error("add royal_war_item log error");
//        }
//    }

    public void recordUseItemLog(long userId, int gid, int level, int count, int costMojo, int warStatus, String desc) {
        try {
            ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
            RewardLog log = new RewardLog(gid, level, count, String.valueOf(conf == null ? 0 : conf.getMojo() * count), String.valueOf(costMojo), String.valueOf(warStatus), desc);
            log.setLogName("royal_war_detail");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add royal_war_detail log error");
        }
    }

    public void recordHealSoldiersLog(long userId, int gid, int level, int count, int warStatus, String inS3Protection, String healPopulation) {
        try {
            RewardLog log = new RewardLog(gid, level, count, String.valueOf(warStatus), inS3Protection, healPopulation);
            log.setLogName("royal_heal_soldiers");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add royal_heal_soldiers log error");
        }
    }

    public void recordBuyItem(long userId, int gid, int count, int type) {
        try {
            RewardLog log = new RewardLog(gid, 0, count, String.valueOf(type));
            log.setLogName("royal_war_buy_item");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add royal_war_coin_pay log error");
        }
    }

    public void recordCoinLog(long userId, int count, RoyalWarStatus status, String type) {
        try {
            RewardLog log = new RewardLog(status.id(), 0, count, type);
            log.setLogName("royal_war_coin_pay");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add royal_war_coin_pay log error");
        }
    }

    public void paySuccess(long userId, int count) {
        RoyalWar war = getCurrentWar();
        if (war == null) {
            return;
        }
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        if (conf == null) {
            return;
        }
        RoyalWarUserPayScore score = getOrCreateUserPayScore(userId, war.getActivityId());
        if (score == null) {
            return;
        }
        score.setScore(score.getScore() + count);
        update(score);
        CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
    }

    public List<RoyalWarUserPayScore> findPayScores(long activityId) {
        return this.storageManager.getDbTool().queryList("select * from " + RoyalWarUserPayScore.EntryTableName + " where act_id=?;",
                RoyalWarUserPayScore.class, new Object[] { activityId });
    }

    public RoyalWarUserPayScore getOrCreateUserPayScore(long userId, long activityId) {
        RoyalWarUserPayScore score = this.findUserScore(userId, activityId);
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(activityId);
        if (conf == null) {
            return null;
        }
        List<RoyalWarPayReward> payRewardConfs = conf.getPayRewards();
        if (score == null) {
            score = new RoyalWarUserPayScore();
            score.setActId(activityId);
            score.setUserId(userId);

            List<Integer> status = Lists.newArrayList();
            for (int i = 0; i < payRewardConfs.size(); i++) {
                status.add(0);
            }
            score.setStatus(status);
            create(score);
        }
        return score;
    }

    public void create(RoyalWarUserPayScore score) {
        this.storageManager.create(score);
    }

    public void update(RoyalWarUserPayScore score) {
        this.storageManager.update(score);
    }

    public RoyalWarUserPayScore findUserScore(long userId, long activityId) {
        List<RoyalWarUserPayScore> list = this.storageManager.query(RoyalWarUserPayScore.class, userId);
        for (RoyalWarUserPayScore entry : list) {
            if (entry.getActId() == activityId) {
                return entry;
            }
        }
        return null;
    }

    public int getUserPayScoreRewardCount(long userId, long activityId) {
        int count = 0;
        RoyalWarUserPayScore entry = this.findUserScore(userId, activityId);
        if (entry == null) {
            return 1;
        }
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(activityId);
        List<RoyalWarPayReward> scoreConfs = conf.getPayRewards();
        for (int i = 0; i < scoreConfs.size(); i++) {
            RoyalWarPayReward scoreConf = scoreConfs.get(i);
            int status = entry.getStatus().get(i);
            if (status == 0 && entry.getScore() >= scoreConf.getPoint()) {
                count++;
            }
        }
        return count;
    }

    public void syncAct(int status, int endTime) {
        List<Long> users = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : users) {
            List<ActivityExhibitionItem> items = RoyalWarActivityManager.instance.getValidActivityExhibitionItems(userId);
            for (ActivityExhibitionItem item : items) {
                CommonResponse.addUpdateView(userId, item);
            }

            ViewRWStatus viewRWStatus = new ViewRWStatus();
            viewRWStatus.status = status;
            viewRWStatus.endTime = endTime;
            CommonResponse.getUpdate(userId).royalWarStatus = viewRWStatus;
        }
    }

	public void payItem(long warId,UserInfo user, int gid, int count) {
		RoyalWarItemBuy itemBuy = RoyalService.instance.getOrCreateItemBuy(warId, user.getId());
		RoyalWarItemConf itemConf = ConfigManager.getInstance().getRoyalWarItemConfs().get(gid);
        int useCount = itemBuy.getItemUse().getOrDefault(gid, 0);
        itemBuy.getItemUse().put(gid, useCount + 1);
        RoyalService.instance.update(itemBuy);
        RewardService.getInstance().pay(user, gid, count);
	}
	
	public void returnItemBuy(long warId,long userId, int gid) {
		RoyalWarItemConf itemConf = ConfigManager.getInstance().getRoyalWarItemConfs().get(gid);
		if(itemConf != null) {
			RoyalWarItemBuy itemBuy = RoyalService.instance.getOrCreateItemBuy(warId, userId);
			int useCount = itemBuy.getItemUse().getOrDefault(gid, 0);
			if(useCount > 0) {
				useCount -= 1;
				itemBuy.getItemUse().put(gid, useCount);
		        RoyalService.instance.update(itemBuy);
			}
		}
	}
	
	public void syncCitySkin(final long userId) {
        final long royalWarId = this.getRoyalWarId(userId);
        if (royalWarId > 0) {
            ScheduleEventManager.instance.submit(new ScheduleEvent() {
                @Override
                public void exec() {
                    RoyalWarRouter.routeSyncCitySkin(userId, royalWarId);
                }

                @Override
                public String getId() {
                    return "royal_war_sync_city_skin" + royalWarId + "_" + userId + "_" + UUID.randomUUID().toString();
                }
            });
        }
    }
}
