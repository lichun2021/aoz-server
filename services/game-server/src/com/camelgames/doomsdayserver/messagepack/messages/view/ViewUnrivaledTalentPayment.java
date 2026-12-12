package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.configs.UnrivaledTalentPayConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUnrivaledTalentPayment extends MessageBase implements ArrayView {
    protected UnrivaledTalentPayConf conf;
    protected float price;
    protected int aozPrice;

    @Override
    public Object getUniqueKey() {
        return conf.getGid();
    }

    public UnrivaledTalentPayConf getConf() {
        return conf;
    }

    public void setConf(UnrivaledTalentPayConf conf) {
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

    @MessageField(name = "p")
    public Float getPrice() {
        return price;
    }

    @MessageField(name = "aoz_coin_p")
    public int getAozPrice() {
        return aozPrice;
    }

    @MessageField(name = "tid")
    public Integer getTalentId() {
        return conf == null ? null : conf.getTalentId();
    }

}
