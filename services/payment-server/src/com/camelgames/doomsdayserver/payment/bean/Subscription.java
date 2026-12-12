package com.camelgames.doomsdayserver.payment.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;

/*
 * purchase_token*/
public class Subscription {
    public static int check_status_failed = 2;
    public static int check_status_unknow = 0;
    public static int check_status_success = 1;
    private long userId;
    private String sourceOrderId;
    private String gameOrderId;
    private String currentOrderId;
    private long expiryTime;
    private long startTime;
    private boolean active;
    private String purchaseToken;
    private String productId;
    private String buyChannel;
    private String priceCurrencyCode;
    private long priceAmountMicros;
    private int checkStatus; // 0:检查出现问题(服务端不处理)，1：检查正常（服务端更新），2：异常，服务端设置为不无效
    // 0.用户取消了订阅 1.订阅被系统取消，例如由于计费问题 2.订阅被新订阅取代 3.订阅被开发者取消
    private int cancelReason=-1;

    //-1无状态， 0.付款等待中,1. 已收到付款,2.免费试用
    private int paymentState=-1;
    private int purchaseType; //0 测试账号
    private boolean autoRenewing;
    private String cancelSurveyResult;
    private String linkedPurchaseToken;
    private long syncTime;
    private int mainOrderState=0; //0正常,//-2,免费使用，-1 取消不计费
    private String newOrder;
    private float amount;
    private boolean cancelSync=false;
    // @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        sourceOrderId = rs.getString("source_order_id");
        gameOrderId = rs.getString("game_order_id");
        buyChannel = rs.getString("buy_channel");
        priceCurrencyCode = rs.getString("price_currency_code");
        priceAmountMicros = rs.getLong("price_amount_micros");
        startTime = rs.getLong("start_time");
        expiryTime = rs.getLong("expiry_time");       
        purchaseToken = rs.getString("purchase_token");
        productId = rs.getString("product_id");
        currentOrderId = rs.getString("current_order_id");
        active = rs.getBoolean("active");   
        paymentState = rs.getInt("payment_state");
        purchaseType = rs.getInt("purchase_type");
        cancelReason = rs.getInt("cancel_reason");       
        checkStatus = rs.getInt("check_status");
        autoRenewing = rs.getBoolean("auto_renewing");
        cancelSurveyResult = rs.getString("cancel_result");
        linkedPurchaseToken = rs.getString("linked_purchase_token");
        syncTime = rs.getLong("sync_time");
        mainOrderState = rs.getInt("main_order_state");
        amount = rs.getFloat("amount");
        newOrder = rs.getString("new_order");
        cancelSync = rs.getBoolean("cancel_sync");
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

    public long getExpiryTime() {
        return expiryTime;
    }

    public void setExpiryTime(long expiryTime) {
        this.expiryTime = expiryTime;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

  
    public String getPurchaseToken() {
        return purchaseToken;
    }

    public void setPurchaseToken(String purchaseToken) {
        this.purchaseToken = purchaseToken;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public static enum SubscriptionStatus implements GameEnum {

        active(0), inActive(1);

        static {
            IdEnum.check(SubscriptionStatus.class);
        }

        private final int id;

        private SubscriptionStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getBuyChannel() {
        return buyChannel;
    }

    public void setBuyChannel(String buyChannel) {
        this.buyChannel = buyChannel;
    }

    public int getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(int cancelReason) {
        this.cancelReason = cancelReason;
    }


    public static int getCheck_status_failed() {
        return check_status_failed;
    }

    public static void setCheck_status_failed(int check_status_failed) {
        Subscription.check_status_failed = check_status_failed;
    }

    public static int getCheck_status_unknow() {
        return check_status_unknow;
    }

    public static void setCheck_status_unknow(int check_status_unknow) {
        Subscription.check_status_unknow = check_status_unknow;
    }

    public static int getCheck_status_success() {
        return check_status_success;
    }

    public static void setCheck_status_success(int check_status_success) {
        Subscription.check_status_success = check_status_success;
    }

    public String getPriceCurrencyCode() {
        return priceCurrencyCode;
    }

    public void setPriceCurrencyCode(String priceCurrencyCode) {
        this.priceCurrencyCode = priceCurrencyCode;
    }

    public long getPriceAmountMicros() {
        return priceAmountMicros;
    }

    public void setPriceAmountMicros(long priceAmountMicros) {
        this.priceAmountMicros = priceAmountMicros;
    }

    public int getPaymentState() {
        return paymentState;
    }

    public void setPaymentState(int paymentState) {
        this.paymentState = paymentState;
    }

    public int getPurchaseType() {
        return purchaseType;
    }

    public void setPurchaseType(int purchaseType) {
        this.purchaseType = purchaseType;
    }

 
    public String getCurrentOrderId() {
        return currentOrderId;
    }

    public void setCurrentOrderId(String currentOrderId) {
        this.currentOrderId = currentOrderId;
    }

    public int getCheckStatus() {
        return checkStatus;
    }

    public void setCheckStatus(int checkStatus) {
        this.checkStatus = checkStatus;
    }

    public boolean isAutoRenewing() {
        return autoRenewing;
    }

    public void setAutoRenewing(boolean autoRenewing) {
        this.autoRenewing = autoRenewing;
    }

    public String getCancelSurveyResult() {
        return cancelSurveyResult;
    }

    public void setCancelSurveyResult(String cancelSurveyResult) {
        this.cancelSurveyResult = cancelSurveyResult;
    }

    public String getLinkedPurchaseToken() {
        return linkedPurchaseToken;
    }

    public void setLinkedPurchaseToken(String linkedPurchaseToken) {
        this.linkedPurchaseToken = linkedPurchaseToken;
    }

    public int getMainOrderState() {
        return mainOrderState;
    }

    public void setMainOrderState(int mainOrderState) {
        this.mainOrderState = mainOrderState;
    }

    

    public long getSyncTime() {
        return syncTime;
    }

    public void setSyncTime(long syncTime) {
        this.syncTime = syncTime;
    }

    public String getNewOrder() {
        return newOrder;
    }

    public void setNewOrder(String newOrder) {
        this.newOrder = newOrder;
    }

    public float getAmount() {
        return amount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }

    public boolean isCancelSync() {
        return cancelSync;
    }

    public void setCancelSync(boolean cancelSync) {
        this.cancelSync = cancelSync;
    }

}
