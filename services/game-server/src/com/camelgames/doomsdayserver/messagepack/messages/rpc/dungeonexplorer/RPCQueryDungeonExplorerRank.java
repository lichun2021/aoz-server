package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewDungeonExplorerRank;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

/**
 * @Title: RPCQueryDungeonExplorerRank
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCQueryDungeonExplorerRank.java
 * @Description: 查询地牢排行数据
 *
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date:  20-07-28
 */
public class RPCQueryDungeonExplorerRank {

    @MessageAction(action = RPCAction.queryDungeonExplorerRank)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryDungeonExplorerRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "u_r", comments = "当前查询用户的排名,没有排行位置时此值为-1")
        public int curUserRank;

        @MessageField(name = "cur_r")
        public ViewDungeonExplorerRank currentRank;

        @MessageField(name = "his_r")
        public List<ViewDungeonExplorerRank> historyRanks = Lists.newArrayList();
    }

}
