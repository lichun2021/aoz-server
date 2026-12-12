package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCModFind;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCModMail;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.mod.ModService;
import com.camelgames.doomsdayserver.service.mod.ModUserCheckManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;

@RPCAnnotation
public class ModHandler {
    @RPCMethodAnnotation
    public RPCModFind.Response modFind(RequestContext context, RPCModFind.Request request) {
        UserInfo sender = context.getUser();
        RPCModFind.Response response = new RPCModFind.Response();
        ViewUserSimple simple = null;
        for (int index = 0; index < 5; index++) {
            simple = ModUserCheckManager.instance.findMod(sender);
            Assertion.notNull(simple, RPCErrorType.ErrorModNoUser, "sender:" + sender.getId());
            if (simple.id != sender.getId()) {
                break;
            }
        }

        if (simple.id == sender.getId()) {
            Assertion.isFalse(true, RPCErrorType.ErrorModNoUser, "userId:" + simple.id + " only myself");
        }

        simple = ModService.instance.filterModSimple(simple);
        response.userSimple = simple;

        return response;
    }

    @RPCMethodAnnotation
    public void modSendMail(RequestContext context, RPCModMail.Request request) {
        UserInfo sender = context.getUser();
        long receiver = request.receiver;
        // 如果双方都不是mod则报出没有mod权限错误
        boolean hasMod = ModUserCheckManager.instance.hasUserSimple(receiver) || sender.isMod();
        Assertion.isTrue(hasMod, RPCErrorType.ErrorModPermissionDenied, "userId:" + sender.getId() + ",receiverId:" + receiver + " no mod permission");

        if (ModUserCheckManager.instance.hasUserSimple(receiver)) {
            ViewUserSimple simple = ModUserCheckManager.instance.getUserSimple(receiver);
            ModService.instance.sendModMail(sender, simple, request.content, true);
        } else {
            long vmId = request.vmId;
            ViewUserSimple simple = null;
            if (vmId > 0) {
                simple = ModService.instance.findModUserInfoByVmId(receiver, vmId);
            }
            if (simple == null) {
                simple = ModService.instance.findModUserInfoByReceiverId(sender.getId(), receiver);
            }

            Assertion.notNull(simple, "userId:" + sender + ",receiver:" + receiver + ",vmId:" + vmId + "  is null");
            ModService.instance.sendModMail(sender, simple, request.content, false);
        }
    }
}
