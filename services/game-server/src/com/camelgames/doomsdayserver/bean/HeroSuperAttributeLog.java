package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "hero_super_attri_log")
public class HeroSuperAttributeLog extends EntryObject implements SqlObject{

    private static final long serialVersionUID = -922694227505788301L;

    public static final String EntryTableName = "hero_super_attri_log";

    private long id;
    private long userId;
    private int heroGid;
    private int type;//1 : 重塑 2 自选
    private String curAttr;
	private String beforeChangeAttr;
    private String afterChangeAttr;
    private int logTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.heroGid = rs.getInt("hero_gid");
        this.type = rs.getInt("type");
        this.curAttr = rs.getString("cur_attr");
        this.beforeChangeAttr = rs.getString("before_change_attr");
        this.afterChangeAttr = rs.getString("after_change_attr");
        this.logTime = rs.getInt("log_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id","hero_gid", "type", "cur_attr", "before_change_attr" ,"after_change_attr","log_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.heroGid, this.type, this.curAttr, this.beforeChangeAttr, this.afterChangeAttr,this.logTime};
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
        return this.id;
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
  
    public int getHeroGid() {
		return heroGid;
	}

	public void setHeroGid(int heroGid) {
		this.heroGid = heroGid;
	}

	public int getType() {
		return type;
	}

	public void setType(int type) {
		this.type = type;
	}

	public String getCurAttr() {
		return curAttr;
	}

	public void setCurAttr(String curAttr) {
		this.curAttr = curAttr;
	}

	public String getBeforeChangeAttr() {
		return beforeChangeAttr;
	}

	public void setBeforeChangeAttr(String beforeChangeAttr) {
		this.beforeChangeAttr = beforeChangeAttr;
	}

	public String getAfterChangeAttr() {
		return afterChangeAttr;
	}

	public void setAfterChangeAttr(String afterChangeAttr) {
		this.afterChangeAttr = afterChangeAttr;
	}

	public int getLogTime() {
		return logTime;
	}

	public void setLogTime(int logTime) {
		this.logTime = logTime;
	}

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
}