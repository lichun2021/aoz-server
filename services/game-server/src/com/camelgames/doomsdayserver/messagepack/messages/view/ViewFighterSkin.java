package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewFighterSkin extends MessageBase {

    @MessageField(name = "f_i")
    public long fighterId;

    @MessageField(name = "s_g")
    public int skinGid;

    @MessageField(name = "s_l")
    public int skinLevel;

}
