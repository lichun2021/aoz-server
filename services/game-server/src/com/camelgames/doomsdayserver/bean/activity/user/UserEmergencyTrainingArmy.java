package com.camelgames.doomsdayserver.bean.activity.user;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.EmergencyTrainingArmyService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

/**
 * 紧急特训玩家部队数据
 */
@CacheAnnotation(prefix = "u_e_t_army")
public class UserEmergencyTrainingArmy extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254335691776996L;
    private long id;
    private long userId;
    private long activityId;
    private HashMap<Integer, Integer> soldierMap = new HashMap<>();
    private HashMap<Integer, Integer> woundedMap = new HashMap<>();
    private long startCureTime; // 开始治疗的时间，实时计算按时间治疗的部队数量，每次领取已治疗的部队后更新

    transient Object[] oldColumnValue;
    public static final String EntryTableName = "user_et_army";

    public UserEmergencyTrainingArmy() {
    }

    public UserEmergencyTrainingArmy(long userId, long activityId) {
        this.userId = userId;
        this.activityId = activityId;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        activityId = rs.getLong("activity_id");
        soldierMap = GameUtility.parseTypeCountStringToMap(rs.getString("soldier_map"));
        woundedMap = GameUtility.parseTypeCountStringToMap(rs.getString("wounded_map"));
        startCureTime = rs.getLong("start_cure_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id","user_id", "activity_id", "soldier_map", "wounded_map", "start_cure_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, activityId, GameUtility.parseTypeCountMapToString(soldierMap), GameUtility.parseTypeCountMapToString(woundedMap), startCureTime };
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
        return id;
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

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public HashMap<Integer, Integer> getSoldierMap() {
        return soldierMap;
    }

    public HashMap<Integer, Integer> getWoundedMap() {
        return woundedMap;
    }

    public long getStartCureTime() {
        return startCureTime;
    }

    public void setStartCureTime(long startCureTime) {
        this.startCureTime = startCureTime;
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
        EmergencyTrainingArmyService.instance.logSoldier(userId, activityId, "addSoldiers", map);
    }

    public void removeSoldiers(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if(GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())){
                continue;
            }
            removeSoldier(ent.getKey(), ent.getValue());
        }
        EmergencyTrainingArmyService.instance.logSoldier(userId, activityId, "removeSoldiers", map);
    }

    public void addWoundeds(Map<Integer, Integer> map) {
        if (woundedMap.isEmpty()) {
            this.startCureTime = Time.nowLong();
        }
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
        EmergencyTrainingArmyService.instance.logSoldier(userId, activityId, "addWounded", map);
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
        EmergencyTrainingArmyService.instance.logSoldier(userId, activityId, "removeWounded", map);
    }

    public void setSoldierMap(Map<Integer, Integer> soldierMap) {
        this.soldierMap.clear();
        this.addSoldiers(soldierMap);
    }
}
