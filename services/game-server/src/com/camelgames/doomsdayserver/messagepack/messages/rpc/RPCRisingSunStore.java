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
 * AOZ 1.3.885 RisingSunStore (旭日商店) RPC Message Definitions.
 * Official action IDs:
 *   930340 (GroceryShopQueryInfo)
 *   930341 (GroceryShopTakeReward)
 *   930342 (GroceryShopRecordChange)
 */
public class RPCRisingSunStore {

    public static class ViewGroceryShopItem extends MessageBase {
        @MessageField(name = "g_ty")
        public Integer giftType;

        @MessageField(name = "g_id")
        public Integer giftId;

        @MessageField(name = "free")
        public Boolean isFree;

        @MessageField(name = "p_gid")
        public Integer payGid;

        @MessageField(name = "c_d")
        public Boolean claimed;

        @MessageField(name = "m_p")
        public Integer mojoPrice;

        @MessageField(name = "i_n")
        public Boolean isNew;

        @MessageField(name = "rf")
        public Boolean refunded;

        @MessageField(name = "re")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.groceryShopQueryInfo)
    public static class QueryInfoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.groceryShopQueryInfo)
    public static class QueryInfoResponse extends ResponseMessage {
        @MessageField(name = "n_p_c")
        public Boolean needChange;

        @MessageField(name = "g_s")
        public List<ViewGroceryShopItem> items;
    }

    @MessageAction(action = RPCAction.groceryShopTakeReward)
    public static class TakeRewardRequest extends RequestMessage {
        @MessageField(name = "g_t")
        public int giftType;

        @MessageField(name = "g_id")
        public int giftId;
    }

    @MessageAction(action = RPCAction.groceryShopTakeReward)
    public static class TakeRewardResponse extends ResponseMessage {
        @MessageField(name = "g_s")
        public List<ViewGroceryShopItem> items;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.groceryShopRecordChange)
    public static class RecordChangeRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.groceryShopRecordChange)
    public static class RecordChangeResponse extends ResponseMessage {
        @MessageField(name = "n_p_c")
        public Boolean needChange;
    }
}
