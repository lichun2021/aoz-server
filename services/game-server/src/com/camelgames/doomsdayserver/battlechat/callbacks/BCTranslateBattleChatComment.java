package com.camelgames.doomsdayserver.battlechat.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGoogleCloudTranslate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCTranslateBattleChatTopicComment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.WorldMessage;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;

public class BCTranslateBattleChatComment extends BCCallbackEvent {

    public static Class<RPCTranslateBattleChatTopicComment.Response> clazz = RPCTranslateBattleChatTopicComment.Response.class;
    
    private RPCTranslateBattleChatTopicComment.Response response;
    
    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTranslateBattleChatTopicComment.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTranslateBattleChatTopicComment-res:" + response);
        long userId = this.response.userId;
        if (this.response.success) {
            if (this.response.tranlateSucc) {
                if (this.response.comment != null) {
                    String txt = null;
                    if (this.response.comment.content != null) {
                        this.response.comment.content = BadWordManager.instance.removeInvalidWords(userId, this.response.comment.content);
                        txt = this.response.comment.content;
                    }
                    if (this.response.comment.content2 != null) {
                        this.response.comment.content2 = BadWordManager.instance.removeInvalidWords(userId, this.response.comment.content2);
                        txt = this.response.comment.content2;
                    }
                    if (txt != null) {
                        this.sendTranslateSucc(userId, txt, this.response.comment, this.response.chatType, this.response.innerReq.sid);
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
    
    private void sendTranslateSucc(long userId, String retTxt, ViewTopicComment vtc, int chatType, int sid) {
        RPCGoogleCloudTranslate.Response resp = new RPCGoogleCloudTranslate.Response();
        resp.txt = BadWordManager.instance.removeInvalidWords(userId, retTxt);
        resp.chatId = vtc.commentId;
        resp.chatType = chatType;
        ViewService.instance.fillResponseMessage(resp);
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
