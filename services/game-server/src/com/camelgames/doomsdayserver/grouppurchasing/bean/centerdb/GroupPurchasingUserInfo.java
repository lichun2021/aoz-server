package com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "group_purchasing_user_info_")
public class GroupPurchasingUserInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "group_purchasing_user_info";

    private long id;
    private String name;
    private GameLanguage language = GameLanguage.en_US;
    private long allianceId;
    private long systemIcon = -1l;
    private long customIcon = -1l;
    private int serverId;
    private int kingdomMemberGid;
    private int power;
    private int userLevel;
    private int allianceRank = ConstantConfig.alliance_member_rank1;
    private int iconBox;
    private int cityLevel;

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
        this.power = rs.getInt("power");
        this.userLevel = rs.getInt("user_level");
        this.allianceRank = rs.getInt("alliance_rank");
        this.iconBox = rs.getInt("icon_box");
        this.cityLevel = rs.getInt("city_level");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "name", "language", "alliance_id", "sys_icon", "cus_icon", "server_id",
                "kingdom_member_gid", "power", "user_level", "alliance_rank", "icon_box", "city_level" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.name, this.language.id(), this.allianceId, this.systemIcon, this.customIcon,
                this.serverId, this.kingdomMemberGid, this.power, this.userLevel, this.allianceRank, this.iconBox,
                this.cityLevel };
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "power" };
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public GameLanguage getLanguage() {
        return language;
    }

    public void setLanguage(GameLanguage language) {
        this.language = language;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getSystemIcon() {
        return systemIcon;
    }

    public void setSystemIcon(long systemIcon) {
        this.systemIcon = systemIcon;
    }

    public long getCustomIcon() {
        return customIcon;
    }

    public void setCustomIcon(long customIcon) {
        this.customIcon = customIcon;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getKingdomMemberGid() {
        return kingdomMemberGid;
    }

    public void setKingdomMemberGid(int kingdomMemberGid) {
        this.kingdomMemberGid = kingdomMemberGid;
    }

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public int getUserLevel() {
        return userLevel;
    }

    public void setUserLevel(int userLevel) {
        this.userLevel = userLevel;
    }

    public int getAllianceRank() {
        return allianceRank;
    }

    public void setAllianceRank(int allianceRank) {
        this.allianceRank = allianceRank;
    }

    public int getIconBox() {
        return iconBox;
    }

    public void setIconBox(int iconBox) {
        this.iconBox = iconBox;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

    public boolean hasAlliance() {
        return this.allianceId != AllianceInfo.NO_ALLIANCE;
    }

    public boolean isNpc() {
        return id == UserInfo.NPC_USER;
    }

    public void fill(ViewLegendUserInfo view) {
        this.id = view.id;
        this.name = view.name;
        this.language = IdEnum.get(GameLanguage.class, view.language);
        this.allianceId = view.allianceId;
        this.systemIcon = view.systemIcon;
        this.customIcon = view.customIcon;
        this.serverId = view.serverId;
        this.kingdomMemberGid = view.kingdomMemberGid;
        this.power = view.power;
        this.userLevel = view.userLevel;
        this.allianceRank = view.allianceRank;
        this.iconBox = view.iconBox;
        this.cityLevel = view.cityLevel;
    }

}
