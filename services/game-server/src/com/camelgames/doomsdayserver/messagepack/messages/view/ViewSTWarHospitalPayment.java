package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.configs.STWarHospitalPayConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSTWarHospitalPayment extends MessageBase implements ArrayView {
    protected STWarHospitalPayConf conf;
    protected float price;
    protected int aozPrice;
    protected int payCount;

    @Override
    public Object getUniqueKey() {
        return conf.getGid();
    }

    public STWarHospitalPayConf getConf() {
        return conf;
    }

    public void setConf(STWarHospitalPayConf conf) {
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

    @MessageField(name = "c")
    public Integer getCoin() {
        return conf == null ? null : conf.getCoin();
    }

    @MessageField(name = "d_c")
    public Integer getDailyCount() {
        return conf == null ? null : conf.getDailyCount();
    }

    public void setPayCount(int payCount) {
        this.payCount = payCount;
    }

    @MessageField(name = "p_c")
    public Integer getPayCount() {
        return payCount;
    }
}
