package com.camelgames.doomsdayserver.configs.blackfriday;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * @ClassName BlackFridayConnectTaskConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.blackfriday
 * @Description: 暴击任务配置
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/10/12
 * @Version V1.1.0
 */
public class BigHitTaskConf extends MessageBase {

    private int id;
    private int type;
    private int requirement;
    private int jump;

    public void init(Row row) {
        id = row.getCellByName("TaskId").getInt();
        type = row.getCellByName("type").getInt();
        requirement = row.getCellByName("requirement").getInt();
        jump = row.getCellByName("JumpId").getInt();
    }

    @MessageField(name = "id", comments = "任务id")
    public int getId() {
        return id;
    }

    @MessageField(name = "t", comments = "任务类型")
    public int getType() {
        return type;
    }

    public int getRequirement() {
        return requirement;
    }

    @MessageField(name = "j", comments = "跳转id")
    public int getJump() {
        return jump;
    }

}
