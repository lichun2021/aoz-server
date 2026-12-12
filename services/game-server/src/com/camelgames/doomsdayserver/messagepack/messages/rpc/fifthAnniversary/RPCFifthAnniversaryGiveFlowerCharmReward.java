package com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerCharmReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCFifthAnniversaryGiveFlowerCharmReward {

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerCharmReward)
    public static class Request extends RequestMessage {

        @MessageField(name = "l")
        public Integer level;
    }

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerCharmReward)
    public static class Response extends ResponseMessage {

        @MessageField(name = "m_s")
        public ViewGiveFlowerCharmReward viewCharmReward;

        @MessageField(name = "s_r")
        public List<Reward> showRewards;

        @MessageField(name = "t_s")
        public List<Integer> tips;

    }
}
