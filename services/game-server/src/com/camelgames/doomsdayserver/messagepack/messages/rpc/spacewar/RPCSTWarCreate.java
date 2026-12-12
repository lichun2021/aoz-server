package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSTWarCreate {

    @MessageAction(action = RPCAction.STWarCreate, internal = true)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "p1", client = false)
        public long warId;
        @MessageField(name = "p2", client = false)
        public int attackServerId;
        @MessageField(name = "p3", client = false)
        public int defendServerId;
        @MessageField(name = "p4", client = false)
        public long startTime;
        @MessageField(name = "p5", client = false)
        public long finishTime;
        @MessageField(name = "p6", client = false)
        public long weekStart;
        @MessageField(name = "p7", client = false)
        public long loopStart;
        @MessageField(name = "p8", client = false)
        public int status;
        @MessageField(name = "p9", client = false)
        public int result;
        @MessageField(name = "p10", client = false)
        public long attackScore;
        @MessageField(name = "p11", client = false)
        public long defendScore;
        @MessageField(name = "p12", client = false)
        public int attackKick;
        @MessageField(name = "p13", client = false)
        public int defendRecall;
        @MessageField(name = "p14", client = false)
        public int defendKick;
        @MessageField(name = "p15", client = false)
        public int attackRecall;
        @MessageField(name = "p16", client = false)
        public int attackDeclared;
        @MessageField(name = "p17", client = false)
        public int defendDeclared;
        @MessageField(name = "p18", client = false)
        public int attackReminded;
        @MessageField(name = "p19", client = false)
        public int defendReminded;
        @MessageField(name = "p20", client = false)
        public int attackRewarded;
        @MessageField(name = "p21", client = false)
        public int defendRewarded;
        @MessageField(name = "p22", client = false)
        public int revengeWar;
        @MessageField(name = "p23", client = false)
        public int revengeMail;

    }

}
