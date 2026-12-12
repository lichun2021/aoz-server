package com.camelgames.iconserver.rpc.impl;

import com.camelgames.iconserver.messagepack.messages.rpc.RPCCheckServerStatus;
import com.camelgames.iconserver.rpc.RPCAnnotation;
import com.camelgames.iconserver.rpc.RPCMethodAnnotation;
import com.camelgames.iconserver.rpc.RequestContext;

@RPCAnnotation
public class SystemCheckHandler {

    @RPCMethodAnnotation(auth = false)
    public RPCCheckServerStatus.Response checkServerStatus(RequestContext content, RPCCheckServerStatus.Request request) {
        RPCCheckServerStatus.Response response = new RPCCheckServerStatus.Response();
        response.statusOK = true;
        return response;
    }

}
