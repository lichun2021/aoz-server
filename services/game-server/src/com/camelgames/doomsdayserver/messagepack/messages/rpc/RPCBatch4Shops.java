package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Phase 3 Batch 4 Shops & StoredValue MessagePack RPC & View DTO Definitions.
 *
 * Official Action IDs & Wire Fields (verified verbatim from official-apk/extracted/lua/):
 *   1. 3072 MysteryShop (NEW RPCs — wired to Batch4ShopHandler):
 *      - 930330 MysteryShopQueryInfo        ({})          -> {items: [{id, t, max, c, cost, item}]}
 *      - 930331 MysteryShopBuy              ({id, c})     -> {item: {id, t, max, c, cost, item}}
 *      - 930332 MysteryShopQueryStageReward ({})          -> {mc, sr: [{s_id, p2, s, r, c, nt, sr}]}
 *      - 930333 MysteryShopStageReward      ({id})        -> {r: {s_id, p2, s, r, c, nt, sr}}
 *   2. 1059 StoredValue / NewServerRecharge (NEW RPCs — wired to Batch4ShopHandler):
 *      - 830011 QueryNewServerRecharge      ({})          -> {m: [{o, t, n, s, r, s_s, s_t, s_r}]}
 *      - 830012 ClaimNewServerRecharge      ({o})         -> {m: [{o, t, n, s, r, s_s, s_t, s_r}]}
 *   3. 3108 CommExchange (970618 / 970619 — official 1.3.885 SubActivityUI_ScoreShop wire DTOs):
 *      - NOTE: RPCAction.commExchangePanel (970618) & RPCAction.commExchangeBuy (970619) are
 *        currently already registered by Batch3P2Handler / RPCPinball. To avoid duplicate
 *        @MessageAction / @RPCMethodAnnotation collisions at RequestProcessor startup, the
 *        CommExchange DTOs below extend MessageBase (without @MessageAction) until Coordinator
 *        retires the legacy RPCPinball commExchange* definitions.
 *      - Official 970618 panel payload: {sh: [{cid, lb, new, p, r}], limits: [cid, cnt, ...], d_e_t, e_t}
 *      - Official 970619 buy payload:   {r: [Reward...], limits: [cid, cnt, ...]}
 */
public class RPCBatch4Shops {

    // ==================== 1. MysteryShop (3072) DTOs & RPCs (930330-930333) ====================

    /**
     * Parsed by official Lua:
     *   - ui/activity/mysteryshop/dd_fp_mysteryshop.txt (ConvertData isShop=true)
     *   - ui/activity/mysteryshop/mysteryshopitemui.txt
     *   - ui/activity/mysteryshop/dd_mb_ms_propbuyconfirm.txt
     */
    public static class ViewMysteryShopItem extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "t")
        public Integer rarity; // 1 = highGrid (rare), 0 = normalGrid (normal)

        @MessageField(name = "max")
        public Integer maxBuy; // > 0 limited stock, < 0 unlimited

        @MessageField(name = "c")
        public Integer buyTimes;

        @MessageField(name = "cost")
        public Reward cost; // {t=gid, c=count, l=level}

        @MessageField(name = "item")
        public Reward item; // {t=gid, c=count, l=level}
    }

    /**
     * Parsed by official Lua:
     *   - ui/activity/mysteryshop/dd_fp_mysteryshop.txt (ConvertData isShop=false)
     *   - ui/activity/mysteryshop/mysterymilestoneitemui.txt
     * NOTE: `sr` (shine) MUST always be a non-null List (Lua evaluates `#self.data.shine > 0`).
     */
    public static class ViewMysteryStageReward extends MessageBase {
        @MessageField(name = "s_id")
        public Integer stageId; // milestone threshold score

        @MessageField(name = "p2")
        public Integer score;

        @MessageField(name = "s")
        public Integer state; // 0 = locked, 1 = can claim, 2 = claimed

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "c")
        public Integer claimedCount;

        @MessageField(name = "nt")
        public Boolean isNew;

        @MessageField(name = "sr")
        public List<Reward> shine = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.mysteryShopQueryInfo)
    public static class MysteryShopQueryInfoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mysteryShopQueryInfo)
    public static class MysteryShopQueryInfoResponse extends ResponseMessage {
        @MessageField(name = "items")
        public List<ViewMysteryShopItem> items = new ArrayList<ViewMysteryShopItem>();
    }

    @MessageAction(action = RPCAction.mysteryShopBuy)
    public static class MysteryShopBuyRequest extends RequestMessage {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.mysteryShopBuy)
    public static class MysteryShopBuyResponse extends ResponseMessage {
        @MessageField(name = "item")
        public ViewMysteryShopItem item;
    }

    @MessageAction(action = RPCAction.mysteryShopQueryStageReward)
    public static class MysteryShopQueryStageRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mysteryShopQueryStageReward)
    public static class MysteryShopQueryStageRewardResponse extends ResponseMessage {
        @MessageField(name = "mc")
        public Integer totalRecharge;

        @MessageField(name = "sr")
        public List<ViewMysteryStageReward> stageRewards = new ArrayList<ViewMysteryStageReward>();
    }

    @MessageAction(action = RPCAction.mysteryShopStageReward)
    public static class MysteryShopStageRewardRequest extends RequestMessage {
        @MessageField(name = "id")
        public Integer id; // stageId / milestone score
    }

    @MessageAction(action = RPCAction.mysteryShopStageReward)
    public static class MysteryShopStageRewardResponse extends ResponseMessage {
        // Verified in mysterymilestoneitemui.txt:83 -> EventManager:Send(MysteryShopBuyItem, response.r, false)
        @MessageField(name = "r")
        public ViewMysteryStageReward stageReward;
    }

    // ==================== 2. StoredValue / NewServerRecharge (1059) DTOs & RPCs (830011-830012) ====================

    /**
     * Parsed by official Lua:
     *   - ui/activity/storedvalue/dd_mb_storedvalue.txt (SVData:FromMp)
     */
    public static class ViewStoredValueItem extends MessageBase {
        @MessageField(name = "o")
        public Integer order; // 1..5

        @MessageField(name = "t")
        public Integer totalMoney; // tier required recharge gold

        @MessageField(name = "n")
        public Integer needMoney; // remaining gold needed

        @MessageField(name = "s")
        public Integer status; // 0 = locked, 1 = canGet, 2 = hasGet

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "s_s")
        public Boolean showSkill;

        @MessageField(name = "s_t")
        public String skillText;

        @MessageField(name = "s_r")
        public List<Reward> showReward = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.queryNewServerRecharge)
    public static class QueryNewServerRechargeRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryNewServerRecharge)
    public static class QueryNewServerRechargeResponse extends ResponseMessage {
        @MessageField(name = "m")
        public List<ViewStoredValueItem> items = new ArrayList<ViewStoredValueItem>();
    }

    @MessageAction(action = RPCAction.claimNewServerRecharge)
    public static class ClaimNewServerRechargeRequest extends RequestMessage {
        @MessageField(name = "o")
        public Integer order;
    }

    @MessageAction(action = RPCAction.claimNewServerRecharge)
    public static class ClaimNewServerRechargeResponse extends ResponseMessage {
        @MessageField(name = "m")
        public List<ViewStoredValueItem> items = new ArrayList<ViewStoredValueItem>();
    }

    // ==================== 3. CommExchange (3108) Official 1.3.885 Wire DTOs (970618-970619) ====================

    /**
     * Parsed by official Lua:
     *   - activity_unity/ui/subactivityui_scoreshop.txt (CommExchangeShopItemConfig:FromMp)
     */
    public static class ViewCommExchangeItem extends MessageBase {
        @MessageField(name = "cid")
        public Integer configId;

        @MessageField(name = "lb")
        public Integer limitBuy; // 0 = unlimited

        @MessageField(name = "new")
        public Boolean isNew;

        @MessageField(name = "p")
        public List<Reward> price = new ArrayList<Reward>();

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    /**
     * Official 970618 CommExchangePanel payload (no @MessageAction to avoid collision with RPCPinball).
     */
    public static class CommExchangePanelPayload extends MessageBase {
        @MessageField(name = "sh")
        public List<ViewCommExchangeItem> shopItems = new ArrayList<ViewCommExchangeItem>();

        @MessageField(name = "limits")
        public List<Integer> limits = new ArrayList<Integer>();

        @MessageField(name = "d_e_t")
        public Long drawEndTime;

        @MessageField(name = "e_t")
        public Long endTime;
    }

    /**
     * Official 970619 CommExchangeBuy payload (no @MessageAction to avoid collision with RPCPinball).
     */
    public static class CommExchangeBuyPayload extends MessageBase {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "limits")
        public List<Integer> limits = new ArrayList<Integer>();
    }
}
