package com.camelgames.doomsdayserver.bean.goldfarmer;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "GoldFarmerAlli_")
public class GoldFarmerAlli extends GoldFarmer {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "gold_farmer_alli";

    private int joinAlli;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.joinAlli = rs.getInt("join_alli");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "join_alli" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.joinAlli };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getJoinAlli() {
        return joinAlli;
    }

    public void setJoinAlli(int joinAlli) {
        this.joinAlli = joinAlli;
    }

}