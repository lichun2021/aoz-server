package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * 礼包配置中免费领取的记录
 * 
 */
@CacheAnnotation(prefix = "pay_pf_r")
public class PaymentPackageFreeRecord extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 6405652364220615515L;
    long id;
    private long userId;
    String paymentChannel; // 充值渠道    
    int gid;
    int mojo;
    long createTime;
    long packageActivityId;
    int serverId;
    List<Reward> packageRewards;
    transient Object[] oldColumnValue;
    int itemMojo;
    int packageType;
    private int cityLevel;
    private int userLevel;
    private String actName = "";
    private String ip;
    private String deviceId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        gid = rs.getInt("gid");
        userId = rs.getLong("user_id");
        paymentChannel = rs.getString("payment_channel");
        mojo = rs.getInt("mojo");
        createTime = rs.getLong("create_time");
        packageActivityId = rs.getLong("package_activity");
        packageRewards = RewardUtil.from(rs.getString("package_rewards"));
        serverId = rs.getInt("server_id");
        itemMojo = rs.getInt("item_mojo");
        packageType = rs.getInt("package_type");
        this.cityLevel = rs.getInt("city_level");
        this.userLevel = rs.getInt("user_level");
        this.actName = rs.getString("act_name");
        this.ip = rs.getString("ip");
        this.deviceId = rs.getString("device_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "payment_channel", "gid", "mojo", "create_time", "package_activity", "package_rewards", "server_id", "item_mojo",
                "package_type", "city_level", "user_level", "act_name", "ip", "device_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, paymentChannel, gid, mojo, createTime, packageActivityId, RewardUtil.to(packageRewards), serverId, itemMojo,
                packageType, this.cityLevel, this.userLevel, this.actName, this.ip, this.deviceId };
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
    public String getEntryTableName() {
        return "payment_package_free_record";
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { id };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getMojo() {
        return mojo;
    }

    public void setMojo(int mojo) {
        this.mojo = mojo;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getPackageActivityId() {
        return packageActivityId;
    }

    public void setPackageActivityId(long packageActivityId) {
        this.packageActivityId = packageActivityId;
    }

    public List<Reward> getPackageRewards() {
        return packageRewards;
    }

    public void setPackageRewards(List<Reward> packageRewards) {
        this.packageRewards = packageRewards;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getItemMojo() {
        return itemMojo;
    }

    public void setItemMojo(int itemMojo) {
        this.itemMojo = itemMojo;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

    public int getUserLevel() {
        return userLevel;
    }

    public void setUserLevel(int userLevel) {
        this.userLevel = userLevel;
    }

    public String getActName() {
        return actName;
    }

    public void setActName(String actName) {
        this.actName = actName;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getPaymentChannel() {
        return paymentChannel;
    }

    public void setPaymentChannel(String paymentChannel) {
        this.paymentChannel = paymentChannel;
    }

    public int getPackageType() {
        return packageType;
    }

    public void setPackageType(int packageType) {
        this.packageType = packageType;
    }

}