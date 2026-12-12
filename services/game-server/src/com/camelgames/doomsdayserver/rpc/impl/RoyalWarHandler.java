package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.AllianceHospitalManager;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf.RankRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf.RoyalWarPayReward;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarFirstJoin;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarItemBuy;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarUserPayScore;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.RoyalWarConfManager;
import com.camelgames.doomsdayserver.configs.RoyalWarConstantConf;
import com.camelgames.doomsdayserver.configs.RoyalWarInspireConf;
import com.camelgames.doomsdayserver.configs.RoyalWarItemConf;
import com.camelgames.doomsdayserver.configs.RoyalWarKillConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRWUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWAddWallHp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWAirdropBuy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWExit;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWHealHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWHospitalHarvest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWInspire;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWItemBuy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWLeave;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWMapSuperUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWQueryInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWQueryInspire;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWQueryPhaseScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWQueryRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWQueryRankInMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWQueryReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWQueryRule;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWRewardPhaseScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSpeedUpHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncBattleField;
import com.camelgames.doomsdayserver.royalwar.RoyalService;
import com.camelgames.doomsdayserver.royalwar.RoyalWarDataManager;
import com.camelgames.doomsdayserver.royalwar.RoyalWarDbToolManager;
import com.camelgames.doomsdayserver.royalwar.RoyalWarRouter;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarAirdrop;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarInspire;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarUserWatch;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWStageReward;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWUserScoreTask;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.activity.common.RoyalWarActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.valleywar.view.ViewInspireEffect;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@RPCAnnotation
public class RoyalWarHandler {

    private void fillCommonReq(RequestContext context, CrossRequestMessage request) {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        request.userId = context.getUser().getId();
        request.toServerId = war.getBattleServerId();
        request.fromServerId = ConstantConfig.server_id;
    }

    @RPCMethodAnnotation()
    public RPCRWQueryInfo.Response rwQuery(RequestContext context, RPCRWQueryInfo.Request request) {
        UserInfo user = context.getUser();
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        if (ext != null && ext.getRoyalWarId() > 0) {
            boolean joinWar = false;
            List<Map> rows = RoyalWarDbToolManager.instance.getReadDbTool().getList("select war_id from royal_war_node_city where user_id=" + user.getId(), new Object[] {});
            for (Map row : rows) {
                long warId = ((Number) row.get("war_id")).longValue();
                if (warId > 0) {
                    joinWar = true;
                    break;
                }
            }

            if (!joinWar) {
                // 增加判断是否在观战中
                RoyalWar war = RoyalWarService.instance.getCurrentWar();
                if (war != null) {
                    RoyalWarUserWatch watch = RoyalWarDbToolManager.instance.findUserWatch(user.getId(), war.getId());
                    if (watch != null && !watch.isQuit()) {
                        joinWar = true;
                    }
                }
            }
            if (!joinWar) {
                RoyalWarService.instance.leaveWar(user.getId());
            }
        }

        RPCRWQueryInfo.Response resp = new RPCRWQueryInfo.Response();
        resp.royalWarStatus = RoyalWarService.instance.getRwStatus(user.getId());

        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        int curStatusPass = -1;
        if (war != null) {
            war = RoyalWarDbToolManager.instance.findRoyalWar(war.getId());
            RoyalWarFlagUser flagUser = RoyalWarDbToolManager.instance.findRoyalWarFlagUser(war.getId(), user.getId());
            if (flagUser != null) {
                curStatusPass = flagUser.getUpState(war.getStatus());
            }
            resp.fightTime.add(war.getFight1S1());
            resp.fightTime.add(war.getFight2S1());
            resp.fightTime.add(war.getFight3S1());
            if (war.getStatus() == RoyalWarStatus.Finish) {
                resp.ranks = RoyalWarDataManager.instance.getTotalRank(war.getId(), 10);
            } else {
                resp.ranks = RoyalWarDataManager.instance.getTotalRank(war.getId(), 3);
            }
            RoyalWarUserWatch watch = RoyalWarDbToolManager.instance.findUserWatch(user.getId(), war.getId());
            if (watch != null) {
                resp.isWatch = !watch.isQuit();
            }
            resp.curStatusPass = curStatusPass;
            if (flagUser == null) {
                resp.stageStatus = Lists.newArrayList(0, 0, 0);
            } else {
                resp.stageStatus = Lists.newArrayList(flagUser.getFight1StagePassOut().id(), flagUser.getFight2StagePassOut().id(), flagUser.getFight3StagePassOut().id());
            }
            resp.stageStates = RoyalService.instance.getJoinFightStageStates(war, user.getId());
            resp.cityLevel = ConfigManager.getInstance().getRoyalWarConstantConf().getJoinCityLv() - 1;

            RoyalService.instance.updateRoyalItem(user.getId());
            resp.payRewardCount = RoyalWarService.instance.getUserPayScoreRewardCount(user.getId(), war.getActivityId());
            resp.fightEndTime = war.getFight3End();
        }


        return resp;
    }

    @RPCMethodAnnotation()
    public RPCRWJoin.Response rwJoin(RequestContext context, RPCRWJoin.Request request) {
        UserInfo user = context.getUser();
        WorldUser worldUser = WorldUserManager.getInstance().get(user.getId());
        Assertion.notNull(worldUser, RPCErrorType.ErrorDataError, "user %d join royalWar null", user.getId());
        int minLevel = ConfigManager.getInstance().getRoyalWarConstantConf().getJoinCityLv() - 1;
        Assertion.isTrue(minLevel <= worldUser.getCityLevel(), RPCErrorType.ErrorDataError, "user %d join RoyalWar cityLelve %d", user.getId(), worldUser.getCityLevel());
        MapNodeManager.getInstance().lockUser(user.getId());
//        Assertion.isFalse(AlliBattleDataManager.instance.isJoinWar(user.getId()), RPCErrorType.ErrorLegendWarJoinLimit, "user %d cannot join royal war", user.getId());
//        Assertion.isFalse(AllianceRaidUserManager.instance.isJoinRaid(user.getId()), RPCErrorType.ErrorLegendWarJoinLimit, "user %d cannot join royal war", user.getId());
        Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorLegendWarJoinLimit, "user %d cannot join royal war", user.getId());
        Assertion.isFalse(WorldUserManager.getInstance().hasBattleTroop(user.getId()), RPCErrorType.ErrorDataError, "user %d has troop in battle, not allowed to recall", user.getId());

        MapNode city = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        for (Entry<Long, Long> ent : city.getDefendTroops().entrySet()) {
            TroopService.instance.sendBackMarch(ent.getValue(), ent.getKey(), MarchTimeType.Calc);
        }
        TroopService.instance.safeRemoveTroops(user.getId());

        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "RoyalWar null");
        Assertion.isTrue(war.isSettle(), RPCErrorType.ErrorRoyalWarStageNotReady, "rw stage not ready");

        boolean canJoin = false;
        RoyalWarStatus curStatus = war.getStatus();
        RoyalWarFlagUser flagUser = RoyalWarDbToolManager.instance.findRoyalWarFlagUser(war.getId(), user.getId());
        int joinMojo = 0;
        RoyalWarConstantConf constantConf = ConfigManager.getInstance().getRoyalWarConstantConf();
        if (curStatus == RoyalWarStatus.Fight1S1 || curStatus == RoyalWarStatus.Fight2S1 || curStatus == RoyalWarStatus.Fight3S1) {
            if (flagUser != null) {
                RoyalWarFirstJoin first = RoyalService.instance.findFirstJoin(war.getId(), user.getId());
                if (first == null) {
                    canJoin = true;
                } else {
                    int joinFightCount = first.getJoinFightCount();
                    List<Integer> tickets = constantConf.getTicket();
                    canJoin = joinFightCount < tickets.size();
                    canJoin = canJoin && first.isFirstJoin(curStatus);
                    if (canJoin) {
                        joinMojo = tickets.get(joinFightCount);
                    }
                }
            } else {
                canJoin = true;
            }
        } else {
            if (flagUser != null) {
                int curPassOut = flagUser.getUpState(curStatus);
                canJoin = curPassOut == 1;
            }
        }
        request.mojo = joinMojo;
        Assertion.isTrue(canJoin, RPCErrorType.ErrorRoyalWarCanNotJoin, " user %d cannot join curstatus %d ", user.getId(), curStatus.id());

        request.enterData = RoyalWarService.instance.createEnterData(user);

        Assertion.isTrue(GameUtility.convertIntListToMap(request.soldiers).values().stream().mapToInt(l -> l).sum() <= ConfigManager.getInstance().getRoyalWarConstantConf().getSoldierMax()
                , RPCErrorType.ErrorDataError, "user %d join max solider", user.getId());

        fillCommonReq(context, request);
        RoyalWarRouter.routeMsg(context, request);

        RPCRWJoin.Response resp = new RPCRWJoin.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCRWEnterWildMap.Response rwEnterWildMap(RequestContext context, RPCRWEnterWildMap.Request request) {
        UserInfo user = context.getUser();
        Assertion.isFalse(WorldUserManager.getInstance().hasTroops(user.getId()), RPCErrorType.ErrorHasTroopInLocalServer, "user %d has troop in battle, not allowed to recall", user.getId());
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "RoyalWar null");
        Assertion.isTrue(war.isSettle(), RPCErrorType.ErrorRoyalWarStageNotReady, "rw stage not ready");
        request.enterData = RoyalWarService.instance.createEnterData(user);
        fillCommonReq(context, request);
        RoyalWarRouter.routeMsg(context, request);
        RPCRWEnterWildMap.Response resp = new RPCRWEnterWildMap.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCRWSyncBattleField.Response rwSyncBattleField(RequestContext context, RPCRWSyncBattleField.Request request) {
        fillCommonReq(context, request);
        RoyalWarRouter.routeMsg(context, request);
        RPCRWSyncBattleField.Response resp = new RPCRWSyncBattleField.Response();
        resp.dropResp = true;
        return resp;
    }
    @RPCMethodAnnotation()
    public RPCRWHospitalHarvest.Response rwHospitalHarvest(RequestContext context, RPCRWHospitalHarvest.Request request) {
        fillCommonReq(context, request);
        RoyalWarRouter.routeMsg(context, request);
        RPCRWHospitalHarvest.Response resp = new RPCRWHospitalHarvest.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCRWHealHospital.Response rwHealHospital(RequestContext context, RPCRWHealHospital.Request request) {
        UserInfo user = context.getUser();
        request.currentMojo = user.getMojoAndFreeMojo();
        Map<Integer, Integer> treatment = GameUtility.convertIntListToMap(request.soldiers);
        List<BuildingProduction> prods = Lists.newArrayList();
        for (Entry<Integer, Integer> ent : treatment.entrySet()) {
            prods.add(new BuildingProduction(ent.getKey(), ent.getValue()));
        }
        List<Reward> cost = Lists.newArrayList();
        int useTime = AllianceHospitalManager.calcHealCost(user, prods, request.directComplete, cost, ConfigManager.getInstance().getRoyalWarConstantConf().getRoyalCureTimePercent());
        request.finishTime = Time.nowInt() + useTime;
        request.costs = RewardUtil.toList(cost);
        fillCommonReq(context, request);
        RoyalWarRouter.routeMsg(context, request);

        RPCRWHealHospital.Response resp = new RPCRWHealHospital.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCRWSpeedUpHospital.Response rwSpeedUpHospital(RequestContext context, RPCRWSpeedUpHospital.Request request) {
        UserInfo user = context.getUser();
        request.currentMojo = user.getMojoAndFreeMojo();
        List<Integer> speedUpItems = request.speedUpItems;
        List<Integer> currentCounts = Lists.newArrayList();
        if (speedUpItems != null && speedUpItems.size() % 3 == 0) {
            for (int i = 0; i < speedUpItems.size(); i += 3) {
                ItemInfo item = ItemService.instance.getItem(user.getId(), speedUpItems.get(i), speedUpItems.get(i + 1));
                if (item == null) {
                    currentCounts.add(0);
                } else {
                    currentCounts.add(item.getCount());
                }
            }
        }
        request.currentCounts = currentCounts;
        fillCommonReq(context, request);
        RoyalWarRouter.routeMsg(context, request);
        RPCRWSpeedUpHospital.Response resp = new RPCRWSpeedUpHospital.Response();
        resp.dropResp = true;
        return resp;
    }

    private List<ViewRWUserScoreTask> phaseUserPayScoreTask(List<RoyalWarPayReward> scoreConfs, RoyalWarUserPayScore entry) {
        List<ViewRWUserScoreTask> tasks = Lists.newArrayList();
        for (int i = 0; i < scoreConfs.size(); i++) {
            RoyalWarPayReward scoreConf = scoreConfs.get(i);
            ViewRWUserScoreTask task = new ViewRWUserScoreTask();
            task.phase = i;
            task.target = scoreConf.getPoint();
            task.rewards = scoreConf.getRewards();
            int status = entry.getStatus().get(i);
            if (status == 1) {
                task.status = 2;
            } else {
                if (entry.getScore() >= scoreConf.getPoint()) {
                    task.status = 1;
                } else {
                    task.status = 0;
                }
            }
            tasks.add(task);
        }
        return tasks;
    }

    @RPCMethodAnnotation
    public RPCRWQueryPhaseScore.Response queryPhaseScore(RequestContext context, RPCRWQueryPhaseScore.Request request) {
        UserInfo user = context.getUser();
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorActivityEnded, "RoyalWar is null", user.getId());
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        RoyalWarUserPayScore entry = RoyalWarService.instance.getOrCreateUserPayScore(user.getId(), war.getActivityId());
        Assertion.notNull(entry, RPCErrorType.ErrorDataError, "error get RoyalWarUserPayScore user %d actId %d", user.getId(), war.getActivityId());
        List<RoyalWarPayReward> scoreConfs = conf.getPayRewards();
        RPCRWQueryPhaseScore.Response resp = new RPCRWQueryPhaseScore.Response();
        resp.tasks = phaseUserPayScoreTask(scoreConfs, entry);
        resp.score = entry.getScore();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCRWRewardPhaseScore.Response rewardPhaseScore(RequestContext context, RPCRWRewardPhaseScore.Request request) {
        UserInfo user = context.getUser();
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorActivityEnded, "RoyalWar is null", user.getId());
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        RoyalWarUserPayScore entry = RoyalWarService.instance.getOrCreateUserPayScore(user.getId(), war.getActivityId());
        Assertion.notNull(entry, RPCErrorType.ErrorDataError, "error get RoyalWarUserPayScore user %d actId %d", user.getId(), war.getActivityId());
        List<RoyalWarPayReward> scoreConfs = conf.getPayRewards();
        RoyalWarPayReward scoreConf = scoreConfs.get(request.phase);
        Assertion.isTrue(entry.getScore() >= scoreConf.getPoint(), RPCErrorType.ErrorValleyWarUserScoreNotEnough,
                "user %d activity %d user score not enough! phase %d need %d now %d", user.getId(), war.getActivityId(),
                request.phase, scoreConf.getPoint(), entry.getScore());
        int status = entry.getStatus().get(request.phase);
        Assertion.isTrue(status == 0, RPCErrorType.ErrorValleyWarUserScoreRewarded, "user %d activity %d phase %d already rewarded",
                user.getId(), war.getActivityId(), request.phase);

        RewardService.getInstance().giveRewards(user, scoreConf.getRewards());
        entry.getStatus().set(request.phase, 1);
        RoyalWarService.instance.update(entry);
        RPCRWRewardPhaseScore.Response resp = new RPCRWRewardPhaseScore.Response();

        resp.tasks = phaseUserPayScoreTask(scoreConfs, entry);
        resp.score = entry.getScore();
        resp.rewards = scoreConf.getRewards();
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }
    
    @RPCMethodAnnotation()
    public RPCRWQueryRule.Response lwQueryRule(RequestContext context, RPCRWQueryRule.Request request) {
    	RPCRWQueryRule.Response resp = new RPCRWQueryRule.Response();
    	RoyalWar war = RoyalWarService.instance.getCurrentWar();
    	int battleStage = RoyalWar.getStage(war.getStatus());
        for (int i = 1; i <= 3; i++) {
            resp.score.add(RoyalWarKillConfManager.getLevelScoreList(i));
        }
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCRWLeave.Response rwLeave(RequestContext context, RPCRWLeave.Request request) {
        RPCRWLeave.Response resp = new RPCRWLeave.Response();
        resp.dropResp = true;
        UserInfo user = context.getUser();
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        request.toServerId = war.getBattleServerId();
        request.fromServerId = ConstantConfig.server_id;
        request.userId = user.getId();
        RoyalWarRouter.routeMsg(context, request);
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCRWExit.Response rwExit(RequestContext context, RPCRWExit.Request request) {
        RPCRWExit.Response resp = new RPCRWExit.Response();
        resp.dropResp = true;
        UserInfo user = context.getUser();
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        request.toServerId = war.getBattleServerId();
        request.fromServerId = ConstantConfig.server_id;
        request.userId = user.getId();
        request.warId = war.getId();
        RoyalWarRouter.routeMsg(context, request);
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCRWQueryReward.Response rwQueryReward(RequestContext context, RPCRWQueryReward.Request request) {
        RPCRWQueryReward.Response resp = new RPCRWQueryReward.Response();
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorActivityEnded, "RoyalWar is null");
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null");
        List<RankRewardConf> rankRewardConfs = conf.getRankRewards();
        for (RankRewardConf rankRewardConf : rankRewardConfs) {
            resp.rankRewards.add(rankRewardConf.toMessage());
            if (rankRewardConf.getCitySkin().size() > 0) {
                resp.citySkinGid = rankRewardConf.getCitySkin().get(0).getId();
            }
        }
        resp.citySkinRank = conf.getCitySkinMaxRank();
        Map<Integer, List<Reward>> stageRewardConfs = conf.getStageRewards();
        for (int stage : stageRewardConfs.keySet()) {
            ViewRWStageReward view = new ViewRWStageReward();
            view.stage = stage;
            view.rewards = stageRewardConfs.get(stage);
            resp.stageRewards.add(view);
        }
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCRWInspire.Response rwInspire(RequestContext context, RPCRWInspire.Request request) {
        UserInfo user = context.getUser();
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorActivityEnded, "RoyalWar is null");
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null");
        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        Assertion.isTrue(wu.getRoyalWarId() > 0 && wu.isJoinRoyalWar(), RPCErrorType.ErrorDataError, "user %d not in war", user.getId());
        RPCRWInspire.Response resp = new RPCRWInspire.Response();
        resp.dropResp = true;
        request.toServerId = war.getBattleServerId();
        request.fromServerId = ConstantConfig.server_id;
        request.userId = user.getId();
        request.coin = ItemService.instance.getItemCount(user.getId(), GlobalType.itemRWCoin.id(), 0);
        RoyalWarRouter.routeMsg(context, request);
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCRWQueryInspire.Response rwQueryInspire(RequestContext context, RPCRWQueryInspire.Request request) {
        UserInfo user = context.getUser();
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorActivityEnded, "RoyalWar is null");
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null");
        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        Assertion.isTrue(wu.getRoyalWarId() > 0 && wu.isJoinRoyalWar(), RPCErrorType.ErrorDataError, "user %d not in war", user.getId());
        RoyalWarFlagUser flagUser = RoyalWarDbToolManager.instance.findRoyalWarFlagUser(war.getId(), user.getId());
        int curStatusPass = -1;
        if (flagUser != null) {
            curStatusPass = flagUser.getUpState(war.getStatus());
        }
        Assertion.isTrue(curStatusPass == 1, RPCErrorType.ErrorDataError, "user %d not join war", user.getId());
        RPCRWQueryInspire.Response resp = new RPCRWQueryInspire.Response();
        resp.canInspire = false;
        RoyalWarInspire inspire = RoyalWarDbToolManager.instance.findInspire(user.getId(), war.getId());
        List<ViewInspireEffect> views = Lists.newArrayList();
        if (inspire == null) {
            resp.effect = views;
        } else {
            Map<Integer, RoyalWarInspireConf> map = ConfigManager.getInstance().getRoyalWarInspireConfs();
            List<Integer> effects = inspire.getEffects();
            for (int i = 0; i < effects.size(); i++) {
                RoyalWarInspireConf inspireConf = map.get(i + 1);
                int level = effects.get(i);
                ViewInspireEffect view = new ViewInspireEffect();
                view.value = inspireConf.getLvValue() * level;
                view.level = level;
                view.msg = inspireConf.getText();
                views.add(view);
            }
            resp.effect = views;
            resp.canInspire = RoyalWarConfManager.getInstance().canInspire(inspire.getInspireCount());
            if (resp.canInspire) {
                int stage = RoyalWarStatus.getFightStage(war.getStatus());
                resp.cost = RoyalWarConfManager.getInstance().getInspireCost(stage - 1, inspire.getInspireCount());
            }
        }
        return resp;
    }

    @RPCMethodAnnotation
    public void rwItemBuy(RequestContext context, RPCRWItemBuy.Request request) {
        UserInfo user = context.getUser();
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorActivityEnded, "RoyalWar is null");
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null");
        RoyalWarItemConf itemConf = ConfigManager.getInstance().getRoyalWarItemConfs().get(request.gid);
        Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "item gid error");
        Assertion.isTrue(itemConf.isCanBuy(), RPCErrorType.ErrorDataError, "item %d can not buy", request.gid);
        RoyalWarItemBuy itemBuy = RoyalService.instance.getOrCreateItemBuy(war.getId(), user.getId());
        int buyCount = itemBuy.getItemBuy().getOrDefault(request.gid, 0);
        if (itemConf.isCanGoldBuy() && buyCount < itemConf.getGold().size()) {
            // 金币购买
            Assertion.isTrue(request.count == 1, RPCErrorType.ErrorDataError, "gold buy one by one");
            int gold = itemConf.getGold().get(buyCount);
            if (gold > 0) {
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), gold);
            }
            RoyalWarService.instance.recordBuyItem(user.getId(), request.gid, request.count, 0);
        } else {
            int price = itemConf.getPrice() * request.count;
            RewardService.getInstance().pay(user, GlobalType.itemRWCoin.id(), price);
            RoyalWarService.instance.recordCoinLog(user.getId(), price, war.getStatus(), "item");
            RoyalWarService.instance.recordBuyItem(user.getId(), request.gid, request.count, 1);
        }
        itemBuy.getItemBuy().put(request.gid, buyCount + request.count);
        RoyalService.instance.update(itemBuy);
        RewardService.getInstance().giveReward(user, request.gid, request.count);
    }

    @RPCMethodAnnotation
    public RPCRWQueryRank.Response rwQueryRank(RequestContext context, RPCRWQueryRank.Request request) {
        UserInfo user = context.getUser();
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorActivityEnded, "RoyalWar is null");
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null");
        RPCRWQueryRank.Response resp = new RPCRWQueryRank.Response();
        resp.totalRank = RoyalService.instance.getTotalRank(war.getId(), user.getId());
        resp.fightRank1 = RoyalService.instance.getFightRank(war.getId(), 1, user.getId());
        resp.fightRank2 = RoyalService.instance.getFightRank(war.getId(), 2, user.getId());
        resp.fightRank3 = RoyalService.instance.getFightRank(war.getId(), 3, user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCRWQueryRankInMap.Response rwQueryRankInMap(RequestContext context, RPCRWQueryRankInMap.Request request) {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorActivityEnded, "RoyalWar is null");
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null");
        fillCommonReq(context, request);
        request.warId = war.getId();
        RoyalWarRouter.routeMsg(context, request);
        RPCRWQueryRankInMap.Response resp = new RPCRWQueryRankInMap.Response();
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation()
    public RPCRWAddWallHp.Response rwAddWallHp(RequestContext context, RPCRWAddWallHp.Request request) {
        request.warId = RoyalWarService.instance.getCurrentWar().getId();
        fillCommonReq(context, request);
        RoyalWarRouter.routeMsg(context, request);

        RPCRWAddWallHp.Response resp = new RPCRWAddWallHp.Response();
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation()
    public RPCRWUseItem.Response rwUseItem(RequestContext context, RPCRWUseItem.Request request) {
        List<Integer> routeGids = Lists.newArrayList(GlobalType.itemMarchSpeepUp.id(), GlobalType.itemRecall.id(), GlobalType.itemMoveCityRandom.id(), GlobalType.itemRW1.id(),
        		GlobalType.itemRW3.id(),GlobalType.itemRW6.id(), GlobalType.itemRWFog.id(),
                GlobalType.itemRWProtect.id());
        if (routeGids.contains(request.gid)) {
            RoyalWarRouter.routeUseItem(context, request.commonRequest.sid, request.gid, request.level, request.count, request.extData, null,request.targetUserId);
        }

        RPCRWUseItem.Response resp = new RPCRWUseItem.Response();
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation()
    public RPCRWAirdropBuy.Response rwAirdropBuy(RequestContext context, RPCRWAirdropBuy.Request request) {
    	UserInfo user = context.getUser();
    	RoyalWar war = RoyalWarService.instance.getCurrentWar();
        request.warId = war.getId();
        request.stage = war.getFightStage();
        request.warStatus = war.getStatus().id();
        
        long now = Time.nowLong();
        long curStageEndTime = war.getCurRWEndtime(war.getStatus())*Time.Second;
        Assertion.isTrue(now < curStageEndTime - 10*Time.Second, RPCErrorType.ErrorRoyalWarStageWillEnd, "routeUseItem time before end 10 user: %d",user.getId());
        
        RoyalWarAirdrop airdrop = RoyalWarDbToolManager.instance.findRoyalWarAirdrop(user.getId(), request.warId, request.stage, request.gid, request.level, request.idx);
        Assertion.notNull(airdrop, RPCErrorType.ErrorDataError, "rwAirdropBuy airdrop is null user: %d,warId: %d,stage: %d,gid:%d,level:%d,idx:%d",user.getId(), request.warId, request.stage, request.gid, request.level, request.idx);
        int rwCoin = ItemService.instance.getItemCount(user.getId(), GlobalType.itemRWCoin.id(), 0);
        Assertion.isTrue(rwCoin >= airdrop.getPrice(), RPCErrorType.ErrorDataError, "rwAirdropBuy airdrop is null user: %d coin not enough has %d ,need %d",user.getId(),rwCoin,airdrop.getPrice());
        
        fillCommonReq(context, request);
        RoyalWarRouter.routeMsg(context, request);
        
        RPCRWAirdropBuy.Response resp = new RPCRWAirdropBuy.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCRWMapSuperUser.Response rwMapSuperUser(RequestContext context, RPCRWMapSuperUser.Request request) {
        UserInfo user = context.getUser();
        RPCRWMapSuperUser.Response resp = new RPCRWMapSuperUser.Response();
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        RoyalWarFirstJoin firstJoin = RoyalService.instance.findFirstJoin(war.getId(), user.getId());
        Assertion.notNull(firstJoin, RPCErrorType.ErrorDataError, "user %d not join war", user.getId());
        Assertion.isTrue(Time.nowInt() > firstJoin.getMapSuperUserEndTime(), RPCErrorType.ErrorDataError, "user %d still super user", user.getId());
        RoyalWarConstantConf conf = ConfigManager.getInstance().getRoyalWarConstantConf();
        firstJoin.setMapSuperUserEndTime(Time.nowInt() + conf.getSuperUserDuration());
        RoyalService.instance.updateRoyalWarFirstJoin(firstJoin);
        RewardService.getInstance().pay(user, GlobalType.itemRWCoin.id(), conf.getSuperUserCost());
        RoyalWarService.instance.recordUseItemLog(user.getId(), GlobalType.itemRWCoin.id(), 0, conf.getSuperUserCost(), 0, war.getStatus().id(), "RWMapSuperUser");
        resp.mapSuperUserEndTime = firstJoin.getMapSuperUserEndTime();
        return resp;
    }
}
