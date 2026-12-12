package com.camelgames.doomsdayserver.messagepack.messages.activity.threekingdom;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class HuntTreasureDataMessage extends MessageBase {
    @MessageField(name = "c_id", comments = "格子Id")
    public Integer cellId;

    @MessageField(name = "gid", comments = "奖励Id")
    public Integer gid;
    
    @MessageField(name = "lv", comments = "奖励等级,已经进行了-1操作和reward一样")
    public Integer level;
    
    @MessageField(name = "cnt", comments = "奖励个数")
    public Integer count;
}
