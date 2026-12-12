package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPrepare;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCEWTakePrepareReward {

    @MessageAction(action = RPCAction.ewTakePrepareReward)
    public static class Request extends RequestMessage {

        @MessageField(name = "t_id")
        public Integer taskId;
    }

    @MessageAction(action = RPCAction.ewTakePrepareReward)
    public static class Response extends ResponseMessage {

        @MessageField(name = "v_p")
        public ViewEWPrepare prepare;

        @MessageField(name = "s_r")
        public List<Reward> showReward = Lists.newArrayList();
    }

}
