package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewPopPanelActivity extends MessageBase{
    
    @MessageField(name = "res")
    public String res;
    @MessageField(name = "jump")
    public long jump;
    @MessageField(name = "type")
    public int type;
    @MessageField(name = "is")
    public int is;
    @MessageField(name = "gid")
    public long gid;
    @MessageField(name = "title")
    public String title;
    @MessageField(name = "desc")
    public String desc;
}
