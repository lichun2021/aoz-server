package com.camelgames.doomsdayserver.threekingdom;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class ThreeKingdomRouter {
    public static void routeToMinSvr(long userId, CrossRequestMessage request, Integer toServerId) {
        request.toServerId = toServerId != null ? toServerId : ThreeKingdomDataManager.instance.findMinBattleServer();
        request.userId = userId;
        request.fromServerId = ConstantConfig.server_id;
        boolean active = CrossServerProxy.instance.isActive(request.toServerId);
        boolean success = CrossServerProxy.instance.sendMessage(request);
        if (!success) {
            LoggerService.debug("routeMsg error expeditionwar server:{},userId:{},sid:{},request:{} inactive:{}", request.toServerId, userId, request.commonRequest.sid, request, active);
            WorldMessageManager.instance.send(userId, AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorAllianceBattleServerMaintain));
        }
    }
}
