package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "a_d_boss_")
public class AllianceDailyBossProgress extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -3576213983839922382L;
    public static final transient String EntryTableName = "alliance_daily_boss_progress";
    transient private Object[] oldColumnValue;

    private long allianceId;
    private int currentIndex;
    private double hpPercent;
    private int currentKillCount; //当前编号的boss被杀了多少次，只对最后一个index有意义
    private List<Long> battleUsers = Lists.newArrayList();
    private int finalKillTime; //最终boss第一次的击杀时间
    private int createTime;
    private int fightCount;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.allianceId = rs.getLong("alliance_id");
        this.currentIndex = rs.getInt("current_index");
        this.hpPercent = rs.getDouble("hp_percent");
        this.currentKillCount = rs.getInt("current_kill_count");
        this.battleUsers = GameUtility.splitAsLongList(rs.getString("battle_users"), ",");
        this.finalKillTime = rs.getInt("final_kill_time");
        this.createTime = rs.getInt("create_time");
        this.fightCount = rs.getInt("fight_count");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "alliance_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"alliance_id", "current_index", "hp_percent", "current_kill_count", "battle_users", "final_kill_time", "create_time", "fight_count"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{allianceId, currentIndex, hpPercent, currentKillCount, GameUtility.convertListToString(battleUsers), finalKillTime, this.createTime, this.fightCount};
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
        return new String[] { "alliance_id" };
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
        return new long[] { allianceId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.allianceId = id;

    }

    @Override
    public long getEntryObjectId() {
        return allianceId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public void setCurrentIndex(int currentIndex) {
        this.currentIndex = currentIndex;
    }

    public double getHpPercent() {
        return hpPercent;
    }

    public void setHpPercent(double hpPercent) {
        this.hpPercent = hpPercent;
    }

    public int getCurrentKillCount() {
        return currentKillCount;
    }

    public void setCurrentKillCount(int currentKillCount) {
        this.currentKillCount = currentKillCount;
    }

    public List<Long> getBattleUsers() {
        return Collections.unmodifiableList(battleUsers);
    }

    public void addBattleUser(long userId) {
        if (!battleUsers.contains(userId)) {
            battleUsers.add(userId);
        }
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    public void reset(int nextBossIndex) {
        if (nextBossIndex != this.currentIndex) {
            this.currentIndex = nextBossIndex;
            this.currentKillCount = 0;
            this.finalKillTime = 0;
        } else {
            this.currentKillCount++;
            if (this.currentKillCount == 1 || this.finalKillTime == 0) {
                this.finalKillTime = Time.nowInt();
            }
        }
        this.battleUsers.clear();
        this.hpPercent = 1;
        this.createTime = Time.nowInt();
        this.fightCount = 0;
    }

    private static final long a = 1000000L;
    private static final int d1 = 7;
    private static final int d2 = 26;
    private static final int d3 = 20;
    private static final int d4 = 8;
    public long computeRankScore() {
        if (currentIndex == 1 && this.currentKillCount == 0 && this.hpPercent == 1) {
            return 0;
        }
        //需要把index/finalKillTime/hpPercentValue/killCount拼成一个long型排序，默认排序是数字越大结果越靠前
        //index不需要做顺序修改，finalKillTime和hpPercent都需要取反
        long indexValue = Math.min(currentIndex, (1L << d1) - 1);
        long finalKillTimeValue = 0;
        if (this.finalKillTime > 0) {
            finalKillTimeValue = Math.max((1L << d2) - 1 - this.finalKillTime / 60, 0);
        }
        long hpPercentValue = Math.min((long) (a * (1 - hpPercent)), (1L << d3) - 1);
        long killCountValue = Math.min(this.currentKillCount, (1L << d4) - 1);

        long score = (indexValue << d2) + finalKillTimeValue;
        score = (score << d3) + hpPercentValue;
        score = (score << d4) + killCountValue;
        return score;
    }

    public void initByRankScore(long score) {
        this.currentKillCount = (int) (score % (1 << d4));
        score >>= d4;
        long hpPercentValue = score % (1 << d3);
        this.hpPercent = Math.max(0, 1 - hpPercentValue * 1.0 / a);
        score >>= d3;

        long finalKillTimeValue = score % (1 << d2);
        finalKillTimeValue = (1L << d2) - 1 - finalKillTimeValue;
        finalKillTimeValue *= 60;
        this.finalKillTime = (int) finalKillTimeValue;
        score >>= d2;
        this.currentIndex = (int) score;
    }

    public int getFinalKillTime() {
        return finalKillTime;
    }

    public void setFinalKillTime(int finalKillTime) {
        this.finalKillTime = finalKillTime;
    }

    @Override
    public String toString() {
        return "index:" + this.currentIndex + " finalKillTime:" + this.finalKillTime + " hpPercent:" + this.hpPercent + " killCount:" + this.currentKillCount;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

    public int getFightCount() {
        return fightCount;
    }

    public void setFightCount(int fightCount) {
        this.fightCount = fightCount;
    }

    public int getFightTime() {
        return Time.nowInt() - this.createTime;
    }
}
