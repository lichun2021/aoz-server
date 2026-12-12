package com.camelgames.doomsdayserver.race.callback;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsCancel;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class AlliVsCancelCallback extends AlliVsServerCallbackEvent {

    public static Class<RPCAlliVsCancel.Response> clazz = RPCAlliVsCancel.Response.class;

    private RPCAlliVsCancel.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCAlliVsCancel.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCAlliVsCancel-res:" + response);

        if (this.response.success) {
            List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : allUser) {
                CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, this.response.warId);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
