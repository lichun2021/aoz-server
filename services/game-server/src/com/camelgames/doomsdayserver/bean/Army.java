package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;

@CacheAnnotation(prefix = "army")
public class Army extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254335691776996L;

    long userId;
    /**
     * 可用部队 key: gid value: count
     */
    private HashMap<Integer, Integer> soldierMap = new HashMap<Integer, Integer>();

    /**
     * 可被救治部队
     * */
    private HashMap<Integer, Integer> woundedMap = new HashMap<Integer, Integer>();
    private int zombieHospitalReset;//处理生化医院旧数据 0,已经处理的 1

	transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        soldierMap = GameUtility.parseTypeCountStringToMap(rs.getString("soldier_map"));
        woundedMap = GameUtility.parseTypeCountStringToMap(rs.getString("wounded_map"));
        zombieHospitalReset = rs.getInt("zombie_hospital_reset");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "soldier_map", "wounded_map" ,"zombie_hospital_reset"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, GameUtility.parseTypeCountMapToString(soldierMap), GameUtility.parseTypeCountMapToString(woundedMap),this.zombieHospitalReset };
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
        return "user_army";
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
    
    public int getZombieHospitalReset() {
		return zombieHospitalReset;
	}

	public void setZombieHospitalReset(int zombieHospitalReset) {
		this.zombieHospitalReset = zombieHospitalReset;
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
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "wounded user:%d  solider:%d need:%d  not enough, current solider:%s", this.userId, gid, count, this.woundedMap);
        }
        if (oldCount - count == 0)
            woundedMap.remove(gid);
        else
            woundedMap.put(gid, oldCount - count);
    }

    public void addSoldiers(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if(GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())){
                continue;
            }
            if (GlobalType.isWarrior(ent.getKey())) {
                addSoldier(ent.getKey(), ent.getValue());
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "user:%d  solider:%d is not warrior", this.userId, ent.getKey());
            }
        }
    }

    public void removeSoldiers(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if(GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())){
                continue;
            }
            // if (GlobalType.isWarrior(ent.getKey())) {
            removeSoldier(ent.getKey(), ent.getValue());
            // } else {
            // throw RPCExceptions.unknow();
            // }
        }
    }

    public void addWoundeds(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if(GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())){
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
            if(GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())){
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

    public void clearWounded() {
        woundedMap.clear();
    }

    @Override
    public String toString() {
        return String.format("army %d soldiers %s wounded %s ", userId, JsonUtils.toString(soldierMap), JsonUtils.toString(woundedMap));
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}