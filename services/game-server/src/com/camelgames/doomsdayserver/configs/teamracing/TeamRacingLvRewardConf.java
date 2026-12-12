package com.camelgames.doomsdayserver.configs.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

public class TeamRacingLvRewardConf {
    int lv;
    List<Reward> rwds;
    String icon;
    boolean isNew;

    public void init(Row row) {
        lv = ConfUtil.getDataLevel(row.getCellByName("lv").getInt());
        rwds = ConfUtil.parseRewardStr(row.getCellByName("reward").getString(""));
        icon = row.getCellByName("icon").getString("");
        isNew = row.getInt("new", 0) == 1;
    }

    public int getLv() {
        return lv;
    }

    public List<Reward> getRwds() {
        return rwds;
    }

    public String getIcon() {
        return icon;
    }

    public boolean isNew() {
        return isNew;
    }
}
