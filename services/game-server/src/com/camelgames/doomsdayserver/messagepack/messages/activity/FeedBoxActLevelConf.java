package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class FeedBoxActLevelConf  extends MessageBase {
    @MessageField(name = "lvl")
    public int level;
    @MessageField(name = "exp")
    public int exp;
    @MessageField(name = "gem_price")
    public int gemPrice;
    @MessageField(name = "rwd1")
    public List<Reward> reward1 = new ArrayList<Reward>();
    @MessageField(name = "rwd2")
    public List<Reward> reward2 = new ArrayList<Reward>();
    @MessageField(name = "model_level")
    public int modelLevel;
}
