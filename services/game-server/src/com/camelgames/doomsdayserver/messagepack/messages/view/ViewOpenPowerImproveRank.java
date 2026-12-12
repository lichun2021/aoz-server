package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewOpenPowerImproveRank extends MessageBase {
    @MessageField(name = "user", comments = "user_id")
    public Long userId;
    
    @MessageField(name = "name", comments="玩家名称")
    public String name;
    
    @MessageField(name = "i", comments="头像")
    public Long icon;
    
    @MessageField(name = "c_i", comments="自定义头像")
    public Long customIcon;
    
    @MessageField(name = "i_b", comments="头像框")
    public Integer iconBox; 
    
    @MessageField(name = "a_s_n", comments = "联盟缩写名")
    public String allianceShortName;
    
    @MessageField(name = "cri", comments="通用排行榜排名")
    public Integer commonRankIndex;
    
    @MessageField(name = "crs", comments="通用排行榜积分")
    public Long commnRankScore;
}
