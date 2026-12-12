package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanSkin;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "titan_skin")
public class TitanSkin extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = 2721232620851985498L;
    long id;
	long userId;
	int titanType;
	int gid;
    int level;
	transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
    	id = rs.getLong("id");
        userId = rs.getLong("user_id");
        titanType = rs.getInt("titan_type");
        gid = rs.getInt("gid");
        level = rs.getInt("level");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "titan_type", "gid", "level"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.titanType, gid,  level };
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
        return "titan_skin";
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
	
	public int getTitanType() {
		return titanType;
	}

	public void setTitanType(int titanType) {
		this.titanType = titanType;
	}

	public int getGid() {
		return gid;
	}

	public void setGid(int gid) {
		this.gid = gid;
	}

	public int getLevel() {
		return level;
	}

	public void setLevel(int level) {
		this.level = level;
	}
	
	 public ViewTitanSkin toView() {
		ViewTitanSkin viewTitanSkin = new ViewTitanSkin();
		viewTitanSkin.id = this.id;
		viewTitanSkin.gid = this.gid;
		viewTitanSkin.level = this.level;
		viewTitanSkin.titanType = this.titanType;
    	
    	return viewTitanSkin;
    }

   
}