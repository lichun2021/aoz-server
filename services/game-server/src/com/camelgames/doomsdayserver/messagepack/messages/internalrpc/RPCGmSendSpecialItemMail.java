package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCGmSendSpecialItemMail {

    @MessageAction(action = RPCAction.gmSendSpecialItemMail, internal = true)
    public static class Request extends RequestMessage {

        @MessageField(name = "type", comments = "nil, 0:发送添加到桌面奖励邮件 1:发送每日登录邮件")
        public Integer type;

        @MessageField(name = "uids")
        public List<Long> userIds = Lists.newArrayList(); // 用户ID

    }
}
