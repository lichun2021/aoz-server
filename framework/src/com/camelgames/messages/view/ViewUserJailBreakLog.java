package com.camelgames.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;

public class ViewUserJailBreakLog extends MessageBase {
    @MessageField(name = "userId")
    public long userId;
    @MessageField(name = "gid")
    public int gid;
    @MessageField(name = "createTime")
    public long createTime = Time.nowLong();
    @MessageField(name = "sourceOrderId")
    public String sourceOrderId = "";
    @MessageField(name = "gameOrderId")
    public String gameOrderId = "";
    @MessageField(name = "receipt")
    public String receipt = "";
    @MessageField(name = "productId")
    public String productId = "";
    @MessageField(name = "serverId")
    public int serverId;
    @MessageField(name = "uuidStr")
    public String uuidStr = "";
    @MessageField(name = "original_purchase_date")
    public String original_purchase_date;
    @MessageField(name = "quantity")
    public String quantity;
    @MessageField(name = "original_purchase_date_pst")
    public String original_purchase_date_pst;
    @MessageField(name = "product_id")
    public String product_id;
    @MessageField(name = "purchase_date_ms")
    public String purchase_date_ms;
    @MessageField(name = "purchase_date")
    public String purchase_date;
    @MessageField(name = "original_transaction_id")
    public String original_transaction_id;
    @MessageField(name = "in_app_ownership_type")
    public String in_app_ownership_type;
    @MessageField(name = "unique_identifier")
    public String unique_identifier;
    @MessageField(name = "original_purchase_date_ms")
    public String original_purchase_date_ms;
    @MessageField(name = "transaction_id")
    public String transaction_id;
    @MessageField(name = "unique_vendor_identifier")
    public String unique_vendor_identifier;
    @MessageField(name = "version_external_identifier")
    public String version_external_identifier;
    @MessageField(name = "item_id")
    public String item_id;
    @MessageField(name = "app_item_id")
    public String app_item_id;
    @MessageField(name = "purchase_date_pst")
    public String purchase_date_pst;
    @MessageField(name = "bvrs")
    public String bvrs;
    @MessageField(name = "is_trial_period")
    public String is_trial_period;
    @MessageField(name = "bid")
    public String bid;
    @MessageField(name = "is_in_intro_offer_period")
    public String is_in_intro_offer_period;
    @MessageField(name = "deviceId")
    public String deviceId;
    @MessageField(name = "uuid")
    public String uuid;
}
