package com.camelgames.doomsdayserver.messagepack.messages.rpc.noviceguidance;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCNoviceGuidanceUpload {

    @MessageAction(action = RPCAction.noviceGuidanceUpload, comments = "上传活动新手引导完成,参数活动类型")
    public static class Request extends RequestMessage {

        @MessageField(name = "a_t", comments = "活动对应的类型")
        public Integer actType;

    }

    @MessageAction(action = RPCAction.noviceGuidanceUpload)
    public static class Response extends ResponseMessage {

    }

}
