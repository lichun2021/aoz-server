package com.camelgames.doomsdayserver.bean.allibattle;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "alli_b_a")
public class AlliBattleFlagAlliance extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final long DefaultDeclareTime = 0L;

    public static final String EntryTableName = "alli_battle_flag_alliance";

    private long id;
    private long warId;
    private long allianceId;
    private long declareTime;
    private boolean declareMail;
    private boolean reminderMail;
    private boolean reminder20;//提前20分钟推送

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.allianceId = rs.getLong("alliance_id");
        this.declareTime = rs.getLong("declare_time");
        this.declareMail = rs.getBoolean("declare_mail");
        this.reminderMail = rs.getBoolean("reminder_mail");
        this.reminder20 = rs.getBoolean("reminder20");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "alliance_id", "declare_time", "declare_mail", "reminder_mail", "reminder20"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.allianceId, this.declareTime, this.declareMail, this.reminderMail , this.reminder20};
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
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.warId };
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

    public static long getDefaultdeclaretime() {
        return DefaultDeclareTime;
    }

    public long getId() {
        return id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public long getDeclareTime() {
        return declareTime;
    }

    public boolean isDeclareMail() {
        return declareMail;
    }

    public boolean isReminderMail() {
        return reminderMail;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setDeclareTime(long declareTime) {
        this.declareTime = declareTime;
    }

    public void setDeclareMail(boolean declareMail) {
        this.declareMail = declareMail;
    }

    public void setReminderMail(boolean reminderMail) {
        this.reminderMail = reminderMail;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }
    
    public boolean isReminder20() {
        return reminder20;
    }

    public void setReminder20(boolean reminder20) {
        this.reminder20 = reminder20;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}