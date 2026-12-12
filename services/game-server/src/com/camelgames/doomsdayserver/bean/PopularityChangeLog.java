package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogSource;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "p_c_l_")
public class PopularityChangeLog extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 3961542675022020576L;

    public static final String EntryTableName = "popularity_change_log";

    long id;
    long userId;
    long allianceId;
    int time;
    PopularityLogType type;//个人的还是联盟的
    PopularityLogSource source;// 来源
    int monthPopularity;
	int yearPopularity;
    
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        allianceId = rs.getLong("alliance_id");
        time = rs.getInt("time");
        type = IdEnum.get(PopularityLogType.class, rs.getInt("type"));
        source = IdEnum.get(PopularityLogSource.class, rs.getInt("source"));
        monthPopularity = rs.getInt("month_popularity");
        yearPopularity = rs.getInt("year_popularity");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id","user_id", "alliance_id", "time", "type", "source", "month_popularity", "year_popularity"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId,allianceId, time, type.id(), source.id(), monthPopularity, yearPopularity};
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
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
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
        return OwnerType.None;
    }
    
    public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getUserId() {
		return userId;
	}

	public void setUserId(long userId) {
		this.userId = userId;
	}

	public long getAllianceId() {
		return allianceId;
	}

	public void setAllianceId(long allianceId) {
		this.allianceId = allianceId;
	}

	public int getTime() {
		return time;
	}

	public void setTime(int time) {
		this.time = time;
	}

	public PopularityLogType getType() {
		return type;
	}

	public void setType(PopularityLogType type) {
		this.type = type;
	}

	public PopularityLogSource getSource() {
		return source;
	}

	public void setSource(PopularityLogSource source) {
		this.source = source;
	}

	public int getMonthPopularity() {
		return monthPopularity;
	}

	public void setMonthPopularity(int monthPopularity) {
		this.monthPopularity = monthPopularity;
	}

	public int getYearPopularity() {
		return yearPopularity;
	}

	public void setYearPopularity(int yearPopularity) {
		this.yearPopularity = yearPopularity;
	}

}
