package com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleTroop extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "user")
    public ViewAlliBattleUser user;
    @MessageField(name = "slds")
    public List<Integer> soldiers;

    //type,value,type,value
    @MessageField(name = "buffs")
    public List<Double> buffs;

}
