package com.camelgames.doomsdayserver.rpc.impl;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.UnknownException;
import com.camelgames.doomsdayserver.GameEnums.BanChatType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.AllianceShare;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.mail.CrossMineBattleMail;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.MailCo;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.SingleChatMail;
import com.camelgames.doomsdayserver.bean.mail.SpyActiveMail;
import com.camelgames.doomsdayserver.bean.mail.SpyPassiveMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceChatMail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceShareMail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCollectMail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteMails;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceShareBattleReport;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardMail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSingleChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.DeleteMailEvent;
import com.camelgames.doomsdayserver.schedule.ForceTranslateAllianceGroupMailComment;
import com.camelgames.doomsdayserver.schedule.ForceTranslateSingleMailEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.FunctionForbiddenManager;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.MessageAuditService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.MailManager;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

@RPCAnnotation
public class MailHandler {

    @RPCMethodAnnotation
    public void singleMail(RequestContext context, RPCSingleChat.Request request) {
        UserInfo sender = context.getUser();
        FunctionForbiddenManager.instance.check(sender.getId(), FunctionForbiddenManager.SINGLE_MAIL);
        Assertion.isTrue(request.receiver != null, RPCErrorType.ErrorDataError, "receiver is null");
        UserInfo recver = AccountService.instance.getUserInfo(request.receiver);

        ChatService.instance.isNewValidToPushByMail(sender, RPCErrorType.ErrorLessThanMailChatLevel);

        Assertion.isFalse(BanService.instance.isSystemBanChat(sender, BanChatType.Mail), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", sender.getId());
        Assertion.isTrue(WorldUserManager.getInstance().isLocalUser(sender.getId()), RPCErrorType.ErrorDataError, "user %d not in this server",
                request.receiver);

        JdbcDBTool sendDBTool = GameStorageManager.getInstance().getDbToolByServerId(sender.getFromServerId());
        Assertion.notNull(sendDBTool, RPCErrorType.ErrorDataError, "sender %d receiver %d send single chat mail send_dbtool is null", sender.getId(),
                recver.getId());
        JdbcDBTool recvDBTool = GameStorageManager.getInstance().getDbToolByServerId(recver.getFromServerId());
        Assertion.notNull(recvDBTool, RPCErrorType.ErrorDataError, "sender %d receiver %d send single chat mail recv_dbtool is null", sender.getId(),
                recver.getId());

        boolean canSend = false;
        if (sender.getFromServerId() == recver.getFromServerId()) {
            canSend = true;
        } else {
            //TODO: wao蛮荒相关的消息
            //            boolean sendLW = sendDBTool.getJdbcTemplate()
            //                    .queryForLong("select legend_war_id from " + UserInfoExt.EntryTableName + " where id=" + sender.getId(), new Object[] {}) == 0;
            //            Assertion.isTrue(sendLW, RPCErrorType.ErrorInValidUserOp, "user %d join legend war ,not allow to send cross mail", sender.getId());
            //            boolean recvLW = recvDBTool.getJdbcTemplate()
            //                    .queryForLong("select legend_war_id from " + UserInfoExt.EntryTableName + " where id=" + recver.getId(), new Object[] {}) == 0;
            //            Assertion.isTrue(recvLW, RPCErrorType.ErrorInValidUserOp, "user %d join legend war ,not allow to send cross mail", recver.getId());
            //
            //            canSend = sender.isJumpedCrossWar() || recver.isJumpedCrossWar();
        }
        Assertion.isTrue(canSend, RPCErrorType.ErrorCloseSingleChat, "user %d send msg to %d error", sender.getId(), request.receiver);
        if (GSService.instance.isCNGroup(ConstantConfig.server_id)) {
            boolean banned = MessageAuditService.instance.isSingleChatRestricted(sender.getId());
            if (banned) {
                return;
            }
        }
        String newStr = request.content;
        Assertion.isTrue(newStr.length() <= 10000, RPCErrorType.ErrorDataError, "single mail too long");
        ViewUserSimple viewSender =  ViewService.instance.createSimplestUserInfoViewForMail(sender.getId());
        ViewUserSimple viewReceiver =  ViewService.instance.createSimplestUserInfoViewForMail(recver.getId());

        //TODO: wao的单条聊天限制
        //OperateLogService.instance.checkSingleChatLogLimit(sender.getId(), request.receiver, newStr);

        //        YunCleanManager.instance.recordYunCleanLog(sender, request.content, YunCleanType.SingleChat);
        //        AIMsgManager.instance.recordAIMsgLog(sender, request.content, YunCleanType.SingleChat);
        String senderStr = BadWordManager.instance.removeInvalidWords(sender.getId(), newStr);
        SingleChatMail sendMail = Mails.sendSingleChatMail(viewSender, viewReceiver, viewSender.id, senderStr, sender.getLanguage()/*, request.gif*/);
        String recvStr = BadWordManager.instance.removeInvalidWords(recver.getId(), newStr);
        SingleChatMail recvMail = Mails.sendSingleChatMail(viewSender, viewReceiver, viewReceiver.id, recvStr, sender.getLanguage() /*, request.gif*/);

        List<MailBasic> localList = Lists.newArrayList();
        if (sendMail != null) {
            localList.add(sendMail);
        }
        List<MailBasic> crossList = Lists.newArrayList();
        if (recvMail != null) {
            if (recver.getFromServerId() != ConstantConfig.server_id) {
                crossList.add(recvMail);
            } else {
                if (MessageAuditService.instance.needAudit(sender.getRegisterChannel(), sender.getLoginChannel(), newStr)) {
                    MessageAuditService.instance.addSingleChatMail(recvMail, newStr);
                } else if (sender.getLanguage() != recver.getLanguage() && recver.getLanguage() == GameLanguage.zh_CN
                        && SystemConfigService.instance.isForceForbiddenCN()) {
                    LoggerService.debug("force fobidden singleMail!sender={}, receiver={}, sender language={}, receiver language={}", sender.getId(),
                            sender.getLanguage(), recver.getId(), recver.getLanguage());
                } else if (sender.getLanguage() != recver.getLanguage() && recver.getLanguage() == GameLanguage.zh_CN
                        && SystemConfigService.instance.isForceTranslateCN()) {
                    RequestContext.addOutLinkEvent(new ForceTranslateSingleMailEvent(recvMail, newStr, recver.getLanguage()));
                } else                 {
                    localList.add(recvMail);
                }
            }
        }

        MailService.instance.createLocalMails(localList, false);
        MailService.instance.createCrossMails(crossList, false, recver.getFromServerId());

        if (sender.getAllianceId() != AllianceInfo.NO_ALLIANCE && recver.getAllianceId() != AllianceInfo.NO_ALLIANCE
                && sender.getAllianceId() == recver.getAllianceId()) {
            String str = newStr;
            if (str.length() >= 20) {
                str = str.substring(0, 20);
                str += "...";
            }
            OfflineMsgService.instance.recordMessage(recver.getId(), NoticeType.AlliancePrivateMsg, sender.getName(), str);
        }
        OperateLogService.instance.logChatNum(sender.getId());
        ChatService.instance.logRepeatLog(sender.getId(), request.content);
        //OperateLogService.instance.logOperateChatLog(sender, recver, 0, YunCleanType.SingleChat, request.content);
        //ChatService.instance.addGifLog(sender.getId(), request.gif);
    }

    private static ViewUserSimple createViewUserSimpleByDBTool(UserInfo sender) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(sender.getFromServerId());
        UserIcon icon = dbTool.get(UserIcon.class, sender.getId());

        ViewUserSimple viewSend = new ViewUserSimple();
        viewSend.id = sender.getId();
        viewSend.name = sender.getName();
        viewSend.icon = icon == null ? UserIcon.SYS_ICON : icon.getSystemIcon();
        viewSend.customIcon = icon == null ? UserIcon.NO_ICON : icon.getCustomIcon();
        viewSend.iconBox = UserIcon.DEFAULT_ICON_BOX;
        if (icon != null) {
            viewSend.iconBox = icon.getIconBox();
        }
        //        List<Integer> icongids = dbTool.getJdbcTemplate().queryForList("select gid from " + CityBuff.EntryTableName + " where user_id=" + sender.getId()
        //                + " and gid in (" + GlobalType.getIconBoxSkinStr() + ") and default_skin=1", Integer.class);
        //        if (icongids.size() > 0) {
        //            viewSend.iconBox = icongids.get(0);
        //        } else {
        //            if (icon != null) {
        //                viewSend.iconBox = icon.getIconBox();
        //            }
        //        }
        viewSend.chatEffect = 0;
        //        List<Integer> gids = dbTool.getJdbcTemplate().queryForList("select gid from " + CityBuff.EntryTableName + " where user_id=" + sender.getId()
        //                + " and gid in (" + GlobalType.getChatSkinStr() + ") and default_skin=1 ", Integer.class);
        //        if (gids.size() > 0) {
        //            viewSend.chatEffect = gids.get(0);
        //        }
        viewSend.allianceId = 0l;
        if (sender.hasAlliance()) {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(sender.getAllianceId());
            if (alliance != null) {
                viewSend.allianceId = sender.getAllianceId();
                viewSend.allianceShortName = alliance.getShortName();
            }
        }
        return viewSend;
    }

    /**
     * 联盟邮件,给联盟全体玩家发送一封邮件
     */
    @RPCMethodAnnotation
    public RPCAllianceChatMail.Response allianceMail(RequestContext context, RPCAllianceChatMail.Request request) {
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.GROUP_CHAT);
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.Mail), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());
        Assertion.isTrue(user.hasAlliance(), "user %d not join an alliance", user.getId());
        
        String newStr = request.content;
        Assertion.isTrue(newStr.length() <= 10000, RPCErrorType.ErrorDataError, "alliance mail too long");
        
        Set<Long> notifyUsers = Sets.newHashSet();
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());
        for (AllianceMember member : members) {
            notifyUsers.add(member.getUserId());
        }
        long atUserId = request.atUserId == null ? UserInfo.ADMIN_USER : request.atUserId;

        // 对于公会玩家，立即推送消息
        Long topicId = 0L; // 注意TopicId的设置方式
        MailText contentText = null;
        boolean newTopic = request.topicId == null || (request.topicId != null && request.topicId == 0) ? true : false;
        if (newTopic && GSService.instance.isCNGroup(ConstantConfig.server_id)) {
            MessageAuditService.instance.checkGroupChatRestricted(user.getId(), user.getAllianceId());
        }
        if (MessageAuditService.instance.needAudit(user.getRegisterChannel(), user.getLoginChannel(), newStr)) {
            ChatService.instance.logRepeatLog(user.getId(), request.content);
            RPCAllianceChatMail.Response resp = MessageAuditService.instance.addAllianceChatMail(user, request);
            return resp;
        }
        if (newTopic) {
            contentText = TextService.instance.createMailText(MailTextType.Content, user.getLanguage(), newStr);
            topicId = Mails.sendGroupChatMailTopic(user, contentText, atUserId);
            notifyUsers.remove(user.getId());
        } else {
            contentText = TextService.instance.createMailText(MailTextType.Content, user.getLanguage(), newStr);
            topicId = request.topicId;
        }
        if (contentText != null) {
            List<Long> forceCNUsers = Mails.findForceCNUsers(user, notifyUsers);
            for (long receiverId : notifyUsers) {
                if (!forceCNUsers.contains(receiverId)) {
                    Mails.sendGroupChatMailComment(user, receiverId, topicId, contentText, atUserId);
                }
            }
            if (forceCNUsers.size() > 0 && !SystemConfigService.instance.isForceForbiddenCN() && SystemConfigService.instance.isForceTranslateCN()) {
                RequestContext.addOutLinkEvent(new ForceTranslateAllianceGroupMailComment(forceCNUsers, newStr, user, topicId, atUserId));
            }
        }
        
        ChatService.instance.logRepeatLog(user.getId(), request.content);

        RPCAllianceChatMail.Response resp = new RPCAllianceChatMail.Response();
        resp.topicId = topicId;
        return resp;
    }

    @RPCMethodAnnotation
    public void shareMail(RequestContext context, RPCAllianceShareMail.Request request) {
        UserInfo user = context.getUser();
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.Mail), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());

        MailCo mailCo = MailService.instance.findById(MailCo.class, user.getId(), request.mailId);
        Assertion.notNull(mailCo, RPCErrorType.ErrorBattleReportMailExpired, "mail %d has expired!", request.mailId);

        if (request.worldTopic != null && request.worldTopic) {
            ItemService.instance.useItem(user, request.useMojo, GlobalType.itemWarBroadcast.id(), ItemInfo.DefaultLevel);

            Assertion.isTrue(mailCo.getMailType() == MailType.Pvp || mailCo.getMailType() == MailType.CrossMineOccupyBattle
                    || mailCo.getMailType() == MailType.CrossMineRobBattle, RPCErrorType.ErrorDataError, "share mail type error");
            MailBasic mailBasic = null;
            switch (mailCo.getMailType()) {
            case Pvp:
                mailBasic = MailService.instance.findById(PvpMail.class, user.getId(), request.mailId);
                break;
            case CrossMineOccupyBattle:
            case CrossMineRobBattle:
                mailBasic = MailService.instance.findById(CrossMineBattleMail.class, user.getId(), request.mailId);
                break;
            default:
                throw new UnknownException("share mail type error");
            }

            Assertion.notNull(mailBasic, RPCErrorType.ErrorBattleReportMailExpired, "mail %d has expired!", request.mailId);

            AllianceShare shareMail = new AllianceShare();
            shareMail.setAllianceId(AllianceInfo.NO_ALLIANCE);
            shareMail.setSenderId(user.getId());
            shareMail.setMailType(mailCo.getMailType());
            shareMail.setData(mailBasic);
            shareMail.setSendTime(Time.nowInt());
            ChatService.instance.create(shareMail);

            TopicInfo topic = ChatService.instance.addTopicBattleReportShare(user, shareMail);

            ChatService.instance.recordChatFrequency(user.getId());
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        } else {
            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
            Assertion.isTrue(
                    mailCo.getMailType() == MailType.Pvp || mailCo.getMailType() == MailType.SpyActive || mailCo.getMailType() == MailType.SpyPassive
                            || mailCo.getMailType() == MailType.CrossMineRobBattle || mailCo.getMailType() == MailType.CrossMineOccupyBattle,
                    RPCErrorType.ErrorDataError, "share mail type error");
            MailBasic mailBasic = null;
            switch (mailCo.getMailType()) {
            case Pvp:
                mailBasic = MailService.instance.findById(PvpMail.class, user.getId(), request.mailId);
                break;
            case SpyActive:
                mailBasic = MailService.instance.findById(SpyActiveMail.class, user.getId(), request.mailId);
                break;
            case SpyPassive:
                mailBasic = MailService.instance.findById(SpyPassiveMail.class, user.getId(), request.mailId);
                break;
            case CrossMineOccupyBattle:
            case CrossMineRobBattle:
                mailBasic = MailService.instance.findById(CrossMineBattleMail.class, user.getId(), request.mailId);
                break;
            default:
                throw new UnknownException("share mail type error");
            }

            Assertion.notNull(mailBasic, RPCErrorType.ErrorBattleReportMailExpired, "mail %d has expired!", request.mailId);
            AllianceShare shareMail = new AllianceShare();
            shareMail.setAllianceId(user.getAllianceId());
            shareMail.setSenderId(user.getId());
            shareMail.setMailType(mailCo.getMailType());
            shareMail.setData(mailBasic);
            shareMail.setSendTime(Time.nowInt());
            ChatService.instance.create(shareMail);

            AllianceChat chatMsg = ChatService.instance.addAllianceShare(user, shareMail);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }

    @RPCMethodAnnotation
    public RPCGetAllianceShareBattleReport.Response getAllianceShareBattleReport(RequestContext context, RPCGetAllianceShareBattleReport.Request request) {
        UserInfo user = context.getUser();
        RPCGetAllianceShareBattleReport.Response response = new RPCGetAllianceShareBattleReport.Response();
        AllianceShare allianceShare = ChatService.instance.findAllianceShareById(request.shareMailId);
        if (allianceShare != null) {
            MailBasic mailBasic = allianceShare.fromData();
            if (mailBasic != null) {
                ViewMail vm = mailBasic.toViewMailShare(user.getId());
                if (vm != null) {
                    response.vm = vm;
                }
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCDeleteMails.Response deleteMail(RequestContext context, RPCDeleteMails.Request request) throws Exception {
        long userId = context.getUser().getId();

        ScheduleEventManager.instance.submit(new DeleteMailEvent(userId, request.mails));

        RPCDeleteMails.Response resp = new RPCDeleteMails.Response();
        if (request.mails != null) {
            for (long mailId : request.mails)
                CommonResponse.addDeleteView(userId, ViewMail.class, mailId);
        }
        resp.success = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCRewardMail.Response rewardMail(RequestContext context, RPCRewardMail.Request request) throws Exception {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        Map<GlobalType, Integer> oldAOZCoinMap = user.getAOZCoinMap();
        
        
        List<Reward> clientRewards = Lists.newArrayList();
        if (request.mailIdList != null) {
            Map<Long, MailCo> coMap = Maps.newHashMap();
            Map<Long, MailBasic> mbMap = Maps.newHashMap();
            if (request.mailIdList.size() <= 20) { // 最多查询40次库
                for (long mailId : request.mailIdList) {
                    MailCo co = MailService.instance.findById(MailCo.class, user.getId(), mailId);
                    if (co == null) {
                        continue;
                    }
                    MailBasic mb = MailService.instance.findById(MailManager.MailTypeCo.get(co.getMailType()), user.getId(), mailId);
                    if (mb == null) {
                        continue;
                    }
                    coMap.put(co.getId(), co);
                    mbMap.put(mb.getId(), mb);
                }
            } else { // 可能达到上万条记录,查询次数上限=邮件类型数量+1
                Set<MailType> mtList = Sets.newHashSet();
                List<MailCo> coList = MailService.instance.findByOwnerId(MailCo.class, user.getId());
                for (MailCo co : coList) {
                    coMap.put(co.getId(), co);
                    mtList.add(co.getMailType());
                }
                for (MailType mt : mtList) {
                    switch (mt) { // 不可以领奖的邮件类型,不需要查库
                    case SingleChat:
                    case GroupChat:
                    case ModChat:
                    case Pvp:
                    case Pve:
                        continue;
                    }
                    List<? extends MailBasic> mbList = MailService.instance.findByOwnerId(MailManager.MailTypeCo.get(mt), user.getId());
                    for (MailBasic mb : mbList) {
                        mbMap.put(mb.getId(), mb);
                    }
                }
            }
            for (long mailId : request.mailIdList) {
                MailCo co = coMap.get(mailId);
                if (co == null || co.getUserId() != user.getId()) {
                    continue;
                }
                MailBasic mb = mbMap.get(mailId);
                if (mb == null || mb.getReward().isEmpty()) {
                    continue;
                }
                if (co.isCanReward()) {
                    co.setCanReward(false);
                    MailService.instance.update(co);

                    // 奖励领取
                    List<Reward> mailReward = RewardUtil.fromList(mb.getReward());
                    RewardService.getInstance().giveRewards(user, mailReward, co.getMailType().isInActivity());
                    clientRewards.addAll(mailReward);
                }
                ViewMail vm = mb.toViewMail();
                if (vm != null) {
                    CommonResponse.addUpdateView(user.getId(), vm);
                }
            }
        }

        PaymentService.instance.addUserAOZCoinLog(user, "rewardMail", oldAOZCoinMap);

        RPCRewardMail.Response response = new RPCRewardMail.Response();
        response.reward = RewardUtil.combine(clientRewards);
        response.success = true;
        response.error = RPCErrorType.Success.id();
        return response;
    }
    
    @RPCMethodAnnotation
    public void collectMail(RequestContext context, RPCCollectMail.Request request) {
        UserInfo user = context.getUser();
        List<MailCo> coList = MailService.instance.findByOwnerId(MailCo.class, user.getId());
        int count = 0;
        for (MailCo co : coList) {
            if (co.getCollect() > 0) {
                count += 1;
            }
        }
        
        Assertion.isTrue(count < 100, RPCErrorType.ErrorDataError, "user %d mail collect Max current %d ", user.getId(), count);

        for (MailCo co : coList) {
            if (co.getId() == request.mailId) {

                if (co.getCollect() > 0) {
                    co.setCollect(0);
                } else {
                    co.setCollect(request.mType != null ? request.mType : 1);
                }
                MailService.instance.update(co);
                return;
            }
        }

    }

}
