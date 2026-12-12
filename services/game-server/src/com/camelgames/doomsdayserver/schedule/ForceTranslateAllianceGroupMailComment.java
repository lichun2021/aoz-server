package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.TranslatorTextType;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.googlecloudtranslate.CamelCloudTranslator;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.TextService;

public class ForceTranslateAllianceGroupMailComment extends ScheduleEvent {
    private List<Long> forceCNUsers;

    private String text;
    private UserInfo sender;
    private long atUserId;
    private long topicId;

    public ForceTranslateAllianceGroupMailComment(List<Long> forceCNUsers, String text, UserInfo sender, long topicId, long atUserId) {
        this.forceCNUsers = forceCNUsers;
        this.text = text;
        this.sender = sender;
        this.atUserId = atUserId;
        this.topicId = topicId;
    }

    @Override
    public void exec() {
        String cnText = CamelCloudTranslator.instance.doTranslate(sender.getId(), GameLanguage.zh_CN, sender.getFromServerId(), 0,
                TranslatorTextType.GroupMail.id(), text, sender.getLanguage());

        if (StringUtils.isEmpty(cnText)) {
            LoggerService.debug("ForceTranslateAllianceGroupMailComment translate failed! sender={}, input={}", sender.getId(), text);
        } else {
            MailText mailText = TextService.instance.createMailText(MailTextType.Content, GameLanguage.zh_CN, cnText);
            for (long receiverId : forceCNUsers) {
                Mails.sendGroupChatMailComment(sender, receiverId, topicId, mailText, atUserId);
            }
        }
    }

}
