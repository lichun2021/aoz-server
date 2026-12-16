package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewFighter extends MessageBase implements ArrayView {
    @MessageField(name = "n")
    public String name;
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "num")
    public int number;
    @MessageField(name = "gid")
    public int gid;
    @MessageField(name = "lv")
    public int level;
    @MessageField(name = "st")
    public int status;
    @MessageField(name = "xp")
    public int xp;
    @MessageField(name = "adv")
    public int advance;
    @MessageField(name = "adv_n")
    public int advanceNum;
    @MessageField(name = "idle")
    public boolean idle;
    @MessageField(name = "power")
    public int power;
    @MessageField(name = "s_g")
    public int skinGid;

    @MessageField(name = "s_l")
    public int skinLevel = -1;

    @Override
    public Object getUniqueKey() {
        return id;
    }
}
