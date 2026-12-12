package com.camelgames.doomsdayserver.schedule;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SingleChatMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.googlecloudtranslate.CamelCloudTranslator;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.world.BadWordManager;

public class ForceTranslateSingleMailEvent extends ScheduleEvent {

    private SingleChatMail recvMail;
    private String originalContent;
    private GameLanguage lan;

    public ForceTranslateSingleMailEvent(SingleChatMail recvMail, String originalContent, GameLanguage lan) {
        this.recvMail = recvMail;
        this.originalContent = originalContent;
        this.lan = lan;
    }

    @Override
    public void exec() {
        long recvUserId = recvMail.getReceiver();
        MailText text = TextService.instance.getText(MailText.class, recvUserId, recvMail.getContent());
        if (text == null) {
            LoggerService.debug("ForceTranslateSingleMailEvent, can not find text!recvUserId={}, contentId={}", recvUserId, recvMail.getContent());
        } else {
            UserInfo recvUser = AccountService.instance.getUserInfo(recvUserId);
            String translateText = CamelCloudTranslator.instance.doTranslate(recvUserId, lan, recvUser.getFromServerId(), 0, 5, this.originalContent,
                    text.getDefaultLan());
            translateText = BadWordManager.instance.removeInvalidWords(recvUser.getId(), translateText);
            text.setDefaultLan(lan);
            text.setText(lan, translateText);
            TextService.instance.update(text);
            List<MailBasic> mails = new ArrayList<MailBasic>();
            mails.add(recvMail);
            if (recvUser.getFromServerId() == ConstantConfig.server_id) {
                MailService.instance.createLocalMails(mails, false);
            } else {
                MailService.instance.createCrossMails(mails, false, recvUser.getFromServerId());
            }

        }
    }

}
