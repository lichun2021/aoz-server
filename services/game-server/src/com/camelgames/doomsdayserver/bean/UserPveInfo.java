package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "pve_i")
public class UserPveInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 2721289478605371034L;
    public static final String EntryTableName = "user_pve";
    long userId;
    int monsterLevel;
    int lastRefreshRelicCountTime;
    int relicCount;
    int challengeCount;
    int lastRefreshChallengeCountTime;
    boolean remKillRemind; // 个人遗迹提醒邮件标记
    int remKillTodayTimes; // 每日挑战次数
    int remKillLastRefreshTime;// 上次刷新时间
    //key: 遗迹副本id, value: 当日挑战次数
    Map<Integer, Integer> remKillTimeMap = Maps.newTreeMap();
    //key: 遗迹副本id, value: 最远通过的关卡，-1表示没有任何通关
    Map<Integer, Integer> remKillPassMap = Maps.newTreeMap();
    //    List<Integer> remKillPassList = Lists.newArrayList(); // 通过的副本
    
    int challengeLvl = -2;
    long challengePower;
    List<Integer> lowNpc = Lists.newArrayList();
    
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        monsterLevel = rs.getInt("monster_level");
        lastRefreshRelicCountTime = rs.getInt("refresh_npc4_time");
        relicCount = rs.getInt("npc4_count");
        this.challengeCount = rs.getInt("challenge_count");
        lastRefreshChallengeCountTime = rs.getInt("last_refresh_challenge_count_time");
        this.remKillRemind = rs.getBoolean("rem_kill_remind");
        this.remKillTodayTimes = rs.getInt("rem_kill_today_times");
        this.remKillLastRefreshTime = rs.getInt("rem_kill_last_refresh_time");
        remKillTimeMap = GameUtility.convertListStringToTreeMap(rs.getString("rem_kill_time_map"));
        remKillPassMap = GameUtility.convertListStringToTreeMap(rs.getString("rem_kill_pass_map"));
        this.challengeLvl = rs.getInt("challenge_lvl");
        this.challengePower = rs.getLong("challenge_power");
        this.lowNpc = GameUtility.convertStringToList(rs.getString("low_npc"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "monster_level", "refresh_npc4_time", "npc4_count", "challenge_count", "last_refresh_challenge_count_time", "rem_kill_remind", "rem_kill_today_times",
                "rem_kill_last_refresh_time", "rem_kill_time_map", "rem_kill_pass_map" , "challenge_lvl", "challenge_power", "low_npc"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.monsterLevel, this.lastRefreshRelicCountTime, this.relicCount, this.challengeCount, this.lastRefreshChallengeCountTime, this.remKillRemind,
                this.remKillTodayTimes, this.remKillLastRefreshTime,
                GameUtility.convertIntMapToStr(remKillTimeMap),
                GameUtility.convertIntMapToStr(remKillPassMap),
                this.challengeLvl, this.challengePower,
                GameUtility.convertListToString(this.lowNpc) };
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

    public int getMonsterLevel() {
        return monsterLevel;
    }

    public void setMonsterLevel(int monsterLevel) {
        this.monsterLevel = monsterLevel;
    }

    public int getLastRefreshNpc4CountTime() {
        return lastRefreshRelicCountTime;
    }

    public void setLastRefreshNpc4CountTime(int lastRefreshRelicCountTime) {
        this.lastRefreshRelicCountTime = lastRefreshRelicCountTime;
    }

    public int getRelicCount() {
        return relicCount;
    }

    public int getRelicLeftCount() {
        return GlobalConf.instance.getAttackRelicsCount() - getRelicCount();
    }

    public void setRelicCount(int relicCount) {
        this.relicCount = relicCount;
    }

    public int getChallengeCount() {
        return challengeCount;
    }

    public UserPveInfo setChallengeCount(int challengeCount) {
        this.challengeCount = challengeCount;
        return this;
    }

    public int getLastRefreshChallengeCountTime() {
        return lastRefreshChallengeCountTime;
    }

    public UserPveInfo setLastRefreshChallengeCountTime(int lastRefreshChallengeCountTime) {
        this.lastRefreshChallengeCountTime = lastRefreshChallengeCountTime;
        return this;
    }

    public int getChallengeLeftCount() {
        return GlobalConf.instance.getChallengeRelicsCount() - this.challengeCount;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public boolean isRemKillRemind() {
        return remKillRemind;
    }

    public int getRemKillTodayTimes() {
        return remKillTodayTimes;
    }

    public int getRemKillLastRefreshTime() {
        return remKillLastRefreshTime;
    }

    public void setRemKillRemind(boolean remKillRemind) {
        this.remKillRemind = remKillRemind;
    }

    public void setRemKillTodayTimes(int remKillTodayTimes) {
        this.remKillTodayTimes = remKillTodayTimes;
    }

    public void setRemKillLastRefreshTime(int remKillLastRefreshTime) {
        this.remKillLastRefreshTime = remKillLastRefreshTime;
    }

    public void addRemKill(int gid) {
        this.remKillTodayTimes += 1;
        Integer count = remKillTimeMap.get(gid);
        remKillTimeMap.put(gid, count != null? count + 1 : 1);
    }

    public void refreshRemKill() {
        this.remKillTodayTimes = 0;
        this.remKillTimeMap.clear();
        this.remKillLastRefreshTime = Time.nowInt();
    }

    public int getRemKillTimes(int gid) {
        Integer count = this.remKillTimeMap.get(gid);
        return count != null ? count.intValue() : 0;
    }

    public Integer getRemkillLastLevel(int gid) {
        Integer lastLevel = this.remKillPassMap.get(gid);
        return lastLevel != null ? lastLevel.intValue() : -1;
    }

    public void addRemPass(int remKillGid, int remKillLevel) {
        Integer lastPassLevel = remKillPassMap.get(remKillGid);
        if (lastPassLevel == null || remKillLevel > lastPassLevel) {
            remKillPassMap.put(remKillGid, remKillLevel);
        }
    }

    //测试函数，请不要在正式代码中调用
    public void testSetRemPass(int remKillGid, int remKillLevel) {
        remKillPassMap.put(remKillGid, remKillLevel);
    }

    //测试函数，请不要在正式代码中调用    
    public void testResetRemPass() {
        remKillPassMap.clear();
    }
    

    public int getChallengeLvl() {
        return challengeLvl;
    }

    public void setChallengeLvl(int challengeLvl) {
        this.challengeLvl = challengeLvl;
    }

    public long getChallengePower() {
        return challengePower;
    }

    public void setChallengePower(long challengePower) {
        this.challengePower = challengePower;
    }

    public List<Integer> getLowNpc() {
        return lowNpc;
    }

    public void setLowNpc(List<Integer> lowNpc) {
        this.lowNpc = lowNpc;
    }

    public boolean hasLowNpc(int lvl) {
        return this.lowNpc.contains(lvl);
    }

    public void addLowNpc(int lvl) {
        this.lowNpc.add(lvl);
    }
}
