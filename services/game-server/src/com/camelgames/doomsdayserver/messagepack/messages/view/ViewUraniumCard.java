package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.MonthCardConf;
import com.camelgames.doomsdayserver.configs.UraniumCardConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUraniumCard extends MessageBase implements ArrayView {

    private long uniqueId;
    UraniumCardConf conf;
    float price;
    int type;

    @MessageField(name = "ld")
    public Integer leftDays;

    @MessageField(name = "rew_lt")
    public Integer rewardTimeLeft;

    @MessageField(name = "e_t")
    public Integer expireTime;

    public void setConf(UraniumCardConf conf) {
        this.conf = conf;
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return conf == null ? null : conf.getRewards();
    }

    @MessageField(name = "gems")
    public int getGems() {
        return conf == null ? 0 : conf.getGems();
    }

    @MessageField(name = "gid")
    public Integer getGid() {
        return conf == null ? null : conf.getGid();
    }

    @MessageField(name = "p_ch")
    public String getPaymentChannel() {
        return conf == null ? null : conf.getPaymentChannel();
    }

    @MessageField(name = "pid")
    public String getProductId() {
        return conf == null ? null : conf.getProductId();
    }

    @MessageField(name = "pr")
    public Float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    @MessageField(name = "b")
    public List<Integer> getBuffs() {
        return this.conf == null ? new ArrayList<Integer>() : this.conf.getBuffs();
    }

    @MessageField(name = "unid")
    public long getUniqueId() {
        return uniqueId;
    }

    public void setUniqueId(long uniqueId) {
        this.uniqueId = uniqueId;
    }

    @Override
    public Object getUniqueKey() {
        return this.uniqueId;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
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
