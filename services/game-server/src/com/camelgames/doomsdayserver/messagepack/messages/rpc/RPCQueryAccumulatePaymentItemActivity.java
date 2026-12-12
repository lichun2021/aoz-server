package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryAccumulatePaymentItemActivity {

    @MessageAction(action = RPCAction.queryAccumulatePaymentItemActivity)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public long id;
    }

    @MessageAction(action = RPCAction.queryAccumulatePaymentItemActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "tm")
        public Integer totalMojo;

        @MessageField(name = "tr_l")
        public List<Reward> takeRewardList;

        @MessageField(name = "rr_l")
        public List<Reward> remainRewardList;

        @MessageField(name = "p")
        public Integer proportion;

        @MessageField(name = "br_l")
        public List<Reward> baseRewardList; //充值达到proportion以后获赠的奖励

        @MessageField(name = "content")
        public String content;

        @MessageField(name = "p_i_l")
        public List<String> pageIconList;

        @MessageField(name = "m_c_l")
        public List<Integer> maxCountList;

    }

}
