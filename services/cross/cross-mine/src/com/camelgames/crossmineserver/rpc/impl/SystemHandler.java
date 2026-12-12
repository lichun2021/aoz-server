package com.camelgames.crossmineserver.rpc.impl;

import com.camelgames.crossmineserver.messagepack.message.internalrpc.RPCSyncHostStatus;
import com.camelgames.crossmineserver.rpc.RPCAnnotation;
import com.camelgames.crossmineserver.rpc.RPCMethodAnnotation;
import com.camelgames.crossmineserver.rpc.RequestContext;
import com.camelgames.crossmineserver.service.ServerConnectionManager;
import com.camelgames.crossmineserver.service.ServerMaintainceInfo;
import com.camelgames.crossmineserver.service.ServerMaintainceService;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckServerStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossServerHeartBeat;

@RPCAnnotation
public class SystemHandler {

    @RPCMethodAnnotation(auth = false)
    public RPCCrossServerHeartBeat.Response crossHeartBeat(RequestContext context, RPCCrossServerHeartBeat.Request request) {
        ServerConnectionManager.instance.setOnline(request.fromServerId, context.getIoSession());
        RPCCrossServerHeartBeat.Response response = new RPCCrossServerHeartBeat.Response();
        response.serverId = ConstantConfig.server_id;
        response.connectorId = request.connectorId;
        ServerMaintainceInfo info = ServerMaintainceService.instance.getMaintanceInfo(request.fromServerId);
        if (info == null || !info.isMaintaince()) {
            response.status = 1;
        } else {
            response.status = 0;
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCheckServerStatus.Response checkServerStatus(RequestContext content, RPCCheckServerStatus.Request request) {
        RPCCheckServerStatus.Response response = new RPCCheckServerStatus.Response();
        response.statusOK = true;
        response.gameServerId = ConstantConfig.server_id;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSyncHostStatus.Response syncHostStatus(RequestContext content, RPCSyncHostStatus.Request request) {
        RPCSyncHostStatus.Response response = new RPCSyncHostStatus.Response();
        response.statusOK = true;
        return response;
    }

}
