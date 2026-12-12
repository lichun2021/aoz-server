package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewKingdom extends MessageBase {

    @MessageField(name = "w_a")
    public ViewAlliance winAlliance;

    @MessageField(name = "k_i")
    public ViewUserSimple kingInfo;

    @MessageField(name = "k_n")
    public String kingdomName;

    @MessageField(name = "k_f")
    public Integer kingdomFlag;

}
