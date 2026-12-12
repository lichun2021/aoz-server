package com.camelgames.valleywarserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomMailType;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomWarlog;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.threekingdom.TKDiceBuffConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKDiceConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGBreakConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGConfManager;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGInspireConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKItemConf;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKBreak;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKGetBattleReport;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKInspire;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKItemRetreat;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKMovePrepareIsland;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKMovePrepareNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKOpenLuckyDice;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKQueryDefFormation;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKRefreshLuckyDice;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKRetreatPrepareNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKRevive;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKSelectDiceBuff;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKSetDefFormation;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKSetPrepareNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKSpy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKTurnNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKUpdateAlliUserData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKWarAttack;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKWarSetTroop;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAlliInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBaseDestroyLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBattleLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBattleReport;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomDefendFormation;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomFormationLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomInspire;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomLuckyDice;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomPrepareNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomRetreatItem;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomSpyInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserActScore;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWar;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarRealm;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarUser;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKInspireEffect;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKLuckyDice;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKPrepareNode;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKWarFormation;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.rpc.RequestContext;
import com.camelgames.valleywarserver.schedule.ScheduleEventManager;
import com.camelgames.valleywarserver.schedule.threekingdom.ThreeKingdomWarFightEvent;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomActCenterManager;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomCenterService;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomFormationService;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomNodeManager;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomWarCenterManager;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomWarUserManager;
import com.camelgames.valleywarserver.world.WorldAllianceLockManager;
import com.camelgames.valleywarserver.world.WorldTKWar;
import com.camelgames.valleywarserver.world.WorldTKWarManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@RPCAnnotation
public class ThreeKingdomActHandler {

    @RPCMethodAnnotation(auth = false)
    public void updateTreeKingdomAlliUserData(RequestContext context, RPCTKUpdateAlliUserData.Request request) {
        ThreeKingdomCenterService.instance.tryUpdate(request.viewUser, request.viewAlli);
    }

    @RPCMethodAnnotation
    public RPCTKSetDefFormation.Response tkSetDefFormation(RequestContext context,
            RPCTKSetDefFormation.Request request) {
        ThreeKingdomCenterService.instance.findOrCreateUserActScore(request.actId, request.userId,
                request.fromServerId);
        ThreeKingdomCenterService.instance.tryUpdate(request.viewUser, request.viewAlli);
        ThreeKingdomDefendFormation fa = ThreeKingdomFormationService.instance.findUserFormation(request.alliId,
                request.actId, request.userId);
        boolean bCreate = false;
        if (fa == null) {
            bCreate = true;
            fa = new ThreeKingdomDefendFormation();
            fa.setNodeId(ThreeKingdomDefendFormation.IDLE);
        }
        fa.setAllianceId(request.alliId);
        fa.setActId(request.actId);
        fa.setUserId(request.userId);
        fa.setSoldiers(GameUtility.convertIntListToMap(request.soldiers));
        fa.setTechs(request.techs);
        fa.setBuffList(request.buffList);
        fa.setTitanBattleInfo(request.titanBattleInfo);
        fa.setTitanSkinInfo(request.titanSkinInfo);
        fa.setTitanPowerList(request.titanPowerList);
        fa.setFighterPower(request.fighterPower);
        fa.setFighterBattleInfo(request.fighterBattleInfo);
        fa.setFighterAdvanceLevel(request.fighterAdvanceLevel);
        fa.setFighterSkinGid(request.fighterSkinGid);
        if (bCreate) {
            ThreeKingdomFormationService.instance.createDefFormation(fa);
        } else {
            ThreeKingdomFormationService.instance.updateDefFormation(fa);
        }

        RPCTKSetDefFormation.Response resp = new RPCTKSetDefFormation.Response();
        resp.fa = ThreeKingdomFormationService.instance.getDefFormationView(fa);
        resp.innerReq = request;
        resp.userId = request.userId;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTKSetPrepareNode.Response tkSetPrepareNode(RequestContext context, RPCTKSetPrepareNode.Request request) {
        ThreeKingdomActivityConf conf = ThreeKingdomCenterService.instance.getConf(request.actId);
        List<ThreeKingdomDefendFormation> formations = ThreeKingdomFormationService.instance
                .findDefFormations(request.alliId, request.actId);
        ThreeKingdomDefendFormation fa = ThreeKingdomFormationService.instance.findUserFormation(formations,
                request.userId);
        Assertion.notNull(fa, RPCErrorType.ErrorTKNotSetDefFormation, "act %d user %d not set def formation",
                request.actId, request.userId);
        ThreeKingdomDefendFormation targetFa = ThreeKingdomFormationService.instance.findUserFormation(formations,
                request.nodeId);
        Assertion.isNull(targetFa, RPCErrorType.ErrorTKSetDefNodeNotEmpty, "act %d alliance %d node %d not empty",
                request.actId, request.alliId, request.nodeId);

        RPCTKSetPrepareNode.Response resp = new RPCTKSetPrepareNode.Response();
        if (fa.isIdle()) {
            int island = ThreeKingdomNodeManager.instance.getIslandId(request.nodeId);
            Assertion.isTrue(ThreeKingdomFormationService.instance.getDefFormationCount(formations) < conf.getPeopleMax(),
                    RPCErrorType.ErrorTKSetDefNodeLimit, "act %d alliace %d set def node limit", request.actId,
                    request.alliId);
            Assertion.isTrue(ThreeKingdomFormationService.instance.getDefFormationCount(formations, island) < GlobalConf.instance.getTkGVGAreaDefneceLimit(),
                    RPCErrorType.ErrorTKSetDefNodeIslandLimit, "act %d alliace %d set def node limit", request.actId,
                    request.alliId);
            ThreeKingdomPrepareNode node = ThreeKingdomNodeManager.instance.findPrepareNode(request.alliId, request.actId, request.nodeId);
            if (node.getItemId() > 0) {
                resp.itemId = node.getItemId();
                resp.itemUserId = node.getItemUserId();
               
                int type = ThreeKingdomMailType.RepatriateItem2.id();
                ThreeKingdomRetreatItem item = new ThreeKingdomRetreatItem(request.actId, node.getItemUserId(),
                		node.getItemId(), request.fromServerId, type);
                item.setNodeId(node.getNodeId());
                ThreeKingdomUserInfo tkUserInfo = ThreeKingdomActCenterManager.instance.findUser(request.userId);
                if (tkUserInfo != null) {
                    item.setOperateUserName(tkUserInfo.getName());
                }
                ThreeKingdomCenterService.instance.create(item);
                
                node.setItemId(0);
                node.setItemUserId(0);
                ThreeKingdomNodeManager.instance.update(node);
            }
        } else {
            ThreeKingdomNodeManager.instance.exchangeNodeItem(request.alliId, request.actId,
                    fa.getNodeId(), request.nodeId);
        }
        int oldNode = fa.getNodeId();
        fa.setNodeId(request.nodeId);
        ThreeKingdomFormationService.instance.updateDefFormation(fa);

        ThreeKingdomFormationLog log = new ThreeKingdomFormationLog(fa.getAllianceId(), fa.getActId(), fa.getUserId(),
                ThreeKingdomWarlog.SetPrepareNode);
        log.setNodeId(oldNode);
        log.setNewNodeId(request.nodeId);
        log.setFormationUserId(fa.getUserId());
        ThreeKingdomCenterService.instance.create(log);

        resp.nodes = ThreeKingdomFormationService.instance.getDefNodeView(request.alliId, request.actId);
        resp.idles = ThreeKingdomFormationService.instance.getIdleDefFormation(request.alliId, request.actId);
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTKRetreatPrepareNode.Response tkRetreatPrepareNode(RequestContext context,
            RPCTKRetreatPrepareNode.Request request) {
        RPCTKRetreatPrepareNode.Response resp = new RPCTKRetreatPrepareNode.Response();
        List<ThreeKingdomDefendFormation> formations = ThreeKingdomFormationService.instance
                .findDefFormations(request.alliId, request.actId);
        ThreeKingdomDefendFormation fa = ThreeKingdomFormationService.instance.findUserFormation(formations,
                request.userId);
        Assertion.notNull(fa, RPCErrorType.ErrorTKNotSetDefFormation, "act %d user %d not set def formation",
                request.actId, request.userId);
        Assertion.isTrue(fa.getNodeId() == request.nodeId, RPCErrorType.ErrorTKRetreatOther,
                "act %d alliance %d user %d retreat other node %d self node %d", request.actId, request.alliId,
                request.userId, request.nodeId, fa.getNodeId());
        fa.setNodeId(ThreeKingdomDefendFormation.IDLE);
        ThreeKingdomFormationService.instance.updateDefFormation(fa);
        ThreeKingdomPrepareNode node = ThreeKingdomNodeManager.instance.findPrepareNode(request.alliId, request.actId, request.nodeId);

        ThreeKingdomFormationLog log = new ThreeKingdomFormationLog(fa.getAllianceId(), fa.getActId(), request.userId,
                ThreeKingdomWarlog.Retreat);
        log.setNodeId(request.nodeId);
        log.setNewNodeId(fa.getNodeId());
        log.setFormationUserId(fa.getUserId());
        ThreeKingdomCenterService.instance.create(log);

        if (node.getItemId() > 0) {
            resp.itemId = node.getItemId();
            resp.itemUserId = node.getItemUserId();
            
            int type = ThreeKingdomMailType.RepatriateItem2.id();
            ThreeKingdomRetreatItem item = new ThreeKingdomRetreatItem(request.actId, node.getItemUserId(),
            		node.getItemId(), request.fromServerId, type);
            item.setNodeId(node.getNodeId());
            ThreeKingdomUserInfo tkUserInfo = ThreeKingdomActCenterManager.instance.findUser(request.userId);
            if (tkUserInfo != null) {
                item.setOperateUserName(tkUserInfo.getName());
            }
            ThreeKingdomCenterService.instance.create(item);
            
            node.setItemId(0);
            node.setItemUserId(0);
            ThreeKingdomNodeManager.instance.update(node);

            log = new ThreeKingdomFormationLog(request.alliId, request.actId, request.userId,
                    ThreeKingdomWarlog.RetreatItem);
            log.setItemId(resp.itemId);
            log.setNodeId(node.getNodeId());
            ThreeKingdomCenterService.instance.create(log);
        }


        resp.nodes = ThreeKingdomFormationService.instance.getDefNodeView(request.alliId, request.actId);
        resp.idles = ThreeKingdomFormationService.instance.getIdleDefFormation(request.alliId, request.actId);
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTKMovePrepareNode.Response tkMovePrepareNode(RequestContext context,
            RPCTKMovePrepareNode.Request request) {
        Assertion.isTrue(
                (request.chooseNodeId == null && request.chooseUserId != null)
                        || (request.chooseNodeId != null && request.chooseUserId == null),
                RPCErrorType.ErrorDataError, "param error");
        Assertion.isTrue(
                (request.targetNodeId == null && request.targetUserId != null)
                        || (request.targetNodeId != null && request.targetUserId == null),
                RPCErrorType.ErrorDataError, "param error");
        Assertion.isTrue(request.chief, RPCErrorType.ErrorTKPermissionDenied, "act %d user %d permission denied",
                request.actId, request.userId);
        List<ThreeKingdomDefendFormation> formations = ThreeKingdomFormationService.instance
                .findDefFormations(request.alliId, request.actId);
        ThreeKingdomActivityConf conf = ThreeKingdomCenterService.instance.getConf(request.actId);
        RPCTKMovePrepareNode.Response resp = new RPCTKMovePrepareNode.Response();
        if (request.targetNodeId != null) {
            if (request.targetNodeId == ThreeKingdomDefendFormation.IDLE) {
                Assertion.notNull(request.chooseNodeId, RPCErrorType.ErrorDataError,
                        "param error, target node is idle and choose node is null");
                ThreeKingdomDefendFormation chooseFormation = ThreeKingdomFormationService.instance
                        .findUserFormation(formations, request.chooseNodeId);
                Assertion.notNull(chooseFormation, RPCErrorType.ErrorDataError,
                        "param error, choose node has not user");
                chooseFormation.setNodeId(ThreeKingdomDefendFormation.IDLE);
                ThreeKingdomFormationService.instance.updateDefFormation(chooseFormation);

                ThreeKingdomFormationLog log = new ThreeKingdomFormationLog(request.alliId, request.actId,
                        request.userId, ThreeKingdomWarlog.ChiefRetreat);
                log.setNodeId(request.chooseNodeId);
                log.setNewNodeId(request.targetNodeId);
                log.setFormationUserId(chooseFormation.getUserId());
                ThreeKingdomCenterService.instance.create(log);

                ThreeKingdomPrepareNode node = ThreeKingdomNodeManager.instance.findPrepareNode(request.alliId, request.actId, request.chooseNodeId);
                if (node.getItemId() > 0) {
                    resp.itemId = node.getItemId();
                    resp.itemUserId = node.getItemUserId();
                    
                    int type = ThreeKingdomMailType.RepatriateItem2.id();
                    ThreeKingdomRetreatItem item = new ThreeKingdomRetreatItem(request.actId, node.getItemUserId(),
                    		node.getItemId(), request.fromServerId, type);
                    item.setNodeId(node.getNodeId());
                    ThreeKingdomUserInfo tkUserInfo = ThreeKingdomActCenterManager.instance.findUser(request.userId);
                    if (tkUserInfo != null) {
                        item.setOperateUserName(tkUserInfo.getName());
                    }
                    ThreeKingdomCenterService.instance.create(item);
                    
                    node.setItemId(0);
                    node.setItemUserId(0);
                    ThreeKingdomNodeManager.instance.update(node);
                    log = new ThreeKingdomFormationLog(request.alliId, request.actId, request.userId,
                            ThreeKingdomWarlog.RetreatItem);
                    log.setItemId(resp.itemId);
                    log.setNodeId(node.getNodeId());
                    ThreeKingdomCenterService.instance.create(log);
                }
            } else {
                if (request.chooseNodeId != null) {
                    ThreeKingdomDefendFormation chooseFormation = ThreeKingdomFormationService.instance
                            .findUserFormation(formations, request.chooseNodeId);
                    ThreeKingdomDefendFormation targetFormation = ThreeKingdomFormationService.instance
                            .findUserFormation(formations, request.targetNodeId);
                    if (chooseFormation == null && targetFormation == null) {
                        // 都是空节点,交换道具
                    } else if (targetFormation == null) {
                        int island = ThreeKingdomNodeManager.instance.getIslandId(request.targetNodeId);
                        int island2 = ThreeKingdomNodeManager.instance.getIslandId(request.chooseNodeId);
                        if (island != island2) {
                            Assertion.isTrue(ThreeKingdomFormationService.instance.getDefFormationCount(formations, island) < GlobalConf.instance.getTkGVGAreaDefneceLimit(),
                                    RPCErrorType.ErrorTKSetDefNodeIslandLimit, "act %d alliace %d set def node limit",
                                    request.actId, request.alliId);
                        }

                        chooseFormation.setNodeId(request.targetNodeId);
                        ThreeKingdomFormationService.instance.updateDefFormation(chooseFormation);
                        ThreeKingdomFormationLog log = new ThreeKingdomFormationLog(request.alliId, request.actId,
                                request.userId, ThreeKingdomWarlog.Move);
                        log.setNodeId(request.chooseNodeId);
                        log.setNewNodeId(request.targetNodeId);
                        log.setFormationUserId(chooseFormation.getUserId());
                        ThreeKingdomCenterService.instance.create(log);
                    } else if (chooseFormation == null) {
                        int island = ThreeKingdomNodeManager.instance.getIslandId(request.chooseNodeId);
                        int island2 = ThreeKingdomNodeManager.instance.getIslandId(request.targetNodeId);
                        if (island != island2) {
                            Assertion.isTrue(ThreeKingdomFormationService.instance.getDefFormationCount(formations, island2) < GlobalConf.instance.getTkGVGAreaDefneceLimit(),
                                    RPCErrorType.ErrorTKSetDefNodeIslandLimit, "act %d alliace %d set def node limit",
                                    request.actId, request.alliId);
                        }
                        targetFormation.setNodeId(request.chooseNodeId);
                        ThreeKingdomFormationService.instance.updateDefFormation(targetFormation);
                        ThreeKingdomFormationLog log = new ThreeKingdomFormationLog(request.alliId, request.actId,
                                request.userId, ThreeKingdomWarlog.Move);
                        log.setNodeId(request.targetNodeId);
                        log.setNewNodeId(request.chooseNodeId);
                        log.setFormationUserId(targetFormation.getUserId());
                        ThreeKingdomCenterService.instance.create(log);
                    } else {
                        targetFormation.setNodeId(request.chooseNodeId);
                        chooseFormation.setNodeId(request.targetNodeId);
                        ThreeKingdomFormationService.instance.updateDefFormation(chooseFormation);
                        ThreeKingdomFormationService.instance.updateDefFormation(targetFormation);
                        ThreeKingdomFormationLog log = new ThreeKingdomFormationLog(request.alliId, request.actId,
                                request.userId, ThreeKingdomWarlog.Exchange);
                        log.setUserId1(chooseFormation.getUserId());
                        log.setUserId2(targetFormation.getUserId());
                        log.setNodeId(request.chooseNodeId);
                        log.setNewNodeId(request.targetNodeId);
                        log.setFormationUserId(chooseFormation.getUserId());
                        ThreeKingdomCenterService.instance.create(log);
                    }
                    ThreeKingdomNodeManager.instance.exchangeNodeItem(request.alliId, request.actId,
                            request.chooseNodeId, request.targetNodeId);
                } else {
                    ThreeKingdomDefendFormation chooseFormation = ThreeKingdomFormationService.instance
                            .findUserFormation(formations, request.chooseUserId);
                    Assertion.isTrue(chooseFormation.isIdle(), RPCErrorType.ErrorDataError,
                            "param error, choose user not idle");
                    ThreeKingdomDefendFormation targetFormation = ThreeKingdomFormationService.instance
                            .findUserFormation(formations, request.targetNodeId);
                    if (targetFormation == null) {
                        int island = ThreeKingdomNodeManager.instance.getIslandId(request.targetNodeId);
                        Assertion.isTrue(ThreeKingdomFormationService.instance.getDefFormationCount(formations) < conf.getPeopleMax(),
                                RPCErrorType.ErrorTKSetDefNodeLimit, "act %d alliace %d set def node limit", request.actId, request.alliId);
                        Assertion.isTrue(ThreeKingdomFormationService.instance.getDefFormationCount(formations, island) < GlobalConf.instance.getTkGVGAreaDefneceLimit(),
                                RPCErrorType.ErrorTKSetDefNodeIslandLimit, "act %d alliace %d set def node limit",
                                request.actId, request.alliId);
                        chooseFormation.setNodeId(request.targetNodeId);
                        ThreeKingdomFormationService.instance.updateDefFormation(chooseFormation);
                        ThreeKingdomFormationLog log = new ThreeKingdomFormationLog(request.alliId, request.actId,
                                request.userId, ThreeKingdomWarlog.SetPrepareNode);
                        log.setNodeId(ThreeKingdomDefendFormation.IDLE);
                        log.setNewNodeId(request.targetNodeId);
                        log.setFormationUserId(chooseFormation.getUserId());
                        ThreeKingdomCenterService.instance.create(log);
                    } else {
                        targetFormation.setNodeId(chooseFormation.getNodeId());
                        chooseFormation.setNodeId(request.targetNodeId);
                        ThreeKingdomFormationService.instance.updateDefFormation(chooseFormation);
                        ThreeKingdomFormationService.instance.updateDefFormation(targetFormation);
                        ThreeKingdomFormationLog log = new ThreeKingdomFormationLog(request.alliId, request.actId,
                                request.userId, ThreeKingdomWarlog.Exchange);
                        log.setUserId1(chooseFormation.getUserId());
                        log.setUserId2(targetFormation.getUserId());
                        log.setNodeId(chooseFormation.getNodeId());
                        log.setNewNodeId(request.targetNodeId);
                        log.setFormationUserId(chooseFormation.getUserId());
                        ThreeKingdomCenterService.instance.create(log);
                    }
                    ThreeKingdomPrepareNode node = ThreeKingdomNodeManager.instance.findPrepareNode(request.alliId, request.actId, request.targetNodeId);
                    if (node.getItemId() > 0) {
                        resp.itemId = node.getItemId();
                        resp.itemUserId = node.getItemUserId();
                        
                        int type = ThreeKingdomMailType.RepatriateItem2.id();
                        ThreeKingdomRetreatItem item = new ThreeKingdomRetreatItem(request.actId, node.getItemUserId(),
                        		node.getItemId(), request.fromServerId, type);
                        item.setNodeId(node.getNodeId());
                        ThreeKingdomUserInfo tkUserInfo = ThreeKingdomActCenterManager.instance.findUser(request.userId);
                        if (tkUserInfo != null) {
                            item.setOperateUserName(tkUserInfo.getName());
                        }
                        ThreeKingdomCenterService.instance.create(item);
                        
                        node.setItemId(0);
                        node.setItemUserId(0);
                        ThreeKingdomNodeManager.instance.update(node);
                    }
                }
            }
        } else {
            ThreeKingdomDefendFormation targetFormation = ThreeKingdomFormationService.instance
                    .findUserFormation(formations, request.targetUserId);
            Assertion.isTrue(targetFormation.isIdle(), RPCErrorType.ErrorDataError,
                    "param error, target user not idle");
            Assertion.isNull(request.chooseUserId, RPCErrorType.ErrorDataError,
                    "param error, target user is idle and choose user is idle");
            ThreeKingdomDefendFormation chooseFormation = ThreeKingdomFormationService.instance
                    .findUserFormation(formations, request.chooseNodeId);
            if (chooseFormation == null) {
                int island = ThreeKingdomNodeManager.instance.getIslandId(request.chooseNodeId);
                Assertion.isTrue(ThreeKingdomFormationService.instance.getDefFormationCount(formations) < conf.getPeopleMax(),
                        RPCErrorType.ErrorTKSetDefNodeLimit, "act %d alliace %d set def node limit", request.actId, request.alliId);
                Assertion.isTrue(ThreeKingdomFormationService.instance.getDefFormationCount(formations, island) < GlobalConf.instance.getTkGVGAreaDefneceLimit(),
                        RPCErrorType.ErrorTKSetDefNodeIslandLimit, "act %d alliace %d set def node limit",
                        request.actId, request.alliId);
                targetFormation.setNodeId(request.chooseNodeId);
                ThreeKingdomFormationService.instance.updateDefFormation(targetFormation);
                ThreeKingdomFormationLog log = new ThreeKingdomFormationLog(request.alliId, request.actId,
                        request.userId, ThreeKingdomWarlog.SetPrepareNode);
                log.setNodeId(ThreeKingdomDefendFormation.IDLE);
                log.setNewNodeId(request.chooseNodeId);
                log.setFormationUserId(targetFormation.getUserId());
                ThreeKingdomCenterService.instance.create(log);
                ThreeKingdomPrepareNode node = ThreeKingdomNodeManager.instance.findPrepareNode(request.alliId, request.actId, request.chooseNodeId);
                if (node.getItemId() > 0) {
                    resp.itemId = node.getItemId();
                    resp.itemUserId = node.getItemUserId();
                    
                    int type = ThreeKingdomMailType.RepatriateItem2.id();
                    ThreeKingdomRetreatItem item = new ThreeKingdomRetreatItem(request.actId, node.getItemUserId(),
                    		node.getItemId(), request.fromServerId, type);
                    item.setNodeId(node.getNodeId());
                    ThreeKingdomUserInfo tkUserInfo = ThreeKingdomActCenterManager.instance.findUser(request.userId);
                    if (tkUserInfo != null) {
                        item.setOperateUserName(tkUserInfo.getName());
                    }
                    ThreeKingdomCenterService.instance.create(item);
                    
                    node.setItemId(0);
                    node.setItemUserId(0);
                    ThreeKingdomNodeManager.instance.update(node);
                }
            } else {
                targetFormation.setNodeId(request.chooseNodeId);
                chooseFormation.setNodeId(ThreeKingdomDefendFormation.IDLE);
                ThreeKingdomFormationService.instance.updateDefFormation(chooseFormation);
                ThreeKingdomFormationService.instance.updateDefFormation(targetFormation);
                ThreeKingdomFormationLog log = new ThreeKingdomFormationLog(request.alliId, request.actId,
                        request.userId, ThreeKingdomWarlog.SetPrepareNode);
                log.setNodeId(ThreeKingdomDefendFormation.IDLE);
                log.setNewNodeId(request.chooseNodeId);
                log.setFormationUserId(chooseFormation.getUserId());
                ThreeKingdomCenterService.instance.create(log);
            }
        }

        resp.nodes = ThreeKingdomFormationService.instance.getDefNodeView(request.alliId, request.actId);
        resp.idles = ThreeKingdomFormationService.instance.getIdleDefFormation(request.alliId, request.actId);
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTKMovePrepareIsland.Response tkMovePrepareIsland(RequestContext context,
            RPCTKMovePrepareIsland.Request request) {
        Assertion.isTrue(request.chief, RPCErrorType.ErrorTKPermissionDenied, "act %d user %d permission denied",
                request.actId, request.userId);
        List<ThreeKingdomDefendFormation> formations = ThreeKingdomFormationService.instance
                .findDefFormations(request.alliId, request.actId);
        for (int i = 0; i < ThreeKingdomActivityConf.CELL_COUNT; i++) {
            int nodeId1 = ThreeKingdomNodeManager.toNodeId(request.islandId1 - 1, i);
            int nodeId2 = ThreeKingdomNodeManager.toNodeId(request.islandId2 - 1, i);
            ThreeKingdomDefendFormation fa1 = ThreeKingdomFormationService.instance.findUserFormation(formations,
                    nodeId1);
            ThreeKingdomDefendFormation fa2 = ThreeKingdomFormationService.instance.findUserFormation(formations,
                    nodeId2);
            if (fa1 != null) {
                fa1.setNodeId(nodeId2);
                ThreeKingdomFormationService.instance.updateDefFormation(fa1);
            }
            if (fa2 != null) {
                fa2.setNodeId(nodeId1);
                ThreeKingdomFormationService.instance.updateDefFormation(fa2);
            }
            ThreeKingdomNodeManager.instance.exchangeNodeItem(request.alliId, request.actId, nodeId1, nodeId2);
        }
        ThreeKingdomFormationLog log = new ThreeKingdomFormationLog(request.alliId, request.actId, request.userId,
                ThreeKingdomWarlog.MoveIsland);
        log.setIslandId1(request.islandId1);
        log.setIslandId2(request.islandId2);
        ThreeKingdomCenterService.instance.create(log);
        RPCTKMovePrepareIsland.Response resp = new RPCTKMovePrepareIsland.Response();
        resp.nodes = ThreeKingdomFormationService.instance.getDefNodeView(request.alliId, request.actId);
        resp.idles = ThreeKingdomFormationService.instance.getIdleDefFormation(request.alliId, request.actId);
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTKQueryDefFormation.Response tkQueryDefFormation(RequestContext context,
            RPCTKQueryDefFormation.Request request) {
        RPCTKQueryDefFormation.Response resp = new RPCTKQueryDefFormation.Response();
        resp.nodes = ThreeKingdomFormationService.instance.getDefNodeView(request.alliId, request.actId);
        resp.idles = ThreeKingdomFormationService.instance.getIdleDefFormation(request.alliId, request.actId);
        resp.allis = ThreeKingdomCenterService.instance.findNextWarAlliance(request.alliId, request.actId);
        resp.inspire = ThreeKingdomCenterService.instance.findTKInspire(request.actId, request.alliId).getBuffInProgressLevel();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKInspire.Response inspire(RequestContext context, RPCTKInspire.Request request) {
        RPCTKInspire.Response resp = new RPCTKInspire.Response();
        ThreeKingdomCenterService.instance.tryUpdate(request.viewUser, request.viewAlli);
        long userId = request.userId;
        long actId = request.actId;
        long allianceId = request.allianceId;
        int coin = request.coin;
        WorldAllianceLockManager.instance.lockAlliance(allianceId);
        ThreeKingdomInspire inspire = ThreeKingdomCenterService.instance.findTKInspire(actId, allianceId);
        Assertion.notNull(inspire, RPCErrorType.ErrorDataError, "inspire not init");
        int now = Time.nowInt();
        Assertion.isTrue(TKGVGConfManager.getInstance().canInspire(inspire.getInspireCount()), RPCErrorType.ErrorDataError, "inspire max count");
        int cost = TKGVGConfManager.getInstance().getInspireCost(inspire.getInspireCount());
        int honor = TKGVGConfManager.getInstance().getInspireHonor(inspire.getInspireCount());
        Assertion.isTrue(coin >= cost, RPCErrorType.ErrorNotEnoughMojo, "actId %d allianceId %d userId %d honor %d cost %d", 
                actId, allianceId, userId, coin, cost);
        inspire.setLastInspireTime(now);
        inspire.setInspireCount(inspire.getInspireCount() + 1);
        List<Integer> buffInProgress = inspire.getBuffInProgress();
        RandomElementFactory<Integer> fac = new RandomElementFactory<>();
        for (int i = 0; i < buffInProgress.size(); i++) {
            TKGVGInspireConf conf = ConfigManager.getInstance().getTKGVGInspireConfMap().get(i + 1);
            fac.add(i, conf.getHeavy());
        }
        int turn = inspire.getInspireCount() / 8 + 1;
        int tcount = inspire.getInspireCount() % 8;
        int index = -1;
        if (tcount == 6 && buffInProgress.get(6) < turn) {
            index = 6;
        } else if (tcount == 7 && buffInProgress.get(7) < turn) {
            index = 7;
        } else {
            for (int i = 0; i < 100; i++) {
                // 尝试100次
                index = fac.get();
                if ((index == 6 || index == 7) && buffInProgress.get(index) >= turn) {
                    // 特殊属性判断每8次只能出现1次6和1次7
                    index = -1;
                    continue;
                }
                break;
            }
        }
        Assertion.isTrue(index != -1, RPCErrorType.ErrorDataError, "inspire generate effect error!");
        buffInProgress.set(index, buffInProgress.get(index) + 1);
        ThreeKingdomCenterService.instance.update(inspire);
        ThreeKingdomUserActScore userActScore = ThreeKingdomCenterService.instance.findOrCreateUserActScore(actId, userId, request.fromServerId);
        userActScore.addScore(honor);
        ThreeKingdomCenterService.instance.update(userActScore);
        resp.innerReq = request;
        resp.pay = cost;
        resp.honor = honor;
        resp.canInspire = TKGVGConfManager.getInstance().canInspire(inspire.getInspireCount());
        resp.cost = TKGVGConfManager.getInstance().getInspireCost(inspire.getInspireCount());
        resp.inspireIndex = index+1;
        TKGVGInspireConf conf = ConfigManager.getInstance().getTKGVGInspireConfMap().get(index + 1);
        TKGVGBreakConf dConf = ConfigManager.getInstance().getTKGVGBreakConfMap().get(index + 1);
        ViewTKInspireEffect effect = new ViewTKInspireEffect();
        effect.id = conf.getId();
        effect.msg = conf.getText();
        effect.level = inspire.getBuffInProgress().get(index);
        effect.destroyLevel = inspire.getDebuffInProgressLevel(allianceId, index);
        effect.value = conf.getLvValue() * effect.level;
        effect.destroyValue = dConf.getLvValue() * effect.destroyLevel;
        resp.effect = effect;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKBreak.Response destory(RequestContext context, RPCTKBreak.Request request) {
        RPCTKBreak.Response resp = new RPCTKBreak.Response();
        ThreeKingdomCenterService.instance.tryUpdate(request.viewUser, request.viewAlli);
        long actId = request.actId;
        long allianceId = request.allianceId;
        long targetAllianceId = request.targetAllianceId;
        long warId = request.warId;
        WorldAllianceLockManager.instance.lockAlliances(allianceId, targetAllianceId);
        ThreeKingdomInspire inspire = ThreeKingdomCenterService.instance.findTKInspire(actId, targetAllianceId);
        Assertion.notNull(inspire, RPCErrorType.ErrorDataError, "inspire not init");
        List<ThreeKingdomWarRealm> matches = ThreeKingdomCenterService.instance.findWarRealmsByWarId(warId);
        boolean hasTarget = false;
        for (ThreeKingdomWarRealm m : matches) {
            if (m.getAttAllianceId() == targetAllianceId) {
                hasTarget = true;
                break;
            }
        }
        Assertion.isTrue(hasTarget, RPCErrorType.ErrorDataError, "target alliance error war_id %d target alliance %d", warId, targetAllianceId);
        List<Integer> debuffInProgress = inspire.getDebuffInProgress().get(allianceId);
        Assertion.notNull(debuffInProgress, RPCErrorType.ErrorDataError, "inspire debuff init error");
        RandomElementFactory<Integer> fac = new RandomElementFactory<>();
        for (int i = 0; i < debuffInProgress.size(); i++) {
            TKGVGBreakConf conf = ConfigManager.getInstance().getTKGVGBreakConfMap().get(i + 1);
            fac.add(i, conf.getHeavy());
        }
        int turn = inspire.getDebuffInProgressLevel() / 8 + 1;
        int tcount = inspire.getDebuffInProgressLevel() % 8;
        int index = -1;
        if (tcount == 6 && debuffInProgress.get(6) < turn) {
            index = 6;
        } else if (tcount == 7 && debuffInProgress.get(7) < turn) {
            index = 7;
        } else {
            for (int i = 0; i < 100; i++) {
                // 尝试100次
                index = fac.get();
                if ((index == 6 || index == 7) && debuffInProgress.get(index) >= turn) {
                    // 特殊属性判断每8次只能出现1次6和1次7
                    index = -1;
                    continue;
                }
                break;
            }
        }

        Assertion.isTrue(index != -1, RPCErrorType.ErrorDataError, "inspire break generate effect error!");
        debuffInProgress.set(index, debuffInProgress.get(index) + 1);
        ThreeKingdomCenterService.instance.update(inspire);
        
        ThreeKingdomAlliInfo alli = ThreeKingdomActCenterManager.instance.findAlli(allianceId);
        ThreeKingdomUserInfo user = ThreeKingdomActCenterManager.instance.findUser(request.userId);
        ThreeKingdomAlliInfo targetAlli = ThreeKingdomActCenterManager.instance.findAlli(targetAllianceId);
        long userId = request.viewUser!=null?request.viewUser.id:0;
        ThreeKingdomCenterService.instance.logBreak(actId, warId, allianceId, 1, targetAlli, user.getName(), index + 1, userId);
        ThreeKingdomCenterService.instance.logBreak(actId, warId, targetAllianceId, 2, alli, null, index + 1, userId);
        
        resp.innerReq = request;
        TKGVGInspireConf conf = ConfigManager.getInstance().getTKGVGInspireConfMap().get(index + 1);
        TKGVGBreakConf dConf = ConfigManager.getInstance().getTKGVGBreakConfMap().get(index + 1);
        ViewTKInspireEffect effect = new ViewTKInspireEffect();
        effect.id = conf.getId();
        effect.msg = conf.getText();
        effect.destroyLevel = debuffInProgress.get(index);
        effect.destroyValue = dConf.getLvValue() * effect.destroyLevel;
        resp.effect = effect;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKTurnNode.Response tkTurnNode(RequestContext context,RPCTKTurnNode.Request request) {
    	long warId = request.warId;
    	long allianceId = request.alliId;
    	long defendAllianceId = request.defendAlliId;
    	int nodeId = request.nodeId;
    	
    	
    	ThreeKingdomWarRealm warRealm  = ThreeKingdomCenterService.instance.findWarRealmByAllianceId(warId, allianceId);
    	Assertion.notNull(warRealm, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d realm is null",
                warId, defendAllianceId,nodeId);
    	ThreeKingdomDefendFormation fa = ThreeKingdomFormationService.instance.findUserFormation(request.alliId,
    			request.actId, request.userId);
    	Assertion.notNull(fa, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d user %d formation is null",
                warId, defendAllianceId,nodeId,request.userId);
        Assertion.isTrue(ThreeKingdomNodeManager.instance.hasDefendNode(warId, request.userId), RPCErrorType.ErrorDataError, "war %d  user %d formation not on node", warId,
                request.userId);
    	WorldTKWar worldTkWar = WorldTKWarManager.instance.getWarWrite(warRealm.getId());
    	Assertion.notNull(worldTkWar, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d worldTkWar is null",
                warId, defendAllianceId,nodeId);
    	worldTkWar.lock();
    	ThreeKingdomWarNode node = ThreeKingdomNodeManager.instance.findNodeById(warRealm.getId(), defendAllianceId, nodeId);
    	Assertion.notNull(node, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d is null",
                warId, defendAllianceId,nodeId);
    	Assertion.isTrue(node.getNodeOpen() == 0, RPCErrorType .ErrorDataError, "war %d defendAllianceId %d node %d is opened",
                warId, defendAllianceId,nodeId);
    	
    	ThreeKingdomWarUser warUser = ThreeKingdomWarUserManager.instance.findUser(request.userId, warId);
    	Assertion.notNull(warUser, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d warusr %d is null",warId, defendAllianceId,request.userId);
    	Assertion.isFalse(warUser.getNewSoliders().isEmpty(),  RPCErrorType.ErrorDataError, "war %d defendAllianceId %d warusr %d curSoliders null",warId, defendAllianceId,request.userId);

    	int islandId = ThreeKingdomNodeManager.instance.getIslandId(nodeId);
    	
    	boolean preIslandDestroy = ThreeKingdomNodeManager.instance.checkPreIslandDestroy(warId, warRealm.getId(), defendAllianceId, islandId);
    	Assertion.isTrue(preIslandDestroy, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d pre island %d not destroy",warRealm.getId(),defendAllianceId,islandId);
    	
    	List<ThreeKingdomWarNode> allIslandNodes = ThreeKingdomNodeManager.instance.getNodesByIslandId(warRealm.getId(), defendAllianceId, islandId);
    	boolean allNodeClosed = true;
    	for(ThreeKingdomWarNode n : allIslandNodes) {
    		if(n.getNodeOpen() == 1) {
    			allNodeClosed = false;
    			break;
    		}
    	}
    	
    	if(allNodeClosed) {
    		Assertion.isTrue(ThreeKingdomNodeManager.instance.getCellId(nodeId) >= 0 && ThreeKingdomNodeManager.instance.getCellId(nodeId) <= 3,
    				"war %d defendAllianceId %d node %d not front",RPCErrorType.ErrorTkNotFrontNode, warId, defendAllianceId,nodeId);
    	}
    	
    	//判断当前岛是否都攻破
    	boolean allIslandNodesBreaked = true;
    	if(warUser.getOperateNodeId() > 0 && ThreeKingdomNodeManager.instance.getIslandId((int)(warUser.getOperateNodeId()%1000)) != islandId ) {
    		List<ThreeKingdomWarNode> islandNodes = ThreeKingdomNodeManager.instance.getNodesByIslandId(warRealm.getId(), warUser.getOperateNodeId()/1000, ThreeKingdomNodeManager.instance.getIslandId((int)(warUser.getOperateNodeId()%1000)));
    		for(ThreeKingdomWarNode n : islandNodes) {
    			if(n.getWinUserId() == 0) {
    				allIslandNodesBreaked = false;
    				break;
    			}
    		}
    		
    		Assertion.isTrue(allIslandNodesBreaked, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d cant operte otherIsland",
                    warId, defendAllianceId,nodeId);
    	}
    	
    	List<Integer> nearNodeList = ThreeKingdomNodeManager.instance.getNearNodeIdList(nodeId);
    	boolean canTurn = true;
    	for(Integer nearNodeId : nearNodeList) {
    		ThreeKingdomWarNode warNode = ThreeKingdomNodeManager.instance.findNodeById(warRealm.getId(),defendAllianceId ,nearNodeId);
    		if(warNode != null && warNode.getNodeOpen() == 1 && warNode.getWinUserId() == 0) {
    			canTurn = false;
    		}
    	}
    	
    	Assertion.isTrue(canTurn, RPCErrorType.ErrorTKNodeBeenAttacked,"war %d defendAllianceId %d cant turn node %d",
                warId, defendAllianceId,nodeId );
    	
    	node.setNodeOpen(1);
    	if(node.getNewSoliders() == null || node.getNewSoliders().isEmpty()) {
    		node.setWinUserId(request.userId);
        	node.setWinAlliId(request.alliId);
        	
        	ThreeKingdomLuckyDice dice = ThreeKingdomNodeManager.instance.findLuckyDiceByNode(warRealm.getId(), defendAllianceId, nodeId);
        	if(dice != null) {
        		dice.setDropUserId(request.userId);
        		dice.setDropTime(Time.nowInt());
        		
        		ThreeKingdomCenterService.instance.updateDice(dice);
        	}
    	}
    	
    	warUser.setOperateNodeId(defendAllianceId * 1000 + nodeId);
    	ThreeKingdomWarUserManager.instance.update(warUser);
    	
    	RPCTKTurnNode.Response resp = new RPCTKTurnNode.Response();
    	
    	ViewTKWarFormation viewTKWarFormation = new ViewTKWarFormation();
    	
    	//处理地雷道具
    	ThreeKingdomActivityConf activityConf = ThreeKingdomCenterService.instance.getConf(request.actId);
    	int score = 0;
    	if(node.getItemId() == GlobalType.tkMineItem.id()) {
    		viewTKWarFormation.itemBuffs = Lists.newArrayList();
    		viewTKWarFormation.itemBuffs.add(GlobalType.tkMineItem.id());
    		TKItemConf itemConf = ConfigManager.getInstance().getTKItemConfMap().get(GlobalType.tkMineItem.id());
    		List<Integer> itemEffects = itemConf.getEffect();
    		double rate = itemEffects.get(0) * 0.001d;
    		int minDead = itemEffects.get(1);
    		int maxDead = itemEffects.get(2);
    		Map<Integer, Integer> soldiers = warUser.getNewSoliders();
    		
    		int totalPop = WarriorConfManager.getInstance().getWarriorPopulation(soldiers);
    		int deadPop = (int)(totalPop * rate);
    		if(deadPop < minDead) {
    			deadPop = minDead;
    		}
    		if(totalPop <= minDead) {
    			deadPop = totalPop;
    		}
    		if(deadPop >= maxDead) {
    			deadPop = maxDead;
    		}
    		double finalRate = deadPop * 1d / totalPop;
    		Map<Integer, Integer> finalSoldiers = Maps.newHashMap();
    		Map<Integer, Integer> deadSoldiers = Maps.newHashMap();
    		LoggerService.debug("turnNode triger tkMineItem totalPop :{} minDead :{}, deadPop: {}",totalPop,minDead,deadPop);
    		for(Entry<Integer, Integer> soldierEntry : soldiers.entrySet()) {
    			if((GlobalType.isTitan(soldierEntry.getKey()) || GlobalType.isFighter(soldierEntry.getKey())) && totalPop > minDead) {
    				finalSoldiers.put(soldierEntry.getKey(), soldierEntry.getValue());
    				continue;
    			}
    			int count = (int)Math.ceil((soldierEntry.getValue() * (1-finalRate)));
    			if(count > 0) {
    				finalSoldiers.put(soldierEntry.getKey(), count);
    			}
    			deadSoldiers.put(soldierEntry.getKey(), soldierEntry.getValue() - count);
    		}
    		
    		warUser.setNewSoliders(finalSoldiers);
    		ThreeKingdomWarUserManager.instance.update(warUser);
    		resp.curSoldiers = GameUtility.convertMapToIntList(warUser.getNewSoliders());
    		resp.deadSoldiers = GameUtility.convertMapToIntList(deadSoldiers);
    		score += itemConf.getPoints();
    		if(warUser.getNewSoliders().isEmpty()) {
    			warUser.setWinCount(0);
    		}
    		
    		int attackerLostPower = WarriorConfManager.getInstance().getWarriorPower(deadSoldiers);
    		boolean isAttackerWin = !warUser.getNewSoliders().isEmpty();
    		ThreeKingdomCenterService.instance.threeKingdomMineBattleLog(request.warId,request.nodeId,request.userId,defendAllianceId,deadPop,isAttackerWin,attackerLostPower,node.getItemUserId());
    		
    	}
    	
    	viewTKWarFormation.nodeOpen = node.getNodeOpen();
    	viewTKWarFormation.fail = node.getWinUserId() == 0;
    	
    	score += activityConf.getEmptyHonorPoint();
    	ThreeKingdomUserActScore userActScore = ThreeKingdomCenterService.instance.findThreeKingdomUserActScore(request.actId, request.userId);
    	userActScore.addScore(score);
    	ThreeKingdomCenterService.instance.update(userActScore);
    	ThreeKingdomCenterService.instance.updateWarNode(node);
    	
    	ThreeKingdomLuckyDice luckyDice = ThreeKingdomNodeManager.instance.findLuckyDiceByNode(warRealm.getId(), defendAllianceId, nodeId);
    	if(luckyDice != null) {
    		ViewTKLuckyDice viewTKLuckyDice = luckyDice.toView();
    		viewTKWarFormation.luckyDice = viewTKLuckyDice;
    	}
    	
    	List<Long> atkMemberList = warRealm.getAtkMemberList();
        if(!atkMemberList.contains(request.userId)) {
        	atkMemberList.add(request.userId);
        	warRealm.setAtkMemberList(atkMemberList);
        	warRealm.setAtkMemberCount(warRealm.getAtkMemberCount() + 1);
        }
    	
    	int nodeScore = activityConf.getPoint();
    	int extraScore = activityConf.getExtraPoint();
    	int baseDestroyScore = activityConf.getCenterBreakPoint();
    	
        if(islandId == 0 && node.getWinUserId() > 0) {
        	boolean islandDestroied = ThreeKingdomNodeManager.instance.checkIslandDestroy(warRealm.getId(), defendAllianceId, islandId);
        	if(islandDestroied) {
        		ThreeKingdomBaseDestroyLog baseDestroyLog = new ThreeKingdomBaseDestroyLog();
        		ThreeKingdomAlliInfo attAlli = ThreeKingdomActCenterManager.instance.findAlli(allianceId);
        		ThreeKingdomAlliInfo defAlli = ThreeKingdomActCenterManager.instance.findAlli(defendAllianceId);
        		
        		baseDestroyLog.setWarId(warId);
        		baseDestroyLog.setAttAlliName(attAlli.getShortName());
        		baseDestroyLog.setAttServerId(attAlli.getServerId());
        		baseDestroyLog.setDefAlliName(defAlli.getShortName());
        		baseDestroyLog.setDefServserId(defAlli.getServerId());
        		baseDestroyLog.setBattleTime(Time.nowInt());
        		baseDestroyLog.setScore(activityConf.getCenterBreakPoint());
        		
        		ThreeKingdomCenterService.instance.createBaseDestroyLog(baseDestroyLog);
        	}
        	ThreeKingdomWarCenterManager.instance.refreshAllRealmScore(warRealm, nodeScore, extraScore, baseDestroyScore);
        	
        }else {
        	ThreeKingdomWarCenterManager.instance.refreshScore(warRealm,allianceId,nodeScore,extraScore,baseDestroyScore);
        }
        List<ThreeKingdomBattleLog> alliBattleLogs = ThreeKingdomCenterService.instance.findThreeKingdomBattleLogs(warId, allianceId, defendAllianceId);
        ThreeKingdomCenterService.instance.checkAllIslandDestroyed(warRealm, allianceId, defendAllianceId, alliBattleLogs);
        
        resp.userId = request.userId;
        resp.innerReq = request;
        resp.warFormation = viewTKWarFormation;
        resp.score = score;
        resp.power = warUser.getPower();
        resp.realmScore = warRealm.getAtkScore();
        return resp;
    }
    
    
    @RPCMethodAnnotation(auth = false)
    public RPCTKWarSetTroop.Response tkWarSetTroop(RequestContext context, RPCTKWarSetTroop.Request request) {
        long userId = request.userId;
        long alliId = request.viewAlli.id;
        long warId = request.warId;

        WorldTKWarManager.instance.getWarWrite(warId);

        ThreeKingdomWarUser warUser = ThreeKingdomWarUserManager.instance.findUser(userId, warId);
        Assertion.isNull(warUser, RPCErrorType.ErrorValleyHaveSetTroop, "user have set troop : %d", request.userId);
        
        ThreeKingdomDefendFormation fa = ThreeKingdomFormationService.instance.findUserFormation(request.alliId,
    			request.actId, request.userId);
    	Assertion.notNull(fa, RPCErrorType.ErrorDataError, "war %d user %d formation is null",
                warId, request.userId);

        Assertion.isTrue(ThreeKingdomNodeManager.instance.hasDefendNode(warId, userId), RPCErrorType.ErrorDataError, "war %d  user %d formation not on node", warId, userId);

        
        warUser = new ThreeKingdomWarUser();
        warUser.setWarId(request.warId);
        warUser.setUserId(userId);
        warUser.setAllianceId(alliId);
        warUser.setOldSoliders(GameUtility.convertIntListToMap(request.soldiers));
        warUser.setNewSoliders(GameUtility.convertIntListToMap(request.soldiers));
        warUser.setTechs(request.techs);
        warUser.setServerId(request.fromServerId);
        warUser.setTitanBattleInfo(request.titanBattleInfo);
        warUser.setTitanSkinInfo(request.titanSkinInfo);
        warUser.setBuffList(request.buffList);
        warUser.setTitanPowerList(request.titanPowerList);
        warUser.setFighterPower(request.fighterPower);
        warUser.setFighterBattleInfo(request.fighterBattleInfo);
        warUser.setFighterAdvanceLevel(request.fighterAdvanceLevel);
        warUser.setFighterSkinGid(request.fighterSkinGid);

        ThreeKingdomWar war = ThreeKingdomWarCenterManager.instance.findWar(warId);
        warUser.setActivityId(war.getActId());
        ThreeKingdomWarUserManager.instance.create(warUser);

        RPCTKWarSetTroop.Response resp = new RPCTKWarSetTroop.Response();
        resp.allSoldiers = request.soldiers;
        resp.userId = request.userId;
        resp.buffList = request.buffList;
        ThreeKingdomInspire inspire = ThreeKingdomCenterService.instance.findTKInspire(war.getActId(), alliId);
        if(inspire != null) {
        	resp.inspire = inspire.getBuffActiveLevel();
        }
        ThreeKingdomActivityConf activityConf = ThreeKingdomCenterService.instance.getConf(request.actId);
        resp.spyCount = warUser.getSpyCount();
        resp.spyTotalTimes = activityConf.getSpyCount();
        resp.spyNeed = activityConf.getSpyNeed(warUser.getSpyCount() + 1);
        resp.power = warUser.getPower();;
        return resp;
    }

    @RPCMethodAnnotation(auth = false, noReturn = true)
    public RPCTKWarAttack.Response tkWarAttack(RequestContext context, RPCTKWarAttack.Request request) {
        ThreeKingdomCenterService.instance.checkAttack(request);
        
        long warId = request.warId;
    	long defendAllianceId = request.defendAllianceId;
    	int nodeId = request.nodeId;
        List<ThreeKingdomWarRealm> warRealms = ThreeKingdomCenterService.instance.queryWarRealmList(warId);
    	ThreeKingdomWarRealm warRealm = null;
    	for(ThreeKingdomWarRealm realm : warRealms) {
    		if(realm.getAttAllianceId() == request.alliId) {
    			warRealm = realm;
    		}
    	}
    	ThreeKingdomDefendFormation fa = ThreeKingdomFormationService.instance.findUserFormation(request.alliId,
    			request.actId, request.userId);
    	Assertion.notNull(fa, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d user %d formation is null",
                warId, defendAllianceId,nodeId,request.userId);
        Assertion.isTrue(ThreeKingdomNodeManager.instance.hasDefendNode(warId, request.userId), RPCErrorType.ErrorDataError, "war %d  user %d formation not on node", warId,
                request.userId);
    	
    	Assertion.notNull(warRealm, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d realm is null",
                warId, defendAllianceId,nodeId);
    	WorldTKWar worldTkWar = WorldTKWarManager.instance.getWarWrite(warRealm.getId());
    	Assertion.notNull(worldTkWar, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d worldTkWar is null",
                warId, defendAllianceId,nodeId);
    	worldTkWar.lock();
    	ThreeKingdomWarNode node = ThreeKingdomNodeManager.instance.findNodeById(warRealm.getId(), defendAllianceId, nodeId);
        Assertion.isTrue(node.getWinUserId() == 0, RPCErrorType.ErrorDataError, "user %d war %d have been attacked node %d", request.userId, warId, nodeId);
        Assertion.isTrue(node.getLastAttackTime() + 2*Time.Second < Time.nowLong(), RPCErrorType.ErrorTKNodeBeenAttacked, "user %d war %d have been attacked node %d", request.userId, warId, nodeId);
        node.setLastAttackTime(Time.nowLong());
        ThreeKingdomCenterService.instance.updateWarNode(node);
        int islandId = ThreeKingdomNodeManager.instance.getIslandId(request.nodeId);
        boolean preIslandDestroy = ThreeKingdomNodeManager.instance.checkPreIslandDestroy(warId, warRealm.getId(), defendAllianceId, islandId);
    	Assertion.isTrue(preIslandDestroy, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d pre island %d not destroy",warRealm.getId(),defendAllianceId,islandId);
    	List<ThreeKingdomWarNode> allIslandNodes = ThreeKingdomNodeManager.instance.getNodesByIslandId(warRealm.getId(), defendAllianceId, islandId);
    	boolean allNodeClosed = true;
    	for(ThreeKingdomWarNode n : allIslandNodes) {
    		if(n.getNodeOpen() == 1) {
    			allNodeClosed = false;
    			break;
    		}
    	}
    	
    	if(allNodeClosed) {
    		Assertion.isTrue(ThreeKingdomNodeManager.instance.getCellId(nodeId) >= 0 && ThreeKingdomNodeManager.instance.getCellId(nodeId) <= 3,
    				"war %d defendAllianceId %d node %d not front",RPCErrorType.ErrorTkNotFrontNode, warId, defendAllianceId,nodeId);
    	}
    	
    	ThreeKingdomWarUser warUser = ThreeKingdomWarUserManager.instance.findUser(request.userId, warId);
    	Assertion.notNull(warUser, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d warusr %d is null",warId, defendAllianceId,request.userId);
    	//判断当前岛是否都攻破
    	boolean allIslandNodesBreaked = true;
    	if(warUser.getOperateNodeId() > 0 && ThreeKingdomNodeManager.instance.getIslandId((int)(warUser.getOperateNodeId()%1000)) != islandId ) {
    		List<ThreeKingdomWarNode> islandNodes = ThreeKingdomNodeManager.instance.getNodesByIslandId(warRealm.getId(), warUser.getOperateNodeId()/1000, ThreeKingdomNodeManager.instance.getIslandId((int)(warUser.getOperateNodeId()%1000)));
    		for(ThreeKingdomWarNode n : islandNodes) {
    			if(n.getWinUserId() == 0) {
    				allIslandNodesBreaked = false;
    				break;
    			}
    		}
    		
    		Assertion.isTrue(allIslandNodesBreaked, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d cant operte otherIsland",
                    warId, defendAllianceId,nodeId);
    	}
    	
    	
    	warUser.setOperateNodeId(defendAllianceId * 1000 + nodeId);
        
        ScheduleEventManager.instance.submit(new ThreeKingdomWarFightEvent(request));

        RPCTKWarAttack.Response resp = new RPCTKWarAttack.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKUseItem.Response tkWarUseItem(RequestContext context, RPCTKUseItem.Request request) {
    	RPCTKUseItem.Response resp = new RPCTKUseItem.Response();
        ThreeKingdomCenterService.instance.findOrCreateUserActScore(request.actId, request.userId, request.fromServerId);
        ThreeKingdomCenterService.instance.useItem(request.userId, request.itemId, request.level, request.actId, request.nodeId, request.alliId, request.warId == null ? 0 : request.warId,
                request.fromServerId);
        
        ThreeKingdomPrepareNode prepareNode = ThreeKingdomNodeManager.instance.findPrepareNode(request.alliId, request.actId, request.nodeId);
        ViewTKPrepareNode view = new ViewTKPrepareNode();
        List<ThreeKingdomDefendFormation> formations = ThreeKingdomFormationService.instance
                .findDefFormations(request.alliId, request.actId);
        ThreeKingdomDefendFormation f = ThreeKingdomFormationService.instance.findUserFormation(formations, prepareNode.getNodeId());
        if (f != null) {
            view.fa = ThreeKingdomFormationService.instance.getDefFormationView(f);
        }
        if (prepareNode.getItemId() > 0) {
            view.itemBuffs = Lists.newArrayList(prepareNode.getItemId());
            view.itemUserId = prepareNode.getItemUserId();
            ThreeKingdomUserInfo userInfo = ThreeKingdomActCenterManager.instance.findUser(prepareNode.getItemUserId());
            if (userInfo != null) {
                view.name = userInfo.getName();
                view.icon = userInfo.getSystemIcon();
                view.customIcon = userInfo.getCustomIcon();
            }
        }
        resp.nodeInfo = view;
        resp.innerReq = request;
        resp.userId = request.userId;
        resp.nodeId = request.nodeId;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKItemRetreat.Response tkItemRetreat(RequestContext context, RPCTKItemRetreat.Request request) {
    	RPCTKItemRetreat.Response resp = new RPCTKItemRetreat.Response();
        ThreeKingdomCenterService.instance.itemRetreat(request.userId, request.itemId, request.actId, request.nodeId, request.alliId, request.warId == null ? 0 : request.warId,
                request.fromServerId);
        
        ThreeKingdomPrepareNode prepareNode = ThreeKingdomNodeManager.instance.findPrepareNode(request.alliId, request.actId, request.nodeId);
        ViewTKPrepareNode view = new ViewTKPrepareNode();
        List<ThreeKingdomDefendFormation> formations = ThreeKingdomFormationService.instance
                .findDefFormations(request.alliId, request.actId);
        ThreeKingdomDefendFormation f = ThreeKingdomFormationService.instance.findUserFormation(formations, prepareNode.getNodeId());
        if (f != null) {
            view.fa = ThreeKingdomFormationService.instance.getDefFormationView(f);
        }
        if (prepareNode.getItemId() > 0) {
            view.itemBuffs = Lists.newArrayList(prepareNode.getItemId());
            view.itemUserId = prepareNode.getItemUserId();
            ThreeKingdomUserInfo userInfo = ThreeKingdomActCenterManager.instance.findUser(prepareNode.getItemUserId());
            if (userInfo != null) {
                view.name = userInfo.getName();
                view.icon = userInfo.getSystemIcon();
                view.customIcon = userInfo.getCustomIcon();
            }
        }
        resp.nodeInfo = view;
        resp.innerReq = request;
        resp.userId = request.userId;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKSpy.Response tkSpy(RequestContext context, RPCTKSpy.Request request) {
        long userId = request.userId;
        long warId = request.warId;
        long alliId = request.alliId;
        long atkAlliId = request.atkAlliId;
        long actId = request.actId;
        List<ThreeKingdomWarRealm> warRealms = ThreeKingdomCenterService.instance.queryWarRealmList(warId);
        ThreeKingdomWarRealm warRealm = null;
        for(ThreeKingdomWarRealm realm : warRealms) {
            if(realm.getAttAllianceId() == atkAlliId) {
                warRealm = realm;
            }
        }
        Assertion.notNull(warRealm, RPCErrorType.ErrorDataError, "war %d atkAlliId %d realm is null",
                warId, atkAlliId);
        ThreeKingdomActivityConf activityConf = ThreeKingdomCenterService.instance.getConf(request.actId);
        ThreeKingdomWarUser warUser = ThreeKingdomWarUserManager.instance.findUser(userId, warId);
        Assertion.isTrue(warUser.getSpyCount() < request.count, RPCErrorType.ErrorTKSpyTimes, "count limit user : %d count : %d", userId, warUser.getSpyCount());
        int need = activityConf.getSpyNeed(warUser.getSpyCount() + 1);
        Assertion.isTrue(request.coinCount >= need, RPCErrorType.ErrorNoMoreSource, "user %d spy item not enough", userId);
        warUser.setSpyCount(warUser.getSpyCount() + 1);
        ThreeKingdomUserActScore actScore = ThreeKingdomCenterService.instance.findOrCreateUserActScore(actId, userId, warUser.getServerId());
        actScore.addScore(GlobalConf.instance.getTKGVGSpyScoreRate() * need);
        ThreeKingdomCenterService.instance.update(actScore);
        ThreeKingdomWarUserManager.instance.update(warUser);
        
        RPCTKSpy.Response resp = new RPCTKSpy.Response();
        
        ThreeKingdomWarNode node = ThreeKingdomNodeManager.instance.findNodeById(warRealm.getId(), alliId, request.nodeId);
        Assertion.isTrue(node.isOpen(), RPCErrorType.ErrorTKNodeNotOpen, "user %d war %d can not spy node %d", userId, warId, request.nodeId);
        Assertion.isTrue(node.getWinUserId() == 0 && node.isOpen(), RPCErrorType.ErrorTKNodeBeenAttacked, 
                "user %d war %d can not spy node %d", userId, warId, request.nodeId);
        
        ThreeKingdomUserInfo user = ThreeKingdomActCenterManager.instance.findUser(node.getDefUserId());
        ThreeKingdomAlliInfo alli = ThreeKingdomActCenterManager.instance.findAlli(node.getDefAlliId());
        Map<Integer, Integer> spyMap = ThreeKingdomCenterService.instance.findSpyInfo(warRealm.getId(), alliId);
        Assertion.isTrue(!spyMap.containsKey(request.nodeId), RPCErrorType.ErrorTKNodeBeenAttacked, "node have been spyed node %d", request.nodeId);
        ThreeKingdomSpyInfo info = ThreeKingdomCenterService.instance.createSpyInfo(node);
        resp.view = ThreeKingdomCenterService.instance.viewSpyActive(info, request.count, warUser.getSpyCount(), user,
                alli, actId, userId, activityConf.getSpyNeed(warUser.getSpyCount() + 1), node.getInheritCount(),
                ThreeKingdomNodeManager.instance.getFocusItemCount(warRealm.getId(), node.getDefAlliId(), ThreeKingdomNodeManager.instance.getIslandId(node.getNodeId())));
        resp.innerReq = request;
        resp.userId = userId;
        resp.addScore = GlobalConf.instance.getTKGVGSpyScoreRate() * need;
        resp.cost = need;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKGetBattleReport.Response getBattleReport(RequestContext context, RPCTKGetBattleReport.Request request) {

    	RPCTKGetBattleReport.Response resp = new RPCTKGetBattleReport.Response();
        ThreeKingdomBattleReport battleReport = ThreeKingdomCenterService.instance.findById(request.id);
        Assertion.notNull(battleReport, RPCErrorType.ErrorBattleRecordExpired, "battle report %d expired", request.id);
        BattleData data = null;
        try {
            data = MyMessagePack.getInstance().read(battleReport.getData(), BattleData.class);
        } catch (IOException e) {
            throw RPCExceptions.error(RPCErrorType.ErrorBattleRecordExpired);
        }
        resp.battleReport = data;
        return resp;
    }
    
    
    @RPCMethodAnnotation
    public RPCTKOpenLuckyDice.Response tkOpenLuckyDice(RequestContext context,RPCTKOpenLuckyDice.Request request) {
    	long warId = request.warId;
    	long allianceId = request.alliId;
    	long defendAllianceId = request.defendAlliId;
    	int nodeId = request.nodeId;
    	
    	List<ThreeKingdomWarRealm> warRealms = ThreeKingdomCenterService.instance.queryWarRealmList(warId);
    	ThreeKingdomWarRealm warRealm = null;
    	for(ThreeKingdomWarRealm realm : warRealms) {
    		if(realm.getAttAllianceId() == allianceId) {
    			warRealm = realm;
    		}
    	}
    	Assertion.notNull(warRealm, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d realm is null",
                warId, defendAllianceId,nodeId);
    	ThreeKingdomDefendFormation fa = ThreeKingdomFormationService.instance.findUserFormation(request.alliId,
    			request.actId, request.userId);
    	Assertion.notNull(fa, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d user %d formation is null",
                warId, defendAllianceId,nodeId,request.userId);
    	WorldTKWar worldTkWar = WorldTKWarManager.instance.getWarWrite(warRealm.getId());
    	Assertion.notNull(worldTkWar, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d worldTkWar is null",
                warId, defendAllianceId,nodeId);
    	worldTkWar.lock();
    	ThreeKingdomWarNode node = ThreeKingdomNodeManager.instance.findNodeById(warRealm.getId(), defendAllianceId, nodeId);
    	Assertion.notNull(node, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d is null",
                warId, defendAllianceId,nodeId);
    	
    	ThreeKingdomWarUser warUser = ThreeKingdomWarUserManager.instance.findUser(request.userId, warId);
    	Assertion.notNull(warUser, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d warusr %d is null",warId, defendAllianceId,request.userId);
    	Assertion.isFalse(warUser.getNewSoliders().isEmpty(),  RPCErrorType.ErrorDataError, "war %d defendAllianceId %d warusr %d curSoliders null",warId, defendAllianceId,request.userId);

    	ThreeKingdomLuckyDice luckyDice = ThreeKingdomNodeManager.instance.findLuckyDiceByNode(warRealm.getId(), defendAllianceId, nodeId);
    	Assertion.notNull(luckyDice, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d luckyDice %d is null",
                warRealm.getId(), defendAllianceId,nodeId);
    	Assertion.isTrue(luckyDice.getOpenUserId() == 0, RPCErrorType.ErrorTKNodeBeenAttacked, "war %d defendAllianceId %d luckyDice %d is already opend",warRealm.getId(), defendAllianceId,nodeId);
    	Assertion.isTrue(warUser.getOpenDiceCount() < GlobalConf.instance.getTkUserOpenDiceLimit(),RPCErrorType.ErrorDataError, "war %d defendAllianceId %d user %d opencount limit count %d ",warRealm.getId(), defendAllianceId,request.userId,warUser.getOpenDiceCount());
    	
    	List<Integer> buffGids = ThreeKingdomCenterService.instance.refreshDiceBuffs(luckyDice.getDiceGid());
    	luckyDice.setOpenUserId(request.userId);
    	luckyDice.setBuffGids(buffGids);
    	
    	ThreeKingdomCenterService.instance.updateDice(luckyDice);
    	int diceGid = luckyDice.getDiceGid();
    	TKDiceConf diceConf = ConfigManager.getInstance().getTkDiceConfMap().get(diceGid);
    	int score = diceConf.getDicePoint();
    	ThreeKingdomUserActScore userActScore = ThreeKingdomCenterService.instance.findThreeKingdomUserActScore(request.actId, request.userId);
    	userActScore.addScore(score);
    	warUser.setOpenDiceCount(warUser.getOpenDiceCount() + 1);
    	ThreeKingdomWarUserManager.instance.update(warUser);
    	ThreeKingdomCenterService.instance.update(userActScore);
    	ViewTKWarFormation viewTKWarFormation = new ViewTKWarFormation();
    	viewTKWarFormation.luckyDice = luckyDice.toView();
    	
    	RPCTKOpenLuckyDice.Response resp = new RPCTKOpenLuckyDice.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        resp.warFormation = viewTKWarFormation;
        resp.score = score;
        resp.openDiceCount = warUser.getOpenDiceCount();
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKRefreshLuckyDice.Response tkRefreshLuckyDice(RequestContext context,RPCTKRefreshLuckyDice.Request request) {
    	long warId = request.warId;
    	long allianceId = request.alliId;
    	long defendAllianceId = request.defendAlliId;
    	int nodeId = request.nodeId;
    	
    	List<ThreeKingdomWarRealm> warRealms = ThreeKingdomCenterService.instance.queryWarRealmList(warId);
    	ThreeKingdomWarRealm warRealm = null;
    	for(ThreeKingdomWarRealm realm : warRealms) {
    		if(realm.getAttAllianceId() == allianceId) {
    			warRealm = realm;
    		}
    	}
    	Assertion.notNull(warRealm, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d realm is null",
                warId, defendAllianceId,nodeId);
    	ThreeKingdomDefendFormation fa = ThreeKingdomFormationService.instance.findUserFormation(request.alliId,
    			request.actId, request.userId);
    	Assertion.notNull(fa, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d user %d formation is null",
                warId, defendAllianceId,nodeId,request.userId);
    	WorldTKWar worldTkWar = WorldTKWarManager.instance.getWarWrite(warRealm.getId());
    	Assertion.notNull(worldTkWar, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d worldTkWar is null",
                warId, defendAllianceId,nodeId);
    	worldTkWar.lock();
    	ThreeKingdomWarNode node = ThreeKingdomNodeManager.instance.findNodeById(warRealm.getId(), defendAllianceId, nodeId);
    	Assertion.notNull(node, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d is null",
                warId, defendAllianceId,nodeId);
    	
    	
    	ThreeKingdomWarUser warUser = ThreeKingdomWarUserManager.instance.findUser(request.userId, warId);
    	Assertion.notNull(warUser, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d warusr %d is null",warId, defendAllianceId,request.userId);

    	ThreeKingdomLuckyDice luckyDice = ThreeKingdomNodeManager.instance.findLuckyDiceByNode(warRealm.getId(), defendAllianceId, nodeId);
    	Assertion.notNull(luckyDice, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d luckyDice %d is null",
                warRealm.getId(), defendAllianceId,nodeId);
    	Assertion.isTrue(luckyDice.getOpenUserId() > 0, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d luckyDice %d is not opened",warRealm.getId(), defendAllianceId,nodeId);
    	int diceGid = luckyDice.getDiceGid();
    	TKDiceConf diceConf = ConfigManager.getInstance().getTkDiceConfMap().get(diceGid);
    	Assertion.isTrue(luckyDice.getRefreshCount() < diceConf.getFreshLimit(), RPCErrorType.ErrorDataError,"war %d defendAllianceId %d luckyDice %d refresh limit", warRealm.getId(), defendAllianceId,nodeId);
    	
    	List<Integer> buffGids = ThreeKingdomCenterService.instance.refreshDiceBuffs(luckyDice.getDiceGid());
    	luckyDice.setRefreshCount(luckyDice.getRefreshCount() + 1);
    	luckyDice.setOpenUserId(request.userId);
    	luckyDice.setBuffGids(buffGids);
    	
    	ThreeKingdomCenterService.instance.updateDice(luckyDice);
    	
    	
    	int score = diceConf.getFreshPoint();
    	ThreeKingdomUserActScore userActScore = ThreeKingdomCenterService.instance.findThreeKingdomUserActScore(request.actId, request.userId);
    	userActScore.addScore(score);
    	ThreeKingdomCenterService.instance.update(userActScore);
    	ViewTKWarFormation viewTKWarFormation = new ViewTKWarFormation();
    	viewTKWarFormation.luckyDice = luckyDice.toView();
    	
    	RPCTKRefreshLuckyDice.Response resp = new RPCTKRefreshLuckyDice.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        resp.warFormation = viewTKWarFormation;
        resp.score = score;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCTKSelectDiceBuff.Response tkSelectDiceBuff(RequestContext context,RPCTKSelectDiceBuff.Request request) {
    	long warId = request.warId;
    	long allianceId = request.alliId;
    	long defendAllianceId = request.defendAlliId;
    	int nodeId = request.nodeId;
    	int selectBuffGid = request.selectBuffGid;
    	long userId = request.userId;
    	
    	List<ThreeKingdomWarRealm> warRealms = ThreeKingdomCenterService.instance.queryWarRealmList(warId);
    	ThreeKingdomWarRealm warRealm = null;
    	for(ThreeKingdomWarRealm realm : warRealms) {
    		if(realm.getAttAllianceId() == allianceId) {
    			warRealm = realm;
    		}
    	}
    	Assertion.notNull(warRealm, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d realm is null",
                warId, defendAllianceId,nodeId);
    	ThreeKingdomDefendFormation fa = ThreeKingdomFormationService.instance.findUserFormation(request.alliId,
    			request.actId, request.userId);
    	Assertion.notNull(fa, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d user %d formation is null",
                warId, defendAllianceId,nodeId,request.userId);
    	WorldTKWar worldTkWar = WorldTKWarManager.instance.getWarWrite(warRealm.getId());
    	Assertion.notNull(worldTkWar, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d worldTkWar is null",
                warId, defendAllianceId,nodeId);
    	worldTkWar.lock();
    	ThreeKingdomWarNode node = ThreeKingdomNodeManager.instance.findNodeById(warRealm.getId(), defendAllianceId, nodeId);
    	Assertion.notNull(node, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d is null",
                warId, defendAllianceId,nodeId);
    	
    	ThreeKingdomWarUser warUser = ThreeKingdomWarUserManager.instance.findUser(request.userId, warId);
    	Assertion.notNull(warUser, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d warusr %d is null",warId, defendAllianceId,request.userId);
    	Assertion.isFalse(warUser.getNewSoliders().isEmpty(),  RPCErrorType.ErrorDataError, "war %d defendAllianceId %d warusr %d curSoliders null",warId, defendAllianceId,request.userId);

    	ThreeKingdomLuckyDice luckyDice = ThreeKingdomNodeManager.instance.findLuckyDiceByNode(warRealm.getId(), defendAllianceId, nodeId);
    	Assertion.notNull(luckyDice, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d luckyDice %d is null",
                warRealm.getId(), defendAllianceId,nodeId);
    	Assertion.isTrue(luckyDice.getOpenUserId() == userId, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d luckyDice %d is not yours %d ",warRealm.getId(), defendAllianceId,nodeId,luckyDice.getOpenUserId());
    	Assertion.isTrue(luckyDice.getSelectBuffGid() == 0, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d luckyDice %d is already selected %d ",warRealm.getId(), defendAllianceId,nodeId,luckyDice.getSelectBuffGid());
    	
    	List<Integer> buffGids = luckyDice.getBuffGids();
    	Assertion.isTrue(buffGids.contains(selectBuffGid), RPCErrorType.ErrorDataError, "war %d defendAllianceId %d luckyDice %d not contain selectGid ",warRealm.getId(), defendAllianceId,nodeId);
    	
    	
    	luckyDice.setSelectBuffGid(selectBuffGid);
    	ThreeKingdomCenterService.instance.updateDice(luckyDice);
    	TKDiceBuffConf buffConf = ConfigManager.getInstance().getTkDiceBuffConfMap().get(selectBuffGid);
    	RPCTKSelectDiceBuff.Response resp = new RPCTKSelectDiceBuff.Response();
    	
    	Map<Integer, Integer> healSoldiers = Maps.newHashMap();
    	Map<Integer, Integer> addSoldiers = Maps.newHashMap();
    	Map<Integer, Integer> oldSoldiers = warUser.getOldSoliders();
    	Map<Integer, Integer> currentSoldiers = warUser.getNewSoliders();
    	if(GlobalType.isTkDiceBuffHeal(selectBuffGid)) {
    		Map<Integer, Integer> newSoldierMap = Maps.newHashMap();
    		List<Integer> effects = buffConf.getEffect();
    		int effectValue = effects.get(1);
    		double rate = effectValue * 0.001d;
    		LoggerService.debug("tkSelectDiceBuff user:{} currentSoldiers :{}",userId,currentSoldiers);
    		
    		int maxTotalPop = warUser.getMaxSoldierPop();
    		int currentPop = WarriorConfManager.getInstance().getWarriorPopulation(currentSoldiers);
    		int woundPop = maxTotalPop - currentPop;
    		int realHealPop = Math.min(woundPop, (int)(maxTotalPop * rate));
    		
    		
    		for(Entry<Integer, Integer> entry : oldSoldiers.entrySet()) {
    			if(GlobalType.isTitan(entry.getKey()) || GlobalType.isFighter(entry.getKey())) {
    				newSoldierMap.put(entry.getKey(),1);
    				continue;
    			}
    			int soldierMaxPop = (int)(entry.getValue() * WarriorConfManager.getInstance().getWarriorPopulation(entry.getKey()) * (1 + warUser.getDiceBuffAddSoldierRate()) );
    			int soldierCurrentPop = currentSoldiers.get(entry.getKey()) == null ? 0 : currentSoldiers.get(entry.getKey()) * WarriorConfManager.getInstance().getWarriorPopulation(entry.getKey());
    			int soldierWoundPop = soldierMaxPop - soldierCurrentPop;
    			
    			double soldierWoundInTotalWoundRate = soldierWoundPop * 1d / woundPop;
    			
    			int addValue = (int)(realHealPop * soldierWoundInTotalWoundRate / WarriorConfManager.getInstance().getWarriorPopulation(entry.getKey()));
    			if(addValue > 0) {
    				healSoldiers.put(entry.getKey(), addValue);
    			}
    			int value = (currentSoldiers.get(entry.getKey()) == null ? 0 : currentSoldiers.get(entry.getKey()) )+ addValue;
    			LoggerService.debug("tkSelectDiceBuff addSoldier user:{} currentSoldiers :{},key:{},value:{}",userId,currentSoldiers,entry.getKey(),entry.getValue());
    			if(value > 0) {
    				newSoldierMap.put(entry.getKey(), value);
    			}
    		}
    		
    		warUser.setNewSoliders(newSoldierMap);
    		if(healSoldiers.size() > 0) {
    			resp.healSoldiers = GameUtility.convertMapToIntList(healSoldiers);
    		}
    	}else if(GlobalType.isTkDiceBuffAdd(selectBuffGid)) {
    		Map<Integer, Integer> newSoldierMap = Maps.newHashMap();
    		List<Integer> effects = buffConf.getEffect();
    		int effectValue = effects.get(1);
    		double rate = effectValue * 0.001d;
    		for(Entry<Integer, Integer> entry : oldSoldiers.entrySet()) {
    			if(GlobalType.isTitan(entry.getKey()) || GlobalType.isFighter(entry.getKey())) {
    				newSoldierMap.put(entry.getKey(), 1);
    				continue;
    			}
    				
    			int addValue = (int)(entry.getValue() * rate);
    			if(addValue > 0) {
    				addSoldiers.put(entry.getKey(), addValue);
    			}
    			int value = currentSoldiers.get(entry.getKey()) == null ? 0 : currentSoldiers.get(entry.getKey()) + addValue;
    			if(value > 0) {
    				newSoldierMap.put(entry.getKey(), value);
    			}
    		}
    		
    		warUser.setNewSoliders(newSoldierMap);
    		if(addSoldiers.size() > 0) {
    			resp.addSoldiers = GameUtility.convertMapToIntList(addSoldiers);
    		}
    	}
    	List<Integer> userDiceBuffGids = warUser.getDiceBuffGids();
    	userDiceBuffGids.add(luckyDice.getDiceGid());
		userDiceBuffGids.add(selectBuffGid);
		warUser.setDiceBuffGids(userDiceBuffGids);
    	
    	ThreeKingdomWarUserManager.instance.update(warUser);
    	ViewTKWarFormation viewTKWarFormation = new ViewTKWarFormation();
    	viewTKWarFormation.luckyDice = luckyDice.toView();
    	resp.diceBuffGids = warUser.getDiceBuffGids();
    	resp.curSoldiers = GameUtility.convertMapToIntList(warUser.getNewSoliders());
    	
        resp.userId = request.userId;
        resp.innerReq = request;
        resp.warFormation = viewTKWarFormation;
        resp.power = warUser.getPower();
        return resp;
    }
    
    
    @RPCMethodAnnotation
    public RPCTKRevive.Response tkRevive(RequestContext context,RPCTKRevive.Request request) {
    	long warId = request.warId;
    	long allianceId = request.alliId;
    	long userId = request.userId;
    	
    	List<ThreeKingdomWarRealm> warRealms = ThreeKingdomCenterService.instance.queryWarRealmList(warId);
    	ThreeKingdomWarRealm warRealm = null;
    	for(ThreeKingdomWarRealm realm : warRealms) {
    		if(realm.getAttAllianceId() == allianceId) {
    			warRealm = realm;
    		}
    	}
    	Assertion.notNull(warRealm, RPCErrorType.ErrorDataError, "war %d allianceId %d realm is null",
                warId, allianceId);
    	ThreeKingdomDefendFormation fa = ThreeKingdomFormationService.instance.findUserFormation(request.alliId,
    			request.actId, request.userId);
    	Assertion.notNull(fa, RPCErrorType.ErrorDataError, "war %d allianceId %d user %d formation is null",
                warId, allianceId,userId);
    	
    	TKItemConf tkItemConf = ConfigManager.getInstance().getTKItemConfMap().get(GlobalType.tkReviveItem.id());
    	ThreeKingdomWarUser warUser = ThreeKingdomWarUserManager.instance.findUser(request.userId, warId);
    	Assertion.notNull(warUser, RPCErrorType.ErrorDataError, "war %d allianceId %d warusr %d is null",warId, allianceId,request.userId);
    	
    	Assertion.isTrue(warUser.getNewSoliders().isEmpty(), RPCErrorType.ErrorDataError, "war %d allianceId %d warusr %d is not all dead",warId, allianceId,request.userId);
    	Assertion.isTrue(warUser.getReviveCount() < tkItemConf.getUseLimit(), RPCErrorType.ErrorDataError, "war %d allianceId %d warusr %d is revivecount limit",warId, allianceId,request.userId);
    	
    	double rate = warUser.getDiceBuffAddSoldierRate();
    	if(rate > 0) {
    		Map<Integer, Integer> newSoldiersMap = Maps.newHashMap();
    		for(Entry<Integer, Integer> sEntry : warUser.getOldSoliders().entrySet()) {
    			if(GlobalType.isTitan(sEntry.getKey()) || GlobalType.isFighter(sEntry.getKey())) {
    				newSoldiersMap.put(sEntry.getKey(), 1);
    				continue;
    			}
    			int newValue = (int)(sEntry.getValue() * (1 + rate));
    			newSoldiersMap.put(sEntry.getKey(), newValue);
    			warUser.setNewSoliders(newSoldiersMap);
    		}
    	}else {
    		warUser.setNewSoliders(warUser.getOldSoliders());
    	}
    	
    	warUser.setOperateNodeId(0);
    	warUser.setReviveCount(warUser.getReviveCount() + 1);
    	
    	ThreeKingdomWarUserManager.instance.update(warUser);
    	
    	ThreeKingdomUserActScore userActScore = ThreeKingdomCenterService.instance.findThreeKingdomUserActScore(warUser.getActivityId(), userId);
    	userActScore.addScore(tkItemConf.getPoints());
    	ThreeKingdomCenterService.instance.update(userActScore);

    	ThreeKingdomActivityConf conf = ThreeKingdomCenterService.instance.getConf(request.actId);
    	RPCTKRevive.Response response = new RPCTKRevive.Response();
    	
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
    	response.power = warUser.getPower();
        return response;
    }
}
