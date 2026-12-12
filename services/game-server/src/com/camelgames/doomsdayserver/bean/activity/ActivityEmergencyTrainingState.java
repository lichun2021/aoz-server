package com.camelgames.doomsdayserver.bean.activity;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "act_e_t_state")
public class ActivityEmergencyTrainingState extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6701217063140076303L;
    public static final String EntryTableName = "activity_et_state";

    private long activityId;
    private long startTime;
    private long endTime;
    private List<Integer> mapIdList = Lists.newArrayList();
    private long mailStageRewardTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.activityId = rs.getLong("activity_id");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.mapIdList = GameUtility.convertStringToList(rs.getString("stage_map_id"), Integer.class);
        this.mailStageRewardTime = rs.getLong("mail_stage_reward");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "activity_id", "start_time", "end_time", "stage_map_id", "mail_stage_reward" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { activityId, startTime, endTime, GameUtility.convertListToString(mapIdList), mailStageRewardTime };
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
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

    public Integer getMapId(int stageId) {
        return mapIdList.get(stageId - 1);
    }

    public List<Integer> getMapIdList() {
        return mapIdList;
    }

    public void setMapIdList(List<Integer> mapIdList) {
        this.mapIdList = mapIdList;
    }

    public long getMailStageRewardTime() {
        return mailStageRewardTime;
    }

    public void setMailStageRewardTime(long mailStageRewardTime) {
        this.mailStageRewardTime = mailStageRewardTime;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[]{this.activityId};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.activityId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.activityId;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "activity_id";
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
        return new String[]{"activity_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[0];
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
}
