package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Sets;

/**
 * 成长基金: activityId>0表示玩家有此活动
 */
@CacheAnnotation(prefix = "u_fund_flag")
public class UserOpenFundActivity extends UserActivityBasic {
    private static final long serialVersionUID = -7850917960550868347L;

    public static final String EntryTableName = "user_open_fund_activity";

    private int gid;
    private Set<Integer> levels = Sets.newHashSet();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.gid = rs.getInt("gid");
        this.levels = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("levels"), Integer.class));
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id","enter_time", "gid", "levels" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {  id, userId, activityId,enterTime, this.gid, GameUtility.convertListToString(this.levels) };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public Set<Integer> getLevels() {
        return levels;
    }

    public void setLevels(Set<Integer> levels) {
        this.levels = levels;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getGid() {
        return gid;
    }

    public void addCityLevel(int level) {
        this.levels.add(level);
    }

    @Override
    protected String[] getExtraColumns() {
        return null;
    }

    @Override
    protected Object[] getExtraValues() {
        return null;
    }

}
