package com.camelgames.crosskingdomwarserver.rpc.impl;

import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.crosskingdomwarserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.crosskingdomwarserver.rpc.RPCAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RPCMethodAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RequestContext;
import com.camelgames.crosskingdomwarserver.world.WorldGroupPurchasingLottery;
import com.camelgames.crosskingdomwarserver.world.WorldGroupPurchasingLotteryManager;
import com.camelgames.doomsdayserver.GameEnums.GroupPurchasingLotteryType;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingLotteryResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingOpenLottery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingTestRefresh;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingUpdateAlliUserData;
import com.camelgames.rpc.RPCErrorType;

@RPCAnnotation
public class GroupPurchasingHandler {

    @RPCMethodAnnotation(auth = false)
    public void updateAlliUserData(RequestContext context, RPCGroupPurchasingUpdateAlliUserData.Request request) {
        GroupPurchasingService.instance.tryUpdate(request.viewUser, request.viewAlli);
    }
    
    @RPCMethodAnnotation(auth = false)
    public void testRefreshEntity(RequestContext context, RPCGroupPurchasingTestRefresh.Request request) {
        long actId = request.actId;
        int serverId = request.fromServerId;
        GroupPurchasingActivityConf conf = GroupPurchasingService.instance.getConf(actId);
        int groupId = conf.getServerGroupMap().get(serverId);
        WorldGroupPurchasingLotteryManager.instance.refreshLottery(WorldGroupPurchasingLottery.toId(actId, groupId));
    }

    @RPCMethodAnnotation
    public RPCGroupPurchasingOpenLottery.Response openLottery(RequestContext context, RPCGroupPurchasingOpenLottery.Request request) {
        RPCGroupPurchasingOpenLottery.Response resp = new RPCGroupPurchasingOpenLottery.Response();
        long userId = request.userId;
        long actId = request.actId;
        int serverId = request.fromServerId;
        GroupPurchasingActivityConf conf = GroupPurchasingService.instance.getConf(actId);
        int groupId = conf.getServerGroupMap().get(serverId);
        WorldGroupPurchasingLottery worldLottery = WorldGroupPurchasingLotteryManager.instance.getLotteryWrite(WorldGroupPurchasingLottery.toId(actId, groupId));
        GroupPurchasingLotteryResult result = GroupPurchasingService.instance.getLotterResult(actId, userId);
        Assertion.isNull(result, RPCErrorType.ErrorDataError, "user %d act %d already open lottery", userId, actId);
        int openLotteryCount = worldLottery.getOpenLotteryCount();
        worldLottery.setOpenLotteryCount(openLotteryCount + 1);
        int prizeIndex = GroupPurchasingLotteryType.NONE.id();
        Map<Integer, Integer> prizeLeftCounts = worldLottery.getPrizeLeftCounts();
        for (int i = GroupPurchasingLotteryType.FirstPrize.id(); i <= GroupPurchasingLotteryType.ThirdPrize.id(); i++) {
            List<Integer> idxs = worldLottery.getPrizeIndex().get(i);
            if (idxs.contains(openLotteryCount)) {
                int leftCount = prizeLeftCounts.get(i);
                if (leftCount > 0) {
                    prizeLeftCounts.put(i, leftCount - 1);
                    prizeIndex = i;
                } else {
                    prizeIndex = GroupPurchasingLotteryType.NONE.id();
                }
                break;
            }
        }
        String lottery = null;
        if (prizeIndex == GroupPurchasingLotteryType.NONE.id()) {
            for (int i = 0; i < 100; i++) {
                lottery = GroupPurchasingService.instance.generateLottery();
                if (!worldLottery.getPrizes().values().contains(lottery)) {
                    break;
                }
                lottery = null;
            }
        } else {
            lottery = worldLottery.getPrizes().get(prizeIndex);
        }
        Assertion.notNull(lottery, RPCErrorType.ErrorDataError, "user %d act %d open lottery error", userId, actId);
        result = new GroupPurchasingLotteryResult();
        result.setActId(actId);
        result.setGroupId(groupId);
        result.setLotteryType(IdEnum.get(GroupPurchasingLotteryType.class, prizeIndex));
        result.setUserId(userId);
        result.setLottery(lottery);
        result.setServerId(serverId);
        GroupPurchasingService.instance.create(result);
        worldLottery.update();
        resp.innerReq = request;
        resp.lottery = lottery;
        resp.bonus = prizeIndex != GroupPurchasingLotteryType.NONE.id(); // 中奖
        return resp;
    }
    
}
