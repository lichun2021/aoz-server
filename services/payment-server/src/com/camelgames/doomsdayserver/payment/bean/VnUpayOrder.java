package com.camelgames.doomsdayserver.payment.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * @Title: VnUpayOrder
 * @ClassName: com.camelgames.doomsdayserver.payment.bean.VnUpayOrder.java
 * @Description: 越南upay渠道向payserver下单数据
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-02-25
 */
@CacheAnnotation(prefix = "vn_upay_order")
public class VnUpayOrder extends EntryObject implements SqlObject {

    public static final transient String EntryTableName = "vn_upay_order";

    private long id;
    private long userId;
    // 价格的gid标识
    private int gid;
    private String paymentChannel;
    /**
     * 0: 创建时候初始化状态
     * <p>
     * 2： 支付成功状态
     * <p>
     * 3： 支付成功，并且是沙盒状态
     * <p>
     * 4： 同一个礼包，被多次购买状态（正常情况下只能购买一次)
     * <p>
     * 1:
     * 这个状态是属于0和2之间的中间状态，需要结合具体的情况来看，一般，如果这边订单在payment库的success_record里面存在的话，那么可以认为这笔订单是有效的
     * 后面我会想想怎么处理这个问题
     */
    private int status;
    private String otherStatus;
    private long createTime;
    private long callbackTime;
    private String feePointStr;
    private float amount;
    private int vnAmount;
    private String upayCallbackParams;
    transient Object[] oldColumnValue;

    public VnUpayOrder() {
    }

    public VnUpayOrder(long id, long userId, int gid, float amount, int vnAmount, String feePointStr, long createTime, int status) {
        this.id = id;
        this.userId = userId;
        this.gid = gid;
        this.amount = amount;
        this.vnAmount = vnAmount;
        this.feePointStr = feePointStr;
        this.status = status;
        this.createTime = createTime;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        gid = rs.getInt("gid");
        paymentChannel = rs.getString("payment_channel");
        status = rs.getInt("status");
        otherStatus = rs.getString("other_status");
        createTime = rs.getLong("create_time");
        callbackTime = rs.getLong("callback_time");
        amount = rs.getFloat("amount");
        vnAmount = rs.getInt("vn_amount");
        upayCallbackParams = rs.getString("upay_call_back_params");
        feePointStr = rs.getString("fee_point_str");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "gid", "payment_channel", "status", "other_status", "create_time", "callback_time", "fee_point_str", "amount",
                "vn_amount",
                "upay_call_back_params"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.userId, this.gid, this.paymentChannel, this.status, this.otherStatus, this.createTime, this.callbackTime, feePointStr
                , amount,
                vnAmount, upayCallbackParams};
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
        return new String[]{"id"};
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
        return new long[]{this.id};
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

    public long getCallbackTime() {
        return callbackTime;
    }

    public void setCallbackTime(long callbackTime) {
        this.callbackTime = callbackTime;
    }

    public String getPaymentChannel() {
        return paymentChannel;
    }


    public void setPaymentChannel(String channel) {
        this.paymentChannel = channel;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public float getAmount() {
        return amount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }

    public int getVnAmount() {
        return vnAmount;
    }

    public void setVnAmount(int vnAmount) {
        this.vnAmount = vnAmount;
    }

    public String getUpayCallbackParams() {
        return upayCallbackParams;
    }

    public void setUpayCallbackParams(String upayCallbackParams) {
        this.upayCallbackParams = upayCallbackParams;
    }

    public String getFeePointStr() {
        return feePointStr;
    }

    public void setFeePointStr(String feePointStr) {
        this.feePointStr = feePointStr;
    }

    public String getOtherStatus() {
        return otherStatus;
    }

    public void setOtherStatus(String otherStatus) {
        this.otherStatus = otherStatus;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }


}
