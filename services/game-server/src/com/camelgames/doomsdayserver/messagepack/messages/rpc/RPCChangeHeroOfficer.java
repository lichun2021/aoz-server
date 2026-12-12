package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCChangeHeroOfficer {
    @MessageAction(action = RPCAction.changeHeroOfficer)
    public static class Request extends RequestMessage {
        @MessageField(name = "t", required = true)
        public int heroType;

        @MessageField(name = "pos1")
        public int pos1;

        @MessageField(name = "pos2")
        public int pos2;
        
        @MessageField(name = "pos3")
        public int pos3;

        @MessageField(name = "pos4")
        public int pos4;
        
        @MessageField(name = "pos5")
        public int pos5;
        
        @MessageField(name = "pos6")
        public int pos6;
    }

}
