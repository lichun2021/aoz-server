package com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.GroupPurchasingActivityManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
@CacheAnnotation(prefix = "group_purchasing_act_")
public class GroupPurchasingAct extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "group_purchasing_act";
    
    private long actId;
    private long startTime;
    private long endTime;
    private long purchasingTime;
    private boolean lotterySettle;
    private transient Object[] oldColumnValue;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        actId = rs.getLong("act_id");
        startTime = rs.getLong("start_time");
        endTime = rs.getLong("end_time");
        purchasingTime = rs.getLong("purchasing_time");
        lotterySettle = rs.getBoolean("lottery_settle");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "act_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "act_id", "start_time", "end_time", "purchasing_time", "lottery_settle" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { actId, startTime, endTime, purchasingTime, lotterySettle };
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
        return new String[] { "act_id" };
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
        return new long[] { actId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.actId = id;
    }

    @Override
    public long getEntryObjectId() {
        return actId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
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

    public long getPurchasingTime() {
        return purchasingTime;
    }

    public void setPurchasingTime(long purchasingTime) {
        this.purchasingTime = purchasingTime;
    }
    
    public boolean isActValid() {
        return this.startTime <= Time.nowLong() && Time.nowLong() <= this.endTime;
    }
    
    public boolean isInFixPrice() {
        return this.startTime <= Time.nowLong() && Time.nowLong() < this.purchasingTime;
    }
    
    public boolean isInPurchasing() {
        return this.purchasingTime <= Time.nowLong() && Time.nowLong() <= this.endTime;
    }
    
    public GroupPurchasingActivityConf getActConf() {
        return GroupPurchasingActivityManager.instance.getActById(this.actId);
    }

    public boolean isLotterySettle() {
        return lotterySettle;
    }

    public void setLotterySettle(boolean lotterySettle) {
        this.lotterySettle = lotterySettle;
    }
    
}
