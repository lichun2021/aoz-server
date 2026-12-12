package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.AllianceLogCategory;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceLog;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAllianceLogs {

    @MessageAction(action = RPCAction.getAllianceLogs)
    public static class Request extends RequestMessage {
        @MessageField(name = "s_id")
        public Long startId;
        @MessageField(name = "cate")
        public AllianceLogCategory category;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllianceLogs)
    public static class Response extends ResponseMessage {
        @MessageField(name = "clog")
        public ViewAllianceLog create;

        @MessageField(name = "logs")
        public List<ViewAllianceLog> logs = new ArrayList<ViewAllianceLog>();
    }

}
