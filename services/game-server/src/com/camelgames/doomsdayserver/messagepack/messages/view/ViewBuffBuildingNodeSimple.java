package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBuffBuildingNodeSimple extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "x")
    public int x;
    @MessageField(name = "y")
    public int y;
    @MessageField(name = "ty")
    public int type;
    @MessageField(name = "lvl")
    public int level;
    @MessageField(name = "bu_ef_l")
    public List<ViewBuffBuildingEffect> buffBuildingEffectList;
    @MessageField(name = "co_l")
    public boolean isCountLimit = false;
}
