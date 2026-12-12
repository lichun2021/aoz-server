package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.HandOfMidasConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewBuffData;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * @Title: ViewHandOfMidasBuyItem
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.view.ViewHandOfMidasBuyItem.java
 * @Description: 地牢点金手购买条目数据
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-01-15
 */
public class ViewHandOfMidasBuyItem extends MessageBase implements ArrayView {

    private long uniqueId;
    HandOfMidasConf conf;
    float price;
    int type;
    int refreshCost;

    public void setRefreshCost(int refreshCost) {
        this.refreshCost = refreshCost;
    }

    @MessageField(name = "c")
    public int getRefreshCost() {
        return refreshCost;
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return conf == null ? null : conf.getRewards();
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

    public void setConf(HandOfMidasConf conf) {
        this.conf = conf;
    }

    @MessageField(name = "cd", comments = "1表示已经购买未领取，0表示未购买,2表示已经购买已到账")
    public Integer canDo;

    @MessageField(name = "bs", comments = "用户buff数据")
    public List<ViewBuffData> buffDatas;

    @MessageField(name = "show_rate", comments = "展示骰子概率")
    public List<String> showRate;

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
