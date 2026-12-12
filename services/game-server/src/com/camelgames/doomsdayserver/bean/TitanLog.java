package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "titan_log")
public class TitanLog extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = 2721732120851985498L;
    long id;
	long userId;
	int type;
	String name;
    int gid;
    int beforeLevel;
    int afterLevel;
    int beforeXp;
    int afterXp;
    int beforeAdvanceLevel = 0;
    int afterAdvanceLevel = 0;
    int beforeAdvanceStage = 0;
    int afterAdvanceStage = 0;
    int beforeStamina;
    int afterStamina;
    int operateTime;
    int beforeSkillLevel;
    int afterSkillLevel;
    int equipPartGid;
    int equipPartPreLv;
	int equipPartAfterLv;
    int equipSkillGid;
    int equipSkillPreLv;
    int equipSkillAfterLv;
	transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
    	id = rs.getLong("id");
        userId = rs.getLong("user_id");
        type = rs.getInt("type");
        name = rs.getString("name");
        gid = rs.getInt("gid");
        beforeLevel = rs.getInt("before_level");
        afterLevel = rs.getInt("after_level");
        beforeXp = rs.getInt("before_xp");
        afterXp = rs.getInt("after_xp");
        beforeAdvanceLevel = rs.getInt("before_advance_level");
        afterAdvanceLevel = rs.getInt("after_advance_level");
        beforeAdvanceStage = rs.getInt("before_advance_stage");
        afterAdvanceStage = rs.getInt("after_advance_stage");
        beforeStamina = rs.getInt("before_stamina");
        afterStamina = rs.getInt("after_stamina");
        beforeSkillLevel = rs.getInt("before_skill_level");
        afterSkillLevel = rs.getInt("after_skill_level");
        operateTime = rs.getInt("operate_time");
        equipPartGid = rs.getInt("equip_part_gid");
        equipPartPreLv = rs.getInt("equip_part_pre_lv");
        equipPartAfterLv = rs.getInt("equip_part_after_lv");
        equipSkillGid = rs.getInt("equip_skill_gid");
        equipSkillPreLv = rs.getInt("equip_skill_pre_lv");
        equipSkillAfterLv = rs.getInt("equip_skill_after_lv");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "type","name", "gid","before_level", "after_level","before_xp","after_xp","before_advance_level","after_advance_level","before_advance_stage","after_advance_stage"
        		,"before_stamina","after_stamina","before_skill_level","after_skill_level","operate_time",
        		"equip_part_gid","equip_part_pre_lv","equip_part_after_lv","equip_skill_gid","equip_skill_pre_lv","equip_skill_after_lv"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.type, name, gid,  beforeLevel, afterLevel,beforeXp, afterXp, beforeAdvanceLevel, afterAdvanceLevel, beforeAdvanceStage, afterAdvanceStage 
        		,beforeStamina,afterStamina,beforeSkillLevel,afterSkillLevel,operateTime,
        		this.equipPartGid,this.equipPartPreLv,this.equipPartAfterLv,this.equipSkillGid,this.equipSkillPreLv,this.equipSkillAfterLv};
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
        return "titan_log";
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
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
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

	public long getUserId() {
		return userId;
	}

	public void setUserId(long userId) {
		this.userId = userId;
	}

	public int getType() {
		return type;
	}

	public void setType(int type) {
		this.type = type;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getGid() {
		return gid;
	}

	public void setGid(int gid) {
		this.gid = gid;
	}

	public int getBeforeLevel() {
		return beforeLevel;
	}

	public void setBeforeLevel(int beforeLevel) {
		this.beforeLevel = beforeLevel;
	}

	public int getAfterLevel() {
		return afterLevel;
	}

	public void setAfterLevel(int afterLevel) {
		this.afterLevel = afterLevel;
	}

	public int getBeforeXp() {
		return beforeXp;
	}

	public void setBeforeXp(int beforeXp) {
		this.beforeXp = beforeXp;
	}

	public int getAfterXp() {
		return afterXp;
	}

	public void setAfterXp(int afterXp) {
		this.afterXp = afterXp;
	}

	public int getBeforeAdvanceLevel() {
		return beforeAdvanceLevel;
	}

	public void setBeforeAdvanceLevel(int beforeAdvanceLevel) {
		this.beforeAdvanceLevel = beforeAdvanceLevel;
	}

	public int getAfterAdvanceLevel() {
		return afterAdvanceLevel;
	}

	public void setAfterAdvanceLevel(int afterAdvanceLevel) {
		this.afterAdvanceLevel = afterAdvanceLevel;
	}

	public int getBeforeAdvanceStage() {
		return beforeAdvanceStage;
	}

	public void setBeforeAdvanceStage(int beforeAdvanceStage) {
		this.beforeAdvanceStage = beforeAdvanceStage;
	}

	public int getAfterAdvanceStage() {
		return afterAdvanceStage;
	}

	public void setAfterAdvanceStage(int afterAdvanceStage) {
		this.afterAdvanceStage = afterAdvanceStage;
	}

	public int getBeforeStamina() {
		return beforeStamina;
	}

	public void setBeforeStamina(int beforeStamina) {
		this.beforeStamina = beforeStamina;
	}

	public int getAfterStamina() {
		return afterStamina;
	}

	public void setAfterStamina(int afterStamina) {
		this.afterStamina = afterStamina;
	}

	public int getOperateTime() {
		return operateTime;
	}

	public void setOperateTime(int operateTime) {
		this.operateTime = operateTime;
	}

	public int getBeforeSkillLevel() {
		return beforeSkillLevel;
	}

	public void setBeforeSkillLevel(int beforeSkillLevel) {
		this.beforeSkillLevel = beforeSkillLevel;
	}

	public int getAfterSkillLevel() {
		return afterSkillLevel;
	}

	public void setAfterSkillLevel(int afterSkillLevel) {
		this.afterSkillLevel = afterSkillLevel;
	}
    
	
	public int getEquipPartGid() {
		return equipPartGid;
	}

	public void setEquipPartGid(int equipPartGid) {
		this.equipPartGid = equipPartGid;
	}

	public int getEquipPartPreLv() {
		return equipPartPreLv;
	}

	public void setEquipPartPreLv(int equipPartPreLv) {
		this.equipPartPreLv = equipPartPreLv;
	}

	public int getEquipPartAfterLv() {
		return equipPartAfterLv;
	}

	public void setEquipPartAfterLv(int equipPartAfterLv) {
		this.equipPartAfterLv = equipPartAfterLv;
	}

	public int getEquipSkillGid() {
		return equipSkillGid;
	}

	public void setEquipSkillGid(int equipSkillGid) {
		this.equipSkillGid = equipSkillGid;
	}

	public int getEquipSkillPreLv() {
		return equipSkillPreLv;
	}

	public void setEquipSkillPreLv(int equipSkillPreLv) {
		this.equipSkillPreLv = equipSkillPreLv;
	}

	public int getEquipSkillAfterLv() {
		return equipSkillAfterLv;
	}

	public void setEquipSkillAfterLv(int equipSkillAfterLv) {
		this.equipSkillAfterLv = equipSkillAfterLv;
	}
   
}