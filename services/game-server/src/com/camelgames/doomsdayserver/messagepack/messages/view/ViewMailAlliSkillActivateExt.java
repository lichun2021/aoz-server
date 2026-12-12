package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAlliSkillActivateExt extends MessageBase {
    @MessageField(name = "name")
    public String name;

    @MessageField(name = "gid")
    public int gid;

    @MessageField(name = "lv")
    public int level;

    @MessageField(name = "tgid")
    public int targetGid;

    @MessageField(name = "dname")
    public String dname;
}
