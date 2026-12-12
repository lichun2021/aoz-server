package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceAgenda;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDeleteAllianceAgenda {

    @MessageAction(action = RPCAction.deleteAllianceAgenda)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public Long id;
    }

    @MessageAction(action = RPCAction.deleteAllianceAgenda)
    public static class Response extends ResponseMessage {
        @MessageField(name = "items")
        public List<ViewAllianceAgenda> items; //删除完以后当前所有的联盟日程
    }

}
