package com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;


public class RPCAcTakeConnectStarRwd {

    @MessageAction(action = RPCAction.acTakeConnectStarRwd, comments = "黑五连线-领星星个数完成奖励")
    public static class Request extends RequestMessage {

        @MessageField(name = "n", comments = "领奖的星星个数的奖励")
        public Integer num;

    }

    @MessageAction(action = RPCAction.acTakeConnectStarRwd, comments = "黑五连线-领星星个数完成奖励")
    public static class Response extends ResponseMessage {
        @MessageField(name = "rds", comments = "对应奖励")
        public List<Reward> rwds;
    }
}
