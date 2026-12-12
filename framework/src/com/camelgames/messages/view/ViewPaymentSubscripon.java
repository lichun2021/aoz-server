package com.camelgames.messages.view;

import java.io.Serializable;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewPaymentSubscripon  extends MessageBase implements Serializable {

    private static final long serialVersionUID = 506639227146403466L;

    @MessageField(name = "user_id")
    public long userId;
    
    @MessageField(name = "source_order_id")
    public String sourceOrderId;
    
    @MessageField(name = "game_order_id")
    public String gameOrderId;
   
    @MessageField(name = "sub_order_id")
    public String subSourceOrderId;
    
    @MessageField(name = "expiry_time")
    public long expiryTime;
    
    @MessageField(name = "start_time")
    public long startTime;
    
    @MessageField(name = "active")
    public boolean active;
     
    @MessageField(name = "product_id")
    public String productId;
    
    @MessageField(name = "buy_channel")
    public String buyChannel;
      
    @MessageField(name = "linked_purchase_token")
    public String linkedPurchaseToken;
    
    @MessageField(name = "main_order_state")
    public int mainOrderState;
    
    @MessageField(name = "status")
    public int checkStatus; //0:检查出现问题(服务端不处理)，1：检查正常（服务端更新），2：异常，服务端设置为不无效
}