package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliRaidReportSimple extends MessageBase {

    @MessageField(name = "g")
    public Integer group;

    @MessageField(name = "w")
    public Boolean win;

    @MessageField(name = "s")
    public Integer startTime;

    @MessageField(name = "d")
    public Integer duration;

    @MessageField(name = "pbid")
    public Long playBackId;

}
