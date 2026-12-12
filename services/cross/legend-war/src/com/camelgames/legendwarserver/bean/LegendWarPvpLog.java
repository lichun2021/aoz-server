package com.camelgames.legendwarserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "legend_war_pvp_log")
public class LegendWarPvpLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 3971288553859601087L;

    public static final String EntryTableName = "legend_war_pvp_log";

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
    private boolean attacker;
    private boolean win;
    private String survivals = "";
    private String deaths = "";
    private String wounded = "";
    private String kills = "";
    private long powerLose;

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
        this.attacker = rs.getBoolean("attacker");
        this.win = rs.getBoolean("win");
        this.survivals = rs.getString("survivals");
        this.deaths = rs.getString("deaths");
        this.wounded = rs.getString("wounded");
        this.kills = rs.getString("kills");
        this.powerLose = rs.getLong("power_lose");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "alliance_id", "server_id", "war_id", "status", "play_back_id", "node_id", "gid", "level", "create_time", "attacker", "win", "survivals", "deaths",
                "wounded", "kills", "power_lose" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.allianceId, this.serverId, this.warId, this.status, this.playBackId, this.nodeId, this.gid, this.level, this.createTime, this.attacker,
                this.win, this.survivals, this.deaths, this.wounded, this.kills, this.powerLose, };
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

    public long getNodeId() {
        return nodeId;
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

    public boolean isAttacker() {
        return attacker;
    }

    public boolean isWin() {
        return win;
    }

    public String getSurvivals() {
        return survivals;
    }

    public String getDeaths() {
        return deaths;
    }

    public String getWounded() {
        return wounded;
    }

    public String getKills() {
        return kills;
    }

    public long getPowerLose() {
        return powerLose;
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

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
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

    public void setAttacker(boolean attacker) {
        this.attacker = attacker;
    }

    public void setWin(boolean win) {
        this.win = win;
    }

    public void setSurvivals(String survivals) {
        this.survivals = survivals;
    }

    public void setDeaths(String deaths) {
        this.deaths = deaths;
    }

    public void setWounded(String wounded) {
        this.wounded = wounded;
    }

    public void setKills(String kills) {
        this.kills = kills;
    }

    public void setPowerLose(long powerLose) {
        this.powerLose = powerLose;
    }

}