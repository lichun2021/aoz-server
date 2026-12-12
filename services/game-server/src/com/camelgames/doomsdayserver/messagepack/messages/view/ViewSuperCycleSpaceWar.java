package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSuperCycleSpaceWar extends MessageBase {

    @MessageField(name = "stage")
    public Integer stage; // 1.等待期 2.准备期 3.战斗中

    @MessageField(name = "tl")
    public Integer timeLeft;

    @MessageField(name = "wid")
    public Long warId;

    @MessageField(name = "u_s", comments = "个人积分")
    public Long userScore;

    @MessageField(name = "u_r", comments = "个人排名")
    public Long userRank;

    @MessageField(name = "a_s", comments = "个人积分")
    public Long alliScore;

    @MessageField(name = "a_r", comments = "个人排名")
    public Long alliRank;

    @MessageField(name = "t_r", comments = "总排名")
    public Long totalRank;

    @MessageField(name = "s_d", comments = "自己王国数据")
    public ViewSuperCycleRealm selfData;

    @MessageField(name = "o_d", comments = "对方王国数据")
    public ViewSuperCycleRealm otherData;

    @MessageField(name = "l_k")
    public Boolean lastKing;

    @MessageField(name = "k_c")
    public Long killCount;

    @MessageField(name = "d_c")
    public Long deadCount;

    @MessageField(name = "a_w")
    public Long atkWin;

    @MessageField(name = "d_w")
    public Long defWin;

}
