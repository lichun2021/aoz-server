package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPCBuyDungeonGoods
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCBuyDungeonGoods.java
 * @Description: 购买商店物品
 *
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date:  20-08-05
 */
public class RPCBuyDungeonGoods {

    @MessageAction(action = RPCAction.buyDungeonShopGoods)
    public static class Request extends RequestMessage {
        @MessageField(name = "x", comments = "位于的格子的x")
        public Integer x;

        @MessageField(name = "y", comments = "位于的格子的y")
        public Integer y;

        @MessageField(name = "g", comments = "玩家选择购买的物品Id")
        public int gid;

        @MessageField(name = "l", comments = "玩家选择购买的物品等级")
        public int level;

        @MessageField(name = "c", comments = "玩家选择购买个数")
        public int count;

        @MessageField(name = "d", comments = "AOZ 1.3.885 客户端缓存的离线翻格操作列表(x*10000+y*100+status)")
        public java.util.List<Integer> cachedOps;
    }

    @MessageAction(action = RPCAction.buyDungeonShopGoods)
    public static class Response extends ResponseMessage {

    }

}
