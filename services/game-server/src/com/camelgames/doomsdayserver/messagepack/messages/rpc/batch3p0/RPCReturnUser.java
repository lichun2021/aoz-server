package com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p0;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 ReturnUser / RecallUsers (老玩家回流) RPC Message Definitions.
 * Official action IDs: 971001 - 971003.
 */
public class RPCReturnUser {

    public static class ViewRecallRewards extends MessageBase {
        @MessageField(name = "re_n_r")
        public List<Reward> newRewards;

        @MessageField(name = "re_r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.returnUserAccept)
    public static class AcceptRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.returnUserAccept)
    public static class AcceptResponse extends ResponseMessage {
        @MessageField(name = "accepted")
        public Boolean accepted;

        @MessageField(name = "r_i")
        public Integer currentIndex;

        @MessageField(name = "c_r")
        public Boolean canGetReward;
    }

    @MessageAction(action = RPCAction.returnUserQueryInfo)
    public static class QueryRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.returnUserQueryInfo)
    public static class QueryResponse extends ResponseMessage {
        @MessageField(name = "r")
        public ViewRecallRewards rewards;

        @MessageField(name = "o_u_i")
        public Long oldUserId;

        @MessageField(name = "n_u_i")
        public Long newUserId;

        @MessageField(name = "r_i")
        public Integer currentIndex;

        @MessageField(name = "o_r_i")
        public Integer otherIndex;

        @MessageField(name = "n_u_s_i")
        public Integer newServerId;

        @MessageField(name = "o_u_s_i")
        public Integer oldServerId;

        @MessageField(name = "c_r")
        public Boolean canGetReward;

        @MessageField(name = "desc")
        public String desc;
    }

    @MessageAction(action = RPCAction.returnUserSignReward)
    public static class SignRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.returnUserSignReward)
    public static class SignRewardResponse extends ResponseMessage {
        @MessageField(name = "r_i")
        public Integer currentIndex;

        @MessageField(name = "c_r")
        public Boolean canGetReward;

        @MessageField(name = "rw")
        public List<Reward> grantedRewards;
    }
}
