package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewETBattleReport;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewEmergencyNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewEmergencyShop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCETChallengeNode {
    @MessageAction(action = RPCAction.etChallengeNode)
    public static class Request extends RequestMessage {
        @MessageField(name = "s")
        public int stageId;
        @MessageField(name = "n")
        public int nodeId;
        @MessageField(name = "gid")
        public Integer gid;
        @MessageField(name = "lv")
        public Integer level;
    }

    @MessageAction(action = RPCAction.etChallengeNode)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r_s", comments = "获得士兵数:扩编/治疗")
        public List<Integer> rewardSoldiers;

        @MessageField(name = "shop")
        public ViewEmergencyShop shop;
        @MessageField(name = "items")
        public List<Reward> items;
        @MessageField(name = "ln")
        public int lastNodeId;

        @MessageField(name = "ls")
        public int lastStageId;

        @MessageField(name = "ns")
        public List<ViewEmergencyNode> nodes = Lists.newArrayList();

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "t_c")
        public Integer titanConfigId;
        @MessageField(name = "t")
        public List<Integer> titanConfigGid; // titan等级技能组配置id

        @MessageField(name = "w_c")
        public Integer warplaneConfigId;
        @MessageField(name = "eff")
        public List<Integer> effects;
        @MessageField(name = "bf_g")
        public Integer buffGroupId;
        @MessageField(name = "bf_g_s")
        public List<Integer> buffGroupShow;
        @MessageField(name = "heroSkills")
        public List<Integer> heroSkills;
        @MessageField(name = "r_r")
        public List<Reward> randomEventRewards;
        @MessageField(name = "r_r_s", comments = "获得士兵数:扩编/治疗")
        public List<Integer> randomEventRewardSoldiers;

        @MessageField(name = "battle")
        public BattleData battle;
        @MessageField(name = "a_w", comments = "当场战斗结果输赢;true=赢,false=输")
        public Boolean attackerWin;
        @MessageField(name = "report")
        public ViewETBattleReport report;
        @MessageField(name = "soldiers")
        public List<Integer> soldiers;
        @MessageField(name = "wounded")
        public List<Integer> wounded;
        @MessageField(name = "fct")
        public Integer finishCureTime;
        @MessageField(name = "mct")
        public Integer minCureTime;
        @MessageField(name = "sct")
        public Integer startCureTime;
        @MessageField(name = "rand_e_t")
        public Integer randomEventType;
        @MessageField(name = "rand_e_t1")
        public String randomEventText1;
        @MessageField(name = "rand_e_t2")
        public String randomEventText2;
    }
}
