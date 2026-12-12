package com.camelgames.doomsdayserver.service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.MailLanguageText;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.trans.AllianceAgendaCommentText;
import com.camelgames.doomsdayserver.bean.trans.AllianceAgendaTitleText;
import com.camelgames.doomsdayserver.bean.trans.AllianceChatText;
import com.camelgames.doomsdayserver.bean.trans.TopicCommentText;
import com.camelgames.doomsdayserver.bean.trans.TopicCommentTextTranslate;
import com.camelgames.doomsdayserver.bean.trans.TopicContentText;
import com.camelgames.doomsdayserver.bean.trans.TopicContentTextTranslate;
import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.trans.TranslateCacher;
import com.camelgames.doomsdayserver.trans.TranslateManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.storage.DBSelector;
import com.camelgames.tools.Time;

public class TextService {

    public static TextService instance;

    protected GameStorageManager storageManager;

    public TextService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends TransBasic> void create(DBSelector dbSelector, T t) {
        this.storageManager.create(t, dbSelector);
        TranslateCacher.instance.addToCache(t);
    }

    public <T extends TransBasic> void create(T t) {
        this.storageManager.create(t);
        TranslateCacher.instance.addToCache(t);
    }

    public <T extends TransBasic> void delete(T t) {
        this.storageManager.delete(t);
    }

    public <T extends TransBasic> void update(T t) {
        this.storageManager.update(t);
        TranslateCacher.instance.addToCache(t);
    }

    public void loadMailLanguageTextList(long userId, MailText text) {
        if (text != null) {
            List<MailLanguageText> texts = this.storageManager.query(MailLanguageText.class, text.getId(), new DBSelector(UserInfo.class, userId));
            for (MailLanguageText languageText : texts) {
                if (!StringUtils.isEmpty(languageText.getText())) {
                    text.setText(languageText.getLanguage(), languageText.getText());
                }
            }
        }
    }

    public void addMailLanguageText(MailText mailText, GameLanguage lan, String text) {
        MailLanguageText lanText = new MailLanguageText();
        lanText.setText(text);
        lanText.setTextId(mailText.getId());
        lanText.setLanguage(lan);
        this.storageManager.create(lanText);
    }

    public <T extends TransBasic> T getText(Class<T> clazz, long id) {
        return getText(clazz, -1, id);
    }

    public <T extends TransBasic> T getText(Class<T> clazz, long userId, long id) {
        return getText(clazz, userId, id, true);
    }

    public <T extends TransBasic> T getText(Class<T> clazz, long userId, long id, boolean needAddToCache) {
        if (id == TransBasic.NO_TEXT) {
            return null;
        }
        T text = TranslateCacher.instance.findText(clazz, id);
        if (text == null) {
            text = this.storageManager.get(clazz, id, new DBSelector(UserInfo.class, userId));
            if (clazz == MailText.class && text != null) {
                loadMailLanguageTextList(userId, (MailText) text);
            }
            if (text != null && needAddToCache) {
                TranslateCacher.instance.addToCache(text);
            }
        }
        return text;
    }

    public <T extends TransBasic> void delete(Class<T> clazz, long id) {
        delete(clazz, -1, id);
    }

    public <T extends TransBasic> void delete(Class<T> clazz, long userId, long id) {
        T t = getText(clazz, userId, id, false);
        if (t != null)
            delete(t);
    }

    public AllianceChatText createAllianceChatText(GameLanguage lan, String text) {
        AllianceChatText obj = new AllianceChatText();
        obj.setSendTime(Time.nowInt());
        obj.setText(lan, text);
        obj.setDefaultLan(lan);
        TextService.instance.create(obj);
        return obj;
    }

    public TopicContentText createTopicContentText(GameLanguage lan, String text) {
        TopicContentText obj = new TopicContentText();
        obj.setSendTime(Time.nowInt());
        obj.setText(lan, text);
        obj.setDefaultLan(lan);
        TextService.instance.create(obj);
        return obj;
    }

    public int getDateId(long time) {
        return Integer.parseInt(new SimpleDateFormat("yyyyMMdd").format(new Date(time)).replace("-", ""));
    }

    public TopicCommentText createTopicCommentText(UserInfo user, String text, Long atUserId, long topicId, Integer gif) {
        TopicCommentText obj = new TopicCommentText();
        obj.setUserId(user.getId());
        obj.setSendTime(Time.nowInt());
        obj.setText(user.getLanguage(), text);
        obj.setDefaultLan(user.getLanguage());
        if (atUserId != null && atUserId != UserInfo.ADMIN_USER && atUserId != UserInfo.NO_USER) {
            obj.setAtUserId(atUserId);
        }
        obj.setDateId(getDateId(Time.nowLong()));
        obj.setTopicId(topicId);
        if (gif != null) {
            obj.setGif(gif);
        }

        TextService.instance.create(obj);
        return obj;
    }
    
    public TopicCommentText createTopicCommentText(UserInfo user, long topicId, int emoji) {
        TopicCommentText obj = new TopicCommentText();
        obj.setUserId(user.getId());
        obj.setSendTime(Time.nowInt());
        obj.setDefaultLan(user.getLanguage());
        obj.setDateId(getDateId(Time.nowLong()));
        obj.setTopicId(topicId);
        obj.setEmojiGid(emoji);
        TextService.instance.create(obj);
        return obj;
    }

    public MailText createMailText(long userId, MailTextType type, GameLanguage lan, String text) {
        MailText obj = new MailText();
        obj.setType(type);
        obj.setSendTime(Time.nowInt());
        obj.setText(lan, text);
        obj.setDefaultLan(lan);
        if (userId == -1) {
            TextService.instance.create(obj);
        } else {
            TextService.instance.create(new DBSelector(UserInfo.class, userId), obj);
        }
        return obj;
    }

    public MailText createMailText(MailTextType type, GameLanguage lan, String text) {
        return createMailText(-1, type, lan, text);
    }

    public boolean needTranslate(WorldUser user, TransBasic text) {
        return ConstantConfig.enable_trans && !text.hasText(user.getLanguage()) && TranslateManager.instance.isValid();
    }

    public String getTopicContentTextTranslateStr(long contentId, int lan) {
        TopicContentTextTranslate tran = this.findTopicContentTextTranslate(contentId, lan);
        return tran == null ? "" : tran.getTranText();
    }

    public TopicContentTextTranslate findTopicContentTextTranslate(long contentId, int lan) {
        List<TopicContentTextTranslate> list = this.storageManager.query(TopicContentTextTranslate.class, contentId);
        for (TopicContentTextTranslate l : list) {
            if (l.getTranLan() == lan) {
                return l;
            }
        }
        return null;
    }

    public void createTopicContentTextTranslate(TopicContentTextTranslate tran) {
        this.storageManager.create(tran);
    }

    public String getTopicCommentTextTranslateStr(long commentId, int lan) {
        TopicCommentTextTranslate tran = this.findTopicCommentTextTranslate(commentId, lan);
        return tran == null ? "" : tran.getTranText();
    }

    public TopicCommentTextTranslate findTopicCommentTextTranslate(long commentId, int lan) {
        List<TopicCommentTextTranslate> list = this.storageManager.query(TopicCommentTextTranslate.class, commentId);
        for (TopicCommentTextTranslate l : list) {
            if (l.getTranLan() == lan) {
                return l;
            }
        }
        return null;
    }

    public void createTopicCommentTextTranslate(TopicCommentTextTranslate tran) {
        this.storageManager.create(tran);
    }
    
    public AllianceAgendaTitleText createAllianceTitleText(GameLanguage lan, String text) {
    	AllianceAgendaTitleText obj = new AllianceAgendaTitleText();
        obj.setSendTime(Time.nowInt());
        obj.setText(lan, text);
        obj.setDefaultLan(lan);
        TextService.instance.create(obj);
        return obj;
    }
    
    public AllianceAgendaCommentText createAllianceCommentText(GameLanguage lan, String text) {
    	AllianceAgendaCommentText obj = new AllianceAgendaCommentText();
        obj.setSendTime(Time.nowInt());
        obj.setText(lan, text);
        obj.setDefaultLan(lan);
        TextService.instance.create(obj);
        return obj;
    }

}
