package com.camelgames.doomsdayserver.cross.client.callbacks;

import java.util.List;

import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarTruce;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class CrossWarTruceCallback extends CrossCallbackEvent {

    public static Class<RPCCrossWarTruce.Response> clazz = RPCCrossWarTruce.Response.class;

    private RPCCrossWarTruce.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossWarTruce.Response) message;
    }

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("RPCCrossWarTruce-res:" + response);
        }
        if (this.response.success) {
            WorldMessageManager.instance.send(response.userId, this.response);
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(response.userId, response.sid);

            syncTruceTime(this.response.userId, this.response.time);
        } else {
            commitToSend(this.response);
        }
    }

    private void syncTruceTime(long userId, int truceTime) {
        RPCCrossWarTruce.Response response = new RPCCrossWarTruce.Response();
        response.time = truceTime;
        response.success = true;
        response.sid = 0;

        UserInfo user = AccountService.instance.getUserInfo(this.response.userId);

        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());
        for (AllianceMember mem : members) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(mem.getUserId());
            if (wu.isOnline()) {
                WorldMessageManager.instance.send(mem.getUserId(), response);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
