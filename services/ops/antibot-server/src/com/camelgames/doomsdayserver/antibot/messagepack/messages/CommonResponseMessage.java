package com.camelgames.doomsdayserver.antibot.messagepack.messages;

import com.camelgames.doomsdayserver.antibot.Time;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class CommonResponseMessage extends MessageBase {

    @MessageField(name = "srv_t")
    public Integer serverTimestamp;

    public CommonResponseMessage() {
        serverTimestamp = (int) (Time.nowLong() / 1000);
    }

}
