package com.camelgames.doomsdayserver.battlechat.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCLikeBattleChatTopic;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.BadWordManager;

public class BCLikeBattleChatTopicCallbackEvent extends BCCallbackEvent {

    public static Class<RPCLikeBattleChatTopic.Response> clazz = RPCLikeBattleChatTopic.Response.class;

    private RPCLikeBattleChatTopic.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLikeBattleChatTopic.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCLikeBattleChatTopic-res:" + response);
        if (this.response.success) {
            long userId = this.response.innerReq.userId;
            if (this.response.topic != null) {
                this.response.topic.content = BadWordManager.instance.removeInvalidWords(this.response.topic.content);
            }
            this.response.userId = userId;
        }
        this.commitToSend(this.response);
    }

    @Override
    public String getId() {
        return UUID.randomUUID().toString();
    }

}
