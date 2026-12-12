package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCValleyNodeBuff {


    @MessageAction(action = RPCAction.valleyNodeBuff, comments = "同步节点buff")
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "w_id")
        public long warId;

        @MessageField(name = "n_id")
        public long nodeId;

        @MessageField(name = "i_b")
        public List<Integer> itemBuffs;

    }
}
