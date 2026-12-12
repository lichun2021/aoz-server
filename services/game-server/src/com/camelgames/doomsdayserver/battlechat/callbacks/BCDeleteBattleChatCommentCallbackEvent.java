package com.camelgames.doomsdayserver.battlechat.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCDeleteBattleChatComment;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.BadWordManager;

public class BCDeleteBattleChatCommentCallbackEvent extends BCCallbackEvent {

    public static Class<RPCDeleteBattleChatComment.Response> clazz = RPCDeleteBattleChatComment.Response.class;

    private RPCDeleteBattleChatComment.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCDeleteBattleChatComment.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCDeleteBattleChatComment-res:" + response);
        if (this.response.success) {
            if (this.response.topic != null) {
                this.response.topic.content = BadWordManager.instance.removeInvalidWords(this.response.topic.content);
            }
        }
        this.commitToSend(this.response);
    }

    @Override
    public String getId() {
        return UUID.randomUUID().toString();
    }

}
