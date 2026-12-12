package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

@CacheAnnotation(prefix = "u_pop_panel_s_act")
public class UserPopPanelSuitActivity extends UserActivityBasic {

    private static final long serialVersionUID = 860367674551888866L;

    public static final String EntryTableName = "user_pop_panel_suit_activity";

    private Set<Integer> suitParts = Sets.newHashSet();
    private long popTime;

    public Set<Integer> getSuitParts() {
        return suitParts;
    }

    public long getPopTime() {
        return popTime;
    }

    public void setPopTime(long popTime) {
        this.popTime = popTime;
    }

    public static String getEntrytablename() {
        return EntryTableName;
    }

    @Override
    public String toString() {
        return id + "," + userId + "," + activityId + "," + suitParts.toString();
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        suitParts = GameUtility.convertStringToSet(rs.getString("suit_parts"), Integer.TYPE);
        this.popTime = rs.getLong("pop_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "suit_parts", "pop_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { GameUtility.convertListToString(suitParts), popTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
