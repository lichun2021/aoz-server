package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleShareReportSimple extends MessageBase {

    @MessageField(name = "rid")
    public Long reportId;

    @MessageField(name = "win")
    public Boolean win;

    @MessageField(name = "a_s")
    public String atkStr;

    @MessageField(name = "d_s")
    public String defStr;

}
