package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "u_gm_m_s")
public class UserGmMessageSession extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1L;
    private static final String EntryTableName = "user_gm_message_session";
    
    long userId;
    long openTime;
	long closeTime;
	int status;//0 是关闭 1是开启
	int serverId;
	int allowUserTalk;
    
	@Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        openTime = rs.getLong("open_time");
        closeTime = rs.getLong("close_time");
        status = rs.getInt("status");
        serverId = rs.getInt("server_id");
        allowUserTalk = rs.getInt("allow_user_talk");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "open_time", "close_time", "status", "server_id", "allow_user_talk"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, openTime, closeTime , status, serverId, allowUserTalk};
    }

    transient private Object[] oldColumnValue = null;
    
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
    
    public long getOpenTime() {
		return openTime;
	}

	public void setOpenTime(long openTime) {
		this.openTime = openTime;
	}

	public long getCloseTime() {
		return closeTime;
	}

	public void setCloseTime(long closeTime) {
		this.closeTime = closeTime;
	}
	
	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}
	
	public int getServerId() {
		return serverId;
	}

	public void setServerId(int serverId) {
		this.serverId = serverId;
	}
	
	public int getAllowUserTalk() {
		return allowUserTalk;
	}

	public void setAllowUserTalk(int allowUserTalk) {
		this.allowUserTalk = allowUserTalk;
	}
    
}
