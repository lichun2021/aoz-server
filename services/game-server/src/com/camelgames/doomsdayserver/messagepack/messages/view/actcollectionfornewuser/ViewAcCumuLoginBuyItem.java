package com.camelgames.doomsdayserver.messagepack.messages.view.actcollectionfornewuser;

import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcCumuLoginPaymentConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;


public class ViewAcCumuLoginBuyItem extends MessageBase implements ArrayView {

    private long uniqueId;
    AcCumuLoginPaymentConf conf;
    float price;
    int type;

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

    @MessageField(name = "unid")
    public long getUniqueId() {
        return uniqueId;
    }

    public void setUniqueId(long uniqueId) {
        this.uniqueId = uniqueId;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public void setConf(AcCumuLoginPaymentConf conf) {
        this.conf = conf;
    }

    @Override
    public Object getUniqueKey() {
        return uniqueId;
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
