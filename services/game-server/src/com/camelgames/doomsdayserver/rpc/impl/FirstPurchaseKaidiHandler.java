package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.FirstPurchaseKaidiService;
import com.camelgames.doomsdayserver.gameplay13885.FirstPurchaseKaidiService.PanelResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFirstPurchaseKaidi;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;

/**
 * AOZ 1.3.885 Official KaiDiNew (3100 最佳拍档 凯蒂3日首充) RPC Handler.
 * Action IDs: 730200 (QueryFirstPurchasePanel), 730201 (TakeFirstPurchaseRwd).
 */
@RPCAnnotation
public class FirstPurchaseKaidiHandler {

    @RPCMethodAnnotation
    public RPCFirstPurchaseKaidi.QueryResponse queryFirstPurchasePanel(
            RequestContext context, RPCFirstPurchaseKaidi.QueryRequest request) {
        UserInfo user = context.getUser();
        PanelResult res = FirstPurchaseKaidiService.instance.queryPanel(user);
        RPCFirstPurchaseKaidi.QueryResponse resp = new RPCFirstPurchaseKaidi.QueryResponse();
        resp.buyStatus = res.buyStatus;
        resp.rebate = res.rebate;
        resp.rewards = res.stages;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCFirstPurchaseKaidi.TakeResponse takeFirstPurchaseRwd(
            RequestContext context, RPCFirstPurchaseKaidi.TakeRequest request) {
        UserInfo user = context.getUser();
        RPCFirstPurchaseKaidi.TakeResponse resp = new RPCFirstPurchaseKaidi.TakeResponse();
        resp.rewards = FirstPurchaseKaidiService.instance.takeDayReward(user, request.day);
        return resp;
    }
}
