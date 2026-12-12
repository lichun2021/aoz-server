package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUserGmMessage extends MessageBase implements ArrayView {

    @MessageField(name = "id")
    public long id;

    @MessageField(name = "msg")
    public String message; // 原始内容

    @MessageField(name = "time")
    public long sendTime;
    
    @MessageField(name = "gm")
    public int gm;
    
    @MessageField(name = "read")
    public int read;

    @MessageField(name = "flash")
    public boolean flash;

    
    @Override
    public Object getUniqueKey() {
        return id;
    }

}
