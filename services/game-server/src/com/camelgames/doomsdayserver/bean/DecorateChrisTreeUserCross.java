package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "decorate_chris_tree_user")
public class DecorateChrisTreeUserCross extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "decorate_chris_tree_user_cross";

    private long id;

    private long userId;

    private long activityId;

    private int score;

    private int serverId;
    
    private int groupId;
    
	private String allianceName;

    private String allianceShortName;

    private String userName;

    private long icon;

    private long customIcon;

    private int iconBox;

    private int lastUpdateTimeInt;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("act_id");
        this.score = rs.getInt("score");
        this.serverId = rs.getInt("server_id");
        this.groupId = rs.getInt("group_id");
        this.allianceName = rs.getString("alliance_name");
        this.allianceShortName = rs.getString("alliance_short_name");
        this.userName = rs.getString("user_name");
        this.icon = rs.getLong("icon");
        this.customIcon = rs.getLong("custom_icon");
        this.iconBox = rs.getInt("icon_box");
        this.lastUpdateTimeInt = rs.getInt("last_update_time_int");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "act_id", "score", "server_id", "group_id", "alliance_name", "alliance_short_name", "user_name", "icon", "custom_icon", "icon_box", "last_update_time_int"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.userId, this.activityId, this.score, this.serverId, this.groupId, this.allianceName, this.allianceShortName, this.userName, this.icon, this.customIcon, this.iconBox, this.lastUpdateTimeInt};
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

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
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
	
	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}
	
	public long getIcon() {
		return icon;
	}

	public void setIcon(long icon) {
		this.icon = icon;
	}

	public long getCustomIcon() {
		return customIcon;
	}

	public void setCustomIcon(long customIcon) {
        this.customIcon = customIcon;
    }

    public int getIconBox() {
        return iconBox;
    }

    public void setIconBox(int iconBox) {
        this.iconBox = iconBox;
    }

    public int getLastUpdateTimeInt() {
        return lastUpdateTimeInt;
    }

    public void setLastUpdateTimeInt(int lastUpdateTimeInt) {
        this.lastUpdateTimeInt = lastUpdateTimeInt;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
