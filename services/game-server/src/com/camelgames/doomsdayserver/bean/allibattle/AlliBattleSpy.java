package com.camelgames.doomsdayserver.bean.allibattle;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "a_b_s")
public class AlliBattleSpy extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732644060528L;

    private static TypeReference<Map<Long, List<Integer>>> EnemyType = new TypeReference<Map<Long, List<Integer>>>() {
    };

    public static transient String EntryTableName = "alli_battle_spy";

    private long id;
    private long userId;
    private long warId;
    private int nodeId;
    private Map<Long, List<Integer>> enemy = Maps.newHashMap();
    private int spyTime = Time.nowInt();
    private long enemyAlliance;

    protected transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.nodeId = rs.getInt("node_id");
        this.enemy = JSON.parseObject(rs.getString("enemy"), EnemyType);
        this.spyTime = rs.getInt("spy_time");
        this.enemyAlliance = rs.getLong("enemy_alliance");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "node_id", "enemy", "spy_time", "enemy_alliance" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, this.nodeId, JSON.toJSONString(this.enemy), this.spyTime, this.enemyAlliance };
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

    public int getNodeId() {
        return nodeId;
    }

    public Map<Long, List<Integer>> getEnemy() {
        return enemy;
    }

    public int getSpyTime() {
        return spyTime;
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

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public void setEnemy(Map<Long, List<Integer>> enemy) {
        this.enemy = enemy;
    }

    public void setSpyTime(int spyTime) {
        this.spyTime = spyTime;
    }

    public void addEnemy(long enemyId, List<Integer> soliders) {
        this.enemy.put(enemyId, soliders);
    }

    public long getEnemyAlliance() {
        return enemyAlliance;
    }

    public void setEnemyAlliance(long enemyAlliance) {
        this.enemyAlliance = enemyAlliance;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
