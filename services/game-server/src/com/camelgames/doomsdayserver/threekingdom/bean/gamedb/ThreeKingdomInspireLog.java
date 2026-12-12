package com.camelgames.doomsdayserver.threekingdom.bean.gamedb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "three_kingdom_inspire_log_")
public class ThreeKingdomInspireLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_inspire_log";

    private long id;
    private long actId;
    private long allianceId;
    private long userId;
    private int timestamp;
    private String alliName;
    private String userName;
    private int inspireId;

    private transient Object[] oldColumnValue;

    public ThreeKingdomInspireLog() {

    }

    public ThreeKingdomInspireLog(long actId, long allianceId,  String alliName, long userId, String userName, int inspireId) {
        this.actId = actId;
        this.userId = userId;
        this.allianceId = allianceId;
        this.alliName = alliName;
        this.userName = userName;
        this.inspireId = inspireId;
        this.timestamp = Time.nowInt();
    }
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.actId = rs.getLong("act_id");
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.timestamp = rs.getInt("timestamp");
        this.alliName = rs.getString("alli_name");
        this.userName = rs.getString("user_name");
        this.inspireId = rs.getInt("inspire_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "act_id", "user_id", "alliance_id", "timestamp", "alli_name", "user_name", "inspire_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, actId, userId, allianceId, timestamp, alliName, userName, inspireId };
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
        return new String[] { "act_id" };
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
        return new long[] { actId };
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


    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(int timestamp) {
        this.timestamp = timestamp;
    }

    public String getAlliName() {
        return alliName;
    }

    public void setAlliName(String alliName) {
        this.alliName = alliName;
    }

    public int getInspireId() {
        return inspireId;
    }

    public void setInspireId(int inspireId) {
        this.inspireId = inspireId;
    }
    
}
