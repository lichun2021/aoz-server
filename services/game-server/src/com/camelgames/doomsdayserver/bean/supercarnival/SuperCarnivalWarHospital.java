package com.camelgames.doomsdayserver.bean.supercarnival;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "super_carnival_war_hospital")
public class SuperCarnivalWarHospital extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1l;

    public static final String EntryTableName = "super_carnival_war_hospital";

    private long id;
    private long userId;
    private long warId;
    private Map<Integer, Integer> woundMap = new TreeMap<Integer, Integer>();
    private Map<Integer, Integer> treatMap = new TreeMap<Integer, Integer>();
    private long treatTime; // 治疗结束时间，如果这个数值为0表示没有部队在治疗

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.woundMap = GameUtility.parseTypeCountStringToMap(rs.getString("wound_map"));
        this.treatMap = GameUtility.parseTypeCountStringToMap(rs.getString("treat_map"));
        this.treatTime = rs.getLong("treat_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "wound_map", "treat_map", "treat_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, GameUtility.parseTypeCountMapToString(this.woundMap), GameUtility.parseTypeCountMapToString(this.treatMap), this.treatTime };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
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
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public long getWarId() {
        return warId;
    }

    public Map<Integer, Integer> getWoundMap() {
        return Maps.newHashMap(woundMap);
    }

    public Map<Integer, Integer> getTreatMap() {
        return Maps.newHashMap(treatMap);
    }

    public long getTreatTime() {
        return treatTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setWoundMap(Map<Integer, Integer> woundMap) {
        this.woundMap = woundMap;
    }

    public void setTreatMap(Map<Integer, Integer> treatMap) {
        this.treatMap = treatMap;
    }

    public void setTreatTime(long treatTime) {
        this.treatTime = treatTime;
    }

    public void doLoginClear() {
        this.woundMap.clear();
        this.treatMap.clear();
        this.treatTime = 0;
    }

    public void doHarvestClear() {
        for (Entry<Integer, Integer> ent : this.treatMap.entrySet()) {
            addWounded(ent.getKey(), -ent.getValue());
        }
        treatMap.clear();
        this.treatTime = 0;
    }

    private void addWounded(int gid, int count) {
        addToMap(woundMap, gid, count);
    }

    private void addToMap(Map<Integer, Integer> map, int gid, int count) {
        int newCount = count;
        if (map.containsKey(gid)) {
            newCount += map.get(gid);
        }
        if (newCount < 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "user:%d  solider:%d addcount %d, resultCount %d, current solider:%s", this.userId, gid, count, newCount, JsonUtils.toString(map));
        } else if (newCount == 0) {
            map.remove(gid);
        } else {
            map.put(gid, newCount);
        }
    }

    public void setCureMap(Map<Integer, Integer> cureMap) {
        this.treatMap.clear();
        this.treatMap.putAll(cureMap);
    }

    public void addWounds(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if (GlobalType.isWarrior(ent.getKey())) {
                addWounded(ent.getKey(), ent.getValue());
            } else {
                LoggerService.error("user {} soldier {} is not warrior!", this.userId, ent.getKey());
            }
        }
    }
    
    public boolean needHint() {
        if (treatMap.size() > 0) {
            return this.treatTime < Time.nowLong();
        } else {
            return woundMap.size() > 0;
        }
    }

}
