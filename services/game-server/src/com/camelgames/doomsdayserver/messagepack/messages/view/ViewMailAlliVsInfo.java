package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAlliVsInfo extends MessageBase {

    @MessageField(name = "nt")
    public Integer noticeType;

    @MessageField(name = "n")
    public Integer warIndex;

    @MessageField(name = "w")
    public String winner;

    @MessageField(name = "min_s")
    public Integer minServer;

    @MessageField(name = "max_s")
    public Integer maxServer;

}
