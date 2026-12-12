package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCMoveInnerBuilding {

    @MessageAction(action = RPCAction.moveInnerBuilding)
    public static class Request extends RequestMessage {
        @MessageField(name = "old_pos")
        public Integer oldPos;
        @MessageField(name = "new_pos")
        public Integer newPos;
        @MessageField(name = "mojo")
        public Boolean userMojo = false;
    }

}
