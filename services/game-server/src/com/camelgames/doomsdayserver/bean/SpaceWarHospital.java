package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@CacheAnnotation(prefix = "space_war_hospital_")
public class SpaceWarHospital extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 4452899612289376650L;
    public static final String EntryTableName = "space_war_hospital";

    private long userId;
    private long warId;
    private long enterTime;
    private Map<Integer, Integer> deadMap = Maps.newHashMap();
    private boolean rewarded;

    transient Object[] oldValues;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        warId = rs.getLong("war_id");
        enterTime = rs.getLong("enter_time");
        deadMap = GameUtility.convertListStringToMap(rs.getString("dead_map"));
        rewarded = rs.getBoolean("rewarded");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "war_id",  "enter_time", "dead_map", "rewarded" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, warId, enterTime, GameUtility.convertIntMapToStr(deadMap), rewarded };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldValues;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        oldValues = oldColumnValue;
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getEnterTime() {
        return enterTime;
    }

    public void setEnterTime(long enterTime) {
        this.enterTime = enterTime;
    }

    public Map<Integer, Integer> getDeadMap() {
        return deadMap;
    }

    public void setDeadMap(Map<Integer, Integer> deadMap) {
        this.deadMap = deadMap;
    }

    public void healDeadMap(Map<Integer, Integer> cureMap) {
        this.deadMap = GameUtility.dec(deadMap, cureMap);
        List<Integer> deleteGid = Lists.newArrayList();
        for (int gid : deadMap.keySet()) {
            if (deadMap.get(gid) == 0) {
                deleteGid.add(gid);
            }
        }
        for (int gid : deleteGid) {
            deadMap.remove(gid);
        }
    }

    public boolean isRewarded() {
        return rewarded;
    }

    public void setRewarded(boolean rewarded) {
        this.rewarded = rewarded;
    }

    public int getDeadPop() {
        return WarriorConfManager.getInstance().getWarriorPopulation(deadMap);
    }

    public boolean isValid() {
        return Time.nowLong() <= GlobalConf.instance.getSpaceWarHospitalDuration() * Time.Day + enterTime;
    }

    public void removeSoldier(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if(GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())){
                continue;
            }
            if (GlobalType.isWarrior(ent.getKey())) {
                removeSoldier(ent.getKey(), ent.getValue());
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "user:%d  solider:%d is not warrior", this.userId, ent.getKey());
            }
        }
    }

    private void removeSoldier(int gid, int count) {
        Integer oldCount = deadMap.get(gid);
        if (oldCount == null || oldCount < count) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "deadMap user:%d  solider:%d need:%d  not enough, current solider:%s", this.userId, gid, count, this.deadMap);
        }
        if (oldCount - count == 0)
            deadMap.remove(gid);
        else
            deadMap.put(gid, oldCount - count);
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }
}
