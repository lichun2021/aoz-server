package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSearchAllianceList {
    @MessageAction(action = RPCAction.searchAllianceList)
    public static class Request extends RequestMessage {
        @MessageField(name = "keyword")
        public String keyword;
        @MessageField(name = "op")
        public Boolean openPanel;// true :第一次打开板子时，服务器把缓存数据清空, false:其他情况
    }

    @MessageAction(action = RPCAction.searchAllianceList)
    public static class Response extends ResponseMessage {
        @MessageField(name = "allis")
        public List<ViewAlliance> alliances;
    }
}
