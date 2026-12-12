package com.camelgames.doomsdayserver.messagepack.messages.activity.threekingdom;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class HuntTreasureExchangeDataMessage extends MessageBase {
    @MessageField(name = "n", comments = "序列id")
    public Integer number;

    @MessageField(name = "ex_id", comments = "兑换道具Id")
    public Integer exchangeItemId;
    
    @MessageField(name = "ex_n", comments = "每一个兑换额度要求")
    public Integer exchangeNumber;
    
    @MessageField(name = "ex_l", comments = "兑换限制")
    public Integer exchangeLimit;


    @MessageField(name = "ex_g", comments = "兑换获得的一次的个数")
    public Integer exchangeGet;

    @MessageField(name = "u_n", comments = "用户已经兑换获得个数")
    public Integer userNum;

}
