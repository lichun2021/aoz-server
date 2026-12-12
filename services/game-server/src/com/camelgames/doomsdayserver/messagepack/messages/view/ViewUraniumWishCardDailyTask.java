package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUraniumWishCardDailyTask extends MessageBase {
    @MessageField(name = "day", comments = "day=0表示今天的免费奖励")
    public int day;
    @MessageField(name = "s")
    public int state;
    @MessageField(name = "c")
    public int count;
    @MessageField(name = "max_c")
    public int maxCount;
    @MessageField(name = "item_c", comments = "单次领取的保底数量")
    public int itemCount;
}
