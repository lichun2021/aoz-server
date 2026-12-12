package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailVisitNpc extends MessageBase {

    @MessageField(name = "s")
    public Boolean succeed;

    @MessageField(name = "u")
    public String userName;

    @MessageField(name = "res")
    public String res;

    @MessageField(name = "lvl")
    public Integer level;

    @MessageField(name = "gid")
    public Integer gid;

}
