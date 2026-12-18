package com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p2;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 TreasureDiggingGame / Dt (寻宝挖矿) RPC Message Definitions.
 * Official action IDs: 930200 - 930204, 930210.
 */
public class RPCDt {

    public static class ViewDtTreasure extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "t_id")
        public Integer typeId;

        @MessageField(name = "size")
        public List<Integer> size;

        @MessageField(name = "base_id")
        public Integer baseId;

        @MessageField(name = "res")
        public String res;

        @MessageField(name = "r")
        public Boolean isRotate;
    }

    public static class ViewDtMap extends MessageBase {
        @MessageField(name = "h")
        public Integer height;

        @MessageField(name = "w")
        public Integer width;

        @MessageField(name = "o_indexes")
        public List<Integer> openedIndexes;

        @MessageField(name = "o_t_cells")
        public List<ViewDtTreasure> treasures;
    }

    public static class ViewDtStageReward extends MessageBase {
        @MessageField(name = "s_id")
        public Integer stageId;

        @MessageField(name = "s")
        public Integer state;

        @MessageField(name = "nt")
        public Boolean isNew;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    public static class ViewDtTask extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "t")
        public Integer type;

        @MessageField(name = "desc")
        public String desc;

        @MessageField(name = "target")
        public Integer target;

        @MessageField(name = "c")
        public Integer current;

        @MessageField(name = "j_id")
        public Integer jumpId;

        @MessageField(name = "sts")
        public Integer state;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.dtQueryInfo)
    public static class QueryInfoRequest extends RequestMessage {
        @MessageField(name = "next_l")
        public Boolean nextLevel;
    }

    @MessageAction(action = RPCAction.dtQueryInfo)
    public static class QueryInfoResponse extends ResponseMessage {
        @MessageField(name = "level")
        public Integer level;

        @MessageField(name = "max_l")
        public Integer maxLevel;

        @MessageField(name = "pass")
        public Boolean pass;

        @MessageField(name = "g")
        public Boolean hadShowGuide;

        @MessageField(name = "hi")
        public List<Integer> helpConfig;

        @MessageField(name = "map")
        public ViewDtMap map;

        @MessageField(name = "tasks")
        public ViewDtTask tasks;

        @MessageField(name = "task_tip")
        public Boolean taskTip;

        @MessageField(name = "stage_reward")
        public List<ViewDtStageReward> stageRewards;

        @MessageField(name = "top1")
        public ViewUserSimple top1;
    }

    @MessageAction(action = RPCAction.dtDigging)
    public static class DiggingRequest extends RequestMessage {
        @MessageField(name = "idx")
        public Integer index;
    }

    @MessageAction(action = RPCAction.dtDigging)
    public static class DiggingResponse extends ResponseMessage {
        @MessageField(name = "o_indexes")
        public List<Integer> openedIndexes;

        @MessageField(name = "pass")
        public Boolean pass;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.dtQueryUserRank)
    public static class QueryUserRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.dtQueryUserRank)
    public static class QueryUserRankResponse extends ResponseMessage {
        @MessageField(name = "rank")
        public List<ViewUserSimple> rank;
    }

    @MessageAction(action = RPCAction.dtStageReward)
    public static class StageRewardRequest extends RequestMessage {
        @MessageField(name = "dig_l")
        public Integer digLevel;
    }

    @MessageAction(action = RPCAction.dtStageReward)
    public static class StageRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.dtTaskReward)
    public static class TaskRewardRequest extends RequestMessage {
        @MessageField(name = "dig_l")
        public Integer digLevel;
    }

    @MessageAction(action = RPCAction.dtTaskReward)
    public static class TaskRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.dtShare)
    public static class ShareRequest extends RequestMessage {
        @MessageField(name = "world")
        public Boolean world;

        @MessageField(name = "dig_l")
        public Integer digLevel;

        @MessageField(name = "cnt")
        public Integer count;
    }

    @MessageAction(action = RPCAction.dtShare)
    public static class ShareResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
    }
}
