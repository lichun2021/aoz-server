package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBossGlobalState;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "a_b_gs")
public class AllianceBossGlobalState extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -9156654073746217950L;
    public static final transient String EntryTableName = "alliance_boss_global_state";

    // 第几届AllianceBoss
    private long id;
    private long startTime;
    // 发奖时间为endTime+6*3600*1000L
    private long endTime;
    private long rewardTime;
    // 是否发送排名奖励
    private boolean sendReward;
    private boolean hasSendUnOpenMail;

    @Deprecated
    private long finalWaveAlliance; //本期第一个完成最后一关的联盟ID， 历史需求产物，已经被废弃

    @Deprecated
    private long finalWaveTime; //本期第一个完成最后一关联盟的过关时间

    @Deprecated //老的需求的字段
    private int finalWaveWeekCount = -1; //本期之前完成最后一关的期数

    private int increaseRate = -1; //加成的百分比

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.rewardTime = rs.getLong("reward_time");
        this.sendReward = rs.getBoolean("send_reward");
        this.hasSendUnOpenMail = rs.getBoolean("has_send_unopen_mail");
        this.finalWaveAlliance = rs.getLong("final_wave_alliance");
        this.finalWaveTime = rs.getLong("final_wave_time");
        this.finalWaveWeekCount = rs.getInt("final_wave_week_count");
        this.increaseRate = rs.getInt("increase_rate");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "start_time", "end_time", "reward_time", "send_reward", "has_send_unopen_mail", "final_wave_alliance", "final_wave_time",
                "final_wave_week_count", "increase_rate" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, startTime, endTime, rewardTime, sendReward, hasSendUnOpenMail, finalWaveAlliance, finalWaveTime, finalWaveWeekCount,
                increaseRate };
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
    public String getEntryTableName() {
        return EntryTableName;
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

    public long getId() {
        return id;
    }

    public long getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(long rewardTime) {
        this.rewardTime = rewardTime;
    }

    public boolean hasGotRewards() {
        return sendReward;
    }

    public void markGotReward() {
        sendReward = true;

    }

    public boolean isFigthTime() {
        long now = Time.nowLong();
        return startTime <= now && now <= endTime;
    }

    public boolean isViewTime() {
        long now = Time.nowLong();
        return startTime <= now && now <= rewardTime;
    }

    public boolean isSendReward() {
        return sendReward;
    }

    public void setSendReward(boolean sendReward) {
        this.sendReward = sendReward;
    }

    public boolean isHasSendUnOpenMail() {
        return hasSendUnOpenMail;
    }

    public void setHasSendUnOpenMail(boolean hasSendUnOpenMail) {
        this.hasSendUnOpenMail = hasSendUnOpenMail;
    }

    public ViewAllianceBossGlobalState toView() {
        ViewAllianceBossGlobalState viewGlobalState = new ViewAllianceBossGlobalState();
        viewGlobalState.setId(id);
        viewGlobalState.setStartTime(startTime);
        viewGlobalState.setEndTime(endTime);
        viewGlobalState.setHasSendReward(sendReward);
        viewGlobalState.setRewardTime(rewardTime);
        viewGlobalState.setHasSendUnopenMail(this.hasSendUnOpenMail);
        return viewGlobalState;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getFinalWaveAlliance() {
        return finalWaveAlliance;
    }

    public void setFinalWaveAlliance(long finalWaveAlliance) {
        this.finalWaveAlliance = finalWaveAlliance;
    }

    public long getFinalWaveTime() {
        return finalWaveTime;
    }

    public void setFinalWaveTime(long finalWaveTime) {
        this.finalWaveTime = finalWaveTime;
    }

    public int getFinalWaveWeekCount() {
        return finalWaveWeekCount;
    }

    public void setFinalWaveWeekCount(int finalWaveWeekCount) {
        this.finalWaveWeekCount = finalWaveWeekCount;
    }

    public int getIncreaseRate() {
        return increaseRate;
    }

    public void setIncreaseRate(int increaseRate) {
        this.increaseRate = increaseRate;
    }

}
