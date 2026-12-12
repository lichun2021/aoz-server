package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewResourceNodeSimple extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "x")
    public int x;
    @MessageField(name = "y")
    public int y;
    @MessageField(name = "ty")
    public int type;
    @MessageField(name = "s", comments = "排序数值:mapAdvanceFoodMine:1,mapAdvanceOilMine:2,mapAdvanceIronMine:3,mapAdvanceRareEarthMine:4,mapAdvanceMojoMine:5," +
            "默认:0")
    public int sortValue;
    @MessageField(name = "cu")
    public int curUserNum;
    @MessageField(name = "mu")
    public int maxUserNum;
    @MessageField(name = "lvl")
    public int level;
    @MessageField(name = "l_c")
    public Integer leftCount;
    @MessageField(name = "r_t")
    public Integer recoverTime;
    @MessageField(name = "d")
    public Integer distince;
    @MessageField(name = "et")
    public Integer expireTime;

}
