package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUserBattleStat extends MessageBase {
    @MessageField(name = "win")
    public Integer winCount;
    @MessageField(name = "lose")
    public Integer loseCount;
    @MessageField(name = "att_w")
    public Integer attackWin;
    @MessageField(name = "att_l")
    public Integer attackLose;
    @MessageField(name = "def_w")
    public Integer defenceWin;
    @MessageField(name = "dtc")
    public Integer detectCount;
    @MessageField(name = "kil")
    public Long killCount;
    @MessageField(name = "die")
    public Integer deathCount;
    @MessageField(name = "cure")
    public Integer cureCount;
}
