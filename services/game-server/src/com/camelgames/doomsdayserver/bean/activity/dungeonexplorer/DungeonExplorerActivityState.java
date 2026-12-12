package com.camelgames.doomsdayserver.bean.activity.dungeonexplorer;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "dungeon_explorer_act_s")
public class DungeonExplorerActivityState extends EntryObject implements SqlObject {


    private static final transient String EntryTableName = "dungeon_explorer_activity_state";
    private static final long serialVersionUID = -6144658966870034088L;
    private long activityId;
    private int startTime;
    private int period;
    private Map<Object, Object> extendData = Maps.newHashMap();
    private boolean finished;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.activityId = rs.getLong("activity_id");
        this.startTime = rs.getInt("start_time");
        this.extendData = JsonUtils.fromStringToMap(rs.getString("data"));
        this.finished = rs.getInt("finished") == 1;
        this.period = rs.getInt("period");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "activity_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "activity_id", "start_time", "period", "data", "finished" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { activityId, startTime, period,  extendData == null ? "{}" : JsonUtils.toString(extendData), finished ? 1 : 0 };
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
        return new String[] { "activity_id" };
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
        return new long[] { this.activityId };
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
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getActivityId() {
        return this.activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getPeriod() {
        return period;
    }

    public void setPeriod(int period) {
        this.period = period;
    }

    public Map<Object, Object> getExtendData() {
        if (extendData == null) {
            extendData = new HashMap<Object, Object>();
        }
        return extendData;
    }

    public void setExtendData(Map<Object, Object> extendData) {
        this.extendData = extendData;
    }

    public boolean isFinished() {
        return finished;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public boolean isStarted() {
        return Time.nowInt() >= this.startTime;
    }

    public Object getExtendData(String key) {
        return this.extendData.get(key);
    }

    public void setExtendData(String key, Object obj) {
        this.extendData.put(key, obj);
    }

    public List<Integer> getCycleGroupTaskIds() {
        List<Integer> list = (List<Integer>) getExtendData().get("cycle_task");
        return list;
    }

    public void clearCycleGroupTaskIds() {
        List<Integer> list = (List<Integer>) getExtendData().get("cycle_task");
        if (list != null) {
            list.clear();
        }
    }
    public int getCycleGroupTaskIndex(int taskId) {
        int index = 0;
        List<Integer> list = getCycleGroupTaskIds();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == taskId) {
                index = i + 1;
                break;
            }
        }
        return index;
    }
    public void setCycleGroupTaskIds(List<Integer> ids) {
        getExtendData().put("cycle_task", ids);
    }

    public List<Integer> getCycleCurrentReward() {
        if (!getExtendData().containsKey("cycle_rwd")) {
            getExtendData().put("cycle_rwd", new ArrayList<Integer>());

        }
        return (List<Integer>) getExtendData().get("cycle_rwd");
    }

    public void addCycleGroupTaskRewardId(int value) {
        getCycleCurrentReward().add(value);
    }

    public boolean isCycleCurrentReward(int value) {
        return getCycleCurrentReward().contains(value);
    }
    public void clearCycleCurrentReward() {
        getCycleCurrentReward().clear();
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
