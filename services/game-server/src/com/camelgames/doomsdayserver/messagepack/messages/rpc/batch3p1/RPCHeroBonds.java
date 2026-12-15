package com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p1;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 HeroBonds (英雄羁绊) RPC Message Definitions.
 * Official action IDs: 970700 - 970701.
 */
public class RPCHeroBonds {

    public static class ViewStarHeroDetail extends MessageBase {
        @MessageField(name = "h_g")
        public Integer heroGid;

        @MessageField(name = "j_t")
        public Integer jumpType;

        @MessageField(name = "r_f")
        public Boolean requireFulfill;

        @MessageField(name = "r_s")
        public Integer requireStar;
    }

    @MessageAction(action = RPCAction.collectStarHeroPanel)
    public static class PanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.collectStarHeroPanel)
    public static class PanelResponse extends ResponseMessage {
        @MessageField(name = "r")
        public Boolean takeReward;

        @MessageField(name = "s_h_l")
        public List<ViewStarHeroDetail> starHeroList;

        @MessageField(name = "s_r")
        public List<Reward> showRewards;
    }

    @MessageAction(action = RPCAction.collectStarHeroTakeReward)
    public static class TakeRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.collectStarHeroTakeReward)
    public static class TakeRewardResponse extends ResponseMessage {
        @MessageField(name = "s_r")
        public List<Reward> showRewards;

        @MessageField(name = "r")
        public Boolean takeReward;
    }
}
