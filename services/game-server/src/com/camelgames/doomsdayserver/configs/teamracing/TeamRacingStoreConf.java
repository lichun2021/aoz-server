package com.camelgames.doomsdayserver.configs.teamracing;

import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

/**
 * @ClassName TeamRacingStoreConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.teamracing
 * @Description: 商店原型配置
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/6/17
 * @Version V1.1.0
 */
public class TeamRacingStoreConf {


    int buyIdx;
    int gid;
    int lv;
    int limitBuy;
    int price;
    int unlockLvl;

    public void init(Row row) {
        buyIdx = row.getCellByName("id").getInt();
        gid = row.getCellByName("gid").getInt();
        lv = ConfUtil.getDataLevel(row.getCellByName("lv").getInt());
        limitBuy = row.getCellByName("limitBuy").getInt();
        price = row.getCellByName("price").getInt();
        unlockLvl = ConfUtil.getDataLevel(row.getCellByName("unlockLvl").getInt(0));
    }

    public int getBuyIdx() {
        return buyIdx;
    }

    public int getGid() {
        return gid;
    }

    public int getLv() {
        return lv;
    }

    public int getLimitBuy() {
        return limitBuy;
    }

    public int getPrice() {
        return price;
    }

    public int getUnlockLvl() {
        return unlockLvl;
    }

}
