package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

/**
 * @ClassName RPCQueryDungeonExplorerAttackZombieMonsterRank
 * @Author: Yongcun Chen
 * @Desc: 攻击丧尸怪本期活动排行数据
 * @Date: 2022/1/28 12:02
 * @Version 2022@CamelGame
 */
public class RPCQueryDungeonExplorerAttackZombieMonsterRank {

    @MessageAction(action = RPCAction.queryDungeonExplorerAttackZombieMonsterRank)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryDungeonExplorerAttackZombieMonsterRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "u_r", comments = "当前查询用户的排名,没有排行位置时此值为-1")
        public Integer curUserRank;

        @MessageField(name = "r", comments = "用户排行数据")
        public List<ViewUserSimple> ranks = Lists.newArrayList();

        @MessageField(name = "u_m_r", comments = "历史最高的排名名次:当前查询用户的排名,没有排行位置时此值为-1")
        public Integer curMaxUserRank;

        @MessageField(name = "m_r", comments = "历史最高的用户排行数据")
        public List<ViewUserSimple> maxRanks = Lists.newArrayList();

        @MessageField(name = "z_m_f", comments = "地牢丧尸怪所处的层级")
        public Integer zombieMonsterInWhichFloor;

        @MessageField(name = "m_s", comments = "我的地牢丧尸怪进攻积分")
        public Integer myScore;

        @MessageField(name = "m_m_s", comments = "我的地牢丧尸怪进攻的最大积分")
        public Integer myMaxScore;
    }

}
