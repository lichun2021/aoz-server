package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewCatchFishRank extends MessageBase {
    @MessageField(name = "uid", comments = "玩家id")
    public Long userId;

    @MessageField(name = "sid", comments = "玩家所在server_id")
    public Integer serverId;

    @MessageField(name = "n", comments = "玩家名称")
    public String name;

    @MessageField(name = "a_s_n", comments = "联盟缩写名")
    public String allianceShortName;
    
    @MessageField(name = "a_n", comments = "联盟名字")
    public String allianceName;
    
    @MessageField(name = "icon", comments = "头像")
    public Long icon;
    
    @MessageField(name = "c_i", comments = "自定义头像")
    public Long customIcon;
    
    @MessageField(name = "i_b", comments = "头像框")
    public Integer iconBox;

    @MessageField(name = "r_i", comments = "排名")
    public Integer rankIndex;
    
    @MessageField(name = "s", comments="积分")
    public Integer score;
    
    @MessageField(name = "i_s", comments = "是否偷过")
    public Boolean isSteal = false;
}
