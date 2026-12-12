package com.camelgames.valleywarserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.ValleyWarMail;
import com.camelgames.doomsdayserver.GameEnums.ValleyWarlog;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.valleywar.GVGConfManager;
import com.camelgames.doomsdayserver.configs.valleywar.GvgInspireConf;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyAllianceNodeMove;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyGetBattleReport;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyItemRetreat;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarAttack;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarInspire;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarNodeMove;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarNodeRetreat;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarQueryUserRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarSetFormation;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarSetTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarSpy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarUpdateAlliUserData;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAlliInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAllianceNode;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyBattleReport;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyFormation;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyUserInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWar;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarFormationLog;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarInspire;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarNode;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarRetreatItem;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarSpyInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUser;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUserActScore;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyAllianceNode;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.messagepack.messages.rpc.RPCCrossServerHeartBeat;
import com.camelgames.valleywarserver.rpc.RequestContext;
import com.camelgames.valleywarserver.schedule.ScheduleEventManager;
import com.camelgames.valleywarserver.schedule.ValleyWarFightEvent;
import com.camelgames.valleywarserver.service.ValleyAlliManager;
import com.camelgames.valleywarserver.service.ValleyFormationService;
import com.camelgames.valleywarserver.service.ValleyUserManager;
import com.camelgames.valleywarserver.service.ValleyWarManager;
import com.camelgames.valleywarserver.service.ValleyWarNodeManager;
import com.camelgames.valleywarserver.service.ValleyWarService;
import com.camelgames.valleywarserver.service.ValleyWarUserManager;
import com.camelgames.valleywarserver.world.WorldServerManager;
import com.camelgames.valleywarserver.world.WorldValleyWarManager;
import com.google.common.collect.Lists;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RPCAnnotation
public class ValleyWarHandler {

    @RPCMethodAnnotation(auth = false)
    public RPCCrossServerHeartBeat.Response crossHeartbeat(RequestContext context, RPCCrossServerHeartBeat.Request request) {
        WorldServerManager.instance.setOnline(request.fromServerId, request.connectorId, context.getIoSession());

        RPCCrossServerHeartBeat.Response response = new RPCCrossServerHeartBeat.Response();
        response.serverId = ConstantConfig.server_id;
        response.connectorId = request.connectorId;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public void UpdateAlliUserData(RequestContext context, RPCValleyWarUpdateAlliUserData.Request request) {
        ValleyWarService.instance.tryUpdate(request.viewUser, request.viewAlli);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCValleyWarSetFormation.Response valleyWarSetFormation(RequestContext context, RPCValleyWarSetFormation.Request request) {
    	ValleyWarService.instance.findOrCreateValleyWarUserActScore(request.actId, request.userId, request.fromServerId);
        ValleyWarService.instance.tryUpdate(request.viewUser, request.viewAlli);
        ValleyFormation fa = ValleyFormationService.instance.findUserFormation(request.actId, request.userId);
        if(fa == null) {//第一次设置
        	Assertion.isFalse(request.setNode, RPCErrorType.ErrorDataError, "fa is null cant set node userId:{}",request.userId);
    		fa = new ValleyFormation();
    		fa.setAllianceId(request.alliId);
    		fa.setActId(request.actId);
    		fa.setUserId(request.userId);
    		fa.setSoldiers(GameUtility.convertIntListToMap(request.soldiers));
    		fa.setTechs(request.techs);
    		fa.setServerId(request.fromServerId);
    		fa.setBuffList(request.buffList);
    		fa.setTitanBattleInfo(request.titanBattleInfo);
    		fa.setTitanSkinInfo(request.titanSkinInfo);
    		fa.setTitanPowerList(request.titanPowerList);
            fa.setFighterPower(request.fighterPower);
            fa.setFighterBattleInfo(request.fighterBattleInfo);
            fa.setFighterAdvanceLevel(request.fighterAdvanceLevel);
            fa.setFighterSkinGid(request.fighterSkinGid);
            ValleyFormationService.instance.createFormation(fa);
    	}else {
    		fa.setAllianceId(request.alliId);
    		fa.setActId(request.actId);
    		fa.setUserId(request.userId);
    		if(request.setNode == false) {
    			fa.setSoldiers(GameUtility.convertIntListToMap(request.soldiers));
    		}
    		fa.setServerId(request.fromServerId);
    		if(request.updateBuffList) {
                fa.setBuffList(request.buffList);
                fa.setFighterPower(request.fighterPower);
                fa.setFighterBattleInfo(request.fighterBattleInfo);
                fa.setFighterAdvanceLevel(request.fighterAdvanceLevel);
                fa.setFighterSkinGid(request.fighterSkinGid);
                fa.setTechs(request.techs);
                fa.setTitanBattleInfo(request.titanBattleInfo);
                fa.setTitanSkinInfo(request.titanSkinInfo);
                fa.setTitanPowerList(request.titanPowerList);
    		}
		}
        
        ValleyFormation f = ValleyFormationService.instance.findFormationByNodeIdJDBC(request.alliId, request.actId, request.nodeId);
        if(request.nodeId != -1) {//如果是阵型放到节点上要判断节点上没部队
        	Assertion.isTrue(f == null || f.getUserId() == request.userId, RPCErrorType.ErrorDataError, "this node have set troop : %d", request.nodeId);
        	if (f == null) {
                Assertion.isTrue(ValleyFormationService.instance.getFormationCountInNodeJDBC(request.alliId, request.actId) < 60, RPCErrorType.ErrorValleyFormationLimit ,"formation count limit alliance : %d", request.alliId);
        	}
        }
        fa.setNodeId(request.nodeId);
        ValleyFormationService.instance.updateUserFormation(fa);

        ValleyWarFormationLog log = new ValleyWarFormationLog(fa.getAllianceId(), fa.getActId(), fa.getUserId(), fa.getNodeId(), -1, ValleyWarlog.Set,fa.getUserId());
        ValleyWarService.instance.create(log);

        RPCValleyWarSetFormation.Response resp = new RPCValleyWarSetFormation.Response();
        resp.nodeInfo = ValleyFormationService.instance.viewValleyNodeUserInfo(request.alliId, request.actId);
        resp.innerReq = request;
        resp.userId = request.userId;
        return resp;
    }

    @RPCMethodAnnotation(auth = false, noReturn = true)
    public RPCValleyWarAttack.Response valleyWarAttack(RequestContext context, RPCValleyWarAttack.Request request) {
        ValleyWarService.instance.checkAttack(request);
        ScheduleEventManager.instance.submit(new ValleyWarFightEvent(request));

        RPCValleyWarAttack.Response resp = new RPCValleyWarAttack.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCValleyWarSpy.Response valleyWarSpy(RequestContext context, RPCValleyWarSpy.Request request) {
        long userId = request.userId;

        long warId = request.warId;
        WorldValleyWarManager.instance.getWarWrite(warId);

        ValleyWarUser warUser = ValleyWarUserManager.instance.findUser(userId, warId);
        Assertion.notNull(warUser, RPCErrorType.ErrorDataError, "user have not set troop : %d", request.userId);

        Assertion.isTrue(warUser.getSpyCount() < request.count, RPCErrorType.ErrorValleySpyTimes, "count limit user : %d count : %d", userId, warUser.getSpyCount());
        warUser.setSpyCount(warUser.getSpyCount() + 1);
        
        if (request.nodeId % 10 != 1) {
            int preNodeId = request.nodeId - 1;
            ValleyWarNode preNode = ValleyWarNodeManager.instance.findNode(warId, preNodeId);
            Assertion.isTrue(preNode.getWinUserId() != 0, RPCErrorType.ErrorDataError, "user %d war %d can not spy node %d", userId, warId, request.nodeId);
        }
        
        ValleyWarUserActScore userActScore = ValleyWarService.instance.findOrCreateValleyWarUserActScore(warUser.getActivityId(), userId, warUser.getServerId());
        userActScore.addScore(GlobalConf.instance.getGvgSpyScore());
        LoggerService.debug("warUser add spyScore user:{}",userId);
        ValleyWarUserManager.instance.update(warUser);
        ValleyWarService.instance.updateValleyWarUserActScore(userActScore);

        RPCValleyWarSpy.Response resp = new RPCValleyWarSpy.Response();
        ValleyWarNode node = ValleyWarNodeManager.instance.findNode(request.warId, request.nodeId);
        Assertion.notNull(node, RPCErrorType.ErrorDataError, "node have not creat : %d", request.warId);
        Assertion.isTrue(node.getWinUserId() == 0, RPCErrorType.ErrorValleyNodeBeenAttacked, "spy user %d war %d have been attacked node %d", userId, warId, node.getNodeId());

        ValleyUserInfo user = ValleyUserManager.instance.findUser(node.getUserId());
        ValleyAlliInfo alli = ValleyAlliManager.instance.findAlli(node.getAlliId());
        Assertion.notNull(alli, RPCErrorType.ErrorDataError, "alli have not creat : %d", node.getAlliId());
        
        Map<Integer, Integer> spyMap = ValleyWarService.instance.findValleySpyInfo(warId);
        Assertion.isTrue(!spyMap.containsKey(request.nodeId), RPCErrorType.ErrorValleyNodeBeenAttacked, "node have been spyed node %d", request.nodeId);
        ValleyWarSpyInfo info = ValleyWarService.instance.creatValleySpy(node);
        resp.view = ValleyWarService.instance.viewSpyActive(info, request.count, warUser.getSpyCount(), user, alli,warUser.getActivityId(), userId);
        resp.view.nodeScore = node.getScore();
        resp.innerReq = request;
        resp.userId = userId;
        resp.addScore = GlobalConf.instance.getGvgSpyScore();
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCValleyWarNodeRetreat.Response valleyWarNodeRetreat(RequestContext context, RPCValleyWarNodeRetreat.Request request) {
        ValleyFormation form = ValleyFormationService.instance.findFormationByNodeId(request.alliId, request.actId, request.nodeId);
        Assertion.notNull(form, RPCErrorType.ErrorValleyNodeRetreat, "user can not retreat userId : %d", request.userId);
        Assertion.isTrue(request.chief || form.getUserId() == request.userId, RPCErrorType.ErrorValleyNodeRetreat, "user can not retreat userId : %d", request.userId);

        ValleyWarFormationLog log = null;
        if (form.getUserId() == request.userId) {
            log = new ValleyWarFormationLog(form.getAllianceId(), form.getActId(), request.userId, form.getNodeId(), -1, ValleyWarlog.Retreat,form.getUserId());
        } else {
            log = new ValleyWarFormationLog(form.getAllianceId(), form.getActId(), request.userId, form.getNodeId(), -2, ValleyWarlog.ChiefRetreat,form.getUserId());
        }

        if (form.getItemId() != 0) {
            int type = 0;
            if (form.getUserId() == request.userId) {
                type = ValleyWarMail.RepatriateItem4.id();
            } else {
                type = ValleyWarMail.RepatriateItem2.id();
            }

            ValleyWarRetreatItem item = new ValleyWarRetreatItem(request.actId, form.getUseUser(), form.getItemId(), request.fromServerId, type);
            item.setNodeId(request.nodeId);
            ValleyUserInfo valleyUserInfo = ValleyUserManager.instance.findUser(request.userId);
            if(valleyUserInfo != null) {
            	item.setOperateUserName(valleyUserInfo.getName());
            }
            ValleyWarService.instance.create(item);
            
            ValleyWarFormationLog itemlog = new ValleyWarFormationLog(form.getAllianceId(), form.getActId(), form.getUseUser(), form.getNodeId(), 0, ValleyWarlog.RetreatItem, form.getItemId(), 0);
            ValleyWarService.instance.create(itemlog);
        }

        form.setNodeId(-1);
        form.setItemId(0);
        ValleyFormationService.instance.updateFormation(form);
        ValleyWarService.instance.create(log);
        RPCValleyWarNodeRetreat.Response resp = new RPCValleyWarNodeRetreat.Response();
        resp.nodeInfo = ValleyFormationService.instance.viewValleyNodeUserInfo(request.alliId, request.actId);
        resp.innerReq = request;
        resp.userId = request.userId;
        resp.nodeUserId = form.getUserId();
        resp.nodeUseUserId = form.getUseUser();
        resp.nodeItemId = form.getItemId();
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCValleyWarSetTroop.Response valleyWarSetTroop(RequestContext context, RPCValleyWarSetTroop.Request request) {
        long userId = request.userId;
        long alliId = request.viewAlli.id;
        long warId = request.warId;

        WorldValleyWarManager.instance.getWarWrite(warId);

        ValleyWarUser warUser = ValleyWarUserManager.instance.findUser(userId, warId);
        Assertion.isNull(warUser, RPCErrorType.ErrorValleyHaveSetTroop, "user have set troop : %d", request.userId);
        warUser = new ValleyWarUser();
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

        ValleyWar war = ValleyWarManager.instance.findWar(warId);
        warUser.setActivityId(war.getActId());
        ValleyWarUserManager.instance.create(warUser);
        ValleyWarManager.instance.update(war);

        RPCValleyWarSetTroop.Response resp = new RPCValleyWarSetTroop.Response();
        resp.allSoldiers = request.soldiers;
        resp.userId = request.userId;
        resp.buffList = request.buffList;
        ValleyWarInspire inspire = ValleyWarService.instance.findValleyWarInspire(war.getActId(), alliId);
        if(inspire != null) {
        	resp.inspire = inspire.getActiveLevel();
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCValleyWarNodeMove.Response valleyWarNodeMove(RequestContext context, RPCValleyWarNodeMove.Request request) {
        ValleyFormation form = ValleyFormationService.instance.findUserFormation(request.alliId, request.actId, request.formationUserId);
        
        ValleyFormation newForm = ValleyFormationService.instance.findFormationByNodeId(request.alliId, request.actId, request.newNodeId);
        Assertion.notNull(form, RPCErrorType.ErrorDataError, "user can not Formation empty : %d", request.formationUserId);
        Assertion.isTrue(request.chief || form.getUserId() == request.userId, RPCErrorType.ErrorValleyNodeRetreat, "user can not retreat userId : %d", request.userId);
//        Assertion.isTrue(request.chief || newForm == null, RPCErrorType.ErrorValleyNodeOccupied, "user can not retreat userId : %d", request.userId);

        if(newForm == null) {//目标节点没有部队
            if (form.getNodeId() == -1) {
                Assertion.isTrue(ValleyFormationService.instance.getFormationCountInNode(request.alliId, request.actId) < 60, RPCErrorType.ErrorValleyFormationLimit ,"formation count limit alliance : %d", request.alliId);
            }
        	form.setNodeId(request.newNodeId);
        	ValleyWarFormationLog log = new ValleyWarFormationLog(request.alliId, request.actId, request.userId, -1, request.newNodeId, ValleyWarlog.Set,request.formationUserId);
        	ValleyWarService.instance.create(log);
        	ValleyFormationService.instance.updateFormation(form);
        }else {
        	if(form.getNodeId() == -1) {//预设部队放到节点上
        		newForm.setNodeId(-1);//放回到预设界面
        		if(form.getUserId() == request.userId) {
        			ValleyWarFormationLog log = new ValleyWarFormationLog(request.alliId, request.actId, request.userId, request.newNodeId, -1, ValleyWarlog.Retreat,newForm.getUserId());
                	ValleyWarService.instance.create(log);
        		}else {
        			ValleyWarFormationLog log = new ValleyWarFormationLog(request.alliId, request.actId, request.userId, request.newNodeId, -1, ValleyWarlog.ChiefRetreat,newForm.getUserId());
                	ValleyWarService.instance.create(log);
				}
        		
            	
            	ValleyWarFormationLog log1 = new ValleyWarFormationLog(request.alliId, request.actId, request.userId, -1, request.newNodeId, ValleyWarlog.Set,request.formationUserId);
            	ValleyWarService.instance.create(log1);
            	
            	form.setNodeId(request.newNodeId);
            	
            	if (newForm.getItemId() != 0) {
                    int type = 0;
                    if (newForm.getUserId() == request.userId) {
                        type = ValleyWarMail.RepatriateItem4.id();
                    } else {
                        type = ValleyWarMail.RepatriateItem2.id();
                    }

                    ValleyWarRetreatItem item = new ValleyWarRetreatItem(request.actId, newForm.getUseUser(), newForm.getItemId(), request.fromServerId, type);
                    item.setNodeId(request.newNodeId);
                    ValleyUserInfo valleyUserInfo = ValleyUserManager.instance.findUser(request.userId);
                    if(valleyUserInfo != null) {
                    	item.setOperateUserName(valleyUserInfo.getName());
                    }
                    ValleyWarService.instance.create(item);
                    newForm.setItemId(0);
                    newForm.setUseUser(0);
                }
            	
            	ValleyFormationService.instance.updateFormation(form);
            	ValleyFormationService.instance.updateFormation(newForm);
        	}else {//两个节点之间互换位置
        		long userId1 = form.getUserId();
        		long userId2 = newForm.getUserId();
        		int fromNodeId = form.getNodeId();
				newForm.setNodeId(form.getNodeId());
				form.setNodeId(request.newNodeId);
				ValleyWarFormationLog log = new ValleyWarFormationLog(request.alliId, request.actId, request.userId, fromNodeId, request.newNodeId, ValleyWarlog.Exchange,newForm.getUserId());
				log.setUserId1(userId1);
				log.setUserId2(userId2);
            	ValleyWarService.instance.create(log);
            	
            	ValleyFormationService.instance.updateFormation(form);
            	ValleyFormationService.instance.updateFormation(newForm);
			}
			
		}
        
        RPCValleyWarNodeMove.Response resp = new RPCValleyWarNodeMove.Response();
        resp.nodeInfo = ValleyFormationService.instance.viewValleyNodeUserInfo(request.alliId, request.actId);
        resp.innerReq = request;
        resp.userId = request.userId;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCValleyUseItem.Response valleyWarUseItem(RequestContext context, RPCValleyUseItem.Request request) {
        RPCValleyUseItem.Response resp = new RPCValleyUseItem.Response();
        ValleyWarService.instance.findOrCreateValleyWarUserActScore(request.actId, request.userId, request.fromServerId);
        ValleyWarService.instance.useItem(request.userId, request.itemId, request.level, request.actId, request.nodeId, request.alliId, request.warId == null ? 0 : request.warId,
                request.fromServerId);
        resp.nodeInfo = ValleyFormationService.instance.viewValleyNodeUserInfo(request.alliId, request.actId);
        resp.innerReq = request;
        resp.userId = request.userId;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCValleyItemRetreat.Response valleyItemRetreat(RequestContext context, RPCValleyItemRetreat.Request request) {
    	RPCValleyItemRetreat.Response resp = new RPCValleyItemRetreat.Response();
        ValleyWarService.instance.itemRetreat(request.userId, request.itemId, request.actId, request.nodeId, request.alliId, request.warId == null ? 0 : request.warId,
                request.fromServerId);
        resp.nodeInfo = ValleyFormationService.instance.viewValleyNodeUserInfo(request.alliId, request.actId);
        resp.innerReq = request;
        resp.userId = request.userId;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCValleyGetBattleReport.Response getBattleReport(RequestContext context, RPCValleyGetBattleReport.Request request) {

        RPCValleyGetBattleReport.Response resp = new RPCValleyGetBattleReport.Response();
        ValleyBattleReport battleReport = ValleyWarService.instance.findById(request.id);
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
    public RPCValleyWarInspire.Response inspire(RequestContext context, RPCValleyWarInspire.Request request) {
        RPCValleyWarInspire.Response resp = new RPCValleyWarInspire.Response();
        ValleyWarService.instance.tryUpdate(request.viewUser, request.viewAlli);
        long userId = request.userId;
        long actId = request.actId;
        long allianceId = request.allianceId;
        int coin = request.coin;
        ValleyWarInspire inspire = ValleyWarService.instance.findValleyWarInspire(actId, allianceId);
        Assertion.notNull(inspire, RPCErrorType.ErrorDataError, "inspire not init");
        int now = Time.nowInt();
        Assertion.isTrue(GVGConfManager.getInstance().canInspire(inspire.getInspireCount()), RPCErrorType.ErrorDataError, "inspire max count");
        int cost = GVGConfManager.getInstance().getInspireCost(inspire.getInspireCount());
        int honor = GVGConfManager.getInstance().getInspireHonor(inspire.getInspireCount());
        Assertion.isTrue(coin >= cost, RPCErrorType.ErrorNotEnoughMojo, "actId %d allianceId %d userId %d honor %d cost %d", 
                actId, allianceId, userId, coin, cost);
        inspire.setLastInspireTime(now);
        inspire.setInspireCount(inspire.getInspireCount() + 1);
        List<Integer> inProgress = inspire.getInProgress();
        RandomElementFactory<Integer> fac = new RandomElementFactory<>();
        for (int i = 0; i < inProgress.size(); i++) {
            GvgInspireConf conf = ConfigManager.getInstance().getGvgInspireConfMap().get(i + 1);
            fac.add(i, conf.getHeavy());
        }
        int turn = inspire.getInspireCount() / 12 + 1;
        int tcount = inspire.getInspireCount() % 12;
        int index = -1;
        if ((tcount == 3 && inProgress.get(6) < turn) || (tcount == 7 && inProgress.get(6) < turn * 2)) {
            index = 6;
        } else if (tcount == 11 && inProgress.get(7) < turn) {
            index = 7;
        } else {
            for (int i = 0; i < 100; i++) {
                // 尝试100次
                index = fac.get();
                if ((index == 6 && inProgress.get(index) >= turn * 2) || (index == 7 && inProgress.get(index) >= turn)) {
                    // 特殊属性判断每12次只能出现2次6和1次7
                    index = -1;
                    continue;
                }
                break;
            }
        }
        Assertion.isTrue(index != -1, RPCErrorType.ErrorDataError, "inspire generate effect error!");
        inProgress.set(index, inProgress.get(index) + 1);
        ValleyWarService.instance.update(inspire);
        ValleyWarUserActScore userActScore = ValleyWarService.instance.findOrCreateValleyWarUserActScore(actId, userId, request.fromServerId);
        userActScore.addScore(honor);
        ValleyWarService.instance.updateValleyWarUserActScore(userActScore);
        resp.innerReq = request;
        resp.pay = cost;
        resp.honor = honor;
        resp.progress = inspire.getInProgress();
        resp.count = inspire.getInspireCount();
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCValleyWarQueryUserRank.Response queryUserRank(RequestContext context, RPCValleyWarQueryUserRank.Request request) {
    	RPCValleyWarQueryUserRank.Response resp = new RPCValleyWarQueryUserRank.Response();
        long userId = request.userId;
        long actId = request.actId;
        int rankMax = request.rankMax;
        ValleyWarActivityConf conf = ValleyWarService.instance.getConf(actId);
        List<ViewUserSimple> rankList = ValleyWarService.instance.getUserRankList(actId, rankMax, conf.getServerMap().get(request.fromServerId));
        List<ViewUserSimple> ranks = Lists.newArrayList();
        for (int i = 0; i < rankList.size(); i++) {
            ViewUserSimple view = rankList.get(i);
            if (view.commnRankScore >= GlobalConf.instance.getGvgRankHonour() && i < 300) {
                ranks.add(view);
            }
            if (view.id == userId) {
                if (view.commnRankScore >= GlobalConf.instance.getGvgRankHonour()) {
                    resp.myRank = view.commonRankIndex;
                }
            }
        }
        resp.ranks = ranks;
        ValleyWarUserActScore myScore = ValleyWarService.instance.findValleyWarUserActScore(actId, userId);
        if (myScore != null) {
            resp.selfRank = ValleyWarService.instance.toViewUser(userId);
            resp.selfRank.commnRankScore = myScore.getScore();
        }
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCValleyAllianceNodeMove.Response valleyAllianceNodeMove(RequestContext context, RPCValleyAllianceNodeMove.Request request) {
        
    	long actId = request.actId;
    	long allianceId = request.allianceId;
    	
    	ValleyAllianceNode node1 = ValleyWarNodeManager.instance.getValleyAllianceNode(allianceId, actId, request.nodeId1);
    	ValleyAllianceNode node2 = ValleyWarNodeManager.instance.getValleyAllianceNode(allianceId, actId, request.nodeId2);
    	
    	Assertion.isTrue(node1 != null && node2 != null, RPCErrorType.ErrorDataError, "node is null node1: %d, node2: %d", request.nodeId1,request.nodeId2);
    	Assertion.isTrue(request.chief, RPCErrorType.ErrorValleyNodeRetreat, "user can not retreat userId : %d", request.userId);
    	
    	int score1 = node1.getScore();
    	node1.setScore(node2.getScore());
    	node2.setScore(score1);
    	
    	ValleyWarNodeManager.instance.updateValleyAllianceNode(node1);
    	ValleyWarNodeManager.instance.updateValleyAllianceNode(node2);
    	
    	ValleyWarFormationLog log = new ValleyWarFormationLog(allianceId, request.actId, request.userId, request.nodeId1, request.nodeId2, ValleyWarlog.ExchangeNode,0);
    	log.setNodeScore1(score1);
    	log.setNodeScore2(node1.getScore());
    	ValleyWarService.instance.create(log);
        
    	RPCValleyAllianceNodeMove.Response resp = new RPCValleyAllianceNodeMove.Response();
    	List<ViewValleyAllianceNode> viewNodes = Lists.newArrayList();
    	List<ValleyAllianceNode> allianceNodes = ValleyWarNodeManager.instance.findAllianceNodes(allianceId, actId);
    	for(ValleyAllianceNode allianceNode : allianceNodes) {
    		viewNodes.add(allianceNode.toView());
    	}
        resp.nodeInfo = viewNodes;
        resp.innerReq = request;
        resp.userId = request.userId;
        return resp;
    }
}

