package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityCount;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityCrew;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityShow;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCQueryUnrivaledMonthlyActivity {

    @MessageAction(action = RPCAction.queryUnrivaledMonthlyActivity)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryUnrivaledMonthlyActivity)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s")
        public List<ViewUnrivaledMonthlyActivityShow> shows;

        @MessageField(name = "m_s")
        public int myScore;

        @MessageField(name = "m_r")
        public int myRank;

        @MessageField(name = "e_l")
        public int enhanceLevel;

        @MessageField(name = "i_h_u")
        public boolean isHeroUnlock;

        @MessageField(name = "i_r_c")
        public boolean isRewardComplete;

        @MessageField(name = "co")
        public ViewUnrivaledMonthlyActivityCount count;

        @MessageField(name = "cr")
        public ViewUnrivaledMonthlyActivityCrew crew;

        @MessageField(name = "u_h_g")
        public List<Integer> useHeroGids;

        @MessageField(name = "c_a_l")
        public Integer currentAccumulateScore;

        @MessageField(name = "t_a_l")
        public Integer totalAccumulateScore;

        @MessageField(name = "s_p")
        public Integer support3Price;

        @MessageField(name = "r_m_s")
        public Integer rankMinScore;

        @MessageField(name = "c_e_t")
        public Integer closeEnterTime;

        @MessageField(name = "ju")
        public Integer jump;

        @MessageField(name = "s_h")
        public List<Integer> showHeros;

        @MessageField(name = "ts")
        public List<Integer> tips;

        @MessageField(name = "tu", comments = "新手引导")
        public Integer tutorial;
    }
}
