package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "survival_war_inspire")
public class SurvivalWarInspire extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_war_inspire";

    private long id;
    private long actId;
    private long warId;
    private int roundId;
    private long allianceId;
    private int lastInspireTime;
    private int inspireCount;
    private String userInspireLog;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.actId = rs.getLong("act_id");
        this.warId = rs.getLong("war_id");
        this.roundId = rs.getInt("round_id");
        this.allianceId = rs.getLong("alli_id");
        this.lastInspireTime = rs.getInt("last_inspire_time");
        this.inspireCount = rs.getInt("inspire_count");
        this.userInspireLog = rs.getString("user_inspre_log");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {"id", "act_id", "war_id", "round_id", "alli_id", "last_inspire_time", "inspire_count", "user_inspre_log"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {id, actId, warId, roundId, allianceId, lastInspireTime, inspireCount, userInspireLog};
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
        return new String[] {"war_id"};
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
        return new long[] {this.warId};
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
        return id;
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

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public int getRoundId() {
        return roundId;
    }

    public void setRoundId(int roundId) {
        this.roundId = roundId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getLastInspireTime() {
        return lastInspireTime;
    }

    public void setLastInspireTime(int lastInspireTime) {
        this.lastInspireTime = lastInspireTime;
    }

    public int getInspireCount() {
        return inspireCount;
    }

    public void setInspireCount(int inspireCount) {
        this.inspireCount = inspireCount;
    }

    public String getUserInspireLog() {
        return userInspireLog;
    }

    public void setUserInspireLog(String userInspireLog) {
        this.userInspireLog = userInspireLog;
    }
}
