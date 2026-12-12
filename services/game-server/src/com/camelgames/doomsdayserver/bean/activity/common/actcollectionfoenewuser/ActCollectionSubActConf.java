package com.camelgames.doomsdayserver.bean.activity.common.actcollectionfoenewuser;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;

public class ActCollectionSubActConf {
    long id;
    String icon;
    String title;

    int enable;

    int type;

    int minCityLv;

    int durationSecs;

    List<Reward> rwds = Lists.newArrayList();


    public ActCollectionSubActConf() {
    }

    public ActCollectionSubActConf(Row row) {
        id = row.getCellByName("id").getLong();
        icon = row.getCellByName("icon").getString();
        type = row.getCellByName("type").getInt();
        enable = row.getCellByName("enable").getInt();
        minCityLv = ConfUtil.getDataLevel(row.getCellByName("minCityLv").getInt(1));
        rwds = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
        durationSecs = row.getCellByName("durationDays").getInt() * 24 * 3600;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public long getId() {
        return id;
    }

    public String getIcon() {
        return icon;
    }


    public List<Reward> getRwds() {
        return rwds;
    }

    public int getEnable() {
        return enable;
    }

    public int getType() {
        return type;
    }

    public int getDurationSecs() {
        return durationSecs;
    }

    public int getMinCityLv() {
        return minCityLv;
    }
}
