package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCCrossUpdateCycleGroupData {
    @MessageAction(action = RPCAction.crossUpdateCycleGroupData)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "t")
        public Integer type;
        @MessageField(name = "i1")
        public Integer int1;
        @MessageField(name = "i2")
        public Integer int2;
        @MessageField(name = "f1")
        public Float float1;
        @MessageField(name = "lt1")
        public List<Integer> list1;
        @MessageField(name = "lt2")
        public List<String> list2;
    }
}
