package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "a_p_r_hl_")
public class AlliancePopularityHistoryRewardLog extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 3961542675022020576L;

    public static final String EntryTableName = "alliance_popularity_history_reward_log";

    long id;
    long allianceId;
    int time;
    int monthPopularity;
    private int seasonId;
    private int seasonPopularity;
    private int stage;
    private int buffGid;
    
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        allianceId = rs.getLong("alliance_id");
        time = rs.getInt("time");
        monthPopularity = rs.getInt("month_popularity");
        this.seasonId = rs.getInt("season_id");
        this.seasonPopularity = rs.getInt("season_popularity");
        this.stage = rs.getInt("stage");
        this.buffGid = rs.getInt("buff_gid");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "time", "month_popularity", "season_id", "season_popularity", "stage", "buff_gid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, allianceId, time, monthPopularity, seasonId, seasonPopularity, stage, buffGid };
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
        return new long[] { id };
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

	public long getAllianceId() {
		return allianceId;
	}

	public void setAllianceId(long allianceId) {
		this.allianceId = allianceId;
	}

	public int getTime() {
		return time;
	}

	public void setTime(int time) {
		this.time = time;
	}

	public int getMonthPopularity() {
		return monthPopularity;
	}

	public void setMonthPopularity(int monthPopularity) {
		this.monthPopularity = monthPopularity;
	}

    public int getSeasonId() {
        return seasonId;
    }

    public void setSeasonId(int seasonId) {
        this.seasonId = seasonId;
    }

    public int getSeasonPopularity() {
        return seasonPopularity;
    }

    public void setSeasonPopularity(int seasonPopularity) {
        this.seasonPopularity = seasonPopularity;
    }

    public int getStage() {
        return stage;
    }

    public void setStage(int stage) {
        this.stage = stage;
    }

    public int getBuffGid() {
        return buffGid;
    }

    public void setBuffGid(int buffGid) {
        this.buffGid = buffGid;
    }
}
