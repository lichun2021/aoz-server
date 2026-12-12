package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCollectHeroAction;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCCollectHeroAction {

    @MessageAction(action = RPCAction.collectHeroAction)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.collectHeroAction)
    public static class Response extends ResponseMessage {
        @MessageField(name = "view_c_hero_r")
        public List<ViewCollectHeroAction> viewCollectHeroActionList;
        @MessageField(name = "act")
        public int actionProgress;
        @MessageField(name = "act_max")
        public int actionMax;
        @MessageField(name = "r_d")
        public String rewardDesc;
        @MessageField(name = "r")
        public List<Reward> rewards;
        @MessageField(name = "s")
        public int state;
    }
}
