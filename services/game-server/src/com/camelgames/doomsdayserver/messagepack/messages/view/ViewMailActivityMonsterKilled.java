package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailActivityMonsterKilled extends MessageBase {
    
    @MessageField(name = "aid")
    public Long allianceId;
    
    
    @MessageField(name = "gid")
    public Integer gid;

}
