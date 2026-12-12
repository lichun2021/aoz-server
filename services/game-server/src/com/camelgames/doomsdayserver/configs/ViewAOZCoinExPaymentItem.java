package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewAOZCoinExPaymentItem extends MessageBase implements ArrayView {
    boolean paid;
    float price;
    AOZCoinExPaymentConf conf;
    int payCount;

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public void setConf(AOZCoinExPaymentConf conf) {
        this.conf = conf;
    }

    @MessageField(name = "c")
    public Integer getCoin() {
        return conf == null ? null : conf.getCoin();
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

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return conf == null ? null : conf.getRewards();
    }

    @Override
    public Object getUniqueKey() {
        return conf.gid;
    }

    @MessageField(name = "vib_m")
    public int getVisibleMojo() {
        return conf == null ? 0 :conf.visibleMojo;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public AOZCoinExPaymentConf getConf() {
        return conf;
    }

    @MessageField(name = "w_c")
    public Integer getWeeklyCount() {
        return conf == null ? null :conf.getWeekCount();
    }

    @MessageField(name = "p_c")
    public int getPayCount() {
        return payCount;
    }

    public void setPayCount(int payCount) {
        this.payCount = payCount;
    }
}
