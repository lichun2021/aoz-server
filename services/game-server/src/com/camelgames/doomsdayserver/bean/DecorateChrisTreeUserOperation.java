package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "decorate_chris_tree_user_operation")
public class DecorateChrisTreeUserOperation extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120224335691776996L;

    public static final String EntryTableName = "decorate_chris_tree_user_operation";

    private long id;

	private long userId;

    private long activityId;

    private int serverId;
    
    private int groupId;
    
	private String allianceName;

	private String allianceShortName;
	
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("act_id");
        
        this.serverId = rs.getInt("server_id");
        this.groupId = rs.getInt("group_id");
        this.allianceName = rs.getString("alliance_name");
        this.allianceShortName = rs.getString("alliance_short_name");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "act_id","server_id","group_id","alliance_name","alliance_short_name"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.activityId, this.serverId,this.groupId,this.allianceName,this.allianceShortName};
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

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getServerId() {
		return serverId;
	}

	public void setServerId(int serverId) {
		this.serverId = serverId;
	}
	
	public int getGroupId() {
		return groupId;
	}

	public void setGroupId(int groupId) {
		this.groupId = groupId;
	}

	public String getAllianceName() {
		return allianceName;
	}

	public void setAllianceName(String allianceName) {
		this.allianceName = allianceName;
	}

	public String getAllianceShortName() {
		return allianceShortName;
	}

	public void setAllianceShortName(String allianceShortName) {
		this.allianceShortName = allianceShortName;
	}

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
