package com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p2;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 ActSheep / ThreeTiles (羊了个羊) RPC Message Definitions.
 * Official action IDs: 970100-970103, 970105-970108, 971009-971010.
 */
public class RPCThreeTiles {

    public static class ViewTask extends MessageBase {
        @MessageField(name = "t_id")
        public Integer taskId;

        @MessageField(name = "t_type")
        public Integer taskType;

        @MessageField(name = "t_req")
        public Integer needNum;

        @MessageField(name = "t_ach")
        public Integer completeNum;

        @MessageField(name = "t_s")
        public Integer status;

        @MessageField(name = "t_desc")
        public String desc;

        @MessageField(name = "t_r")
        public List<Reward> rewards;
    }

    public static class ViewStep extends MessageBase {
        @MessageField(name = "l_id")
        public Integer levelId;

        @MessageField(name = "r_s")
        public Integer status;

        @MessageField(name = "i_n")
        public Boolean isNew;

        @MessageField(name = "s_r")
        public List<Reward> rewards;
    }

    public static class ViewDetail extends MessageBase {
        @MessageField(name = "c_p")
        public Integer curPower;

        @MessageField(name = "m_p")
        public Integer maxPower;

        @MessageField(name = "p_r_t")
        public Integer phyRecoverInterval;

        @MessageField(name = "n_p_r_t")
        public Long phyRecoverTime;

        @MessageField(name = "b_p_c")
        public Integer buyPhyCount;

        @MessageField(name = "b_p_m")
        public List<Integer> buyPhyMoney;

        @MessageField(name = "c_l")
        public Integer curLevel;

        @MessageField(name = "p_l_ids")
        public List<Integer> passedLevelIds;

        @MessageField(name = "a_l_ids")
        public List<Integer> allLevelIds;

        @MessageField(name = "p_l_c")
        public Integer finishTimes;
    }

    public static class ViewOpt extends MessageBase {
        @MessageField(name = "o_ty")
        public Integer opType;

        @MessageField(name = "i_gid")
        public Integer itemGid;

        @MessageField(name = "p_ty")
        public Integer posType;

        @MessageField(name = "x")
        public Integer x;

        @MessageField(name = "y")
        public Integer y;

        @MessageField(name = "la")
        public Integer layer;

        @MessageField(name = "ep")
        public Integer extraPos;
    }

    @MessageAction(action = RPCAction.threeTilesPanel)
    public static class PanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.threeTilesPanel)
    public static class PanelResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewDetail detail;

        @MessageField(name = "t")
        public List<ViewTask> tasks;

        @MessageField(name = "c_l_n")
        public List<ViewStep> steps;

        @MessageField(name = "n_g")
        public Boolean needGuide;

        @MessageField(name = "g_s")
        public Integer guideStep;

        @MessageField(name = "n_t_r_t")
        public Long nextTaskRefreshTime;
    }

    @MessageAction(action = RPCAction.threeTilesStartLevel)
    public static class StartLevelRequest extends RequestMessage {
        @MessageField(name = "l_id")
        public Integer levelId;
    }

    @MessageAction(action = RPCAction.threeTilesStartLevel)
    public static class StartLevelResponse extends ResponseMessage {
        @MessageField(name = "l_da")
        public String levelData;
    }

    @MessageAction(action = RPCAction.threeTilesOperate)
    public static class OperateRequest extends RequestMessage {
        @MessageField(name = "op")
        public List<ViewOpt> operations;

        @MessageField(name = "g_s")
        public Integer guideStep;
    }

    @MessageAction(action = RPCAction.threeTilesOperate)
    public static class OperateResponse extends ResponseMessage {
        @MessageField(name = "w")
        public Boolean win;

        @MessageField(name = "e_b_c")
        public Integer eliminateBlocksCount;

        @MessageField(name = "s_r")
        public List<Reward> rewards;

        @MessageField(name = "l_da")
        public String levelData;
    }

    @MessageAction(action = RPCAction.threeTilesUseItem)
    public static class UseItemRequest extends RequestMessage {
        @MessageField(name = "i_g")
        public Integer itemGid;

        @MessageField(name = "g_s")
        public Integer guideStep;
    }

    @MessageAction(action = RPCAction.threeTilesUseItem)
    public static class UseItemResponse extends ResponseMessage {
        @MessageField(name = "l_da")
        public String levelData;
    }

    @MessageAction(action = RPCAction.threeTilesTakeQuestReward)
    public static class TakeQuestRewardRequest extends RequestMessage {
        @MessageField(name = "t_id")
        public Integer taskId;
    }

    @MessageAction(action = RPCAction.threeTilesTakeQuestReward)
    public static class TakeQuestRewardResponse extends ResponseMessage {
        @MessageField(name = "t")
        public ViewTask task;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.threeTilesTakeStageReward)
    public static class TakeStageRewardRequest extends RequestMessage {
        @MessageField(name = "l_id")
        public Integer levelId;
    }

    @MessageAction(action = RPCAction.threeTilesTakeStageReward)
    public static class TakeStageRewardResponse extends ResponseMessage {
        @MessageField(name = "c_l_n")
        public List<ViewStep> steps;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.threeTilesShare)
    public static class ShareRequest extends RequestMessage {
        @MessageField(name = "world")
        public Boolean world;
    }

    @MessageAction(action = RPCAction.threeTilesShare)
    public static class ShareResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.threeTilesBuyPower)
    public static class BuyPowerRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.threeTilesBuyPower)
    public static class BuyPowerResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewDetail detail;
    }

    @MessageAction(action = RPCAction.threeTilesGuide)
    public static class GuideRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.threeTilesGuide)
    public static class GuideResponse extends ResponseMessage {
        @MessageField(name = "n_g")
        public Boolean needGuide;
    }

    @MessageAction(action = RPCAction.threeTilesExit)
    public static class ExitRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.threeTilesExit)
    public static class ExitResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewDetail detail;
    }
}
