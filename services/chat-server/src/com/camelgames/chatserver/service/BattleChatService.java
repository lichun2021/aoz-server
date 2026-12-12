package com.camelgames.chatserver.service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.IdEnum;
import com.camelgames.chatserver.GameStorageManager;
import com.camelgames.chatserver.schedule.ClearBattleChatDataEvent;
import com.camelgames.chatserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatComment;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatLike;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatShare;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTip;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopic;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopicContentText;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopicContentTextTranslate;
import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.doomsdayserver.googlecloudtranslate.MicrosoftCloudTranslateManager;
import com.camelgames.doomsdayserver.googlecloudtranslate.bean.CamelCloudTranslateLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.doomsdayserver.trans.TranslateCacher;
import com.camelgames.storage.RamCache;
import com.camelgames.tools.MD5;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;

public class BattleChatService {

    public static BattleChatService instance;
    private RamCache cache = null; //onBootstrap会初始化
    
    protected GameStorageManager storageManager;

    public BattleChatService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createTopic(BattleChatTopic topic) {
        this.storageManager.create(topic);
    }

    public void updateTopic(BattleChatTopic topic) {
        this.storageManager.update(topic);
    }

    public void deleteTopic(BattleChatTopic topic) {
        this.storageManager.delete(topic);
    }

    public void createComment(BattleChatComment comment) {
        this.storageManager.create(comment);
    }

    public void updateComment(BattleChatComment comment) {
        this.storageManager.update(comment);
    }

    public void deleteComment(BattleChatComment comment) {
        this.storageManager.delete(comment);
    }

    public void createLike(BattleChatLike like) {
        this.storageManager.create(like);
    }

    public void updateLike(BattleChatLike like) {
        this.storageManager.update(like);
    }

    public void createTip(BattleChatTip tip) {
        this.storageManager.create(tip);
    }

    public void updateTip(BattleChatTip tip) {
        this.storageManager.update(tip);
    }

    public void deleteTip(BattleChatTip tip) {
        this.storageManager.delete(tip);
    }

    public BattleChatTopic findTopic(long topicId) {
        return this.storageManager.get(BattleChatTopic.class, topicId);
    }

    public List<BattleChatLike> findLikes(long topicId) {
        return this.storageManager.query(BattleChatLike.class, topicId);
    }

    public List<BattleChatTip> findTips(long topicId) {
        return this.storageManager.query(BattleChatTip.class, topicId);
    }

    public int getTipNum(long topicId, long userId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select sum(change_num) from " + BattleChatTip.EntryTableName + " where topic_id=" + topicId
                + " and user_id=" + userId, new Object[] {});
    }

    public BattleChatComment findComment(long commentId) {
        return this.storageManager.get(BattleChatComment.class, commentId);
    }

    public BattleChatLike findLike(long topicId, long userId) {
        List<BattleChatLike> likes = this.findLikes(topicId);
        for (BattleChatLike like : likes) {
            if (like.getUserId() == userId)
                return like;
        }
        return null;
    }

    public BattleChatShare findShare(long id) {
        return this.storageManager.get(BattleChatShare.class, id);
    }

    public void createShare(BattleChatShare share) {
        this.storageManager.create(share);
    }

    public void onBootstrap() {
        ScheduleEventManager.instance.submit(new ClearBattleChatDataEvent());
        cache = new RamCache("CamelCloudTranslator");
        cache.setDefaultxLifeTime(3600 * 24 * 1000l);
    }

    public boolean isFollowTopic(long userId, long topicId) {
        BattleChatTopic topic = this.findTopic(topicId);
        if (topic == null) {
            return false;
        }
        if (topic.getUserId() == userId) {
            return true;
        }
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + BattleChatComment.EntryTableName + " where topic_id=" + topicId
                + " and user_id=" + userId) > 0;
    }

    public void tryCreateTip(long userId, long topicId, long battleId) {
        List<BattleChatTip> tips = this.findTips(topicId);
        for (BattleChatTip tip : tips) {
            if (tip.getUserId() == userId) {
                return;
            }
        }
        BattleChatTip tip = new BattleChatTip();
        tip.setTopicId(topicId);
        tip.setBattleId(battleId);
        tip.setUserId(userId);
        tip.setChangeNum(0);
        tip.setCreateTime(Time.nowLong());
        this.createTip(tip);
    }
    
    public BattleChatTopicContentText createTopicContextText(GameLanguage lan, String text) {
        BattleChatTopicContentText obj = new BattleChatTopicContentText();
        obj.setSendTime(Time.nowInt());
        obj.setText(lan, text);
        obj.setDefaultLan(lan);
        this.create(obj);
        return obj;
    }
    
    public void create(BattleChatTopicContentText entry) {
        this.storageManager.create(entry);
    }
    
    public void create(BattleChatTopicContentTextTranslate tran) {
        this.storageManager.create(tran);
    }
    
    public <T extends TransBasic> T getText(Class<T> clazz, long id) {
        if (id == -1) {
            return null;
        }
        T text = TranslateCacher.instance.findText(clazz, id);
        if (text == null) {
            text = this.storageManager.get(clazz, id);
            if (text != null) {
                TranslateCacher.instance.addToCache(text);
            }
        }
        return text;
    }
    
    public void fillTopicContent(ViewTopic topic, GameLanguage lan) {
        if (topic.textId != -1) {
            BattleChatTopicContentText contentText = getText(BattleChatTopicContentText.class, topic.textId);
            if (contentText != null) {
                GameLanguage fromLan = contentText.getDefaultLan();
                topic.content = contentText.getText(fromLan);
                if (lan != fromLan) {
                    topic.content2 = this.getTopicContentTextTranslateStr(contentText.getId(), lan.id());
                    if (StringUtils.isEmpty(topic.content2) || StringUtils.equals(topic.content, topic.content2)) {
                        topic.content2 = null;
                    }
                }
            }
        }
    }
    
    public void fillTopicComment(ViewTopicComment comment, GameLanguage lan) {
        if (comment.textId != -1) {
            BattleChatTopicContentText contentText = getText(BattleChatTopicContentText.class, comment.textId);
            if (contentText != null) {
                GameLanguage fromLan = contentText.getDefaultLan();
                comment.content = contentText.getText(fromLan);
                if (lan != fromLan) {
                    comment.content2 = this.getTopicContentTextTranslateStr(contentText.getId(), lan.id());
                    if (StringUtils.isEmpty(comment.content2) || StringUtils.equals(comment.content, comment.content2)) {
                        comment.content2 = null;
                    }
                }
            }
        }
    }
    
    public BattleChatTopicContentTextTranslate findTopicContentTextTranslate(long contentId, int lan) {
        List<BattleChatTopicContentTextTranslate> list = this.storageManager.query(BattleChatTopicContentTextTranslate.class, contentId);
        for (BattleChatTopicContentTextTranslate l : list) {
            if (l.getTranLan() == lan) {
                return l;
            }
        }
        return null;
    }
    
    public String getTopicContentTextTranslateStr(long contentId, int lan) {
        BattleChatTopicContentTextTranslate tran = this.findTopicContentTextTranslate(contentId, lan);
        return tran == null ? "" : tran.getTranText();
    }
    
    private boolean tranlateText(long userId, long chatId, int lan, int serverId, long textId, int chatType) {
        BattleChatTopicContentText content = this.getText(BattleChatTopicContentText.class, textId);
        if (content == null) {
            LoggerService.debug("translate cid {} content is null", chatId);
            return false;
        }
        if (content.getDefaultLan().id() == lan) {
            LoggerService.debug("translate cid {} def lan is same", chatId);
            return false;
        }
        BattleChatTopicContentTextTranslate tran = this.findTopicContentTextTranslate(content.getId(), lan);
        if (tran == null) {
            String retText = this.doTranslate(userId, lan, serverId, chatId, content.getText(content.getDefaultLan()),
                    content.getDefaultLan(), chatType);
            if (Strings.isNullOrEmpty(retText)) {
                LoggerService.debug("translate cid {} translate is empty", chatId);
                return false;
            }
            tran = new BattleChatTopicContentTextTranslate();
            tran.setContentId(content.getId());
            tran.setTranLan(lan);
            tran.setTranText(retText);
            this.create(tran);
        }
        return true;
    }
    
    public boolean translateBattleChatTopicComment(long userId, long chatId, int lan, int serverId) {
        BattleChatComment comment = this.findComment(chatId);
        if (comment == null) {
            LoggerService.debug("translate cid {} is null", chatId);
            return false;
        }
        if (comment.getTextId() == -1) {
            LoggerService.debug("translate cid {} no text", chatId);
            return false;
        }
        return tranlateText(userId, chatId, lan, serverId, comment.getTextId(), 8);
    }
    
    public boolean translateBattleChatTopic(long userId, long chatId, int lan, int serverId) {
        BattleChatTopic topic = this.findTopic(chatId);
        if (topic == null) {
            LoggerService.debug("translate cid {} is null", chatId);
            return false;
        }
        if (topic.getTextId() == -1) {
            LoggerService.debug("translate cid {} no text", chatId);
            return false;
        }
        return tranlateText(userId, chatId, lan, serverId, topic.getTextId(), 7); 
    }
    
    public CamelCloudTranslateLog findTranslateText(String md5) {
        List<CamelCloudTranslateLog> list = this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + 
                CamelCloudTranslateLog.EntryTableName + " where md5='" + md5 + "'", CamelCloudTranslateLog.class, new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }
    
    public String doTranslate(long userId, int language, int serverId, long chatId, String originalContent, GameLanguage fromLan, int chatType) {
        String tranText = "";

        String defText = originalContent.replace("\"", " ");
        //String defText = transBasic.getText(transBasic.getDefaultLan()).replace("\"", " ");
        String md5 = MD5.Encoder(defText) + "_" + language;

        Object obj = cache.get(md5);
        if (obj != null) {
            tranText = obj.toString();
        } else {
            CamelCloudTranslateLog log = this.findTranslateText(md5);
            if (log == null) {
                tranText = MicrosoftCloudTranslateManager.doTranslate(userId, defText, IdEnum.get(GameLanguage.class, language));
                
                if (Strings.isNullOrEmpty(tranText)) {
                    return tranText;
                }
                log = new CamelCloudTranslateLog();
                log.setMd5(md5);
                log.setDefLan(fromLan.id());
                log.setDefText(defText);
                log.setTranLan(language);
                log.setTranText(tranText);
                log.setUserId(userId);
                log.setServerId(serverId);
                log.setDateId(getDateId(Time.nowLong()));
                log.setChatId(chatId);
                log.setChatType(chatType);
                log.setApiType(2);
                this.storageManager.getMysqlStorageProvider().getDbTool().save(log);
            } else {
                tranText = log.getTranText();
            }
            cache.set(md5, tranText);
        }
        return tranText;
    }
    
    private int getDateId(long time) {
        return Integer.parseInt(new SimpleDateFormat("yyyyMMdd").format(new Date(time)).replace("-", ""));
    }
    

}
