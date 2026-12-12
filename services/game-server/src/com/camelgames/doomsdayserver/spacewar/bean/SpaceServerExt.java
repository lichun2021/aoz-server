package com.camelgames.doomsdayserver.spacewar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "space_svr_ext")
public class SpaceServerExt extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "space_server_ext";

    private int id;
    private boolean open;
    private List<Integer> pool = Lists.newArrayList();
    private long loopStartTime;
    private int winCount;
    private int loseCount;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getInt("id");
        this.open = rs.getBoolean("open");
        this.pool = GameUtility.convertStringToList(rs.getString("pool"), Integer.class);
        this.loopStartTime = rs.getLong("loop_start_time");
        this.winCount = rs.getInt("win_count");
        this.loseCount = rs.getInt("lose_count");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "open", "pool", "loop_start_time", "win_count", "lose_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.open, GameUtility.convertListToString(this.pool), this.loopStartTime, this.winCount, this.loseCount };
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
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = (int) id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getId() {
        return id;
    }

    public boolean isOpen() {
        return open;
    }

    public List<Integer> getPool() {
        return Lists.newArrayList(pool);
    }

    public long getLoopStartTime() {
        return loopStartTime;
    }

    public int getWinCount() {
        return winCount;
    }

    public int getLoseCount() {
        return loseCount;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public void setPool(List<Integer> pool) {
        this.pool = pool;
    }

    public void setLoopStartTime(long loopStartTime) {
        this.loopStartTime = loopStartTime;
    }

    public void setWinCount(int winCount) {
        this.winCount = winCount;
    }

    public void setLoseCount(int loseCount) {
        this.loseCount = loseCount;
    }

    public int getWinRate() {
        float win = this.winCount;
        float lose = this.loseCount;
        float total = win + lose;
        if (total > 0)
            return (int) ((win / total) * 100);
        return 0;
    }

    public void addBattleResult(boolean win) {
        if (win) {
            this.winCount += 1;
        } else {
            this.loseCount += 1;
        }
    }

}
