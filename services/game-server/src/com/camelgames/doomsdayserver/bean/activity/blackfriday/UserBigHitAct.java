package com.camelgames.doomsdayserver.bean.activity.blackfriday;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "user_big_hit_act")
public class UserBigHitAct extends EntryObject implements SqlObject {

    public static final transient String EntryTableName = "user_big_hit_act";
    private static final long serialVersionUID = -5290247009954695695L;
    private long id;

    private long userId;
    private long actId;
    /**
     * 任务状态List<任务ID, 任务状态,任务进度>
     */
    private List<Integer> tasks = Lists.newArrayList();
    /**
     * 暴击次数
     */
    private int hitNum;

    /**
     * 购买状态
     */
    private int buyStatus;

    /**
     * 暴击获得黄金总数
     */
    private int hitMojo;

    /**
     * 领取黄金奖励的状态:0=可以领,1=领完了
     */
    private int takeRewardStatus;

    /**
     * 活动期间最后登录的一年中的唯一的天
     */
    private int lastLoginDay;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.actId = rs.getLong("act_id");
        this.hitNum = rs.getInt("hit_num");
        this.tasks = GameUtility.convertStringToList(rs.getString("tasks"), Integer.class);
        this.hitNum = rs.getInt("hit_num");
        this.buyStatus = rs.getInt("buy_status");
        this.hitMojo = rs.getInt("hit_mojo");
        this.takeRewardStatus = rs.getInt("take_reward_status");
        this.lastLoginDay = rs.getInt("last_login_day");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "act_id", "tasks", "hit_num", "hit_mojo", "buy_status", "take_reward_status", "last_login_day"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{id, userId, actId, GameUtility.convertListToString(tasks), hitNum, this.hitMojo, this.buyStatus, this.takeRewardStatus,
                this.lastLoginDay};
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
        return new String[]{"user_id"};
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
        return new long[]{this.userId};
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

    public List<Integer> getTasks() {
        return tasks;
    }

    public void setTasks(List<Integer> tasks) {
        this.tasks = tasks;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getHitNum() {
        return hitNum;
    }

    public void setHitNum(int hitNum) {
        this.hitNum = hitNum;
    }

    public int getBuyStatus() {
        return buyStatus;
    }

    public void setBuyStatus(int buyStatus) {
        this.buyStatus = buyStatus;
    }

    public int getHitMojo() {
        return hitMojo;
    }

    public void setHitMojo(int hitMojo) {
        this.hitMojo = hitMojo;
    }

    public int getTakeRewardStatus() {
        return takeRewardStatus;
    }

    public void setTakeRewardStatus(int takeRewardStatus) {
        this.takeRewardStatus = takeRewardStatus;
    }

    public int getLastLoginDay() {
        return lastLoginDay;
    }

    public void setLastLoginDay(int lastLoginDay) {
        this.lastLoginDay = lastLoginDay;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
