package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAuctionDeal extends MessageBase {
    @MessageField(name = "b_o")
    public int isBuyout;//是否一口价
    
    @MessageField(name = "d_p")
    public int dealPrice;
    
    @MessageField(name = "re")
    public List<Integer> rewards;
}
