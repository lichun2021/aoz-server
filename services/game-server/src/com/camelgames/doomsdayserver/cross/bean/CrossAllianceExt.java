package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "cross_a_e")
public class CrossAllianceExt extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "cross_alliance_ext";

    private long id;
    private int score;
    private int startTruce;
    private long changeTruceTime;
    private int loseCount = 0;
    private int winCount = 0;
    private int fighterCount = 0;
    
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.score = rs.getInt("score");
        this.startTruce = rs.getInt("start_truce");
        this.changeTruceTime = rs.getLong("change_truce_time");
        this.loseCount = rs.getInt("lose_count");
        this.winCount = rs.getInt("win_count");
        this.fighterCount = rs.getInt("fighter_count");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "score", "start_truce", "change_truce_time", "lose_count", "win_count" , "fighter_count"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.score, this.startTruce, this.changeTruceTime, this.loseCount, this.winCount ,this.fighterCount };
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
        return new String[] { "score" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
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

    public long getId() {
        return id;
    }

    public int getScore() {
        return score;
    }

    public int getStartTruce() {
        return startTruce;
    }

    public long getChangeTruceTime() {
        return changeTruceTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setStartTruce(int startTruce) {
        this.startTruce = startTruce;
    }

    public void setChangeTruceTime(long changeTruceTime) {
        this.changeTruceTime = changeTruceTime;
    }

    public void addScore(int addScore) {
        this.score += addScore;
    }

    public long getStartTruceLong() {
        return this.startTruce * Time.Second;
    }

    public int getLoseCount() {
        return loseCount;
    }

    public int getWinCount() {
        return winCount;
    }

    public void setLoseCount(int loseCount) {
        this.loseCount = loseCount;
    }

    public void setWinCount(int winCount) {
        this.winCount = winCount;
    }

    public boolean notFight() {
        return this.winCount == 0 && this.loseCount == 0;
    }

    public void increase(boolean win) {
        if (win)
            this.winCount += 1;
        else
            this.loseCount += 1;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long miliSecTruceOfDay() {
        if (this.startTruce == 0) {
            return 0;
        }
        long hour = Time.dayOfHour(this.startTruce * Time.Second);
        long minute = Time.minuteOfHour(this.startTruce * Time.Second);
        return hour * Time.Hour + minute * Time.Minute;
    }
    
    public int getFighterCount() {
        return fighterCount;
    }

    public void setFighterCount(int fighterCount) {
        this.fighterCount = fighterCount;
    }

}