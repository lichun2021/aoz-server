package com.camelgames.doomsdayserver.rpc.impl;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.AllianceAgenda;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.trans.AllianceAgendaCommentText;
import com.camelgames.doomsdayserver.bean.trans.AllianceAgendaTitleText;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCreateAllianceAgenda;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteAllianceAgenda;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAllianceAgenda;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetTopAllianceAgenda;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateAllianceAgenda;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceAgenda;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceAgendaService;
import com.camelgames.doomsdayserver.service.FunctionForbiddenManager;
import com.camelgames.doomsdayserver.service.MessageAuditService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@RPCAnnotation
public class AllianceAgendaHandler {
    
    @RPCMethodAnnotation
    public RPCCreateAllianceAgenda.Response createAllianceAgenda(RequestContext context, RPCCreateAllianceAgenda.Request request) {
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.ALLIANCE_AGENDA);
        Assertion.isTrue(user.hasAlliance(), "user has no alliance!user=%d", user.getId());
        AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "not alliance leader!user=%d, memberrank=%d",
                user.getId(), member.getRank());
        RPCCreateAllianceAgenda.Response response = new RPCCreateAllianceAgenda.Response();
        
        Assertion.isTrue(!StringUtils.isEmpty(request.content) && request.content.length() <= GlobalConf.instance.getCheckAgendaContentLength(), RPCErrorType.ErrorAgendaContentLengthTooLong,
                "agenda content too long!content=%s", request.content);
        Assertion.isTrue(!StringUtils.isEmpty(request.title) && request.title.length() <= GlobalConf.instance.getCheckAgendaTitleLength(), RPCErrorType.ErrorAgendaTitleLengthTooLong,
                "agenda title too long!title=%s", request.content);
        int timeNow = Time.nowInt();
        Assertion.isTrue(request.time - timeNow > GlobalConf.instance.getAgendaMinTime() - 10, "agenda expire time error! lefttime=%d", request.time - timeNow);

        int agendaCount = AllianceAgendaService.instance.getAllianceAgenda(user.getAllianceId()).size();
        Assertion.isTrue(agendaCount < GlobalConf.instance.getAgendaMaxNum(), RPCErrorType.ErrorTooMuchAgenda, "too much agenda!count=%d", agendaCount);
        
        List<String> badWords = Lists.newArrayList();
        badWords = BadWordManager.instance.getInvalidWords(user.getId(), request.title);
        Assertion.isTrue(badWords.size() == 0, RPCErrorType.ErrorSetNameInvalidChar, "find bad word in title! title=%s, badWords=%s", request.title,
                JsonUtils.toString(badWords));
        badWords = BadWordManager.instance.getInvalidWords(user.getId(), request.content);
        Assertion.isTrue(badWords.size() == 0, RPCErrorType.ErrorSetNameInvalidChar, "find bad word in title! content=%s, badWords=%s", request.content,
                JsonUtils.toString(badWords));
        
        if (MessageAuditService.instance.needAudit(user.getRegisterChannel(), user.getLoginChannel(), request.title+" "+request.content)) {
            boolean pass = MessageAuditService.instance.checkContent(user.getId(), "createAllianceAgenda", request.title+" "+request.content);
            Assertion.isTrue(pass, RPCErrorType.ErrorSignatureInvalid, "user "+user.getId()+" createAllianceAgenda blocked by zlb");
        }
        
        AllianceAgendaService.instance.createAgendaNew(user,user.getAllianceId(), request.title, request.content, request.time, request.needOfflineMsg, timeNow);
        member.setLastViewAgendaTime(timeNow);
        AllianceService.instance.update(member);
        AllianceAgendaService.instance.updateAllianceLastModifyTime(user.getAllianceId());
        List<AllianceAgenda> agendas = AllianceAgendaService.instance.getAllianceAgenda(user.getAllianceId());
        response.items = getSortedView(agendas, member, timeNow);
        response.status = true;
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCUpdateAllianceAgenda.Response updateAllianceAgenda(RequestContext context, RPCUpdateAllianceAgenda.Request request) {
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.ALLIANCE_AGENDA);
        Assertion.isTrue(user.hasAlliance(), "user has no alliance!user=%d", user.getId());
        AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "not alliance leader!user=%d, memberrank=%d",
                user.getId(), member.getRank());

        AllianceAgenda agenda = AllianceAgendaService.instance.getAllianceAgenda(user.getAllianceId(), request.id);
        List<AllianceAgenda> agendas = AllianceAgendaService.instance.getAllianceAgenda(user.getAllianceId());
        RPCUpdateAllianceAgenda.Response response = new RPCUpdateAllianceAgenda.Response();
        
        int timeNow = Time.nowInt();
        member.setLastViewAgendaTime(timeNow);
        AllianceService.instance.update(member);
        
        if (agenda != null) {
            if (!StringUtils.isEmpty(request.content)) {
            	
            	AllianceAgendaCommentText commentText = TextService.instance.createAllianceCommentText(user.getLanguage(), request.content);
                Assertion.isTrue(request.content.length() <= GlobalConf.instance.getCheckAgendaContentLength(), RPCErrorType.ErrorAgendaContentLengthTooLong, "agenda content too long!content=%s",
                        request.content);
                List<String> badWords;
                badWords = BadWordManager.instance.getInvalidWords(user.getId(), request.content);
                Assertion.isTrue(badWords.size() == 0, RPCErrorType.ErrorSetNameInvalidChar, "find bad word in title! content=%s, badWords=%s", request.content,
                        JsonUtils.toString(badWords));
                agenda.setContent(request.content);
                agenda.setContentTextId(commentText.getId());
            }
            if (!StringUtils.isEmpty(request.title)) {
            	AllianceAgendaTitleText titleText = TextService.instance.createAllianceTitleText(user.getLanguage(), request.title);
                Assertion.isTrue(request.title.length() <= GlobalConf.instance.getCheckAgendaTitleLength(), RPCErrorType.ErrorAgendaTitleLengthTooLong, "agenda title too long!title=%s", request.content);
                List<String> badWords;
                badWords = BadWordManager.instance.getInvalidWords(user.getId(), request.title);
                Assertion.isTrue(badWords.size() == 0, RPCErrorType.ErrorSetNameInvalidChar, "find bad word in title! title=%s, badWords=%s", request.title,
                        JsonUtils.toString(badWords));
                agenda.setTitle(request.title);
                agenda.setTitleTextId(titleText.getId());
            }
            if (request.time != null) {
                Assertion.isTrue(request.time - timeNow > GlobalConf.instance.getAgendaMinTime() - 10, "agenda expire time error! lefttime=%d",
                        request.time - timeNow);
                agenda.setExpireTime(request.time);
            }
            if (request.needOfflineMsg != null) {
                agenda.setNeedOfflineMessage(request.needOfflineMsg);
            }
            if (MessageAuditService.instance.needAudit(user.getRegisterChannel(), user.getLoginChannel(), request.title+" "+request.content)) {
                boolean pass = MessageAuditService.instance.checkContent(user.getId(), "createAllianceAgenda", request.title+" "+request.content);
                Assertion.isTrue(pass, RPCErrorType.ErrorSignatureInvalid, "user "+user.getId()+" createAllianceAgenda blocked by zlb");
            }
            agenda.setModifyTime(timeNow);
            AllianceAgendaService.instance.update(agenda);
            if(agenda.isIstop()) {
            	ViewAllianceAgenda topAllianceAgenda = AllianceAgendaService.instance.getTopAllianceAgenda(user);
            	List<AllianceMember> allianceMembers = AllianceService.instance.getAllianceMembers(user.getAllianceId());
            	for(AllianceMember allianceMember : allianceMembers) {
            		UserInfo memberUser = AccountService.instance.getUserInfo(allianceMember.getUserId());
        			if(memberUser != null) {
        				CommonResponse.getUpdate(memberUser.getId()).topAllianceAgenda = topAllianceAgenda;
        			}
        		}
    		}
        }
        response.items = getSortedView(agendas, member, timeNow);
        AllianceAgendaService.instance.updateAllianceLastModifyTime(user.getAllianceId());
        response.status = true;
        return response;
    }

    @RPCMethodAnnotation
    public RPCDeleteAllianceAgenda.Response deleteAllianceAgenda(RequestContext context, RPCDeleteAllianceAgenda.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), "user has no alliance!user=%d", user.getId());
        AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "not alliance leader!user=%d, memberrank=%d",
                user.getId(), member.getRank());

        AllianceAgenda agenda = AllianceAgendaService.instance.getAllianceAgenda(user.getAllianceId(), request.id);

        int timeNow = Time.nowInt();
        member.setLastViewAgendaTime(timeNow);
        AllianceService.instance.update(member);
        if (agenda != null) {
            AllianceAgendaService.instance.delete(agenda);
        }

        List<AllianceAgenda> agendas = AllianceAgendaService.instance.getAllianceAgenda(user.getAllianceId());
        RPCDeleteAllianceAgenda.Response response = new RPCDeleteAllianceAgenda.Response();
        response.items = getSortedView(agendas, member, timeNow);

        AllianceAgendaService.instance.updateAllianceLastModifyTime(user.getAllianceId());
        return response;
    }


    @RPCMethodAnnotation
    public RPCQueryAllianceAgenda.Response queryAllianceAgenda(RequestContext context, RPCQueryAllianceAgenda.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), "user has no alliance!user=%d", user.getId());
        AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        List<AllianceAgenda> agendas = AllianceAgendaService.instance.getAllianceAgenda(user.getAllianceId());

        RPCQueryAllianceAgenda.Response response = new RPCQueryAllianceAgenda.Response();
        int timeNow = Time.nowInt();
        response.items = getSortedViewWithTranslate(user,agendas, member, timeNow);
        member.setLastViewAgendaTime(timeNow);
        AllianceService.instance.update(member);
        return response;
    }

    private List<ViewAllianceAgenda> getSortedView(List<AllianceAgenda> agendas, AllianceMember member, int timeNow) {
        List<ViewAllianceAgenda> list = Lists.newArrayList();
        for (AllianceAgenda agenda : agendas) {
            ViewAllianceAgenda view = new ViewAllianceAgenda();
            list.add(view);
            view.id = agenda.getId();
            view.title = agenda.getTitle();
            view.content = agenda.getContent();
            view.isNew = member.getLastViewAgendaTime() < agenda.getModifyTime();
            view.needOfflineMsg = agenda.isNeedOfflineMessage();
            view.timeLeft = Math.max(0, agenda.getExpireTime() - timeNow);
            view.istop = agenda.isIstop();
        }
        Collections.sort(list, new Comparator<ViewAllianceAgenda>() {
            @Override
            public int compare(ViewAllianceAgenda o1, ViewAllianceAgenda o2) {
                if (o1.isNew && !o2.isNew) {
                    return -1;
                } else if (!o1.isNew & o2.isNew) {
                    return 1;
                }
                if (o1.timeLeft < o2.timeLeft) {
                    return -1;
                } else if (o1.timeLeft > o2.timeLeft) {
                    return 1;
                }
                if (o1.id < o2.id) {
                    return -1;
                } else {
                    return o1.id > o2.id ? 1 : 0;
                }
            }
        });
        return list;
    }
    
    private List<ViewAllianceAgenda> getSortedViewWithTranslate(UserInfo user,List<AllianceAgenda> agendas, AllianceMember member, int timeNow) {
        List<ViewAllianceAgenda> list = Lists.newArrayList();
        for (AllianceAgenda agenda : agendas) {
            ViewAllianceAgenda view = new ViewAllianceAgenda();
            list.add(view);
            view.id = agenda.getId();
            view.title = agenda.getTitle();
            view.content = agenda.getContent();
            view.isNew = member.getLastViewAgendaTime() < agenda.getModifyTime();
            view.needOfflineMsg = agenda.isNeedOfflineMessage();
            view.timeLeft = Math.max(0, agenda.getExpireTime() - timeNow);
            view.istop = agenda.isIstop();
            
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
        }
        Collections.sort(list, new Comparator<ViewAllianceAgenda>() {
            @Override
            public int compare(ViewAllianceAgenda o1, ViewAllianceAgenda o2) {
                if (o1.isNew && !o2.isNew) {
                    return -1;
                } else if (!o1.isNew & o2.isNew) {
                    return 1;
                }
                if (o1.timeLeft < o2.timeLeft) {
                    return -1;
                } else if (o1.timeLeft > o2.timeLeft) {
                    return 1;
                }
                if (o1.id < o2.id) {
                    return -1;
                } else {
                    return o1.id > o2.id ? 1 : 0;
                }
            }
        });
        return list;
    }
    
    
    @RPCMethodAnnotation
    public RPCSetTopAllianceAgenda.Response setTopAllianceAgenda(RequestContext context, RPCSetTopAllianceAgenda.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), "user has no alliance!user=%d", user.getId());
        AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "not alliance leader!user=%d, memberrank=%d",
                user.getId(), member.getRank());

        AllianceAgenda agenda = AllianceAgendaService.instance.getAllianceAgenda(user.getAllianceId(), request.id);
        Assertion.notNull(agenda, RPCErrorType.ErrorAllianceAgadaNotExsit, "alliance agenda not exsit id=%d",
                request.id);

        List<AllianceAgenda> agendas = AllianceAgendaService.instance.getAllianceAgenda(user.getAllianceId());
        RPCSetTopAllianceAgenda.Response response = new RPCSetTopAllianceAgenda.Response();
        
        boolean istop = request.istop;
        
    	for(AllianceAgenda a : agendas) {
        	if(a.getId() != agenda.getId()) {
        		if(a.isIstop()) {
        			a.setIstop(false);
        			AllianceAgendaService.instance.update(a);
        		}
        	}
        }
        
        agenda.setIstop(istop);
        AllianceAgendaService.instance.update(agenda);
        
        ViewAllianceAgenda view = new ViewAllianceAgenda();
        view.id = agenda.getId();
        view.title = agenda.getTitle();
        view.content = agenda.getContent();
        view.isNew = member.getLastViewAgendaTime() < agenda.getModifyTime();
        view.needOfflineMsg = agenda.isNeedOfflineMessage();
        view.timeLeft = Math.max(0, agenda.getExpireTime() - Time.nowInt());
        view.istop = agenda.isIstop();
        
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
        response.topAgenda = view;
        
    	ViewAllianceAgenda topAllianceAgenda = AllianceAgendaService.instance.getTopAllianceAgenda(user);
    	List<AllianceMember> allianceMembers = AllianceService.instance.getAllianceMembers(user.getAllianceId());
    	for(AllianceMember allianceMember : allianceMembers) {
    		UserInfo memberUser = AccountService.instance.getUserInfo(allianceMember.getUserId());
			if(memberUser != null) {
				CommonResponse.getUpdate(memberUser.getId()).topAllianceAgenda = topAllianceAgenda;
			}
		}
        
        return response;
    }
}
