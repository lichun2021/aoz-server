package com.camelgames.royalwarserver.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "royal_war_node_act")
public class RoyalWarNodeAct extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 3971288553859601087L;

    public static final String EntryTableName = "royal_war_node_act";

    private long id;
    private long nodeId;
    private long warId;
    private int battleField;
    private int gid;
    private int level;
    private int createTime = Time.nowInt();
    private double hp; // 该字段暂时不用
    private int expireTime = Time.nowInt();
    private RoyalWarStatus status = RoyalWarStatus.Wait1; // 当前状态

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.nodeId = rs.getLong("node_id");
        this.warId = rs.getLong("war_id");
        this.battleField = rs.getInt("battle_field");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.createTime = rs.getInt("create_time");
        this.hp = rs.getDouble("hp");
        this.expireTime = rs.getInt("expire_time");
        this.status = IdEnum.get(RoyalWarStatus.class, rs.getInt("status"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "node_id", "war_id", "battle_field", "gid", "level", "create_time", "hp", "expire_time", "status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.nodeId, this.warId, this.battleField, this.gid, this.level, this.createTime, this.hp, this.expireTime, this.status.id() };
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
        return new String[] { "war_id" };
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
        return new long[] { warId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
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

    public double getHp() {
        return hp;
    }

    public void setHp(double hp) {
        this.hp = hp;
    }

    public void setLeftHp(double hp2) {
        this.hp = hp2;
    }

    public int getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(int expireTime) {
        this.expireTime = expireTime;
    }

    public RoyalWarStatus getStatus() {
        return status;
    }

    public void setStatus(RoyalWarStatus status) {
        this.status = status;
    }

    public int getBattleField() {
        return battleField;
    }

    public void setBattleField(int battleField) {
        this.battleField = battleField;
    }
}
