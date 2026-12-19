package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewDungeonExplorerBattleReport;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

/**
 * @Title: RPCFightDungeonMonster
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCFightDungeonMonster.java
 * @Description: 击杀地牢探索boss
 *
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date:  20-07-31
 */
public class RPCFightDungeonMonster {

    @MessageAction(action = RPCAction.fightDungeonExplorerMonster)
    public static class Request extends RequestMessage {
        @MessageField(name = "x", comments = "位于的格子的x")
        public Integer x;

        @MessageField(name = "y", comments = "位于的格子的y")
        public Integer y;

        @MessageField(name = "g", comments = "选择使用的道具Gid")
        public int gid;

        @MessageField(name = "l", comments = "选择使用的道具等级")
        public int level;

        @MessageField(name = "d", comments = "AOZ 1.3.885 客户端缓存的离线翻格操作列表(x*10000+y*100+status)")
        public List<Integer> cachedOps;
    }

    @MessageAction(action = RPCAction.fightDungeonExplorerMonster)
    public static class Response extends ResponseMessage {
        @MessageField(name = "battle")
        public BattleData battle;

        @MessageField(name = "n", comments = "获取的碎片数")
        public Integer winPartNum;

        @MessageField(name = "a_w", comments = "当场战斗结果输赢;true=赢,false=输")
        public Boolean attackerWin;
        @MessageField(name = "s_a", comments = "最后一层boss击杀后依然存在的标识")
        public Boolean stillAlive;

        @MessageField(name = "br", comments = "当前战报")
        public ViewDungeonExplorerBattleReport viewDungeonExplorerBattleReport;

        @MessageField(name = "a_z_m_r", comments = "攻击丧尸怪收获的奖励物品")
        public List<Reward> rewards;

        @MessageField(name = "c_r_n", comments = "当期的攻击丧尸怪的排名")
        public Integer curRankNum;

        @MessageField(name = "h_r_n", comments = "历史上的最高数值的排名")
        public Integer curHisRankNum;

        @MessageField(name = "a_z_m_d", comments = "攻击丧尸怪伤害值")
        public Integer attackZombieMonsterDamage;
    }

}
