package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarMailManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWDoBet;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;

public class EWDoBetCallback extends EWCallbackEvent {

    public static Class<RPCEWDoBet.Response> clazz = RPCEWDoBet.Response.class;

    private RPCEWDoBet.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWDoBet.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWDoBet-res:" + response);
        long userId = this.response.userId;
        if (this.response.success) {
            long warId = this.response.innerReq.warId;
            int betMojo = this.response.innerReq.betMojo;
            int betServer = this.response.innerReq.betServer;
            long seasonIdx = this.response.seasonIdx;
            long loopIdx = this.response.loopIdx;
            String betStr = this.response.betStr;
            int orderId = this.response.orderId;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), betMojo);

            ExpeditionWarMailManager.tryCreateBetMail(userId, warId, seasonIdx, loopIdx, betServer, betMojo, betStr, orderId);
        }
        this.commitToSend(userId, response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}