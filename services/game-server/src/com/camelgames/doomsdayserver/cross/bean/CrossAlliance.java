package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "cross_a")
public class CrossAlliance extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "cross_alliance";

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
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "name", "short_name", "language", "flag", "custom_flag", "custom_flag_effect", "power", "server_id", "demolish", "member_count", "dismiss" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.name, this.shortName, this.language.id(), this.flag, this.customFlag, this.customFlagEffect, this.power, this.serverId, this.demolish, this.memberCount,
                this.dismiss };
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

    public String getShortName() {
        return shortName;
    }

    public GameLanguage getLanguage() {
        return language;
    }

    public String getFlag() {
        return flag;
    }

    public long getCustomFlag() {
        return customFlag;
    }

    public int getCustomFlagEffect() {
        return customFlagEffect;
    }

    public long getPower() {
        return power;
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

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public void setLanguage(GameLanguage language) {
        this.language = language;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public void setCustomFlag(long customFlag) {
        this.customFlag = customFlag;
    }

    public void setCustomFlagEffect(int customFlagEffect) {
        this.customFlagEffect = customFlagEffect;
    }

    public void setPower(long power) {
        this.power = power;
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

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + (int) (customFlag ^ (customFlag >>> 32));
        result = prime * result + customFlagEffect;
        result = prime * result + (demolish ? 1231 : 1237);
        result = prime * result + (dismiss ? 1231 : 1237);
        result = prime * result + ((flag == null) ? 0 : flag.hashCode());
        result = prime * result + (int) (id ^ (id >>> 32));
        result = prime * result + ((language == null) ? 0 : language.hashCode());
        result = prime * result + memberCount;
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        result = prime * result + (int) (power ^ (power >>> 32));
        result = prime * result + serverId;
        result = prime * result + ((shortName == null) ? 0 : shortName.hashCode());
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
        CrossAlliance other = (CrossAlliance) obj;
        if (customFlag != other.customFlag)
            return false;
        if (customFlagEffect != other.customFlagEffect)
            return false;
        if (demolish != other.demolish)
            return false;
        if (dismiss != other.dismiss)
            return false;
        if (flag == null) {
            if (other.flag != null)
                return false;
        } else if (!flag.equals(other.flag))
            return false;
        if (id != other.id)
            return false;
        if (language != other.language)
            return false;
        if (memberCount != other.memberCount)
            return false;
        if (name == null) {
            if (other.name != null)
                return false;
        } else if (!name.equals(other.name))
            return false;
        if (power != other.power)
            return false;
        if (serverId != other.serverId)
            return false;
        if (shortName == null) {
            if (other.shortName != null)
                return false;
        } else if (!shortName.equals(other.shortName))
            return false;
        return true;
    }

    public String getAllianceCustomFlagStr() {
        if (this.customFlag != AllianceInfo.NoCustomFlag) {
            int flagEffect = this.customFlagEffect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect : this.customFlagEffect;
            return this.flag + ";" + this.customFlag + "," + flagEffect;
        }
        return this.flag;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public String alliStr() {
        return "#" + this.serverId + "(" + this.shortName + ")" + this.name;
    }

}
