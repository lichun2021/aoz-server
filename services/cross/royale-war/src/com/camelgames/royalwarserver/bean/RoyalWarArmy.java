package com.camelgames.royalwarserver.bean;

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
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

@CacheAnnotation(prefix = "royal_war_army")
public class RoyalWarArmy extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "royal_war_army";

    private long userId;
    private long warId;
    private Map<Integer, Integer> allSoldierMap = Maps.newHashMap();
    private Map<Integer, Integer> soldierMap = Maps.newHashMap();
    private Map<Integer, Integer> woundedMap = Maps.newHashMap();
    private Map<Integer, Integer> puppetMap = Maps.newHashMap();
    private Map<Integer, Integer> treatmentMap = Maps.newHashMap();
    private long finishTime;
    private int treatCur = 0;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.allSoldierMap = GameUtility.parseTypeCountStringToMap(rs.getString("all_soldier_map"));
        this.soldierMap = GameUtility.parseTypeCountStringToMap(rs.getString("soldier_map"));
        this.woundedMap = GameUtility.parseTypeCountStringToMap(rs.getString("wounded_map"));
        this.puppetMap = GameUtility.parseTypeCountStringToMap(rs.getString("puppet_map"));
        this.finishTime = rs.getLong("finish_time");
        this.treatmentMap = GameUtility.parseTypeCountStringToMap(rs.getString("treatment_map"));
        this.treatCur = rs.getInt("treat_cur");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "war_id", "all_soldier_map", "soldier_map", "wounded_map", "puppet_map", "finish_time", "treatment_map", "treat_cur" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.warId, GameUtility.parseTypeCountMapToString(allSoldierMap), GameUtility.parseTypeCountMapToString(soldierMap), GameUtility.parseTypeCountMapToString(woundedMap), GameUtility.parseTypeCountMapToString(
                puppetMap), this.finishTime, GameUtility.parseTypeCountMapToString(treatmentMap), treatCur };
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

    public Map<Integer, Integer> getPuppetMap() {
        return new HashMap<Integer, Integer>(Collections.unmodifiableMap(puppetMap));
    }

    public void removePuppet(int gid, int count) {
        Integer oldCount = puppetMap.get(gid);
        if (oldCount == null || oldCount < count) {
            throw RPCExceptions.unknow();
        }
        if (oldCount - count == 0)
            puppetMap.remove(gid);
        else
            puppetMap.put(gid, oldCount - count);
    }

    public void addPuppets(Map<Integer, Integer> puppets) {
        for (Integer gid : puppets.keySet()) {
            if (GlobalType.warriorPupplet.id() != gid) {
                continue;
            }
            int newCount = 0;
            int count = puppets.get(gid);
            if (puppetMap.containsKey(gid)) {
                newCount = puppetMap.get(gid) + count;
            } else {
                newCount = count;
            }
            puppetMap.put(gid, newCount);
        }
    }

    public void clearPuppet() {
        puppetMap.clear();
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public int getTimeLeft() {
        return (int) (Math.max(this.finishTime - Time.nowLong(), 0) / 1000);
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
}
