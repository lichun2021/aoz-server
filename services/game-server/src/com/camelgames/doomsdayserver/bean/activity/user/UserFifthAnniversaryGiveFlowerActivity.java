package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;

@CacheAnnotation(prefix = "u_f_a_g_f_a")
public class UserFifthAnniversaryGiveFlowerActivity extends UserActivityBasic {

    private static final long serialVersionUID = -4536064169477131427L;
    public static final String EntryTableName = "user_fifth_anniversary_give_flower_activity";

    private int taskLevel;
    private int taskNum;
    private Set<Integer> rewardLevel = Sets.newHashSet();
    private Set<Integer> charmRewardLevel = Sets.newHashSet();
    private Set<Integer> finishNewTips = Sets.newHashSet();
    private Set<Integer> finishCharmNewTips = Sets.newHashSet();

    private Map<Integer, Integer> payCount = Maps.newHashMap();
    private boolean finish = false;

    private boolean enter = false;
    private boolean guide = false;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.taskLevel = rs.getInt("task_level");
        this.taskNum = rs.getInt("task_num");
        this.rewardLevel = GameUtility.convertStringToSet(rs.getString("reward_level"), Integer.class);
        this.charmRewardLevel = GameUtility.convertStringToSet(rs.getString("charm_reward_level"), Integer.class);
        this.finishNewTips = GameUtility.convertStringToSet(rs.getString("finish_new_tips"), Integer.class);
        this.finishCharmNewTips = GameUtility.convertStringToSet(rs.getString("finish_charm_new_tips"), Integer.class);
        this.payCount = GameUtility.convertListStringToMap(rs.getString("pay_count"));
        this.finish = rs.getBoolean("finish");
        this.enter = rs.getBoolean("enter");
        this.guide = rs.getBoolean("guide");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "task_level", "task_num", "reward_level", "charm_reward_level", "finish_new_tips", "finish_charm_new_tips", "pay_count", "finish", "enter", "guide" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.taskLevel, this.taskNum, GameUtility.convertListToString(rewardLevel), GameUtility.convertListToString(charmRewardLevel),
                GameUtility.convertListToString(finishNewTips), GameUtility.convertListToString(finishCharmNewTips), GameUtility.convertIntMapToStr(this.payCount), this.finish, this.enter, this.guide };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getTaskLevel() {
        return taskLevel;
    }

    public void setTaskLevel(int taskLevel) {
        this.taskLevel = taskLevel;
    }

    public int getTaskNum() {
        return taskNum;
    }

    public void setTaskNum(int taskNum) {
        this.taskNum = taskNum;
    }

    public boolean isTaskRewarded(int level) {
        return rewardLevel.contains(level);
    }

    public boolean isCharmRewarded(int level) {
        return charmRewardLevel.contains(level);
    }

    public void rewardLevel(int level) {
        rewardLevel.add(level);
        finishNewTips.add(level);
    }

    public void charmRewardLevel(int level) {
        charmRewardLevel.add(level);
        finishCharmNewTips.add(level);
    }

    public int payCount(int gid) {
        return payCount.getOrDefault(gid, 0);
    }

    public void addPayCount(int gid) {
        payCount.put(gid, payCount.getOrDefault(gid, 0) + 1);
    }

    public void refundCount(int gid) {
        if (payCount.containsKey(gid)) {
            payCount.put(gid, payCount.get(gid) - 1);
        }
    }

    public void reset() {
        this.taskLevel = 0;
        this.taskNum = 0;
        this.rewardLevel = Sets.newHashSet();
        this.payCount = Maps.newHashMap();
    }

    public boolean isFinish() {
        return finish;
    }

    public void setFinish(boolean finish) {
        this.finish = finish;
    }

    public boolean isEnter() {
        return enter;
    }

    public void setEnter(boolean enter) {
        this.enter = enter;
    }

    public boolean isGuide() {
        return guide;
    }

    public void setGuide(boolean guide) {
        this.guide = guide;
    }

    public Set<Integer> getFinishNewTips() {
        return finishNewTips;
    }

    public Set<Integer> getFinishCharmNewTips() {
        return finishCharmNewTips;
    }
}
