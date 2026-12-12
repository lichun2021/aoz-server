package com.camelgames.doomsdayserver.messagepack.messages.rpc.race;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliVsSync {

    @MessageAction(action = RPCAction.alliVsSync, internal = true)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "wid", client = false)
        public long warId;
        @MessageField(name = "ws", client = false)
        public int warStage;
        @MessageField(name = "atime", client = false)
        public long applyTime;
        @MessageField(name = "f32", client = false)
        public long fight32Time;
        @MessageField(name = "f16", client = false)
        public long fight16Time;
        @MessageField(name = "f8", client = false)
        public long fight8Time;
        @MessageField(name = "f4", client = false)
        public long fight4Time;
        @MessageField(name = "f2", client = false)
        public long fight2Time;
        @MessageField(name = "f1", client = false)
        public long fight1Time;
        @MessageField(name = "fe", client = false)
        public long finishedTime;
        @MessageField(name = "w1", client = false)
        public long winAllianceId;
        @MessageField(name = "w2", client = false)
        public String winFullName = "";
        @MessageField(name = "w3", client = false)
        public String winShortName = "";
        @MessageField(name = "w4", client = false)
        public int winServerId;
    }

}
