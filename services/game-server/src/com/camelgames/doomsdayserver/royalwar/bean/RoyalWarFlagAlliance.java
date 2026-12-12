package com.camelgames.doomsdayserver.royalwar.bean;

import com.camelgames.storage.CacheAnnotation;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "royal_war_flag_alliance")
public class RoyalWarFlagAlliance extends RoyalWarScoreFlag {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "royal_war_flag_alliance";

    protected long allianceId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.allianceId = rs.getLong("alliance_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "server_id", "war_id", "fight1_score1", "fight1_score2", "fight1_score3", "fight2_score1",
                "fight2_score2", "fight2_score3", "fight3_score1", "fight3_score2", "fight3_score3" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.serverId, this.warId, this.fight1Score1, this.fight1Score2, this.fight1Score3,
                this.fight2Score1, this.fight2Score2, this.fight2Score3, this.fight3Score1, this.fight3Score2, this.fight3Score3 };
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
