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
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "zombie_p_ho")
public class ZombiePetHospital extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -112694732505788301L;

    public static final String EntryTableName = "zombie_pet_hospital";

    private long id;
    private long userId;
    /**
     * 可被救治部队
     * */
    private HashMap<Integer, Integer> woundedMap = new HashMap<Integer, Integer>();
    private int fluid;//培养液数量  
    private int fluidMax;//培养液上限
    private int lastUpdateFluidTime;//上次刷新培养液时间
    

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.fluid = rs.getInt("fluid");
        this.fluidMax = rs.getInt("fluid_max");
        this.lastUpdateFluidTime = rs.getInt("last_update_fluid_time");
        woundedMap = GameUtility.parseTypeCountStringToMap(rs.getString("wounded_map"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "fluid", "fluid_max", "last_update_fluid_time", "wounded_map"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.fluid, this.fluidMax, this.lastUpdateFluidTime, GameUtility.parseTypeCountMapToString(woundedMap) };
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
    

    public int getFluid() {
        return fluid;
    }

    public void setFluid(int fluid) {
        this.fluid = fluid;
    }

    public int getFluidMax() {
        return fluidMax;
    }

    public void setFluidMax(int fluidMax) {
        this.fluidMax = fluidMax;
    }

    public int getLastUpdateFluidTime() {
        return lastUpdateFluidTime;
    }

    public void setLastUpdateFluidTime(int lastUpdateFluidTime) {
        this.lastUpdateFluidTime = lastUpdateFluidTime;
    }
    
    public Map<Integer, Integer> getWoundedMap() {
        return Collections.unmodifiableMap(new HashMap<Integer, Integer>(woundedMap));
    }

    public void setWoundedMap(HashMap<Integer, Integer> woundedMap) {
        this.woundedMap = woundedMap;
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
    
    public void addWoundeds(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if (GlobalType.isWarrior(ent.getKey())) {
                addWounded(ent.getKey(), ent.getValue());
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "user:%d  solider:%d is not warrior", this.userId, ent.getKey());
            }
        }
        LoggerService.logSoldiers("zombiePetHospitalAdd", userId, map, "add_wounded", GameUtility.convertIntMapToStr(woundedMap));
    }

    public void removeWoundeds(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if (GlobalType.isWarrior(ent.getKey())) {
                removeWounded(ent.getKey(), ent.getValue());
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "user:%d  solider:%d is not warrior", this.userId, ent.getKey());
            }
        }
        LoggerService.logSoldiers("zombiePetHospitalRemove", userId, map, "remove_wounded", GameUtility.convertIntMapToStr(woundedMap));
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
}