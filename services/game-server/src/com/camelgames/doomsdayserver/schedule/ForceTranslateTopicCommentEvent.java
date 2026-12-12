package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.TranslatorTextType;
import com.camelgames.doomsdayserver.bean.trans.TopicCommentText;
import com.camelgames.doomsdayserver.bean.trans.TopicCommentTextTranslate;
import com.camelgames.doomsdayserver.googlecloudtranslate.CamelCloudTranslator;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.base.Strings;

public class ForceTranslateTopicCommentEvent extends ScheduleEvent {

    private long textId;

    public ForceTranslateTopicCommentEvent(long textId) {
        this.textId = textId;
    }

    @Override
    public void exec() {
        TopicCommentText text = TextService.instance.getText(TopicCommentText.class, textId);
        if (text == null) {
            LoggerService.debug("ForceTranslateTopicComment , can not find comment, id={}", textId);
        } else {
            WorldUser user = WorldUserManager.getInstance().getUserRead(text.getUserId());
            if (user == null) {
                LoggerService.debug("ForceTranslateTopicComment, can not find comment user!text id={}, user={}", textId, text.getUserId());
            } else {
                TopicCommentTextTranslate tran = TextService.instance.findTopicCommentTextTranslate(textId, GameLanguage.zh_CN.id());
                if (tran != null) {
                    LoggerService.debug("ForceTranslateTopicComment, already has zh_CN translation!id={}", textId);
                } else {
                    String originalText = text.getText(text.getDefaultLan());
                    String retTxt = CamelCloudTranslator.instance.doTranslate(text.getUserId(), GameLanguage.zh_CN, user.getFromServerId(), text.getId(),
                            TranslatorTextType.TopicComment.id(), originalText, text.getDefaultLan());

                    if (Strings.isNullOrEmpty(retTxt)) {
                        LoggerService.debug("ForceTranslateTopicComment, translate failed! textId={}, text={}", textId, originalText);
                    } else {
                        tran = new TopicCommentTextTranslate();
                        tran.setCommentId(textId);
                        tran.setTranLan(GameLanguage.zh_CN.id());
                        tran.setTranText(retTxt);
                        TextService.instance.createTopicCommentTextTranslate(tran);
                    }
                }
            }
        }
    }
}
