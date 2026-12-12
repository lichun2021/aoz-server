package com.camelgames.crossmineserver.rpc.impl;

import com.camelgames.crossmineserver.bean.CrossMineNodeInfo;
import com.camelgames.crossmineserver.rpc.RPCAnnotation;
import com.camelgames.crossmineserver.rpc.RPCMethodAnnotation;
import com.camelgames.crossmineserver.rpc.RequestContext;
import com.camelgames.crossmineserver.service.CrossMineService;
import com.camelgames.crossmineserver.service.ServerMaintainceInfo;
import com.camelgames.crossmineserver.service.ServerMaintainceService;
import com.camelgames.crossmineserver.world.CrossMineNode;
import com.camelgames.crossmineserver.world.CrossMineNodeManager;
import com.camelgames.crossmineserver.world.WorldCrossMineUserBattle;
import com.camelgames.crossmineserver.world.WorldCrossMineUserBattleManager;
import com.camelgames.doomsdayserver.GameEnums.CrossMineActionFailedType;
import com.camelgames.doomsdayserver.GameEnums.CrossMineBattleResult;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.CrossMineGlobalConf;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineServerUserBase;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCAdjustMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCCrossMineServerUserCount;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCHarvestMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCListMineNodes;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCOccupyMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCQueryMineRegion;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCRobMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCViewMineNode;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.UUID;

@RPCAnnotation
public class CrossMineHandler {
    @RPCMethodAnnotation(auth = false)
    public RPCQueryMineRegion.Response queryMineRegionInfo(RequestContext context, RPCQueryMineRegion.Request request) {
        RPCQueryMineRegion.Response resp = new RPCQueryMineRegion.Response();
        int fromServerId = request.fromServerId;
        resp.userId = request.userId;
        ServerMaintainceInfo info = ServerMaintainceService.instance.getMaintanceInfo(fromServerId);
        if (info != null) {
            long now = Time.nowLong();
            resp.maintaince = info.isMaintaince();
            if (info.isMaintaince()) {
                long finishTime = info.getCurrentFinishTime();
                //默认的倒计时是1分钟以上，和内部定时任务控制机制有关
                resp.leftTime = (int) (Math.max(2 * Time.Minute, finishTime - now) / 1000L);
                resp.currentOrNextMaintainceType = info.getCurrentMaitainceType();
            } else if (info.getNextStartTime() > 0 && info.getNextStartTime() - now < Time.Day){
                resp.leftTime = (int) (Math.max(0, info.getNextStartTime() - now) / 1000L);
                resp.currentOrNextMaintainceType = info.getNextMaintainceType();
            }
        } else {
            resp.maintaince = false;
        }
        if (!resp.maintaince) {
            int groupId = CrossMineService.instance.getGroupId(fromServerId);
            if (groupId > 0) {
                resp.regionList = CrossMineNodeManager.getIntance().queryMineRegion(groupId, request.userId);
            }
        }


        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCListMineNodes.Response listMineNodes(RequestContext context, RPCListMineNodes.Request request) {
        RPCListMineNodes.Response resp = null;
        int fromServerId = request.fromServerId;
        ServerMaintainceService.instance.checkMaintainceStatus(fromServerId);
        int groupId = CrossMineService.instance.getGroupId(fromServerId);
        if (groupId > 0) {
            int listCount = request.count != null ? request.count : CrossMineGlobalConf.instance.getListMineDisplayCount();
            boolean includeStart = request.includeStart != null ? request.includeStart : false;
            resp = CrossMineService.instance.listMineNodes(groupId, request.userId, request.regionId, request.startId, includeStart, request.direction,
                    listCount, request.filter);
        } else {
            resp = new RPCListMineNodes.Response();
            resp.nodes = Lists.newArrayList();
        }
        resp.userId = request.userId;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCViewMineNode.Response viewMineNode(RequestContext context, RPCViewMineNode.Request request) {
        ServerMaintainceService.instance.checkMaintainceStatus(request.fromServerId);

        RPCViewMineNode.Response resp = new RPCViewMineNode.Response();
        CrossMineNode node = CrossMineNodeManager.getIntance().getMineNodeRead(request.id);
        resp.node = CrossMineService.instance.createViewNode(node, true);
        if (resp.node != null && resp.node.user != null) {
            CrossMineServerUserBase nodeUserBase = CrossMineService.instance.getUserBaseWithCache(resp.node.user.id);
            resp.canRob = false;
            resp.hasRobCount = false;
            if (nodeUserBase.getAllianceId() != request.allianceId || request.allianceId == 0) {
                WorldCrossMineUserBattle worldUserBattle = WorldCrossMineUserBattleManager.getInstance().getUserBattleRead(resp.node.user.id);
                if (Time.isSameDay(worldUserBattle.getRefreshTime(), Time.nowLong())) {
                    resp.canRob = worldUserBattle.getTotalDefenceCount() < CrossMineGlobalConf.instance.getSnatchMaxCount();
                    resp.hasRobCount = worldUserBattle.getUserAttackCount(request.userId) < CrossMineGlobalConf.instance.getSnatchRepeatCount();
                } else {
                    resp.canRob = true;
                    resp.hasRobCount = true;
                }
            }
            if (node.getUserId() == request.userId) {
                CrossMineNodeInfo nodeInfo = CrossMineService.instance.getMineNode(node.getId());
                resp.node.soldiers = GameUtility.convertMapToIntList(nodeInfo.getSoldierMap());
                resp.node.fighterId = nodeInfo.getFighterId();
            }
        }
        WorldCrossMineUserBattle worldUserBattle = WorldCrossMineUserBattleManager.getInstance().getUserBattleRead(request.userId);
        if (worldUserBattle.getNodeId() > 0) {
            CrossMineNode selfNode = CrossMineNodeManager.getIntance().getMineNodeRead(worldUserBattle.getNodeId());
            if (selfNode != null) {
                resp.selfMineNodeId = selfNode.getId();
                resp.resourceCount = selfNode.getCurrentResourceCount(Time.nowLong());
            }
        }

        resp.userId = request.userId;

        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCOccupyMineNode.Response occupyMineNode(RequestContext context, RPCOccupyMineNode.Request request) {
        int fromServerId = request.fromServerId;
        ServerMaintainceService.instance.checkMaintainceStatus(fromServerId);
        int groupId = CrossMineService.instance.getGroupId(fromServerId);
        RPCOccupyMineNode.Response response;
        if (groupId > 0) {
            long allianceId = request.user.allianceId != null ? request.user.allianceId : 0;
            CrossMineService.instance.updateUserAndAllianceInfo(request.user);
            CrossMineService.instance.updateUserEffects(request.user.id, request.effects);
            response = CrossMineService.instance.occupyMineNode(groupId, request.userId, allianceId, request.id, request.targetUserId, request.soldiers,
                    request.effects, request.titanBattleInfo, request.titanSkinInfo, request.armamentBattleInfo, request.fighterTech,
                    request.fighterBattleInfo, request.power, request.soldierPop, request.user.uraniumCardTakeEffect, request.fighterAdvanceLevel, request.fighterSkinGid, request.fighterId);
        } else {
            response = new RPCOccupyMineNode.Response();
            response.battleResult = CrossMineBattleResult.BattleFailed.id();
            response.battleFaildedType = CrossMineActionFailedType.Unknown.id();
        }
        response.userId = request.userId;
        response.msgUUID = request.msgUUID;
        response.requestSendTimestamp = request.sendTimestamp;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRobMineNode.Response robMineNode(RequestContext context, RPCRobMineNode.Request request) {
        int fromServerId = request.fromServerId;
        ServerMaintainceService.instance.checkMaintainceStatus(fromServerId);
        int groupId = CrossMineService.instance.getGroupId(fromServerId);
        RPCRobMineNode.Response response;
        if (groupId > 0) {
            long allianceId = request.user.allianceId != null ? request.user.allianceId : 0;
            CrossMineService.instance.updateUserAndAllianceInfo(request.user);
            CrossMineService.instance.updateUserEffects(request.user.id, request.effects);
            response = CrossMineService.instance.robMineNode(groupId, request.userId, allianceId, request.id, request.targetUserId, request.soldiers,
                    request.effects, request.titanBattleInfo,request.armamentBattleInfo, request.titanSkinInfo, request.fighterTech,
                    request.fighterBattleInfo, request.fighterAdvanceLevel, request.fighterSkinGid, request.fighterId, request.power, request.soldierPop);
        } else {
            response = new RPCRobMineNode.Response();
            response.battleResult = CrossMineBattleResult.BattleFailed.id();
            response.battleFaildedType = CrossMineActionFailedType.Unknown.id();
        }
        response.userId = request.userId;
        response.msgUUID = request.msgUUID;
        response.requestSendTimestamp = request.sendTimestamp;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCAdjustMineNode.Response adjustMineNode(RequestContext context, RPCAdjustMineNode.Request request) {
        int fromServerId = request.fromServerId;
        ServerMaintainceService.instance.checkMaintainceStatus(fromServerId);
        int groupId = CrossMineService.instance.getGroupId(fromServerId);
        RPCAdjustMineNode.Response response;
        if (groupId > 0) {
            CrossMineService.instance.updateUserAndAllianceInfo(request.user);
            response = CrossMineService.instance.adjustMineNode(request.userId, request.id, request.soldiers, request.titanBattleInfo, request.titanSkinInfo,request.armamentBattleInfo, request.fighterTech, request.fighterBattleInfo,
                    request.power, request.soldierPop, request.fighterAdvanceLevel, request.fighterSkinGid, request.fighterId);
            CrossMineService.instance.updateUserEffects(request.user.id, request.effects);
        } else {
            response = new RPCAdjustMineNode.Response();
            response.adjustResult = 0;
            response.adjustFaildedType = CrossMineActionFailedType.Unknown.id();
        }

        response.userId = request.userId;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCHarvestMineNode.Response harvestMineNode(RequestContext context, RPCHarvestMineNode.Request request) {
        int fromServerId = request.fromServerId;
        ServerMaintainceService.instance.checkMaintainceStatus(fromServerId);
        int groupId = CrossMineService.instance.getGroupId(fromServerId);
        RPCHarvestMineNode.Response response;
        if (groupId > 0) {
            response = CrossMineService.instance.harvestMineNode(request.userId, request.id);
        } else {
            response = new RPCHarvestMineNode.Response();
            response.harvestResult = 0;
            response.harvestFaildedType = CrossMineActionFailedType.Unknown.id();
        }

        response.userId = request.userId;
        response.msgUUID = UUID.randomUUID().toString();
        response.requestSendTimestamp = request.sendTimestamp;
        return response;
    }

    @RPCMethodAnnotation(auth = false, noReturn = true)
    public void crossMineServerUserCount(RequestContext context, RPCCrossMineServerUserCount.Request request) {
        int fromServerId = request.fromServerId;
        CrossMineService.instance.updateServerUserCount(fromServerId, request.count);
    }

}
