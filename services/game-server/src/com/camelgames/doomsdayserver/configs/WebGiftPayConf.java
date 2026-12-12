package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;

import java.util.Collections;
import java.util.List;

public class WebGiftPayConf extends PaymentConf {

    private int freeflame;
    private List<Reward> rewards;
    private int showCurrency;

    public WebGiftPayConf(Row row) {
        gid = row.getInt("gId");
        type = row.getInt("type");
        freeflame = row.getInt("freeflame");
        price = row.getFloat("price");
        rewards = Collections.unmodifiableList(ConfUtil.parseRewardStr(row.getString("reward")));
        this.showCurrency = row.getInt("show_currencys");
        this.paymentChannel = row.getString("channel");
    }

    public int getFreeflame() {
        return freeflame;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public int getShowCurrency() {
        return showCurrency;
    }
}
