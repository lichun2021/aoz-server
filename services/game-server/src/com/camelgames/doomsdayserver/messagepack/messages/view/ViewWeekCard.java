package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.WeekCardConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class ViewWeekCard extends MessageBase implements ArrayView {

    WeekCardConf conf;
    float price;
    Integer overrideGid;
    Integer overrideType;
    String overrideProductId;
    String overridePaymentChannel;
    Integer overrideGems;

    public void setVirtualClaimAll(int gid, int type, String productId, String channel, int gems) {
        this.overrideGid = Integer.valueOf(gid);
        this.overrideType = Integer.valueOf(type);
        this.overrideProductId = productId;
        this.overridePaymentChannel = channel;
        this.overrideGems = Integer.valueOf(gems);
    }

    @MessageField(name = "ld")
    public Integer leftDays;

    @MessageField(name = "rew_lt")
    public Integer rewardTimeLeft;

    @MessageField(name = "et")
    public Integer endTimes;
    
    public List<Reward> rewards = Lists.newArrayList();
    public List<Reward> extRewards = Lists.newArrayList();
    public List<ViewWeekCardVipReward> vipRewards = Lists.newArrayList();

    public void setConf(WeekCardConf conf) {
        this.conf = conf;
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return rewards;
    }

    @MessageField(name = "e_r")
    public List<Reward> getExtRewards() {
        return extRewards;
    }

    @MessageField(name = "gems")
    public int getGems() {
        if (overrideGems != null) return overrideGems.intValue();
        return conf == null ? 0 : conf.getGems();
    }

    @MessageField(name = "gid")
    public Integer getGid() {
        if (overrideGid != null) return overrideGid;
        return conf == null ? null : conf.getGid();
    }

    @MessageField(name = "p_ch")
    public String getPaymentChannel() {
        if (overridePaymentChannel != null) return overridePaymentChannel;
        return conf == null ? null : conf.getPaymentChannel();
    }

    @MessageField(name = "pid")
    public String getProductId() {
        if (overrideProductId != null) return overrideProductId;
        return conf == null ? null : conf.getProductId();
    }

    @MessageField(name = "pr")
    public Float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    @Override
    public Object getUniqueKey() {
        if (overrideGid != null) return overrideGid;
        return conf == null ? null : conf.getGid();
    }

    @MessageField(name = "ty")
    public int getWeekCardType() {
        if (overrideType != null) return overrideType.intValue();
        return conf == null ? 0 : conf.getType();
    }

    public void addRewards(List<Reward> list) {
        this.rewards = list;
    }

    public void addExtRewards(List<Reward> list) {
        this.extRewards = list;
    }

    @MessageField(name = "v_r")
    public List<ViewWeekCardVipReward> getVipRewards() {
        return vipRewards;
    }

    public void addVipRewards(List<ViewWeekCardVipReward> list) {
        this.vipRewards = list;
    }
    
    protected Integer aozCoinPrice;

    @MessageField(name = "aoz_coin_p")
    public Integer getAOZCoinPrice() {
        return aozCoinPrice;
    }

    public void setAOZCoinPrice(Integer aozCoinPrice) {
        this.aozCoinPrice = aozCoinPrice;
    }

}
