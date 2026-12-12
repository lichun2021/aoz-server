package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCGetAlliancePopularityList {

    @MessageAction(action = RPCAction.getAlliancePopularityList)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "aid")
        public long allianceId;
        
        @MessageField(name = "type",comments = "1表示月度声望 2表示年度声望")
        public int type;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAlliancePopularityList)
    public static class Response extends ResponseMessage {
        @MessageField(name = "members")
        public List<ViewUserSimple> members;
    }
}
