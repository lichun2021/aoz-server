package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewZombiePet extends MessageBase implements ArrayView {

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "h_lv")
    public Integer healthLevel;

    @MessageField(name = "h_exp")
    public Integer healthExp;
    
    @MessageField(name = "in_lv")
    public Integer intimacyLevel;

    @MessageField(name = "in_exp")
    public Integer intimacyExp;
    
    @MessageField(name = "name")
    public String name;
    
    @MessageField(name = "f_h_c")
    public Integer freeHealCount;
    
    @MessageField(name = "l_f_h_t")
    public Integer lastFreeHealTime;
    
    @MessageField(name = "g_h_c")
    public Integer goldHealCount;
    
    @MessageField(name = "f_in_cout")
    public Integer freeIntimacyCount;//今日免费亲密度的次数
    
    @MessageField(name = "l_f_in_time")
    public Integer lastFreeIntimacyTime;//上次免费亲密度剧情时间
    
    @MessageField(name = "gift_in_co")
    public Integer giftIntimacyCount;//今日亲密度送礼次数
    
    @MessageField(name = "ex_s")
    public Integer exploreStatus;//探索状态    0 空闲   1探索    2 可收获
    
    @MessageField(name = "ex_st")
    public Integer exploreStartTime;
    
    @MessageField(name = "ex_et")
    public Integer exploreEndTime;
    
    @MessageField(name = "ex_c")
    public Integer exploreCount;//今天探索次数
    
    @MessageField(name = "ex_f_r_c")
    public Integer exploreFreeRefreshCount;//探索免费刷新次数
    
    @MessageField(name = "ex_gold_r_c")
    public Integer exploreGoldRefreshCount;//探索黄金刷新次数;
    
    @MessageField(name = "la_ex_r_rf_t")
    public Integer lastExploreRewardRefreshTime;//探索奖励自动刷新时间
    
    @MessageField(name = "ex_re_qu")
    public Integer exploreRewardQuality;//对应奖励品质
    
    @MessageField(name = "ex_re_gid")
    public Integer exploreRewardGid;//对应奖励gid
    
    @MessageField(name = "ex_rewards")
    public List<Reward> exploreRewards;//奖励
    
    @MessageField(name = "c_n_c")
    public Integer changeNameCount;
    
    @MessageField(name = "tou_exp")
    public Integer touchExp;//今日触碰经验
    
    @MessageField(name = "can_date_count")
    public Integer canDateCount;//可约会总次数
    
    @MessageField(name = "to_date_cou")
    public Integer todayDateCount;//今日约会次数
    
    @MessageField(name = "coll_gids")
    public List<Integer> collectGids;//收集的剧情
    
    @MessageField(name = "gro_rew")
    public List<Integer> groupRewardStatus;//剧情收集组可领取情况 groupId,status, status:-1不可领取  0 可领取 1已领取

    @MessageField(name = "power", comments = "宝宝战力(康复+亲密+潜能部件+战斗技能)")
    public Integer power;

    @MessageField(name = "fi", comments = "宝宝激活倒计时结束时间戳(秒), 0表示无倒计时")
    public Integer finishTime;

    @MessageField(name = "s", comments = "宝宝激活状态: 0=未激活(X拯救计划/倒计时中), 1=已激活")
    public Integer status;


    @Override
    public Object getUniqueKey() {
        return gid;
    }

}
