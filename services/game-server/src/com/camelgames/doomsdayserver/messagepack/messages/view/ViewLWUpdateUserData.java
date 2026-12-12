package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewLWUpdateUserData extends MessageBase {

    @MessageField(name = "army")
    public List<Integer> army; // 空闲的士兵

    @MessageField(name = "wd")
    public List<Integer> wounded;// 伤兵

    @MessageField(name = "trm")
    public List<Integer> treatment;// 正在治疗的士兵

    @MessageField(name = "tr_t")
    public Integer treatmentTime; // 治疗剩余时间

    @MessageField(name = "blt")
    public Integer battleLeftTime; // 距离战斗开始时间 ,负数代表还有多少时间开始,正数代表还有多少时间结束

    @MessageField(name = "p_sc")
    public Integer personalScore; // 个人积分

    @MessageField(name = "t_sc")
    public Integer teamScore; // 团队积分

    @MessageField(name = "k_sc")
    public Integer killScore;// 杀敌积分

    @MessageField(name = "bhm")
    public Integer backHomeMojo; // 0:免费 100:付费

    @MessageField(name = "puppet")
    public List<Integer> puppet; // 空闲的士兵

    @MessageField(name = "mhp")
    public Integer maxHp;

    @MessageField(name = "chp")
    public Integer curHp;

    @MessageField(name = "c")
    public Long coupons;

    @MessageField(name = "ib")
    public List<Integer> itemBuffs;

    @MessageField(name = "ib2")
    public List<Integer> attackBuffs;

    @MessageField(name = "pi", comments = "1:未派出神兽1 0:派出了神兽1")
    public Integer petIdle;

    @MessageField(name = "pi2", comments = "1:未派出神兽2 0:派出了神兽2")
    public Integer petIdle2;

    @MessageField(name = "sn")
    public Integer taskNum;

    @MessageField(name = "sc")
    public Long survialCoupons;

    @MessageField(name = "t_st")
    public List<ViewTitanState> titanStates;

    @MessageField(name = "f_st")
    public List<ViewFighterState> fighterStates;

    @MessageField(name = "i_i")
    public List<Integer> itemInfos;

}
