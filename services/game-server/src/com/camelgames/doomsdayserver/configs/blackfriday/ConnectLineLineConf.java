package com.camelgames.doomsdayserver.configs.blackfriday;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

/**
 * @ClassName BlackFridayConnectLineConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.blackfriday
 * @Description: 黑五连线配置
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/10/12
 * @Version V1.1.0
 */
public class ConnectLineLineConf {
    private int id;
    List<Integer> taskIds;
    List<Reward> rwds;

    public void init(Row row) {
        id = row.getCellByName("id").getInt();
        taskIds = GameUtility.convertStringToList(row.getCellByName("taskid").getString(), Integer.class);
        rwds = Collections.unmodifiableList(ConfUtil.parseRewardStr(row.getCellByName("rewards").getString()));
    }

    public int getId() {
        return id;
    }

    public List<Integer> getTaskIds() {
        return taskIds;
    }

    public List<Reward> getRwds() {
        return rwds;
    }
}
