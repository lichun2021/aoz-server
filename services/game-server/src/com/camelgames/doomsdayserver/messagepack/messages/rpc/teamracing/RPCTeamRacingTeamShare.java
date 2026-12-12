package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPCTeamRacingTeamShare
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCTeamRacingTeamShare.java
 * @Description: 分享聊天频道消息
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-09-27
 */
public class RPCTeamRacingTeamShare {
    @MessageAction(action = RPCAction.teamRacingTeamShare)
    public static class Request extends RequestMessage {
        @MessageField(name = "world", comments = "世界聊天频道,此值为true")
        public Boolean world;
    }

}
