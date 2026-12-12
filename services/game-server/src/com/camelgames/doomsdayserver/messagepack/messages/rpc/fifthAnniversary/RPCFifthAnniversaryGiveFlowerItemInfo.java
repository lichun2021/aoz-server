package com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCFifthAnniversaryGiveFlowerItemInfo {

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerItemInfo)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerItemInfo)
    public static class Response extends ResponseMessage {

        @MessageField(name = "g_f_i")
        public List<ViewGiveFlowerItem> giveFlowerItems;

        @MessageField(name = "t_s")
        public List<Integer> tips;

        @MessageField(name = "c_m_s_l")
        public Integer currentMileStoneLevel;

        @MessageField(name = "t_m_s_l")
        public Integer totalMileStoneLevel;

    }
}
