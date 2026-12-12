package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;

public class RPCUpdateGeTuiToken {

    @MessageAction(action = RPCAction.updateGetuiToken, comments = "更新个推token")
    public static class Request extends RequestMessage {
        @MessageField(name = "uid", comments = "当前上传个推的用户ID")
        public Long userId;

        @MessageField(name = "getui", comments = "个推用户标识字串")
        public String geTuiToken;
    }
}
