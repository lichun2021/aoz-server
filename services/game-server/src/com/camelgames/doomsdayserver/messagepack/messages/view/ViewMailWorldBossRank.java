package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailWorldBossRank extends MessageBase {
    @MessageField(name = "rank")
    public int rank;

    @MessageField(name = "num")
    public int activityNum;

    @MessageField(name = "type")
    public int activityType;

}
