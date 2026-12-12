package com.camelgames.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;

public class ViewUserAOZCoinLog extends MessageBase {
    @MessageField(name = "userId")
    public long userId;
    @MessageField(name = "aoz_coin")
    public int aozCoin;
    @MessageField(name = "free_aoz_coin")
    public int freeAOZCoin;
    @MessageField(name = "gm_aoz_coin")
    public int gmAOZCoin;
    @MessageField(name = "dateId")
    public int dateId;
    @MessageField(name = "createTime")
    public long createTime = Time.nowLong();
    @MessageField(name = "gameOrderId")
    public String gameOrderId = "";
    @MessageField(name = "serverId")
    public int serverId;
    @MessageField(name = "uuidStr")
    public String uuidStr = "";
    @MessageField(name = "refund_aoz_coin")
    public int refundAOZCoin;
    @MessageField(name = "refund_free_aoz_coin")
    public int refundFreeAOZCoin;
    @MessageField(name = "refund_gm_aoz_coin")
    public int refundGmAOZCoin;
}
