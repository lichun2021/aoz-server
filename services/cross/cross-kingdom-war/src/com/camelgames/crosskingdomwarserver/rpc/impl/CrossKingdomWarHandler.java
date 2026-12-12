package com.camelgames.crosskingdomwarserver.rpc.impl;

import java.util.Calendar;

import com.camelgames.Assertion;
import com.camelgames.crosskingdomwarserver.rpc.RPCAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RPCMethodAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RequestContext;
import com.camelgames.crosskingdomwarserver.service.CrossKingdomServerService;
import com.camelgames.crosskingdomwarserver.service.CrossKingdomWarDeclareService;
import com.camelgames.crosskingdomwarserver.service.CrossKingdomWarService;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarTimeManager;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServer;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarDeclare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarEnemyList;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

@RPCAnnotation
public class CrossKingdomWarHandler {

    @RPCMethodAnnotation(auth = false)
    public void crossKingdomWarDeclare(RequestContext context, RPCCrossKingdomWarDeclare.Request request) {
        int atkSvrId = request.fromServerId;
        int defSvrId = request.enemyServerId;

        long declareTime = request.declareTime * Time.Second;

        int dayOfWeek = Time.calendar(Time.nowLong()).get(Calendar.DAY_OF_WEEK);
        Assertion.isTrue(GlobalConf.instance.getKingdomCrossWarDelcareWeekDay().contains(dayOfWeek), RPCErrorType.ErrorDataError, "");

        CrossKingdomWarDeclareService.checkWarTimeValidIn2Svr(atkSvrId, defSvrId, declareTime);

        CrossKingdomServer atkSvr = CrossKingdomServerService.instance.findServer(atkSvrId);
        CrossKingdomServer defSvr = CrossKingdomServerService.instance.findServer(defSvrId);

        CrossKingdomWar war = new CrossKingdomWar();
        war.setAttackServerId(atkSvrId);
        war.setDefendServerId(defSvrId);
        war.setStartTime(declareTime);
        war.setFinishTime(declareTime + GlobalConf.instance.getKingdomCrossWarFightTime());
        war.setWeekStart(CrossKingdomWarTimeManager.monday(declareTime));
        war.setOpenUser(request.userId);
        war.setLoopStart(CrossKingdomWarTimeManager.findNearestLoopStartTime(declareTime));
        war.setAttackKingId(atkSvr.getKingId());
        war.setDefendKingId(defSvr.getKingId());
        CrossKingdomWarService.instance.create(war);

        CrossKingdomWarService.instance.syncWar(war, request.commonRequest.sid);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossKingdomWarEnemyList.Response crossKingdomWarEnemyList(RequestContext context, RPCCrossKingdomWarEnemyList.Request request) {
        RPCCrossKingdomWarEnemyList.Response resp = new RPCCrossKingdomWarEnemyList.Response();
        resp.list = CrossKingdomWarService.instance.randomEnemyList(request.fromServerId);
        resp.innerReq = request;
        return resp;
    }

}
