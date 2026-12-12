package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class BaseResponseMessage extends MessageBase {

    @MessageField(name = "succ")
    public boolean success;

    @MessageField(name = "err")
    public int error;
    
    @MessageField(name = "err_t")
    public int errorTime;
    
    @MessageField(name = "err_text")
    public String errorText;

    @MessageField(name = "ai")
    public Integer antiIndulged;
    
    @MessageField(name = "action")
    public int getAction() {
        return super.getAction();
    }

}
