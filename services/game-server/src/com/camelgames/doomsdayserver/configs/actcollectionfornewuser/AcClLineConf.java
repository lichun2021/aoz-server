package com.camelgames.doomsdayserver.configs.actcollectionfornewuser;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;


public class AcClLineConf {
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
