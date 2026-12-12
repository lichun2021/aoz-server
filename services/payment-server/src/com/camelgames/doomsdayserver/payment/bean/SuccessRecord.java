package com.camelgames.doomsdayserver.payment.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

public class SuccessRecord {
    long id;
    int serverId;
    String paymentChannel;
    String sourceOrderId;
    String gameOrderId;
    float amount;
    long userId;
    String userName;
    long createTime;
    int mojo;
    int freeMojo;
    int totalMojo;
    int itemMojo;
    int totalFreeMojo;
    String source;
    int refund;
    int refundTime;
    boolean redeem;
    int level; 
    int cityLevel; 
    String countryCode;
    String userChannel; 
    String rewards; 
    int gid; 
    

    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.serverId=rs.getInt("server_id");;
        this.paymentChannel = rs.getString("payment_channel");
        this.sourceOrderId = rs.getString("source_order_id");
        this.gameOrderId = rs.getString("game_order_id");
        this.amount = rs.getFloat("amount");
        this.userId=rs.getLong("user_id");
        this.userName=rs.getString("user_name");
        this.createTime=rs.getLong("create_time");
        this.mojo = rs.getInt("mojo");
        this.freeMojo = rs.getInt("free_mojo");
        this.totalMojo = rs.getInt("total_mojo");
        this.itemMojo = rs.getInt("item_mojo");
        this.totalFreeMojo = rs.getInt("total_free_mojo");
        this.source = rs.getString("source");
        this.refund = rs.getInt("refund");
        this.refundTime = rs.getInt("refund_time");
        this.redeem = rs.getBoolean("redeem");
        this.level = rs.getInt("level");
        this.cityLevel = rs.getInt("city_level");
        this.countryCode = rs.getString("country_code");
        this.userChannel = rs.getString("user_channel"); 
        this.rewards = rs.getString("rewards"); 
        this.gid = rs.getInt("gid"); 
       
    }


    public long getId() {
        return id;
    }


    public void setId(long id) {
        this.id = id;
    }


    public int getServerId() {
        return serverId;
    }


    public void setServerId(int serverId) {
        this.serverId = serverId;
    }


    public String getPaymentChannel() {
        return paymentChannel;
    }


    public void setPaymentChannel(String paymentChannel) {
        this.paymentChannel = paymentChannel;
    }


    public String getSourceOrderId() {
        return sourceOrderId;
    }


    public void setSourceOrderId(String sourceOrderId) {
        this.sourceOrderId = sourceOrderId;
    }


    public String getGameOrderId() {
        return gameOrderId;
    }


    public void setGameOrderId(String gameOrderId) {
        this.gameOrderId = gameOrderId;
    }


    public float getAmount() {
        return amount;
    }


    public void setAmount(float amount) {
        this.amount = amount;
    }


    public long getUserId() {
        return userId;
    }


    public void setUserId(long userId) {
        this.userId = userId;
    }


    public String getUserName() {
        return userName;
    }


    public void setUserName(String userName) {
        this.userName = userName;
    }


    public long getCreateTime() {
        return createTime;
    }


    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }


    public int getMojo() {
        return mojo;
    }


    public void setMojo(int mojo) {
        this.mojo = mojo;
    }


    public int getFreeMojo() {
        return freeMojo;
    }


    public void setFreeMojo(int freeMojo) {
        this.freeMojo = freeMojo;
    }


    public int getTotalMojo() {
        return totalMojo;
    }


    public void setTotalMojo(int totalMojo) {
        this.totalMojo = totalMojo;
    }


    public int getItemMojo() {
        return itemMojo;
    }


    public void setItemMojo(int itemMojo) {
        this.itemMojo = itemMojo;
    }


    public int getTotalFreeMojo() {
        return totalFreeMojo;
    }


    public void setTotalFreeMojo(int totalFreeMojo) {
        this.totalFreeMojo = totalFreeMojo;
    }


    public String getSource() {
        return source;
    }


    public void setSource(String source) {
        this.source = source;
    }


    public int getRefund() {
        return refund;
    }


    public void setRefund(int refund) {
        this.refund = refund;
    }


    public int getRefundTime() {
        return refundTime;
    }


    public void setRefundTime(int refundTime) {
        this.refundTime = refundTime;
    }


    public boolean isRedeem() {
        return redeem;
    }


    public void setRedeem(boolean redeem) {
        this.redeem = redeem;
    }


    public int getLevel() {
        return level;
    }


    public void setLevel(int level) {
        this.level = level;
    }


    public int getCityLevel() {
        return cityLevel;
    }


    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }


    public String getCountryCode() {
        return countryCode;
    }


    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }


    public String getUserChannel() {
        return userChannel;
    }


    public void setUserChannel(String userChannel) {
        this.userChannel = userChannel;
    }


    public String getRewards() {
        return rewards;
    }


    public void setRewards(String rewards) {
        this.rewards = rewards;
    }


    public int getGid() {
        return gid;
    }


    public void setGid(int gid) {
        this.gid = gid;
    }
    
    
}
