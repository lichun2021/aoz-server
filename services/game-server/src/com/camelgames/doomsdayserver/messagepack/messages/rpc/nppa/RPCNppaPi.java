package com.camelgames.doomsdayserver.messagepack.messages.rpc.nppa;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCNppaPi {

    @MessageAction(action = RPCAction.nppaPi)
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "p2", comments = "实名认证名字")
        public String name = "";

        @MessageField(name = "p3", comments = "实名认证身份证")
        public String number = "";

    }

    @MessageAction(action = RPCAction.nppaPi)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "pi")
        public String pi;

    }

}
