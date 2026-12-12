package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAuctionGoldReturn extends MessageBase {
    @MessageField(name = "i_id")
    public long itemId;
    
    @MessageField(name = "d_gid")
    public int itemGid;
    
    @MessageField(name = "gold")
    public int gold;
    
    @MessageField(name = "a_r")
    public List<Integer> auctionRewards;
}
