package com.camelgames.doomsdayserver.messagepack.messages.view.emergency;

import com.camelgames.doomsdayserver.configs.TrailShopConf.TrailShopGoods;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewEmergencyShop extends MessageBase {
    @MessageField(name = "s")
    public int stageId;
    @MessageField(name = "n")
    public int nodeId;
    @MessageField(name = "g")
    public List<TrailShopGoods> goods;
}
