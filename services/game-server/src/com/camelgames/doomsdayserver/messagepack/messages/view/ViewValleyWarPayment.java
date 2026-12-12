package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.configs.ValleyWarPaymentConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewValleyWarPayment extends MessageBase implements ArrayView {

    protected ValleyWarPaymentConf conf;

    protected float price;

    public void setConf(ValleyWarPaymentConf conf) {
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
    
    @MessageField(name = "ic")
    public String getIcon() {
        return conf == null ? null : conf.getIcon();
    }
    
    @MessageField(name = "c")
    public int getCoin() {
        return conf == null ? 0 : conf.getCoin();
    }
    
    @MessageField(name = "o")
    public int getOrder() {
        return conf == null ? 0 : conf.getOrder();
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
