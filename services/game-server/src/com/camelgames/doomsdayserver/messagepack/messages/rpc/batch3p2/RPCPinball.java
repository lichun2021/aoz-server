package com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p2;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 ActPinballMachine & CommExchange (弹珠机) RPC Message Definitions.
 * Official action IDs: 970610 - 970619.
 */
public class RPCPinball {

    public static class ViewScoreReward extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "st")
        public Integer status;

        @MessageField(name = "new")
        public String isNew;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    public static class ViewTimesReward extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "s")
        public Integer time;

        @MessageField(name = "st")
        public Integer status;

        @MessageField(name = "new")
        public Boolean isNew;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    public static class ViewPinballDetail extends MessageBase {
        @MessageField(name = "f_d")
        public Integer freeDraw;

        @MessageField(name = "point")
        public Integer point;

        @MessageField(name = "s")
        public Integer drawCount;

        @MessageField(name = "p_l")
        public List<ViewScoreReward> scoreList;

        @MessageField(name = "sc_l")
        public List<ViewTimesReward> timesList;

        @MessageField(name = "sh_r")
        public Map<Integer, Integer> shopBought;

        @MessageField(name = "b_tip")
        public Integer bpTip;

        @MessageField(name = "t_tip")
        public Integer taskTip;

        @MessageField(name = "s_tip")
        public Integer scoreTip;

        @MessageField(name = "p_tip")
        public Integer pointTip;

        @MessageField(name = "sp_tip")
        public Integer shopTip;

        @MessageField(name = "h_l")
        public List<Integer> hitList;
    }

    public static class ViewBpTier extends MessageBase {
        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "ar")
        public List<Reward> advRewards;

        @MessageField(name = "s")
        public Integer status;

        @MessageField(name = "as")
        public Integer advStatus;

        @MessageField(name = "g_r")
        public Integer gachaReward;
    }

    public static class ViewBpTask extends MessageBase {
        @MessageField(name = "tg")
        public Integer taskId;

        @MessageField(name = "tt")
        public Integer taskType;

        @MessageField(name = "j_id")
        public Integer jumpId;

        @MessageField(name = "tc")
        public Integer targetCount;

        @MessageField(name = "tl")
        public Integer targetLevel;

        @MessageField(name = "desc")
        public String desc;

        @MessageField(name = "cc")
        public Integer curCount;

        @MessageField(name = "st")
        public Integer status;

        @MessageField(name = "sc")
        public Integer score;

        @MessageField(name = "rewards")
        public List<Reward> rewards;
    }

    public static class ViewShopItem extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "l")
        public Integer limitBuy;

        @MessageField(name = "b")
        public Integer bought;

        @MessageField(name = "c")
        public Integer costScore;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.pinballPanel)
    public static class PanelRequest extends RequestMessage {
    }

    public static class ViewPointConf extends MessageBase {
        @MessageField(name = "i")
        public Integer id;

        @MessageField(name = "p")
        public Integer point;
    }

    public static class ViewHitRewardConf extends MessageBase {
        @MessageField(name = "i")
        public Integer id;

        @MessageField(name = "t")
        public Integer type;

        @MessageField(name = "rewards")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.pinballPanel)
    public static class PanelResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewPinballDetail detail;

        @MessageField(name = "detail")
        public ViewPinballDetail detailObj;

        @MessageField(name = "d_e_t")
        public Long drawEndTime;

        @MessageField(name = "e_t")
        public Long endTime;

        @MessageField(name = "sc")
        public List<ViewPointConf> scoreConfs;

        @MessageField(name = "h_r")
        public List<ViewHitRewardConf> hitRewards;

        @MessageField(name = "h_t")
        public Integer hitTarget;

        @MessageField(name = "rsl")
        public Integer rankScoreLimit;

        @MessageField(name = "sh")
        public List<ViewShopItem> shopItems;
    }

    @MessageAction(action = RPCAction.pinballRank)
    public static class RankRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType;
    }

    public static class ViewRankReward extends MessageBase {
        @MessageField(name = "min")
        public Integer min;

        @MessageField(name = "max")
        public Integer max;

        @MessageField(name = "new")
        public Boolean isNew;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.pinballRank)
    public static class RankResponse extends ResponseMessage {
        @MessageField(name = "top100")
        public List<ViewUserSimple> top100;

        @MessageField(name = "s_r")
        public ViewUserSimple selfRank;

        @MessageField(name = "confs")
        public List<ViewRankReward> confs;
    }

    @MessageAction(action = RPCAction.pinballDraw)
    public static class DrawRequest extends RequestMessage {
        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.pinballDraw)
    public static class DrawResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewPinballDetail detail;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.pinballBp)
    public static class BpRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType;

        @MessageField(name = "gid")
        public Integer gid;
    }

    @MessageAction(action = RPCAction.pinballBp)
    public static class BpResponse extends ResponseMessage {
        @MessageField(name = "buy")
        public Boolean buy;

        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "confs")
        public List<ViewBpTier> confs;

        @MessageField(name = "tasks")
        public List<ViewBpTask> tasks;

        @MessageField(name = "ttl")
        public Long taskEndTime;

        @MessageField(name = "g_r_c")
        public Integer gachaRewardCount;

        @MessageField(name = "g_rs")
        public List<Reward> gachaRewards;

        @MessageField(name = "si")
        public List<Reward> specialShowIcon;

        @MessageField(name = "ss")
        public List<Reward> specialShowTop;

        @MessageField(name = "ds")
        public List<Reward> doubleShow;

        @MessageField(name = "rewards")
        public List<Reward> rewards;

        @MessageField(name = "d")
        public ViewPinballDetail detail;

        @MessageField(name = "detail")
        public ViewPinballDetail detailObj;
    }

    @MessageAction(action = RPCAction.pinballScoreReward)
    public static class ScoreRewardRequest extends RequestMessage {
        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "o_t")
        public Integer opType;
    }

    @MessageAction(action = RPCAction.pinballScoreReward)
    public static class ScoreRewardResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewPinballDetail detail;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.pinballBuyItem)
    public static class BuyItemRequest extends RequestMessage {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "num")
        public Integer num;
    }

    @MessageAction(action = RPCAction.pinballBuyItem)
    public static class BuyItemResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewPinballDetail detail;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.pinballClearShopTip)
    public static class ClearShopTipRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.pinballClearShopTip)
    public static class ClearShopTipResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewPinballDetail detail;
    }

    @MessageAction(action = RPCAction.pinballTutorialRewards)
    public static class TutorialRewardsRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.pinballTutorialRewards)
    public static class TutorialRewardsResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.commExchangePanel)
    public static class CommExchangePanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.commExchangePanel)
    public static class CommExchangePanelResponse extends ResponseMessage {
        @MessageField(name = "items")
        public List<ViewShopItem> items;

        @MessageField(name = "score")
        public Integer score;

        @MessageField(name = "sh")
        public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Shops.ViewCommExchangeItem> shopItems;

        @MessageField(name = "limits")
        public List<Integer> limits;

        @MessageField(name = "d_e_t")
        public Long drawEndTime;

        @MessageField(name = "e_t")
        public Long endTime;
    }

    @MessageAction(action = RPCAction.commExchangeBuy)
    public static class CommExchangeBuyRequest extends RequestMessage {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "num")
        public Integer num;
    }

    @MessageAction(action = RPCAction.commExchangeBuy)
    public static class CommExchangeBuyResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "score")
        public Integer score;

        @MessageField(name = "limits")
        public List<Integer> limits;
    }
}
