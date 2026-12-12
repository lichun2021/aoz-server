package com.camelgames.doomsdayserver.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

//通过单点同步的appsflyer的数据
@CacheAnnotation(prefix = "user_info_af")
public class UserInfoAf extends EntryObject implements SqlObject {


    private static final long serialVersionUID = -171700556223807382L;

    public static final String EntryTableName = "user_info_af";

    private long userId;
    private int createTime;
    private String appsflyerDeviceId;
    private String mediaSource;
    private String platform;
    private String afChannel;
    private String agency;
    private String advertisingId;
    private String idfa;
    private boolean valid;
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.createTime = rs.getInt("create_time");
        this.appsflyerDeviceId = rs.getString("appsflyer_device_id");
        this.mediaSource = rs.getString("media_source");
        this.platform = rs.getString("platform");
        this.afChannel = rs.getString("af_channel");
        this.agency = rs.getString("agency");
        this.advertisingId = rs.getString("advertising_id");
        this.idfa = rs.getString("idfa");
        this.valid = rs.getBoolean("valid");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "create_time", "appsflyer_device_id", "media_source", "platform", "af_channel", "agency", "advertising_id", "idfa",
                "valid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.createTime, this.appsflyerDeviceId, this.mediaSource, this.platform, this.afChannel, this.agency,
                this.advertisingId, this.idfa, this.valid };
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
    public String getEntryTableName() {
        return EntryTableName;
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
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getIdfa() {
        return idfa;
    }

    public void setIdfa(String idfa) {
        this.idfa = idfa;
    }


    public int getCreateTime() {
        return createTime;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

    public String getAppsflyerDeviceId() {
        return appsflyerDeviceId;
    }

    public void setAppsflyerDeviceId(String appsflyerDeviceId) {
        this.appsflyerDeviceId = appsflyerDeviceId;
    }

    public String getMediaSource() {
        return mediaSource;
    }

    public void setMediaSource(String mediaSource) {
        this.mediaSource = mediaSource;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getAfChannel() {
        return afChannel;
    }

    public void setAfChannel(String afChannel) {
        this.afChannel = afChannel;
    }

    public String getAgency() {
        return agency;
    }

    public void setAgency(String agency) {
        this.agency = agency;
    }

    public String getAdvertisingId() {
        return advertisingId;
    }

    public void setAdvertisingId(String advertisingId) {
        this.advertisingId = advertisingId;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
