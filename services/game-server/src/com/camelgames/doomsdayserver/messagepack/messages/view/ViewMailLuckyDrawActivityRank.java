package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailLuckyDrawActivityRank extends MessageBase {
    @MessageField(name = "rank")
    public int rank;

    @MessageField(name = "id")
    public long activityId;
}
