package com.camelgames.doomsdayserver.messagepack.messages;

import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseResponseMessage;

public class ResponseMessage extends BaseResponseMessage {
    @MessageField(name = "commResp")
    public CommonResponseMessage commonResponse = new CommonResponseMessage();

    @MessageField(name = "sid")
    public Integer sid;
    
    @MessageField(name = "tran_sid" ,client=false)
    public Integer transSid;

    @MessageField(name = "dropResp", client = false)
    public Boolean dropResp;
}
