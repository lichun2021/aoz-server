package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishAchieve;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCatchFishQueryAchieve {

    @MessageAction(action = RPCAction.catchFishQueryAchieve)
    public static class Request extends RequestMessage {
        
    }
    
    @MessageAction(action = RPCAction.catchFishQueryAchieve)
    public static class Response extends ResponseMessage {
        @MessageField(name = "a_v_l")
        public List<ViewCatchFishAchieve> achieveViewList;
    }
}
