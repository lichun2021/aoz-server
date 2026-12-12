package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewWeekCardVip extends MessageBase {

    @MessageField(name = "lvl")
    public Integer level;

    @MessageField(name = "xp")
    public Integer xp;

    @MessageField(name = "s")
    public List<Integer> scores = Lists.newArrayList();

    @MessageField(name = "z")
    public Integer zeroTime;
    
    @MessageField(name = "lvls")
    public List<ViewWeekCardVipLvl> levels = Lists.newArrayList();

    @MessageField(name = "tl")
    public Integer timeLeft; // 领奖的时间, -1不展示 0:可以领奖  >0 倒计时

}
