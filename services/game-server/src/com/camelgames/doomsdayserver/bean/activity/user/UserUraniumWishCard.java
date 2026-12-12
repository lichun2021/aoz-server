package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.UraniumWishCardActivityConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@CacheAnnotation(prefix = "u_u_w_c")
public class UserUraniumWishCard extends UserActivityBasic {

    private static final long serialVersionUID = 3859119121565095328L;

    public static final String EntryTableName = "user_uranium_wish_card";

    // 购买许愿卡
    private long paidTime;
    // 结束时间
    private long endTime;
    // 每日许愿次数
    // private int dailyCount;
    // 已使用的每日许愿次数
    // private int dailyCountUsed;
    // 每日重置时间
    // private long dailyResetTime;
    // 免费次数
    private int freeCount;
    // 每日领奖次数
    private Map<Integer, Integer> dailyTimes = Maps.newHashMap();
    // 额外许愿次数
    private int extraCount;
    // 已使用的额外许愿次数
    private int extraCountUsed;
    // 获得的铀矿总数量 (用于退单\打点)
    private int itemCount;
    // 任务进度
    private Map<Integer, Integer> taskProgress = Maps.newHashMap();
    // 提醒
    private List<Integer> tips = Lists.newArrayList();
    // 补发标记
    private boolean mail;
    // 补发的数量(退单用)
    private int mailCount;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.paidTime = rs.getLong("paid_time");
        this.endTime = rs.getLong("end_time");
        // this.dailyCount = rs.getInt("daily_count");
        // this.dailyCountUsed = rs.getInt("daily_count_used");
        // this.dailyResetTime = rs.getLong("daily_reset_time");
        this.dailyTimes = GameUtility.convertListStringToMap(rs.getString("daily_times"));
        this.extraCount = rs.getInt("extra_count");
        this.extraCountUsed = rs.getInt("extra_count_used");
        this.itemCount = rs.getInt("item_count");
        this.taskProgress = GameUtility.convertListStringToMap(rs.getString("task_progress"));
        this.tips = Lists.newArrayList();
        this.mail = rs.getBoolean("mail");
        this.mailCount = rs.getInt("mail_count");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] {
                "paid_time", "end_time", "daily_times", "extra_count", "extra_count_used", "item_count", "task_progress", "tips", "mail", "mail_count"
        };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] {
                paidTime, endTime, GameUtility.convertIntMapToStr(dailyTimes), extraCount, extraCountUsed, itemCount,
                GameUtility.convertIntMapToStr(taskProgress), GameUtility.convertListToString(tips), mail ? 1 : 0, mailCount
        };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public boolean isPaid() {
        return paidTime > 0l;
    }

    public int getCurrentDay() {
        return (int) (Time.getDaysToNow((int) (Time.startOfDay(this.paidTime) / Time.Second)) + 1);
    }

    public void setPaidTime(long paidTime) {
        this.paidTime = paidTime;
    }

    public long getEndTime() {
        return endTime;
    }

    // public void setEndTime(long endTime) {
    //     this.endTime = endTime;
    // }

    public void addFreeCount(int freeCount) {
        this.freeCount += freeCount;
    }

    public void addDailyTimes(int day, int add) {
        dailyTimes.put(day, dailyTimes.getOrDefault(day, 0) + add);
    }

    public int getDailyTimes(int day) {
        return dailyTimes.getOrDefault(day, 0);
    }

    public Map<Integer, Integer> getDailyTimes() {
        return dailyTimes;
    }

    public int getCount() {
        return extraCount;
    }

    public int getCountUsed() {
        int count = 0;
        for (Map.Entry<Integer, Integer> dailyTimes : getDailyTimes().entrySet()) {
            if (dailyTimes.getKey() > 0) {
                count += dailyTimes.getValue();
            }
        }
        return extraCountUsed + count;
    }

    public int getExtraCount() {
        return extraCount;
    }

    public void setExtraCount(int extraCount) {
        this.extraCount = extraCount;
    }

    public void addExtraCount(int addCount) {
        this.extraCount += addCount;
    }

    public int getExtraCountUsed() {
        return extraCountUsed;
    }

    public void setExtraCountUsed(int extraCountUsed) {
        this.extraCountUsed = extraCountUsed;
    }

    public void addExtraCountUsed(int addCount) {
        this.extraCountUsed += addCount;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public void addItemCount(int addCount) {
        this.itemCount += addCount;
    }

    public Integer getTaskProgress(int taskId) {
        return taskProgress.getOrDefault(taskId, 0);
    }

    public void setTaskProgress(int taskId, int addCount) {
        this.taskProgress.put(taskId, getTaskProgress(taskId) + addCount);
    }

    public List<Integer> getTips() {
        return tips;
    }

    public boolean isMail() {
        return mail;
    }

    public void setMail(boolean mail) {
        this.mail = mail;
    }

    public int getMailCount() {
        return mailCount;
    }

    public void setMailCount(int mailCount) {
        this.mailCount = mailCount;
    }
}
