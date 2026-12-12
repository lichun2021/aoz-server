package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSuperCycleNormalWar extends MessageBase {

    @MessageField(name = "u_s", comments = "个人积分")
    public Long userScore;

    @MessageField(name = "u_r", comments = "个人排名")
    public Long userRank;

    @MessageField(name = "t_r", comments = "总排名")
    public Long totalRank;

}
