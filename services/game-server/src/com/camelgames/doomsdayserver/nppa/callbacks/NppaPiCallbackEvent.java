package com.camelgames.doomsdayserver.nppa.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.nppa.RPCNppaPi;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.base.Strings;

public class NppaPiCallbackEvent extends NppaCallbackEvent {

    public static Class<RPCNppaPi.Response> clazz = RPCNppaPi.Response.class;

    private RPCNppaPi.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCNppaPi.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCNppaPi-res:" + response);
        if (this.response.pi != null && this.response.pi.length() > 0) {
            UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
            if (user != null && user.isLocalUser() && Strings.isNullOrEmpty(user.getPi())) {
                user.setPi(this.response.pi);
                AccountService.instance.updateOnly(user);

                WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(user.getId());
                worldUser.setPi(user.getPi());
                worldUser.update();
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
