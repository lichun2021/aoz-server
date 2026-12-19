package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.GameEnums.TitanSkillType;
import com.camelgames.doomsdayserver.configs.TitanConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanSkill;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "titan_skill")
public class TitanSkill extends EntryObject implements SqlObject {
    /**
     * 
     */
    private static final long serialVersionUID = 6678734363997878665L;

    long id;
    long userId;
    int gid;
    int level;
    int xp;
    int titanType;
    int status;

	transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        gid = rs.getInt("gid");
        level = rs.getInt("level");
        xp = rs.getInt("xp");
        titanType = rs.getInt("titan_type");
        status = rs.getInt("status");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "level", "xp" ,"titan_type", "status"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, gid, level, xp, titanType, status};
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
        return "titan_skill";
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

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getXp() {
        return xp;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }

    
    public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}
    
    public int getTitanType() {
		return titanType;
	}

	public void setTitanType(int titanType) {
		this.titanType = titanType;
	}

    public TitanSkillType getType() {
        return TitanConfManager.getInstance().getTitanSkillType(this.gid);
    }
    
    public ViewTitanSkill toView() {
    	ViewTitanSkill viewTitanSkill = new ViewTitanSkill();
    	viewTitanSkill.id = this.id;
    	viewTitanSkill.gid = this.gid;
    	viewTitanSkill.level = this.level;
    	viewTitanSkill.xp = this.xp;
    	viewTitanSkill.titanType = this.titanType;
    	viewTitanSkill.active = this.status == 1 ? true:false;
    	viewTitanSkill.star = com.camelgames.doomsdayserver.service.TitanService.instance != null
    			? com.camelgames.doomsdayserver.service.TitanService.instance.getTitanSkillStar(this.userId, this.gid)
    			: 0;
    	
    	return viewTitanSkill;
    }
}
