package com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerRecord;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCFifthAnniversaryGiveFlowerMyRecord {

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerMyRecord)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerMyRecord)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s_r")
        public List<ViewGiveFlowerRecord> specialRecord = Lists.newArrayList();

        @MessageField(name = "n_r")
        public List<ViewGiveFlowerRecord> normalRecord = Lists.newArrayList();
    }
}
