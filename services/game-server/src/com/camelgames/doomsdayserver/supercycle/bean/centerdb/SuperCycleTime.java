package com.camelgames.doomsdayserver.supercycle.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "super_cycle_time_")
public class SuperCycleTime extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_cycle_time";

    private int serverId;
    private long nextTime; // 第一次时空战的时间
    private long adjustRewardTime; // 大循环周期调整奖励, >0表示已经发送过了, =0表示未发送

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        serverId = rs.getInt("server_id");
        nextTime = rs.getLong("next_time");
        adjustRewardTime = rs.getLong("adjust_reward_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "server_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "server_id", "next_time", "adjust_reward_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { serverId, nextTime, adjustRewardTime };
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
        return new String[] { "server_id" };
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
        return new long[] { this.serverId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.serverId = (int) id;
    }

    @Override
    public long getEntryObjectId() {
        return this.serverId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getServerId() {
        return serverId;
    }

    public long getNextTime() {
        return nextTime;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setNextTime(long nextTime) {
        this.nextTime = nextTime;
    }

    public long getAdjustRewardTime() {
        return adjustRewardTime;
    }

    public void setAdjustRewardTime(long adjustRewardTime) {
        this.adjustRewardTime = adjustRewardTime;
    }

    public boolean isGSSpaceWar() {
        return Math.abs((this.nextTime - SuperCycleService.getSuperCycleInitTime()) / Time.Week % 2) == 0;
    }

}
