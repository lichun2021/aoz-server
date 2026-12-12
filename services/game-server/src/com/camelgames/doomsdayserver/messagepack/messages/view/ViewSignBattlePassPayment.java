package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.SignBattlePassPayConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewSignBattlePassPayment extends MessageBase {
    protected SignBattlePassPayConf conf;
    protected float price;
    protected int aozPrice;

    public SignBattlePassPayConf getConf() {
        return conf;
    }

    public void setConf(SignBattlePassPayConf conf) {
        this.conf = conf;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public void setAozPrice(int aozPrice) {
        this.aozPrice = aozPrice;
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

    @MessageField(name = "re")
    public List<Reward> getReward() { return conf == null ? null : conf.getRewards(); }

    @MessageField(name = "pr")
    public Float getPrice() {
        return price;
    }

    @MessageField(name = "aoz_coin_p")
    public int getAozPrice() {
        return aozPrice;
    }
}
