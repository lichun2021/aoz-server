package com.camelgames.doomsdayserver.legendwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "legend_war_flag_alliance")
public class LegendWarFlagAlliance extends LegendWarFlag {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "legend_war_flag_alliance";

    protected long allianceId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.allianceId = rs.getLong("alliance_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "server_id", "war_id", "score1", "score2", "score3", "score4" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.serverId, this.warId, this.score1, this.score2, this.score3, this.score4 };
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "alliance_id" };
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.allianceId };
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

}
