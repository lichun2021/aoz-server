package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKInspireAlli;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKBreakLog;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTKQueryInspire {

    @MessageAction(action = RPCAction.tkQueryInspire)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action = RPCAction.tkQueryInspire)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name = "alli")
        public List<ViewTKInspireAlli> alliances;
        
        @MessageField(name = "ci")
        public Boolean canInspire;
        
        @MessageField(name = "c")
        public Integer cost;

        @MessageField(name = "cnt", comments = "玩家增幅的次数")
        public Integer count;
        
        @MessageField(name = "d_cnt")
        public Integer destroyCount;
        
        @MessageField(name = "logs")
        public List<ViewTKBreakLog> logs;
    }
}
