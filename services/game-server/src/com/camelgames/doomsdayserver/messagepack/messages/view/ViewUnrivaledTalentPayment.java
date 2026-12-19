package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.configs.UnrivaledTalentPayConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUnrivaledTalentPayment extends MessageBase implements ArrayView {
    protected UnrivaledTalentPayConf conf;
    protected float price;
    protected int aozPrice;
    protected Integer fallbackGid;
    protected String fallbackChannel;
    protected String fallbackProductId;
    protected Integer fallbackTalentId;

    @Override
    public Object getUniqueKey() {
        return getGid();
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

    public void setFallback(int gid, String channel, String productId, int talentId) {
        this.fallbackGid = Integer.valueOf(gid);
        this.fallbackChannel = channel;
        this.fallbackProductId = productId;
        this.fallbackTalentId = Integer.valueOf(talentId);
    }

    @MessageField(name = "gid")
    public Integer getGid() {
        return conf != null ? conf.getGid() : fallbackGid;
    }

    @MessageField(name = "p_ch")
    public String getPaymentChannel() {
        return conf != null ? conf.getPaymentChannel() : fallbackChannel;
    }

    @MessageField(name = "pid")
    public String getProductId() {
        return conf != null ? conf.getProductId() : fallbackProductId;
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
        if (conf != null) {
            return Integer.valueOf(com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService
                    .resolveSuperTalentId(conf.getTalentId()));
        }
        return fallbackTalentId;
    }

}
