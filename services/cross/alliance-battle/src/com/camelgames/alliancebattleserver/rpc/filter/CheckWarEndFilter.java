package com.camelgames.alliancebattleserver.rpc.filter;

import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.alliancebattleserver.rpc.RPCFilter;
import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Sets;

public class CheckWarEndFilter implements RPCFilter {
    static final Set<RPCAction> checkActions = Sets.newHashSet(new RPCAction[] { RPCAction.watchAlliBattle, RPCAction.unWatchAlliBattle, RPCAction.joinAlliBattle, RPCAction.moveAlliBattle,
            RPCAction.cancelMoveAlliBattle, RPCAction.speedUpAlliBattle, RPCAction.withdrawAlliBattle, RPCAction.backHomeAlliBattle, RPCAction.sendAlliBattle, RPCAction.spyAlliBattle,
            RPCAction.healAlliBattle, RPCAction.updateAlliBattle, RPCAction.harvestAlliHospital, RPCAction.speedUpAlliHospital });

    @Override
    public void before(RequestContext context) {
        RPCAction action = context.getRpcMethod().getAction();
        if (checkActions.contains(action)) {
//            Assertion.isTrue(context.getCurrentWarId() > 0, RPCErrorType.ErrorAllianceWarInvalid, "alliance not in alliBattle userId:%s", context.getUserId());
        }

    }

    @Override
    public void after(RequestContext context) {
        // TODO Auto-generated method stub

    }

}
