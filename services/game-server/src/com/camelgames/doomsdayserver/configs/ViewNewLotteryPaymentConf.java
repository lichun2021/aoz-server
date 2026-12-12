package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewNewLotteryPaymentConf extends MessageBase implements ArrayView {
    boolean paid;
    float price;
    NewLotteryTicketPaymentConf conf;
    
    public void setPaid(boolean paid) {
        this.paid = paid;
    }
    
    public NewLotteryTicketPaymentConf getConf() {
        return conf;
    }
    
    public void setConf(NewLotteryTicketPaymentConf conf) {
        this.conf = conf;
    }
    
    @MessageField(name = "m", comments = "代币数,字段名和mojo_p保持一样")
    public Integer getTicket() {
        return conf == null ? null : conf.getTicket();
    }
    
    @MessageField(name = "f_m", comments = "第一次赠送的代币数,字段名和mojo_p保持一样")
    public Integer getFirstTimeTicket() {
        return conf == null ? null : conf.getFirstTimeTicket();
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

    @MessageField(name = "ic")
    public String getIcon() {
        return conf == null ? null : conf.getIcon();
    }

    @MessageField(name = "vib_m")
    public int getVisibleMojo() {
        return conf == null ? 0 : conf.getVisible();
    }
    
    @MessageField(name = "pa")
    public int isPaid() {
        return paid ? 1 : 0;
    }
    
    public void setPrice(float price) {
        this.price = price;
    }
    
    @Override
    public Object getUniqueKey() {
        return conf.gid;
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
