package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "arp")
public class AllianceReparation extends EntryObject implements SqlObject{

	/**
	 * 
	 */
	private static final long serialVersionUID = -5398183154728090464L;

	public static final int ProtectLevel6 = 6;
	
	public static final String EntryTableName = "alliance_reparation";
	
	private long id;
	private long allianceId;
	private long userId;
	private long createTime;
	private int state;
	private int cityLevel;
    private List<Long> helpers = Lists.newArrayList();
    
    transient Object[] oldColumnValue;
    
	@Override
	public void processRow(ResultSet rs) throws SQLException {
		this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.userId = rs.getLong("user_id");
        this.createTime = rs.getLong("create_time");
        this.state = rs.getInt("state");
        this.cityLevel = rs.getInt("city_level");
        helpers.addAll(GameUtility.convertStringToList(rs.getString("helpers"), Long.class));
	}

	@Override
	public String getEntryObjectIdColunm() {
		return "id";
	}

	@Override
	public String[] getEntryColunms() {
		return new String[] { "id", "alliance_id", "user_id","create_time","state","city_level","helpers"};
	}

	@Override
	public Object[] getEntryColunmValues() {
		return new Object[] { this.id, this.allianceId, this.userId,this.createTime, this.state,this.cityLevel,GameUtility.convertListToString(helpers)};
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
		return true;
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
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public int getState() {
		return state;
	}

	public void setState(int state) {
		this.state = state;
	}

	public List<Long> getHelpers() {
        return Collections.unmodifiableList(helpers);
    }

    public boolean isHelped(long userId) {
        return helpers.contains(userId);
    }

    public void addHelper(long userId) {
        helpers.add(userId);
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

}
