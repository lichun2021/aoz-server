package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceBountyMemberContribution extends MessageBase {
    @MessageField(name = "uid", comments = "玩家id")
    public long userId;
    
    @MessageField(name = "name", comments = "玩家名称")
    public String name;
    
    @MessageField(name = "idx", comments = "排行榜排名, 0起始")
    public int index;
    
    @MessageField(name = "b", comments = "贡献的赏金")
    public long bounty;
    
    @MessageField(name = "th", comments = "被点赞次数")
    public int thumbs;
    
    @MessageField(name = "can", comments = "能否给此玩家点赞")
    public boolean canThumb;
}
