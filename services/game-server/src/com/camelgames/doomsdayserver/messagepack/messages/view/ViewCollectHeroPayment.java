package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.CollectHeroPayConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewCollectHeroPayment extends MessageBase implements ArrayView {

    protected CollectHeroPayConf conf;
    protected float price;
    protected Integer aozCoinPrice;
    // 还可以购买的次数
    protected Integer payCount = 0;

    public void setConf(CollectHeroPayConf conf) {
        this.conf = conf;
    }

    @MessageField(name = "gid")
    public Integer getGid() {
        return conf == null ? null : conf.getGid();
    }

    @MessageField(name = "hero_gid")
    public Integer getHeroGid() {
        return conf == null ? null : conf.getHeroGid();
    }

    @MessageField(name = "c")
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

    @MessageField(name = "p_c")
    public Integer getPayCount() {
        return payCount;
    }

    public void setPayCount(Integer payCount) {
        this.payCount = conf.getCount() - payCount;
    }

    @MessageField(name = "total")
    public Integer getTotalCount() {
        return conf == null ? null : conf.getCount();
    }

    @Override
    public Object getUniqueKey() {
        return conf.getGid();
    }
}
