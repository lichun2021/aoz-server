package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceBountyCrossStarUserRank extends MessageBase {
    @MessageField(name = "uid", comments = "玩家id")
    public Long userId;
    
    @MessageField(name = "sid", comments = "玩家所在server_id的字符串, CN服以C开头")
    public String serverId;
    
    @MessageField(name = "name", comments="玩家名称")
    public String name;
    
    @MessageField(name = "i", comments="头像")
    public long icon;
    
    @MessageField(name = "c_i", comments="自定义头像")
    public long customIcon;
    
    @MessageField(name = "i_b", comments="头像框")
    public int iconBox; 
    
    @MessageField(name = "a_n", comments="联盟名称")
    public String allianceName;
    
    @MessageField(name = "a_s_n", comments = "联盟缩写名")
    public String allianceShortName;
    
    @MessageField(name = "cri", comments="通用排行榜排名")
    public Integer commonRankIndex;
    
    @MessageField(name = "crs", comments="通用排行榜积分")
    public Long commnRankScore;

    @MessageField(name="l_u_t", comments = "最后更新时间")
    public Integer lastUpdateTime =0;
}
