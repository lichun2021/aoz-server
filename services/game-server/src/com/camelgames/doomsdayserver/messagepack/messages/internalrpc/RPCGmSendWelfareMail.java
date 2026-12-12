package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.google.common.collect.Lists;

public class RPCGmSendWelfareMail {

    @MessageAction(action = RPCAction.gmSendWelfareMail, internal = true)
    public static class Request extends RequestMessage {

        @MessageField(name = "mail")
        public Boolean isSendMail; // 是否发送邮件
        
        @MessageField(name = "uids")
        public List<Long> userIds = Lists.newArrayList(); // 用户ID

        @MessageField(name = "rws")
        public List<Integer> rewards = Lists.newArrayList(); // 奖励

    }

    @MessageAction(action = RPCAction.gmSendWelfareMail, internal = true)
    public static class Response extends ResponseMessage {

        @MessageField(name = "result")
        public String result;

    }

}

