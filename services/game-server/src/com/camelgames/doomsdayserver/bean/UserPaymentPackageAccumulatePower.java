package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * 用户礼包活动相关数据可以放到这里
 * */
@CacheAnnotation(prefix = "user_pp_accu_power")
public class UserPaymentPackageAccumulatePower extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = -3782655972011242029L;

    public static final String EntryTableName = "user_payment_pkg_accumulate_power";

    long userId;
    int cityLevel;
    int accumulatePowerLose;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        accumulatePowerLose = rs.getInt("accumulate_power_lose");
        cityLevel = rs.getInt("city_level");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "city_level", "accumulate_power_lose" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.cityLevel, this.accumulatePowerLose };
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
        return userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getAccumulatePowerLose() {
        return accumulatePowerLose;
    }

    public void setAccumulatePowerLose(int accumulatePowerLose) {
        this.accumulatePowerLose = accumulatePowerLose;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}