package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.TranslatorTextType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.trans.AllianceChatText;
import com.camelgames.doomsdayserver.googlecloudtranslate.CamelCloudTranslator;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TextService;
import com.google.common.base.Strings;

public class ForceTranslateAllianceChat extends ScheduleEvent {

    private AllianceChat allianceChat;

    public ForceTranslateAllianceChat(AllianceChat allianceChat) {
        this.allianceChat = allianceChat;
    }

    @Override
    public void exec() {
        if (allianceChat.getTextId() > 0) {
            AllianceChatText text = TextService.instance.getText(AllianceChatText.class, allianceChat.getUserId(), allianceChat.getTextId());
            if (text == null) {
                LoggerService.debug("ForceTranslateAllianceChat, can not find text!userId={}, textId={}", allianceChat.getUserId(), allianceChat.getTextId());
            } else {
                UserInfo user = AccountService.instance.getUserInfo(allianceChat.getUserId());
                String originalText = text.getText(text.getDefaultLan());
                String retTxt = CamelCloudTranslator.instance.doTranslate(user.getId(), GameLanguage.zh_CN, user.getFromServerId(), text.getId(),
                        TranslatorTextType.AllianceChat.id(),
                        originalText, text.getDefaultLan());
                if (Strings.isNullOrEmpty(retTxt)) {
                    LoggerService.debug("ForceTranslateAllianceChat, translate failed!user={}, textId={}, original text={}", user.getId(), text.getId(),
                            originalText);
                } else {
                    text.setText(GameLanguage.zh_CN, retTxt);
                    TextService.instance.update(text);
                    ChatService.instance.pushAllianceChatToAlliance(allianceChat, true);
                }
            }
        }
    }

}
