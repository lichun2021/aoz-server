package com.camelgames.doomsdayserver.bean.newminigame;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "user_new_mini_game")
public class UserNewMiniGame extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -67900857770900200L;
    public static final String EntryTableName = "user_new_mini_game";
    protected long userId;
    protected List<Integer> finishedTask = Lists.newArrayList();
    protected List<Integer> passedTask = Lists.newArrayList();
    protected List<Integer> rewardedTask = Lists.newArrayList();
    // 如果条件满足, 则可以展示以下tips id的提醒, 发给客户端以后移除相应id
    protected List<Integer> tips = Lists.newArrayList();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.finishedTask = GameUtility.convertStringToList(rs.getString("finished_task"), Integer.class);
        this.passedTask = GameUtility.convertStringToList(rs.getString("passed_task"), Integer.class);
        this.rewardedTask = GameUtility.convertStringToList(rs.getString("rewarded_task"), Integer.class);
        this.tips = GameUtility.convertStringToList(rs.getString("tips"), Integer.class);
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "finished_task", "passed_task", "rewarded_task", "tips" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, GameUtility.convertListToString(this.finishedTask), GameUtility.convertListToString(this.passedTask), GameUtility.convertListToString(this.rewardedTask),
                GameUtility.convertListToString(this.tips)
        };
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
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
    public String getEntryTableName() {
        return "user_new_mini_game";
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public List<Integer> getFinishedTask() {
        return finishedTask;
    }

    public List<Integer> getRewardedTask() {
        return rewardedTask;
    }

    public void setFinishedTask(List<Integer> finishedTask) {
        this.finishedTask = finishedTask;
    }

    public void setRewardedTask(List<Integer> rewardedTask) {
        this.rewardedTask = rewardedTask;
    }

    public List<Integer> getPassedTask() {
        return passedTask;
    }

    public void setPassedTask(List<Integer> passedTask) {
        this.passedTask = passedTask;
    }

    public List<Integer> getTips() {
        return tips;
    }

    public void setTips(List<Integer> tips) {
        this.tips = tips;
    }

    public void finishLevel(int levelId) {
        if (!finishedTask.contains(levelId)) {
            finishedTask.add(levelId);
        }
    }

    public void passLevel(int levelId) {
        if (!passedTask.contains(levelId)) {
            passedTask.add(levelId);
        }
    }

    public void rewardLevel(int levelId) {
        if (!rewardedTask.contains(levelId)) {
            rewardedTask.add(levelId);
        }
    }

    public void addTip(int levelId) {
        if (!tips.contains(levelId)) {
            tips.add(levelId);
        }
    }
}
