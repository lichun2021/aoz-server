package com.camelgames.doomsdayserver.bean.allibattle;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "alli_battle_appointment")
public class AlliBattleAppointment extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732644060528L;

    public static String EntryTableName = "alli_battle_appointment";

    private long id;
    private long userId;
    private long warId;
    private long startTime;
    private String atk = "";
    private String def = "";
    private boolean send;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.startTime = rs.getLong("start_time");
        this.atk = rs.getString("atk");
        this.def = rs.getString("def");
        this.send = rs.getBoolean("send");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "start_time", "atk", "def", "send" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, this.startTime, this.atk, this.def, this.send };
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
        return new String[] { "user_id" };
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
        return new long[] { this.userId };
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

    public long getUserId() {
        return userId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getWarId() {
        return warId;
    }

    public long getStartTime() {
        return startTime;
    }

    public String getAtk() {
        return atk;
    }

    public String getDef() {
        return def;
    }

    public boolean isSend() {
        return send;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public void setAtk(String atk) {
        this.atk = atk;
    }

    public void setDef(String def) {
        this.def = def;
    }

    public void setSend(boolean send) {
        this.send = send;
    }

}