package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.configs.CatchFishPayConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * 捕鱼的高级渔网
 * 
 * 
 * @author liming
 * @date 2022-06-08 14:27
 */
public class ViewCatchFishPayment extends MessageBase implements ArrayView {

    protected CatchFishPayConf conf;
    protected float price;
    protected int aozPrice;

    public void setConf(CatchFishPayConf conf) {
        this.conf = conf;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public void setAozPrice(int aozPrice) {
        this.aozPrice = aozPrice;
    }

    public CatchFishPayConf getConf() {
        return conf;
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
    
    @MessageField(name = "t")
    public Integer getTicket() {
        return conf == null ? null : conf.getTicket();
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
    public Integer getBuyCount() {
        return conf == null ? 0 : conf.getBuyCount();
    }

    

    @Override
    public Object getUniqueKey() {
        return conf.getGid();
    }
}
