package com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;


public class RPCAcTakeCumuLoginRwd {

    @MessageAction(action = RPCAction.acTakeCumuLoginRwd, comments = "黑五累登-领奖")
    public static class Request extends RequestMessage {

        @MessageField(name = "t", comments = "类型:1:免费, 2:购买后领取")
        public int type;

    }

    @MessageAction(action = RPCAction.acTakeCumuLoginRwd, comments = "黑五暴击-领奖")
    public static class Response extends ResponseMessage {

        @MessageField(name = "r", comments = "领取到的奖励")
        public List<Reward> rwds;

        @MessageField(name="r_s",comments = "剩余领奖的秒数")
        public Integer remainTakeFreeRwdSeconds;

    }
}
