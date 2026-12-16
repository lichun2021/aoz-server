package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService;
import com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.CommExchangeResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.MysteryShopResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.StoredValueResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Shops;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;

/**
 * AOZ 1.3.885 Phase 3 Batch 4 Shops & StoredValue Official RPC Handler.
 *
 * Auto-discovered by RequestProcessor (handlerPackages = com.camelgames.doomsdayserver.rpc.impl).
 *
 * Registered @RPCMethodAnnotation actions (6 NEW actions — ZERO duplicates):
 *   1. 3072 MysteryShop:
 *        - 930330 MysteryShopQueryInfo        (RPCAction.mysteryShopQueryInfo)
 *        - 930331 MysteryShopBuy              (RPCAction.mysteryShopBuy)
 *        - 930332 MysteryShopQueryStageReward (RPCAction.mysteryShopQueryStageReward)
 *        - 930333 MysteryShopStageReward      (RPCAction.mysteryShopStageReward)
 *   2. 1059 StoredValue / NewServerRecharge:
 *        - 830011 QueryNewServerRecharge      (RPCAction.queryNewServerRecharge)
 *        - 830012 ClaimNewServerRecharge      (RPCAction.claimNewServerRecharge)
 *
 * Deliberately NOT duplicated (already registered in existing handlers):
 *   - 970618 CommExchangePanel / 970619 CommExchangeBuy -> currently registered in Batch3P2Handler.java:406-436
 *     (non-annotated helpers buildCommExchangePanelPayload / buildCommExchangeBuyPayload provided below
 *      so Coordinator can cleanly switch 970618/970619 onto Batch4ShopService once RPCPinball legacy
 *      methods are retired).
 *   - 74001-74004 RedPackage        -> ChatHandler.java:730-747
 *   - 892206 PopPanelRecTimes       -> AccountHandler.java:2421-2445
 *   - 820089-820092 ExpeditionPrep  -> ExpeditionWarHandler.java:1580-1695
 *   - 940050-940058 UnrivaledMonthly-> existing UnrivaledMonthly handlers
 */
@RPCAnnotation
public class Batch4ShopHandler {

    // ==================== 1. MysteryShop (3072): 930330-930333 ====================

    @RPCMethodAnnotation
    public RPCBatch4Shops.MysteryShopQueryInfoResponse mysteryShopQueryInfo(
            RequestContext context, RPCBatch4Shops.MysteryShopQueryInfoRequest request) {
        UserInfo user = context.getUser();
        MysteryShopResult res = Batch4ShopService.instance.queryMysteryShop(user);
        RPCBatch4Shops.MysteryShopQueryInfoResponse resp = new RPCBatch4Shops.MysteryShopQueryInfoResponse();
        resp.items = res.items;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Shops.MysteryShopBuyResponse mysteryShopBuy(
            RequestContext context, RPCBatch4Shops.MysteryShopBuyRequest request) {
        UserInfo user = context.getUser();
        int id = (request != null && request.id != null) ? request.id.intValue() : 0;
        int count = (request != null && request.count != null) ? request.count.intValue() : 1;
        MysteryShopResult res = Batch4ShopService.instance.buyMysteryShop(user, id, count);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCBatch4Shops.MysteryShopBuyResponse resp = new RPCBatch4Shops.MysteryShopBuyResponse();
        resp.item = res.updatedItem;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Shops.MysteryShopQueryStageRewardResponse mysteryShopQueryStageReward(
            RequestContext context, RPCBatch4Shops.MysteryShopQueryStageRewardRequest request) {
        UserInfo user = context.getUser();
        MysteryShopResult res = Batch4ShopService.instance.queryMysteryShop(user);
        RPCBatch4Shops.MysteryShopQueryStageRewardResponse resp = new RPCBatch4Shops.MysteryShopQueryStageRewardResponse();
        resp.totalRecharge = Integer.valueOf(res.totalSpend);
        resp.stageRewards = res.stageRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Shops.MysteryShopStageRewardResponse mysteryShopStageReward(
            RequestContext context, RPCBatch4Shops.MysteryShopStageRewardRequest request) {
        UserInfo user = context.getUser();
        int stageId = (request != null && request.id != null) ? request.id.intValue() : 0;
        MysteryShopResult res = Batch4ShopService.instance.claimMysteryStageReward(user, stageId);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCBatch4Shops.MysteryShopStageRewardResponse resp = new RPCBatch4Shops.MysteryShopStageRewardResponse();
        resp.stageReward = res.updatedStage;
        return resp;
    }

    // ==================== 2. StoredValue / NewServerRecharge (1059): 830011-830012 ====================

    @RPCMethodAnnotation
    public RPCBatch4Shops.QueryNewServerRechargeResponse queryNewServerRecharge(
            RequestContext context, RPCBatch4Shops.QueryNewServerRechargeRequest request) {
        UserInfo user = context.getUser();
        StoredValueResult res = Batch4ShopService.instance.queryStoredValue(user);
        RPCBatch4Shops.QueryNewServerRechargeResponse resp = new RPCBatch4Shops.QueryNewServerRechargeResponse();
        resp.items = res.tiers;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Shops.ClaimNewServerRechargeResponse claimNewServerRecharge(
            RequestContext context, RPCBatch4Shops.ClaimNewServerRechargeRequest request) {
        UserInfo user = context.getUser();
        int order = (request != null && request.order != null) ? request.order.intValue() : 0;
        StoredValueResult res = Batch4ShopService.instance.claimStoredValue(user, order);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCBatch4Shops.ClaimNewServerRechargeResponse resp = new RPCBatch4Shops.ClaimNewServerRechargeResponse();
        resp.items = res.tiers;
        return resp;
    }

    // ==================== 3. CommExchange (3108) Non-Annotated Helpers ====================
    // NOT annotated with @RPCMethodAnnotation because Batch3P2Handler.java:406-436 already
    // registers RPCAction.commExchangePanel (970618) and RPCAction.commExchangeBuy (970619).

    public RPCBatch4Shops.CommExchangePanelPayload buildCommExchangePanelPayload(UserInfo user) {
        CommExchangeResult res = Batch4ShopService.instance.queryCommExchange(user);
        return Batch4ShopService.instance.toCommExchangePanelPayload(res);
    }

    public RPCBatch4Shops.CommExchangeBuyPayload buildCommExchangeBuyPayload(UserInfo user, int id, int num) {
        CommExchangeResult res = Batch4ShopService.instance.buyCommExchange(user, id, num);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        return Batch4ShopService.instance.toCommExchangeBuyPayload(res);
    }
}
