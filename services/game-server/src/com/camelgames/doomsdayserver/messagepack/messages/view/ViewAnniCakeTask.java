package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAnniCakeTask extends MessageBase {
    @MessageField(name = "id")
    public int id;
    @MessageField(name = "c")
    public int count;
    @MessageField(name = "t")
    public int target;
    @MessageField(name = "d")
    public String detail;
    @MessageField(name = "s")
    public int status;
    @MessageField(name = "j")
    public int jump;
}
