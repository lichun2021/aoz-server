package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMojoPaymentItem extends MessageBase implements ArrayView {
    boolean paid;
    float price;
    MojoPaymentConf conf;

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public void setConf(MojoPaymentConf conf) {
        this.conf = conf;
    }

    @MessageField(name = "m")
    public Integer getMojo() {
        return conf == null ? null : conf.mojo;
    }

    @MessageField(name = "f_m")
    public Integer getFirstTimeMojo() {
        return conf == null ? null : conf.firstTimeMojo;
    }

    @MessageField(name = "gid")
    public Integer getGid() {
        return conf == null ? null : conf.gid;
    }

    @MessageField(name = "p_ch")
    public String getPaymentChannel() {
        return conf == null ? null : conf.paymentChannel;
    }

    @MessageField(name = "pid")
    public String getProductId() {
        return conf == null ? null : conf.productId;
    }

    @MessageField(name = "pr")
    public Float getPrice() {
        return price;
    }

    @MessageField(name = "ic")
    public String getIcon() {
        return conf == null ? null : conf.icon;
    }

    @MessageField(name = "pa")
    public int isPaid() {
        return paid ? 1 : 0;
    }

    @Override
    public Object getUniqueKey() {
        return conf.gid;
    }

    @MessageField(name = "vib_m")
    public int getVisibleMojo() {
        return conf == null ? 0 : conf.visibleMojo;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public MojoPaymentConf getConf() {
        return conf;
    }

    protected Integer aozCoinPrice;

    @MessageField(name = "aoz_coin_p")
    public Integer getAOZCoinPrice() {
        return aozCoinPrice;
    }

    public void setAOZCoinPrice(Integer aozCoinPrice) {
        this.aozCoinPrice = aozCoinPrice;
    }
}
