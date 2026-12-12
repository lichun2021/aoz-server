package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.UserInviteInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTransferServerNotification;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.InviteService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;

public class SendTransServerNotificationEvent extends ScheduleEvent {
    private long userId;
    private long invitorId;

    public SendTransServerNotificationEvent(long userId, long invitorId) {
        super();
        this.userId = userId;
        this.invitorId = invitorId;

    }

    @Override
    public void exec() {
        RPCGetUserInfo.Request request = new RPCGetUserInfo.Request();
        request.userId = invitorId;
        request.needXY = true;
        RPCGetUserInfo.Response msg = GSService.instance.tryForwardRequestByUserId(invitorId, request, RPCGetUserInfo.Response.class);
        ViewUserSimple simple = msg.simple;

        ViewTransferServerNotification view = new ViewTransferServerNotification();
        view.invitorName = simple.name;
        view.myServerId = ConstantConfig.server_id;
        view.isPay = PaymentService.instance.hasPaid(invitorId);
        view.invitorServerId = request.serverId;
        view.invitorX = simple.x;
        view.invitorY = simple.y;
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user.isOnline()) {
            CommonResponse.getUpdate(userId).transNotification = view;
            UserInviteInfo userInvite = InviteService.instance.getUserInviteInfo(userId);
            userInvite.setPopTransServer(true);
            InviteService.instance.update(userInvite);
        }

    }

}
