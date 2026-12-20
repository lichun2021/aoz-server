package com.camelgames.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewPaymentResult extends MessageBase {
    // Null for ordinary payments. True requires existing exact remote proof, no insert.
    @MessageField(name = "fund_verify_only")
    public Boolean verifyFundOnly;
    @MessageField(name = "purchase_kind")
    public String purchaseKind;

    @MessageField(name = "server_id")
    public Integer serverId;
    @MessageField(name = "payment_channel")
    public String paymentChannel;
    @MessageField(name = "payment_channel_taiqi")
    public String paymentChannelTaiqi;
    @MessageField(name = "source_order_id")
    public String sourceOrderId;
    @MessageField(name = "game_order_id")
    public String gameOrderId;
    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "amount")
    public Float currencyAmount;
    @MessageField(name = "user_id")
    public Long userId;
    @MessageField(name = "mojo")
    public Integer mojo;
    @MessageField(name = "free_mojo")
    public Integer freeMojo;
    @MessageField(name = "total_mojo")
    public Integer totalMojo;
    @MessageField(name = "total_free_mojo")
    public Integer totalFreeMojo;
    @MessageField(name = "create_time")
    public Long createTime;
    @MessageField(name = "user_name")
    public String userName;
    @MessageField(name = "level")
    public Integer level;
    @MessageField(name = "city_level")
    public Integer cityLevel;
    @MessageField(name = "country_code")
    public String countryCode;
    @MessageField(name = "user_channel")
    public String userChannel;
    @MessageField(name = "rewards")
    public List<Integer> rewards;
    @MessageField(name = "source")
    public String source;
    @MessageField(name = "redeem")
    public Boolean redeem;
    @MessageField(name = "itemMojo")
    public Integer itemMojo;
    @MessageField(name = "d_c", comments = "显示货币")
    public String displayCurrency;
    @MessageField(name = "record_aoz_coin", comments = "礼包付费代币")
    public Integer recordAOZCoin;
    @MessageField(name = "record_free_aoz_coin", comments = "礼包免费代币")
    public Integer recordFreeAOZCoin;
    @MessageField(name = "record_gm_aoz_coin", comments = "礼包GM代币")
    public Integer recordGmAOZCoin;
    @MessageField(name = "user_aoz_coin", comments = "玩家免费代币")
    public Integer userAOZCoin;
    @MessageField(name = "user_free_aoz_coin", comments = "玩家免费代币")
    public Integer userFreeAOZCoin;
    @MessageField(name = "user_gm_aoz_coin", comments = "玩家GM代币")
    public Integer userGmAOZCoin;
    @MessageField(name = "amount_new")
    public Float currencyAmountNew;
    @MessageField(name = "c_t", comments = "显示货币币种")
    public String displayCurrencyType;
    @MessageField(name = "c_a", comments = "显示货币金额")
    public Float displayCurrencyAmount;
}
