package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewMailNpc4Success extends MessageBase {

    @MessageField(name = "x")
    public Integer x;

    @MessageField(name = "y")
    public Integer y;

    @MessageField(name = "w")
    public Integer winLevel;

    @MessageField(name = "t")
    public ViewMailNpc4TroopData total;

    @MessageField(name = "s")
    public ViewMailNpc4TroopData self;

    @MessageField(name = "l")
    public List<ViewMailNpc4TroopData> levels = Lists.newArrayList();

    @MessageField(name = "e_r")
    public List<Reward> extReward;//活动额外奖励
    @MessageField(name = "npc4_t")
    public Integer type = 0; // 0:集结远古遗迹 1:王者挑战, 2:个人遗迹


    @MessageField(name = "a_rem_w")
    public Boolean attackRemWin;

    @MessageField(name = "a_rem_g")
    public Integer attackRemGid;

    @MessageField(name = "a_rem_lv")
    public Integer attackRemLevel;

    //    @MessageField(name = "a_rem_s")
    //    public List<Integer> captiveSoldiers = Lists.newArrayList();

    @MessageField(name = "xp")
    public Integer xp;
    
    @MessageField(name = "pbid")
    public Long playBackId;

    //    @MessageField(name = "pxp")
    //    public Integer petXp;
}
