package com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;


public class RPCTakeActCollectionRwd {

    @MessageAction(action = RPCAction.takeActCollectionRwd, comments = "领奖")
    public static class Request extends RequestMessage {


        @MessageField(name="s_ty", comments = "子活动类型, 最终大奖可以没有此字段")
        public Integer subActType;

    }

    @MessageAction(action = RPCAction.takeActCollectionRwd, comments = "领奖")
    public static class Response extends ResponseMessage {

        @MessageField(name = "r", comments = "领取到的奖励")
        public List<Reward> rwds;

        @MessageField(name="r_s",comments = "剩余领奖的秒数")
        public Long remainTakeFreeRwdSeconds;

    }
}
