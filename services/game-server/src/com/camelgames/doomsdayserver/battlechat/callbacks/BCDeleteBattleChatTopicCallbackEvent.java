package com.camelgames.doomsdayserver.battlechat.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCDeleteBattleChatTopic;
import com.camelgames.doomsdayserver.service.LoggerService;

public class BCDeleteBattleChatTopicCallbackEvent extends BCCallbackEvent {

    public static Class<RPCDeleteBattleChatTopic.Response> clazz = RPCDeleteBattleChatTopic.Response.class;

    private RPCDeleteBattleChatTopic.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCDeleteBattleChatTopic.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCDeleteBattleChatTopic-res:" + response);
        this.commitToSend(this.response);
    }

    @Override
    public String getId() {
        return UUID.randomUUID().toString();
    }

}
