package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceTreasureRank extends MessageBase {  
    @MessageField(name="uid", comments="玩家id")
    public Long userId;
    
    @MessageField(name = "name", comments="玩家名称")
    public String name;
    
    @MessageField(name = "cri", comments="通用排行榜排名")
    public Integer commonRankIndex;
    
    @MessageField(name = "crs", comments="通用排行榜积分")
    public Long commnRankScore;
    
    @MessageField(name = "th", comments = "被点赞数")
    public Long thumbs;
    
    @MessageField(name = "st", comments = "今天能否对其点赞")
    public Boolean thumbStatus;
}
