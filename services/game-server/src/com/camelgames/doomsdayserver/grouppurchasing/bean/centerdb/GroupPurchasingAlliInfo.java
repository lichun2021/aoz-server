package com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "group_purchasing_alli_info_")
public class GroupPurchasingAlliInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "group_purchasing_alli_info";

    protected long id;
    protected String name;
    protected String shortName;
    protected GameLanguage language;
    protected String flag;
    protected long customFlag;
    protected int customFlagEffect;
    protected long power;
    protected int serverId;
    protected boolean demolish;
    protected int memberCount;
    protected boolean dismiss;
    protected List<Long> familys = Lists.newArrayList();

    private transient Object[] oldColumnValue;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.name = rs.getString("name");
        this.shortName = rs.getString("short_name");
        this.language = IdEnum.get(GameLanguage.class, rs.getInt("language"));
        this.flag = rs.getString("flag");
        this.customFlag = rs.getLong("custom_flag");
        this.customFlagEffect = rs.getInt("custom_flag_effect");
        this.power = rs.getLong("power");
        this.serverId = rs.getInt("server_id");
        this.demolish = rs.getBoolean("demolish");
        this.memberCount = rs.getInt("member_count");
        this.dismiss = rs.getBoolean("dismiss");
        this.familys = GameUtility.convertStringToList(rs.getString("familys"), Long.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "name", "short_name", "language", "flag", "custom_flag", "custom_flag_effect",
                "power", "server_id", "demolish", "member_count", "dismiss", "familys" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.name, this.shortName, this.language.id(), this.flag, this.customFlag,
                this.customFlagEffect, this.power, this.serverId, this.demolish, this.memberCount, this.dismiss,
                GameUtility.convertListToString(this.familys) };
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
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
        return OwnerType.Alliance;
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

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public GameLanguage getLanguage() {
        return language;
    }

    public void setLanguage(GameLanguage language) {
        this.language = language;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public long getCustomFlag() {
        return customFlag;
    }

    public void setCustomFlag(long customFlag) {
        this.customFlag = customFlag;
    }

    public int getCustomFlagEffect() {
        return customFlagEffect;
    }

    public void setCustomFlagEffect(int customFlagEffect) {
        this.customFlagEffect = customFlagEffect;
    }

    public long getPower() {
        return power;
    }

    public void setPower(long power) {
        this.power = power;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public boolean isDemolish() {
        return demolish;
    }

    public void setDemolish(boolean demolish) {
        this.demolish = demolish;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public boolean isDismiss() {
        return dismiss;
    }

    public void setDismiss(boolean dismiss) {
        this.dismiss = dismiss;
    }

    public List<Long> getFamilys() {
        return familys;
    }

    public void setFamilys(List<Long> familys) {
        this.familys = familys;
    }
    
    public String getAllianceCustomFlagStr() {
        if (this.customFlag != AllianceInfo.NoCustomFlag) {
            int flagEffect = this.customFlagEffect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect : this.customFlagEffect;
            return this.flag + ";" + this.customFlag + "," + flagEffect;
        }
        return this.flag;
    }
    
    public void fillData(ViewLegendAlliInfo view) {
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
        this.familys = view.familys;
    }

}
