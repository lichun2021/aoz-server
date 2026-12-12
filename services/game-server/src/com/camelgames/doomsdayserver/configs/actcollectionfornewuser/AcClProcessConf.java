package com.camelgames.doomsdayserver.configs.actcollectionfornewuser;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

public class AcClProcessConf {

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
