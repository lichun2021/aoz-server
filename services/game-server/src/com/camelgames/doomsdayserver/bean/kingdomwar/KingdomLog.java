package com.camelgames.doomsdayserver.bean.kingdomwar;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "king_l")
public class KingdomLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -4389413619927631006L;

    public static final String EntryTableName = "kingdom_log";

    private long warId;
    private long allianceId;
    private long kingId;
    private long chiefId;
    private int appointmentTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.warId = rs.getLong("war_id");
        this.allianceId = rs.getLong("alliance_id");
        this.kingId = rs.getLong("king_id");
        this.chiefId = rs.getLong("chief_id");
        this.appointmentTime = rs.getInt("appointment_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "war_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "war_id", "alliance_id", "king_id", "chief_id", "appointment_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.warId, this.allianceId, this.kingId, this.chiefId, this.appointmentTime };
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
        return new String[] { "war_id" };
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
        return new long[] { this.warId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.warId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.warId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getKingId() {
        return kingId;
    }

    public void setKingId(long kingId) {
        this.kingId = kingId;
    }

    public long getChiefId() {
        return chiefId;
    }

    public void setChiefId(long chiefId) {
        this.chiefId = chiefId;
    }

    public int getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(int appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
