package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "armament")
public class Armament extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = 2721732620851185498L;
    long id;
	long userId;
	int gid;
	int type;
	int rank;
	int count;
	transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
    	id = rs.getLong("id");
        userId = rs.getLong("user_id");
        gid = rs.getInt("gid");
        type = rs.getInt("type");
        rank = rs.getInt("rank_");
        count = rs.getInt("count");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid","type",  "rank_", "count"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, gid,this.type, this.rank, this.count};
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
        return "armament";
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
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return String.format("");
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
    public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}


    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }
    
    public int getType() {
		return type;
	}

	public void setType(int type) {
		this.type = type;
	}

	public int getRank() {
		return rank;
	}

	public void setRank(int rank) {
		this.rank = rank;
	}
	
	public int getCount() {
		return count;
	}

	public void setCount(int count) {
		this.count = count;
	}
  
}