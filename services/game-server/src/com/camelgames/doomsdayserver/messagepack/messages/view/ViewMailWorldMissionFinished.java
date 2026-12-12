package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailWorldMissionFinished extends MessageBase {

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "ind")
    public Integer index;
    
    @MessageField(name = "tar")
    public Double target;

}
