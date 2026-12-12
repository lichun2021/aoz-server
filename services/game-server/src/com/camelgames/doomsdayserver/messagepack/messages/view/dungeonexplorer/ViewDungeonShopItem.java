package com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * @ClassName ViewDungeonShopItem
 * @BelongPackage com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer
 * @Description: 商店道具item
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/8/1
 * @Version V1.1.0
 */
public class ViewDungeonShopItem extends MessageBase {
    @MessageField(name = "gid", comments = "物品ID")
    public Integer gid;
    @MessageField(name = "l", comments = "物品等级")
    public Integer level;
    @MessageField(name = "c", comments = "个数")
    public Integer count;
    @MessageField(name = "p", comments = "单价")
    public List<Double> prices;
    @MessageField(name = "t", comments = "可生效目标，为怪物的GIDS")
    public List<Integer> targets;
    @MessageField(name = "bn", comments = "已经购买数")
    public int buyNum;
    @MessageField(name = "d", comments = "折扣：30%的30")
    public int discount;
    @MessageField(name = "i", comments = "特殊icon")
    public String icon;
    @MessageField(name="a_e_n", comments = "每个商品含有的物品数目")
    public Integer actualEachNum;


}
