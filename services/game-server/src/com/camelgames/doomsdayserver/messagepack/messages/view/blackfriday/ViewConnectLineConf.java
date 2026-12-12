package com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewConnectLineConf extends MessageBase {

    @MessageField(name = "l_id", comments = "线条Id")
    public int lineId;

    @MessageField(name = "s_c", comments = "线头的星星个数")
    public int starCount;

}