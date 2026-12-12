package com.camelgames.doomsdayserver.crossmine.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * 抢矿中心服务器的数据记录，每个游戏服务器会向中心服务器同步这个数据
 * 
 * @author ocean
 *
 */
@CacheAnnotation(prefix = "cross_mine_server_user_base")
public class CrossMineServerUserBase extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "cross_mine_user_base";

    private long userId;
    private String name;
    private long allianceId;
    private long sysIcon;
    private long cusIcon;
    private int serverId;
    private long updateTime;
    private int cityLevel;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.name = rs.getString("name");
        this.allianceId = rs.getLong("alliance_id");
        this.sysIcon = rs.getLong("sys_icon");
        this.cusIcon = rs.getLong("cus_icon");
        this.serverId = rs.getInt("server_id");
        this.updateTime = rs.getLong("update_time");
        this.cityLevel = rs.getInt("city_level");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "name", "alliance_id", "sys_icon", "cus_icon", "server_id", "update_time", "city_level" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.name, this.allianceId, this.sysIcon, this.cusIcon, this.serverId, this.updateTime, cityLevel };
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
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getSysIcon() {
        return sysIcon;
    }

    public void setSysIcon(long sysIcon) {
        this.sysIcon = sysIcon;
    }

    public long getCusIcon() {
        return cusIcon;
    }

    public void setCusIcon(long cusIcon) {
        this.cusIcon = cusIcon;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

}
