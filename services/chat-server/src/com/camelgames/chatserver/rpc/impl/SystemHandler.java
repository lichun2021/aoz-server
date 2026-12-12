package com.camelgames.chatserver.rpc.impl;

import java.util.List;

import com.camelgames.chatserver.messagepack.messages.rpc.RPCCrossServerHeartBeat;
import com.camelgames.chatserver.rpc.RPCAnnotation;
import com.camelgames.chatserver.rpc.RPCMethodAnnotation;
import com.camelgames.chatserver.rpc.RequestContext;
import com.camelgames.chatserver.service.ServerService;
import com.camelgames.chatserver.world.WorldServerManager;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCError;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGSCheckAlliBattleStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCheckAlliBattleServerStatus;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.ServerUtility;

@RPCAnnotation
public class SystemHandler {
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
    public RPCCrossServerHeartBeat.Response crossHeartbeat(RequestContext context, RPCCrossServerHeartBeat.Request request) {
        WorldServerManager.instance.setOnline(request.fromServerId, context.getIoSession());

        RPCCrossServerHeartBeat.Response response = new RPCCrossServerHeartBeat.Response();
        response.serverId = ConstantConfig.server_id;
        response.connectorId = request.connectorId;
        return response;
    }

}
