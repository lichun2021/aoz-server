package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailNewLotteryBoxReward extends MessageBase {
    @MessageField(name="t", comments="邮件标题")
    public String title;
    
    @MessageField(name="c", comments="邮件内容")
    public String content;
}
