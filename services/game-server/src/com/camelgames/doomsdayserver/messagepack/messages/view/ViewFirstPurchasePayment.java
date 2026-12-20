package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * AOZ 1.3.885 Official FirstPurchasePayment (f_p_b) for KaiDiNew (3100).
 * Matches PaymentConfigs:FromFirstPurchasePayment(mp) in client Lua.
 */
public class ViewFirstPurchasePayment extends MessageBase {

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "p_ch")
    public String paymentChannel;

    @MessageField(name = "pid")
    public String productId;

    @MessageField(name = "pr")
    public Float price;

    @MessageField(name = "t")
    public Integer type;

    @MessageField(name = "d")
    public Integer discount;

    @MessageField(name = "r")
    public List<Reward> rewards;

    @MessageField(name = "aoz_coin_p")
    public Integer aozCoinPrice;
}
