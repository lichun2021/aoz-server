package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanEquipSkill;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "titan_equip_skill")
public class TitanEquipSkill extends EntryObject implements SqlObject {
    /**
     * 
     */
    private static final long serialVersionUID = 3678734363997878665L;
   
    long id;
    long userId;
    int gid;
    int equipGid;
    int titanType;
    int level;

	transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        gid = rs.getInt("gid");
        equipGid = rs.getInt("equip_gid");
        titanType = rs.getInt("titan_type");
        level = rs.getInt("level");
    }

	@Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid","equip_gid", "titan_type","level"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, gid,equipGid, titanType,level};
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
        return "titan_equip_skill";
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

    public int getTitanType() {
		return titanType;
	}

	public void setTitanType(int titanType) {
		this.titanType = titanType;
	}
	
	public int getLevel() {
		return level;
	}

	public void setLevel(int level) {
		this.level = level;
	}
	
	public int getEquipGid() {
		return equipGid;
	}

	public void setEquipGid(int equipGid) {
		this.equipGid = equipGid;
	}
	
	public ViewTitanEquipSkill toView() {
		ViewTitanEquipSkill viewTitanEquipSkill = new ViewTitanEquipSkill();
		viewTitanEquipSkill.id = this.id;
		viewTitanEquipSkill.gid = this.gid;
		viewTitanEquipSkill.level = this.level;
		viewTitanEquipSkill.titanType = this.titanType;
		viewTitanEquipSkill.equipGid = this.equipGid;
    	
    	return viewTitanEquipSkill;
    }
}
