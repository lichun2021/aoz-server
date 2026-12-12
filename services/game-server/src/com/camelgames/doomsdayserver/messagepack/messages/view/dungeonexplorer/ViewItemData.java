package com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * @ClassName ItemData
 * @BelongPackage com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer
 * @Description: 拾取类道具交互消息
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/28
 * @Version V1.1.0
 */
public class ViewItemData extends MessageBase {
    @MessageField(name = "t", comments = "类型：零件=1，医疗=2，道具=3，buff=4,宝箱=5，废品箱=6")
    public int type;

    @MessageField(name = "c", comments = "数目")
    public int count;

    @MessageField(name = "igid", comments = "物品的GID")
    public int itemGid;

    @MessageField(name = "lv", comments = "等级")
    public int level;

    @MessageField(name = "bd", comments = "buffData数据,仅仅用于地格展示使用，玩家数据中不带有这个数据")
    public List<ViewBuffData> cellBuffs;
    
    @MessageField(name = "r_c", comments = "刷新格子的消耗")
    public int refreshCost;

    @MessageField(name = "show_rate", comments = "展示骰子概率")
    public List<String> showRate;
}
