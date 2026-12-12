package com.camelgames.doomsdayserver.bean.activity.artifactboss;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.service.ArtifactBossService;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "artifact_boss_act_")
public class ArtifactBossAct extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 2274774198075228915L;

    public static final String EntryTableName = "artifact_boss_act";

    private long id;
    private long activityId;
    private long bossWeek;
    //difficulty, 难度，含义是当前最高的普通npc的等级，系统根据这个参数去生成对应的 artifact boss的难度
    private int diff;
    private List<Integer> gids = Lists.newArrayList();
    private long startTime;
    private long endTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.bossWeek = rs.getLong("boss_week");
        this.diff = rs.getInt("diff");
        this.gids = GameUtility.convertStringToList(rs.getString("gids"), Integer.class);
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "boss_week", "diff", "gids", "start_time", "end_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.activityId, this.bossWeek, this.diff, GameUtility.convertListToString(this.gids), startTime, endTime };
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
        return new String[] { "activity_id" };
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
        return new long[] { this.activityId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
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

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public long getBossWeek() {
        return bossWeek;
    }

    public void setBossWeek(long bossWeek) {
        this.bossWeek = bossWeek;
    }

    public List<Integer> getGids() {
        return gids;
    }

    public void setGids(List<Integer> gids) {
        this.gids = gids;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getDiff() {
        return diff;
    }

    public void setDiff(int diff) {
        this.diff = diff;
    }

    public int getTodayGid() {
        long now = Time.nowLong();
        long bossWeek = ArtifactBossService.instance.getCurBossWeek();
        for (int idx = 0; idx < this.gids.size(); idx++) {
            long s = bossWeek + idx * Time.Day;
            long e = bossWeek + (idx + 1) * Time.Day;
            if (s <= now && now <= e) {
                return this.gids.get(idx);
            }
        }
        return -1;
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

    public boolean isValid() {
        long t = System.currentTimeMillis();
        return t >= startTime && t < endTime;
    }

}
