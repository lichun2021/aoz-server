package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUsePrepareSkill;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class EWUsePrepareSkillCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWUsePrepareSkill.Response> clazz = RPCEWUsePrepareSkill.Response.class;

    private RPCEWUsePrepareSkill.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWUsePrepareSkill.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCEWUsePrepareSkill-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;
            WorldMessageManager.instance.send(userId, response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }
}
