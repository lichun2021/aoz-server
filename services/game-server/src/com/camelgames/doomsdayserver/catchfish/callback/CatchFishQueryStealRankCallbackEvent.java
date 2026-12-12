package com.camelgames.doomsdayserver.catchfish.callback;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishAct;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishQueryStealRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishRank;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CatchFishActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class CatchFishQueryStealRankCallbackEvent extends CatchFishCallbackEvent{

    public static Class<RPCCatchFishQueryStealRank.Response> clazz = RPCCatchFishQueryStealRank.Response.class;
    private RPCCatchFishQueryStealRank.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCatchFishQueryStealRank.Response) message;
    }

    @Override
    public void exec() {
        long userId = response.userId;
        LoggerService.debug("user {} CatchFishQueryStealRankEvent response {}.", userId, response);
        if (response.success) {
            if (response.request.refresh && (response.stealUserIdList == null || response.stealUserIdList.isEmpty())) {
                response.error = RPCErrorType.ErrorCatchFishStealRankEmpty.id();
                response.success = false;
                this.commitToSend(response);
                LoggerService.debug("user {} steal rank is null or empty.", userId);
                return;
            }
            long aid = response.request.aid;
            CatchFishActivityConf actConf = CatchFishActivityManager.instance.getActConfById(aid);
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (response.request.refresh) {
                int itemCount = ItemService.instance.getItemCount(userId, GlobalType.itemCatchFishStealMap.id(), 0);
                Assertion.isTrue(itemCount > 0, RPCErrorType.ErrorItemNotExists, "user %d refresh steal rank, steal-map is 0.", userId);
            }
            UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(userId, aid);
            boolean update = false;
            if (response.request.refresh) {
                userAct.getStealRankUserMap().clear();
                update = true;
            }
            for (ViewCatchFishRank view : response.stealUserIdList) {
                Long state = userAct.getStealRankUserMap().get(view.userId);
                if (!response.request.refresh && state != null && state == 1L) {
                    view.isSteal = true;
                    userAct.getStealRankUserMap().put(view.userId, 1L);
                } else {
                    userAct.getStealRankUserMap().put(view.userId, 0L);
                }
                update = true;
            }
            int costMojo = actConf.getStealRefreshMojo(userAct.getStealRefresh());
            if (response.request.refresh) {
                if (costMojo > 0) {
                    RewardService.getInstance().pay(user, new Reward(GlobalType.freeMojo, costMojo));
                }
                userAct.setStealRefresh(userAct.getStealRefresh() + 1);
                update = true;
                costMojo = actConf.getStealRefreshMojo(userAct.getStealRefresh());
            }
            if (update) {
                CatchFishActivityService.instance.update(userAct);
            }
            response.refreshCost = costMojo;
            response.timeSec = (int) Time.secondsToNextDay();
            response.stealMapNum = ItemService.instance.getItemCount(userId, GlobalType.itemCatchFishStealMap.id(), 0);
            response.request = null;
        }
        this.commitToSend(response);
    }
    
}
