package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKAllianceField;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCTKMyFieldInfo {
    
    @MessageAction(action = RPCAction.tkMyFieldInfo, comments = "战场信息")
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public long warId;
    }
    
    @MessageAction(action = RPCAction.tkFieldInfo, comments = "战场信息")
    public static class Response extends ResponseMessage {
        @MessageField(name = "m_f")
        public List<ViewTKAllianceField> myFields = Lists.newArrayList();
    }
}
