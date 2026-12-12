package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.FighterSkillType;
import com.camelgames.doomsdayserver.GameEnums.OperateValleyWarLogType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.ValleyActAlliGrade;
import com.camelgames.doomsdayserver.GameEnums.ValleyActStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.ValleyWarItem;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf.ValleyWarDonate;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf.ValleyWarDonateReward;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf.ValleyWarScore;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.valleywar.GVGConfManager;
import com.camelgames.doomsdayserver.configs.valleywar.GvgInspireConf;
import com.camelgames.doomsdayserver.configs.valleywar.GvgItemConf;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyAlliTroopInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyAllianceNodeMove;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyGetBattleReport;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyItemRetreat;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarAttack;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarBattleHistory;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarBuyItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarBuyItemShop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarComposeItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarDonate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarDonateReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarFieldInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarFormationHistory;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarFormationInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarInspire;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarNodeInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarNodeMove;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarNodeRetreat;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarQueryDonate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarQueryInspire;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarQueryInspireRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarQueryItemShop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarQueryPhaseScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarQueryRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarQueryReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarQueryUserKill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarQueryUserRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarRefreshItemShop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarRewardPhaseScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarSetFormation;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarSetTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarSpy;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewValleyUserKill;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.valleywar.UseItemFrequencyManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDbToolManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarRouter;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAlliInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAllianceNode;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyBattleLog;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyFormation;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyGrade;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyUserInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWar;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarFormationLog;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarInspire;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarNode;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarSpyInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUser;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarDonateUser;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarShop;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarUserScore;
import com.camelgames.doomsdayserver.valleywar.view.ViewFormation;
import com.camelgames.doomsdayserver.valleywar.view.ViewInspireEffect;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyBattleHistory;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyNodeUserInfo;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarDonateItem;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarDonateTask;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarField;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarFormationHistory;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarInspireRank;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarItem;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarSpy;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarUserScoreTask;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@RPCAnnotation
public class ValleyWarHandler {
    @RPCMethodAnnotation
    public RPCValleyWarInfo.Response valleyWarInfo(RequestContext context, RPCValleyWarInfo.Request request) {
        UserInfo user = context.getUser();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        RPCValleyWarInfo.Response resp = new RPCValleyWarInfo.Response();
        ValleyActStatus status = act.getActStatus();
        resp.valleyWarStatus = status.id();
        resp.stageTimeLeft = act.getActStatusEndTimes();
        resp.timeLeft = act.getEndTime();
        ValleyGrade grade = ValleyWarDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        long now = Time.nowLong();
        if (grade == null) {
            resp.groupId = -1;
        } else {
           resp.groupId = grade.getGroupId() + 1;
        }
        if (grade != null) {
            resp.joinPre = act.getActStatus().id() >= ValleyActStatus.GROUP1.id() ? true : false;
            if (act.inGroupStage(now)) {
                resp.joinWar = true;
            } else if (act.inFinalStage(now)) {
                if (act.getActStatus().id() == ValleyActStatus.TOP32PREPARE.id() || act.getActStatus().id() == ValleyActStatus.TOP32.id()) {
                    resp.joinWar = grade.getGrade() == ValleyActAlliGrade.Top32.id();
                } else {
                    resp.joinWar = grade.getGrade() == act.getActStatus().id() - ValleyActStatus.TOP32PREPARE.id() + 1;
                }
            } else {
                resp.joinWar = false;
            }
        } else {
            resp.joinPre = false;
            resp.joinWar = false;
        }
        List<ViewAlliance> rankList = ValleyWarService.instance.getRankList(act, resp.groupId - 1, conf.getServerMap().get(ConstantConfig.server_id), false);
        for (ViewAlliance view : rankList) {
            if (view.id == user.getAllianceId()) {
                resp.alliRank = view.commonRankIndex;
                resp.alliScore = view.commnRankScore.intValue();
            }
        }
        List<ValleyFormation> formations = ValleyWarDbToolManager.instance.findFormations(user.getAllianceId(), act.getActId());
        ValleyWarInspire inspire = ValleyWarDbToolManager.instance.findValleyWarInspire( act.getActId(), user.getAllianceId());
        for (ValleyFormation formation : formations) {
            if (formation.getUserId() == user.getId()) {
                resp.formation = formation.toView();
                if (formation.getItemId() != 0) {
                    resp.formation.buffList = new ArrayList<Integer>();
                    resp.formation.buffList.add(formation.getItemId());
                }

            }
            if (formation.getUserId() != 0) {
                ValleyUserInfo wUser = ValleyWarDbToolManager.instance.findUser(formation.getUserId());
                if (wUser != null) {
                    ViewValleyNodeUserInfo info = new ViewValleyNodeUserInfo();
                    info.userId = formation.getUserId();
                    info.nodeId = formation.getNodeId();
                    info.name = wUser.getName();
                    // info.power = wUser.getPower();
                    info.power = formation.getPower();
                    info.soldiers = GameUtility.convertMapToIntList(formation.getSoldiers());
                    info.icon = wUser.getSystemIcon();
                    info.customIcon = wUser.getCustomIcon();
                    info.buffList = formation.getBuffList();
                    info.titanSkinInfo = formation.getTitanSkinInfo();
                    if (formation.getItemId() != 0) {
                        info.itemBuffs = new ArrayList<Integer>();
                        info.itemBuffs.add(formation.getItemId());
                        info.itemUseUser = formation.getUseUser();
                    }
                    if(inspire != null) {
                    	info.inspire = inspire.getInProgressLevel();
                    }
                    info.techs = formation.getTechs();
                    
                    resp.nodeInfo.add(info);
                }
            }
        }
        
        List<ValleyAllianceNode> allianceNodes = ValleyWarDbToolManager.instance.findAllianceNodes(user.getAllianceId(), act.getActId());
        if(allianceNodes != null && allianceNodes.size() > 0) {
        	for(ValleyAllianceNode node : allianceNodes) {
        		resp.allianceNodes.add(node.toView());
        	}
        }

        resp.constantList.add(conf.getTopN());
        resp.constantList.add(conf.getPreTopN());
        resp.constantList.add(conf.getCityLevel());
        resp.constantList.add(conf.getJoinAlliance());
        resp.constantList.add(conf.getGroupSize());
        resp.constantList.add(conf.getAlliSize());
        resp.constantList.add(conf.getSpyNeed());
        resp.constantList.add(act.getGroupStageDays().size() - 1);
        resp.constantList.add(conf.getPeopleMax());

        if (act.getActStatus().id() >= ValleyActStatus.GROUP1.id()) {
            List<ViewValleyWarField> FieldList = ValleyWarService.instance.getValleyWarBattleInfo(user);
            for (ViewValleyWarField field : FieldList) {
                if (field.startTime / Time.Second >= Time.startOfDay(Time.nowLong()) / Time.Second) {
                    resp.vf = field;
                    resp.joinWar = true;
                    break;
                }
            }
        }

        resp.matchingMap = ValleyWarService.instance.viewValleyWarMatchingMapTop(user);
        if (grade != null) {
            ValleyWarService.instance.updateAlliUserData(user);
        }
        if (status.id() == ValleyActStatus.PREVIEW.id() && user.getAllianceId() != AllianceInfo.NO_ALLIANCE) {
            RankUnit unit = RankingManager.instance.get(RankInfoType.AlliancePower).findById(user.getAllianceId());
            resp.alliRank = unit == null ? -1 : unit.getIndex() + 1;
        }
        resp.soldiers = GameUtility.convertMapToIntList(ArmyService.instance.getMineWarSolider(user));
//        resp.itemLeftCount = GameUtility.convertMapToIntList(ValleyWarService.instance.getItemLeftCount(user.getId(), 0));
        
        resp.isSettle = act.isSettle();
        resp.donateRewardCount = ValleyWarService.instance.getDonateRewardCount(user.getId(), act.getActId());
        if (status.id() > ValleyActStatus.PREVIEW.id() && status.id() < ValleyActStatus.RESULT.id()) {
            resp.scoreTicker = ValleyWarDataManager.instance.getScoreRank(act.getActId());
        }
        if (act.inFight()) {
            resp.killTicker = ValleyWarDataManager.instance.getKillRank(act.getActId(), act.getActStatus().id());
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCValleyWarSetFormation.Response valleyWarSetFormation(RequestContext context, RPCValleyWarSetFormation.Request request) {
        UserInfo user = context.getUser();

        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());

        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        TroopService.instance.checkTroopSoldierCountLimit(user, GameUtility.convertIntListToMap(request.soldiers), false, true);
        FighterService.instance.checkFighterCount(user, GameUtility.convertIntListToMap(request.soldiers), request.fighterId);
        boolean gidAndCounLimit = ArmyService.instance.checkMineSoliders(user, GameUtility.convertIntListToMap(request.soldiers));
        if(request.setNode == false) {
        	Assertion.isTrue(gidAndCounLimit, RPCErrorType.ErrorTroopSoliderLimit, "userArmy not enough soldier ");
        }
        ValleyWarService.instance.checkJoin(user.getAllianceId(), user.getId(), conf);
        ValleyWarService.instance.checkPrepareTime(act);
        request.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        request.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());
        request.actId = act.getActId();
        request.alliId = user.getAllianceId();
        if (request.setNode == false) {
            request.fighterPower = FighterService.instance.getFighterPower(FighterService.instance.getUserFighterById(user.getId(), request.fighterId));
            request.fighterBattleInfo = FighterService.instance.getFighterSkillEffect(user.getId(), request.fighterId, FighterSkillType.active);
            request.fighterAdvanceLevel = FighterService.instance.getFighterAdvanceLevel(user.getId(), request.fighterId);
            request.fighterSkinGid = FighterService.instance.getFighterSkinGid(user.getId(), request.fighterId);
            Map<Integer, Integer> battleTech = GameUtility.convertIntListToMap(BattleService.instance.getCrossMineBattleEffects(user.getId()));
            Map<Integer, Integer> fighterTech = FighterService.instance.getFighterEffects(user.getId(), request.fighterId);
            request.techs = GameUtility.convertMapToIntList(GameUtility.add(battleTech, fighterTech));
            request.buffList = CityService.instance.getBuffList(user);
            request.titanBattleInfo = TitanService.instance.getTitanBattleInfo(user.getId());
            request.titanSkinInfo = TitanService.instance.getTitanSkinBattleInfo(user.getId());
            request.titanPowerList = TitanService.instance.getTitanPowrList(user.getId());
        }
        ValleyWarRouter.routeToMinSvr(user.getId(), request, null);

        RPCValleyWarSetFormation.Response resp = new RPCValleyWarSetFormation.Response();
        resp.dropResp = true;
        return resp;

    }

    @RPCMethodAnnotation(auth = false)
    public RPCValleyWarAttack.Response valleyWarAttack(RequestContext context, RPCValleyWarAttack.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        if (request.itemId != null) {
            ValleyWarItem item = ValleyWarService.instance.findValleyWarItem(user.getId(), request.itemId);
            Assertion.isTrue(item != null && item.getCount() >= 1, RPCErrorType.ErrorDataError, "user %d itemId %d not enough", user.getId(), request.itemId);
        }

        ValleyWarService.instance.checkPrepareTime(act);
        request.actId = act.getActId();
        request.techs = BattleService.instance.getCrossMineBattleEffects(user.getId());
        ValleyWar war = ValleyWarDbToolManager.instance.findWar(request.warId);
        Assertion.isTrue(war != null, RPCErrorType.ErrorValleyStatusChanged, "no user %d valley war", user.getId());
        Assertion.isTrue(war.inFight(), RPCErrorType.ErrorValleyStatusChanged, "user %d valley war %d not in fight", user.getId(), war.getId());
        List<ValleyWar> warList = ValleyWarDbToolManager.instance.getCurrentWarList(user.getAllianceId(), act.getActId());
        Assertion.isTrue(ValleyWarService.instance.checkAttack(user, war.getId(), warList), RPCErrorType.ErrorDataError, "user %d war %d no defence", user.getId(), war.getId());

        request.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        request.alliId = user.getAllianceId();
        request.titanBattleInfo = TitanService.instance.getTitanBattleInfo(user.getId());
        request.titanSkinInfo = TitanService.instance.getTitanSkinBattleInfo(user.getId());
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
        long chiefId = worldAlliance.getChiefId();
        MapNodeManager.getInstance().lockUser(chiefId);
        ValleyWarRouter.routeToMinSvr(user.getId(), request, war.getBattleServerId());

        RPCValleyWarAttack.Response resp = new RPCValleyWarAttack.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCValleyWarQueryReward.Response valleyWarQueryReward(RequestContext context, RPCValleyWarQueryReward.Request request) {
        UserInfo user = context.getUser();

        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());

        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        RPCValleyWarQueryReward.Response resp = new RPCValleyWarQueryReward.Response();
        resp.perRankRewarList = conf.getPerRankRewars();
        resp.alliRankRewarList = conf.getAlliRankRewars();
        resp.finalsRankRewarList = conf.getFinalsReward();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCValleyWarQueryRank.Response valleyWarQueryRank(RequestContext context, RPCValleyWarQueryRank.Request request) {
        UserInfo user = context.getUser();

        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());

        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        RPCValleyWarQueryRank.Response resp = new RPCValleyWarQueryRank.Response();
        List<ViewAlliance> rankList = ValleyWarService.instance.getRankList(act, request.index - 1, conf.getServerMap().get(ConstantConfig.server_id), false);
        resp.ranks = rankList;
        resp.ranksTop4 = ValleyWarService.instance.viewValleyTopFourRank(user);
        return resp;

    }
    
    @RPCMethodAnnotation
    public RPCValleyWarQueryUserRank.Response valleyWarQueryUserRank(RequestContext context, RPCValleyWarQueryUserRank.Request request) {
        UserInfo user = context.getUser();

        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());

        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        request.actId = act.getActId();
        request.rankMax = conf.getPersonalRankMax();
        ValleyWarRouter.routeToMinSvr(user.getId(), request, null);
        RPCValleyWarQueryUserRank.Response resp = new RPCValleyWarQueryUserRank.Response();
        resp.dropResp = true;
//        List<ViewUserSimple> rankList = ValleyWarService.instance.getUserRankList(act);
//        List<ViewAlliance> rankList = ValleyWarService.instance.getRankList(act, request.index - 1, conf.getServerMap().get(ConstantConfig.server_id), false);
//        resp.ranks = rankList;
//        resp.ranksTop4 = ValleyWarService.instance.viewValleyTopFourRank(user);
        return resp;

    }

    @RPCMethodAnnotation
    public RPCValleyWarSpy.Response valleyWarSpy(RequestContext context, RPCValleyWarSpy.Request request) {
        UserInfo user = context.getUser();

        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());

        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        ValleyWarService.instance.checkPrepareTime(act);
        ValleyWar war = ValleyWarDbToolManager.instance.findWar(request.warId);
        List<ValleyWar> warList = ValleyWarDbToolManager.instance.getCurrentWarList(user.getAllianceId(), act.getActId());
        Assertion.isTrue(ValleyWarService.instance.checkAttack(user, war.getId(), warList), RPCErrorType.ErrorDataError, "user %d war %d no defence", user.getId(), war.getId());
        request.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        request.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());
        
        RPCValleyWarSpy.Response resp = new RPCValleyWarSpy.Response();

        request.count = conf.getSpyCount();
        ItemInfo itemInfo = ItemService.instance.getItem(user.getId(), GlobalType.ValleyWarShopCoin.id(), 0);
        
        Assertion.isTrue(itemInfo != null && itemInfo.getCount() >= conf.getSpyNeed(), RPCErrorType.ErrorNoMoreSource, "user %d spy item not enough", user.getId());
        
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
        long chiefId = worldAlliance.getChiefId();
        MapNodeManager.getInstance().lockUser(chiefId);
        ValleyWarRouter.routeToMinSvr(user.getId(), request, war.getBattleServerId());
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCValleyWarNodeInfo.Response valleyWarNodeInfo(RequestContext context, RPCValleyWarNodeInfo.Request request) {
        UserInfo user = context.getUser();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
        List<ValleyWarSpyInfo> spyList = ValleyWarDbToolManager.instance.findValleySpyInfo(request.warId, request.nodeId);
        ValleyWar war = ValleyWarDbToolManager.instance.findWar(request.warId);
        Assertion.isTrue(war.getStartTime() <= Time.nowLong() && war.getEndTime() >= Time.nowLong(), RPCErrorType.valleyMsgError, "valleyMsgError  user:{} start:{} end:{}", user.getId(), war
                .getStartTime(), war.getEndTime());
        ValleyWarNode node = ValleyWarDbToolManager.instance.findValleyWarNode(request.warId, request.nodeId);
        Assertion.notNull(node, RPCErrorType.ErrorDataError, "node is null", user.getId());
        ValleyUserInfo userInfo = ValleyWarDbToolManager.instance.findUser(node.getUserId());
        ValleyAlliInfo alliInfo = ValleyWarDbToolManager.instance.findAlli(node.getAlliId());
        List<ViewValleyWarSpy> list = ValleyWarService.instance.viewSpyActive(spyList, conf.getSpyCount(), userInfo, alliInfo);
        RPCValleyWarNodeInfo.Response resp = new RPCValleyWarNodeInfo.Response();
        resp.list = list;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCValleyWarNodeRetreat.Response valleyWarNodeRetreat(RequestContext context, RPCValleyWarNodeRetreat.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d has no alliance", user.getId());

        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());

        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());

        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        ValleyWarService.instance.checkPrepareTime(act);
        request.actId = conf.getId();
        request.alliId = user.getAllianceId();
        request.chief = AllianceService.instance.isAllianceLeader(user.getId());
        ValleyWarRouter.routeToMinSvr(user.getId(), request, null);
        RPCValleyWarNodeRetreat.Response resp = new RPCValleyWarNodeRetreat.Response();
        resp.dropResp = true;
        return resp;

    }

    @RPCMethodAnnotation
    public RPCValleyWarFormationInfo.Response valleyWarBattleInfo(RequestContext context, RPCValleyWarFormationInfo.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d has no alliance", user.getId());

        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        RPCValleyWarFormationInfo.Response resp = new RPCValleyWarFormationInfo.Response();
        if(act.isSettle()) {
        	List<ViewValleyWarField> FieldList = ValleyWarService.instance.getValleyWarBattleInfo(user);
            for (ViewValleyWarField field : FieldList) {
                if (field.startTime / Time.Second >= Time.startOfDay(Time.nowLong()) / Time.Second) {
                    resp.vf.add(field);
                } else {
                    resp.historyVf.add(field);
                }
            }
        }
        return resp;

    }

    @RPCMethodAnnotation
    public RPCValleyWarFieldInfo.Response valleyWarFieldInfo(RequestContext context, RPCValleyWarFieldInfo.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d has no alliance", user.getId());
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        List<ViewFormation> list = ValleyWarService.instance.getValleyWarFieldInfo(user.getAllianceId(), request.warId);
        ValleyWarUser warUser = ValleyWarDbToolManager.instance.findValleyWarUser(user.getId(), request.warId);
        RPCValleyWarFieldInfo.Response resp = new RPCValleyWarFieldInfo.Response();
        resp.list = list;
        resp.spyTotalTimes = conf.getSpyCount();
        resp.itemLeftCount = GameUtility.convertMapToIntList(ValleyWarService.instance.getItemLeftCount(user.getId(), request.warId));
        ValleyWar war = ValleyWarDbToolManager.instance.findWar(request.warId);
        if (war != null) {
            resp.memberNumeber = war.getAtkMemberCount();
        }
        if (warUser != null) {
            resp.allSoldiers = GameUtility.convertMapToIntList(warUser.getOldSoliders());
            resp.curSoldiers = GameUtility.convertMapToIntList(warUser.getNewSoliders());
            resp.killSoldiers = GameUtility.convertMapToIntList(warUser.getKillSoliders());
            resp.spyCount = warUser.getSpyCount();
            resp.attNodeId = warUser.getAttNodeId();
            resp.buffList = warUser.getBuffList();
            resp.power = warUser.getPower();
        }
        ValleyWarInspire inspire = ValleyWarDbToolManager.instance.findValleyWarInspire(act.getActId(), user.getAllianceId());
        if (inspire != null) {
            resp.inspire = inspire.getActiveLevel();
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCValleyWarSetTroop.Response valleyWarSetTroop(RequestContext context, RPCValleyWarSetTroop.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());

        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());

        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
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
        request.titanPowerList = TitanService.instance.getTitanPowrList(user.getId());
        request.fighterPower = FighterService.instance.getFighterPower(FighterService.instance.getUserFighterById(user.getId(), request.fighterId));
        request.fighterBattleInfo = FighterService.instance.getFighterSkillEffect(user.getId(), request.fighterId, FighterSkillType.active);
        request.fighterAdvanceLevel = FighterService.instance.getFighterAdvanceLevel(user.getId(), request.fighterId);
        request.fighterSkinGid = FighterService.instance.getFighterSkinGid(user.getId(), request.fighterId);
        ValleyWarRouter.routeToMinSvr(user.getId(), request, null);
        RPCValleyWarSetTroop.Response resp = new RPCValleyWarSetTroop.Response();
        resp.dropResp = true;
        return resp;

    }

    @RPCMethodAnnotation
    public RPCValleyWarNodeMove.Response valleyWarNodeMove(RequestContext context, RPCValleyWarNodeMove.Request request) {
        UserInfo user = context.getUser();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());

        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        Assertion.isTrue(request.newNodeId > 0, RPCErrorType.ErrorDataError, "nodeId error :{}",request.newNodeId);
        ValleyWarService.instance.checkPrepareTime(act);
        request.actId = act.getActId();
        request.chief = AllianceService.instance.isAllianceLeader(user.getId());
        request.alliId = user.getAllianceId();
        ValleyWarRouter.routeToMinSvr(user.getId(), request, null);
        RPCValleyWarNodeMove.Response resp = new RPCValleyWarNodeMove.Response();
        resp.dropResp = true;
        return resp;

    }

    @RPCMethodAnnotation
    public RPCValleyWarBattleHistory.Response valleyWarBattleHistory(RequestContext context, RPCValleyWarBattleHistory.Request request) {
        UserInfo user = context.getUser();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        RPCValleyWarBattleHistory.Response resp = new RPCValleyWarBattleHistory.Response();

        List<ValleyBattleLog> logList = ValleyWarDbToolManager.instance.findValleyBattleLog(request.warId);
        for (ValleyBattleLog log : logList) {
            ViewValleyBattleHistory view = new ViewValleyBattleHistory();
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
            view.isAttackerWin = log.getIsAttackerWin();
            if (log.getItemId() != 0) {
                view.itemBuffs = new ArrayList<Integer>();
                view.itemBuffs.add(log.getItemId());
                view.itemBuffs.add(log.getItemLevel());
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
    public RPCValleyWarFormationHistory.Response valleyWarFormationHistory(RequestContext context, RPCValleyWarFormationHistory.Request request) {
        UserInfo user = context.getUser();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());

        RPCValleyWarFormationHistory.Response resp = new RPCValleyWarFormationHistory.Response();

        List<ValleyWarFormationLog> logList = ValleyWarDbToolManager.instance.findValleyWarFormationLog(act.getActId(), user.getAllianceId());
        for (ValleyWarFormationLog log : logList) {
            ViewValleyWarFormationHistory view = new ViewValleyWarFormationHistory();
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(log.getUserId());
            if (worldUser != null) {
                view.nodeId = log.getNodeId();
                view.newNodeId = log.getNewNodeId();
                view.type = log.getfType();
                view.time = log.getSetTime();
                view.name = worldUser.getName();
                view.formationUserId = log.getFormationUserId();
                if(log.getNodeScore1() > 0 && log.getNodeScore2() > 0) {
                	view.nodeScore1 = log.getNodeScore1();
                	view.nodeScore2 = log.getNodeScore2();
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

    @RPCMethodAnnotation(auth = false)
    public void valleyWarUseItem(RequestContext context, RPCValleyUseItem.Request request) {
        UserInfo user = context.getUser();

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        request.alliId = user.getAllianceId();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        ValleyWarService.instance.checkJoin(user.getAllianceId(), user.getId(), conf);

        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        
        request.actId = act.getActId();
        GvgItemConf itemConf = ConfigManager.getInstance().getGvgItemConfMap().get(request.itemId);
        Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "user %d id %d itemConf is null", user.getId(), request.itemId);
        ValleyWarItem item = ValleyWarService.instance.findValleyWarItem(user.getId(), request.itemId);
        Assertion.isTrue(item!=null && item.getCount() > 0, RPCErrorType.ErrorItemNotExists, "no item");
//        if (request.itemId == GlobalType.circuitous.id() && request.warId != null) {
//            ValleyWarService.instance.loadValleyItemUseLog(user.getId(), request.warId, request.nodeId, request.itemId, request.level);
//        } else {
//            UseItemFrequencyManager.checkFreq(request.alliId, request.nodeId, user.getId());
//            ValleyFormation fa = ValleyWarDbToolManager.instance.findFormation(user.getAllianceId(), act.getActId(), request.nodeId);
//            Assertion.notNull(fa, RPCErrorType.ErrorDataError, "node have not creat : %d %d %d", user.getAllianceId(), act.getActId(), request.nodeId);
//
//            ValleyWarService.instance.loadValleyItemUseLog(user.getId(), 0, request.nodeId, request.itemId, request.level);
//        }
        
        UseItemFrequencyManager.checkFreq(request.alliId, request.nodeId, user.getId());
        ValleyFormation fa = ValleyWarDbToolManager.instance.findFormation(user.getAllianceId(), act.getActId(), request.nodeId);
        Assertion.notNull(fa, RPCErrorType.ErrorDataError, "node have not creat : %d %d %d", user.getAllianceId(), act.getActId(), request.nodeId);

        ValleyWarService.instance.loadValleyItemUseLog(user.getId(), 0, request.nodeId, request.itemId);
        
        ValleyWarRouter.routeToMinSvr(user.getId(), request, null);
    }
    
    @RPCMethodAnnotation(auth = false)
    public void valleyItemRetreat(RequestContext context, RPCValleyItemRetreat.Request request) {
        UserInfo user = context.getUser();

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        request.alliId = user.getAllianceId();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");

        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        
        request.actId = act.getActId();
        GvgItemConf itemConf = ConfigManager.getInstance().getGvgItemConfMap().get(request.itemId);
        Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "user %d id %d itemConf is null", user.getId(), request.itemId);
        
        UseItemFrequencyManager.checkFreq(request.alliId, request.nodeId, user.getId());
        ValleyFormation fa = ValleyWarDbToolManager.instance.findFormation(user.getAllianceId(), act.getActId(), request.nodeId);
        Assertion.notNull(fa, RPCErrorType.ErrorDataError, "node have not creat : %d %d %d", user.getAllianceId(), act.getActId(), request.nodeId);

        
        ValleyWarService.instance.loadValleyItemUseLog(user.getId(), 0, request.nodeId, request.itemId);
        
        ValleyWarRouter.routeToMinSvr(user.getId(), request, null);
    }

    @RPCMethodAnnotation(auth = false)
    public void getBattleReport(RequestContext context, RPCValleyGetBattleReport.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(request.id != BattleReport.NO_REPORT, RPCErrorType.ErrorQuickFightNoBattleReport, "battle report %d is quick fight", request.id);
        ValleyWarRouter.routeToMinSvr(user.getId(), request, null);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCValleyAlliTroopInfo.Response getBattleReport(RequestContext context, RPCValleyAlliTroopInfo.Request request) {
        RPCValleyAlliTroopInfo.Response res = new RPCValleyAlliTroopInfo.Response();

        res.list = ValleyWarService.instance.viewAlliTroopInfoList(request.warId);
        return res;
    }
    
    @RPCMethodAnnotation
    public RPCValleyWarQueryItemShop.Response queryItemShop(RequestContext context, RPCValleyWarQueryItemShop.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        RPCValleyWarQueryItemShop.Response resp = new RPCValleyWarQueryItemShop.Response();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ValleyGrade grade = ValleyWarDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorValleyWarNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        ValleyWarShop shop = ValleyWarService.instance.findValleyWarShop(user.getId());
        if (shop.needRefresh()) {
            shop.setRefreshCount(0);
            shop.refresh();
            ValleyWarService.instance.updateLocalDBEntry(shop);
        }
        for (int i = 0; i < shop.getItems().size(); i++) {
            int gid = shop.getItems().get(i);
            int discount = shop.getDiscount().get(i);
            int count = shop.getCount().get(i);
            GvgItemConf conf = ConfigManager.getInstance().getGvgItemConfMap().get(gid);
            ViewValleyWarItem view = new ViewValleyWarItem();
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
    public RPCValleyWarRefreshItemShop.Response refreshItemShop(RequestContext context, RPCValleyWarRefreshItemShop.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        RPCValleyWarRefreshItemShop.Response resp = new RPCValleyWarRefreshItemShop.Response();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ValleyGrade grade = ValleyWarDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorValleyWarNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        ValleyWarShop shop = ValleyWarService.instance.findValleyWarShop(user.getId());
        if (shop.needRefresh()) {
            shop.setRefreshCount(0);
            shop.refresh();
            ValleyWarService.instance.updateLocalDBEntry(shop);
        }
        int needCoin = GlobalConf.instance.getGvgShopResetPrice().get(Math.min(shop.getRefreshCount(), GlobalConf.instance.getGvgShopResetPrice().size() - 1));
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), needCoin);
//        ValleyWarService.instance.log(user.getId(), OperateValleyWarLogType.ShopRefresh, needCoin);
        shop.setRefreshCount(shop.getRefreshCount() + 1);
        shop.refresh();
        ValleyWarService.instance.updateLocalDBEntry(shop);
        for (int i = 0; i < shop.getItems().size(); i++) {
            int gid = shop.getItems().get(i);
            int discount = shop.getDiscount().get(i);
            int count = shop.getCount().get(i);
            GvgItemConf conf = ConfigManager.getInstance().getGvgItemConfMap().get(gid);
            ViewValleyWarItem view = new ViewValleyWarItem();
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
    public RPCValleyWarBuyItem.Response buyItem(RequestContext context, RPCValleyWarBuyItem.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        RPCValleyWarBuyItem.Response resp = new RPCValleyWarBuyItem.Response();
        GvgItemConf conf = ConfigManager.getInstance().getGvgItemConfMap().get(request.gid);
        Assertion.isTrue(conf.isCanBuy(), RPCErrorType.ErrorDataError, "valley war user %d item %d can't buy", user.getId(), request.gid);
        int price = conf.getPrice();
        int count = request.count;
        RewardService.getInstance().pay(user, GlobalType.ValleyWarShopCoin.id(), price * count);
        ValleyWarService.instance.log(user.getId(), OperateValleyWarLogType.ItemBuy, price * count);
        RewardService.getInstance().giveReward(user, request.gid, count);
        ValleyWarItem item = ValleyWarService.instance.findValleyWarItem(user.getId(), request.gid);
        resp.item = item.toView();
        CommonResponse.getUpdate(user.getId()).valleyItems = ViewService.instance.createViewValleyWarItems(user);
        return resp;
    }
    
    @Deprecated
    @RPCMethodAnnotation
    public RPCValleyWarBuyItemShop.Response buyShopItem(RequestContext context, RPCValleyWarBuyItemShop.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        RPCValleyWarBuyItemShop.Response resp = new RPCValleyWarBuyItemShop.Response();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ValleyGrade grade = ValleyWarDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorValleyWarNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        ValleyWarShop shop = ValleyWarService.instance.findValleyWarShop(user.getId());
        int count = shop.getCount().get(request.index);
        Assertion.isTrue(count > 0, RPCErrorType.ErrorValleyWarShopItemSaled, "user %d shop index % item saled", user.getId(), request.index);
        int gid = shop.getItems().get(request.index);
        int discount = shop.getDiscount().get(request.index);
        GvgItemConf conf = ConfigManager.getInstance().getGvgItemConfMap().get(gid);
        int price = (int) Math.ceil(conf.getPrice() * (1 - discount / 100.0d));
        RewardService.getInstance().pay(user, GlobalType.ValleyWarShopCoin.id(), price);
        ValleyWarService.instance.log(user.getId(), OperateValleyWarLogType.ItemBuy, price);
        List<Integer> shopCount = shop.getCount();
        shopCount.set(request.index, 0);
        ValleyWarService.instance.updateLocalDBEntry(shop);
        RewardService.getInstance().giveReward(user, gid, count);
        ValleyWarItem item = ValleyWarService.instance.findValleyWarItem(user.getId(), gid);
        resp.item = item.toView();
        for (int i = 0; i < shop.getItems().size(); i++) {
            int sgid = shop.getItems().get(i);
            int sdiscount = shop.getDiscount().get(i);
            int scount = shop.getCount().get(i);
            GvgItemConf sconf = ConfigManager.getInstance().getGvgItemConfMap().get(sgid);
            ViewValleyWarItem view = new ViewValleyWarItem();
            view.gid = sgid;
            view.count = scount;
            view.discount = sdiscount;
            view.price = (int) Math.ceil(sconf.getPrice() * (1 - sdiscount / 100.0d)); 
            resp.shopItems.add(view);
        }
        CommonResponse.getUpdate(user.getId()).items = ViewService.instance.createViewItems(user);
        return resp;
    }
    
    @Deprecated
    @RPCMethodAnnotation
    public RPCValleyWarComposeItem.Response composeItem(RequestContext context, RPCValleyWarComposeItem.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        RPCValleyWarComposeItem.Response resp = new RPCValleyWarComposeItem.Response();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ValleyGrade grade = ValleyWarDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorValleyWarNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        GvgItemConf conf = ConfigManager.getInstance().getGvgItemConfMap().get(request.gid);
        List<Integer> compose = conf.getCompose();
        Assertion.isTrue(compose != null && compose.size() > 0, RPCErrorType.ErrorValleyWarItemCantComponse, "valley war item gid %d can't compose", request.gid);
        for (int i = 0; i < compose.size(); i += 2) {
            int needGid = compose.get(i);
            int needCount = compose.get(i + 1) * request.count;
            RewardService.getInstance().pay(user, needGid, needCount);
        }
        RewardService.getInstance().giveReward(user, request.gid, request.count, 0);
        ValleyWarService.instance.log(user.getId(), OperateValleyWarLogType.ComposeItem, request.count);
        ValleyWarItem item = ValleyWarService.instance.findValleyWarItem(user.getId(), request.gid);
        resp.item = item.toView();
        CommonResponse.getUpdate(user.getId()).items = ViewService.instance.createViewItems(user);
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCValleyWarQueryInspire.Response queryInspire(RequestContext context, RPCValleyWarQueryInspire.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ValleyGrade grade = ValleyWarDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorValleyWarNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        
        ValleyWarInspire inspire = ValleyWarDbToolManager.instance.findValleyWarInspire(act.getActId(), user.getAllianceId());
        RPCValleyWarQueryInspire.Response resp = new RPCValleyWarQueryInspire.Response();
        List<ViewInspireEffect> effect = Lists.newArrayList();
        if (inspire == null) {
            resp.effect = effect;
            resp.count = 0;
            resp.canInspire = false;
            return resp;
        }
        Map<Integer, GvgInspireConf> map = ConfigManager.getInstance().getGvgInspireConfMap();
        List<Integer> progress = inspire.getInProgress();
        for (int i = 0; i < progress.size(); i++) {
            GvgInspireConf conf = map.get(i + 1);
            int level = progress.get(i);
            if (level > 0) {
                ViewInspireEffect view = new ViewInspireEffect();
                view.value = conf.getLvValue() * level;
                view.level = level;
                view.msg = conf.getText();
                effect.add(view);
            }
        }
        resp.effect = effect;
        resp.count = inspire.getInspireCount();
        resp.canInspire = GVGConfManager.getInstance().canInspire(inspire.getInspireCount());
        if (resp.canInspire) {
            resp.cost = GVGConfManager.getInstance().getInspireCost(inspire.getInspireCount());
        }
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCValleyWarQueryInspireRank.Response queryInspireRank(RequestContext context, RPCValleyWarQueryInspireRank.Request request) {
        UserInfo user = context.getUser();
        RPCValleyWarQueryInspireRank.Response resp = new RPCValleyWarQueryInspireRank.Response();
        
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ValleyGrade grade = ValleyWarDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorValleyWarNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
        Map<Long, Integer> inspireUsers = ValleyWarService.instance.getInspireUsers(act, user);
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
    public void inspire(RequestContext context, RPCValleyWarInspire.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        ValleyWarService.instance.checkJoin(user.getAllianceId(), user.getId(), conf);

        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        
        ValleyGrade grade = ValleyWarDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorValleyWarNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        request.allianceId = user.getAllianceId();
        request.actId = act.getActId();
        request.coin = ItemService.instance.getItemCount(user.getId(), GlobalType.ValleyWarShopCoin.id(), 0);
        request.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        request.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());
        ValleyWarRouter.routeToMinSvr(user.getId(), request, null);
    }
    
    @RPCMethodAnnotation
    public RPCValleyWarQueryDonate.Response queryDonate(RequestContext context, RPCValleyWarQueryDonate.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        ValleyGrade grade = ValleyWarDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorValleyWarNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        
        Map<Integer, ValleyWarDonate> donateConf = conf.getValleyWarDonateConf();
        Map<Integer, ValleyWarDonateReward> donateRewardConf = conf.getValleyWarDonateRewardConf();
        
        ValleyWarDonateUser entry = ValleyWarService.instance.findDonateUser(user.getId(), act.getActId());
        if (entry == null) {
            entry = new ValleyWarDonateUser();
            entry.setActId(act.getActId());
            entry.setUserId(user.getId());
            entry.setPoint(0);
            List<Integer> counts = Lists.newArrayList();
            for (int i = 0; i < donateConf.size(); i++) {
                counts.add(0);
            }
            entry.setCounts(counts);
            List<Integer> status = Lists.newArrayList();
            for (int i = 0; i < donateRewardConf.size(); i++) {
                status.add(0);
            }
            entry.setStatus(status);
            ValleyWarService.instance.createLocalDBEntry(entry);
        }
        RPCValleyWarQueryDonate.Response resp = new RPCValleyWarQueryDonate.Response();
        resp.totalPoint = entry.getPoint();
        for (Entry<Integer, ValleyWarDonate> entrySet : donateConf.entrySet()) {
            ValleyWarDonate donate = entrySet.getValue();
            ViewValleyWarDonateItem item = new ViewValleyWarDonateItem();
            item.gid = donate.getGid();
            item.count = entry.getCounts().get(donate.getNumber() - 1);
            item.limit = donate.getDonateLimit();
            item.point = donate.getPoints();
            item.donateCount = donate.getDonateNumber();
            item.sort = donate.getNumber();
            resp.items.add(item);
        }
        resp.items.sort(new Comparator<ViewValleyWarDonateItem>() {
            @Override
            public int compare(ViewValleyWarDonateItem o1, ViewValleyWarDonateItem o2) {
                return o1.sort.compareTo(o2.sort);
            }
        });
        for (Entry<Integer, ValleyWarDonateReward> entrySet : donateRewardConf.entrySet()) {
            ValleyWarDonateReward donate = entrySet.getValue();
            ViewValleyWarDonateTask task = new ViewValleyWarDonateTask();
            task.phase = donate.getPhase();
            task.target = donate.getPoints();
            task.rewards = donate.getRewards();
            int status = entry.getStatus().get(donate.getPhase() - 1);
            if (status == 1) {
                task.status = 2;
            } else {
                if (entry.getPoint() >= donate.getPoints()) {
                    task.status = 1;
                } else {
                    task.status = 0;
                }
            }
            resp.tasks.add(task);
        }
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCValleyWarDonate.Response donate(RequestContext context, RPCValleyWarDonate.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        ValleyGrade grade = ValleyWarDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorValleyWarNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        
        Map<Integer, ValleyWarDonate> donateConf = conf.getValleyWarDonateConf();
        Map<Integer, ValleyWarDonateReward> donateRewardConf = conf.getValleyWarDonateRewardConf();
        
        int requestCount = request.count != null ? request.count : 1;
        
        ValleyWarDonateUser entry = ValleyWarService.instance.findDonateUser(user.getId(), act.getActId());
        if (entry == null) {
            entry = new ValleyWarDonateUser();
            entry.setActId(act.getActId());
            entry.setUserId(user.getId());
            entry.setPoint(0);
            List<Integer> counts = Lists.newArrayList();
            for (int i = 0; i < donateConf.size(); i++) {
                counts.add(0);
            }
            entry.setCounts(counts);
            List<Integer> status = Lists.newArrayList();
            for (int i = 0; i < donateRewardConf.size(); i++) {
                status.add(0);
            }
            entry.setStatus(status);
            ValleyWarService.instance.createLocalDBEntry(entry);
        }
        
        ValleyWarDonate vwdConf = donateConf.get(request.gid);
        Assertion.notNull(vwdConf, RPCErrorType.ErrorDataError, "valley war donate gid %d error", request.gid);
        int idx = vwdConf.getNumber() - 1;
        int count = entry.getCounts().get(idx);
        Assertion.isTrue(count < vwdConf.getDonateLimit(), RPCErrorType.ErrorValleyWarDonateLimit, 
                "valley war donate gid %d limit", request.gid);
        int realCount = Math.min(vwdConf.getDonateLimit() - count, requestCount);
        RewardService.getInstance().pay(user, request.gid, vwdConf.getDonateNumber() * realCount);
        entry.getCounts().set(idx, count + realCount);
        entry.setPoint(vwdConf.getPoints() * realCount + entry.getPoint());
        ValleyWarService.instance.updateLocalDBEntry(entry);
        RPCValleyWarDonate.Response resp = new RPCValleyWarDonate.Response();
        resp.totalPoint = entry.getPoint();
        resp.realCount = realCount;
        for (Entry<Integer, ValleyWarDonate> entrySet : donateConf.entrySet()) {
            ValleyWarDonate donate = entrySet.getValue();
            ViewValleyWarDonateItem item = new ViewValleyWarDonateItem();
            item.gid = donate.getGid();
            item.count = entry.getCounts().get(donate.getNumber() - 1);
            item.limit = donate.getDonateLimit();
            item.point = donate.getPoints();
            item.donateCount = donate.getDonateNumber();
            item.sort = donate.getNumber();
            resp.items.add(item);
        }
        resp.items.sort(new Comparator<ViewValleyWarDonateItem>() {
            @Override
            public int compare(ViewValleyWarDonateItem o1, ViewValleyWarDonateItem o2) {
                return o1.sort.compareTo(o2.sort);
            }
        });
        for (Entry<Integer, ValleyWarDonateReward> entrySet : donateRewardConf.entrySet()) {
            ValleyWarDonateReward donate = entrySet.getValue();
            ViewValleyWarDonateTask task = new ViewValleyWarDonateTask();
            task.phase = donate.getPhase();
            task.target = donate.getPoints();
            task.rewards = donate.getRewards();
            int status = entry.getStatus().get(donate.getPhase() - 1);
            if (status == 1) {
                task.status = 2;
            } else {
                if (entry.getPoint() >= donate.getPoints()) {
                    task.status = 1;
                } else {
                    task.status = 0;
                }
            }
            resp.tasks.add(task);
        }
        resp.point = vwdConf.getPoints();
        resp.donateRewardCount = ValleyWarService.instance.getDonateRewardCount(user.getId(), act.getActId());
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCValleyWarDonateReward.Response donateReward(RequestContext context, RPCValleyWarDonateReward.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        ValleyGrade grade = ValleyWarDataManager.instance.getGrade(act.getActId(), user.getAllianceId());
        Assertion.notNull(grade, RPCErrorType.ErrorValleyWarNotJoinWar, "user alliance %d not join war", user.getAllianceId());
        ValleyWarDonateUser entry = ValleyWarService.instance.findDonateUser(user.getId(), act.getActId());
        Assertion.notNull(entry, RPCErrorType.ErrorDataError, "user %d activity %d donate data null", user.getId(), act.getActId());
        
        Map<Integer, ValleyWarDonateReward> donateRewardConf = conf.getValleyWarDonateRewardConf();
        
        ValleyWarDonateReward drConf = donateRewardConf.get(request.phase);
        Assertion.isTrue(entry.getPoint() >= drConf.getPoints(), RPCErrorType.ErrorValleyWarDonatePointNotEnough, 
                "user %d activity %d donate point not enough! phase %d need %d now %d", user.getId(), act.getActId(), 
                request.phase, drConf.getPoints(), entry.getPoint());
        int status = entry.getStatus().get(request.phase - 1);
        Assertion.isTrue(status == 0, RPCErrorType.ErrorValleyWarDonateRewarded, "user %d activity %d donate phase %d already rewarded",
                user.getId(), act.getActId(), request.phase);
        RewardService.getInstance().giveRewards(user, drConf.getRewards());
        int coin = 0;
        for (Reward reward : drConf.getRewards()) {
            if (reward.getId() == GlobalType.ValleyWarShopCoin.id()) {
                coin += reward.getCount();
            }
        }
        ValleyWarService.instance.log(user.getId(), OperateValleyWarLogType.DonateReward, coin);
        entry.getStatus().set(request.phase - 1, 1);
        ValleyWarService.instance.updateLocalDBEntry(entry);
        RPCValleyWarDonateReward.Response resp = new RPCValleyWarDonateReward.Response();
        int count = 0;
        for (Entry<Integer, ValleyWarDonateReward> entrySet : donateRewardConf.entrySet()) {
            ValleyWarDonateReward donate = entrySet.getValue();
            ViewValleyWarDonateTask task = new ViewValleyWarDonateTask();
            task.phase = donate.getPhase();
            task.target = donate.getPoints();
            task.rewards = donate.getRewards();
            int st = entry.getStatus().get(donate.getPhase() - 1);
            if (st == 1) {
                task.status = 2;
            } else {
                if (entry.getPoint() >= donate.getPoints()) {
                    task.status = 1;
                    count++;
                } else {
                    task.status = 0;
                }
            }
            resp.tasks.add(task);
        }
        resp.donateRewardCount = count;
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCValleyAllianceNodeMove.Response valleyWarAllianceNodeMove(RequestContext context, RPCValleyAllianceNodeMove.Request request) {
        UserInfo user = context.getUser();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());

        Assertion.isTrue(act.canLayout(), RPCErrorType.ErrorNotInLayoutStatus, "valley act not in layout stage id %d status %d", act.getActId(), act.getActStatus().id());
        
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        ValleyWarService.instance.checkPrepareTime(act);
        request.actId = act.getActId();
        request.chief = AllianceService.instance.isAllianceLeader(user.getId());
        request.allianceId = user.getAllianceId();
        ValleyWarRouter.routeToMinSvr(user.getId(), request, null);
        RPCValleyAllianceNodeMove.Response resp = new RPCValleyAllianceNodeMove.Response();
        resp.dropResp = true;
        return resp;

    }
    
    @RPCMethodAnnotation
    public RPCValleyWarQueryPhaseScore.Response queryPhaseScore(RequestContext context, RPCValleyWarQueryPhaseScore.Request request) {
        UserInfo user = context.getUser();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        
        ValleyWarUserScore entry = ValleyWarService.instance.getOrCreateUserScore(user.getId(), act.getActId());
        Assertion.notNull(entry, RPCErrorType.ErrorDataError, "error get ValleyWarUserScore user %d actId %d", user.getId(), act.getActId());
        List<ValleyWarScore> scoreConfs = conf.getScoreConfs();
        RPCValleyWarQueryPhaseScore.Response resp = new RPCValleyWarQueryPhaseScore.Response();
        for (int i = 0; i < scoreConfs.size(); i++) {
            ValleyWarScore scoreConf = scoreConfs.get(i);
            ViewValleyWarUserScoreTask task = new ViewValleyWarUserScoreTask();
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
            resp.tasks.add(task);
        }
        resp.score = entry.getScore();
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCValleyWarRewardPhaseScore.Response rewardPhaseScore(RequestContext context, RPCValleyWarRewardPhaseScore.Request request) {
        UserInfo user = context.getUser();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        
        ValleyWarUserScore entry = ValleyWarService.instance.getOrCreateUserScore(user.getId(), act.getActId());
        Assertion.notNull(entry, RPCErrorType.ErrorDataError, "error get ValleyWarUserScore user %d actId %d", user.getId(), act.getActId());
        List<ValleyWarScore> scoreConfs = conf.getScoreConfs();
        ValleyWarScore scoreConf = scoreConfs.get(request.phase);
        Assertion.isTrue(entry.getScore() >= scoreConf.getPoint(), RPCErrorType.ErrorValleyWarUserScoreNotEnough, 
                "user %d activity %d user score not enough! phase %d need %d now %d", user.getId(), act.getActId(), 
                request.phase, scoreConf.getPoint(), entry.getScore());
        int status = entry.getStatus().get(request.phase);
        Assertion.isTrue(status == 0, RPCErrorType.ErrorValleyWarUserScoreRewarded, "user %d activity %d donate phase %d already rewarded",
                user.getId(), act.getActId(), request.phase);
        
        RewardService.getInstance().giveRewards(user, scoreConf.getRewards());
        entry.getStatus().set(request.phase, 1);
        ValleyWarService.instance.updateLocalDBEntry(entry);
        RPCValleyWarRewardPhaseScore.Response resp = new RPCValleyWarRewardPhaseScore.Response();
        for (int i = 0; i < scoreConfs.size(); i++) {
            ValleyWarScore sConf = scoreConfs.get(i);
            ViewValleyWarUserScoreTask task = new ViewValleyWarUserScoreTask();
            task.phase = i;
            task.target = sConf.getPoint();
            task.rewards = sConf.getRewards();
            int s = entry.getStatus().get(i);
            if (s == 1) {
                task.status = 2;
            } else {
                if (entry.getScore() >= sConf.getPoint()) {
                    task.status = 1;
                } else {
                    task.status = 0;
                }
            }
            resp.tasks.add(task);
        }
        resp.score = entry.getScore();
        resp.rewards = scoreConf.getRewards();
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCValleyWarQueryUserKill.Response valleyWarQueryUserKill(RequestContext context, RPCValleyWarQueryUserKill.Request request) {
        UserInfo user = context.getUser();

        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "ValleyAct is null", user.getId());
        long allianceId = user.getAllianceId();
        Assertion.isTrue(allianceId > 0, RPCErrorType.ErrorDataError, "allianceid must > 0", user.getId());
        long defendWarId = request.defendWarId;
        List<ViewValleyUserKill> rankList = ValleyWarService.instance.getUserKillRankList(request.warId,defendWarId);
        
        RPCValleyWarQueryUserKill.Response resp = new RPCValleyWarQueryUserKill.Response();
        int totalAttackCount = 0;
        for(ViewValleyUserKill view : rankList) {
        	if(view.attackNode)
        		totalAttackCount ++;
        	if(view.userInfo.id == user.getId()) {
        		resp.myRank = view.userInfo.commonRankIndex;
        	}
        }
        resp.ranks = rankList;
        resp.totalAttackCount = totalAttackCount;
        return resp;
    }
    
}
