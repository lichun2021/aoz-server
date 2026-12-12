package com.camelgames.doomsdayserver.payment.bean;

public class DouyinPaymentOrder {
    public int code = -1;
    public String message;
    public Boolean isOnline;
    public String gameOrderId;
    public String payType;
    public String status;
    public String extra;
    public String sourceOrderId;
    public Integer orderAmount;
    public Integer realAmount;

    @Override
    public String toString() {
        String ret = "code:" + code + ", message:" + message;
        if (isOnline != null) {
            ret += ", isOnline=" + isOnline;
        }
        if (gameOrderId != null) {
            ret += ", gameOrderId=" + gameOrderId;
        }
        if (payType != null) {
            ret += ", payType=" + payType;
        }
        if (status != null) {
            ret += ", status=" + status;
        }
        if (extra != null) {
            ret += ", extra=" + extra;
        }
        if (sourceOrderId != null) {
            ret += ", sourceOrderId=" + sourceOrderId;
        }
        if (orderAmount != null) {
            ret += ", orderAmount=" + orderAmount;
        }
        if (realAmount != null) {
            ret += ", realAmount=" + realAmount;
        }
        return ret;
    }
}
