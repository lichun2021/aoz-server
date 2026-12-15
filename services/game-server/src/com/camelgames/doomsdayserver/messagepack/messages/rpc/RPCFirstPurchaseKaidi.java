package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Official KaiDiNew (3100 最佳拍档 凯蒂3日首充) RPC Definitions.
 * Official action IDs:
 *   730200 (QueryFirstPurchasePanel)
 *   730201 (TakeFirstPurchaseRwd)
 */
public class RPCFirstPurchaseKaidi {

    public static class ViewStageReward extends MessageBase {
        @MessageField(name = "s")
        public Integer status;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.queryFirstPurchasePanel)
    public static class QueryRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryFirstPurchasePanel)
    public static class QueryResponse extends ResponseMessage {
        @MessageField(name = "buy_status")
        public Integer buyStatus;

        @MessageField(name = "rebate")
        public Integer rebate;

        @MessageField(name = "rewards")
        public List<ViewStageReward> rewards;
    }

    @MessageAction(action = RPCAction.takeFirstPurchaseRwd)
    public static class TakeRequest extends RequestMessage {
        @MessageField(name = "d")
        public int day;
    }

    @MessageAction(action = RPCAction.takeFirstPurchaseRwd)
    public static class TakeResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
    }
}
