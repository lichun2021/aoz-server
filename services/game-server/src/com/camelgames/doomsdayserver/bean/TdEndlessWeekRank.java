package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * 
 * 每周的发奖状态
 */
@CacheAnnotation(prefix = "td_endless_week_rank")
public class TdEndlessWeekRank extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 8513394767290000120L;

    private final transient String EntryTableName = "td_endless_week_rank";

    protected transient Object[] oldColumnValue;

    protected long id;
    protected int weekStartTime; //对应周的开始时间
    protected boolean rankFinish; //对应周排名是否已经计算完成
    protected int rankTime; //计算周排名完成的时间，主要是存档

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.weekStartTime = rs.getInt("week_start_time");
        this.rankFinish = rs.getBoolean("rank_finish");
        this.rankTime = rs.getInt("rank_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "week_start_time", "rank_finish", "rank_time" };

    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, weekStartTime, rankFinish, rankTime };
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
        return new String[] { "week_start_time" };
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
        return new long[] { this.weekStartTime };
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

    public void setId(long id) {
        this.id = id;
    }

    public int getWeekStartTime() {
        return weekStartTime;
    }

    public void setWeekStartTime(int weekStartTime) {
        this.weekStartTime = weekStartTime;
    }

    public boolean isRankFinish() {
        return rankFinish;
    }

    public void setRankFinish(boolean rankFinish) {
        this.rankFinish = rankFinish;
    }

    public int getRankTime() {
        return rankTime;
    }

    public void setRankTime(int rankTime) {
        this.rankTime = rankTime;
    }

}

