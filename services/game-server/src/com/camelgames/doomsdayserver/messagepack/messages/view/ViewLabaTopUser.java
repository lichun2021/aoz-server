package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewLabaTopUser extends MessageBase {
    @MessageField(name = "count")
    public int count;
    @MessageField(name = "usr")
    public ViewUserSimple user;
    @MessageField(name = "t")
    public int time;
  
}