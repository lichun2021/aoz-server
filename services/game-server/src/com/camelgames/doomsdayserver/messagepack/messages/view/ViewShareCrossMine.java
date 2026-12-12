package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewShareCrossMine extends MessageBase {

    @MessageField(name = "lv", comments = "铀矿等级")
    public int level;

    @MessageField(name = "id", comments = "矿的唯一id")
    public long nodeId;

    @MessageField(name = "d", comments = "矿的主人的描述,格式是 (serverId)(allianceName)name, 如果这个字段为空那么表示空矿")
    public String desc;
    
    @MessageField(name = "m_c", comments = "已经采矿的数量,空矿可以忽略")
    public int miningCount;
}
