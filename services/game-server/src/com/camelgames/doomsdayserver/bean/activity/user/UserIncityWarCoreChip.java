package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "user_incity_war_core_chip")
public class UserIncityWarCoreChip extends EntryObject implements SqlObject {

    public static final String EntryTableName = "user_incity_war_core_chip";
    private static final long serialVersionUID = 6806037839815110581L;

    private long userId;
    private int exp;
    private int level;
    private int point;
    private long upgradeCostSum;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.exp = rs.getInt("exp");
        this.level = rs.getInt("level");
        this.point = rs.getInt("point");
        this.upgradeCostSum = rs.getLong("upgrade_cost_sum");
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[]{userId};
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
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"user_id", "exp", "level", "point","upgrade_cost_sum"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.userId, this.exp, this.level, this.point,this.upgradeCostSum};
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
        return new String[]{"user_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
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

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getPoint() {
        return point;
    }

    public void setPoint(int point) {
        this.point = point;
    }

    public int getExp() {
        return exp;
    }

    public void setExp(int exp) {
        this.exp = exp;
    }

    public long getUpgradeCostSum() {
        return upgradeCostSum;
    }

    public void setUpgradeCostSum(long upgradeCostSum) {
        this.upgradeCostSum = upgradeCostSum;
    }
}

