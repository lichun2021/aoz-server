package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCollectMail {

    @MessageAction(action = RPCAction.collectMail, comments = "收藏邮件")
    public static class Request extends RequestMessage {
        @MessageField(name = "mail_id", comments = "收藏id(如果已经收藏 则取消收藏)")
        public long mailId;

        @MessageField(name = "m_type", comments = "收藏类型 默认为1")
        public Integer mType;
    }

}
