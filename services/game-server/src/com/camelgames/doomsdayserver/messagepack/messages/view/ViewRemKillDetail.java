package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewRemKillDetail extends MessageBase {

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "l")
    public Integer left;

    @MessageField(name = "m")
    public Integer max;

    @MessageField(name = "lv")
    public Integer lastLevel; //玩家最后通关的关卡，如果-1表示还没有通过任何一关

    @MessageField(name = "unlock")
    public Boolean unlock;

    //    @MessageField(name = "soliders")
    //    public List<Integer> soliders = Lists.newArrayList();
    //
    //    @MessageField(name = "cp")
    //    public float captiveProbability;
    //
    //    @MessageField(name = "cr")
    //    public float captiveRate;
    //
    //
    //    @MessageField(name = "r")
    //    public List<Reward> rewards = Lists.newArrayList();
    //
}
