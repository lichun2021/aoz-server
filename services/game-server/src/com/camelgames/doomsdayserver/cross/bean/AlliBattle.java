package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.CrossWarStatus;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "alli_b")
public class AlliBattle extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final long DefaultDeclareTime = 0L;

    public static final String EntryTableName = "alli_battle";

    private long id;
    private long attackAllianceId;
    private int attackServerId;
    private long defendAllianceId;
    private int defendServerId;
    private long declareTime;
    private long weekStart;
    private int attackTimes;
    private int defendTimes;
    private String attackUniqueId;
    private String defendUniqueId;
    private CrossWarStatus status = CrossWarStatus.waiting;
    private int battleServerId;
    private int mapIndex = 1;

    private long finishTime;
    // 分出胜负的时间
    private long endTime;
    private long winAlliance;
    // 是否攻陷大本营
    private int type;

    private int oldAttackScore;
    private int newAttackScore;
    private int oldDefendScore;
    private int newDefendScore;

    private boolean isReplayDelete;
    private long lastSyncSnapTime;
    private int replayNum;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.attackAllianceId = rs.getLong("attack_alliance_id");
        this.attackServerId = rs.getInt("attack_server_id");
        this.defendAllianceId = rs.getLong("defend_alliance_id");
        this.defendServerId = rs.getInt("defend_server_id");
        this.declareTime = rs.getLong("declare_time");
        this.weekStart = rs.getLong("week_start");
        this.attackTimes = rs.getInt("attack_times");
        this.defendTimes = rs.getInt("defend_times");
        this.attackUniqueId = rs.getString("attack_unique_id");
        this.defendUniqueId = rs.getString("defend_unique_id");
        this.status = IdEnum.get(CrossWarStatus.class, rs.getInt("war_status"));
        this.battleServerId = rs.getInt("battle_server_id");
        this.mapIndex = rs.getInt("map_index");

        this.finishTime = rs.getLong("finish_time");
        this.endTime = rs.getLong("end_time");
        this.winAlliance = rs.getLong("win_alliance");
        this.type = rs.getInt("type");
        this.oldAttackScore = rs.getInt("old_attack_score");
        this.newAttackScore = rs.getInt("new_attack_score");
        this.oldDefendScore = rs.getInt("old_defend_score");
        this.newDefendScore = rs.getInt("new_defend_score");
        this.isReplayDelete = rs.getBoolean("is_replay_delete");
        this.lastSyncSnapTime = rs.getLong("last_sync_snap_time");
        this.replayNum = rs.getInt("replay_num");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "attack_alliance_id", "attack_server_id", "defend_alliance_id", "defend_server_id", "declare_time", "week_start", "attack_times", "defend_times",
                "attack_unique_id", "defend_unique_id", "war_status", "battle_server_id", "map_index", "finish_time", "end_time", "win_alliance", "type", "old_attack_score", "new_attack_score",
                "old_defend_score", "new_defend_score", "is_replay_delete", "last_sync_snap_time", "replay_num" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.attackAllianceId, this.attackServerId, this.defendAllianceId, this.defendServerId, this.declareTime, this.weekStart, this.attackTimes, this.defendTimes,
                this.attackUniqueId, this.defendUniqueId, this.status.id(), this.battleServerId, this.mapIndex, this.finishTime, this.endTime, this.winAlliance, this.type, this.oldAttackScore,
                this.newAttackScore, this.oldDefendScore, this.newDefendScore, isReplayDelete, this.lastSyncSnapTime, this.replayNum };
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
        return new String[] { "attack_alliance_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "replay_num" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.attackAllianceId };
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

    public long getAttackAllianceId() {
        return attackAllianceId;
    }

    public long getDefendAllianceId() {
        return defendAllianceId;
    }

    public long getDeclareTime() {
        return declareTime;
    }

    public int getDeclareTimeInt() {
        return (int) (declareTime / 1000);
    }

    public long getWeekStart() {
        return weekStart;
    }

    public int getAttackTimes() {
        return attackTimes;
    }

    public int getDefendTimes() {
        return defendTimes;
    }

    public String getAttackUniqueId() {
        return attackUniqueId;
    }

    public String getDefendUniqueId() {
        return defendUniqueId;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setAttackAllianceId(long attackAllianceId) {
        this.attackAllianceId = attackAllianceId;
    }

    public void setDefendAllianceId(long defendAllianceId) {
        this.defendAllianceId = defendAllianceId;
    }

    public void setDeclareTime(long declareTime) {
        this.declareTime = declareTime;
    }

    public void setWeekStart(long weekStart) {
        this.weekStart = weekStart;
    }

    public void setAttackTimes(int attackTimes) {
        this.attackTimes = attackTimes;
    }

    public void setDefendTimes(int defendTimes) {
        this.defendTimes = defendTimes;
    }

    public void setAttackUniqueId(String attackUniqueId) {
        this.attackUniqueId = attackUniqueId;
    }

    public void setDefendUniqueId(String defendUniqueId) {
        this.defendUniqueId = defendUniqueId;
    }

    public CrossWarStatus getStatus() {
        return status;
    }

    public void setStatus(CrossWarStatus status) {
        this.status = status;
    }

    public int getAttackServerId() {
        return attackServerId;
    }

    public int getDefendServerId() {
        return defendServerId;
    }

    public void setAttackServerId(int attackServerId) {
        this.attackServerId = attackServerId;
    }

    public void setDefendServerId(int defendServerId) {
        this.defendServerId = defendServerId;
    }

    public int getBattleServerId() {
        return battleServerId;
    }

    public void setBattleServerId(int battleServerId) {
        this.battleServerId = battleServerId;
    }

    public int getMapIndex() {
        return mapIndex;
    }

    public void setMapIndex(int mapIndex) {
        this.mapIndex = mapIndex;
    }

    public int getType() {
        return type;
    }

    public boolean isEnd() {
        return status != CrossWarStatus.waiting && status != CrossWarStatus.fight;
    }

    public boolean isFighting() {
        return status == CrossWarStatus.fight;
    }

    public long getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(long l) {
        this.finishTime = l;
    }

    public long getStartTime() {
        return declareTime;
    }

    public void setEndTime(long nowLong) {
        this.endTime = nowLong;

    }

    public void setType(int id2) {
        this.type = id2;

    }

    public void setWinAlliance(long winAlliance2) {
        this.winAlliance = winAlliance2;
    }

    public long oneHourBeforeWar() {
        return this.declareTime - Time.Hour;
    }

    public long oneHourAfterWar() {
        return this.finishTime + Time.Hour;
    }

    public long getEndTime() {
        return endTime;
    }

    public long getWinAlliance() {
        return winAlliance;
    }

    public int getOldAttackScore() {
        return oldAttackScore;
    }

    public int getNewAttackScore() {
        return newAttackScore;
    }

    public int getOldDefendScore() {
        return oldDefendScore;
    }

    public int getNewDefendScore() {
        return newDefendScore;
    }

    public void setOldAttackScore(int oldAttackScore) {
        this.oldAttackScore = oldAttackScore;
    }

    public void setNewAttackScore(int newAttackScore) {
        this.newAttackScore = newAttackScore;
    }

    public void setOldDefendScore(int oldDefendScore) {
        this.oldDefendScore = oldDefendScore;
    }

    public void setNewDefendScore(int newDefendScore) {
        this.newDefendScore = newDefendScore;
    }

    public int getAttackChangeScore() {
        return this.newAttackScore - this.oldAttackScore;
    }

    public int getDefendChangeScore() {
        return this.newDefendScore - this.oldDefendScore;
    }

    public int getEndTimeInt() {
        return (int) (this.endTime / 1000);
    }

    public boolean isAttackWin() {
        return this.winAlliance == this.attackAllianceId;
    }

    public boolean isDefendWin() {
        return this.winAlliance == this.defendAllianceId;
    }

    public boolean isReplayDelete() {
        return isReplayDelete;
    }

    public void setReplayDelete(boolean isReplayDelete) {
        this.isReplayDelete = isReplayDelete;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getLastSyncSnapTime() {
        return lastSyncSnapTime;
    }

    public void setLastSyncSnapTime(long lastSyncSnapTime) {
        this.lastSyncSnapTime = lastSyncSnapTime;
    }

    public boolean isLiveEnd() {
        return this.endTime > 0 && Time.nowLong() > this.endTime + GlobalConf.instance.getAlliBattleLiveDelay() + Time.Second;
    }

    public int getReplayNum() {
        return replayNum;
    }

    public void setReplayNum(int replayNum) {
        this.replayNum = replayNum;
    }

    public void addReplayNum() {
        this.replayNum += 1;
    }

}
