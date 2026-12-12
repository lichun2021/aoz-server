package com.camelgames.doomsdayserver.configs.blackfriday;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

/**
 * @ClassName BlackFridayConnectTaskConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.blackfriday
 * @Description: 连线任务配置
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/10/12
 * @Version V1.1.0
 */
public class ConnectLineTaskConf {

    private int id;
    private int type;
    private int requirement;
    private String icon;
    private int location;
    private int jump;
    private List<Reward> rwds;

    public void init(Row row) {
        id = row.getCellByName("id").getInt();
        type = row.getCellByName("type").getInt();
        requirement = row.getCellByName("requirement").getInt();
        icon = row.getCellByName("icon").getString();
        location = row.getCellByName("location").getInt();
        jump = row.getCellByName("jump").getInt();
        rwds = Collections.unmodifiableList(ConfUtil.parseRewardStr(row.getCellByName("rewards").getString()));
    }

    public int getId() {
        return id;
    }

    public int getType() {
        return type;
    }

    public int getRequirement() {
        return requirement;
    }

    public String getIcon() {
        return icon;
    }

    public int getLocation() {
        return location;
    }

    public int getJump() {
        return jump;
    }

    public List<Reward> getRwds() {
        return rwds;
    }
}
