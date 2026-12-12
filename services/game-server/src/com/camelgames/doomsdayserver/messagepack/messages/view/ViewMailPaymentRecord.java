package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailPaymentRecord extends MessageBase {
    @MessageField(name = "p_name")
    public String packageName;
    @MessageField(name = "p_type")
    public Integer paymentType;
    @MessageField(name = "mojo")
    public Integer mojo;
    @MessageField(name = "f_mojo")
    public Integer freeMojo;
    @MessageField(name = "wct")
    public Integer weekCardType;
    @MessageField(name = "aoz_coin")
    public Integer aozCoin;
}
