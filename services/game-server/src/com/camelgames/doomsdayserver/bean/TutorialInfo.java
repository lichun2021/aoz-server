package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Sets;

@CacheAnnotation(prefix = "tu_in")
public class TutorialInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254335691776996L;

    private long userId;

    private Set<Integer> step = Sets.newHashSet();
    private boolean finish = false;
    private Set<Integer> showIds = Sets.newHashSet();
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        step = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("step"), Integer.class));
        finish = rs.getBoolean("finish");
        showIds = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("show_ids"), Integer.class));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "step", "finish", "show_ids" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, GameUtility.convertListToString(this.step), this.finish, GameUtility.convertListToString(this.showIds) };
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
        return "tutorial_info";
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Set<Integer> getStep() {
        return step;
    }

    public void setStep(Set<Integer> step) {
        this.step = step;
    }

    public Set<Integer> getShowIds() {
        return showIds;
    }

    public void setShowIds(Set<Integer> showIds) {
        this.showIds = showIds;
    }

    public boolean isFinish() {
        return finish;
    }

    public void setFinish(boolean finish) {
        this.finish = finish;
    }

    public Integer getFinishStatus() {
        return finish ? 1 : 0;
    }

    public Integer getMaxTutorialGid() {
        if (step == null || step.size() == 0) {
            return 0;
        }
        int max = 0;
        for (Integer gid : step) {
            if (max < gid) {
                max = gid;
            }
        }
        return max;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}