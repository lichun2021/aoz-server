package com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * @ClassName BuffData
 * @BelongPackage com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer
 * @Description: 地牢探索buff数据
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/28
 * @Version V1.1.0
 */
public class ViewBuffData extends MessageBase {

    @MessageField(name = "g", comments = "物品id")
    public int gid;

    @MessageField(name = "l", comments = "等级")
    public int level;

    @MessageField(name = "t", comments = "buff类型")
    public int type;

    @MessageField(name = "n", comments = "当前buff数量")
    public int num;

    @MessageField(name = "ic", comments = "图标名")
    public String icon;

    @MessageField(name = "s_t", comments = "类型ID(底图)")
    public int showType;

    @MessageField(name = "w", comments = "品质")
    public int weight;

    @MessageField(name = "e", comments = "效果")
    public List<Integer> effect;


}
