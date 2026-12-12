package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCSuperCarnivalIndependentWarInfo {

    @MessageAction(action = RPCAction.superCarnivalIndependentWarInfo, comments = "独立跨服激战-主要板子数据")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.superCarnivalIndependentWarInfo)
    public static class Response extends RPCSuperCarnivalWarInfo.Response {
    }

}
