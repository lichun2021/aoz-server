package com.camelgames.doomsdayserver.messagepack.messages.view.minigame;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMiniGameTask extends MessageBase {

    @MessageField(name = "box_id")
    public int boxId;

    @MessageField(name = "s", comments = "0:未达标 1:可领奖 2:已领奖")
    public int status;
}
