package com.camelgames.doomsdayserver.bean.activity.teamracing;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.user.UserActivityBasic;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;

/**
 * @Title: UserTeamRacingAct
 * @ClassName: com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingAct.java
 * @Description: 用户的参加活动数据情况
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-06-18
 */
@CacheAnnotation(prefix = "user_team_racing_act_", merge = true, transfer = true)
public class UserTeamRacingAct extends UserActivityBasic {


    public static final String EntryTableName = "user_team_racing_act";
    private static final long serialVersionUID = 8179412105245682070L;

    long teamId;
    int teamRank;
    int mvp;
    int refeshTimeInt;
    int dailyLowTrap;
    int dailyMojoTrap;
    int dailyHigTrap;
    int totalLowTrap;
    int totalMojoTrap;
    int totalHigTrap;
    int fightNum;
    long gameScore;
    long storeScore;
    List<Integer> lvlRwds = Lists.newArrayList();
    long maxScore; // 单场最高积分
    String gameKey = "";
    boolean finishTutorial = false;
    long hangUpTime;
    int hangUpCnt;
    int usedMotorLevel;//在匹配阶段的车辆等级
    int usedMotorColor;//在匹配阶段的车辆品质
    int isRecordUsedMotor;//标记记录状态
    int motorLevelWhenFight;//在战斗时的车辆等级
    int motorColorWhenFight;//在战斗时的车辆品质
    int needForbiddenTimes;//是否需要保护顺带记录次数
    int isSendUnTakeReward;//是否发放了未领取里程碑奖励
    List<Integer> alreadyGetConfIds = Lists.newArrayList();//已经获取过的confId
    int dailyTryTimes;//match期每天试玩次数


    long teamScore;//自己队伍的积分数据值
    List<Integer> teamScoreRwds = Lists.newArrayList();//队伍积分等级奖励


    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        activityId = rs.getLong("activity_id");
        this.enterTime = rs.getLong("enter_time");
        this.teamId = rs.getLong("team_id");
        this.teamRank = rs.getInt("team_rank");
        this.mvp = rs.getInt("mvp");
        this.refeshTimeInt = rs.getInt("refresh_time");
        this.dailyLowTrap = rs.getInt("daily_low_trap");
        this.dailyMojoTrap = rs.getInt("daily_mojo_trap");
        this.dailyHigTrap = rs.getInt("daily_hig_trap");
        this.totalLowTrap = rs.getInt("total_low_trap");
        this.totalMojoTrap = rs.getInt("total_mojo_trap");
        this.totalHigTrap = rs.getInt("total_hig_trap");
        this.fightNum = rs.getInt("fight_num");
        this.gameScore = rs.getLong("game_score");
        this.storeScore = rs.getLong("store_score");
        this.lvlRwds = GameUtility.convertStringToList(rs.getString("lvl_rwds"), Integer.class);
        this.maxScore = rs.getLong("max_score");
        this.gameKey = rs.getString("game_key");
        this.finishTutorial = rs.getBoolean("finish_tutorial");
        this.hangUpTime = rs.getLong("hang_up_time");
        this.hangUpCnt = rs.getInt("hang_up_cnt");
        this.usedMotorLevel = rs.getInt("used_motor_level");
        this.usedMotorColor = rs.getInt("used_motor_color");
        this.isRecordUsedMotor = rs.getInt("is_record_used_motor");
        this.motorColorWhenFight = rs.getInt("motor_color_when_fight");
        this.motorLevelWhenFight = rs.getInt("motor_level_when_fight");

        this.teamScoreRwds = GameUtility.convertStringToList(rs.getString("team_score_rwds"), Integer.class);
        this.needForbiddenTimes = rs.getInt("need_forbidden_times");
        this.alreadyGetConfIds = GameUtility.convertStringToList(rs.getString("already_get_conf_ids"), Integer.class);
        this.isSendUnTakeReward = rs.getInt("is_send_untake_reward");
        this.dailyTryTimes = rs.getInt("daily_try_times");

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "activity_id", "enter_time", "team_id", "team_rank", "mvp", "refresh_time", "daily_low_trap",
                "daily_mojo_trap",
                "daily_hig_trap",
                "total_low_trap",
                "total_mojo_trap", "total_hig_trap", "fight_num",
                "game_score", "store_score", "lvl_rwds", "max_score", "game_key", "finish_tutorial", "hang_up_time", "hang_up_cnt",
                "used_motor_level", "used_motor_color", "is_record_used_motor", "motor_color_when_fight", "motor_level_when_fight",
                "team_score_rwds", "need_forbidden_times", "already_get_conf_ids", "is_send_untake_reward", "daily_try_times"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{id, userId, activityId, enterTime, teamId, teamRank, mvp, refeshTimeInt, this.dailyLowTrap, this.dailyMojoTrap,
                this.dailyHigTrap,
                this.totalLowTrap,
                this.totalMojoTrap, this.totalHigTrap, this.fightNum,
                this.gameScore, this.storeScore, GameUtility.convertListToString(this.lvlRwds), this.maxScore, this.gameKey, this.finishTutorial,
                this.hangUpTime, this.hangUpCnt, usedMotorLevel, usedMotorColor, isRecordUsedMotor, motorColorWhenFight,
                motorLevelWhenFight, GameUtility.convertListToString(this.teamScoreRwds), needForbiddenTimes,
                GameUtility.convertListToString(this.alreadyGetConfIds), isSendUnTakeReward, dailyTryTimes};
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[0];
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[0];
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
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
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

    public int getDailyMojoTrap() {
        return dailyMojoTrap;
    }

    public int getTotalLowTrap() {
        return totalLowTrap;
    }

    public int getTotalMojoTrap() {
        return totalMojoTrap;
    }

    public int getTotalHigTrap() {
        return totalHigTrap;
    }

    public void setDailyMojoTrap(int dailyMojoTrap) {
        this.dailyMojoTrap = dailyMojoTrap;
    }

    public void setTotalLowTrap(int totalLowTrap) {
        this.totalLowTrap = totalLowTrap;
    }

    public void setTotalMojoTrap(int totalMojoTrap) {
        this.totalMojoTrap = totalMojoTrap;
    }

    public void setTotalHigTrap(int totalHigTrap) {
        this.totalHigTrap = totalHigTrap;
    }

    public int getFightNum() {
        return fightNum;
    }

    public void setFightNum(int fightNum) {
        this.fightNum = fightNum;
    }

    public long getGameScore() {
        return gameScore;
    }

    public void setGameScore(long gameScore) {
        this.gameScore = gameScore;
    }

    public long getStoreScore() {
        return storeScore;
    }

    public void setStoreScore(long storeScore) {
        this.storeScore = storeScore;
    }

    public List<Integer> getLvlRwds() {
        return lvlRwds;
    }

    public void setLvlRwds(List<Integer> lvlRwds) {
        this.lvlRwds = lvlRwds;
    }

    public long getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(long maxScore) {
        this.maxScore = maxScore;
    }

    public String getGameKey() {
        return gameKey;
    }

    public void setGameKey(String gameKey) {
        this.gameKey = gameKey;
    }

    public boolean hasRewardLvl(int lvl) {
        return this.lvlRwds.contains(lvl);
    }

    public void takeRewardLvl(int lvl) {
        this.lvlRwds.add(lvl);
    }

    public boolean hasTeamScoreReward(int score) {
        return this.teamScoreRwds.contains(score);
    }

    public void takeTeamScoreReward(int score) {
        this.teamScoreRwds.add(score);
    }

    public boolean useSameKey(String gameKey) {
        return this.gameKey.equalsIgnoreCase(gameKey);
    }

    public int getTeamRank() {
        return teamRank;
    }

    public void setTeamRank(int teamRank) {
        this.teamRank = teamRank;
    }

    public boolean isFinishTutorial() {
        return finishTutorial;
    }

    public void setFinishTutorial(boolean finishTutorial) {
        this.finishTutorial = finishTutorial;
    }

    public int getDailyLowTrap() {
        return dailyLowTrap;
    }

    public void setDailyLowTrap(int dailyLowTrap) {
        this.dailyLowTrap = dailyLowTrap;
    }

    public int getDailyHigTrap() {
        return dailyHigTrap;
    }

    public void setDailyHigTrap(int dailyHigTrap) {
        this.dailyHigTrap = dailyHigTrap;
    }

    public int getDailyTrapCnt() {
        return /*this.dailyLowTrap +*/ this.dailyMojoTrap /*+ this.dailyHigTrap*/;
    }

    public long getHangUpTime() {
        return hangUpTime;
    }

    public void setHangUpTime(long hangUpTime) {
        this.hangUpTime = hangUpTime;
    }

    public int getHangUpCnt() {
        return hangUpCnt;
    }

    public void setHangUpCnt(int hangUpCnt) {
        this.hangUpCnt = hangUpCnt;
    }


    public int getRefeshTimeInt() {
        return refeshTimeInt;
    }

    public void setRefeshTimeInt(int refeshTimeInt) {
        this.refeshTimeInt = refeshTimeInt;
    }

    public long getTeamId() {
        return teamId;
    }

    public void setTeamId(long teamId) {
        this.teamId = teamId;
    }

    public boolean isLeader() {
        return teamRank == 1;
    }

    public int getMvp() {
        return mvp;
    }

    public void setMvp(int mvp) {
        this.mvp = mvp;
    }

    public int getUsedMotorLevel() {
        return usedMotorLevel;
    }

    public void setUsedMotorLevel(int usedMotorLevel) {
        this.usedMotorLevel = usedMotorLevel;
    }

    public int getUsedMotorColor() {
        return usedMotorColor;
    }

    public void setUsedMotorColor(int usedMotorColor) {
        this.usedMotorColor = usedMotorColor;
    }

    public int getIsRecordUsedMotor() {
        return isRecordUsedMotor;
    }

    public void setIsRecordUsedMotor(int isRecordUsedMotor) {
        this.isRecordUsedMotor = isRecordUsedMotor;
    }

    public int getMotorLevelWhenFight() {
        return motorLevelWhenFight;
    }

    public void setMotorLevelWhenFight(int motorLevelWhenFight) {
        this.motorLevelWhenFight = motorLevelWhenFight;
    }

    public int getMotorColorWhenFight() {
        return motorColorWhenFight;
    }

    public void setMotorColorWhenFight(int motorColorWhenFight) {
        this.motorColorWhenFight = motorColorWhenFight;
    }

    public List<Integer> getTeamScoreRwds() {
        return teamScoreRwds;
    }

    public void setTeamScoreRwds(List<Integer> teamScoreRwds) {
        this.teamScoreRwds = teamScoreRwds;
    }

    public int getNeedForbiddenTimes() {
        return needForbiddenTimes;
    }

    public void setNeedForbiddenTimes(int needForbiddenTimes) {
        this.needForbiddenTimes = needForbiddenTimes;
    }

    public long getTeamScore() {
        return teamScore;
    }

    public void setTeamScore(long teamScore) {
        this.teamScore = teamScore;
    }

    public List<Integer> getAlreadyGetConfIds() {
        return alreadyGetConfIds;
    }

    public void setAlreadyGetConfIds(List<Integer> alreadyGetConfIds) {
        this.alreadyGetConfIds = alreadyGetConfIds;
    }

    public int getIsSendUnTakeReward() {
        return isSendUnTakeReward;
    }

    public void setIsSendUnTakeReward(int isSendUnTakeReward) {
        this.isSendUnTakeReward = isSendUnTakeReward;
    }

    public int getDailyTryTimes() {
        return dailyTryTimes;
    }

    public void setDailyTryTimes(int dailyTryTimes) {
        this.dailyTryTimes = dailyTryTimes;
    }
}