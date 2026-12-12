package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCValleySpyShare {
    @MessageAction(action = RPCAction.valleySpyShare, comments = "勇者侦察邮件分享")
    public static class Request extends RequestMessage {

        @MessageField(name = "war_id")
        public long warId; // 抽奖id

        @MessageField(name = "node_id")
        public int nodeId;

        @MessageField(name = "index")
        public int index;

        @MessageField(name = "a_m")
        public String allimsg;
    }

}
