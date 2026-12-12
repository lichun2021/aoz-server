package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceBountyAlliance extends MessageBase {
    @MessageField(name = "sid", comments = "服务器id")
    public String serverId;
    
    @MessageField(name = "aid", comments = "联盟id")
    public long allianceId;
    
    @MessageField(name = "a_n", comments = "联盟名称")
    public String allianceName;
    
    @MessageField(name = "a_s_n", comments = "联盟缩写")
    public String allianceShortName;
    
    @MessageField(name = "a_f", comments = "联盟旗帜")
    public String allianceFlag;
    
    @MessageField(name = "c_n", comments = "盟主名")
    public String chiefName;
    
    @MessageField(name = "b", comments = "联盟赏金")
    public long bounty;
    
    public long lastUpdateTime;
}
