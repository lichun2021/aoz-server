package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewAllianceBossFlag extends MessageBase {
    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "x")
    public Integer x;

    @MessageField(name = "y")
    public Integer y;

    
    @MessageField(name = "left_hp")
    public Integer leftHp;

    @MessageField(name = "total_hp")
    public Integer totalHp;

    @MessageField(name = "b_gid")
    public Integer bossGid;

    @MessageField(name = "lv", comments = "boss的等级")
    public Integer level;

    @MessageField(name = "def")
    public List<ViewUserSimple> defencerList;

    @MessageField(name = "tl")
    public Integer timeLeft;

    
    

}
