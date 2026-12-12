package com.camelgames.doomsdayserver.battlechat.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGoogleCloudTranslate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCTranslateBattleChatTopic;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.WorldMessage;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;

public class BCTranslateBattleChatTopic extends BCCallbackEvent {

    public static Class<RPCTranslateBattleChatTopic.Response> clazz = RPCTranslateBattleChatTopic.Response.class;
    
    private RPCTranslateBattleChatTopic.Response response;
    
    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTranslateBattleChatTopic.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTranslateBattleChatTopic-res:" + response);
        long userId = this.response.userId;
        if (this.response.success) {
            if (this.response.tranlateSucc) {
                if (this.response.topic != null) {
                    String txt = null;
                    if (this.response.topic.content != null) {
                        this.response.topic.content = BadWordManager.instance.removeInvalidWords(userId, this.response.topic.content);
                        txt = this.response.topic.content;
                    }
                    if (this.response.topic.content2 != null) {
                        this.response.topic.content2 = BadWordManager.instance.removeInvalidWords(userId, this.response.topic.content2);
                        txt = this.response.topic.content2;
                    }
                    if (txt != null) {
                        this.sendTranslateSucc(userId, txt, this.response.topic, this.response.chatType, this.response.innerReq.sid);
                    } else {
                        this.sendTranslateFail(userId, this.response.innerReq.sid);
                    }
                } else {
                    this.sendTranslateFail(userId, this.response.innerReq.sid);
                }
            } else {
                this.sendTranslateFail(userId, this.response.innerReq.sid);
            }
        }
    }

    private void sendTranslateSucc(long userId, String retTxt, ViewTopic vt, int chatType, int sid) {
        RPCGoogleCloudTranslate.Response resp = new RPCGoogleCloudTranslate.Response();
        resp.txt = BadWordManager.instance.removeInvalidWords(userId, retTxt);
        resp.chatId = vt.id;
        resp.chatType = chatType;
        ViewService.instance.fillResponseMessage(resp);
        if (vt != null) {
            resp.commonResponse.getUpdate().add(vt);
        }
        resp.sid = sid;

        WorldMessageManager.instance.commitToSend(new WorldMessage(userId, resp));
    }

    private void sendTranslateFail(long userId, int sid) {
        RPCGoogleCloudTranslate.Response resp = new RPCGoogleCloudTranslate.Response();
        resp.success = false;
        resp.error = RPCErrorType.ErrorDataError.id();
        resp.sid = sid;
        WorldMessageManager.instance.commitToSend(new WorldMessage(userId, resp));
    }
    
}
