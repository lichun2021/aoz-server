package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

public class RPCETActivityQueryInfo {

    @MessageAction(action = RPCAction.etActivityQueryInfo)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.etActivityQueryInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "chap_r", comments = "章节通关奖励")
        public List<ViewStageReward> stageRewards;
        @MessageField(name = "m")
        public List<Integer> mapIds;
        @MessageField(name = "psd")
        public List<Integer> passed = Lists.newArrayList();
        @MessageField(name = "s")
        public Integer currentStageId;
        @MessageField(name = "items")
        public List<Reward> items = Lists.newArrayList();
        @MessageField(name = "soldiers")
        public List<Integer> soldiers;
        @MessageField(name = "wounded")
        public List<Integer> wounded;
        @MessageField(name = "b_l")
        public Integer battleLimit;
        @MessageField(name = "fct")
        public Integer finishCureTime;
        @MessageField(name = "mct")
        public Integer minCureTime;
        @MessageField(name = "sct")
        public Integer startCureTime;
        @MessageField(name = "eff")
        public List<Integer> effects;
        @MessageField(name = "heroSkills")
        public List<Integer> heroSkills;
        @MessageField(name = "t")
        public List<Integer> titanConfigGid; // titan等级技能组配置id
        @MessageField(name = "w")
        public Integer warplaneConfigGid; // 战机等级技能组配置id
        @MessageField(name = "boss")
        public List<ViewUserSimple> bossViews = new ArrayList<>();
        @MessageField(name = "tips")
        public List<Integer> tips;
        @MessageField(name = "guide")
        public Integer guide;
        @MessageField(name = "a_p")
        public Integer actionPower;
        @MessageField(name = "a_p_srt")
        public Integer startRecoveryTime;
        @MessageField(name = "a_p_cd")
        public Integer actionPowerCD;
        @MessageField(name = "gp")
        public Integer growthPreference;
        @MessageField(name = "pr")
        public int powerRateConf;
    }
}
