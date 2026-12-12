package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCommonPopPanel;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCCommPanelInfo {
    @MessageAction(action = RPCAction.commPanelInfo)
    public static class Request extends RequestMessage {
        @MessageField(name = "s_type")
        public Integer subType;
    }
    
    @MessageAction(action = RPCAction.commPanelInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "v_comm_p_panel")
        public ViewCommonPopPanel viewCommonPopPanel;
    }
}
