package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "a_n_stat")
public class ActivityNoticState extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6518572343549971386L;
    private static final transient String EntryTableName = "activity_notic_state";
    private long userId;
    private List<Long> activityIds = new ArrayList<Long>();
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.activityIds = GameUtility.splitAsLongList(rs.getString("activity_ids"), ",");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "activity_ids" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, GameUtility.convertListToString(activityIds) };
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
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public List<Long> getActivityIds() {
        return activityIds;
    }

    public void setActivityIds(List<Long> activityIds) {
        this.activityIds = activityIds;
    }

    public void addActivityId(long activityId) {
        if (!this.activityIds.contains(activityId)) {
            this.activityIds.add(activityId);
        }

    }

    public void removeActivityId(long activityId) {
        if (this.activityIds.contains(activityId)) {
            this.activityIds.remove(new Long(activityId));
        }

    }

    public boolean isSendActivityNotice(long activityId) {
        return this.activityIds.contains(activityId);
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
