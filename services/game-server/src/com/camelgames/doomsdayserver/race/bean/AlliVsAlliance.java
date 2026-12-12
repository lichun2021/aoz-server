package com.camelgames.doomsdayserver.race.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "race_alli")
public class AlliVsAlliance extends CrossAlliance {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "allivs_alliance";

    private int powerRank;
    private long chiefId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.powerRank = rs.getInt("power_rank");
        this.chiefId = rs.getLong("chief_id");
    }

    public static <T> T[] concat(T[] first, T[] second) {
        T[] result = Arrays.copyOf(first, first.length + second.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }

    @Override
    public String[] getEntryColunms() {
        return concat(super.getEntryColunms(), new String[] { "power_rank", "chief_id" });
    }

    @Override
    public Object[] getEntryColunmValues() {
        return concat(super.getEntryColunmValues(), new Object[] { this.powerRank, this.chiefId });
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getPowerRank() {
        return powerRank;
    }

    public AlliVsAlliance setPowerRank(int powerRank) {
        this.powerRank = powerRank;
        return this;
    }

    public String getAlliStr() {
        return "#" + this.serverId + " (" + this.shortName + ")" + this.name;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = super.hashCode();
        result = prime * result + powerRank;
        result = prime * result + (int) (chiefId ^ (chiefId >>> 32));
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!super.equals(obj))
            return false;
        if (getClass() != obj.getClass())
            return false;
        AlliVsAlliance other = (AlliVsAlliance) obj;
        if (powerRank != other.powerRank)
            return false;
        if (chiefId != other.chiefId)
            return false;
        return true;
    }

    public long getChiefId() {
        return chiefId;
    }

    public AlliVsAlliance setChiefId(long chiefId) {
        this.chiefId = chiefId;
        return this;
    }

}
