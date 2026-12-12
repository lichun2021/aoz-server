package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.UraniumWishCardPayConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewUraniumWishCardPayment extends MessageBase implements ArrayView {

    protected UraniumWishCardPayConf conf;
    protected float price;
    protected int aozPrice;
    protected List<Reward> rewards;

    public UraniumWishCardPayConf getConf() {
        return conf;
    }

    public void setConf(UraniumWishCardPayConf conf) {
        this.conf = conf;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public void setAozPrice(int aozPrice) {
        this.aozPrice = aozPrice;
    }

    public void setRewards(List<Reward> rewards) {
        this.rewards = rewards;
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

    @MessageField(name = "p")
    public Float getPrice() {
        return price;
    }

    @MessageField(name = "aoz_coin_p")
    public int getAozPrice() {
        return aozPrice;
    }

    @MessageField(name = "t")
    public List<Reward> getRewards() {
        return rewards;
    }

    @MessageField(name = "cnt")
    public Integer getBuyCount() {
        return conf == null ? 0 : conf.getBuyCount();
    }

    @Override
    public Object getUniqueKey() {
        return conf.getGid();
    }
}
