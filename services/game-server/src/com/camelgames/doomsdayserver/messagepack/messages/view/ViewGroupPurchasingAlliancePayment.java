package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.GroupPurchasingAlliancePaymentConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewGroupPurchasingAlliancePayment extends MessageBase implements ArrayView {

    protected GroupPurchasingAlliancePaymentConf conf;
    
    protected float price;
    
    public void setConf(GroupPurchasingAlliancePaymentConf conf) {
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
    
    @MessageField(name = "s")
    public Integer getStage() {
        return conf == null ? null : conf.getStage();
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return conf == null ? null : conf.getRewards();
    }

    @MessageField(name = "ni")
    public String getNewItems() {
        return conf == null ? null : conf.getNewItems();
    }
}
