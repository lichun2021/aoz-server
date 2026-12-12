package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCActiveMatrix;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpgradeMatrix;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.MatrixService;

@RPCAnnotation
public class MatrixHandler {
    
    @RPCMethodAnnotation
    public RPCActiveMatrix.Response activeMatrix(RequestContext context, RPCActiveMatrix.Request request) {
        UserInfo user = context.getUser();
        int level = MatrixService.instance.activeMatrix(user, request.id);
        RPCActiveMatrix.Response resp = new RPCActiveMatrix.Response();
        resp.id = request.id;
        resp.level = level;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCUpgradeMatrix.Response upgradeMatrix(RequestContext context, RPCUpgradeMatrix.Request request) {
        UserInfo user = context.getUser();
        int level = MatrixService.instance.upgradeMatrix(user, request.id);
        RPCUpgradeMatrix.Response resp = new RPCUpgradeMatrix.Response();
        resp.id = request.id;
        resp.level = level;
        return resp;
    }
}
