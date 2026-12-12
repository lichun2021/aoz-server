package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSSOInviteByUser {

    @MessageAction(action = RPCAction.ssoInviteByUser)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public Long userId;

        @MessageField(name = "in_co")
        public String inviteCode;
    }

    @MessageAction(action = RPCAction.ssoInviteByUser)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "s_id")
        public Integer serverId;

        @MessageField(name = "i_b_u_id")
        public Long inviteByUserId;
    }
}
