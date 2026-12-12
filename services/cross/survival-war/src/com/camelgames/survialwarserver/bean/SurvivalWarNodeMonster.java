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

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

@CacheAnnotation(prefix = "sw_node_m_")
public class SurvivalWarNodeMonster extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 7120254335691776996L;

    private long id;
    private long warId;
    private long nodeId;
    private int gid;
    private Map<Integer, Integer> oriSoldierMap = new HashMap<>();
    private Map<Integer, Integer> soldierMap = new HashMap<>();

    transient Object[] oldColumnValue;

    public static final String EntryTableName = "survival_war_node_monster";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        warId = rs.getLong("war_id");
        nodeId = rs.getInt("node_id");
        gid = rs.getInt("gid");
        oriSoldierMap = GameUtility.parseTypeCountStringToMap(rs.getString("ori_soldier_map"));
        soldierMap = GameUtility.parseTypeCountStringToMap(rs.getString("soldier_map"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "node_id", "gid", "ori_soldier_map", "soldier_map" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.nodeId, this.gid, GameUtility.parseTypeCountMapToString(oriSoldierMap), GameUtility.parseTypeCountMapToString(soldierMap) };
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
        return new String[] { "id" };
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
        return new long[] { id };
    }

    @Override
    public OwnerType getOwnerType() {
        return null;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public Map<Integer, Integer> getOriSoldierMap() {
        return oriSoldierMap;
    }

    public void setOriSoldierMap(Map<Integer, Integer> oriSoldierMap) {
        this.oriSoldierMap = oriSoldierMap;
    }

    public Map<Integer, Integer> getSoldierMap() {
        return soldierMap;
    }

    public void setSoldierMap(Map<Integer, Integer> soldierMap) {
        this.soldierMap.clear();
        this.addSoldiers(soldierMap);
    }

    public void addSoldiers(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if (GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())) {
                continue;
            }
            if (GlobalType.isWarrior(ent.getKey())) {
                addSoldier(ent.getKey(), ent.getValue());
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "solider:%d is not warrior", ent.getKey());
            }
        }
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

    private void removeSoldier(int gid, int count) {
        Integer oldCount = soldierMap.get(gid);
        if (oldCount == null || oldCount < count) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "node:%d solider:%d need:%d  not enough, current solider:%s", this.nodeId, gid, count,
                    JSON.toJSONString(this.soldierMap));
        }
        if (oldCount - count == 0) {soldierMap.remove(gid);} else {
            soldierMap.put(gid, oldCount - count);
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

    public void clearSoldiers() {
        this.soldierMap.clear();
    }
}
