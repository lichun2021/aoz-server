package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "up_cb")
public class UserPushCallback extends EntryObject implements SqlObject {

    /**
	 * 
	 */
	private static final long serialVersionUID = -4605484597349851847L;
    public static final transient String EntryTableName = "user_push_callback";
    private long id;//userId
    private int pushDay;
    private int pushRewardDay;
    private int comebackState;
    private int comebackCityLevel;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.pushDay = rs.getInt("push_day");
        this.pushRewardDay = rs.getInt("push_reward_day");
        this.comebackState = rs.getInt("comeback_state");
        this.comebackCityLevel = rs.getInt("comeback_city_level");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "push_day", "push_reward_day", "comeback_state", "comeback_city_level"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, pushDay, pushRewardDay, comebackState, comebackCityLevel};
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @Override
    public long[] getOwners() {
        return new long[] { id };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

	public int getPushDay() {
		return pushDay;
	}

	public void setPushDay(int pushDay) {
		this.pushDay = pushDay;
	}

	public int getComebackState() {
        return comebackState;
    }

    public void setComebackState(int comebackState) {
        this.comebackState = comebackState;
    }

    public int getPushRewardDay() {
        return pushRewardDay;
    }

    public void setPushRewardDay(int pushRewardDay) {
        this.pushRewardDay = pushRewardDay;
    }

    public int getComebackCityLevel() {
        return comebackCityLevel;
    }

    public void setComebackCityLevel(int comebackCityLevel) {
        this.comebackCityLevel = comebackCityLevel;
    }

}
