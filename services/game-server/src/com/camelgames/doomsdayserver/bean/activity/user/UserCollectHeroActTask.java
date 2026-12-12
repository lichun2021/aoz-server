package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

@CacheAnnotation(prefix = "u_c_hero_a_task")
public class UserCollectHeroActTask extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5780163671560660643L;
    public static final String EntryTableName = "user_collect_hero_act_task";

    private long id;
    private long userId;
    private long activityId;
    private int taskId;
    // 任务进度(按时间顺序的副官GID)
    private List<Integer> gidList = Lists.newArrayList();
    // 奖励状态
    private Set<Integer> reward = Sets.newHashSet();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.taskId = rs.getInt("task_id");
        this.gidList = GameUtility.convertStringToList(rs.getString("progress"), Integer.TYPE);
        this.reward = GameUtility.convertStringToSet(rs.getString("reward"), Integer.TYPE);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "task_id", "progress", "reward" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{
                this.id, this.userId, this.activityId, this.taskId,
                GameUtility.convertListToString(this.gidList),
                GameUtility.convertListToString(this.reward)
        };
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
        return new String[]{"user_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{userId};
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
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public List<Integer> getGidList() {
        return gidList;
    }

    public boolean haveHero(int heroGid) {
        return gidList.contains(heroGid);
    }

    public Set<Integer> getReward() {
        return reward;
    }
}
