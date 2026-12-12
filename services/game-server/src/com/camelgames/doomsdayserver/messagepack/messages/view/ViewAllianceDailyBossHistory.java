package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceDailyBossHistory extends MessageBase {

    @MessageField(name = "b_id")
    public Integer bossId;

    @MessageField(name = "ind")
    public Integer bossIndex;

    @MessageField(name = "ft")
    public Long fightTime;

    @MessageField(name = "dp")
    public Long damagePoint;

    @MessageField(name = "k")
    public Integer kill; // 1:击杀 0:未击杀

    @MessageField(name = "pid")
    public Long playBackId;

}
