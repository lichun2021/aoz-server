package com.camelgames.doomsdayserver.bean.activity.alliance;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "alliance_r_a")
public class AllianceRechargeActivity extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = 2210943320439175350L;

    public final transient String EntryTableName = "alliance_recharge_activity";

    private transient Object[] oldColumnValue;

    private long id;
    private long allianceId;
    private long activityId;
    private int rechargeCount;
    private int createTime;
    private List<Long> rechargeLogs = Lists.newArrayList();//充值记录， 格式是 userId
    private List<Integer> rewardLogs = Lists.newArrayList();//发奖记录 taskId
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.activityId = rs.getLong("activity_id");
        this.rechargeCount = rs.getInt("recharge_count");
        this.createTime = rs.getInt("create_time");
        this.rechargeLogs = GameUtility.splitAsLongList(rs.getString("recharge_logs"), ",");
        this.rewardLogs = GameUtility.splitAsIntegerList(rs.getString("reward_logs"), ",");
    }

    public void addRechargeLogs(long userId) {
        if(isRecharge(userId)){
            return;
        }
        this.rechargeLogs.add(userId);
    }

    public boolean isRecharge(long userId) {
        if (rechargeLogs.contains(userId)) {
            return true;
        }
        return false;
    }
    
    public void addReward(int taskId) {
        if(isReward(taskId)){
            return;
        }
        this.rewardLogs.add(taskId);
    }
    
    public boolean isReward(int taskId) {
        if (rewardLogs.contains(taskId)) {
            return true;
        }
        return false;
    }
    
    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "activity_id", "recharge_count", "create_time", "recharge_logs", "reward_logs"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.activityId, this.rechargeCount, this.createTime, StringUtils.join(rechargeLogs, ","), StringUtils.join(rewardLogs, ",")};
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
        return new String[] { "alliance_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    public void addRechargeCount(long addNum) {
        this.rechargeCount += addNum;
    }
    
    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.allianceId };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    public long getId() {
        return id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    
    public void setId(long id) {
        this.id = id;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getRechargeCount() {
        return rechargeCount;
    }

    public void setRechargeCount(int rechargeCount) {
        this.rechargeCount = rechargeCount;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

    public List<Long> getRechargeLogs() {
        return rechargeLogs;
    }

    public void setRechargeLogs(List<Long> rechargeLogs) {
        this.rechargeLogs = rechargeLogs;
    }

    public List<Integer> getRewardLogs() {
        return rewardLogs;
    }

    public void setRewardLogs(List<Integer> rewardLogs) {
        this.rewardLogs = rewardLogs;
    }

}
