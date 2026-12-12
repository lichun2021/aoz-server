package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPCSendTeamRacingChatMessage
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCSendTeamRacingChatMessage.java
 * @Description: 组队聊天
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-06-28
 */
public class RPCSendTeamRacingChatMessage {


    @MessageAction(action = RPCAction.sendTeamRacingChatMessage)
    public static class Request extends RequestMessage {
        @MessageField(name = "m")
        public String message;
        @MessageField(name = "at_uid")
        public Long atUserId;
    }

}
