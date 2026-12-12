package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.configs.TitanActivePaymentConf;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTitanActivePayment extends MessageBase {
    protected TitanActivePaymentConf conf;

    protected float price;

    public void setConf(TitanActivePaymentConf conf) {
        this.conf = conf;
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

    @MessageField(name = "ty")
    public Integer getType() {
        return conf == null ? null : conf.getType();
    }

    public void setPrice(float price) {
        this.price = price;
    }

    @MessageField(name = "r")
    public List<Integer> getReward() {
        return RewardUtil.toList(conf.getRewards());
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
