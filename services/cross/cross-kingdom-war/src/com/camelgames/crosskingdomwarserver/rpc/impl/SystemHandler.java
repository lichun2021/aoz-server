package com.camelgames.crosskingdomwarserver.rpc.impl;

import java.util.List;

import com.camelgames.crosskingdomwarserver.rpc.RPCAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RPCMethodAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RequestContext;
import com.camelgames.crosskingdomwarserver.service.CrossKingdomWarService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.crosskingdomwarserver.service.ServerService;
import com.camelgames.crosskingdomwarserver.world.WorldServerManager;
import com.camelgames.doomsdayserver.GameEnums.KingdomWarStatus;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarTimeManager;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGSCheckAlliBattleStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCheckAlliBattleServerStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossServerHeartBeat;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCError;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;

@RPCAnnotation
public class SystemHandler {

    @RPCMethodAnnotation(auth = false)
    public RPCCrossServerHeartBeat.Response crossHeartBeat(RequestContext context, RPCCrossServerHeartBeat.Request request) {
        WorldServerManager.instance.setOnline(request.fromServerId, context.getIoSession());

        RPCCrossServerHeartBeat.Response response = new RPCCrossServerHeartBeat.Response();
        response.serverId = ConstantConfig.server_id;
        response.connectorId = request.connectorId;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCheckAlliBattleServerStatus.Response checkServerStatus(RequestContext context, RPCCheckAlliBattleServerStatus.Request request) {
        RPCCheckAlliBattleServerStatus.Response response = new RPCCheckAlliBattleServerStatus.Response();
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        dbTool.checkHeal();

        List<ViewServerInfo> servers = ServerService.instance.getAllServers();
        response.statusOK = true;
        StringBuilder errorMsgBuilder = new StringBuilder();
        for (ViewServerInfo server : servers) {
            if (server.status == 1) {
                RPCGSCheckAlliBattleStatus.Request checkRequest = new RPCGSCheckAlliBattleStatus.Request();
                checkRequest.battleServerId = ConstantConfig.server_id;
                try {
                    RPCGSCheckAlliBattleStatus.Response checkResponse = ServerUtility.call(server.getInternalHttpUrl(), checkRequest, RPCGSCheckAlliBattleStatus.Response.class);
                } catch (RPCError e) {
                    LoggerService.error("check gameserver exception serverInfo:{}", server.toString());
                    errorMsgBuilder.append("server_id:" + server.serverId + "(" + server.ip + ":" + server.tcpPort + ")  ,");
                    response.statusOK = false;
                }
            }
        }
        response.errorMsg = errorMsgBuilder.toString();
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public void testAny(RequestContext context, RPCTestAny.Request request) {
        String methodName = request.v1.trim().toLowerCase();
        if (methodName.equals("create_kingdom_war")) {
            createKingdomWar(Integer.parseInt(request.v2.trim()), Integer.parseInt(request.v3.trim()));
        } else if (methodName.equals("change_kingdom_war")) {
            changeKingdomWar(Long.parseLong(request.v2.trim()), Integer.parseInt(request.v3.trim()));
        } else if (methodName.equals("change_combinerealm")) {
            //            CombineRealmService.instance.testAny(request);
        }
    }

    private void createKingdomWar(int atkSvrId, int defSvrId) {
        List<CrossKingdomWar> oldList = CrossKingdomWarService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().queryList("select * from " + CrossKingdomWar.EntryTableName
                + " where week_start>0", CrossKingdomWar.class, new Object[] {});
        for (CrossKingdomWar w : oldList) {
            if (w.getWeekStart() > 0) {
                w.setWeekStart(0);
                CrossKingdomWarService.instance.update(w);
            }
        }
        long startTime = Time.nowLong() + Time.Minute * 2;
        CrossKingdomWar war = new CrossKingdomWar();
        war.setAttackServerId(atkSvrId);
        war.setDefendServerId(defSvrId);
        war.setStartTime(startTime);
        war.setFinishTime(startTime + GlobalConf.instance.getKingdomCrossWarFightTime());
        war.setCreateTime(Time.nowLong());
        war.setWeekStart(CrossKingdomWarTimeManager.monday(Time.nowLong()));
        war.setLoopStart(CrossKingdomWarTimeManager.findNearestLoopStartTime(startTime));
        CrossKingdomWarService.instance.create(war);
        CrossKingdomWarService.instance.syncWar(war, 0);
    }

    private void changeKingdomWar(long warId, int delayMinute) {
        CrossKingdomWar war = CrossKingdomWarService.instance.findWar(warId);
        long startTime = Time.nowLong() + Time.Minute * delayMinute;
        war.setStartTime(startTime);
        war.setFinishTime(startTime + GlobalConf.instance.getKingdomCrossWarFightTime());
        war.setWeekStart(CrossKingdomWarTimeManager.monday(Time.nowLong()));
        war.setStatus(KingdomWarStatus.waitingFirst);
        CrossKingdomWarService.instance.update(war);
        CrossKingdomWarService.instance.syncWar(war, 0);
    }

}
