package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.TkHuntTreasurePaymentConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTkHuntTreasurePayment extends MessageBase implements ArrayView {

    protected TkHuntTreasurePaymentConf conf;

    protected float price;

    public void setConf(TkHuntTreasurePaymentConf conf) {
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

    @MessageField(name = "rwd")
    public Reward getReward() {
        return conf == null ? null : conf.getRewards().get(0);
    }

    public void setPrice(float price) {
        this.price = price;
    }
    
    protected Integer aozCoinPrice;

    @MessageField(name = "aoz_coin_p")
    public Integer getAOZCoinPrice() {
        return aozCoinPrice;
    }

    public void setAOZCoinPrice(Integer aozCoinPrice) {
        this.aozCoinPrice = aozCoinPrice;
    }

    @Override
    public Object getUniqueKey() {
        return conf.getGid();
    }
}
