package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewShareValleyNodePos extends MessageBase {

    @MessageField(name = "lv", comments = "服务器id")
    public int serverId;

    @MessageField(name = "n_id", comments = "nodeid")
    public int nodeId;

    @MessageField(name = "a_s_n", comments = "联盟简称")
    public String allianceShortName;
    
    @MessageField(name = "spy", comments = "是否侦查过")
    public int spy;
    
    @MessageField(name = "war_id")
    public long warId;

    @MessageField(name = "a_id", comments = "分享的联盟Id")
    public long alliId;
}
