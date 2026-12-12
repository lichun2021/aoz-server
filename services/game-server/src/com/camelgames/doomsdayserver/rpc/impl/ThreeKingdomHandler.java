package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomStatus;
import com.camelgames.doomsdayserver.GameEnums.FighterSkillType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.*;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.threekingdom.TKDiceConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGConfManager;
import com.camelgames.doomsdayserver.configs.threekingdom.TKItemConf;
import com.camelgames.doomsdayserver.configs.valleywar.GvgItemConf;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.*;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTkUserKill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTkUserKillList;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.*;
import com.camelgames.doomsdayserver.service.activity.common.threekingdom.ThreeKingdomActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDataManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDbToolManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomRouter;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.*;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.*;
import com.camelgames.doomsdayserver.threekingdom.views.*;
import com.camelgames.doomsdayserver.valleywar.UseItemFrequencyManager;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarInspireRank;
import com.camelgames.doomsdayserver.world.*;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;

@RPCAnnotation
public class ThreeKingdomHandler {

    @RPCMethodAnnotation
    public RPCTkWarQueryPhaseScore.Response queryPhaseScore(RequestContext context, RPCTkWarQueryPhaseScore.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "TkAct is null, uid:%d", user.getId());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null, uid:%d, actId:%d", user.getId(), act.getActId());

        TkWarUserScore tkWarUserScore = ThreeKingdomService.instance.getOrCreateUserScore(user.getId(), act.getActId());
        Assertion.notNull(tkWarUserScore, RPCErrorType.ErrorDataError, "error get WarUserScore user %d actId %d", user.getId(), act.getActId());
        List<ThreeKingdomActivityConf.ThreeKingdomScoreConf> scoreConfs = conf.getScoreConfs();
        RPCTkWarQueryPhaseScore.Response resp = new RPCTkWarQueryPhaseScore.Response();
        for (int i = 0; i < scoreConfs.size(); i++) {
            ThreeKingdomActivityConf.ThreeKingdomScoreConf scoreConf = scoreConfs.get(i);
            ViewTkWarUserScoreTask task = new ViewTkWarUserScoreTask();
            task.phase = i;
            task.target = scoreConf.getPoint();
            task.rewards = scoreConf.getRewards();
            int status = tkWarUserScore.getStatus().get(i);
            if (status == 1) {
                task.status = 2;
            } else {
                if (tkWarUserScore.getScore() >= scoreConf.getPoint()) {
                    task.status = 1;
                } else {
                    task.status = 0;
                }
            }
            resp.tasks.add(task);
        }
        resp.score = tkWarUserScore.getScore();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTkWarRewardPhaseScore.Response rewardPhaseScore(RequestContext context, RPCTkWarRewardPhaseScore.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "TkAct is null", user.getId());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        TkWarUserScore tkWarUserScore = ThreeKingdomService.instance.getOrCreateUserScore(user.getId(), act.getActId());
        Assertion.notNull(tkWarUserScore, RPCErrorType.ErrorDataError, "error get ValleyWarUserScore user %d actId %d", user.getId(), act.getActId());
        List<ThreeKingdomActivityConf.ThreeKingdomScoreConf> scoreConfs = conf.getScoreConfs();
        ThreeKingdomActivityConf.ThreeKingdomScoreConf scoreConf = scoreConfs.get(request.phase);
        Assertion.isTrue(tkWarUserScore.getScore() >= scoreConf.getPoint(), RPCErrorType.ErrorValleyWarUserScoreNotEnough,
                "user %d activity %d user score not enough! phase %d need %d now %d", user.getId(), act.getActId(),
                request.phase, scoreConf.getPoint(), tkWarUserScore.getScore());
        int status = tkWarUserScore.getStatus().get(request.phase);
        Assertion.isTrue(status == 0, RPCErrorType.ErrorValleyWarUserScoreRewarded, "user %d activity %d donate phase %d already rewarded",
                user.getId(), act.getActId(), request.phase);

        RewardService.getInstance().giveRewards(user, scoreConf.getRewards());
        tkWarUserScore.getStatus().set(request.phase, 1);
        ThreeKingdomService.instance.updateLocalDBEntry(tkWarUserScore);
        RPCTkWarRewardPhaseScore.Response resp = new RPCTkWarRewardPhaseScore.Response();
        for (int i = 0; i < scoreConfs.size(); i++) {
            ThreeKingdomActivityConf.ThreeKingdomScoreConf sConf = scoreConfs.get(i);
            ViewTkWarUserScoreTask task = new ViewTkWarUserScoreTask();
            task.phase = i;
            task.target = sConf.getPoint();
            task.rewards = sConf.getRewards();
            int s = tkWarUserScore.getStatus().get(i);
            if (s == 1) {
                task.status = 2;
            } else {
                if (tkWarUserScore.getScore() >= sConf.getPoint()) {
                    task.status = 1;
                } else {
                    task.status = 0;
                }
            }
            resp.tasks.add(task);
        }
        resp.score = tkWarUserScore.getScore();
        resp.rewards = scoreConf.getRewards();
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTkWarQueryItemShop.Response queryItemShop(RequestContext context, RPCTkWarQueryItemShop.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        RPCTkWarQueryItemShop.Response resp = new RPCTkWarQueryItemShop.Response();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ThreeKingdomGrade grade = ThreeKingdomDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorValleyWarNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        TkWarShop shop = ThreeKingdomService.instance.findTkWarShop(user.getId());
        if (shop.needRefresh()) {
            shop.setRefreshCount(0);
            shop.refresh();
            ThreeKingdomService.instance.updateLocalDBEntry(shop);
        }
        for (int i = 0; i < shop.getItems().size(); i++) {
            int gid = shop.getItems().get(i);
            int discount = shop.getDiscount().get(i);
            int count = shop.getCount().get(i);
            GvgItemConf conf = ConfigManager.getInstance().getGvgItemConfMap().get(gid);
            ViewTkWarItem view = new ViewTkWarItem();
            view.gid = gid;
            view.count = count;
            view.discount = discount;
            view.price = (int) Math.ceil(conf.getPrice() * (1 - discount / 100.0d));
            resp.shopItems.add(view);
        }
        resp.refreshPrice = GlobalConf.instance.getGvgShopResetPrice().get(Math.min(shop.getRefreshCount(), GlobalConf.instance.getGvgShopResetPrice().size() - 1));
        resp.refreshTime = (int) (Time.startOfDay(Time.nowLong()) / 1000) + Time.DailyTime;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTkWarRefreshItemShop.Response refreshItemShop(RequestContext context, RPCTkWarRefreshItemShop.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        RPCTkWarRefreshItemShop.Response resp = new RPCTkWarRefreshItemShop.Response();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ThreeKingdomGrade grade = ThreeKingdomDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorValleyWarNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        TkWarShop shop = ThreeKingdomService.instance.findTkWarShop(user.getId());
        if (shop.needRefresh()) {
            shop.setRefreshCount(0);
            shop.refresh();
            ThreeKingdomService.instance.updateLocalDBEntry(shop);
        }
        int needCoin = GlobalConf.instance.getGvgShopResetPrice().get(Math.min(shop.getRefreshCount(), GlobalConf.instance.getGvgShopResetPrice().size() - 1));
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), needCoin);
        ThreeKingdomService.instance.log(user.getId(), GameEnums.OperateTkWarLogType.ShopRefresh, needCoin);
        shop.setRefreshCount(shop.getRefreshCount() + 1);
        shop.refresh();
        ThreeKingdomService.instance.updateLocalDBEntry(shop);
        for (int i = 0; i < shop.getItems().size(); i++) {
            int gid = shop.getItems().get(i);
            int discount = shop.getDiscount().get(i);
            int count = shop.getCount().get(i);
            GvgItemConf conf = ConfigManager.getInstance().getGvgItemConfMap().get(gid);
            ViewTkWarItem view = new ViewTkWarItem();
            view.gid = gid;
            view.count = count;
            view.discount = discount;
            view.price = (int) Math.ceil(conf.getPrice() * (1 - discount / 100.0d));
            resp.shopItems.add(view);
        }
        resp.refreshPrice = GlobalConf.instance.getGvgShopResetPrice().get(Math.min(shop.getRefreshCount(), GlobalConf.instance.getGvgShopResetPrice().size() - 1));
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTkWarBuyItem.Response buyItem(RequestContext context, RPCTkWarBuyItem.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        RPCTkWarBuyItem.Response resp = new RPCTkWarBuyItem.Response();
        TKItemConf conf = ConfigManager.getInstance().getTKItemConfMap().get(request.gid);
        Assertion.isTrue(conf.isCanBuy(), RPCErrorType.ErrorDataError, "valley war user %d item %d can't buy", user.getId(), request.gid);
        int price = conf.getPrice();
        int count = request.count;
        RewardService.getInstance().pay(user, GlobalType.tkWarShopCoin.id(), price * count);
        ThreeKingdomService.instance.log(user.getId(), GameEnums.OperateTkWarLogType.ItemBuy, price * count);
        RewardService.getInstance().giveReward(user, request.gid, count);
        TkWarItem item = ThreeKingdomService.instance.findTkWarItem(user.getId(), request.gid);
        resp.item = item.toView();
        CommonResponse.getUpdate(user.getId()).tkItems = ViewService.instance.createViewTkWarItems(user);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTKQueryAlliRank.Response threeKingdomWarQueryRank(RequestContext context, RPCTKQueryAlliRank.Request request) {
        UserInfo user = context.getUser();

        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ThreeKingdomAct is null", user.getId());

        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        RPCTKQueryAlliRank.Response resp = new RPCTKQueryAlliRank.Response();
        List<ViewAlliance> rankList = ThreeKingdomService.instance.getRankList(act, request.index, conf.getServerMap().get(ConstantConfig.server_id), false);
        resp.ranks = rankList;

        if (Time.nowLong() >= act.getFinalStageDays().get(0)){
            List<ViewAlliance> finalRankList = ThreeKingdomService.instance.getFinalRankList(act, conf.getServerMap().get(ConstantConfig.server_id));
            resp.finalRanks = finalRankList;

            if (act.getActStatus().id() > ThreeKingdomStatus.FINAL1FIGHT.id()) {
                resp.firstPeriodRanks = ThreeKingdomService.instance.getHisFinalRankList(act, conf.getServerMap().get(ConstantConfig.server_id), 1);
            } else if (act.getActStatus().id() >= ThreeKingdomStatus.FINAL1PREPARE.id()) {
                resp.firstPeriodRanks = ThreeKingdomService.instance.getFinalRankListGroup(act, conf.getServerMap().get(ConstantConfig.server_id));
            }
            if (act.getActStatus().id() > ThreeKingdomStatus.FINAL2FIGHT.id()) {
                resp.secondPeriodRanks= ThreeKingdomService.instance.getHisFinalRankList(act, conf.getServerMap().get(ConstantConfig.server_id), 2);
            } else if (act.getActStatus().id() >= ThreeKingdomStatus.FINAL2PREPARE.id()) {
                resp.secondPeriodRanks = ThreeKingdomService.instance.getFinalRankListGroup(act, conf.getServerMap().get(ConstantConfig.server_id));
            }
            if (act.getActStatus().id() > ThreeKingdomStatus.FINAL3FIGHT.id()) {
                resp.thirdPeriodRanks = ThreeKingdomService.instance.getHisFinalRankList(act, conf.getServerMap().get(ConstantConfig.server_id), 3);
            } else if (act.getActStatus().id() >= ThreeKingdomStatus.FINAL3PREPARE.id()) {
                resp.thirdPeriodRanks = ThreeKingdomService.instance.getFinalRankListGroup(act, conf.getServerMap().get(ConstantConfig.server_id));
            }

        }
        return resp;

    }

    @RPCMethodAnnotation
    public RPCTkActInfo.Response tkActInfo(RequestContext context, RPCTkActInfo.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ThreeKingdomAct is null", user.getId());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null:%d-%d", user.getId(), act.getActId());

        RPCTkActInfo.Response resp = new RPCTkActInfo.Response();
        GameEnums.ThreeKingdomStatus status = act.getActStatus();
        resp.tkStatus = status.id();
        resp.stageTimeLeft = act.getActStatusEndTimes();
        resp.timeLeft = act.getEndTime();
        ThreeKingdomGrade grade = ThreeKingdomDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        long now = Time.nowLong();
        if (grade == null) {
            resp.groupId = -1;
        } else {
            resp.groupId = grade.getGroupId();
        }
        if (grade != null) {
            resp.joinPre = act.getActStatus().id() >= GameEnums.ThreeKingdomStatus.GROUP1.id() ? true : false;
            if (act.inGroupStage(now)) {
                resp.joinWar = true;
            } else if (act.inFinalStage(now)) {
                resp.joinWar = grade.getGrade() == GameEnums.ThreeKingdomActAlliGrade.Point.id();
            } else {
                resp.joinWar = false;
            }
        } else {
            resp.joinPre = false;
            resp.joinWar = false;
        }
        List<ViewAlliance> rankList = ThreeKingdomService.instance.getRankList(act, resp.groupId, conf.getServerMap().get(ConstantConfig.server_id), false);
        for (ViewAlliance view : rankList) {
            if (view.id == user.getAllianceId()) {
                resp.alliRank = view.commonRankIndex;
                resp.alliScore = view.commnRankScore.intValue();
            }
        }

        int spyCount = 0;
        Optional<Long> warIdOp = ThreeKingdomService.instance.findNextWarId(user.getAllianceId(), conf.getId());
        if(warIdOp.isPresent()) {
            ThreeKingdomWarUser warUser = ThreeKingdomDbToolManager.instance.findThreeKingdomWarUser(warIdOp.get(), user.getId());
            spyCount = warUser!=null?warUser.getSpyCount():0;
        }
        resp.constantList.add(conf.getTop60());
        resp.constantList.add(conf.getCityLevel());
        resp.constantList.add(conf.getJoinAlliance());
        resp.constantList.add(conf.getGroupSize());
        resp.constantList.add(conf.getAlliSize());
        resp.constantList.add(conf.getSpyNeed(spyCount + 1));
        resp.constantList.add(act.getGroupStageDays().size() - 1);
        resp.constantList.add(conf.getPeopleMax());
        resp.constantList.add(conf.getPoint());
        resp.constantList.add(conf.getEmptyHonorPoint());
        resp.constantList.add(conf.getExtraPoint());
        resp.constantList.add(conf.getCenterBreakPoint());
        List<Integer> sids = Lists.newArrayList();
        if(conf.getServerGroupMap()!=null){
            int serverGroupId = conf.getServerMap().get(ConstantConfig.server_id);
            sids = conf.getServerGroupMap().get(serverGroupId);
        }
        resp.constantList.add(sids!=null?sids.size():0);


        if (grade != null) {
            ThreeKingdomService.instance.updateAlliUserData(user);
        }
        if (status.id() == GameEnums.ThreeKingdomStatus.PREVIEW.id() && user.getAllianceId() != AllianceInfo.NO_ALLIANCE) {
            RankUnit unit = RankingManager.instance.get(GameEnums.RankInfoType.AlliancePower).findById(user.getAllianceId());
            resp.alliRank = unit == null ? -1 : unit.getIndex() + 1;
        }
        resp.soldiers = GameUtility.convertMapToIntList(ArmyService.instance.getMineWarSolider(user));

        resp.isSettle = act.isSettle();
        if (status.id() > GameEnums.ThreeKingdomStatus.PREVIEW.id() && status.id() < GameEnums.ThreeKingdomStatus.RESULT.id()) {
            resp.scoreTicker = ThreeKingdomDataManager.instance.getScoreRank(act.getActId());
        }
        if (act.inFight()) {
            resp.killTicker = ThreeKingdomDataManager.instance.getKillRank(act.getActId(), act.getActStatus().id());
        }

        LoggerService.debug("tk status is :{}", act.getActStatus());
        if (act.getActStatus().id() >= GameEnums.ThreeKingdomStatus.GROUP1.id()) {
            List<ViewTkWarField> FieldList = ThreeKingdomService.instance.getTkBattleInfo(user);
            LoggerService.debug("tk FieldList size is :{}", FieldList!=null?FieldList.size():0);
            for (ViewTkWarField field : FieldList) {
                LoggerService.debug("tk field time is :{}", field.startTime);
                if (field.startTime / Time.Second >= Time.startOfDay(Time.nowLong()) / Time.Second ) {
                    resp.vf = field;
                    resp.joinWar = true;
                    break;
                }
            }
        }else{
            LoggerService.debug("tk status is no send hvf:{}", act.getActStatus());
        }

        resp.huntTreasureConsumeItemNum = conf.getHuntTreasureConsumeItem().getCount();
        resp.isHuntTreasureComplete = ThreeKingdomService.instance.isHuntTreasureCompleted(user.getId(), conf.getId());
        ThreeKingdomInspireUser threeKingdomInspireUser = ThreeKingdomService.instance.findInspireUser(user.getId(), act.getActId());
        resp.destroyCount = threeKingdomInspireUser!=null?threeKingdomInspireUser.getDestroyCount():0;
        ThreeKingdomInspire inspire = ThreeKingdomDbToolManager.instance.findInspire(act.getActId(), user.getAllianceId());
        resp.canInspire = TKGVGConfManager.getInstance().canInspire(inspire!=null?inspire.getInspireCount():0);
        if (resp.canInspire) {

            resp.inspireCost = TKGVGConfManager.getInstance().getInspireCost(inspire!=null?inspire.getInspireCount():0);
        }

        List<ThreeKingdomGrade> finalGradeList = ThreeKingdomDbToolManager.instance.getFinalAlliGradeMsg(act.getActId(), conf.getServerMap().get(ConstantConfig.server_id));
        List<ThreeKingdomGrade> finalGrades = finalGradeList.stream().filter(g->g.getAllianceId() == user.getAllianceId()).collect(Collectors.toList());
        if(finalGrades!=null && finalGrades.size()>0){
            ThreeKingdomGrade finalGrade = finalGrades.get(0);
            resp.alliScore = finalGrade.getFinalScore();
        }

        ThreeKingdomInspire threeKingdomInspire = ThreeKingdomDbToolManager.instance.findInspire(act.getActId(), user.getAllianceId());
        if(threeKingdomInspire!=null){
            if(act.canLayout()) {
                resp.buffProgress = threeKingdomInspire.getBuffInProgressLevel();
            }
        }
        resp.defendTips = ThreeKingdomService.instance.checkDefTip(act.getActId(), user.getId());
        resp.fightLogTip = ThreeKingdomService.instance.checkFightLogTip(act.getActId(), user);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTkQueryReward.Response tkQueryRankReward(RequestContext context, RPCTkQueryReward.Request request) {
        UserInfo user = context.getUser();

        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ThreeAct is null", user.getId());

        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        RPCTkQueryReward.Response resp = new RPCTkQueryReward.Response();

        int index = request.index;
        if(index == 1){
            resp.perRankRewarList = conf.getPerRankRewars();
        }else {
            resp.alliRankRewarList = conf.getAlliRankRewars();
            resp.finalsRankRewarList = conf.getFinalsRewardMessage();
        }

        return resp;
    }

    @RPCMethodAnnotation
    public RPCTkQueryUserPersonalHonorRank.Response tkQueryUserPersonalHonorRank(RequestContext context, RPCTkQueryUserPersonalHonorRank.Request request) {
        UserInfo user = context.getUser();

        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null", user.getId());

        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        List<ViewUserSimple> rank = ThreeKingdomService.instance.getPersonalHornorRankList(act,conf.getServerMap().get(ConstantConfig.server_id), conf.getPersonalRankMax());

        RPCTkQueryUserPersonalHonorRank.Response resp = new RPCTkQueryUserPersonalHonorRank.Response();

        List<ViewUserSimple> honorLimitRanks = Lists.newArrayList();


        ThreeKingdomUserActScore threeKingdomUserActScore = ThreeKingdomDbToolManager.instance.findThreeKingdomUserActScore(user.getId(), act.getActId());
        if(threeKingdomUserActScore!=null){
            WorldUser worldUser = WorldUserManager.getInstance().get(user.getId());
            ViewUserSimple vu = new ViewUserSimple();
            vu.id = user.getId();
            vu.name = user.getName();
            vu.language = user.getLanguage().id();
            vu.icon = worldUser.getSystemIcon();
            vu.customIcon = worldUser.getCustomIcon();
            vu.serverId = ConstantConfig.server_id;
            vu.iconBox = worldUser.getIconBox();//((Number) resultItem.get("icon_box")).intValue();
            vu.allianceId = worldUser.getAllianceId();//((Number) resultItem.get("alli_id")).longValue();
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
            vu.allianceFullName = worldAlliance!=null?worldAlliance.getName():"";
            vu.allianceShortName = worldAlliance!=null?worldAlliance.getShortName():"";

            vu.commnRankScore = threeKingdomUserActScore.getScore();
            resp.selfRank = vu;
        }
        for(ViewUserSimple vu:rank){
            if(vu.id ==user.getId()){

                if(vu.commnRankScore>= GlobalConf.instance.getGvgRankHonour()) {
                    resp.myRank = vu.commonRankIndex;
                }
            }

            if(vu.commnRankScore>= GlobalConf.instance.getGvgRankHonour()){
                honorLimitRanks.add(vu);
            }
        }
        resp.ranks = honorLimitRanks;
        return resp;

    }

    @RPCMethodAnnotation
    public RPCTkQueryUserKillRank.Response tkQueryUserKillRank(RequestContext context, RPCTkQueryUserKillRank.Request request) {
        UserInfo user = context.getUser();

        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null", user.getId());
        long allianceId = user.getAllianceId();
        Assertion.isTrue(allianceId > 0, RPCErrorType.ErrorDataError, "allianceid must > 0", user.getId());

        TkKillRank tkKillRank = ThreeKingdomService.instance.getUserKillRankListWithAlliId(request.warId, user.getId());
        RPCTkQueryUserKillRank.Response response = new RPCTkQueryUserKillRank.Response();

        a:for(ViewTkUserKillList vtkuks : tkKillRank.ranks){
            for(ViewTkUserKill vtkuk : vtkuks.tkUserKillList){
                if(vtkuk.userInfo.id == user.getId()){
                    response.myRank = vtkuk.userInfo.commonRankIndex;
                    break a;
                }
            }

        }


        response.ranks = tkKillRank.ranks;
        return response;
    }

    @RPCMethodAnnotation
    public RPCTkQueryHuntTreasureInfo.Response queryUserHuntTreasure(RequestContext context, RPCTkQueryHuntTreasureInfo.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        return ThreeKingdomService.instance.queryHuntTreasureInfo(user, act, conf);
    }



    @RPCMethodAnnotation
    public RPCTkOpenHuntTreasure.Response openUserHuntTreasure(RequestContext context, RPCTkOpenHuntTreasure.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        return ThreeKingdomService.instance.openHuntTreasure(user, act, conf);
    }

    @RPCMethodAnnotation
    public RPCTkHuntTreasure.Response huntTreasure(RequestContext context, RPCTkHuntTreasure.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        TkHuntTreasureUser entry = ThreeKingdomService.instance.findHuntTreasureUser(user.getId(), act.getActId());
        Assertion.isTrue(entry!=null && entry.getIsOpen()==1, RPCErrorType.ErrorDataError, "user hunt treasure %d not has correct state.", user.getId());
        Assertion.isTrue(entry!=null && entry.getIsSendAll()==0, RPCErrorType.ErrorDataError, "user hunt treasure %d not has All send  state.", user.getId());

        return ThreeKingdomService.instance.huntTreasure(user, conf, entry, request.cellId);
    }

    @RPCMethodAnnotation
    public RPCTkQueryHuntTreasureUntakeRwds.Response queryUntakeRwds(RequestContext context, RPCTkQueryHuntTreasureUntakeRwds.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        TkHuntTreasureUser huntTreasureUser = ThreeKingdomService.instance.findHuntTreasureUser(user.getId(), act.getActId());
        Assertion.isTrue(huntTreasureUser!=null && huntTreasureUser.getIsOpen()==1, RPCErrorType.ErrorDataError, "user hunt treasure %d not has correct state.", user.getId());

        return ThreeKingdomService.instance.queryUntakeRwds(conf, huntTreasureUser);
    }

    @RPCMethodAnnotation
    public RPCTkHuntTreasureExchange.Response exchangeHuntTreasureKey(RequestContext context, RPCTkHuntTreasureExchange.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());


        TkHuntTreasureUser tkHuntTreasureUser = ThreeKingdomService.instance.findHuntTreasureUser(user.getId(), act.getActId());
        Assertion.notNull(tkHuntTreasureUser, RPCErrorType.ErrorDataError, "user %d hunt treasure is null", user.getId());

        List<Integer> exchangeDatas = tkHuntTreasureUser.getExchangeDatas();
        int userAlreadyBuyNum = 0;
        int userBuyIdx = -1;
        for (int i = 0; i < exchangeDatas.size(); i += 2) {
            if (exchangeDatas.get(i).intValue() == request.number) {
                userAlreadyBuyNum = exchangeDatas.get(i + 1);
                userBuyIdx = i;
                break;
            }   
        }

        ThreeKingdomActivityConf.HuntTreasureExchangeItemConf huntTreasureExchangeItemConf = conf.getHuntTreasureExchangeConfMap().get(request.number);

        Assertion.isTrue(userAlreadyBuyNum + request.exchangeKeyNumber <= huntTreasureExchangeItemConf.getExchangeLimit(), RPCErrorType.ErrorDataError,
                "user %d has not enough buy num", user.getId(), huntTreasureExchangeItemConf.getExchangeItemId());


        Reward needPay = new Reward(huntTreasureExchangeItemConf.getExchangeItemId(), huntTreasureExchangeItemConf.getExchangeNumber() * request.exchangeKeyNumber);
        RewardService.getInstance().pay(user, needPay);

        RewardService.getInstance().giveReward(user,GlobalType.tkHuntTreasureKey.id(),request.exchangeKeyNumber);
        tkHuntTreasureUser.getExchangeDatas().set(userBuyIdx + 1, request.exchangeKeyNumber + userAlreadyBuyNum);

        ThreeKingdomService.instance.updateLocalDBEntry(tkHuntTreasureUser);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        RPCTkHuntTreasureExchange.Response response = new RPCTkHuntTreasureExchange.Response();
        response.exchangeDatas = tkHuntTreasureUser.getExchangeMessage(conf);

        return response;
    }


    @RPCMethodAnnotation
    public RPCTkWarBattleInfo.Response tkWarBattleInfo(RequestContext context, RPCTkWarBattleInfo.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        ThreeKingdomGrade grade = ThreeKingdomDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorTKNotJoinWar, "user alliance %d not join war", user.getAllianceId());

        RPCTkWarBattleInfo.Response resp = new RPCTkWarBattleInfo.Response();
        if(act.isSettle()) {
            List<ViewTkWarField> FieldList = ThreeKingdomService.instance.getTkBattleInfo(user);
            List<ViewTkWarField> unchoosedFieldList = Lists.newArrayList();
            long startOfDay = Time.startOfDay(Time.nowLong());
            for (ViewTkWarField field : FieldList) {
                LoggerService.debug("field.startTime:{}", field.startTime);
                if (field.startTime / Time.Second >= startOfDay / Time.Second && field.endTime / Time.Second <= (startOfDay+Time.Day ) / Time.Second) {
                    resp.vf.add(field);
                } else if(field.startTime / Time.Second <= startOfDay / Time.Second){
                    resp.historyVf.add(field);
                } else {
                    unchoosedFieldList.add(field);
                }
            }

            if(resp.vf.size()==0&& unchoosedFieldList.size()>0){
                long minStartT = unchoosedFieldList.get(0).startTime;
                ViewTkWarField choosedField = null;
                for(ViewTkWarField tkWarField : unchoosedFieldList){
                    if(tkWarField.startTime <= minStartT){
                        choosedField = tkWarField;
                        minStartT = tkWarField.startTime;
                    }
                }
                resp.vf.add(choosedField);
            }

        }
        return resp;

    }


    @RPCMethodAnnotation
    public RPCTKSetDefFormation.Response tkSetDefFormation(RequestContext context, RPCTKSetDefFormation.Request request) {
        UserInfo user = context.getUser();
        
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tk act is null", user.getId());
        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        Assertion.isTrue(request.soldiers != null && request.soldiers.size() > 0, RPCErrorType.ErrorDataError, "soldier not empty");
        TroopService.instance.checkTroopSoldierCountLimit(user, GameUtility.convertIntListToMap(request.soldiers), false, true);
        FighterService.instance.checkFighterCount(user, GameUtility.convertIntListToMap(request.soldiers), request.fighterId);
        boolean gidAndCounLimit = ArmyService.instance.checkMineSoliders(user, GameUtility.convertIntListToMap(request.soldiers));
        Assertion.isTrue(gidAndCounLimit, RPCErrorType.ErrorTroopSoliderLimit, "userArmy not enough soldier");
        
        ThreeKingdomService.instance.checkJoin(user.getAllianceId(), user.getId(), conf);
        ThreeKingdomService.instance.checkPrepareTime(act);
        request.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        request.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());
        request.actId = act.getActId();
        Map<Integer, Integer> battleTech = GameUtility.convertIntListToMap(BattleService.instance.getCrossMineBattleEffects(user.getId()));
        Map<Integer, Integer> fighterTech = FighterService.instance.getFighterEffects(user.getId(), request.fighterId);
        request.techs = GameUtility.convertMapToIntList(GameUtility.add(battleTech, fighterTech));
        request.alliId = user.getAllianceId();
        request.buffList = CityService.instance.getBuffList(user);
        request.titanBattleInfo = TitanService.instance.getTitanBattleInfo(user.getId());
        request.titanSkinInfo = TitanService.instance.getTitanSkinBattleInfo(user.getId());
        request.titanPowerList = TitanService.instance.getTitanPowrList(user.getId());
        request.fighterPower = FighterService.instance.getFighterPower(FighterService.instance.getUserFighterById(user.getId(), request.fighterId));
        request.fighterBattleInfo = FighterService.instance.getFighterSkillEffect(user.getId(), request.fighterId, FighterSkillType.active);
        request.fighterAdvanceLevel = FighterService.instance.getFighterAdvanceLevel(user.getId(), request.fighterId);
        request.fighterSkinGid = FighterService.instance.getFighterSkinGid(user.getId(), request.fighterId);
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        
        RPCTKSetDefFormation.Response resp = new RPCTKSetDefFormation.Response();
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKSetPrepareNode.Response tkSetPrepareNode(RequestContext context, RPCTKSetPrepareNode.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tk act is null", user.getId());
        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        ThreeKingdomService.instance.checkPrepareTime(act);
        request.actId = act.getActId();
        request.alliId = user.getAllianceId();
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        RPCTKSetPrepareNode.Response resp = new RPCTKSetPrepareNode.Response();
        resp.dropResp = true;
        return resp;
    }


    @RPCMethodAnnotation
    public RPCTKRetreatPrepareNode.Response tkRetreatPrepareNode(RequestContext context, RPCTKRetreatPrepareNode.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tk act is null", user.getId());
        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        ThreeKingdomService.instance.checkPrepareTime(act);
        request.actId = act.getActId();
        request.alliId = user.getAllianceId();
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        RPCTKRetreatPrepareNode.Response resp = new RPCTKRetreatPrepareNode.Response();
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKMovePrepareNode.Response tkMovePrepareNode(RequestContext context, RPCTKMovePrepareNode.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tk act is null", user.getId());
        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        ThreeKingdomService.instance.checkPrepareTime(act);
        request.actId = act.getActId();
        request.chief = AllianceService.instance.isAllianceLeader(user.getId());
        request.alliId = user.getAllianceId();
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        RPCTKMovePrepareNode.Response resp = new RPCTKMovePrepareNode.Response();
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKMovePrepareIsland.Response tkMovePrepareIsland(RequestContext context, RPCTKMovePrepareIsland.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tk act is null", user.getId());
        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        ThreeKingdomService.instance.checkPrepareTime(act);
        request.actId = act.getActId();
        request.chief = AllianceService.instance.isAllianceLeader(user.getId());
        request.alliId = user.getAllianceId();
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        RPCTKMovePrepareIsland.Response resp = new RPCTKMovePrepareIsland.Response();
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKQueryDefFormation.Response tkQueryDefFormation(RequestContext context, RPCTKQueryDefFormation.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tk act is null", user.getId());
        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        ThreeKingdomService.instance.checkPrepareTime(act);
        request.actId = act.getActId();
        request.alliId = user.getAllianceId();
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        RPCTKQueryDefFormation.Response resp = new RPCTKQueryDefFormation.Response();
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKFieldInfo.Response tkFieldInfo(RequestContext context, RPCTKFieldInfo.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d has no alliance", user.getId());
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tk act is null", user.getId());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        List<ViewTKAllianceField> list = ThreeKingdomService.instance.getTKFieldInfo(user.getAllianceId(), request.warId);
        RPCTKFieldInfo.Response response = new RPCTKFieldInfo.Response();
        response.enemies = list;
        response.canAttack = ThreeKingdomDbToolManager.instance.hasSetDefence(request.warId, user.getId());
        ThreeKingdomInspire inspire = ThreeKingdomDbToolManager.instance.findInspire(act.getActId(), user.getAllianceId());
        response.inspire = inspire.getBuffActiveLevel();
        response.destroy = inspire.getDebuffActiveLevel();
        ThreeKingdomWarUser warUser = ThreeKingdomDbToolManager.instance.findThreeKingdomWarUser(user.getId(), request.warId);
        if (warUser != null) {
        	response.allSoldiers = GameUtility.convertMapToIntList(warUser.getOldSoliders());
        	response.curSoldiers = GameUtility.convertMapToIntList(warUser.getNewSoliders());
        	response.killSoldiers = GameUtility.convertMapToIntList(warUser.getKillSoliders());
        	response.spyCount = warUser.getSpyCount();
        	response.spyTotalTimes = conf.getSpyCount();
        	response.spyNeed = conf.getSpyNeed(warUser.getSpyCount() + 1);
        	response.operateNodeId = warUser.getOperateNodeId();
        	response.buffList = warUser.getBuffList();
        	response.openDiceCount = warUser.getOpenDiceCount();
        	response.diceBuffGids = warUser.getDiceBuffGids();
        	response.reviveCount = warUser.getReviveCount();
        	response.stormItemCount = warUser.getStormItemCount();
        	response.power = warUser.getPower();
        }
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCTKInspire.Response tkInspire(RequestContext context, RPCTKInspire.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tk act is null", user.getId());
        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        ThreeKingdomService.instance.checkJoin(user.getAllianceId(), user.getId(), conf);
        
        ThreeKingdomGrade grade = ThreeKingdomDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorTKNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        request.allianceId = user.getAllianceId();
        request.actId = act.getActId();
        request.coin = ItemService.instance.getItemCount(user.getId(), GlobalType.tkWarShopCoin.id(), 0);
        request.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        request.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());
        long warId = -1;
        List<Map> warList = ThreeKingdomDbToolManager.instance.getCurrentWarIdList(user.getAllianceId(),  act.getActId());
        for (Map war : warList) {
            long st = ((Number) war.get("st")).longValue();
            if (st > Time.startOfDay(Time.nowLong())) {
                warId = ((Number) war.get("id") ).longValue();
                break;
            }
        }
        Assertion.isTrue(warId != -1, RPCErrorType.ErrorDataError, "not found war");
        request.warId = warId;
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        RPCTKInspire.Response resp = new RPCTKInspire.Response();
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKBreak.Response tkBreak(RequestContext context, RPCTKBreak.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tk act is null", user.getId());
        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        ThreeKingdomService.instance.checkJoin(user.getAllianceId(), user.getId(), conf);
        Assertion.isTrue(user.getAllianceId() != request.targetAllianceId, RPCErrorType.ErrorDataError, "can't break own alliance");
        
        ThreeKingdomGrade grade = ThreeKingdomDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorTKNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        request.allianceId = user.getAllianceId();
        request.actId = act.getActId();
        request.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        request.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());
        ThreeKingdomInspireUser iu = ThreeKingdomService.instance.getOrCreateInspireUser(user.getId(), act.getActId());
        Assertion.isTrue(iu.getDestroyCount() > 0, RPCErrorType.ErrorDataError, "user %d destroy count not enough", user.getId());
        List<Map> warList = ThreeKingdomDbToolManager.instance.getCurrentWarIdList(user.getAllianceId(),  act.getActId());
        long warId = -1;
        for (Map war : warList) {
            long st = ((Number) war.get("st")).longValue();
            if (st > Time.startOfDay(Time.nowLong())) {
                warId = ((Number) war.get("id")).longValue();
                break;
            }
        }
        Assertion.isTrue(warId != -1, RPCErrorType.ErrorDataError, "not found war");
        request.warId = warId;
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        RPCTKBreak.Response resp = new RPCTKBreak.Response();
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKQueryInspire.Response tkQueryInspire(RequestContext context, RPCTKQueryInspire.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tk act is null", user.getId());
        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        
        long warId = -1;
        List<Map> warList = ThreeKingdomDbToolManager.instance.getCurrentWarIdList(user.getAllianceId(),  act.getActId());
        for (Map war : warList) {
            long st = ((Number) war.get("st")).longValue();
            if (st > Time.startOfDay(Time.nowLong())) {
                warId = ((Number) war.get("id") ).longValue();
                break;
            }
        }
        Assertion.isTrue(warId != -1, RPCErrorType.ErrorDataError, "not found war");
        RPCTKQueryInspire.Response resp = new RPCTKQueryInspire.Response();
        resp.alliances = ThreeKingdomService.instance.getTKInspireAlliByWarId(act.getActId(), warId, user.getAllianceId(), false);
        ThreeKingdomInspire inspire = ThreeKingdomService.instance.findInspire(act.getActId(), user.getAllianceId());
        Assertion.notNull(inspire, RPCErrorType.ErrorDataError, "alliance %d init inspire error", user.getAllianceId());
        resp.canInspire = TKGVGConfManager.getInstance().canInspire(inspire.getInspireCount());
        if (resp.canInspire) {
            resp.cost = TKGVGConfManager.getInstance().getInspireCost(inspire.getInspireCount());
        }
        ThreeKingdomInspireUser iu = ThreeKingdomService.instance.getOrCreateInspireUser(user.getId(), act.getActId());
        resp.count = iu.getCount();
        resp.destroyCount = iu.getDestroyCount();

        resp.logs = ThreeKingdomService.instance.findBreakLogs(act.getActId(), warId, user.getAllianceId());
        return resp;
        
    }
    
    @RPCMethodAnnotation
    public RPCTKTurnNode.Response tkTurnNode(RequestContext context,RPCTKTurnNode.Request request) {
    	RPCTKTurnNode.Response resp = new RPCTKTurnNode.Response();
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        request.alliId = user.getAllianceId();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorDataError, "tkTurnNode act is null userId:{}",user.getId());
        request.actId = act.getActId();
        
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        resp.innerReq = request;
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKQueryInspireRank.Response tkQueryInspireRank(RequestContext context, RPCTKQueryInspireRank.Request request) {
        UserInfo user = context.getUser();
        RPCTKQueryInspireRank.Response resp = new RPCTKQueryInspireRank.Response();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tk act is null", user.getId());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        ThreeKingdomGrade grade = ThreeKingdomDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorTKNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        
        WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
        Map<Long, Integer> inspireUsers = ThreeKingdomService.instance.getInspireUsers(act, user);
        List<ViewValleyWarInspireRank> ranks = Lists.newArrayList();
        for (Entry<Long, Integer> entrySet : inspireUsers.entrySet()) {
            long userId = entrySet.getKey();
            int total = entrySet.getValue();
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            ViewValleyWarInspireRank view = new ViewValleyWarInspireRank();
            view.userId = userId;
            view.commnRankScore = total;
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            view.name = wu.getName();
            view.icon = wu.getSystemIcon();
            view.customIcon = wu.getCustomIcon();
            view.allianceName = wa.getName();
            view.allianceShortName = wa.getShortName();
            view.iconBox = wu.getIconBox();
            ranks.add(view);
        }
        ranks.sort(new Comparator<ViewValleyWarInspireRank>() {

            @Override
            public int compare(ViewValleyWarInspireRank o1, ViewValleyWarInspireRank o2) {
                return o2.commnRankScore.compareTo(o1.commnRankScore);
            }
        });
        ViewValleyWarInspireRank selfRank = null;
        int index = 0;
        for (ViewValleyWarInspireRank rank : ranks) {
            rank.commonRankIndex = index;
            index++;
            resp.ranks.add(rank);
            if (rank.userId == user.getId()) {
                selfRank = rank;
            }
        }
        resp.selfRank = selfRank;
        return resp;
    }
    
    
    @RPCMethodAnnotation
    public RPCTKWarAttack.Response tkWarAttack(RequestContext context, RPCTKWarAttack.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "TkAct is null", user.getId());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null %d ", act.getActId());
        if (request.itemId != null) {
            TkWarItem item = ThreeKingdomService.instance.findTkWarItem(user.getId(), request.itemId);
            Assertion.isTrue(item != null && item.getCount() >= 1, RPCErrorType.ErrorDataError, "user %d itemId %d not enough", user.getId(), request.itemId);
        }

        request.actId = act.getActId();
        request.techs = BattleService.instance.getCrossMineBattleEffects(user.getId());
        ThreeKingdomWar war = ThreeKingdomDbToolManager.instance.findWar(request.warId);
        Assertion.isTrue(war != null, RPCErrorType.ErrorValleyStatusChanged, "no user %d war", user.getId());
        Assertion.isTrue(war.inFight(), RPCErrorType.ErrorValleyStatusChanged, "user %d war %d not in fight", user.getId(), war.getId());

        request.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        request.alliId = user.getAllianceId();
        request.titanBattleInfo = TitanService.instance.getTitanBattleInfo(user.getId());
        request.titanSkinInfo = TitanService.instance.getTitanSkinBattleInfo(user.getId());
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, war.getBattleServerId());

        RPCTKWarAttack.Response resp = new RPCTKWarAttack.Response();
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKWarSetTroop.Response tkWarSetTroop(RequestContext context, RPCTKWarSetTroop.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());

        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tkAct is null", user.getId());

        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        TroopService.instance.checkTroopSoldierCountLimit(user, GameUtility.convertIntListToMap(request.soldiers),false,true);
        FighterService.instance.checkFighterCount(user, GameUtility.convertIntListToMap(request.soldiers), request.fighterId);
        boolean gidAndCounLimit = ArmyService.instance.checkMineSoliders(user, GameUtility.convertIntListToMap(request.soldiers));
        Assertion.isTrue(gidAndCounLimit, RPCErrorType.ErrorTroopSoliderLimit, "userArmy not enough soldier ");
        Map<Integer, Integer> battleTech = GameUtility.convertIntListToMap(BattleService.instance.getCrossMineBattleEffects(user.getId()));
        Map<Integer, Integer> fighterTech = FighterService.instance.getFighterEffects(user.getId(), request.fighterId);
        request.techs = GameUtility.convertMapToIntList(GameUtility.add(battleTech, fighterTech));
        request.alliId = user.getAllianceId();
        request.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        request.titanBattleInfo = TitanService.instance.getTitanBattleInfo(user.getId());
        request.titanSkinInfo = TitanService.instance.getTitanSkinBattleInfo(user.getId());
        request.buffList = CityService.instance.getBuffList(user);
        request.actId = act.getActId();
        request.titanPowerList = TitanService.instance.getTitanPowrList(user.getId());
        request.fighterPower = FighterService.instance.getFighterPower(FighterService.instance.getUserFighterById(user.getId(), request.fighterId));
        request.fighterBattleInfo = FighterService.instance.getFighterSkillEffect(user.getId(), request.fighterId, FighterSkillType.active);
        request.fighterAdvanceLevel = FighterService.instance.getFighterAdvanceLevel(user.getId(), request.fighterId);
        request.fighterSkinGid = FighterService.instance.getFighterSkinGid(user.getId(), request.fighterId);
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        RPCTKWarSetTroop.Response resp = new RPCTKWarSetTroop.Response();
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKUseItem.Response tkWarUseItem(RequestContext context, RPCTKUseItem.Request request) {
        UserInfo user = context.getUser();

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        request.alliId = user.getAllianceId();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        ThreeKingdomService.instance.checkJoin(user.getAllianceId(), user.getId(), conf);

        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "tk act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        
        request.actId = act.getActId();
        TKItemConf itemConf = ConfigManager.getInstance().getTKItemConfMap().get(request.itemId);
        Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "user %d id %d itemConf is null", user.getId(), request.itemId);
        TkWarItem item = ThreeKingdomService.instance.findTkWarItem(user.getId(), request.itemId);
        Assertion.isTrue(item!=null && item.getCount() > 0, RPCErrorType.ErrorItemNotExists, "no item");
        
        UseItemFrequencyManager.checkFreq(request.alliId, request.nodeId, user.getId());
        
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        RPCTKUseItem.Response resp = new RPCTKUseItem.Response();
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKFormationHistory.Response tkFormationHistory(RequestContext context, RPCTKFormationHistory.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tkAct is null", user.getId());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        
        RPCTKFormationHistory.Response resp = new RPCTKFormationHistory.Response();
        List<ThreeKingdomFormationLog> logList = ThreeKingdomDbToolManager.instance.findFormationLog(act.getActId(), user.getAllianceId());
        for (ThreeKingdomFormationLog log : logList) {
            ViewTKFormationHistory view = new ViewTKFormationHistory();
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(log.getUserId());
            if (worldUser != null ) {
                view.nodeId = log.getNodeId();
                view.newNodeId = log.getNewNodeId();
                view.type = log.getfType();
                view.time = log.getSetTime();
                view.name = worldUser.getName();
                view.formationUserId = log.getFormationUserId();
                if (log.getIslandId1() > 0 || log.getIslandId2() > 0) {
                    view.islandId1 = log.getIslandId1();
                    view.islandId2 = log.getIslandId2();
                }
                ViewUserSimple message = new ViewUserSimple();
                message.id = worldUser.getId();
                message.icon = worldUser.getSystemIcon();
                message.customIcon = worldUser.getCustomIcon();
                message.name = worldUser.getName();
                view.opperateUser = message;
                WorldUser worldFormationUser = WorldUserManager.getInstance().getUserRead(log.getFormationUserId());
                if(worldFormationUser != null) {
                    view.formationUserName = worldFormationUser.getName();
                }
                WorldUser worldUser1 = WorldUserManager.getInstance().getUserRead(log.getUserId1());
                WorldUser worldUser2 = WorldUserManager.getInstance().getUserRead(log.getUserId2());
                if(worldUser1 != null && worldUser2 != null) {
                    view.memberName1 = worldUser1.getName();
                    view.memberName2 = worldUser2.getName();
                }
                if (log.getItemId() != 0) {
                    view.itemBuffs = new ArrayList<Integer>();
                    view.itemBuffs.add(log.getItemId());
                    view.itemBuffs.add(log.getItemLevel());
                }
                resp.list.add(view);
            }
        }
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKItemRetreat.Response tkItemRetreat(RequestContext context, RPCTKItemRetreat.Request request) {
        UserInfo user = context.getUser();

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        request.alliId = user.getAllianceId();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tkAct is null", user.getId());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        
        request.actId = act.getActId();
        TKItemConf itemConf = ConfigManager.getInstance().getTKItemConfMap().get(request.itemId);
        Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "user %d id %d itemConf is null", user.getId(), request.itemId);
        
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        
        RPCTKItemRetreat.Response response = new RPCTKItemRetreat.Response();
        response.dropResp = true;
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCTKSpy.Response tkSpy(RequestContext context, RPCTKSpy.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tkAct is null", user.getId());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        ThreeKingdomWar war = ThreeKingdomDbToolManager.instance.findWar(request.warId);
        Assertion.isTrue(war != null, RPCErrorType.ErrorValleyStatusChanged, "no user %d war", user.getId());
        Assertion.isTrue(war.inFight(), RPCErrorType.ErrorValleyStatusChanged, "user %d war %d not in fight", user.getId(), war.getId());
        RPCTKSpy.Response resp = new RPCTKSpy.Response();
        request.actId = act.getActId();
        request.count = conf.getSpyCount();
        ItemInfo itemInfo = ItemService.instance.getItem(user.getId(), GlobalType.tkWarShopCoin.id(), 0);
        request.coinCount = itemInfo != null ? itemInfo.getCount() : 0;
        request.atkAlliId = user.getAllianceId();
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, war.getBattleServerId());
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public void getBattleReport(RequestContext context, RPCTKGetBattleReport.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(request.id != BattleReport.NO_REPORT, RPCErrorType.ErrorQuickFightNoBattleReport, "battle report %d is quick fight", request.id);
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
    }
    
    @RPCMethodAnnotation
    public RPCTKBattleHistory.Response tkWarBattleHistory(RequestContext context, RPCTKBattleHistory.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "TkAct is null", user.getId());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        RPCTKBattleHistory.Response resp = new RPCTKBattleHistory.Response();
        long allianceId = user.getAllianceId();
        List<ThreeKingdomBattleLog> logList = ThreeKingdomDbToolManager.instance.findThreeKingdomBattleLog(request.warId);
        for (ThreeKingdomBattleLog log : logList) {
        	if(log.getAttackAllianceId() != allianceId && log.getDefendAllianceId() != allianceId)
        		continue;
            ViewTKBattleHistory view = new ViewTKBattleHistory();
            view.battleTime = log.getBattleTime();
            view.killCount = log.getLostCount() ;
            view.defkillCount = log.getKillCount();
            view.nodeId = log.getNodeId();
            view.attAlliShortName = log.getAttAlliShortName();
            view.attUserName = log.getAttUserName();
            view.attServerId = log.getAttServerId();
            view.defAlliShortName = log.getDefAlliShortName();
            view.defUserName = log.getDefUserName();
            view.defServerId = log.getDefServserId();
            view.defendAllianceId = log.getDefendAllianceId();
            view.atkAllianceId = log.getAttackAllianceId();
            view.isAttackerWin = log.getIsAttackerWin();
            if (log.getItemId() != 0) {
                view.itemBuffs = new ArrayList<Integer>();
                view.itemBuffs.add(log.getItemId());
            }
            
            view.attackerLostPower = log.getAttackerLostPower();
            view.defenderLostPower = log.getDefenderLostPower();
            view.attackerOldPower = log.getAttackerOldPower();
            view.attackerSystemIcon = log.getAttackerSystemIcon();
            view.attackerCustomIcon = log.getAttackerCustomIcon();
            view.defenderSystemIcon = log.getDefenderSystemIcon();
            view.defenderCustomIcon = log.getDefenderCustomIcon();
            view.attUserId = log.getAttUserId();
            view.defUserId = log.getDefUserId();
            view.attkIconBox = log.getAttkIconBox();
            view.defIconBox = log.getDefIconBox();
            view.winCount = log.getWinCount();
            if(log.getAttackerDie() == 1) {
            	view.attackerDie = true;
            }
            
            MailBasic mailBasic = log.fromData();
            if (mailBasic != null) {
                ViewMail vm = mailBasic.toViewMailShare(user.getId());
                if (vm != null) {
                	view.vm = vm;
                }
            }
            resp.list.add(view);
        }
        return resp;

    }
    
    @RPCMethodAnnotation
    public RPCTKOpenLuckyDice.Response tkOpenLuckyDice(RequestContext context,RPCTKOpenLuckyDice.Request request) {
    	RPCTKOpenLuckyDice.Response resp = new RPCTKOpenLuckyDice.Response();
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        request.alliId = user.getAllianceId();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorDataError, "tkOpenLuckyDice act is null userId:{}",user.getId());
        request.actId = act.getActId();
        
        TKDiceConf diceConf = ConfigManager.getInstance().getTkDiceConfMap().get(request.diceGid);
        ItemInfo item = ItemService.instance.getItem(user.getId(), GlobalType.tkWarShopCoin.id(), 0);
        Assertion.isTrue(item!=null && item.getCount() >= diceConf.getCost(), RPCErrorType.ErrorItemNotExists, "no item");
        
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        resp.innerReq = request;
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKRefreshLuckyDice.Response tkRefreshLuckyDice(RequestContext context,RPCTKRefreshLuckyDice.Request request) {
    	RPCTKRefreshLuckyDice.Response resp = new RPCTKRefreshLuckyDice.Response();
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        request.alliId = user.getAllianceId();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorDataError, "tkRefreshLuckyDice act is null userId:{}",user.getId());
        request.actId = act.getActId();
        
        TKDiceConf diceConf = ConfigManager.getInstance().getTkDiceConfMap().get(request.diceGid);
        ItemInfo item = ItemService.instance.getItem(user.getId(), GlobalType.tkWarShopCoin.id(), 0);
        Assertion.isTrue(item!=null && item.getCount() >= diceConf.getFresh(), RPCErrorType.ErrorItemNotExists, "no item");
        
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        resp.innerReq = request;
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKSelectDiceBuff.Response tkSelectDiceBuff(RequestContext context,RPCTKSelectDiceBuff.Request request) {
    	RPCTKSelectDiceBuff.Response resp = new RPCTKSelectDiceBuff.Response();
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        request.alliId = user.getAllianceId();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorDataError, "tkSelectDiceBuff act is null userId:{}",user.getId());
        request.actId = act.getActId();
        
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        resp.innerReq = request;
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKRevive.Response tkRevive(RequestContext context,RPCTKRevive.Request request) {
    	RPCTKRevive.Response resp = new RPCTKRevive.Response();
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        request.alliId = user.getAllianceId();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorDataError, "tkRevive act is null userId:{}",user.getId());
        request.actId = act.getActId();
        
        TKItemConf itemConf = ConfigManager.getInstance().getTKItemConfMap().get(GlobalType.tkReviveItem.id());
        Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "user %d id %d itemConf is null", user.getId(), GlobalType.tkReviveItem.id());
        TkWarItem item = ThreeKingdomService.instance.findTkWarItem(user.getId(), GlobalType.tkReviveItem.id());
        Assertion.isTrue(item!=null && item.getCount() > 0, RPCErrorType.ErrorItemNotExists, "no item");
        
        ThreeKingdomRouter.routeToMinSvr(user.getId(), request, null);
        resp.innerReq = request;
        resp.dropResp = true;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKBaseDestroyLog.Response tkBaseDestroyLog(RequestContext context, RPCTKBaseDestroyLog.Request request) {
        UserInfo user = context.getUser();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "TkAct is null", user.getId());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        RPCTKBaseDestroyLog.Response resp = new RPCTKBaseDestroyLog.Response();
        resp.userContinuousKillLogs = ThreeKingdomDbToolManager.instance.findUserContinuousKillLog(request.warId);
        List<ThreeKingdomBaseDestroyLog> logList = ThreeKingdomDbToolManager.instance.findThreeKingdomBaseDestroyLog(request.warId);
        for (ThreeKingdomBaseDestroyLog log : logList) {
        	ViewTKBaseDestroyLog view = new ViewTKBaseDestroyLog();
            view.battleTime = log.getBattleTime();
            view.attAlliName = log.getAttAlliName();
            view.attServerId = log.getAttServerId();
            view.defAlliName = log.getDefAlliName();
            view.defServerId = log.getDefServserId();
            view.score = log.getScore();
            view.type = log.getType();
            view.score2 = log.getScore2();
            view.score3 = log.getScore3();
            view.mvpUserName = log.getMVPUserName();
            resp.list.add(view);
        }
        return resp;

    }
    
    @RPCMethodAnnotation
    public RPCTKMyFieldInfo.Response tkMyFieldInfo(RequestContext context, RPCTKMyFieldInfo.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d has no alliance", user.getId());
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "tk act is null", user.getId());
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        List<ViewTKAllianceField> list = ThreeKingdomService.instance.getTKMyFieldInfo(user.getAllianceId(), request.warId);
        RPCTKMyFieldInfo.Response response = new RPCTKMyFieldInfo.Response();
        response.myFields = list;
        return response;
    }
}
