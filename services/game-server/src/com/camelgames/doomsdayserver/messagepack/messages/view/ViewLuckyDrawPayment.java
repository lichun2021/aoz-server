package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.configs.LuckyDrawPayConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewLuckyDrawPayment extends MessageBase implements ArrayView {

    protected LuckyDrawPayConf conf;
    protected float price;
    protected int aozPrice;
    protected int payCount;

    @Override
    public Object getUniqueKey() {
        return conf.getGid();
    }

    public LuckyDrawPayConf getConf() {
        return conf;
    }

    public void setConf(LuckyDrawPayConf conf) {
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

    @MessageField(name = "n")
    public Integer getNum() {
        return conf == null ? null : conf.getNum();
    }

    @MessageField(name = "c")
    public Integer getCount() {
        return conf == null ? null : conf.getCount();
    }

    public void setPayCount(int payCount) {
        this.payCount = payCount;
    }

    @MessageField(name = "p_c")
    public Integer getPayCount() {
        return payCount;
    }

    @MessageField(name = "icon")
    public String getIcon() {
        return conf == null ? null : conf.getIcon();
    }

    @MessageField(name = "d")
    public Integer getDiscount() {
        return conf == null ? null : conf.getDiscount();
    }

}
