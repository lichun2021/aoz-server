package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.configs.HeroLotteryPayConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewHeroLotteryPayment extends MessageBase implements ArrayView {

    protected HeroLotteryPayConf conf;
    protected float price;
    protected int aozPrice;
    protected int paidCount;

    public HeroLotteryPayConf getConf() {
        return conf;
    }

    public void setConf(HeroLotteryPayConf conf) {
        this.conf = conf;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public void setAozPrice(int aozPrice) {
        this.aozPrice = aozPrice;
    }

    public void setPaidCount(int paidCount) {
        this.paidCount = paidCount;
    }

    @MessageField(name = "gid")
    public Integer getGid() {
        return conf == null ? null : conf.getGid();
    }

    @MessageField(name = "n")
    public Integer getCoin() {
        return conf == null ? 0 : conf.getCoin();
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
    public Integer getCount() {
        return conf == null ? null : conf.getCount();
    }

    @MessageField(name = "p_c")
    public int getPaidCount() {
        return paidCount;
    }

    @Override
    public Object getUniqueKey() {
        return conf.getGid();
    }
}
