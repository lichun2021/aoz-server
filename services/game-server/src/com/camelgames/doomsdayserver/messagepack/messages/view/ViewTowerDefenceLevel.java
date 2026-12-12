package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTowerDefenceLevel extends MessageBase {
    @MessageField(name = "lv")
    public int level;

    @MessageField(name = "s")
    public int star; //星级

    @MessageField(name = "r_sp")
    public int rewardStar; //已经领奖的星级
}
