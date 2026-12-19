package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPCPickUpCellData
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCPickUpCellData.java
 * @Description: 本消息用于拾取无需钥匙就可以拾取的道具信息，包含buff的拾取
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-08-04
 */
public class RPCPickUpCellData {

    @MessageAction(action = RPCAction.pickupDungeonExplorerCellData)
    public static class Request extends RequestMessage {
        @MessageField(name = "x", comments = "位于的格子的x")
        public int x;

        @MessageField(name = "y", comments = "位于的格子的y")
        public int y;

        @MessageField(name = "m", comments = "是否使用黄金打开")
        public boolean useMojo;

        @MessageField(name = "b_g", comments = "拾取buff是选择的buffGid")
        public int buffGid;

        @MessageField(name = "b_lv", comments = "拾取buff是选择的buffLevel")
        public int buffLevel;


        @MessageField(name = "c_g", comments = "拾取可选择的物品Gid（buff/medical）")
        public int chooseGid;

        @MessageField(name = "c_lv", comments = "拾取可选择的物品Gid（buff/medical）")
        public int chooseLv;

        @MessageField(name = "d", comments = "AOZ 1.3.885 客户端缓存的离线翻格操作列表(x*10000+y*100+status)")
        public List<Integer> cachedOps;

    }

    @MessageAction(action = RPCAction.pickupDungeonExplorerCellData)
    public static class Response extends ResponseMessage {

        @MessageField(name = "rs", comments = "当场返回数据的reward数组")
        public List<Reward> result;
        @MessageField(name = "part", comments = "获得的部件总数和本次拾取的数量")
        public List<Integer> pickupParts;
    }

}
