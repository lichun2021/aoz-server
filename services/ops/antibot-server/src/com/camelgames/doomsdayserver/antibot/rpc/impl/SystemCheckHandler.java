package com.camelgames.doomsdayserver.antibot.rpc.impl;

import com.camelgames.doomsdayserver.antibot.messagepack.messages.rpc.RPCCheckServerStatus;
import com.camelgames.doomsdayserver.antibot.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.antibot.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.antibot.rpc.RequestContext;

@RPCAnnotation
public class SystemCheckHandler {

    @RPCMethodAnnotation(auth = false)
    public RPCCheckServerStatus.Response checkServerStatus(RequestContext content, RPCCheckServerStatus.Request request) {
        RPCCheckServerStatus.Response response = new RPCCheckServerStatus.Response();
        response.statusOK = true;
        return response;
    }

}
