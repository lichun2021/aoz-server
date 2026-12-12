package com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

/**
 * @ClassName ShopData
 * @BelongPackage com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer
 * @Description: 补给商店数据
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/28
 * @Version V1.1.0
 */
public class ViewShopData extends MessageBase {
    @MessageField(name="l", comments = "商店等级")
    public int level;

    @MessageField(name="gs", comments = "商店物品列表")
    public List<ViewDungeonShopItem> goods;
}
