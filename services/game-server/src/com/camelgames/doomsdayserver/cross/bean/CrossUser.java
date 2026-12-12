package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "cross_u")
public class CrossUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "cross_user";

    protected long id;
    protected String name;
    protected GameLanguage language = GameLanguage.en_US;
    protected long allianceId;
    protected long systemIcon = UserIcon.SYS_ICON;
    protected long customIcon = UserIcon.NO_ICON;
    protected int serverId;
    protected int kingdomMemberGid;
    protected int iconBox;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.name = rs.getString("name");
        this.language = IdEnum.get(GameLanguage.class, rs.getInt("language"));
        this.allianceId = rs.getLong("alliance_id");
        this.systemIcon = rs.getLong("sys_icon");
        this.customIcon = rs.getLong("cus_icon");
        this.serverId = rs.getInt("server_id");
        this.kingdomMemberGid = rs.getInt("kingdom_member_gid");
        this.iconBox = rs.getInt("icon_box");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "name", "language", "alliance_id", "sys_icon", "cus_icon", "server_id", "kingdom_member_gid", "icon_box" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.name, this.language.id(), this.allianceId, this.systemIcon, this.customIcon, this.serverId, this.kingdomMemberGid, this.iconBox };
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

    public String getName() {
        return name;
    }

    public GameLanguage getLanguage() {
        return language;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setLanguage(GameLanguage language) {
        this.language = language;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getSystemIcon() {
        return systemIcon;
    }

    public long getCustomIcon() {
        return customIcon;
    }

    public void setSystemIcon(long systemIcon) {
        this.systemIcon = systemIcon;
    }

    public void setCustomIcon(long customIcon) {
        this.customIcon = customIcon;
    }

    public int getKingdomMemberGid() {
        return kingdomMemberGid;
    }

    public void setKingdomMemberGid(int kingdomMemberGid) {
        this.kingdomMemberGid = kingdomMemberGid;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + (int) (allianceId ^ (allianceId >>> 32));
        result = prime * result + (int) (customIcon ^ (customIcon >>> 32));
        result = prime * result + iconBox;
        result = prime * result + (int) (id ^ (id >>> 32));
        result = prime * result + kingdomMemberGid;
        result = prime * result + ((language == null) ? 0 : language.hashCode());
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        result = prime * result + serverId;
        result = prime * result + (int) (systemIcon ^ (systemIcon >>> 32));
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        CrossUser other = (CrossUser) obj;
        if (allianceId != other.allianceId)
            return false;
        if (customIcon != other.customIcon)
            return false;
        if (iconBox != other.iconBox)
            return false;
        if (id != other.id)
            return false;
        if (kingdomMemberGid != other.kingdomMemberGid)
            return false;
        if (language != other.language)
            return false;
        if (name == null) {
            if (other.name != null)
                return false;
        } else if (!name.equals(other.name))
            return false;
        if (serverId != other.serverId)
            return false;
        if (systemIcon != other.systemIcon)
            return false;
        return true;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public int getIconBox() {
        return iconBox;
    }

    public void setIconBox(int iconBox) {
        this.iconBox = iconBox;
    }

}
