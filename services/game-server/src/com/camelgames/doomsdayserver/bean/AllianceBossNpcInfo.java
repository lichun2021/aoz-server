package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.AllianceBossNpcState;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "a_b_npc")
public class AllianceBossNpcInfo extends EntryObject implements SqlObject {
    /**
     * 
     */
    private static final long serialVersionUID = 1051777767395357405L;

    public static final transient String EntryTableName = "alliance_boss_npc";

    private long id;
    private long globalStateId;
    private long allianceId;
    private int gid;
    private int level;
    private long nodeId;
    private int fightCount;
    private Map<Integer, Double> soldiers;
    private long createTime;
    private long initTime;
    private int state;
    private int wave;

    transient private Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.globalStateId = rs.getLong("global_state_id");
        this.allianceId = rs.getLong("alliance_id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.nodeId = rs.getLong("node_id");
        this.fightCount = rs.getInt("fight_count");
        this.soldiers = getSoldierMap(rs.getString("soldiers"));
        this.createTime = rs.getLong("create_time");
        this.initTime = rs.getLong("init_time");
        this.state = rs.getInt("state");
        this.wave = rs.getInt("wave");

    }

    private Map<Integer, Double> getSoldierMap(String soldierStr) {
        Map<Integer, Double> retMap = new HashMap<Integer, Double>();
        if (!StringUtils.isEmpty(soldierStr)) {
            String[] arr = soldierStr.split(",");
            for (int index = 0; index < arr.length; index = index + 2) {
                int gid = Integer.parseInt(arr[index]);
                double leftHp = Double.parseDouble(arr[index + 1]);
                if (leftHp > 0) {
                    retMap.put(gid, leftHp);
                }
            }
        }
        return retMap;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "global_state_id", "alliance_id", "gid", "level", "node_id", "fight_count", "soldiers", "create_time", "init_time", "state", "wave" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, globalStateId, allianceId, gid, level, nodeId, fightCount, getSolderStr(), createTime, initTime, state, wave };
    }

    private String getSolderStr() {
        List<String> list = new ArrayList<String>();
        if (soldiers == null) {
            return "";
        }
        for (Integer gid : soldiers.keySet()) {
            list.add(gid + "");
            list.add(soldiers.get(gid) + "");
        }
        return StringUtils.join(list, ",");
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
        return new String[] { "alliance_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "fight_count" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { allianceId };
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
    public String getEntryTableName() {
        return EntryTableName;
    }

    // npc被杀掉
    public boolean isKilled() {
        return state == AllianceBossNpcState.killed.id();
    }

    public boolean notInBattle() {
        return state == AllianceBossNpcState.incage.id();
    }

    // npc还活着
    public boolean isLive() {
        return state == AllianceBossNpcState.alive.id();
    }

    public void clearAttribute() {
        this.gid = 0;
        this.level = 0;
        this.nodeId = 0;
        this.fightCount = 0;
        this.soldiers = new HashMap<Integer, Double>();
        this.createTime = 0;
        this.initTime = 0;
        this.state = AllianceBossNpcState.incage.id();

    }

    public void setGid(int gid) {
        this.gid = gid;

    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setNodeId(long nodeId2) {
        this.nodeId = nodeId2;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public void setInitTime(long initTime) {
        this.initTime = initTime;

    }

    public boolean hasNode() {
        return nodeId > 0;
    }

    public long getNodeId() {
        return nodeId;
    }

    public int getGid() {
        return gid;
    }

    public long getId() {
        return id;
    }

    public int getLevel() {
        return level;
    }

    public long getGlobalStateId() {
        return globalStateId;
    }

    public void markKilled() {
        this.state = AllianceBossNpcState.killed.id();
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getFightCount() {
        return fightCount;
    }

    public void setFightCount(int fightCount) {
        this.fightCount = fightCount;
    }

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setGlobalStateId(long globalStateId) {
        this.globalStateId = globalStateId;
    }

    public void markFight() {
        this.state = AllianceBossNpcState.alive.id();
    }

    // 怪物没有放出
    public boolean isInCage() {
        return this.state == AllianceBossNpcState.incage.id();
    }

    public void setSoldiders(Map<Integer, Double> bossLeftHpMap) {
        this.soldiers = bossLeftHpMap;
    }

    public double getFirstBossLeftHp() {
        if (soldiers == null || soldiers.size() == 0) {
            return 1;
        } else {
            for (Integer gid : soldiers.keySet()) {
                return soldiers.get(gid);
            }
            return 1;
        }
    }

    public int getWave() {
        return wave;
    }

    public void setWave(int wave) {
        this.wave = wave;
    }

    public boolean dead() {
        return state == AllianceBossNpcState.killed.id();
    }

    public Map<Integer, Double> getSoldiers() {
        return Collections.unmodifiableMap(soldiers);
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
