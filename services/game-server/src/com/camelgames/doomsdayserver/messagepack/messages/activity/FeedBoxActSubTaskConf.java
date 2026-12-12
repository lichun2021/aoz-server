package com.camelgames.doomsdayserver.messagepack.messages.activity;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class FeedBoxActSubTaskConf   extends MessageBase {
    @MessageField(name = "id")
    public int id;
    @MessageField(name = "jump", comments = "跳转目标")
    public int jump;
    @MessageField(name = "des", comments = "文字描述")
    public String description;
}
