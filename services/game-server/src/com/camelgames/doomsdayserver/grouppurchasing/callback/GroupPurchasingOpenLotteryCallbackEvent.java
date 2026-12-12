package com.camelgames.doomsdayserver.grouppurchasing.callback;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.doomsdayserver.grouppurchasing.bean.gamedb.GroupPurchasingUserScore;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingOpenLottery;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;

public class GroupPurchasingOpenLotteryCallbackEvent extends GroupPurchasingCallbackEvent {

    public static Class<RPCGroupPurchasingOpenLottery.Response> clazz = RPCGroupPurchasingOpenLottery.Response.class;
    
    private RPCGroupPurchasingOpenLottery.Response response;
    
    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCGroupPurchasingOpenLottery.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCGroupPurchasingOpenLottery-res:" + response);
        if (response.success) {
            String lottery = this.response.lottery;
            RPCGroupPurchasingOpenLottery.Request request = response.innerReq;
            LoggerService.debug("RPCGroupPurchasingOpenLottery actId {} userId {} lottery {} bounus {}", request.actId, request.userId, lottery, response.bonus);
            long actId = request.actId;
            long userId = request.userId;
            GroupPurchasingUserScore score = GroupPurchasingService.instance.getOrCreateUserScore(actId, userId);
            score.setLottery(lottery);
            score.setLotteryReward(response.bonus ? 1 : 0);
            GroupPurchasingService.instance.update(score);
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (request.debug == null || !request.debug ) {
                RewardService.getInstance().pay(user, GlobalType.groupPurchasingTicket.id(), 1);
            }
            CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        }
        this.commitToSend(response);
    }

}
