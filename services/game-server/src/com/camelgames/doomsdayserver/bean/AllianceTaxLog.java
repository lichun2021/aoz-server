package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "tax_")
public class AllianceTaxLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "alliance_tax_log";

    private long id;
    private long allianceId;
    private long taxUserId;
    private String taxUserName;
    private long taxAllianceId;
    private String taxAllianceName;

    private int gid;
    private int count;
    private int time;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.taxUserId = rs.getLong("tax_user_id");
        this.taxUserName = rs.getString("tax_user_name");
        this.taxAllianceId = rs.getLong("tax_alliance_id");
        this.taxAllianceName = rs.getString("tax_alliance_name");
        this.gid = rs.getInt("gid");
        this.count = rs.getInt("count");
        this.time = rs.getInt("time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "tax_user_id", "tax_user_name", "tax_alliance_id", "tax_alliance_name", "gid", "count", "time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.taxUserId, this.taxUserName, this.taxAllianceId, this.taxAllianceName, this.gid, this.count, this.time };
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
        return new String[] { "alliance_id" };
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
        return new long[] { this.allianceId };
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

    public void setId(long id) {
        this.id = id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getTaxUserId() {
        return taxUserId;
    }

    public void setTaxUserId(long taxUserId) {
        this.taxUserId = taxUserId;
    }

    public String getTaxUserName() {
        return taxUserName;
    }

    public void setTaxUserName(String taxUserName) {
        this.taxUserName = taxUserName;
    }

    public long getTaxAllianceId() {
        return taxAllianceId;
    }

    public void setTaxAllianceId(long taxAllianceId) {
        this.taxAllianceId = taxAllianceId;
    }

    public String getTaxAllianceName() {
        return taxAllianceName;
    }

    public void setTaxAllianceName(String taxAllianceName) {
        this.taxAllianceName = taxAllianceName;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

}
