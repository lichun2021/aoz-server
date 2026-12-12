package com.camelgames.doomsdayserver.googlecloudtranslate.schedule;

import java.util.UUID;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.MailCo;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.trans.AllianceChatText;
import com.camelgames.doomsdayserver.bean.trans.TopicCommentText;
import com.camelgames.doomsdayserver.bean.trans.TopicCommentTextTranslate;
import com.camelgames.doomsdayserver.bean.trans.TopicContentText;
import com.camelgames.doomsdayserver.bean.trans.TopicContentTextTranslate;
import com.camelgames.doomsdayserver.googlecloudtranslate.CamelCloudTranslator;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGoogleCloudTranslate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCTranslateBattleChatTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCTranslateBattleChatTopicComment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.doomsdayserver.rpc.impl.BattleChatHandler;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.MailManager;
import com.camelgames.doomsdayserver.world.WorldMessage;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.base.Strings;

public class CamelCloudTranslatorEvent extends ScheduleEvent {

    private final long userId;
    private final long chatType;
    private final long chatId;
    private final int sid;

    public CamelCloudTranslatorEvent(long userId, long chatType, long chatId, int sid) {
        this.userId = userId;
        this.chatType = chatType;
        this.chatId = chatId;
        this.sid = sid;
    }
    
    private void translateBattleChatTopicInfo(UserInfo user) {
        RPCTranslateBattleChatTopic.Request request = new RPCTranslateBattleChatTopic.Request();
        request.chatId = chatId;
        request.language = user.getLanguage().id();
        request.sid = sid;
        BattleChatHandler.routeMsg(user, request);
    }
    
    private void translateBattleChatTopicComment(UserInfo user) {
        RPCTranslateBattleChatTopicComment.Request request = new RPCTranslateBattleChatTopicComment.Request();
        request.chatId = chatId;
        request.language = user.getLanguage().id();
        request.sid = sid;
        BattleChatHandler.routeMsg(user, request);
    }

    private void translateTopicInfo(UserInfo user) {
        TopicInfo topic = ChatService.instance.findTopic(chatId);
        if (topic == null) {
            sendTranslateFail("cloudtran user {} type {} cid {} is null", user.getId(), chatType, chatId);
            return;
        }
        TopicContentText content = TextService.instance.getText(TopicContentText.class, topic.getTextId());
        if (content == null) {
            sendTranslateFail("cloudtran user {} type {} cid {} is null", user.getId(), chatType, chatId);
            return;
        }
        if (content.getDefaultLan() == user.getLanguage()) {
            sendTranslateFail("cloudtran user {} type {} cid {} def lan is same", user.getId(), chatType, chatId);
            return;
        }
        TopicContentTextTranslate tran = TextService.instance.findTopicContentTextTranslate(content.getId(), user.getLanguage().id());
        if (tran == null) {
            String retTxt = CamelCloudTranslator.instance.doTranslate(user, chatId, chatType, content);
            if (Strings.isNullOrEmpty(retTxt)) {
                sendTranslateFail("cloudtran user {} type {} cid {} translate is empty", user.getId(), chatType, chatId);
                return;
            }
            tran = new TopicContentTextTranslate();
            tran.setContentId(content.getId());
            tran.setTranLan(user.getLanguage().id());
            tran.setTranText(retTxt);
            TextService.instance.createTopicContentTextTranslate(tran);
        }
        sendTranslateSucc(tran.getTranText(), ViewService.instance.createViewTopic(chatId, user.getId()));
    }

    private void translateTopicComment(UserInfo user) {
        TopicCommentText comment = ChatService.instance.findComment(chatId);
        if (comment == null) {
            sendTranslateFail("cloudtran user {} type {} cid {} is null", user.getId(), chatType, chatId);
            return;
        }
        if (comment.getDefaultLan() == user.getLanguage()) {
            sendTranslateFail("cloudtran user {} type {} cid {} def lan is same", user.getId(), chatType, chatId);
            return;
        }
        TopicCommentTextTranslate tran = TextService.instance.findTopicCommentTextTranslate(comment.getId(), user.getLanguage().id());
        if (tran == null) {
            String retTxt = CamelCloudTranslator.instance.doTranslate(user, chatId, chatType, comment);
            if (Strings.isNullOrEmpty(retTxt)) {
                sendTranslateFail("cloudtran user {} type {} cid {} translate is empty", user.getId(), chatType, chatId);
                return;
            }
            tran = new TopicCommentTextTranslate();
            tran.setCommentId(comment.getId());
            tran.setTranLan(user.getLanguage().id());
            tran.setTranText(retTxt);
            TextService.instance.createTopicCommentTextTranslate(tran);
        }
        sendTranslateSucc(tran.getTranText(), null);
    }

    private void translateAllianceChat(UserInfo user) {
        AllianceChat chat = ChatService.instance.findAllianceChat(chatId);
        if (chat == null) {
            sendTranslateFail("cloudtran user {} type {} cid {} is null", user.getId(), chatType, chatId);
            return;
        }
        AllianceChatText content = TextService.instance.getText(AllianceChatText.class, chat.getTextId());
        if (content == null) {
            sendTranslateFail("cloudtran user {} type {} cid {} is null", user.getId(), chatType, chatId);
            return;
        }
        if (Strings.isNullOrEmpty(content.getText(user.getLanguage()))) {
            String retTxt = CamelCloudTranslator.instance.doTranslate(user, chatId, chatType, content);
            if (Strings.isNullOrEmpty(retTxt)) {
                sendTranslateFail("cloudtran user {} type {} cid {} translate is empty", user.getId(), chatType, chatId);
                return;
            }
            content.setText(user.getLanguage(), retTxt);
            TextService.instance.update(content);
        }
        sendTranslateSucc(content.getText(user.getLanguage()), null);
    }

    private void translateMail(UserInfo user) {
        MailCo mailCo = MailService.instance.findById(MailCo.class, user.getId(), chatId);
        if (mailCo == null) {
            sendTranslateFail("cloudtran user {} type {} cid {} is null", user.getId(), chatType, chatId);
            return;
        }
        Class<? extends MailBasic> clazz = MailManager.MailTypeCo.get(mailCo.getMailType());
        MailBasic mail = MailService.instance.findById(clazz, user.getId(), chatId);
        if (mail == null) {
            sendTranslateFail("cloudtran user {} type {} cid {} is null", user.getId(), chatType, chatId);
            return;
        }
        MailText content = TextService.instance.getText(MailText.class, mail.getContent());
        if (content == null) {
            sendTranslateFail("cloudtran user {} type {} cid {} is null", user.getId(), chatType, chatId);
            return;
        }
        if (Strings.isNullOrEmpty(content.getText(user.getLanguage()))) {
            String retTxt = CamelCloudTranslator.instance.doTranslate(user, chatId, chatType, content);
            if (Strings.isNullOrEmpty(retTxt)) {
                sendTranslateFail("cloudtran user {} type {} cid {} translate is empty", user.getId(), chatType, chatId);
                return;
            }
            content.setText(user.getLanguage(), retTxt);
            TextService.instance.update(content);
        }
        sendTranslateSucc(content.getText(user.getLanguage()), null);
    }

    @Override
    public void exec() {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (chatType == 1) {
            translateTopicInfo(user);
        }
        if (chatType == 2) {
            translateTopicComment(user);
        }
        if (chatType == 3 || chatType == GameEnums.ViewChatType.AlliBattle.id()) {
            translateAllianceChat(user);
        }
        if (chatType == 5) {
            translateMail(user);
        }
        if (chatType == 7) {
            translateBattleChatTopicInfo(user);
        }
        if (chatType == 8) {
            translateBattleChatTopicComment(user);
        }
    }

    private void sendTranslateSucc(String retTxt, ViewTopic vt) {
        RPCGoogleCloudTranslate.Response resp = new RPCGoogleCloudTranslate.Response();
        resp.txt = BadWordManager.instance.removeInvalidWords(userId, retTxt);
        resp.chatId = chatId;
        resp.chatType = chatType;
        ViewService.instance.fillResponseMessage(resp);
        if (vt != null) {
            resp.commonResponse.getUpdate().add(vt);
        }
        resp.sid = sid;

        //LoggerService.debug("after trans send success msg is : sid={} chatType={} text={}", sid, resp.chatType, resp.txt);

        WorldMessageManager.instance.commitToSend(new WorldMessage(userId, resp));
    }

    private void sendTranslateFail(String string, Object... params) {
        LoggerService.debug(string, params);
        RPCGoogleCloudTranslate.Response resp = new RPCGoogleCloudTranslate.Response();
        resp.success = false;
        resp.error = RPCErrorType.ErrorDataError.id();
        resp.sid = sid;
        WorldMessageManager.instance.commitToSend(new WorldMessage(userId, resp));
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
