package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.configs.CatchFishFoodPayConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewCatchFishFoodPayment extends MessageBase implements ArrayView {

    protected CatchFishFoodPayConf conf;
    protected float price;
    protected Integer aozCoinPrice;

    public CatchFishFoodPayConf getConf() {
        return conf;
    }

    public void setConf(CatchFishFoodPayConf conf) {
        this.conf = conf;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public void setAozCoinPrice(Integer aozCoinPrice) {
        this.aozCoinPrice = aozCoinPrice;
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

    @MessageField(name = "c")
    public Integer getCount() {
        return conf == null ? null : conf.getFishFoodNum();
    }
    
    @MessageField(name = "p")
    public Float getPrice() {
        return price;
    }

    @MessageField(name = "aoz_coin_p")
    public Integer getAOZCoinPrice() {
        return aozCoinPrice;
    }
    
    @MessageField(name = "f_f_n")
    public Integer getFishFoodNum() {
        return conf == null ? 0 : conf.getFishFoodNum();
    }

    @MessageField(name = "icon")
    public String getIcon() {
        return conf == null ? null : conf.getIcon();
    }

    @MessageField(name = "v")
    public Integer getVisible() {
        return conf == null ? 0 : conf.getVisible();
    }

    @MessageField(name = "cnt")
    public Integer getDailyCount() {
        return conf == null ? 0 : conf.getDailyCount();
    }

    @Override
    public Object getUniqueKey() {
        return conf.getGid();
    }
}
