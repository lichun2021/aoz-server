package com.camelgames.doomsdayserver.valleywar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarQueryUserRank;
import com.camelgames.doomsdayserver.service.LoggerService;

public class ValleyWarQueryUserRankCallbackEvent extends ValleyWarCallbackEvent {
    public static Class<RPCValleyWarQueryUserRank.Response> clazz = RPCValleyWarQueryUserRank.Response.class;

    private RPCValleyWarQueryUserRank.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyWarQueryUserRank.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyWarQueryUserRank-res:" + response);

        this.commitToSend(this.response);
        if (response.success) {
        	RPCValleyWarQueryUserRank.Response res = new RPCValleyWarQueryUserRank.Response();
            this.commitToSend(res);
        }

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
