package com.camelgames.doomsdayserver.survivalwar.view;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterState;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanState;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewSWUpdateUserData extends MessageBase {
    @MessageField(name = "all_army", comments = "所有士兵")
    public List<Integer> allArmy;
    @MessageField(name = "army", comments = "空闲的士兵")
    public List<Integer> army;
    @MessageField(name = "wd", comments = "伤兵")
    public List<Integer> wounded;
    @MessageField(name = "trm", comments = "正在治疗的士兵")
    public List<Integer> treatment;
    @MessageField(name = "tr_t", comments = "治疗剩余时间")
    public Integer treatmentTime;
    @MessageField(name = "blt", comments = "距离战斗开始时间 ,负数代表还有多少时间开始,正数代表还有多少时间结束")
    public Integer battleLeftTime;
    @MessageField(name = "p_sc", comments = "个人积分")
    public Integer personalScore;
    @MessageField(name = "t_sc", comments = "团队积分")
    public Integer teamScore;
    @MessageField(name = "k_sc", comments = "杀敌积分")
    public Integer killScore;
    @MessageField(name = "c")
    public Long coupons;
    @MessageField(name = "ib")
    public List<Integer> itemBuffs;
    @MessageField(name = "ib2")
    public List<Integer> attackBuffs;
    @MessageField(name = "sn")
    public Integer taskNum;
    @MessageField(name = "t_st")
    public List<ViewTitanState> titanStates;
    @MessageField(name = "f_st")
    public List<ViewFighterState> fighterStates;
    @MessageField(name = "score")
    public Long score;
    @MessageField(name = "cur_v")
    public Long curValue;
    @MessageField(name = "tar_v")
    public Long targetValue;
    @MessageField(name = "air_d")
    public List<ViewSWAirdrop> airdrops;
    @MessageField(name = "ins_a_tl",comments = "鼓舞增加的出兵上限")
    public Integer inspireAddTroopLimit;
    @MessageField(name = "ins_c")
    public Integer inspireCount;
    @MessageField(name = "u_rank_idx")
    public Integer rankIndex;
    @MessageField(name = "u_stage_r_tip", comments = "个人积分阶段奖励领取提示")
    public Boolean userStageRewardTip;
    @MessageField(name = "u_stage_r_f", comments = "个人积分阶段奖励领取完毕")
    public Boolean userStageRewardFinished;
}
