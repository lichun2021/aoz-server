package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "matrix")
public class Matrix extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254776996L;
    long userId;
    List<Integer> levels = new ArrayList<>();
    
    transient Object[] oldColumnValue;
    
    public static final String EntryTableName = "user_matrix";
    
    public static final int MATRIX_INIT = -2;
    public static final int MATRIX_ACTIVE = -1;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        levels = GameUtility.convertStringToList(rs.getString("levels"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "levels" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, GameUtility.convertListToString(levels)};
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
        return new long[] { userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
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
    
    public List<Integer> getLevels() {
        return levels;
    }
    
    public void setLevels(List<Integer> levels) {
        this.levels = levels;
    }
    
    public int getLevel(int idx) {
        if (idx >= levels.size()) {
            return -1;
        }
        return levels.get(idx);
    }

    public void setLevel(int idx, int level) {
        if (levels == null || idx >= levels.size()) {
            LoggerService.error("user matrix not init");
            return;
        }
        levels.set(idx, level);
    }
}
