package com.camelgames.survialwarserver.bean;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.survialwarserver.world.WorldSurvivalWar;
import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@CacheAnnotation(prefix = "survival_war_army")
public class SurvivalWarArmy extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -2120254335691776996L;

    public static final String EntryTableName = "survival_war_army";

    private long userId;
    private long warId;
    private long allianceId;
    private Map<Integer, Integer> allSoldierMap = Maps.newHashMap();
    private Map<Integer, Integer> soldierMap = Maps.newHashMap();
    private Map<Integer, Integer> woundedMap = Maps.newHashMap();
    private Map<Integer, Integer> treatmentMap = Maps.newHashMap();
    private long finishTime;
    private int treatCur = 0;
    private int maxRallySolider;//防守队列排序那里会用到
    private int towerLevel;
    private int cityLevel;
    private int leave;//是否退出了战斗 退出战斗不在主基地里显示
    
	private Map<Integer, Integer> buffs = Maps.newHashMap();
	private List<Integer> userTechs = Lists.newArrayList();
    private List<Integer> titanBattleInfo = new ArrayList<>();
	private List<Integer> titanSkinBattleInfo = new ArrayList<>();

	private List<Integer> fighterTech = Lists.newArrayList();
    private List<Integer> fighterBattleInfo = Lists.newArrayList();
    private List<Integer> fighterAdvanceLevel = Lists.newArrayList();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.allianceId = rs.getLong("alliance_id");
        this.allSoldierMap = GameUtility.parseTypeCountStringToMap(rs.getString("all_soldier_map"));
        this.soldierMap = GameUtility.parseTypeCountStringToMap(rs.getString("soldier_map"));
        this.woundedMap = GameUtility.parseTypeCountStringToMap(rs.getString("wounded_map"));
        this.finishTime = rs.getLong("finish_time");
        this.treatmentMap = GameUtility.parseTypeCountStringToMap(rs.getString("treatment_map"));
        this.treatCur = rs.getInt("treat_cur");
        this.towerLevel = rs.getInt("tower_level");
        this.cityLevel = rs.getInt("city_level");
        this.leave = rs.getInt("leave_war");
        
        this.buffs = GameUtility.parseTypeCountStringToMap(rs.getString("buffs"));
        this.userTechs = GameUtility.convertStringToList(rs.getString("user_techs"), Integer.class);
        
        titanBattleInfo = parseTitanBattleInfo(rs.getString("titan_battle_info"));
        titanSkinBattleInfo = parseTitanBattleInfo(rs.getString("titan_skin_battle_info"));
        fighterTech = parseFighterTechInfo(rs.getString("fighter_tech"));
        fighterBattleInfo = parseFighterBattleInfo(rs.getString("fighter_battle_info"));
        fighterAdvanceLevel = GameUtility.convertStringToList(rs.getString("fighter_advance_level"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "war_id", "alliance_id", "all_soldier_map", "soldier_map", "wounded_map",  "finish_time", "treatment_map", "treat_cur" ,"tower_level","city_level","leave_war",
        		"buffs","user_techs","titan_battle_info","titan_skin_battle_info", "fighter_tech", "fighter_battle_info", "fighter_advance_level"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.warId,this.allianceId , GameUtility.parseTypeCountMapToString(allSoldierMap), GameUtility.parseTypeCountMapToString(soldierMap), GameUtility.parseTypeCountMapToString(woundedMap), this.finishTime, GameUtility.parseTypeCountMapToString(treatmentMap), treatCur ,towerLevel,cityLevel
        		 ,leave,GameUtility.parseTypeCountMapToString(this.buffs), GameUtility.convertListToString(this.userTechs),titanBattleInfoToString(),titanSkinBattleInfoToString(),fighterTechToString(),fighterBattleInfoToString(), GameUtility.convertListToString(fighterAdvanceLevel)};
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }
    
    public Map<Integer, Integer> getAllSoldierMap() {
        return Collections.unmodifiableMap(new HashMap<Integer, Integer>(allSoldierMap));
    }

    public Map<Integer, Integer> getSoldierMap() {
        return Collections.unmodifiableMap(new HashMap<Integer, Integer>(soldierMap));
    }

    public Map<Integer, Integer> getWoundedMap() {
        return Collections.unmodifiableMap(new HashMap<Integer, Integer>(woundedMap));
    }

    public boolean enoughSoldierCount(int gid, int count) {
        return soldierMap.containsKey(gid) && soldierMap.get(gid) >= count;
    }

    private void removeSoldier(int gid, int count) {
        Integer oldCount = soldierMap.get(gid);
        if (oldCount == null || oldCount < count) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "user:%d  solider:%d need:%d  not enough, current solider:%s", this.userId, gid, count, JSON.toJSONString(this.soldierMap));
        }
        if (oldCount - count == 0)
            soldierMap.remove(gid);
        else
            soldierMap.put(gid, oldCount - count);
    }

    private void addSoldier(int gid, int count) {
        if (count < 0) {
            throw RPCExceptions.unknow();
        }
        int newCount = count;
        if (soldierMap.containsKey(gid)) {
            newCount += soldierMap.get(gid);
        }
        if (newCount == 0) {
            soldierMap.remove(gid);
        } else {
            soldierMap.put(gid, newCount);
        }
    }
    
    private void addAllSoldier(int gid, int count) {
        if (count < 0) {
            throw RPCExceptions.unknow();
        }
        int newCount = count;
        if (allSoldierMap.containsKey(gid)) {
            newCount += allSoldierMap.get(gid);
        }
        if (newCount == 0) {
        	allSoldierMap.remove(gid);
        } else {
        	allSoldierMap.put(gid, newCount);
        }
    }

    private void addWounded(int gid, int count) {
        int newCount = count;
        if (woundedMap.containsKey(gid)) {
            newCount += woundedMap.get(gid);
        }
        if (newCount == 0) {
            woundedMap.remove(gid);
        } else {
            woundedMap.put(gid, newCount);
        }
    }

    private void removeWounded(int gid, int count) {
        Integer oldCount = woundedMap.get(gid);
        if (oldCount == null || oldCount < count) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "wounded user:%d  solider:%d need:%d  not enough, current solider:%s", this.userId, gid, count, JSON.toJSONString(this.woundedMap));
        }
        if (oldCount - count == 0)
            woundedMap.remove(gid);
        else
            woundedMap.put(gid, oldCount - count);
    }

    public void addSoldiers(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if (GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())) {
                continue;
            }
            if (GlobalType.warriorPupplet.id() == ent.getKey()) {
                continue;
            }
            if (GlobalType.isWarrior(ent.getKey())) {
                addSoldier(ent.getKey(), ent.getValue());
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "user:%d  solider:%d is not warrior", this.userId, ent.getKey());
            }
        }
    }
    
    public void addAllSoldiers(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if (GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())) {
                continue;
            }
            if (GlobalType.warriorPupplet.id() == ent.getKey()) {
                continue;
            }
            if (GlobalType.isWarrior(ent.getKey())) {
                addAllSoldier(ent.getKey(), ent.getValue());
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "user:%d  solider:%d is not warrior", this.userId, ent.getKey());
            }
        }
    }

    public void removeSoldiers(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if (GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())) {
                continue;
            }
            removeSoldier(ent.getKey(), ent.getValue());
        }
    }

    public void addWoundeds(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if (GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())) {
                continue;
            }
            if (GlobalType.isWarrior(ent.getKey())) {
                addWounded(ent.getKey(), ent.getValue());
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "user:%d  solider:%d is not warrior", this.userId, ent.getKey());
            }
        }
    }

    public void removeWoundeds(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if (GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())) {
                continue;
            }
            if (GlobalType.isWarrior(ent.getKey())) {
                removeWounded(ent.getKey(), ent.getValue());
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "user:%d  solider:%d is not warrior", this.userId, ent.getKey());
            }
        }
    }

    public void clearSoldiers() {
        soldierMap.clear();
    }
    public void clearAllSoldiers() {
        allSoldierMap.clear();
    }

    public void clearWounded() {
        woundedMap.clear();
    }

    @Override
    public String toString() {
        return String.format("army %d allSoliders %s soldiers %s wounded %s ", userId, JsonUtils.toString(allSoldierMap),JsonUtils.toString(soldierMap), JsonUtils.toString(woundedMap));
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }
    
    public long getAllianceId() {
		return allianceId;
	}

	public void setAllianceId(long allianceId) {
		this.allianceId = allianceId;
	}

    public long getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public int getTimeLeft() {
        return (int) (Math.max(this.finishTime - Time.nowLong(), 0) / Time.Second);
    }

    public HashMap<Integer, Integer> getTreatmentMap() {
        return Maps.newHashMap(treatmentMap);
    }

    public void setTreatmentMap(Map<Integer, Integer> treatmentMap) {
        this.treatmentMap = treatmentMap;
    }

    public boolean isHospitalIdle() {
        return this.treatmentMap.size() == 0;
    }

    public boolean enoughWoundedSolider(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if (this.woundedMap.containsKey(ent.getKey()) && this.woundedMap.get(ent.getKey()) >= ent.getValue()) {
                ;
            } else {
                return false;
            }
        }
        return true;
    }

    public void clearHospital() {
        this.treatmentMap.clear();
        this.finishTime = 0;
    }

    public void speedUp(long speedTime) {
        this.finishTime = Math.max(this.finishTime - speedTime, 0);
    }

    public int getTreatCur() {
        return treatCur;
    }

    public void setTreatCur(int treatCur) {
        this.treatCur = treatCur;
    }
    
    
    public List<Integer> getFighterTech() {
		return fighterTech;
	}

	public void setFighterTech(List<Integer> fighterTech) {
		this.fighterTech = fighterTech;
	}

	public List<Integer> getFighterBattleInfo() {
		return fighterBattleInfo;
	}

	public void setFighterBattleInfo(List<Integer> fighterBattleInfo) {
		this.fighterBattleInfo = fighterBattleInfo;
	}

	public List<Integer> getFighterAdvanceLevel() {
		return fighterAdvanceLevel;
	}

	public void setFighterAdvanceLevel(List<Integer> fighterAdvanceLevel) {
		this.fighterAdvanceLevel = fighterAdvanceLevel;
	}
	
	public Map<Integer, Integer> getBuffs() {
		return buffs;
	}

	public void setBuffs(Map<Integer, Integer> buffs) {
		this.buffs = buffs;
	}

	public List<Integer> getUserTechs() {
		return userTechs;
	}

	public void setUserTechs(List<Integer> userTechs) {
		this.userTechs = userTechs;
	}
    
	public int getMaxRallySolider() {
		return maxRallySolider;
	}

	public void setMaxRallySolider(int maxRallySolider) {
		this.maxRallySolider = maxRallySolider;
	}
	
	public int getTowerLevel() {
		return towerLevel;
	}

	public void setTowerLevel(int towerLevel) {
		this.towerLevel = towerLevel;
	}
    
	public int getCityLevel() {
		return cityLevel;
	}

	public void setCityLevel(int cityLevel) {
		this.cityLevel = cityLevel;
	}
	
	public int getLeave() {
		return leave;
	}

	public void setLeave(int leave) {
		this.leave = leave;
	}
    
    /**
     * 格式是 titanGid:spellgid,level,..., spellgid, level;
     * titanGid:spellgid,level,......
     */
    private List<Integer> parseTitanBattleInfo(String s) {
        return GameUtility.convertStringToList(s, Integer.class);
    }

    private String titanBattleInfoToString() {
        if (titanBattleInfo == null || titanBattleInfo.size() == 0) {
            return "";
        }
        return StringUtils.join(this.titanBattleInfo, ",");
    }
    
    public List<Integer> getTitanBattleInfo() {
        return titanBattleInfo;
    }

    public void setTitanBattleInfo(List<Integer> titanBattleInfo) {
        this.titanBattleInfo = titanBattleInfo;
    }
    
    private String titanSkinBattleInfoToString() {
        if (titanSkinBattleInfo == null || titanSkinBattleInfo.size() == 0) {
            return "";
        }
        return StringUtils.join(this.titanSkinBattleInfo, ",");
    }
    
    public List<Integer> getTitanSkinBattleInfo() {
        return titanSkinBattleInfo;
    }

    public void setTitanSkinBattleInfo(List<Integer> titanSkinBattleInfo) {
        this.titanSkinBattleInfo = titanSkinBattleInfo;
    }
    
    
    private List<Integer> parseArmamentBattleInfo(String s) {
        return GameUtility.convertStringToList(s, Integer.class);
    }

    private List<Integer> parseFighterTechInfo(String s) {
        return GameUtility.convertStringToList(s, Integer.class);
    }

    private String fighterTechToString() {
        if (fighterTech == null || fighterTech.size() == 0) {
            return "";
        }
        return StringUtils.join(this.fighterTech, ",");
    }

    private String fighterBattleInfoToString() {
        if (fighterBattleInfo == null || fighterBattleInfo.size() == 0) {
            return "";
        }
        return StringUtils.join(this.fighterBattleInfo, ",");
    }

    private List<Integer> parseFighterBattleInfo(String s) {
        return GameUtility.convertStringToList(s, Integer.class);
    }
    
    public long getNodeId() {
    	WorldSurvivalWar worldSurvivalWar = WorldSurvivalWarManager.getInstance().getWarRead(warId);
    	if(worldSurvivalWar != null) {
    		return worldSurvivalWar.getAllianceBaseNodeId(allianceId);
    	}
    	return 0;
    }

}
