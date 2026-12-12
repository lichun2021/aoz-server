package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.TranslatorTextType;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.trans.TopicContentText;
import com.camelgames.doomsdayserver.bean.trans.TopicContentTextTranslate;
import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.doomsdayserver.googlecloudtranslate.CamelCloudTranslator;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.base.Strings;

public class ForceTranslateTopicEvent extends ScheduleEvent {

    private long topicId;

    public ForceTranslateTopicEvent(long topicId) {
        this.topicId = topicId;
    }

    @Override
    public void exec() {
        TopicInfo topic = ChatService.instance.findTopic(topicId);
        if (topic == null) {
            LoggerService.debug("ForceTranslateTopicEvent, can not find topic!id={}", topicId);
            return;
        } else if (topic.getTextId() == TransBasic.NO_TEXT) {
            LoggerService.debug("ForceTranslateTopicEvent, topic textId is NO_TEXT!id={}", topicId);
            return;
        }

        TopicContentText text = TextService.instance.getText(TopicContentText.class, topic.getTextId());

        if (text == null) {
            LoggerService.debug("ForceTranslateTopicEvent , can not find topic text! topic id={}, text id={}", topicId, topic.getTextId());
        } else {
            long sender = topic.getUserId();
            WorldUser user = WorldUserManager.getInstance().getUserRead(sender);
            if (user == null) {
                LoggerService.debug("ForceTranslateTopicEvent, can not find topic user!topic id={}, user={}", topicId, sender);
            } else {
                TopicContentTextTranslate tran = TextService.instance.findTopicContentTextTranslate(topic.getTextId(), GameLanguage.zh_CN.id());
                if (tran != null) {
                    LoggerService.debug("ForceTranslateTopicEvent, already has zh_CN translation!topic id={}", topic.getId());
                } else {
                    String originalText = text.getText(text.getDefaultLan());
                    String retTxt = CamelCloudTranslator.instance.doTranslate(sender, GameLanguage.zh_CN, user.getFromServerId(), text.getId(),
                            TranslatorTextType.Topic.id(), originalText, text.getDefaultLan());

                    if (Strings.isNullOrEmpty(retTxt)) {
                        LoggerService.debug("ForceTranslateTopicEvent, translate failed! textId={}, text={}", topic.getTextId(), originalText);
                    } else {
                        tran = new TopicContentTextTranslate();
                        tran.setContentId(topic.getTextId());
                        tran.setTranLan(GameLanguage.zh_CN.id());
                        tran.setTranText(retTxt);
                        TextService.instance.createTopicContentTextTranslate(tran);
                        if (!SystemConfigService.instance.isForceForbiddenCN()) {
                            ChatService.instance.pushCreateTopicMessageToWorldCN(topic);
                        }
                    }
                }
            }
        }
    }
}
