package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "u_e_t_battle_report_")
public class UserEmergencyTrainingBattleReport extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254335691776996L;
    private long id;
    private long userId;
    private long activityId;
    private int stageId;
    private int nodeId;
    private boolean isWin;
    private int timestamp;
    private long soldierPower;
    private long soldierPop;
    private long woundedPop;
    private long losePower;
    private long killEnemyPop;
    private long playBackId;

    transient Object[] oldColumnValue;
    public static final String EntryTableName = "user_et_battle_report";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        activityId = rs.getLong("activity_id");
        stageId = rs.getInt("stage_id");
        nodeId = rs.getInt("node_id");
        isWin = rs.getBoolean("is_win");
        timestamp = rs.getInt("timestamp");
        soldierPower = rs.getLong("soldier_power");
        soldierPop = rs.getLong("soldier_pop");
        woundedPop = rs.getLong("wounded_pop");
        losePower = rs.getLong("lose_power");
        killEnemyPop = rs.getLong("kill_pop");
        playBackId = rs.getLong("playback_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id","user_id", "activity_id", "stage_id", "node_id", "is_win", "timestamp", "soldier_power", "soldier_pop", "wounded_pop", "lose_power", "kill_pop",
                "playback_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, activityId, stageId, nodeId, isWin, timestamp, soldierPower, soldierPop, woundedPop, losePower, killEnemyPop, playBackId };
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

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public void setStageId(int stageId) {
        this.stageId = stageId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public void setWin(boolean win) {
        isWin = win;
    }

    public void setTimestamp(int timestamp) {
        this.timestamp = timestamp;
    }

    public void setSoldierPower(long soldierPower) {
        this.soldierPower = soldierPower;
    }

    public void setSoldierPop(long soldierPop) {
        this.soldierPop = soldierPop;
    }

    public void setLosePower(long losePower) {
        this.losePower = losePower;
    }

    public void setKillEnemyPop(long killEnemyPop) {
        this.killEnemyPop = killEnemyPop;
    }

    public void setWoundedPop(long woundedPop) {
        this.woundedPop = woundedPop;
    }

    public void setPlayBackId(long playBackId) {
        this.playBackId = playBackId;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public long getActivityId() {
        return activityId;
    }

    public int getStageId() {
        return stageId;
    }

    public int getNodeId() {
        return nodeId;
    }

    public boolean isWin() {
        return isWin;
    }

    public int getTimestamp() {
        return timestamp;
    }

    public long getSoldierPower() {
        return soldierPower;
    }

    public long getSoldierPop() {
        return soldierPop;
    }

    public long getWoundedPop() {
        return woundedPop;
    }

    public long getLosePower() {
        return losePower;
    }

    public long getKillEnemyPop() {
        return killEnemyPop;
    }

    public long getPlayBackId() {
        return playBackId;
    }
}
