package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "alliance_mission_user")
public class AllianceMissionUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1365494393629896471L;
    public final transient String EntryTableName = "alliance_mission_user";

    private long id;
    private long userId;
    private int gid;
    private boolean reward1;
    private boolean reward2;
    private boolean reward3;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getInt("gid");
        this.reward1 = rs.getBoolean("reward1");
        this.reward2 = rs.getBoolean("reward2");
        this.reward3 = rs.getBoolean("reward3");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "reward1", "reward2", "reward3" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, gid, reward1, reward2, reward3 };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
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
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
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
    public String getEntryTableName() {
        return EntryTableName;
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

    public int getGid() {
        return gid;
    }

    public boolean isReward1() {
        return reward1;
    }

    public boolean isReward2() {
        return reward2;
    }

    public boolean isReward3() {
        return reward3;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public void setReward1(boolean reward1) {
        this.reward1 = reward1;
    }

    public void setReward2(boolean reward2) {
        this.reward2 = reward2;
    }

    public void setReward3(boolean reward3) {
        this.reward3 = reward3;
    }

}
