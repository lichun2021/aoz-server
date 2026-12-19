package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTitanSkill extends MessageBase implements ArrayView {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "gid")
    public int gid;
    @MessageField(name = "l")
    public int level;
    @MessageField(name = "xp")
    public int xp;
    @MessageField(name = "act")
    public boolean active;
    @MessageField(name = "ty")
    public int type;
    @MessageField(name = "titan_type")
    public int titanType;
    @MessageField(name = "star")
    public int star;

    @Override
    public Object getUniqueKey() {
        return id;
    }
}
