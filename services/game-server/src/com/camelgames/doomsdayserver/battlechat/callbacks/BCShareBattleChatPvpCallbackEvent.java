package com.camelgames.doomsdayserver.battlechat.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCShareBattleChatPvp;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.world.BadWordManager;

public class BCShareBattleChatPvpCallbackEvent extends BCCallbackEvent {

    public static Class<RPCShareBattleChatPvp.Response> clazz = RPCShareBattleChatPvp.Response.class;

    private RPCShareBattleChatPvp.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCShareBattleChatPvp.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCShareBattleChatPvp-res:" + response);
        if (this.response.success) {
            long userId = this.response.innerReq.userId;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (this.response.topic != null) {
                this.response.topic.content = BadWordManager.instance.removeInvalidWords(this.response.topic.content);
            }
            this.response.userId = userId;
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getBattleChatShare());
        }
        this.commitToSend(this.response);
    }

    @Override
    public String getId() {
        return UUID.randomUUID().toString();
    }

}
