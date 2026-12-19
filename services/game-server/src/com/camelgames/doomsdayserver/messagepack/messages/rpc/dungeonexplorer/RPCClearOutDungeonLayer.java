package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;


import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewBuffData;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewCellData;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewCellItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewItemData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPCClearOutDungeonLayer
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCClearOutDungeonLayer.java
 * @Description: 地牢扫荡消息
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-03-20
 */
public class RPCClearOutDungeonLayer {

    @MessageAction(action = RPCAction.clearOutLayer)
    public static class Request extends RequestMessage {
        @MessageField(name = "d", comments = "AOZ 1.3.885 客户端缓存的离线翻格操作列表(x*10000+y*100+status)")
        public List<Integer> cachedOps;
    }

    @MessageAction(action = RPCAction.clearOutLayer)
    public static class Response extends ResponseMessage {

        @MessageField(name = "n", comments = "获取的碎片总数")
        public int winAllPartNum;

        @MessageField(name = "i_m_p", comments = "cellID与碎片数映射,为ID,part,id,part...")
        public List<Integer> cellIdMapPartNum;

        @MessageField(name = "l", comments = "当前地宫层级")
        public int layer;

        @MessageField(name = "cca", comments = "是不是可以花钱治疗伤兵")
        public boolean canCureArmy;

        @MessageField(name = "c_t", comments = "花钱治疗伤兵次数")
        public int cureTimes;

        @MessageField(name = "cd", comments = "地宫探索的所有格子的数据")
        public List<ViewCellData> blockData;

        @MessageField(name = "ls", comments = "当前存活兵种情况")
        public List<Integer> livingSoldiers;

        @MessageField(name = "wd", comments = "受伤兵种情况")
        public List<Integer> woundSoldiers;

        @MessageField(name = "id", comments = "玩家道具情况")
        public List<ViewItemData> userDungeonItems;

        @MessageField(name = "bd", comments = "玩家永久buff数据")
        public List<ViewBuffData> userDungeonBuffs;

        @MessageField(name = "u_m_c", comments = "本次活动玩家使用黄金开箱子的次数")
        public int useMojoOpenBoxCount;

        @MessageField(name = "st", comments = "当前格子状态")
        public byte state;

        @MessageField(name = "i_l", comments = "玩家获取游戏道具的itemLog")
        public List<Reward> itemLog;

        @MessageField(name = "c_e", comments = "是否可以进入下一层, true:可以")
        public boolean canEnter;

        @MessageField(name = "o_all", comments = "是否全都可见, true:可以")
        public boolean isAllOpen;

        @MessageField(name = "fal", comments = "是不是达到了最后一层了")
        public boolean isFinalLayer;

        @MessageField(name = "c_o", comments = "可否扫荡")
        public boolean canCleanOut;

        @MessageField(name = "a_c_i_s", comments = "扫荡自动拾取的活动物品对象")
        public List<ViewCellItem> actCellItems;

        @MessageField(name = "n_c_i_s", comments = "扫荡自动拾取的普通道具对象列表")
        public List<ViewCellItem> normalCellItems;
    }
}
