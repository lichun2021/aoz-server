package com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p1;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Collection (藏品系统) RPC Message Definitions.
 * Official action IDs: 971201 - 971209.
 */
public class RPCCollection {

    @MessageAction(action = RPCAction.recruitCollection)
    public static class RecruitRequest extends RequestMessage {
        @MessageField(name = "c")
        public Boolean commonRecruit;

        @MessageField(name = "m")
        public Boolean multiRecruit;
    }

    @MessageAction(action = RPCAction.recruitCollection)
    public static class RecruitResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.starUpCollection)
    public static class StarUpRequest extends RequestMessage {
        @MessageField(name = "c_gid")
        public Integer collectionGid;
    }

    @MessageAction(action = RPCAction.starUpCollection)
    public static class StarUpResponse extends ResponseMessage {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "st")
        public Integer star;

        @MessageField(name = "s_stage")
        public Integer starStage;
    }

    @MessageAction(action = RPCAction.selectCollectionWish)
    public static class SelectWishRequest extends RequestMessage {
        @MessageField(name = "w_gid")
        public Integer wishGid;
    }

    @MessageAction(action = RPCAction.selectCollectionWish)
    public static class SelectWishResponse extends ResponseMessage {
        @MessageField(name = "w_gid")
        public Integer wishGid;
    }

    @MessageAction(action = RPCAction.rewardCollectionWish)
    public static class RewardWishRequest extends RequestMessage {
        @MessageField(name = "w_gid")
        public Integer wishGid;
    }

    @MessageAction(action = RPCAction.rewardCollectionWish)
    public static class RewardWishResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "w_count")
        public Integer wishCount;
    }

    @MessageAction(action = RPCAction.selectCollectionSkin)
    public static class SelectSkinRequest extends RequestMessage {
        @MessageField(name = "w_t")
        public Integer warriorType;

        @MessageField(name = "s_gid")
        public Integer skinGid;

        @MessageField(name = "type")
        public Integer type;
    }

    @MessageAction(action = RPCAction.selectCollectionSkin)
    public static class SelectSkinResponse extends ResponseMessage {
        @MessageField(name = "w_t")
        public Integer warriorType;

        @MessageField(name = "s_gid")
        public Integer skinGid;
    }

    @MessageAction(action = RPCAction.setCollectionSkinInBattle)
    public static class SetSkinInBattleRequest extends RequestMessage {
        @MessageField(name = "w_t")
        public Integer warriorType;

        @MessageField(name = "s_gid")
        public Integer skinGid;

        @MessageField(name = "type")
        public Integer type;
    }

    @MessageAction(action = RPCAction.setCollectionSkinInBattle)
    public static class SetSkinInBattleResponse extends ResponseMessage {
        @MessageField(name = "w_t")
        public Integer warriorType;

        @MessageField(name = "s_gid")
        public Integer skinGid;
    }

    @MessageAction(action = RPCAction.shareCollection)
    public static class ShareRequest extends RequestMessage {
        @MessageField(name = "world")
        public Boolean world;

        @MessageField(name = "cgid")
        public Integer collectionGid;
    }

    @MessageAction(action = RPCAction.shareCollection)
    public static class ShareResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.limitRecruitCollection)
    public static class LimitRecruitRequest extends RequestMessage {
        @MessageField(name = "m")
        public Boolean multiRecruit;
    }

    @MessageAction(action = RPCAction.limitRecruitCollection)
    public static class LimitRecruitResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.limitRecruitInfo)
    public static class LimitRecruitInfoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.limitRecruitInfo)
    public static class LimitRecruitInfoResponse extends ResponseMessage {
        @MessageField(name = "open")
        public Boolean open;

        @MessageField(name = "et")
        public Long endTime;

        @MessageField(name = "ig")
        public Integer itemGid;

        @MessageField(name = "g")
        public Integer guaranteeCount;

        @MessageField(name = "gm")
        public Integer guaranteeMax;

        @MessageField(name = "item_count")
        public Integer itemCount;

        @MessageField(name = "info")
        public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Activities.ViewCollectionLimitRecruit info;
    }
}
