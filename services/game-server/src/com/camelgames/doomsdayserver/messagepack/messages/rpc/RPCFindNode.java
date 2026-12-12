package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
public class RPCFindNode {

    @MessageAction(action = RPCAction.findNode)
    public static class Request extends RequestMessage {
        @MessageField(name = "lv")
        public int level;
        @MessageField(name = "mlv")
        public Integer minLevel;
        @MessageField(name = "gid")
        public int nodeGid;

        @MessageField(name = "f_h", comments = "是否只筛选满血节点，只针对活动怪生效")
        public Boolean fullHp;
    }

    @MessageAction(action = RPCAction.findNode)
    public static class Response extends ResponseMessage {
        @MessageField(name = "x")
        public int x;
        @MessageField(name = "y")
        public int y;
    }

}
