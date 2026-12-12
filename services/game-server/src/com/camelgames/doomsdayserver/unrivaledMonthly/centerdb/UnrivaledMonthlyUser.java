package com.camelgames.doomsdayserver.unrivaledMonthly.centerdb;

import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.storage.CacheAnnotation;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

@CacheAnnotation(prefix = "unrivaled_monthly_user")
public class UnrivaledMonthlyUser extends CrossUser {
    private static final long serialVersionUID = 8916422136961696698L;

    public static final String EntryTableName = "unrivaled_monthly_user";

    private String allianceName;
    private String allianceShortName;


    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.allianceName = rs.getString("alliance_name");
        this.allianceShortName = rs.getString("alliance_short_name");
    }

    public static <T> T[] concat(T[] first, T[] second) {
        T[] result = Arrays.copyOf(first, first.length + second.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }

    @Override
    public String[] getEntryColunms() {
        return concat(super.getEntryColunms(), new String[] { "alliance_name", "alliance_short_name" });
    }

    @Override
    public Object[] getEntryColunmValues() {
        return concat(super.getEntryColunmValues(), new Object[] { this.allianceName, this.allianceShortName });
    }

    public String getAllianceName() {
        return allianceName;
    }

    public void setAllianceName(String allianceName) {
        this.allianceName = allianceName;
    }

    public String getAllianceShortName() {
        return allianceShortName;
    }

    public void setAllianceShortName(String allianceShortName) {
        this.allianceShortName = allianceShortName;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "id" };
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
    }
}
