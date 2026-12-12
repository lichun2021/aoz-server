package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCValleyWarVoid {

    @MessageAction(action = RPCAction.valleyWarVoid, comments = "void方法没有request,特只从战斗服返还给游戏服的通用消息")
    public static class Response extends CrossResponseMessage {

    }

}
