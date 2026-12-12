package com.camelgames.doomsdayserver.rpc.impl;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AlliVsRewardConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsApply;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsBet;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsBetCancel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsHistoryInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsKick;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsRecall;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsReportInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsRewardInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliVsRewardInfo;
import com.camelgames.doomsdayserver.race.AlliVsDataManager;
import com.camelgames.doomsdayserver.race.AlliVsFlagService;
import com.camelgames.doomsdayserver.race.AlliVsService;
import com.camelgames.doomsdayserver.race.bean.AlliVs;
import com.camelgames.doomsdayserver.race.bean.AlliVsBetLimit;
import com.camelgames.doomsdayserver.race.bean.AlliVsFlagBet;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@RPCAnnotation
public class RaceHandler {

    @RPCMethodAnnotation(noReturn = true)
    public void alliVsApply(RequestContext context, RPCAlliVsApply.Request request) {
        UserInfo user = context.getUser();
        request.allianceId = user.getAllianceId();
        request.leader = AllianceService.instance.isAllianceLeader(user.getId());
        request.top10 = isTop10Alliance(user.getAllianceId());
        request.members = Lists.newArrayList(AllianceService.instance.getAllianceMemberIdList(user.getAllianceId()));
        routeMsg(context, request, request.warId);
    }

    private boolean isTop10Alliance(long allianceId) {
        List<Long> top10Alliance = Lists.newArrayList();
        List<RankUnit> top10 = RankingManager.instance.get(RankInfoType.AlliancePower).topN(GlobalConf.instance.getAlliVsAlliancePowerLimit());
        for (RankUnit ru : top10) {
            top10Alliance.add(ru.getId());
        }
        return top10Alliance.contains(allianceId);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void alliVsBet(RequestContext context, RPCAlliVsBet.Request request) {
        UserInfo user = context.getUser();
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        if (cityLevel >= GlobalConf.instance.getAlliVsBetCityLevel()) {
            // 检查是否已经下注过了
            AlliVsBetLimit limit = AlliVsDataManager.instance.findBetLimit(request.warId, user.getId());
            AlliVs war = AlliVsDataManager.instance.getAllivsMap().get(request.warId);
            if (war != null && limit != null) {
                switch (war.getStage()) {
                case Prepare16:
                    Assertion.isFalse(limit.isBet16(), RPCErrorType.ErrorAlliVsBeted, "war %d user %d is already bet in stage prepare16", request.warId, user.getId());
                    break;
                case Prepare8:
                    Assertion.isFalse(limit.isBet8(), RPCErrorType.ErrorAlliVsBeted, "war %d user %d is already bet in stage prepare8", request.warId, user.getId());
                    break;
                case Prepare4:
                    Assertion.isFalse(limit.isBet4(), RPCErrorType.ErrorAlliVsBeted, "war %d user %d is already bet in stage prepare4", request.warId, user.getId());
                    break;
                case Prepare2:
                    Assertion.isFalse(limit.isBet2(), RPCErrorType.ErrorAlliVsBeted, "war %d user %d is already bet in stage prepare2", request.warId, user.getId());
                    break;
                case Prepare1:
                    Assertion.isFalse(limit.isBet1(), RPCErrorType.ErrorAlliVsBeted, "war %d user %d is already bet in stage prepare1", request.warId, user.getId());
                    break;
                default:
                    Assertion.isTrue(false, RPCErrorType.ErrorDataError, "bet stage error");
                    break;
                }
            }

            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), request.mojo, false);
            AlliVsFlagBet bet = new AlliVsFlagBet();
            bet.setWarId(request.warId);
            bet.setUserId(user.getId());
            bet.setRoundId(request.battleId);
            bet.setMojo(request.mojo);
            AlliVsFlagService.instance.createFlag(bet);
            AlliVsService.instance.addBetLog(bet, "bet_start");
            request.flagId = bet.getId();
            request.cityLevel = cityLevel;

            routeMsg(context, request, request.warId);
        } else {
            RPCAlliVsBet.Response response = new RPCAlliVsBet.Response();
            response.success = false;
            response.error = RPCErrorType.ErrorAlliVsBetCityLeveLimit.id();
            response.sid = request.commonRequest.sid;
            WorldMessageManager.instance.send(context.getUser().getId(), response);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void alliVsBetCancel(RequestContext context, RPCAlliVsBetCancel.Request request) {
        routeMsg(context, request, request.warId);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void alliVsInfo(RequestContext context, RPCAlliVsInfo.Request request) {
        UserInfo user = context.getUser();
        request.allianceId = user.getAllianceId();
        routeMsg(context, request, request.warId);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void alliVsJoin(RequestContext context, RPCAlliVsJoin.Request request) {
        UserInfo user = context.getUser();
        request.allianceId = user.getAllianceId();
        request.techs = BattleService.instance.getBattleEffects(user.getId(), false);
        routeMsg(context, request, request.warId);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void alliVsKick(RequestContext context, RPCAlliVsKick.Request request) {
        UserInfo user = context.getUser();
        request.allianceId = user.getAllianceId();
        request.leader = AllianceService.instance.isAllianceLeader(user.getId());
        routeMsg(context, request, request.warId);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void alliVsRecall(RequestContext context, RPCAlliVsRecall.Request request) {
        UserInfo user = context.getUser();
        request.allianceId = user.getAllianceId();
        routeMsg(context, request, request.warId);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void alliVsTroop(RequestContext context, RPCAlliVsTroop.Request request) {
        UserInfo user = context.getUser();
        request.allianceId = user.getAllianceId();
        routeMsg(context, request, request.warId);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void alliVsReportInfo(RequestContext context, RPCAlliVsReportInfo.Request request) {
        routeMsg(context, request, 0);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void alliVsHistoryInfo(RequestContext context, RPCAlliVsHistoryInfo.Request request) {
        UserInfo user = context.getUser();
        request.allianceId = user.getAllianceId();
        routeMsg(context, request, 0);
    }

    public void routeMsg(RequestContext context, AlliBattleRequestMessage request, long warId) {
        UserInfo user = context.getUser();
        int sid = request.commonRequest.sid;

        AlliVs allivs = AlliVsDataManager.instance.getAllivsMap().get(warId);
        if (allivs == null) {
            request.toServerId = AlliVsDataManager.instance.getMinRaceServerId();
        } else {
            request.toServerId = allivs.getBattleServerId();
        }
        request.userId = context.getUser().getId();
        request.fromServerId = ConstantConfig.server_id;

        boolean active = CrossServerProxy.instance.isActive(request.toServerId);
        boolean success = CrossServerProxy.instance.sendMessage(request);
        if (!success) {
            LoggerService.debug("routeMsg error allivs server:{},userId:{},sid:{},request:{} inactive:{}", request.toServerId, user.getId(), sid, request, active);
            WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorAllianceBattleServerMaintain));
        }
    }

    @RPCMethodAnnotation
    public RPCAlliVsRewardInfo.Response alliVsRewardInfo(RequestContext context, RPCAlliVsRewardInfo.Request request) {
        List<ViewAlliVsRewardInfo> list = Lists.newArrayList();
        for (AlliVsRewardConf conf : ConfigManager.getInstance().getAlliVsRewardConfMap().values()) {
            ViewAlliVsRewardInfo view = new ViewAlliVsRewardInfo();
            view.rank = conf.getRank();
            for (Reward r : conf.getRewardForPlayers()) {
                view.rewards.add(r.clone());
            }
            list.add(view);
        }
        Collections.sort(list, new Comparator<ViewAlliVsRewardInfo>() {
            @Override
            public int compare(ViewAlliVsRewardInfo o1, ViewAlliVsRewardInfo o2) {
                return Integer.compare(o1.rank, o2.rank);
            }
        });
        RPCAlliVsRewardInfo.Response response = new RPCAlliVsRewardInfo.Response();
        response.list = list;
        return response;
    }

}
