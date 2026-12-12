package com.camelgames.doomsdayserver.service;

import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.AllianceAgenda;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.trans.AllianceAgendaCommentText;
import com.camelgames.doomsdayserver.bean.trans.AllianceAgendaTitleText;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceAgenda;
import com.camelgames.doomsdayserver.schedule.CheckOfflineAllianceAgendaEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.tools.Time;

public class AllianceAgendaService {

    public static AllianceAgendaService instance;

    protected GameStorageManager storageManager;

    public AllianceAgendaService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(AllianceAgenda agenda) {
        agenda.setTitle(GameUtility.eraseEmojis(agenda.getTitle()));
        if (!StringUtils.isEmpty(agenda.getContent())) {
            agenda.setContent(GameUtility.eraseEmojis(agenda.getContent()));
        }
        this.storageManager.create(agenda);
    }

    public void update(AllianceAgenda agenda) {
        agenda.setTitle(GameUtility.eraseEmojis(agenda.getTitle()));
        if (!StringUtils.isEmpty(agenda.getContent())) {
            agenda.setContent(GameUtility.eraseEmojis(agenda.getContent()));
        }
        this.storageManager.update(agenda);
    }

    public void delete(AllianceAgenda agenda) {
        this.storageManager.delete(agenda);
    }

    public List<AllianceAgenda> getAllianceAgenda(long allianceId) {
        return storageManager.query(AllianceAgenda.class, allianceId);
    }

    public AllianceAgenda getAllianceAgenda(long allianceId, long id) {
        List<AllianceAgenda> agendas = getAllianceAgenda(allianceId);
        for (AllianceAgenda agenda : agendas) {
            if (agenda.getId() == id) {
                return agenda;
            }
        }
        return null;
    }
    
    
    public ViewAllianceAgenda getTopAllianceAgenda(UserInfo user) {
    	ViewAllianceAgenda view;
    	if(user.getAllianceId() <= 0)
    		return null;
        List<AllianceAgenda> agendas = getAllianceAgenda(user.getAllianceId());
        for (AllianceAgenda agenda : agendas) {
            if (agenda.isIstop()) {
            	view = new ViewAllianceAgenda();
            	view.id = agenda.getId();
            	view.title = agenda.getTitle();
            	view.content = agenda.getContent();
            	if(agenda.getTitleTextId() != 0) {
                	AllianceAgendaTitleText titleText = TextService.instance.getText(AllianceAgendaTitleText.class, agenda.getTitleTextId());
                    // 源语言
                    if (titleText != null) {
                    	view.title = BadWordManager.instance.removeInvalidWords(user.getId(), titleText.getText(titleText.getDefaultLan()));
                    	view.title1 = BadWordManager.instance.removeInvalidWords(user.getId(), titleText.getText(user.getLanguage()));
                        if (StringUtils.isEmpty(view.title1) || StringUtils.equals(view.title, view.title1)) {
                        	view.title1 = null;
                        }
                    }
                }
                
                if(agenda.getContentTextId() != 0) {
                	AllianceAgendaCommentText commentText = TextService.instance.getText(AllianceAgendaCommentText.class, agenda.getContentTextId());
                    // 源语言
                    if (commentText != null) {
                    	view.content = BadWordManager.instance.removeInvalidWords(user.getId(), commentText.getText(commentText.getDefaultLan()));
                    	view.content1 = BadWordManager.instance.removeInvalidWords(user.getId(), commentText.getText(user.getLanguage()));
                        if (StringUtils.isEmpty(view.content1) || StringUtils.equals(view.content, view.content1)) {
                        	view.content1 = null;
                        }
                    }
                }
                return view;
            }
        }
        return null;
    }

    public void createAgenda(long allianceId, String title, String content, int expireTime, boolean needOfflineMsg, int createTime) {
        AllianceAgenda agenda = new AllianceAgenda();
        agenda.setAllianceId(allianceId);
        agenda.setTitle(title);
        agenda.setContent(content);
        agenda.setExpireTime(expireTime);
        agenda.setNeedOfflineMessage(needOfflineMsg);
        agenda.setCreateTime(createTime);
        agenda.setModifyTime(createTime);
        this.create(agenda);

    }
    
    public void createAgendaNew(UserInfo user,long allianceId, String title, String content, int expireTime, boolean needOfflineMsg, int createTime) {
    	AllianceAgendaTitleText titleText = TextService.instance.createAllianceTitleText(user.getLanguage(), title);
    	AllianceAgendaCommentText commentText = TextService.instance.createAllianceCommentText(user.getLanguage(), content);
        AllianceAgenda agenda = new AllianceAgenda();
        agenda.setAllianceId(allianceId);
        agenda.setTitle(title);
        agenda.setContent(content);
        agenda.setExpireTime(expireTime);
        agenda.setNeedOfflineMessage(needOfflineMsg);
        agenda.setCreateTime(createTime);
        agenda.setModifyTime(createTime);
        
        agenda.setTitleTextId(titleText.getId());
        agenda.setContentTextId(commentText.getId());
        this.create(agenda);

    }

    public int getLastAgendaModifyTime(long id) {
        List<AllianceAgenda> agendas = this.getAllianceAgenda(id);
        int modifyTime = 0;
        for (AllianceAgenda agenda : agendas) {
            if (agenda.getModifyTime() > modifyTime) {
                modifyTime = agenda.getModifyTime();
            }
        }
        return modifyTime;
    }

    public void updateAllianceLastModifyTime(long allianceId) {
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceWrite(allianceId);
        if (alliance != null) {
            alliance.setLastAgendaTime(getLastAgendaModifyTime(allianceId));
            alliance.update();
        }
    }

    public void checkStatus() {
        List<AllianceAgenda> agendas = this.storageManager.getDbTool().getList(
                "select * from " + AllianceAgenda.EntryTableName + " where need_offline_message = 1 and send_offline_message=0 and expire_time < ?",
                new Object[] { Time.nowInt() + GlobalConf.instance.getAgendaOfflineMsgTime() * 2 }, AllianceAgenda.class);
        LoggerService.debug("check alliance agenda status! find {} agendas need push message!", agendas.size());

        for (AllianceAgenda agenda : agendas) {
            long delay = Math.max(0, agenda.getExpireTime() * 1000L - System.currentTimeMillis() - GlobalConf.instance.getAgendaOfflineMsgTime() * 1000L) + 1;
            ScheduleEventManager.instance.submit(new CheckOfflineAllianceAgendaEvent(agenda.getAllianceId(), agenda.getId(), delay));
        }
    }

    public void checkOffline(long allianceId, long id) {
        WorldAllianceLockManager.getInstance().lockAlliance(allianceId);        
        AllianceAgenda agenda = this.getAllianceAgenda(allianceId, id);
        if (agenda == null) {
            LoggerService.debug("check alliance agenda offline message, can not find agenda! id={} alliance={}", id, allianceId);
        } else if (agenda.isNeedOfflineMessage() && !agenda.isSendOfflineMessage()
                && agenda.getExpireTime() <= Time.nowInt() + GlobalConf.instance.getAgendaOfflineMsgTime()) {
            LoggerService.debug("check alliance agenda offline message, and send success! id={} alliance={}", id, allianceId);
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
            for (AllianceMember member : members) {
                OfflineMsgService.instance.recordMessage(member.getUserId(), NoticeType.AllianceAgenda, 0);
            }
            agenda.setSendOfflineMessage(true);
            this.update(agenda);
        } else {
            LoggerService.debug("check alliance agenda offline message, maybe info changed! id={} alliance={}", id, allianceId);
        }

    }
}
