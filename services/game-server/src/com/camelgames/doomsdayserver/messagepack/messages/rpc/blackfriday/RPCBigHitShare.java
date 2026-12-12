package com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPCBigHitShare
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday.RPCBigHitShare.java
 * @Description: 暴击分享
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 22-01-05
 */
public class RPCBigHitShare {
    @MessageAction(action = RPCAction.bigHitShare)
    public static class Request extends RequestMessage {
        @MessageField(name = "world", comments = "世界聊天频道,此值为true")
        public Boolean world;
    }

}
