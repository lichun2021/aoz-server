package com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleUser extends MessageBase {
    @MessageField(name = "nick")
    public String nick;
    @MessageField(name = "aid")
    public long allianceId;
    @MessageField(name = "id")
    public long userId;
    
    @MessageField(name = "cus_icon")
    public Long customIcon;
    
    @MessageField(name = "icon")
    public Long icon;
    
    @MessageField(name = "server_id")
    public Integer serverId;
    
    
    @MessageField(name = "kmgs")
    public Integer kingdomMemberGid; 

}
