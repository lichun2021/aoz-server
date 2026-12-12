package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewPetSkill extends MessageBase implements ArrayView {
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
    @MessageField(name = "slot")
    public int slot;

    @Override
    public Object getUniqueKey() {
        return id;
    }
}
