package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * 
 * @author ocean 这个类用来做玩家无尽塔防的日志记录，暂时没有业务需求，不需要在跳服的时候带走
 */
@CacheAnnotation(prefix = "u_td_endless_log")
public class UserTdEndlessLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1862069755265009947L;

    private final transient String EntryTableName = "user_td_endless_log";

    protected transient Object[] oldColumnValue;

    protected long id;
    protected long userId;
    protected int level;
    protected int wave;
    protected int maxWave;
    protected int score;
    protected int maxScore;
    protected float battleTime;
    protected float totalBattleTime;
    protected int totalFightCount;
    protected int refreshCost;
    protected int totalRefreshCost;
    protected int startFightTime;
    protected int finishFightTime;
    protected boolean win;
    protected int power;
    protected boolean cheater;
    protected boolean skipFight;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.level = rs.getInt("level");
        this.win = rs.getBoolean("win");
        this.wave = rs.getInt("wave");
        this.maxWave = rs.getInt("max_wave");
        this.score = rs.getInt("score");
        this.maxScore = rs.getInt("max_score");
        this.battleTime = rs.getFloat("battle_time");
        this.totalBattleTime = rs.getFloat("total_battle_time");
        this.totalFightCount = rs.getInt("total_fight_count");
        this.refreshCost = rs.getInt("refresh_cost");
        this.totalRefreshCost = rs.getInt("total_refresh_cost");
        this.startFightTime = rs.getInt("start_fight_time");
        this.finishFightTime = rs.getInt("finish_fight_time");
        this.power = rs.getInt("power");
        this.cheater = rs.getBoolean("cheater");
        this.skipFight = rs.getBoolean("skip_fight");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "level", "win", "wave", "max_wave", "score", "max_score", "battle_time", "total_battle_time",
                "total_fight_count", "refresh_cost", "total_refresh_cost", "start_fight_time", "finish_fight_time", "power", "cheater", "skip_fight" };

    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, level, win, wave, maxWave, score, maxScore, battleTime, totalBattleTime, totalFightCount, refreshCost,
                totalRefreshCost, startFightTime, finishFightTime, power, cheater, skipFight };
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
        return new String[] { "id" };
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
        return new long[] { this.id };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public int getLevel() {
        return level;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getWave() {
        return wave;
    }

    public void setWave(int wave) {
        this.wave = wave;
    }

    public boolean isWin() {
        return win;
    }

    public void setWin(boolean win) {
        this.win = win;
    }

    public int getMaxWave() {
        return maxWave;
    }

    public void setMaxWave(int maxWave) {
        this.maxWave = maxWave;
    }

    public float getBattleTime() {
        return battleTime;
    }

    public void setBattleTime(float battleTime) {
        this.battleTime = battleTime;
    }

    public float getTotalBattleTime() {
        return totalBattleTime;
    }

    public void setTotalBattleTime(float totalBattleTime) {
        this.totalBattleTime = totalBattleTime;
    }

    public int getTotalFightCount() {
        return totalFightCount;
    }

    public void setTotalFightCount(int totalFightCount) {
        this.totalFightCount = totalFightCount;
    }

    public int getRefreshCost() {
        return refreshCost;
    }

    public void setRefreshCost(int refreshCost) {
        this.refreshCost = refreshCost;
    }

    public int getTotalRefreshCost() {
        return totalRefreshCost;
    }

    public void setTotalRefreshCost(int totalRefreshCost) {
        this.totalRefreshCost = totalRefreshCost;
    }

    public int getStartFightTime() {
        return startFightTime;
    }

    public void setStartFightTime(int startFightTime) {
        this.startFightTime = startFightTime;
    }

    public int getFinishFightTime() {
        return finishFightTime;
    }

    public void setFinishFightTime(int finishFightTime) {
        this.finishFightTime = finishFightTime;
    }

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public boolean isCheater() {
        return cheater;
    }

    public void setCheater(boolean cheater) {
        this.cheater = cheater;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(int maxScore) {
        this.maxScore = maxScore;
    }

    public boolean isSkipFight() {
        return skipFight;
    }

    public void setSkipFight(boolean skipFight) {
        this.skipFight = skipFight;
    }

}

