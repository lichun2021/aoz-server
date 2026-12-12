package com.camelgames.doomsdayserver.crosskingdomwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "cr_ks_ext")
public class CrossKingdomServerExt extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "cross_kingdom_server_ext";

    private int id;
    private boolean openCrossWar;
    private List<Integer> pool = Lists.newArrayList();
    private int xp;
    private long loopStartTime;
    private int winCount;
    private int loseCount;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getInt("id");
        this.openCrossWar = rs.getBoolean("open_cross_war");
        this.pool = GameUtility.convertStringToList(rs.getString("pool"), Integer.class);
        this.xp = rs.getInt("xp");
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
        return new String[] { "id", "open_cross_war", "pool", "xp", "loop_start_time", "win_count", "lose_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.openCrossWar, GameUtility.convertListToString(this.pool), this.xp, this.loopStartTime, this.winCount, this.loseCount };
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

    public int getWinRate() {
        float win = this.winCount;
        float lose = this.loseCount;
        float total = win + lose;
        if (total > 0)
            return (int) ((win / total) * 100);
        return 0;
    }

    public boolean isOpenCrossWar() {
        return openCrossWar;
    }

    public List<Integer> getPool() {
        return pool;
    }

    public int getXp() {
        return xp;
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

    public CrossKingdomServerExt setId(int id) {
        this.id = id;
        return this;
    }

    public CrossKingdomServerExt setOpenCrossWar(boolean openCrossWar) {
        this.openCrossWar = openCrossWar;
        return this;
    }

    public CrossKingdomServerExt setPool(List<Integer> pool) {
        this.pool = pool;
        return this;
    }

    public CrossKingdomServerExt setXp(int xp) {
        this.xp = xp;
        return this;
    }

    public CrossKingdomServerExt setLoopStartTime(long loopStartTime) {
        this.loopStartTime = loopStartTime;
        return this;
    }

    public CrossKingdomServerExt setWinCount(int winCount) {
        this.winCount = winCount;
        return this;
    }

    public CrossKingdomServerExt setLoseCount(int loseCount) {
        this.loseCount = loseCount;
        return this;
    }

    public void addXp(int xp) {
        this.xp += xp;
    }

    public void addBattleResult(boolean win) {
        if (win) {
            this.winCount += 1;
        } else {
            this.loseCount += 1;
        }
    }

}
