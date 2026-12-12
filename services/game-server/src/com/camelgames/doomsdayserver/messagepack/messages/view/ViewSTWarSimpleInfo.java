package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSTWarSimpleInfo extends MessageBase {

    @MessageField(name = "server_id")
    public Integer serverId;

    @MessageField(name = "s_f")
    public Integer serverFlag;

    @MessageField(name = "kun")
    public String kingdomName;

    @MessageField(name = "score")
    public Long score;

}
