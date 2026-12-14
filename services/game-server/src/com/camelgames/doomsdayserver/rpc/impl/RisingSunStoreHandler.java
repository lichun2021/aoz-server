package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.RisingSunItemView;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.RisingSunStoreResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRisingSunStore;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;

/**
 * AOZ 1.3.885 RisingSunStore (旭日商店) RPC Handler.
 * Official action IDs: 930340, 930341, 930342.
 */
@RPCAnnotation
public class RisingSunStoreHandler {

    private List<RPCRisingSunStore.ViewGroceryShopItem> toItemViews(RisingSunStoreResult res) {
        List<RPCRisingSunStore.ViewGroceryShopItem> list = new ArrayList<RPCRisingSunStore.ViewGroceryShopItem>();
        for (RisingSunItemView iv : res.items) {
            RPCRisingSunStore.ViewGroceryShopItem v = new RPCRisingSunStore.ViewGroceryShopItem();
            v.giftType = iv.groupType;
            v.giftId = iv.giftId;
            v.isFree = iv.isFree;
            v.payGid = iv.payGid;
            v.claimed = iv.bought;
            v.mojoPrice = iv.priceMojo;
            v.isNew = false;
            v.refunded = false;
            v.rewards = iv.rewards;
            list.add(v);
        }
        return list;
    }

    @RPCMethodAnnotation
    public RPCRisingSunStore.QueryInfoResponse groceryShopQueryInfo(RequestContext context, RPCRisingSunStore.QueryInfoRequest request) {
        UserInfo user = context.getUser();
        RisingSunStoreResult res = Batch2GameplayService.instance.queryRisingSunStore(user);
        RPCRisingSunStore.QueryInfoResponse resp = new RPCRisingSunStore.QueryInfoResponse();
        resp.needChange = res.needChange;
        resp.items = toItemViews(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCRisingSunStore.TakeRewardResponse groceryShopTakeReward(RequestContext context, RPCRisingSunStore.TakeRewardRequest request) {
        UserInfo user = context.getUser();
        int gt = (request != null) ? request.giftType : 0;
        int gid = (request != null) ? request.giftId : 0;
        RisingSunStoreResult res = Batch2GameplayService.instance.takeRisingSunReward(user, gt, gid);
        RPCRisingSunStore.TakeRewardResponse resp = new RPCRisingSunStore.TakeRewardResponse();
        resp.items = toItemViews(res);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCRisingSunStore.RecordChangeResponse groceryShopRecordChange(RequestContext context, RPCRisingSunStore.RecordChangeRequest request) {
        UserInfo user = context.getUser();
        RisingSunStoreResult res = Batch2GameplayService.instance.ackRisingSunChange(user);
        RPCRisingSunStore.RecordChangeResponse resp = new RPCRisingSunStore.RecordChangeResponse();
        resp.needChange = res.needChange;
        return resp;
    }
}
