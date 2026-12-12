package com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleMarch extends MessageBase {
    @MessageField(name = "to")
    public Long toNode;

    @MessageField(name = "from")
    public Long fromNode;

    @MessageField(name = "tot")
    public Integer toTime;

    @MessageField(name = "edt")
    public Integer endMarchTime;

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "user")
    public ViewAlliBattleUser user;

    @MessageField(name = "f_d")
    public List<Integer> soldiers;

    @MessageField(name = "tl")
    public int tl;

    @MessageField(name = "wdr")
    public Boolean withdraw;

    // type,value,type,value
    @MessageField(name = "buffs")
    public List<Double> buffs;

}
