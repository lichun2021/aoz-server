package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.CollectHeroActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCollectHeroAction;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCollectHeroQuery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCollectHeroRecord;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCollectHeroReward;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.CollectHeroActivityService;
import com.camelgames.doomsdayserver.service.activity.common.CollectHeroActivityManager;
import com.camelgames.rpc.RPCErrorType;

@RPCAnnotation
public class CollectHeroActivityHandler {

    @RPCMethodAnnotation
    public RPCCollectHeroQuery.Response query(RequestContext context, RPCCollectHeroQuery.Request request) {
        UserInfo user = context.getUser();
        CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d activity is end.", user.getId());
        RPCCollectHeroQuery.Response response = CollectHeroActivityService.instance.query(user, actConf);
        return response;
    }

    @RPCMethodAnnotation
    public RPCCollectHeroRecord.Response record(RequestContext context, RPCCollectHeroRecord.Request request) {
        UserInfo user = context.getUser();
        CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d activity is end.", user.getId());
        RPCCollectHeroRecord.Response response = CollectHeroActivityService.instance.record(user, actConf);
        return response;
    }

    @RPCMethodAnnotation
    public RPCCollectHeroAction.Response action(RequestContext context, RPCCollectHeroAction.Request request) {
        UserInfo user = context.getUser();
        CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d activity is end.", user.getId());
        RPCCollectHeroAction.Response response = CollectHeroActivityService.instance.action(user, actConf);
        return response;
    }

    @RPCMethodAnnotation
    public RPCCollectHeroReward.Response reward(RequestContext context, RPCCollectHeroReward.Request request) {
        UserInfo user = context.getUser();
        CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d activity is end.", user.getId());
        return CollectHeroActivityService.instance.reward(user, actConf, request);
    }
}

