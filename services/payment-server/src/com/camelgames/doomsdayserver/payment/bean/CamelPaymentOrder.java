package com.camelgames.doomsdayserver.payment.bean;

import java.util.Map;

public class CamelPaymentOrder {
    public String transaction_id;
    public int notificationType;;
    public long userId;
    public String currency;
    public double amount;
    public double currencyAmount;
    public  String itemId;
    public String source;
    public long flame;
    public long freeFlame;
    public boolean sandBox;
    public int paymentType;
    public long timestamp;
    public Double recordAmount;
    public String invitationCode;
    public void fromMap(Map<String,Object> map) {
        transaction_id = (String)map.get("transaction_id");//订单ID
        notificationType = (Integer)map.get("notification_type"); //通知类型0=success,1=cancel,2=refund
        userId = Long.parseLong(map.get("user_id").toString());
        currency = (String)map.get("currency");//货币类型USD,RMB
        amount = Double.parseDouble(map.get("amount").toString());//订单金额USD
        currencyAmount = Double.parseDouble(map.get("currency_amount").toString());//对应的货币类型金额
        itemId = (String)map.get("item_id");//订单的itemID,这里是gid
        source = (String)map.get("source");//固定值 camel_pay
        flame = Integer.parseInt(map.get("flame").toString());//代币数量
        freeFlame = Integer.parseInt(map.get("free_flame").toString());//免费代币数量
        sandBox = Boolean.parseBoolean(map.get("sand_box").toString());//是否是沙河账号
        paymentType = Integer.parseInt(map.get("payment_type").toString());//固定值 50
        timestamp  = Long.parseLong(map.get("timestamp").toString());//时间戳
        if (map.containsKey("record_amount")) {
            recordAmount = Double.parseDouble(map.get("record_amount").toString());
        }
        if (map.containsKey("invitation_code")) {
            invitationCode = map.get("invitation_code").toString();
        }
    };
    public enum CamelOrderStatus{
        SUCCESS,DATA_ERROR,USER_NOT_FOUND,NOTIFICATION_SERVER_ERROR,INTERNAL_ERROR,GAMESERVER_ERROR
        
        
    }
}
