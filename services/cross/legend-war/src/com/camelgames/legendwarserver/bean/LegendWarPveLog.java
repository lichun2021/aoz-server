package com.camelgames.legendwarserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "legend_war_pve_log")
public class LegendWarPveLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 3971288553859601087L;

    public static final String EntryTableName = "legend_war_pve_log";

    private long id;
    private long userId;
    private long allianceId;
    private int serverId;
    private long warId;
    private int status;
    private long playBackId;
    private long nodeId;
    private int gid;
    private int level;
    private long createTime = Time.nowLong();
    private long leftHp;
    private int deathSolider;
    private int woundedSolider;
    private int killSolider;
    private int survivalSolider;
    private int totalPower;
    private int losePower;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.serverId = rs.getInt("server_id");
        this.warId = rs.getLong("war_id");
        this.status = rs.getInt("status");
        this.playBackId = rs.getLong("play_back_id");
        this.nodeId = rs.getLong("node_id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.createTime = rs.getLong("create_time");
        this.leftHp = rs.getInt("left_hp");
        this.deathSolider = rs.getInt("death_solider");
        this.woundedSolider = rs.getInt("wounded_solider");
        this.killSolider = rs.getInt("kill_solider");
        this.survivalSolider = rs.getInt("survival_solider");
        this.totalPower = rs.getInt("total_power");
        this.losePower = rs.getInt("lose_power");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "alliance_id", "server_id", "war_id", "status", "play_back_id", "node_id", "gid", "level", "create_time", "left_hp", "death_solider", "wounded_solider",
                "kill_solider", "survival_solider", "total_power", "lose_power" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.allianceId, this.serverId, this.warId, this.status, this.playBackId, this.nodeId, this.gid, this.level, this.createTime, this.leftHp,
                this.deathSolider, this.woundedSolider, this.killSolider, this.survivalSolider, this.totalPower, this.losePower };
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { id };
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
        return OwnerType.None;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public int getServerId() {
        return serverId;
    }

    public long getWarId() {
        return warId;
    }

    public int getStatus() {
        return status;
    }

    public long getPlayBackId() {
        return playBackId;
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public long getCreateTime() {
        return createTime;
    }

    public int getDeathSolider() {
        return deathSolider;
    }

    public int getWoundedSolider() {
        return woundedSolider;
    }

    public int getKillSolider() {
        return killSolider;
    }

    public int getSurvivalSolider() {
        return survivalSolider;
    }

    public int getTotalPower() {
        return totalPower;
    }

    public int getLosePower() {
        return losePower;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public void setPlayBackId(long playBackId) {
        this.playBackId = playBackId;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public void setDeathSolider(int deathSolider) {
        this.deathSolider = deathSolider;
    }

    public void setWoundedSolider(int woundedSolider) {
        this.woundedSolider = woundedSolider;
    }

    public void setKillSolider(int killSolider) {
        this.killSolider = killSolider;
    }

    public void setSurvivalSolider(int survivalSolider) {
        this.survivalSolider = survivalSolider;
    }

    public void setTotalPower(int totalPower) {
        this.totalPower = totalPower;
    }

    public void setLosePower(int losePower) {
        this.losePower = losePower;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public long getLeftHp() {
        return leftHp;
    }

    public void setLeftHp(long leftHp) {
        this.leftHp = leftHp;
    }

}