package com.camelgames.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSuccessRecordFlameRefund extends MessageBase {
    @MessageField(name = "userId")
    public long userId;

    @MessageField(name = "serverId")
    public int serverId;

    @MessageField(name = "gameOrderId")
    public String gameOrderId = "";

    @MessageField(name = "sourceOrderId")
    public String sourceOrderId = "";

    @MessageField(name = "orderCreateTime")
    public long orderCreateTime;

    @MessageField(name = "orderRefundTime")
    public long orderRefundTime;

    @MessageField(name = "flame")
    public int flame;

    @MessageField(name = "amountNew")
    public float amountNew;
}
