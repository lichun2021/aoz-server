package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import com.camelgames.doomsdayserver.utils.JsonUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "user_apps_flyer_conversion_data_")
public class UserAppsFlyerConversionData extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "user_apps_flyer_conversion_data";

    public static final int DEFAULT_LAND = 0;

    private long userId;
    private String media_source = "";
    private String campaign = "";
    private String campaign_id = "";
    private String adgroup = "";
    private String adgroup_id = "";
    private String conversion_data = ""; // 客户端传过来的json字符串

    transient Object[] oldColumnValue;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.media_source = rs.getString("media_source");
        this.campaign = rs.getString("campaign");
        this.campaign_id = rs.getString("campaign_id");
        this.adgroup = rs.getString("adgroup");
        this.adgroup_id = rs.getString("adgroup_id");
        this.conversion_data = rs.getString("conversion_data");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "media_source", "campaign", "campaign_id", "adgroup", "adgroup_id", "conversion_data" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.media_source, this.campaign, this.campaign_id, this.adgroup, this.adgroup_id, this.conversion_data };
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
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public void setData(String conversionData) {
        Map<String, String> m = JsonUtil.jsonStrToMap(conversion_data);
        this.media_source = m.getOrDefault("media_source", "");
        this.campaign = m.getOrDefault("campaign", "");
        this.campaign_id = m.getOrDefault("campaign_id", "");
        this.adgroup = m.getOrDefault("adgroup", "");
        this.adgroup_id = m.getOrDefault("adgroup_id", "");
        this.conversion_data = conversionData;
    }
    
    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

}
