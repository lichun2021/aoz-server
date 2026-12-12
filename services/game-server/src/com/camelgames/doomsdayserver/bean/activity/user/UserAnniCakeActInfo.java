package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

@CacheAnnotation(prefix = "user_anni_cake_act_info_")
public class UserAnniCakeActInfo extends UserActivityBasic {

    private static final long serialVersionUID = 6321705644673539713L;
    public static final String EntryTableName = "user_anni_cake_act_info";

    private int level;
    private int count;
    private Map<Integer, Integer> tasks = Maps.newHashMap();
    private Map<Integer, Integer> status = Maps.newHashMap();
    private boolean extraReward;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        level = rs.getInt("level");
        count = rs.getInt("count");
        tasks = GameUtility.convertListStringToMap(rs.getString("tasks"));
        status = GameUtility.convertListStringToMap(rs.getString("status"));
        extraReward = rs.getBoolean("extra_reward");
    }


    @Override
    protected String[] getExtraColumns() {
        return new String[] { "level", "count", "tasks", "status", "extra_reward" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { level, count, GameUtility.convertIntMapToStr(tasks), GameUtility.convertIntMapToStr(status), extraReward};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public Map<Integer, Integer> getTasks() {
        return tasks;
    }

    public void setTasks(Map<Integer, Integer> tasks) {
        this.tasks = tasks;
    }

    public Map<Integer, Integer> getStatus() {
        return status;
    }

    public void setStatus(Map<Integer, Integer> status) {
        this.status = status;
    }

    public boolean isExtraReward() {
        return extraReward;
    }

    public void setExtraReward(boolean extraReward) {
        this.extraReward = extraReward;
    }
}
