package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.TitanStatus;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.TitanAdvanceConf;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "titan")
public class Titan extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = 2721732620851985498L;
    long id;
	long userId;
	int type;
	String name;
    int gid;
    TitanStatus status;
    int xp;
    int advanceLevel = 0;
    int advanceStage = 0;
	int finishTime;
    int stamina;
    int lastUpdateStaminaTime;
    long troopId;
    int goldBuyStaminaCount;
    int wearSkin;
    int nameCD;
	transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
    	id = rs.getLong("id");
        userId = rs.getLong("user_id");
        type = rs.getInt("type");
        name = rs.getString("name");
        gid = rs.getInt("gid");
        advanceLevel = rs.getInt("advance_level");
        advanceStage = rs.getInt("advance_stage");
        status = IdEnum.get(TitanStatus.class, rs.getInt("status"));
        xp = rs.getInt("xp");
        finishTime = rs.getInt("finish_time");
        stamina = rs.getInt("stamina");
        lastUpdateStaminaTime = rs.getInt("last_update_stamina_time");
        troopId = rs.getLong("troop_id");
        goldBuyStaminaCount = rs.getInt("gold_buy_stamina_count");
        wearSkin = rs.getInt("wear_skin");
        nameCD = rs.getInt("name_cd");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "type","name", "gid", "advance_level","advance_stage" ,"status", "xp", "finish_time", "stamina", "last_update_stamina_time", "troop_id","gold_buy_stamina_count","wear_skin","name_cd"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.type, name, gid,  advanceLevel, advanceStage,status.id(), xp, finishTime, stamina, lastUpdateStaminaTime, troopId ,goldBuyStaminaCount ,wearSkin,nameCD};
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
        return "titan";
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

    public TitanStatus getStatus() {
        return status;
    }

    public void setStatus(TitanStatus status) {
        this.status = status;
    }

    public int getXp() {
        return xp;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    public int getStamina() {
        return stamina;
    }

    public void setStamina(int stamina) {
        this.stamina = stamina;
    }

    public int getAdvanceLevel() {
        return advanceLevel;
    }

    public void setAdvanceLevel(int advanceLevel) {
        this.advanceLevel = advanceLevel;
    }

    public int getLastUpdateStaminaTime() {
        return lastUpdateStaminaTime;
    }

    public void setLastUpdateStaminaTime(int lastUpdateStaminaTime) {
        this.lastUpdateStaminaTime = lastUpdateStaminaTime;
    }

    public boolean isIdle() {
        return troopId == 0;
    }

    public long getTroopId() {
        return troopId;
    }

    public void setTroopId(long troopId) {
        this.troopId = troopId;
    }

    public void setIdle() {
        this.troopId = 0;
    }
    
    public int getType() {
		return type;
	}

	public void setType(int type) {
		this.type = type;
	}
	
	public int getAdvanceStage() {
		return advanceStage;
	}

	public void setAdvanceStage(int advanceStage) {
		this.advanceStage = advanceStage;
	}
	
	public int getGoldBuyStaminaCount() {
		return goldBuyStaminaCount;
	}

	public void setGoldBuyStaminaCount(int goldBuyStaminaCount) {
		this.goldBuyStaminaCount = goldBuyStaminaCount;
	}
	
	public int getWearSkin() {
		return wearSkin;
	}

	public void setWearSkin(int wearSkin) {
		this.wearSkin = wearSkin;
	}

    public int getNameCD() {
        return nameCD;
    }

    public void setNameCD(int nameCD) {
        this.nameCD = nameCD;
    }

    public List<Integer> getTitanActiveSkillGids() {
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(gid);
        Map<Integer, List<TitanAdvanceConf>> titanAdvanceMap = ConfigManager.getInstance().getTitanAdvancdConfMap();
        List<TitanAdvanceConf> advanceList = titanAdvanceMap.get(warriorConf.getWtype().id());
        List<Integer> gidList = Lists.newArrayList();
        for(TitanAdvanceConf conf : advanceList) {
        	gidList.addAll(conf.getActivateSkill());
        }
        
        return gidList;
        
    }
    
    public List<Integer> getTitanPassiveSkillGids() {
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(gid);
        
        Map<Integer, List<TitanAdvanceConf>> titanAdvanceMap = ConfigManager.getInstance().getTitanAdvancdConfMap();
        List<TitanAdvanceConf> advanceList = titanAdvanceMap.get(warriorConf.getWtype().id());
        List<Integer> gidList = Lists.newArrayList();
        for(TitanAdvanceConf conf : advanceList) {
        	gidList.addAll(conf.getPassiveSkill());
        }
        
        return gidList;
    }
    
    public int getUltimateSkill() {
    	 WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(gid);
    	 Map<Integer, List<TitanAdvanceConf>> titanAdvanceMap = ConfigManager.getInstance().getTitanAdvancdConfMap();
    	 List<TitanAdvanceConf> advanceList = titanAdvanceMap.get(warriorConf.getWtype().id());
    	 for(TitanAdvanceConf conf : advanceList) {
    		 if(conf.getUltimateSkill() > 0) {
    			 return conf.getUltimateSkill();
    		 }
    	 }
    	 return 0;
    }
}