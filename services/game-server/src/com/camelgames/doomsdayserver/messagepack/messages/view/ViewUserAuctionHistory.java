package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewUserAuctionHistory extends MessageBase {

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "h_t")
    public Integer historyType;

    @MessageField(name = "r")
    public List<Integer> rewards = Lists.newArrayList();

    @MessageField(name = "price")
    public Integer price;

    @MessageField(name = "curr_p")
    public Integer historyTime; //当前最高价

}
