package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWRank;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRWQueryRank {
    @MessageAction(action = RPCAction.rwQueryRank)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.rwQueryRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "t_r")
        public ViewRWRank totalRank;
        @MessageField(name = "f_r_1")
        public ViewRWRank fightRank1;
        @MessageField(name = "f_r_2")
        public ViewRWRank fightRank2;
        @MessageField(name = "f_r_3")
        public ViewRWRank fightRank3;
    }
}
