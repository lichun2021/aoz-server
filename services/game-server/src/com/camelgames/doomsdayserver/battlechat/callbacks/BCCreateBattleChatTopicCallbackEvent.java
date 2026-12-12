package com.camelgames.doomsdayserver.battlechat.callbacks;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.battlechat.BattleChatType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCCreateBattleChatTopic;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ForceTranslateBattleChatTopicEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryGiveFlowerActivityManager;
import com.camelgames.doomsdayserver.world.BadWordManager;

import java.util.UUID;

public class BCCreateBattleChatTopicCallbackEvent extends BCCallbackEvent {

    public static Class<RPCCreateBattleChatTopic.Response> clazz = RPCCreateBattleChatTopic.Response.class;

    private RPCCreateBattleChatTopic.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCreateBattleChatTopic.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCCreateBattleChatTopic-res:" + response);
        if (this.response.success) {
            long userId = this.response.innerReq.userId;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (this.response.topic != null) {
                if (this.response.topic.content != null) {
                    this.response.topic.content = BadWordManager.instance.removeInvalidWords(this.response.topic.content);
                }
                if (this.response.topic.content2 != null) {
                    this.response.topic.content2 = BadWordManager.instance.removeInvalidWords(this.response.topic.content2);
                }
                if (this.response.innerReq.warType == BattleChatType.GiveFlower.id()) {
                    FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
                    if (conf != null) {
                        RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), conf.getChatCost());
                    }
                } else {
                    RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getBattleChatTopic());
                }
            }
            if (this.response.alliBattleChat != null) {
                this.response.alliBattleChat.message = BadWordManager.instance.removeInvalidWords(this.response.alliBattleChat.message);
                RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getBattleChatAlliBattle());
            }
            this.response.userId = userId;
            
            if (user.getLanguage() != GameLanguage.zh_CN) {
                RequestContext.addOutLinkEvent(new ForceTranslateBattleChatTopicEvent(this.response.topic.id, user));
            }
        }
        this.commitToSend(this.response);
    }

    @Override
    public String getId() {
        return UUID.randomUUID().toString();
    }

}
