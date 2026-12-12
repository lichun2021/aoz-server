package com.camelgames.doomsdayserver.bean.goldfarmer;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "GoldFarmerName_")
public class GoldFarmerName extends GoldFarmer {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "gold_farmer_name";

    private String oldName = "";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.oldName = rs.getString("old_name");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "old_name" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.oldName };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public String getOldName() {
        return oldName;
    }

    public void setOldName(String oldName) {
        this.oldName = oldName;
    }

}
