package com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * @ClassName ViewCellData
 * @BelongPackage com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer
 * @Description: 地图格子查看消息
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/28
 * @Version V1.1.0
 */
public class ViewCellData extends MessageBase {
    @MessageField(name = "x", comments = "地图格子x坐标")
    public int x;

    @MessageField(name = "y", comments = "地图格子y坐标")
    public int y;

    @MessageField(name = "ic", comments = "地图格子的iconId")
    public int floorIconId;

    @MessageField(name = "ty", comments = "地图格子类型")
    public int type;

    @MessageField(name = "cgid", comments = "当前地格物品的Gid,对应cellObject存储的数据库Gid")
    public int cellGid;

    @MessageField(name = "cgl", comments = "当前地格物品的Gid对应的等级,对应cellObject存储的数据库Gid的等级")
    public int cellGidLv;

    @MessageField(name = "m_d", comments = "怪物信息")
    public ViewMonsterData viewMonsterData;

    @MessageField(name = "s_d", comments = "商店信息")
    public ViewShopData viewShopData;

    @MessageField(name = "i_d", comments = "拾取道具信息")
    public ViewItemData viewItemData;

    @MessageField(name = "b_ef", comments = "建筑带着的效果值")
    public List<Integer> buildingEffects;

    @MessageField(name = "st", comments = "格子状态值")
    public byte state;


}
