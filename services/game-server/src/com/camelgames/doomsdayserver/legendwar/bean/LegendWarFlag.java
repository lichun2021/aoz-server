package com.camelgames.doomsdayserver.legendwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;

public abstract class LegendWarFlag extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    protected long id;
    protected long warId;
    protected int serverId;
    protected long score1;
    protected long score2;
    protected long score3;
    protected long score4;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.serverId = rs.getInt("server_id");
        this.score1 = rs.getLong("score1");
        this.score2 = rs.getLong("score2");
        this.score3 = rs.getLong("score3");
        this.score4 = rs.getLong("score4");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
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
    public String[] getIncrementColunmNames() {
        return new String[] { "score1", "score2", "score3", "score4" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public int getServerId() {
        return serverId;
    }

    public long getScore1() {
        return score1;
    }

    public long getScore2() {
        return score2;
    }

    public long getScore3() {
        return score3;
    }

    public long getScore4() {
        return score4;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setScore1(long score1) {
        this.score1 = score1;
    }

    public void setScore2(long score2) {
        this.score2 = score2;
    }

    public void setScore3(long score3) {
        this.score3 = score3;
    }

    public void setScore4(long score4) {
        this.score4 = score4;
    }

    public void addScore(LegendWarStatus status, long score) {
        switch (status) {
        case Fight1:
            this.score1 += score;
            break;
        case Fight2:
            this.score2 += score;
            break;
        case Fight3:
            this.score3 += score;
            break;
        case Fight4:
            this.score4 += score;
            break;
        default:
            break;
        }
    }

}
