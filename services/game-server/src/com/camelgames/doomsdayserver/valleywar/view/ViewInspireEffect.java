package com.camelgames.doomsdayserver.valleywar.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewInspireEffect extends MessageBase {

    @MessageField(name = "msg")
    public String msg;
    
    @MessageField(name = "v")
    public Integer value;

    @MessageField(name = "lv")
    public Integer level;
}
