package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "u_o_f")
public class UserOpenFunction extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -4370197608410232717L;

    public static final String EntryTableName = "user_open_function";

    private long userId;
    private List<Integer> steps = new ArrayList<Integer>();
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.steps = GameUtility.convertStringToList(rs.getString("steps"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "steps" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, StringUtils.join(steps, ",") };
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
        return this.userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }


    public List<Integer> getSteps() {
        return steps;
    }

    public void addStep(int step) {
        if (!steps.contains(step)) {
            this.steps.add(step);
            Collections.sort(steps);
        }
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
