package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

@CacheAnnotation(prefix = "user_popu_r")
public class UserPopularityReward extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5262361255970496165L;
    public static final String EntryTableName = "user_popularity_reward";
    
    private long id;
    private long userId;
    private int yearId;
    private int seasonId;
    private Set<Integer> stage = Sets.newHashSet();
    
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.yearId = rs.getInt("year_id");
        this.seasonId = rs.getInt("season_id");
        this.stage = GameUtility.convertStringToSet(rs.getString("stage"), Integer.TYPE);
    }
    
    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "user_id", "year_id", "season_id", "stage"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                this.id, this.userId, this.yearId, this.seasonId, GameUtility.convertListToString(this.stage)
        };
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
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getYearId() {
        return yearId;
    }

    public void setYearId(int yearId) {
        this.yearId = yearId;
    }

    public int getSeasonId() {
        return seasonId;
    }

    public void setSeasonId(int seasonId) {
        this.seasonId = seasonId;
    }

    public Set<Integer> getStage() {
        return stage;
    }

    public void addStage(int stage) {
        this.stage.add(stage);
    }

    public boolean haveStage(int stage) {
        return this.stage.contains(stage);
    }
}
