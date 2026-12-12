package com.camelgames.iconserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

/**
 * 限制审核数量
 */
public class RPCApproveIcon {

    @MessageAction(action = RPCAction.approveIcon)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "status")
        public String status; // Map<Long, Integer>
    }

    @MessageAction(action = RPCAction.approveIcon)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "failed")
        public List<Long> syncGameServerFailList = Lists.newArrayList();
    }

}
