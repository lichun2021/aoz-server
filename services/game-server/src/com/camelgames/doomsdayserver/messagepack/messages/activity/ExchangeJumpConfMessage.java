package com.camelgames.doomsdayserver.messagepack.messages.activity;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ExchangeJumpConfMessage   extends MessageBase {
    @MessageField(name = "id", comments = "文本id索引")
    public int id;
    @MessageField(name = "jump", comments = "跳转目标")
    public int jump;
    @MessageField(name = "gid", comments = "道具gid")
    public int gid;
    @MessageField(name = "des", comments = "玩家本地化文字描述")
    public String description;
}
