package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageField;

public class ViewMailAlliancePve extends ViewMailPve {
    @MessageField(name = "score")
    public Integer score;

    @MessageField(name = "t_score")
    public Integer totalScore;

    @MessageField(name = "damage")
    public Long damage;

    @MessageField(name = "wave")
    public Integer wave;

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "lv")
    public Integer level;

    @MessageField(name = "x")
    public Integer x;

    @MessageField(name = "y")
    public Integer y;
    
    @MessageField(name = "defs")
    public List<ViewMailBattleUser> defenders;
    
    
    
    
    
    
    
    

}
