package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWAllianceRecord;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.ArrayList;
import java.util.List;

public class RPCSWGetAllianceRecord {
    @MessageAction(action = RPCAction.swGetAllianceRecord)
    public static class Request extends RequestMessage {
        @MessageField(name = "l", comments = "获取条目")
        public Integer limit;
    }

    @MessageAction(action = RPCAction.swGetAllianceRecord)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<ViewSWAllianceRecord> records = new ArrayList<>();
    }
}
