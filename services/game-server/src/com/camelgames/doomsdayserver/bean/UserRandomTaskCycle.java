package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.RandomTaskStatus;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
@CacheAnnotation(prefix = "u_random_task_c")
public class UserRandomTaskCycle extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1840222989067559922L;
    public static final String EntryTableName = "user_random_task_cycle";
    long userId;
    int startTime;
    Map<Integer, Integer> lastTask = new HashMap<Integer, Integer>();
    int rewardId;
    RandomTaskStatus status;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.startTime = rs.getInt("start_time");
        this.status = IdEnum.get(RandomTaskStatus.class, rs.getInt("status"));
        this.lastTask = GameUtility.convertListStringToMap(rs.getString("last_task"));
        this.rewardId = rs.getInt("reward_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "start_time", "reward_id", "last_task", "status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, startTime, rewardId, GameUtility.convertIntMapToStr(lastTask), status.id() };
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
        return new String[] { "user_id" };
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
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;

    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public Map<Integer, Integer> getLastTask() {
        if (lastTask == null) {
            lastTask = new HashMap<Integer, Integer>();
        }
        return lastTask;
    }

    public void setLastTask(Map<Integer, Integer> lastTask) {
        this.lastTask = lastTask;
    }

    public RandomTaskStatus getStatus() {
        return status;
    }

    public void setStatus(RandomTaskStatus status) {
        this.status = status;
    }

    public void margeLastTask(List<Integer> taskIds) {
        Map<Integer, Integer> tMap = new HashMap<Integer, Integer>();
        for (Entry<Integer, Integer> entry : this.lastTask.entrySet()) {
            if (taskIds.contains(entry.getKey())) {
                tMap.put(entry.getKey(), entry.getValue() + 1);
            }
        }
        for (Integer taskId : taskIds) {
            if (!tMap.containsKey(taskId)) {
                tMap.put(taskId, 1);
            }
        }
    }

    public int getRewardId() {
        return rewardId;
    }

    public void setRewardId(int rewardId) {
        this.rewardId = rewardId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public boolean isTimeValid() {
        return Time.nowInt() >= this.startTime && Time.nowInt() < this.startTime + GlobalConf.instance.getRandomTaskInterval();

    }
    
    public boolean isWait() {
        return this.status == RandomTaskStatus.wait;
    }
}
