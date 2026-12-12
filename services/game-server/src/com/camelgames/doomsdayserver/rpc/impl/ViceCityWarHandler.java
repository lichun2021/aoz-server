package com.camelgames.doomsdayserver.rpc.impl;

import java.util.Map;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.GameEnums.ViceCityWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityChief;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityPackageLog;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityWar;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ViceCityPackageConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetViceCityPackage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetViceCityPackageHistory;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetViceCityWarRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryViceCityWinners;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetViceCityChief;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseViceCityPackage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewViceCityWarWinner;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.citywar.ViceCityWarService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

@RPCAnnotation
public class ViceCityWarHandler {

    @RPCMethodAnnotation
    public RPCGetViceCityWarRank.Response getKingdomWarRank(RequestContext context, RPCGetViceCityWarRank.Request request) {
        RPCGetViceCityWarRank.Response response = new RPCGetViceCityWarRank.Response();
        response.ranks = ViceCityWarService.instance.getRankList(context.getUser().getId(),request.cityNodeId);
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCQueryViceCityWinners.Response getViceCityWinners(RequestContext context, RPCQueryViceCityWinners.Request request){
        RPCQueryViceCityWinners.Response response = new RPCQueryViceCityWinners.Response();
        Set<ViceCityWar> viceCityWars = ViceCityWarService.instance.findViceCityWars();
        for (ViceCityWar viceCityWar : viceCityWars) {
            Map<Long, Long> nodeWinnerMap = viceCityWar.getCityWinnerMap();
            if(nodeWinnerMap == null || nodeWinnerMap.isEmpty()){
                continue;
            }
            if(nodeWinnerMap.containsKey(request.nodeId)){
                long allianceId = nodeWinnerMap.get(request.nodeId);
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(request.nodeId);
                WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
                if(worldAlliance != null){
                    ViewViceCityWarWinner viceCityWarWinner = new ViewViceCityWarWinner();
                    viceCityWarWinner.alliance = ViewService.instance.createAllianceSimplestView(worldAlliance);
                    viceCityWarWinner.winTime = viceCityWar.getFinishWarTime();
                    ViceCityChief viceCityChief = ViceCityWarService.instance.getViceCityChiefByWarIdAndCityId(viceCityWar.getId(), node.getGid());
                    if(viceCityChief != null){
                        viceCityWarWinner.chiefName = viceCityChief.getChiefName();
                    }
                    response.winners.add(viceCityWarWinner);
                }
            }
        }
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCGetViceCityPackage.Response getViceCityPackage(RequestContext context, RPCGetViceCityPackage.Request request) {
        RPCGetViceCityPackage.Response response = new RPCGetViceCityPackage.Response();
        ViceCityWarService.instance.loadViceCityChiefs();
        ViceCityChief viceCityChief = ViceCityWarService.instance.findCurrentViceCityChief(request.cityGid);
        if (viceCityChief != null) {
            Map<Integer, Integer> viceCityPackage = Maps.newHashMap(viceCityChief.getPackages());
            for (int gid : ConfigManager.getInstance().getViceCityPackageConfMap().keySet()) {
                if (!viceCityPackage.containsKey(gid)) {
                    viceCityPackage.put(gid, 0);
                }
            }
            response.packages = GameUtility.convertMapToIntList(viceCityPackage);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCUseViceCityPackage.Response useViceCityPackage(RequestContext context, RPCUseViceCityPackage.Request request) {
        UserInfo user = context.getUser();
        
        ViceCityChief viceCityChief = ViceCityWarService.instance.findCurrentViceCityChief(request.cityGid);
        Assertion.notNull(viceCityChief, RPCErrorType.ErrorDataError, "viceCityChief is null userID: %d ",user.getId());
        Assertion.isTrue(viceCityChief.getChiefId() == user.getId(), RPCErrorType.ErrorDataError, "user %d is not chief ",user.getId());
        
        UserInfo targetUser = AccountService.instance.getUserInfo(request.userId);
        Assertion.notNull(targetUser, RPCErrorType.ErrorDataError, "target user %d not exists", request.userId);
        
        ViceCityPackageConf conf = ConfigManager.getInstance().getViceCityPackageConfMap().get(request.gid);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "viceCity package conf %d not exists", request.gid);
        MapNode viceCityNode = ViceCityWarService.instance.getNodeByGid(GlobalType.mapViceCityYD.getId());
        MapNodeManager.getInstance().getMapNodeWrite(viceCityNode.getId()); //锁永动城
        
        Assertion.isTrue(viceCityChief.getPackages().containsKey(conf.getGid()), RPCErrorType.ErrorDataError, "chief %d package %d not enough", viceCityChief.getChiefId(), conf.getGid());
        Set<ViceCityPackageLog> logs = ViceCityWarService.instance.findViceCityPackageLogs(viceCityChief, true);
        for (ViceCityPackageLog log : logs) {
            Assertion.isTrue(log.getUserId() != targetUser.getId(), RPCErrorType.ErrorGiveUserKingdomPackageRepeated, "user %d can not get a package twice", targetUser.getId());
        }

        ViceCityPackageLog log = new ViceCityPackageLog();
        log.setWarId(viceCityChief.getWarId());
        log.setUserId(targetUser.getId());
        log.setGid(conf.getGid());
        log.setUseTime(Time.nowInt());
        log.setChiefId(viceCityChief.getChiefId());
        ViceCityWarService.instance.createPackageLog(log);

        Mails.sendViceCityGiftMail(viceCityChief, targetUser.getId(), conf);
        
        int left = viceCityChief.getPackages().get(conf.getGid()) - 1;
        Assertion.isTrue(left >= 0, RPCErrorType.ErrorDataError, "chief %d package %d not enough", viceCityChief.getChiefId(), conf.getGid());
        viceCityChief.getPackages().put(conf.getGid(), left);
        ViceCityWarService.instance.updateChief(viceCityChief);

        RPCUseViceCityPackage.Response response = new RPCUseViceCityPackage.Response();
        response.packages = GameUtility.convertMapToIntList(viceCityChief.getPackages());
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetViceCityPackageHistory.Response getViceCityPackageHistory(RequestContext context, RPCGetViceCityPackageHistory.Request request) {
        RPCGetViceCityPackageHistory.Response response = new RPCGetViceCityPackageHistory.Response();
        ViceCityChief viceCityChief = ViceCityWarService.instance.findCurrentViceCityChief(request.cityGid);
        if (viceCityChief == null) {
            LoggerService.error("user " + context.getUser().getId() + "  ,  city chief not exists");
        } else {
            Set<ViceCityPackageLog> logs = ViceCityWarService.instance.findViceCityPackageLogs(viceCityChief,false);
            for (ViceCityPackageLog log : logs) {
                ViewUserSimple user = ViewService.instance.createSimpleUserInfoView(log.getUserId());
                user.viceCityGiftPackage = log.getGid();
                user.viceCityGiftPackageTime = log.getUseTime();
                response.users.add(user);
            }
        }
        return response;
    }
    
    @RPCMethodAnnotation
    public void setViceCityChief(RequestContext context, RPCSetViceCityChief.Request request){
        UserInfo user = context.getUser();

        UserInfo targetUser = AccountService.instance.getUserInfo(request.userId);
        Assertion.notNull(targetUser, RPCErrorType.ErrorDataError, "target user %d not exists", request.userId);
        ViceCityWar war = ViceCityWarService.instance.getWar();
        int canSetViceCityChief = ViceCityWarService.instance.getSetViceCityChief(user.getId());
        Assertion.isTrue(war.getStatus() == ViceCityWarStatus.waitingNext,  RPCErrorType.ErrorDataError, "can not setViceCityChief WarStatus %d",war.getStatus().id());
        Assertion.isTrue(canSetViceCityChief > 0,  RPCErrorType.ErrorDataError, "can not setViceCityChief %d",user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d has not join alliance", user.getId());
        Assertion.isTrue(AllianceService.instance.isAllianceChief(user.getId()), RPCErrorType.ErrorDataError, "user %d is not the chief of an alliance %d", user.getId(), user.getAllianceId());
        Assertion.isTrue(ViceCityWarService.instance.getViceCityChiefGid(targetUser.getId()) == 0, RPCErrorType.ErrorKingdomMemberSet, "target user %d is already chief", targetUser.getId());
        AllianceMember allianceMember = AllianceService.instance.getAllianceMember(user.getAllianceId(), targetUser.getId());
        Assertion.isTrue(allianceMember != null && allianceMember.getAllianceId() == user.getAllianceId(), RPCErrorType.ErrorDataError, "user %d not in alliance %d", targetUser.getId(), user
                .getAllianceId());
        
        
        ViceCityWarService.instance.setViceCityChief(user,targetUser);

        CommonResponse.getUpdate(user.getId()).setViceCityChief = ViceCityWarService.instance.getSetViceCityChief(user.getId());
        
        ViceCityWarService.instance.loadViceCityChiefs();
        ViceCityWarService.instance.setTicker(TickerNoticeType.ViceCitySetChief, targetUser.getName(),user.getName(),ViceCityWarService.instance.getViceCityChiefGid(targetUser.getId()));
        CommonResponse.getUpdate(user.getId()).viceCityChiefGid = ViceCityWarService.instance.getViceCityChiefGid(targetUser.getId());
        ViceCityWarService.instance.syncCityNodeView(Sets.newHashSet(user.getId(),targetUser.getId()));
        Mails.sendViceCitySetChiefMail(targetUser.getId(), ViceCityWarService.instance.getViceCityChiefGid(targetUser.getId()));
        CityService.instance.refreshUserEffects(targetUser);
        CommonResponse.getUpdate(user.getId()).userInfo = ViewService.instance.createSimplestUserInfoView(user.getId());
        CityBuffService.instance.addTitleSkinBuff(targetUser, GlobalType.itemTitleGovernor);
    }
}
