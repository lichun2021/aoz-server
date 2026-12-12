package com.camelgames.doomsdayserver.spacewar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSpaceAlliInfo;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "space_alli")
public class SpaceAlliance extends CrossAlliance {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "space_alliance";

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

    public void setPowerRank(int powerRank) {
        this.powerRank = powerRank;
    }

    public String getAlliStr() {
        return "#" + this.serverId + " (" + this.shortName + ")" + this.name;
    }

    public long getChiefId() {
        return chiefId;
    }

    public void setChiefId(long chiefId) {
        this.chiefId = chiefId;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = super.hashCode();
        result = prime * result + (int) (chiefId ^ (chiefId >>> 32));
        result = prime * result + powerRank;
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
        SpaceAlliance other = (SpaceAlliance) obj;
        if (chiefId != other.chiefId)
            return false;
        if (powerRank != other.powerRank)
            return false;
        return true;
    }

    public void fillData(ViewSpaceAlliInfo view) {
        this.id = view.id;
        this.name = view.name;
        this.shortName = view.shortName;
        this.language = IdEnum.get(GameLanguage.class, view.language);
        this.flag = view.flag;
        this.customFlag = view.customFlag;
        this.customFlagEffect = view.customFlagEffect;
        this.power = view.power;
        this.serverId = view.serverId;
        this.demolish = view.demolish;
        this.memberCount = view.memberCount;
        this.dismiss = view.dismiss;
        this.powerRank = view.powerRank;
        this.chiefId = view.chiefId;
    }

}
