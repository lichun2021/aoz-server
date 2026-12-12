package com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewCellItem extends MessageBase {
    @MessageField(name = "x", comments = "地图格子x坐标")
    public int x;

    @MessageField(name = "y", comments = "地图格子y坐标")
    public int y;

    @MessageField(name = "i_s", comments = "地图个上面的reward对象")
    public List<Reward> items = new ArrayList<>();


}
