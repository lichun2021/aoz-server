package com.camelgames.doomsdayserver.battlechat.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCCreateBattleChatComment;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ForceTranslateBattleChatTopicCommentEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.world.BadWordManager;

public class BCCreateBattleChatCommentCallbackEvent extends BCCallbackEvent {

    public static Class<RPCCreateBattleChatComment.Response> clazz = RPCCreateBattleChatComment.Response.class;

    private RPCCreateBattleChatComment.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCreateBattleChatComment.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCCreateBattleChatComment-res:" + response);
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
            }
            if (this.response.comment != null) {
                if (this.response.comment.content != null) {
                    this.response.comment.content = BadWordManager.instance.removeInvalidWords(this.response.comment.content);
                }
                if (this.response.comment.content2 != null) {
                    this.response.comment.content2 = BadWordManager.instance.removeInvalidWords(this.response.comment.content2);
                }
            }
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getBattleChatComment());
            if (user.getLanguage() != GameLanguage.zh_CN) {
                RequestContext.addOutLinkEvent(new ForceTranslateBattleChatTopicCommentEvent(this.response.comment.commentId, user));
            }
        }
        
        this.commitToSend(this.response);
    }

    @Override
    public String getId() {
        return UUID.randomUUID().toString();
    }

}
