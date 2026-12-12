package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ExpeditionWarPreparePaymentConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewExpeditionWarPreparePayment extends MessageBase {

    protected ExpeditionWarPreparePaymentConf conf;

    protected float price;
    protected Integer aozCoinPrice;
    protected Integer leftCount;

    public void setConf(ExpeditionWarPreparePaymentConf conf) {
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

    public void setPrice(float price) {
        this.price = price;
    }

    @MessageField(name = "aoz_coin_p")
    public Integer getAOZCoinPrice() {
        return aozCoinPrice;
    }

    public void setAOZCoinPrice(Integer aozCoinPrice) {
        this.aozCoinPrice = aozCoinPrice;
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return conf == null ? null : conf.getRewards();
    }

    @MessageField(name = "t_t")
    public Integer getTaskType() { return conf == null ? null : conf.getTaskType(); }

    @MessageField(name = "co")
    public Integer getCount() { return conf == null ? null : conf.getCount(); }

    @MessageField(name = "l_co")
    public Integer getLeftCount() { return this.leftCount; }

    public void setLeftCount(Integer leftCount) {
        this.leftCount = leftCount;
    }
}
