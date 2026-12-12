package com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleNode extends MessageBase {
    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "aid")
    public Long aid;

    @MessageField(name = "bid")
    public Long battleId;

    @MessageField(name = "troops")
    public List<ViewAlliBattleTroop> troops;

    // type,value 只会有一种buff
    @MessageField(name = "buff")
    public List<Double> buffs;

}
