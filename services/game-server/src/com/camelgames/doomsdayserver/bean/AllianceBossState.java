package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.GameEnums.AllianceBossStateType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "a_boss_s")
public class AllianceBossState extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -3576213983839922382L;
    public static final transient String EntryTableName = "alliance_boss_state";

    private long id;
    private long allianceId;
    private long globalStateId;// 第几届boss战,activityState
    private long startTime;
    private long endTime;
    private int wave;// 下一次要放出怪物的波数
    // 1:活动生效,2:活动已经结束
    private int state;// 状态标识是否处理了活动结束事件
    // 是否发奖,标识本联盟的成员是否完成发奖
    private boolean isSendReward;

    // 联盟积分-用于排行榜
    private int score;
    transient private Object[] oldColumnValue;
    private long bossNodeId;
    private long nextWaveTime;
    private int currentWave;
    private boolean passAll; //是否击败了所有波的怪物

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.globalStateId = rs.getLong("global_state_id");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.wave = rs.getInt("wave");
        this.state = rs.getInt("state");
        this.isSendReward = rs.getBoolean("is_send_reward");
        this.score = rs.getInt("score");
        this.bossNodeId = rs.getLong("boss_node_id");
        this.nextWaveTime = rs.getLong("next_wave_time");
        this.currentWave = rs.getInt("current_wave");
        this.passAll = rs.getBoolean("pass_all");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "global_state_id", "start_time", "end_time", "wave", "state", "is_send_reward", "score", "boss_node_id",
                "next_wave_time", "current_wave", "pass_all" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, allianceId, globalStateId, startTime, endTime, wave, state, isSendReward, score, bossNodeId, nextWaveTime, currentWave,
                passAll };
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
        return new String[] { "score" };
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

    public long getAllianceId() {
        return allianceId;
    }

    public int getWave() {
        return wave;
    }

    public boolean isValid() {
        return state == AllianceBossStateType.open.id();
    }

    public boolean isClosed() {
        return state == AllianceBossStateType.complete.id();
    }

    // 可以浏览但是不能战斗
    public boolean canView() {
        return state == AllianceBossStateType.open.id() || state == AllianceBossStateType.can_not_fight.id();
    }

    public void markComplete() {
        state = AllianceBossStateType.complete.id();
        this.endTime = Time.nowLong();
    }

    public void markCannotFight() {
        this.state = AllianceBossStateType.can_not_fight.id();
    }

    public long getGlobalStateId() {
        return globalStateId;
    }

    public void setGlobalStateId(long globalStateId) {
        this.globalStateId = globalStateId;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public long getFinishTime() {
        return this.state == AllianceBossStateType.complete.id() ? this.endTime : Long.MAX_VALUE;
    }

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public boolean isSendReward() {
        return isSendReward;
    }

    public void setSendReward(boolean isSendReward) {
        this.isSendReward = isSendReward;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public long getId() {
        return id;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setWave(int wave) {
        this.wave = wave;
    }

    public void setBossNodeId(long nodeId) {
        bossNodeId = nodeId;

    }

    public void setNextBossGenerateTime(long nextWaveGenerateTime) {
        this.nextWaveTime = nextWaveGenerateTime;

    }

    public void addScore(int killScore) {
        this.score = this.score + killScore;

    }

    public long getNextWaveTime() {
        return nextWaveTime;
    }

    public long getBossQuarterNodeId() {
        return bossNodeId;
    }

    public int getCurrentWave() {
        return currentWave;
    }

    public void setCurrentWave(int currentWave) {
        this.currentWave = currentWave;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public boolean isPassAll() {
        return passAll;
    }

    public void setPassAll(boolean passAll) {
        this.passAll = passAll;
    }

}
