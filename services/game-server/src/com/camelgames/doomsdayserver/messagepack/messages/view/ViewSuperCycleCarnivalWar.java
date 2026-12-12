package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSuperCycleCarnivalWar extends MessageBase {

    @MessageField(name = "stage", comments = "状态  0:准备 1:战斗 2:结束")
    public Integer stage;

    @MessageField(name = "tl", comments = "倒计时")
    public Long timeLeft;

    @MessageField(name = "war_id", comments = "激战warId")
    public Long warId;

    @MessageField(name = "u_s", comments = "个人积分")
    public Long userScore;

    @MessageField(name = "u_r", comments = "个人排名")
    public Long userRank;

    @MessageField(name = "t_r", comments = "总排名")
    public Long totalRank;

    @MessageField(name = "s_d", comments = "自己王国数据")
    public ViewSuperCycleRealm selfData;

    @MessageField(name = "o_d", comments = "对方王国数据")
    public ViewSuperCycleRealm otherData;

    @MessageField(name = "hospital")
    public ViewSuperCarnivalWarHospital hospital;
    
    @MessageField(name = "s_h", comments = "是否是争夺殿玩法")
    public Boolean seizeHall;

    @MessageField(name = "s_c_a_c", comments = "激战争夺殿进攻时间")
    public Integer superCarnivalSeizeHallAttackClock;

}
