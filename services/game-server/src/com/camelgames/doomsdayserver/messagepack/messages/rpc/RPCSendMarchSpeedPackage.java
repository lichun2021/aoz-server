package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSendMarchSpeedPackage {
    @MessageAction(action = RPCAction.sendMarchSpeedPackage)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid")
        public Integer gid;
        @MessageField(name = "lv")
        public Integer level;
        @MessageField(name = "count")
        public Integer count;
        @MessageField(name = "mojo")
        public Integer mojo;
        @MessageField(name = "msg")
        public String message;
    }

}
