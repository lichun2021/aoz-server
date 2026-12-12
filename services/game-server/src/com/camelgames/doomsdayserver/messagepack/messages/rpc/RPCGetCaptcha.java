package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetCaptcha {
    @MessageAction(action = RPCAction.getCaptcha)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.getCaptcha)
    public static class Response extends ResponseMessage {
        @MessageField(name = "cap_img")
        public byte[] captchaImg;

        @MessageField(name = "count_down", comments = "倒计时，单位是秒")
        public int countDown;
    }

}
