package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewShareFighter extends MessageBase {
    @MessageField(name = "gid")
    public int gid;

    @MessageField(name = "nu")
    public int number;

    @MessageField(name = "lv")
    public int level;

    @MessageField(name = "xp")
    public int xp;

    @MessageField(name = "na")
    public String name;

    @MessageField(name = "adv")
    public int advance;

    @MessageField(name = "adv_n")
    public int advanceNum;

    @MessageField(name = "po")
    public int power;

    @MessageField(name = "s_g")
    public int skinGid;

    @MessageField(name = "s_l")
    public int skinLevel;

    @MessageField(name = "sk")
    public List<ViewFighterSkill> skill;
}
