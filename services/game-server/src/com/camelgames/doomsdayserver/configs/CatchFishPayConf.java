package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.configs.PaymentConf;
import com.camelgames.doomsdayserver.configs.Row;
/**
 * 高级渔网支付项配置
 * 
 * 
 * @author liming
 * @date   2022-06-08 15:07
 */
public class CatchFishPayConf extends PaymentConf {

    private int ticket;
    private String icon;
    private int visible;
    // 这里应该是活动期间总共购买的次数
    private int buyCount;

    public CatchFishPayConf(Row row, int idx) {
        super(row, idx);
        this.ticket = row.getCellByName("ticket").getInt();
        this.icon = row.getCellByName("icon").getString();
        this.visible = row.getCellByName("visible").getInt();
        this.buyCount = row.getCellByName("daily_cout").getInt();
    }

    public int getTicket() {
        return ticket;
    }

    public String getIcon() {
        return icon;
    }

    public int getVisible() {
        return visible;
    }

    public int getBuyCount() {
        return buyCount;
    }

}
