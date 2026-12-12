package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailViceCityGift extends MessageBase {

    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "chief_name")
    public String chiefName;

}
