package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.FifthAnniversaryGiveFlowerPayConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewFifthAnniversaryGiveFlowerPayment extends MessageBase {

    protected FifthAnniversaryGiveFlowerPayConf conf;
    protected float price;
    protected Integer aozCoinPrice;
    protected Integer payCount;

    public void setConf(FifthAnniversaryGiveFlowerPayConf conf) {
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

    @MessageField(name = "co")
    public Integer getFlower() {
        return conf == null ? null : conf.getFlower();
    }

    @MessageField(name = "sp_re")
    public List<Reward> getSpecialReward() {
        return conf == null ? null : conf.getSpecialRewards();
    }

    @MessageField(name = "ic")
    public String getIcon() {
        return conf == null ? null : conf.getIcon();
    }

    @MessageField(name = "p_c")
    public Integer getPayCount() { return payCount; }

    public void setPayCount(Integer payCount) {
        this.payCount = payCount;
    }
}
