package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossServerHeartBeat {

    @MessageAction(action = RPCAction.crossHeartBeat)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "connector_id")
        public int connectorId;
    }

    @MessageAction(action = RPCAction.crossHeartBeat)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "server_id")
        public int serverId;

        @MessageField(name = "connector_id")
        public int connectorId;

        /**
         * 服务器自定义的状态
         * 
         * 对于铀矿争夺，status=1表示服务器正常开放，0表示服务器处于维护状态
         * 
         */
        @MessageField(name = "status")
        public int status;
        
        @MessageField(name = "g_sId")
        public Integer gameServerId;//查询游戏服和远征服断开session日志使用

    }

}
