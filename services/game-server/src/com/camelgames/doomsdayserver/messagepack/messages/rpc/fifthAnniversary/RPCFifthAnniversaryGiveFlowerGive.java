package com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCFifthAnniversaryGiveFlowerGive {

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerGive)
    public static class Request extends RequestMessage {

        @MessageField(name = "g_uid")
        public long giveUserId;

        @MessageField(name = "g_sid")
        public int giveServerId;

        @MessageField(name = "e_id")
        public int effectId;

        @MessageField(name = "c")
        public int count;

    }

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerGive)
    public static class Response extends ResponseMessage {

        @MessageField(name = "g_f_i")
        public List<ViewGiveFlowerItem> giveFlowerItems;

        @MessageField(name = "g_f_u_r")
        public ViewUserSimple giveFlowerUserRank;
    }
}
