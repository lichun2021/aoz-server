package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.GameEnums.AllianceRequestOperationType;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceRequestOperation {
    @MessageAction(action = RPCAction.allianceRequestOperation)
    public static class Request extends RequestMessage {
        @MessageField(name = "op_t")
        public AllianceRequestOperationType type;
        @MessageField(name = "aid")
        public Long allianceId;
        @MessageField(name = "uid")
        public Long userId;
        @MessageField(name = "imid", comments = "邀请邮件ID")
        public Long inviteMailId;
    }
}
