package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCFightAllianceDailyBoss {

    @MessageAction(action = RPCAction.fightAllianceDailyBoss)
    public static class Request extends RequestMessage {
        @MessageField(name = "b_b_ss", comments = "nil,0:1-25boss 1:XX后开启终极巨兽 2:XX后结束终极巨兽")
        public Integer bigBossStatus;

        @MessageField(name = "ind")
        public Integer index;

        @MessageField(name = "k_c")
        public Integer killCount;

        @MessageField(name = "soldiers")
        public List<Integer> soldiers;

        @MessageField(name = "f_id")
        public Long fighterId;
    }

    @MessageAction(action = RPCAction.fightAllianceDailyBoss)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards; //所有整合的奖励

        @MessageField(name = "r_r") //随机奖励，每一次随机会向列表里面加入一个Reward对象
        public List<Reward> randomRewards;

        @MessageField(name = "d") //随机奖励的伤害值
        public Integer randomRewardDamage;

        @MessageField(name = "battle")
        public BattleData battle;
    }

}
