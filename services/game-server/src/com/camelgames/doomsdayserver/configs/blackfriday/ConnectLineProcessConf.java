package com.camelgames.doomsdayserver.configs.blackfriday;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

/**
 * @ClassName BlackFridayConnectTaskConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.blackfriday
 * @Description: 连线进度配置
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/10/12
 * @Version V1.1.0
 */
public class ConnectLineProcessConf {

    private int num;
    private List<Reward> rwds;

    public void init(Row row) {
        num = row.getCellByName("Number").getInt();
        rwds = Collections.unmodifiableList(ConfUtil.parseRewardStr(row.getCellByName("reward").getString()));
    }

    public int getNum() {
        return num;
    }

    public List<Reward> getRwds() {
        return rwds;
    }
}
