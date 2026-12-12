package com.camelgames.doomsdayserver.battlechat.callbacks;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCShareBattleChatGiveFlower;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryGiveFlowerActivityManager;
import com.camelgames.doomsdayserver.world.BadWordManager;

import java.util.UUID;

public class BCShareBattleChatGiveFlowerCallbackEvent extends BCCallbackEvent {

    public static Class<RPCShareBattleChatGiveFlower.Response> clazz = RPCShareBattleChatGiveFlower.Response.class;

    private RPCShareBattleChatGiveFlower.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCShareBattleChatGiveFlower.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCShareBattleChatGiveFlower res:" + response);
        if (this.response.success) {
            long userId = this.response.innerReq.userId;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (this.response.topic != null) {
                this.response.topic.content = BadWordManager.instance.removeInvalidWords(this.response.topic.content);
            }
            this.response.userId = userId;
            FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
            if (conf != null) {
                RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), conf.getShareActivity());
            }
        }
        this.commitToSend(this.response);
    }

    @Override
    public String getId() {
        return UUID.randomUUID().toString();
    }
}
