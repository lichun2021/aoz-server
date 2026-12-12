package com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;
/**
 * @Title: ViewDungeonExplorerRank
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewDungeonExplorerRank.java
 * @Description: 当前排行内的玩家排行情况
 *
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date:  20-07-28
 */
public class ViewDungeonExplorerRank extends MessageBase {

    @MessageField(name = "p_id", comments = "期数id")
    public long periodId;

    @MessageField(name = "r",comments = "用户排行数据")
    public List<ViewUserSimple> ranks = Lists.newArrayList();
}
