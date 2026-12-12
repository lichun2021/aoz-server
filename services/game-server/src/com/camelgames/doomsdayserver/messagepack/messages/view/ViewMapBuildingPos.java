package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMapBuildingPos extends MessageBase {
    @MessageField(name = "gid", comments = "建筑gid")
    public int gid;

    @MessageField(name = "lv", comments = "建筑等级")
    public int level;

    @MessageField(name = "pos", comments = "同类型的位置列表,每一个int都是(x,y)组合而成的id")
    public List<Integer> posList;

}
