package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailNewLotteryTop10 extends MessageBase {
    @MessageField(name = "v", comments = "前10名的字符串，\n分隔")
    public String rankContent;
}
