package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.TrialPaymentConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewTrialPayment extends MessageBase implements ArrayView {

    protected TrialPaymentConf conf;
    protected float price;
    protected int aozPrice;
    protected int count;
    protected int payCount;

    public TrialPaymentConf getConf() {
        return conf;
    }

    public void setConf(TrialPaymentConf conf) {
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

    @MessageField(name = "v")
    public Integer getVisible() {
        return conf == null ? null : conf.getVisible();
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return conf == null ? null : conf.getRewards();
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

    @Override
    public Object getUniqueKey() {
        return conf.getGid();
    }
}
