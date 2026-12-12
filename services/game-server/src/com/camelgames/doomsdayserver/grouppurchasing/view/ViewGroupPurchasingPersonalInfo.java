package com.camelgames.doomsdayserver.grouppurchasing.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewGroupPurchasingPersonalInfo extends MessageBase {
    
    @MessageField(name = "s")
    public Integer score;
    
    @MessageField(name = "t")
    public List<ViewGroupPurchasingPersonalTask> tasks = Lists.newArrayList();
    
    @MessageField(name = "l_r")
    public List<String> lotteryResult = Lists.newArrayList(); 
    
    @MessageField(name = "r")
    public List<List<Reward>> rewards = Lists.newArrayList();
    
    @MessageField(name = "l")
    public String lottery;
    
    @MessageField(name = "lrd")
    public Integer lotteryReward; // -1 未开奖  0 未中奖  1 中奖 2 已领取
    
    @MessageField(name = "alli_p")
    public Boolean alliancePay;
    
    @MessageField(name = "svr_p")
    public Boolean serverPay;
    
    @MessageField(name = "b_a")
    public ViewAlliance alli;
}
