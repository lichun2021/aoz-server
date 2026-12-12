package com.camelgames.doomsdayserver.spacewar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSpaceUserInfo;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "space_user")
public class SpaceUser extends CrossUser {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "space_user";

    protected long power;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.power = rs.getLong("power");
    }

    public static <T> T[] concat(T[] first, T[] second) {
        T[] result = Arrays.copyOf(first, first.length + second.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }

    @Override
    public String[] getEntryColunms() {
        return concat(super.getEntryColunms(), new String[] { "power" });
    }

    @Override
    public Object[] getEntryColunmValues() {
        return concat(super.getEntryColunmValues(), new Object[] { this.power });
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getPower() {
        return power;
    }

    public void setPower(long power) {
        this.power = power;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = super.hashCode();
        result = prime * result + (int) (power ^ (power >>> 32));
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
        SpaceUser other = (SpaceUser) obj;
        if (power != other.power)
            return false;
        return true;
    }

    public void fillData(ViewSpaceUserInfo view) {
        this.id = view.id;
        this.name = view.name;
        this.language = IdEnum.get(GameLanguage.class, view.language);
        this.allianceId = view.allianceId;
        this.systemIcon = view.systemIcon;
        this.customIcon = view.customIcon;
        this.serverId = view.serverId;
        this.kingdomMemberGid = view.kingdomMemberGid;
        this.iconBox = view.iconBox;
        this.power = view.power;
    }

}
