package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "alliance_daily_big_boss_alli_")
public class AllianceDailyBigBossAlli extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "alliance_daily_big_boss_alli";
    transient private Object[] oldColumnValue;

    private long id;
    private long allianceId;
    private long startTime;
    private long endTime;
    private List<Long> looks = Lists.newArrayList();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.looks = GameUtility.convertStringToList(rs.getString("looks"), Long.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "alliance_id", "start_time", "end_time", "looks"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.allianceId, this.startTime, this.endTime, GameUtility.convertListToString(this.looks)};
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
        return new String[]{"alliance_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{this.allianceId};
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

    public long getStartTime() {
        return startTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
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

    public boolean isFight() {
        return this.startTime <= Time.nowLong() && Time.nowLong() <= this.endTime;
    }

    public boolean isWait() {
        return Time.nowLong() <= this.startTime;
    }

    public boolean isFinish() {
        return this.endTime <= Time.nowLong();
    }

    public List<Long> getLooks() {
        return looks;
    }

    public void setLooks(List<Long> looks) {
        this.looks = looks;
    }

}
