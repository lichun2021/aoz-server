package com.camelgames.messages.view;

import com.camelgames.AOZCoinBuyType;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewReceiptResult extends MessageBase {
    @MessageField(name = "s_order")
    public String sourceOrderId;
    @MessageField(name = "g_order")
    public String gameOrderId;
    @MessageField(name = "item_id")
    public String itemId;
    @MessageField(name = "purchase_kind")
    public String purchaseKind;
    @MessageField(name = "status")
    public int status = 0; // 0:失败，1:成功, 2:订单已存在重复, 3沙盒，4非法

    @MessageField(name = "coin_buy")
    public AOZCoinBuyType coinBuy = AOZCoinBuyType.None;
    @MessageField(name = "record_amount", comments = "实际支付金额")
    public Double recordAmount;
    @MessageField(name = "userIdSha256")
    public String userIdSha256;
    @MessageField(name = "purchaseTime", comments = "实际支付时间")
    public Long purchaseTime;
    @MessageField(name = "uuid")
    public String uuid;
    @MessageField(name = "appAccountToken", comments = "苹果支付验单返回gameUUID参数")
    public String appAccountToken;
    @MessageField(name = "a_c", comments = "服务器已经消费订单")
    public Boolean alreadyConsume;
}
