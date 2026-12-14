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
 * AOZ 1.3.885 Cosmetic (万象华彩) RPC Message Definitions.
 * Official action IDs:
 *   60044 (CosmeticInfo)
 *   60045 (CosmeticClaimReward)
 *   60046 (CosmeticSwitchVisible)
 *   60047 (CosmeticWearProfileBg)
 */
public class RPCCosmetic {

    public static class ViewCosmeticModule extends MessageBase {
        @MessageField(name = "t")
        public Integer sourceType;

        @MessageField(name = "p")
        public Integer point;
    }

    public static class ViewStageReward extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "s_id")
        public Integer stageId;

        @MessageField(name = "p")
        public Integer point;

        @MessageField(name = "p2")
        public Integer point2;

        @MessageField(name = "s")
        public Integer state;

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "un")
        public Integer unlock;

        @MessageField(name = "nt")
        public Boolean newTip;

        @MessageField(name = "stip")
        public Boolean shineTip;

        @MessageField(name = "sr")
        public List<Reward> shineRewards;
    }

    public static class ViewCosmeticInfo extends MessageBase {
        @MessageField(name = "p")
        public Integer cosmeticPoint;

        @MessageField(name = "lv")
        public Integer cosmeticLevel;

        @MessageField(name = "visible")
        public Boolean visible;

        @MessageField(name = "red")
        public Boolean red;

        @MessageField(name = "mods")
        public List<ViewCosmeticModule> modules;

        @MessageField(name = "rwds")
        public List<ViewStageReward> rewards;
    }

    @MessageAction(action = RPCAction.cosmeticInfo)
    public static class InfoRequest extends RequestMessage {
        @MessageField(name = "uid")
        public Long uid;
    }

    @MessageAction(action = RPCAction.cosmeticInfo)
    public static class InfoResponse extends ResponseMessage {
        @MessageField(name = "info")
        public ViewCosmeticInfo info;

        @MessageField(name = "wearBg")
        public Integer wearBg;
    }

    @MessageAction(action = RPCAction.cosmeticClaimReward)
    public static class ClaimRewardRequest extends RequestMessage {
        @MessageField(name = "stage")
        public int stage;
    }

    @MessageAction(action = RPCAction.cosmeticClaimReward)
    public static class ClaimRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "stage")
        public List<ViewStageReward> stageList;
    }

    @MessageAction(action = RPCAction.cosmeticSwitchVisible)
    public static class SwitchVisibleRequest extends RequestMessage {
        @MessageField(name = "visible")
        public Boolean visible;
    }

    @MessageAction(action = RPCAction.cosmeticSwitchVisible)
    public static class SwitchVisibleResponse extends ResponseMessage {
        @MessageField(name = "info")
        public ViewCosmeticInfo info;
    }

    @MessageAction(action = RPCAction.cosmeticWearProfileBg)
    public static class WearProfileBgRequest extends RequestMessage {
        @MessageField(name = "gid")
        public int gid;
    }

    @MessageAction(action = RPCAction.cosmeticWearProfileBg)
    public static class WearProfileBgResponse extends ResponseMessage {
        @MessageField(name = "wearBg")
        public Integer wearBg;

        @MessageField(name = "info")
        public ViewCosmeticInfo info;
    }
}
