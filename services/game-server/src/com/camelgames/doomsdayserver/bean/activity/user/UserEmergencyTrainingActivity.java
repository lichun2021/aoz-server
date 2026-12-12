package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

@CacheAnnotation(prefix = "u_e_t_a")
public class UserEmergencyTrainingActivity extends UserActivityBasic {

    public static final String EntryTableName = "user_et_activity";
    private static final long serialVersionUID = -261151688058490853L;

    // 当前已通关的最大章节
    private int currentStage;
    // 章节通关奖励
    private List<Integer> stageRewardList = Lists.newArrayList();
    // 章节通关奖励补发时间
    private long stageRewardTime;
    // 使用道具随机的效果值
    private List<Integer> itemEffects = Lists.newArrayList();
    // 随机事件已保底的章节
    private Set<Integer> stageMiniSet = Sets.newHashSet();
    private int actionPower;
    private int startRecoveryTime;
    private int preference = -1;
    // 用于红点
    private int challengeCount;

    public UserEmergencyTrainingActivity() {
        super();
    }

    public UserEmergencyTrainingActivity(long userId, long activityId) {
        super();
        this.userId = userId;
        this.activityId = activityId;
        this.preference = -1;
        this.enterTime = Time.nowLong();
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] {
                "curr_stage", "stage_rewards", "item_effect", "random_event_stage_mini", "stage_reward_time", "action_power", "start_recovery_time", "preference", "challenge_count"
        };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[]{
                currentStage, GameUtility.convertListToString(stageRewardList), GameUtility.convertListToString(itemEffects),
                GameUtility.convertListToString(stageMiniSet), stageRewardTime, actionPower, startRecoveryTime, preference,
                challengeCount
        };
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.currentStage = rs.getInt("curr_stage");
        this.stageRewardList = GameUtility.convertStringToList(rs.getString("stage_rewards"), Integer.TYPE);
        this.itemEffects = GameUtility.convertStringToList(rs.getString("item_effect"), Integer.TYPE);
        this.stageMiniSet = GameUtility.convertStringToSet(rs.getString("random_event_stage_mini"), Integer.TYPE);
        this.stageRewardTime = rs.getLong("stage_reward_time");
        this.actionPower = rs.getInt("action_power");
        this.startRecoveryTime = rs.getInt("start_recovery_time");
        this.preference = rs.getInt("preference");
        this.challengeCount = rs.getInt("challenge_count");
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "action_power" };
    }

    public int getCurrentStage() {
        return currentStage;
    }

    public void setCurrentStage(int currentStage) {
        this.currentStage = currentStage;
    }

    public List<Integer> getStageRewardList() {
        return stageRewardList;
    }

    public void setStageRewardList(List<Integer> stageRewardList) {
        this.stageRewardList = stageRewardList;
    }

    public List<Integer> getItemEffects() {
        return itemEffects;
    }

    public void setItemEffects(List<Integer> itemEffects) {
        this.itemEffects = itemEffects;
    }

    public void setItemEffects(int type, List<Integer> itemEffects) {
        this.itemEffects.add(type);
        this.itemEffects.addAll(itemEffects);
    }

    public Set<Integer> getStageMiniSet() {
        return stageMiniSet;
    }

    public void addStageMini(int stageId) {
        this.stageMiniSet.add(stageId);
    }

    public long getStageRewardTime() {
        return stageRewardTime;
    }

    public void setStageRewardTime(long stageRewardTime) {
        this.stageRewardTime = stageRewardTime;
    }

    public int getActionPower() {
        return actionPower;
    }

    public void setActionPower(int actionPower) {
        this.actionPower = actionPower;
    }

    public int getStartRecoveryTime() {
        return startRecoveryTime;
    }

    public void setStartRecoveryTime(int startRecoveryTime) {
        this.startRecoveryTime = startRecoveryTime;
    }

    public int getPreference() {
        return preference;
    }

    public void setPreference(int preference) {
        this.preference = preference;
    }

    public int getChallengeCount() {
        return challengeCount;
    }

    public void setChallengeCount(int challengeCount) {
        this.challengeCount = challengeCount;
    }
}
