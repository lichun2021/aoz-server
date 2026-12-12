package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewEWPrepareSkill extends MessageBase {

    @MessageField(name = "st")
    public Integer status;

    @MessageField(name = "s_g")
    public Integer skillGid;

    @MessageField(name = "l_c")
    public Integer leftCount;

    @MessageField(name = "t_l")
    public Integer timeLeft;
}
