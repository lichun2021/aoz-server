package com.camelgames.doomsdayserver.survivalwar.callback;

import java.util.UUID;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWUseItemSyncChat;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.LoggerService;

public class SWUseItemSyncChatCallback extends SWCallbackEvent {
    public static Class<RPCSWUseItemSyncChat.Response> clazz = RPCSWUseItemSyncChat.Response.class;

    private RPCSWUseItemSyncChat.Response response;


    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWUseItemSyncChat.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWUseItemSyncChat-res:" + response);
        if (this.response.success) {
    		AllianceChat chatMsg = ChatService.instance.addSurvivalWarUseItem2(this.response.allianceId,this.response.nodeId, this.response.score,this.response.fromUserName,this.response.fromAllianceShortName);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }
}
