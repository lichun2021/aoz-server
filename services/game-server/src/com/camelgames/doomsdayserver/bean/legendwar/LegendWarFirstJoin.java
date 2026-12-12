package com.camelgames.doomsdayserver.bean.legendwar;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "legend_war_first_join")
public class LegendWarFirstJoin extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "legend_war_first_join";

    private long id;
    private long userId;
    private long warId;
    private boolean joined1;
    private boolean joined2;
    private boolean joined3;
    private boolean joined4;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.joined1 = rs.getBoolean("joined1");
        this.joined2 = rs.getBoolean("joined2");
        this.joined3 = rs.getBoolean("joined3");
        this.joined4 = rs.getBoolean("joined4");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "joined1", "joined2", "joined3", "joined4" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, this.joined1, this.joined2, this.joined3, this.joined4 };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public long getWarId() {
        return warId;
    }

    public boolean isJoined1() {
        return joined1;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setJoined1(boolean joined1) {
        this.joined1 = joined1;
    }

    public boolean isJoined2() {
        return joined2;
    }

    public boolean isJoined3() {
        return joined3;
    }

    public boolean isJoined4() {
        return joined4;
    }

    public void setJoined2(boolean joined2) {
        this.joined2 = joined2;
    }

    public void setJoined3(boolean joined3) {
        this.joined3 = joined3;
    }

    public void setJoined4(boolean joined4) {
        this.joined4 = joined4;
    }

    public int getJoinNum() {
        int n = 0;
        if (this.joined1) {
            n += 1;
        }
        if (this.joined2) {
            n += 1;
        }
        if (this.joined3) {
            n += 1;
        }
        if (this.joined4) {
            n += 1;
        }
        return n;
    }
}