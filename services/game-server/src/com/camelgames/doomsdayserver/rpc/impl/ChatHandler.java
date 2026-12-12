package com.camelgames.doomsdayserver.rpc.impl;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.BanChatType;
import com.camelgames.doomsdayserver.GameEnums.EmojiChatType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ViewChatType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.bean.AllianceAgenda;
import com.camelgames.doomsdayserver.bean.AllianceGroup;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.DecorateBuilding;
import com.camelgames.doomsdayserver.bean.DecorateDock;
import com.camelgames.doomsdayserver.bean.DecorateItem;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.FighterShareInfo;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TitanShareInfo;
import com.camelgames.doomsdayserver.bean.TitanSkin;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserBigHitAct;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingTeamInfo;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingAct;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingMotor;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.TopicFollow;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.items.EquipInfo;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.SingleChatMail;
import com.camelgames.doomsdayserver.bean.trans.AllianceAgendaCommentText;
import com.camelgames.doomsdayserver.bean.trans.AllianceAgendaTitleText;
import com.camelgames.doomsdayserver.bean.trans.AllianceChatText;
import com.camelgames.doomsdayserver.bean.trans.TopicCommentText;
import com.camelgames.doomsdayserver.bean.trans.TopicCommentTextTranslate;
import com.camelgames.doomsdayserver.bean.trans.TopicContentText;
import com.camelgames.doomsdayserver.bean.trans.TopicContentTextTranslate;
import com.camelgames.doomsdayserver.configs.ChatLimitConfig;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.DecorateConf;
import com.camelgames.doomsdayserver.configs.DecorateConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.UraniumWishCardActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitActivityConf;
import com.camelgames.doomsdayserver.googlecloudtranslate.CamelCloudTranslator;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceRallyInfoShare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckAllianceGroupName;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCommentTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCreateAllianceGroup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCreateTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteTopicComment;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDismissEnemyRally;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCEquipDetailShare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFollowTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceGroupMembers;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetFollowTopicList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetMarchSpeedPackageInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetPresidentPackageInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetRedPackageInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetSelfTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetTopic10;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetTopicInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetTopicList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGoogleCloudTranslate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCJoinAllianceGroup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCLeaveAllianceGroup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCLikeTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCNeedAlliShopItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOpenMarchSpeedPackage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOpenPresidentPackage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOpenRedPackage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPowerAssessInfoShare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRefreshAllianceChatMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRefreshTopicComment;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRefreshTopicFollowCommentList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendAllianceChatMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendAllianceGroup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendEmoji;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendMarchSpeedPackage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendPresidentPackage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendRedPackage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCShareCityWarResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCShareCrossMine;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCShareEquipInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCShareHeroUpgradeStarLv;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSharePos;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSWShareNodePos;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCShareValleyWarNodePos;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncAlliChatMsg;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanShare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanSkinShare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTkShareWarNodePos;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnfollowTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateAllianceAgendaTranslateText;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateTranslateText;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUraniumWishCardShare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday.RPCBigHitShare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate.RPCDecorateShareBuildings;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate.RPCDecorateShareDocks;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter.RPCFighterShare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCTeamRacingTeamShare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTkWarPos;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarPos;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareHero;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSharePowerAssess;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ForceTranslateAllianceChat;
import com.camelgames.doomsdayserver.schedule.ForceTranslateTopicCommentEvent;
import com.camelgames.doomsdayserver.schedule.ForceTranslateTopicEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceAgendaService;
import com.camelgames.doomsdayserver.service.AllianceGroupService;
import com.camelgames.doomsdayserver.service.AllianceItemService;
import com.camelgames.doomsdayserver.service.AllianceMarchSpeedPackageService;
import com.camelgames.doomsdayserver.service.AllianceRedPackageService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.DecorateService;
import com.camelgames.doomsdayserver.service.EquipService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.FunctionForbiddenManager;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.MessageAuditService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.UraniumWishCardActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.BigHitActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingMotorService;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.trans.TranslateEvent;
import com.camelgames.doomsdayserver.trans.TranslateManager;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.TopicHot10Manager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.MD5;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

@RPCAnnotation
public class ChatHandler {

    /**
     * 联盟聊天
     */
    @RPCMethodAnnotation
    public void sendAllianceChatMessage(RequestContext context, RPCSendAllianceChatMessage.Request request) {
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.ALLIANCE_CHAT);

        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.AllianceChat), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        String newStr = request.message;
        Assertion.isTrue(newStr.length() <= 10000, RPCErrorType.ErrorDataError, "alliance chat content length bigger than %d char", 10000);
           
        if (MessageAuditService.instance.needAudit(user.getRegisterChannel(), user.getLoginChannel(), newStr)) {
            OperateLogService.instance.logChatNum(user.getId());
            ChatService.instance.logRepeatLog(user.getId(), request.message);
            MessageAuditService.instance.addAllianceChatMessage(user, request.atUserId, newStr);
        } else {
            AllianceChat chatMsg = ChatService.instance.addAllianceMessage(user, newStr, request.atUserId);
            if (SystemConfigService.instance.isForceTranslateCN() && user.getLanguage() != GameLanguage.zh_CN) {
                RequestContext.addOutLinkEvent(new ForceTranslateAllianceChat(chatMsg));
            } else {
                ChatService.instance.pushAllianceChatToAlliance(chatMsg, true);
            }
            OperateLogService.instance.logChatNum(user.getId());
            ChatService.instance.logRepeatLog(user.getId(), request.message);
        }
    }

    /**
     * 联盟聊天消息刷新, 新增的处理逻辑，如果需要翻译的文本，走update操作，不会再
     */
    @RPCMethodAnnotation
    public RPCRefreshAllianceChatMessage.Response getAllianceChatMsgs(RequestContext context, RPCRefreshAllianceChatMessage.Request request) {
        RPCRefreshAllianceChatMessage.Response response = new RPCRefreshAllianceChatMessage.Response();

        final WorldUser user = WorldUserManager.getInstance().getUserRead(context.getUser().getId());
        if (user.hasAlliance()) {
            List<AllianceChat> allianceMsgs = ChatService.instance.queryTop(request.startId, user.getAllianceId(), GlobalConf.instance.getRefreshChatMsgNum());
            for (final AllianceChat chat : allianceMsgs) {
                ViewChat view = null;
                if (chat.getType() == ViewChatType.Log || chat.getType() == ViewChatType.Share || chat.getType() == ViewChatType.ShareAlliBattle || chat.getType() == ViewChatType.JoinAlliance
                        || chat.getType() == ViewChatType.Ruins || chat.getType() == ViewChatType.SummonMonster || chat.getType() == ViewChatType.AllianceGetRedPacakage
                        || chat.getType() == ViewChatType.AllianceRedPacakage || chat.getType() == ViewChatType.SharePosition || chat.getType() == ViewChatType.PvpRallyShare
                        || chat.getType() == ViewChatType.AlliancGeteMarchSpeedPacakage || chat.getType() == ViewChatType.AllianceMarchSpeedPacakage
                        || chat.getType() == ViewChatType.AllianceBossNext || chat.getType() == ViewChatType.AllianceMoveCityPacakage || chat.getType() == ViewChatType.AlliancGetMoveCityPacakage
                        || chat.getType() == ViewChatType.AllianceExpeditionGift || chat.getType() == ViewChatType.AllianceGetExpeditionGift
                        || chat.getType() == ViewChatType.AllianceCarnivalGift || chat.getType() == ViewChatType.AllianceGetCarnivalGift
                        || chat.getType() == ViewChatType.AllianceSpaceGift || chat.getType() == ViewChatType.AllianceGetSpaceGift
                        || chat.getType() == ViewChatType.AllianceLegendWarGift || chat.getType() == ViewChatType.AllianceGetLegendWarGift
                        || chat.getType() == ViewChatType.AllianceChrisTreeGift || chat.getType() == ViewChatType.AllianceGetChrisTreeGift
                        || chat.getType() == ViewChatType.AllianceInCityGift || chat.getType() == ViewChatType.AllianceGetInCityGift
                        || chat.getType() == ViewChatType.AllianceValleyWarGift || chat.getType() == ViewChatType.AllianceGetValleyWarGift
                        || chat.getType() == ViewChatType.AllianceValleyWarGift1 || chat.getType() == ViewChatType.AllianceGetValleyWarGift1
                        ||chat.getType() == ViewChatType.AllianceTkWarGift||chat.getType() == ViewChatType.AllianceGetTkWarGift
                        ||chat.getType() == ViewChatType.AllianceTkWarGift2||chat.getType() == ViewChatType.AllianceGetTkWarGift2
                        || chat.getType() == ViewChatType.TeamRacingTeamShare || chat.getType() == ViewChatType.Emoji
                        || chat.getType() == ViewChatType.BigHitShare || chat.getType() == ViewChatType.AllianceRWGift
                        || chat.getType() == ViewChatType.AllianceGetRWGift || chat.getType() == ViewChatType.UraniumWishCard
                        || chat.getType() == ViewChatType.SurvivalWarReplay || chat.getType() == ViewChatType.AllianceSWGift || chat.getType() == ViewChatType.AllianceGetSWGift
                        || chat.getType() == ViewChatType.SurvivalWarInspire ||  chat.getType() == ViewChatType.SurvivalWarSpy || chat.getType() == ViewChatType.ShareSurvivalNodePos
                        ||chat.getType() == ViewChatType.SurvivalWarUseItem1 ||  chat.getType() == ViewChatType.SurvivalWarUseItem2
                ) {
                    view = ViewService.instance.createViewChat(user.getId(), chat);
                } else {
                    AllianceChatText text = TextService.instance.getText(AllianceChatText.class, user.getId(), chat.getTextId());
                    if (text != null) {
                        if (!WorldUserManager.getInstance().isLocalUser(chat.getUserId())) {
                            continue;
                        }
                        WorldUser talker = WorldUserManager.getInstance().getUserRead(chat.getUserId());
                        if (talker == null) {
                            continue;
                        }
                        boolean needTranslate = TextService.instance.needTranslate(user, text);
                        if (needTranslate) {
                            TranslateEvent event = new TranslateEvent(text, user.getLanguage());
                            event.addCallback(new Runnable() {
                                @Override
                                public void run() {
                                    ChatService.instance.sendAllianceChatMsg(user.getId(), chat);
                                }
                            });
                            TranslateManager.instance.submit(event);
                        }
                        view = ViewService.instance.createViewChat(user.getId(), chat);
                    }
                }
                if (view != null)
                    response.chats.add(view);
            }

        }

        return response;
    }

    /**
     * 世界聊天
     */
    @RPCMethodAnnotation
    public void createTopic(RequestContext context, RPCCreateTopic.Request request) {
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.WORLD_TOPIC);
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.Topic), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());

        String newContent = request.content;
        Assertion.isTrue(newContent.length() <= 10000, RPCErrorType.ErrorDataError, "topic content leng bigger than %d char", 10000);
        
        ChatService.instance.isNewValidToPushByWorld(user, RPCErrorType.ErrorLessThanMinChatLevel);

        ChatService.instance.checkChatFrequency(user.getId());

        if (request.useTicker == null || !request.useTicker) {
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            for (ChatLimitConfig conf : ConfigManager.getInstance().getChatLimitConfMap().values()) {
                if (conf.getMinLevel() <= cityLevel && cityLevel <= conf.getMaxLevel()) {
                    int limitCount = GSService.instance.isCNGroup(ConstantConfig.server_id) ? conf.getCnCount() : conf.getCount();
                    Assertion.isTrue(ChatService.instance.getTodayCreateTopicNum(user.getId()) < limitCount, RPCErrorType.ErrorChatToomuchError,
                            "user %d chat too much", user.getId());
                }
            }
        }
        
        if (MessageAuditService.instance.needAudit(user.getRegisterChannel(), user.getLoginChannel(), newContent)) {
            ChatService.instance.recordChatFrequency(user.getId());
            OperateLogService.instance.logChatNum(user.getId());
            ChatService.instance.logRepeatLog(user.getId(), request.content);
            if (MessageAuditService.instance.checkContent(user.getId(), "create_topic", newContent) == false) return;
        }
        
        TopicInfo topic = ChatService.instance.addTopic(user, newContent, false, request.useTicker);
        if (user.getLanguage() != GameLanguage.zh_CN && SystemConfigService.instance.isForceTranslateCN()) {
            RequestContext.addOutLinkEvent(new ForceTranslateTopicEvent(topic.getId()));
        }

        ChatService.instance.recordChatFrequency(user.getId());

        // 世界频道广播
        ChatService.instance.pushCreateTopicMessageToWorld(topic);
        OperateLogService.instance.logChatNum(user.getId());
        
        ChatService.instance.logRepeatLog(user.getId(), request.content);
        
        BattlePassService.instance.asynRecord(user, BattlePassTaskType.WorldChat, 1);
    }

    @RPCMethodAnnotation
    public RPCCommentTopic.Response commentTopic(RequestContext context, RPCCommentTopic.Request request) {
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.WORLD_COMMENT);
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.Topic), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());

        ChatService.instance.isValidToPush(user, RPCErrorType.ErrorLessThanMinChatLevel);

        TopicInfo topic = ChatService.instance.findById(TopicInfo.class, request.topicId);
        Assertion.notNull(topic, RPCErrorType.ErrorTopicNotExists, "Topic %d doesn't exists", request.topicId);
        if (!WorldUserManager.getInstance().isLocalUser(topic.getUserId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        WorldUser topicUser = WorldUserManager.getInstance().getUserRead(topic.getUserId());

        if (topicUser == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        ChatService.instance.checkCommentFrequency(user.getId());

        String newComment = request.comment;
        
        if (MessageAuditService.instance.needAudit(user.getRegisterChannel(), user.getLoginChannel(), newComment)) {
            ChatService.instance.recordCommentFrequency(user.getId());
            OperateLogService.instance.logChatNum(user.getId());
            ChatService.instance.logRepeatLog(user.getId(), request.comment);
            if (MessageAuditService.instance.checkContent(user.getId(), "comment_topic", newComment) == false) {
                RPCCommentTopic.Response msg = new RPCCommentTopic.Response();
                msg.comment = null;
                return msg;
            }
        }
        TopicCommentText commentText = ChatService.instance.addTopicComment(user, topic, newComment, request.atUserId);
        if (SystemConfigService.instance.isForceTranslateCN() && commentText.getDefaultLan() != GameLanguage.zh_CN) {
            RequestContext.addOutLinkEvent(new ForceTranslateTopicCommentEvent(commentText.getId()));
        }
        
        if (user.getId() != topic.getUserId()) {
            boolean isFollow = ChatService.instance.isFollow(user.getId(), request.topicId);
            if (!isFollow) {
                TopicFollow follow = new TopicFollow();
                follow.setUserId(user.getId());
                follow.setTopicId(request.topicId);
                ChatService.instance.createTopicFollow(follow);
            }
        }

        ChatService.instance.pushCreateTopicMessageToWorld(topic);
        ChatService.instance.pushUpdateTopicSimple(topic);

        ChatService.instance.recordCommentFrequency(user.getId());

        TopicHot10Manager.instance.recordTopicCommentNum(topic);
        
        OperateLogService.instance.logChatNum(user.getId());
        
        ChatService.instance.logRepeatLog(user.getId(), request.comment);

        RPCCommentTopic.Response msg = new RPCCommentTopic.Response();
        msg.comment = ViewService.instance.createViewTopicComment(topic.getId(), commentText.getId(), user.getId());
        return msg;
    }

    @RPCMethodAnnotation
    public void likeTopic(RequestContext context, RPCLikeTopic.Request request) {
        UserInfo user = context.getUser();

        TopicInfo topic = ChatService.instance.findById(TopicInfo.class, request.topicId);
        Assertion.notNull(topic, RPCErrorType.ErrorTopicNotExists, "Topic %d doesn't exists", request.topicId);

        if (request.isLike) {
            Assertion.isFalse(topic.getLikes().contains(user.getId()), RPCErrorType.ErrorDataError, "user %d already liked the topic %d", user.getId(), topic.getId());
            topic.getLikes().add(user.getId());
        } else {
            Assertion.isFalse(topic.getUnlikes().contains(user.getId()), RPCErrorType.ErrorDataError, "user %d already unliked the topic %d", user.getId(), topic.getId());
            topic.getUnlikes().add(user.getId());
        }

        topic.setLastCommentTime(Time.nowInt());
        ChatService.instance.update(topic);
        ChatService.instance.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());

        ChatService.instance.pushUpdateTopicSimple(topic);
    }

    @RPCMethodAnnotation
    public RPCGetTopicInfo.Response getTopicInfo(RequestContext context, RPCGetTopicInfo.Request request) {
        UserInfo user = context.getUser();
        TopicInfo topic = ChatService.instance.findById(TopicInfo.class, request.topicId);
        Assertion.notNull(topic, RPCErrorType.ErrorTopicNotExists, "Topic %d doesn't exists", request.topicId);
        if (!WorldUserManager.getInstance().isLocalUser(topic.getUserId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        WorldUser topicUser = WorldUserManager.getInstance().getUserRead(topic.getUserId());
        if (topicUser == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        RPCGetTopicInfo.Response msg = new RPCGetTopicInfo.Response();
        msg.topic = ViewService.instance.createViewTopic(user.getId(), user.getId());
        for (long commentId : topic.getComments()) {
            ViewTopicComment vtc = ViewService.instance.createViewTopicComment(topic.getId(), commentId, user.getId());
            if (vtc != null)
                msg.comments.add(vtc);
        }

        return msg;
    }

    @RPCMethodAnnotation
    public void getWorldTopicList(RequestContext context, RPCGetTopicList.Request request) {
        UserInfo user = context.getUser();
        long startId = request.startId;
        ChatService.instance.pushTopic(user, startId, false);
    }

    @RPCMethodAnnotation
    public RPCGetSelfTopic.Response getSelfTopic(RequestContext context, RPCGetSelfTopic.Request request) {
        UserInfo user = context.getUser();

        CommonResponse.updateUserSimpleView(user.getId());

        RPCGetSelfTopic.Response msg = new RPCGetSelfTopic.Response();
        msg.topics.addAll(ChatService.instance.getTopicsByUserId(user.getId(), user.getId()));
        return msg;
    }

    @RPCMethodAnnotation
    public void deleteTopic(RequestContext context, RPCDeleteTopic.Request request) {
        ChatService.instance.deleteTopic(context.getUser().getId(), request.topicId);
    }

    @RPCMethodAnnotation
    public RPCRefreshTopicComment.Response refreshTopicComment(RequestContext context, RPCRefreshTopicComment.Request request) {
        UserInfo user = context.getUser();
        RPCRefreshTopicComment.Response response = new RPCRefreshTopicComment.Response();

        TopicInfo topic = ChatService.instance.findById(TopicInfo.class, request.topicId);
        if (topic != null) {
            for (long commentId : topic.getComments()) {
                if (commentId <= request.maxCommentId)
                    continue;
                ViewTopicComment vtc = ViewService.instance.createViewTopicComment(topic.getId(), commentId, user.getId());
                if (vtc != null)
                    response.comments.add(vtc);
            }
        }

        return response;
    }

    @RPCMethodAnnotation
    public RPCFollowTopic.Response followTopic(RequestContext context, RPCFollowTopic.Request request) {
        UserInfo user = context.getUser();
        List<TopicFollow> followList = ChatService.instance.findTopicFollowByUserId(user.getId());
        Assertion.isTrue(followList.size() < GlobalConf.instance.getMaxTopicFollowNum(), RPCErrorType.ErrorChatFollowLimit, "user %d max follow num", user.getId());
        for (TopicFollow fl : followList) {
            Assertion.isTrue(fl.getTopicId() != request.topicId, RPCErrorType.ErrorDataError, "user %d already follow topic %d", user.getId(), request.topicId);
        }
        TopicInfo topic = ChatService.instance.findById(TopicInfo.class, request.topicId);
        Assertion.notNull(topic, RPCErrorType.ErrorTopicNotExists, "topic %d not exists anymore", request.topicId);

        TopicFollow follow = new TopicFollow();
        follow.setUserId(user.getId());
        follow.setTopicId(request.topicId);
        ChatService.instance.createTopicFollow(follow);

        ChatService.instance.pushUpdateTopicSimple(topic);

        RPCFollowTopic.Response response = new RPCFollowTopic.Response();
        response.topic = ViewService.instance.createViewTopic(request.topicId, user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCUnfollowTopic.Response unfollowTopic(RequestContext context, RPCUnfollowTopic.Request request) {
        UserInfo user = context.getUser();
        List<TopicFollow> followList = ChatService.instance.findTopicFollowByUserId(user.getId());
        TopicFollow follow = null;
        for (TopicFollow fl : followList) {
            if (fl.getTopicId() == request.topicId) {
                follow = fl;
                break;
            }
        }
        if (follow != null) {
            ChatService.instance.deleteTopicFollow(follow);
        }

        TopicInfo topic = ChatService.instance.findById(TopicInfo.class, request.topicId);
        Assertion.notNull(topic, RPCErrorType.ErrorTopicNotExists, "Topic %d doesn't exists", request.topicId);
        ChatService.instance.pushUpdateTopicSimple(topic);

        RPCUnfollowTopic.Response response = new RPCUnfollowTopic.Response();
        response.topicId = request.topicId;
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetTopic10.Response getTopic10(RequestContext context, RPCGetTopic10.Request request) {
        UserInfo user = context.getUser();
        List<ViewTopic> topics = Lists.newArrayList();
        List<Long> top10 = TopicHot10Manager.instance.findTop10();
        for (long topicId : top10) {
            ViewTopic vt = ViewService.instance.createViewTopic(topicId, user.getId());
            if (vt != null)
                topics.add(vt);
        }
        RPCGetTopic10.Response response = new RPCGetTopic10.Response();
        response.topics = topics;
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetFollowTopicList.Response getFollowTopicList(RequestContext context, RPCGetFollowTopicList.Request request) {
        UserInfo user = context.getUser();
        List<ViewTopic> topics = Lists.newArrayList();
        List<ViewTopicComment> comments = Lists.newArrayList();
        List<TopicFollow> followList = ChatService.instance.findTopicFollowByUserId(user.getId());
        for (TopicFollow fl : followList) {
            if (request.topics == null || (request.topics != null && !request.topics.contains(fl.getTopicId()))) {
                TopicInfo topic = ChatService.instance.findById(TopicInfo.class, fl.getTopicId());
                if (topic == null)
                    continue;
                ViewTopic vt = ViewService.instance.createViewTopic(fl.getTopicId(), user.getId());
                if (vt != null)
                    topics.add(vt);

                for (long commentId : topic.getMax3Comments()) {
                    ViewTopicComment vtc = ViewService.instance.createViewTopicComment(fl.getTopicId(), commentId, user.getId());
                    if (vtc != null)
                        comments.add(vtc);
                }
            }
        }
        RPCGetFollowTopicList.Response response = new RPCGetFollowTopicList.Response();
        response.topics = topics;
        response.comments = comments;
        return response;
    }

    @RPCMethodAnnotation
    public RPCRefreshTopicFollowCommentList.Response refreshTopicFollowCommentList(RequestContext context, RPCRefreshTopicFollowCommentList.Request request) {
        UserInfo user = context.getUser();
        List<ViewTopicComment> comments = Lists.newArrayList();
        TopicInfo topic = ChatService.instance.findById(TopicInfo.class, request.topicId);
        if (topic != null) {
            for (long commentId : topic.getComments()) {
                if (request.commentIds != null && !request.commentIds.contains(commentId)) {
                    ViewTopicComment vtc = ViewService.instance.createViewTopicComment(topic.getId(), commentId, user.getId());
                    if (vtc != null)
                        comments.add(vtc);
                }
            }
        }

        RPCRefreshTopicFollowCommentList.Response response = new RPCRefreshTopicFollowCommentList.Response();
        response.comments = comments;
        return response;
    }

    @RPCMethodAnnotation
    public void deleteTopicComment(RequestContext context, RPCDeleteTopicComment.Request request) {
        UserInfo user = context.getUser();

        TopicInfo topic = ChatService.instance.findById(TopicInfo.class, request.topicId);
        Assertion.notNull(topic, RPCErrorType.ErrorTopicNotExists, "topic %d not exists anymore", request.topicId);

        topic.getComments().remove(request.commentId);
        ChatService.instance.update(topic);

        TopicCommentText comment = TextService.instance.getText(TopicCommentText.class, user.getId(), request.commentId);
        if (comment != null) {
            Assertion.isTrue(comment.getUserId() == user.getId(), RPCErrorType.ErrorDataError, "user %d cannot delete another user's comment %d", user.getId(), comment.getUserId());
        }

        TextService.instance.delete(TopicCommentText.class, user.getId(), request.commentId);

        ChatService.instance.pushUpdateTopicSimple(topic);
        TopicHot10Manager.instance.recordTopicCommentNum(topic);
    }

    @RPCMethodAnnotation
    public RPCCreateAllianceGroup.Response createAllianceGroup(RequestContext context, RPCCreateAllianceGroup.Request request) {
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.GROUP_CHAT);
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must join an alliance", user.getId());
        Assertion.isTrue(request.users != null, RPCErrorType.ErrorDataError, "alliance group chat member num must great than 2");
        
        if (GSService.instance.isCNGroup(ConstantConfig.server_id)) {
            MessageAuditService.instance.checkGroupChatRestricted(user.getId(), user.getAllianceId());
        }
        Set<Long> members = Sets.newHashSet();
        members.add(user.getId());
        members.addAll(request.users);

        String newName = GameUtility.eraseEmojis(request.name);
        if (GSService.instance.isCNGroup(ConstantConfig.server_id)) {
            newName = BadWordManager.instance.removeInvalidWords(newName);
        }
        AllianceGroup group = new AllianceGroup();
        group.setAllianceId(user.getAllianceId());
        group.setName(newName);
        group.setCreateUser(user.getId());
        group.setCreateTime(Time.nowLong());
        group.setLastTime(Time.nowLong());
        group.setMembers(Lists.newArrayList(members));
        AllianceGroupService.instance.create(group);

        Mails.sendAllianceGroupMailCreate(group);

        RPCCreateAllianceGroup.Response response = new RPCCreateAllianceGroup.Response();
        response.id = group.getId();
        response.createTime = (int) (group.getCreateTime() / 1000);
        response.name = group.getName();
        response.createUser = group.getCreateUserName();
        response.joinUser = group.getJoinUserName();
        return response;
    }

    @RPCMethodAnnotation
    public void sendAllianceGroup(RequestContext context, RPCSendAllianceGroup.Request request) {
        AllianceGroup group = AllianceGroupService.instance.findById(context.getUser().getAllianceId(), request.groupId);
        Assertion.notNull(group, RPCErrorType.ErrorDataError, "alliance group %d not exists", request.groupId);

        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.GROUP_CHAT);

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must join an alliance", user.getAllianceId());
        Assertion.isTrue(group.getMembers().contains(user.getId()), RPCErrorType.ErrorDataError, "user %d must in group %d , otherwise not able to talk", user.getId(), group.getId());
        Assertion.isTrue(group.getMembers().size() >= 2, RPCErrorType.ErrorGroupChat1, "one person in group cannot bb anymore");
        
        if (MessageAuditService.instance.needAudit(user.getRegisterChannel(), user.getLoginChannel(), request.msg)) {
            MessageAuditService.instance.addGroupChatMail(user, group, request);
            group.setLastTime(Time.nowLong());
            AllianceGroupService.instance.update(group);
            OperateLogService.instance.logChatNum(user.getId());
            ChatService.instance.logRepeatLog(user.getId(), request.msg);
            return;
        }
        
        long atUserId = request.atUserId == null ? UserInfo.ADMIN_USER : request.atUserId;
        Mails.sendAllianceGroupMailChat(group, request.msg, user, atUserId);

        group.setLastTime(Time.nowLong());
        AllianceGroupService.instance.update(group);
        
        OperateLogService.instance.logChatNum(user.getId());
        ChatService.instance.logRepeatLog(user.getId(), request.msg);
    }

    @RPCMethodAnnotation
    public RPCGetAllianceGroupMembers.Response getAllianceGroupMembers(RequestContext context, RPCGetAllianceGroupMembers.Request request) {
        AllianceGroup group = AllianceGroupService.instance.findById(context.getUser().getAllianceId(), request.groupId);
        Assertion.notNull(group, RPCErrorType.ErrorDataError, "alliance group %d not exists", request.groupId);

        RPCGetAllianceGroupMembers.Response response = new RPCGetAllianceGroupMembers.Response();
        response.group = ViewService.instance.createViewAllianceGroup(context.getUser().getAllianceId(), request.groupId);
        return response;
    }

    @RPCMethodAnnotation
    public void leaveAllianceGroup(RequestContext context, RPCLeaveAllianceGroup.Request request) {
        AllianceGroupService.instance.leaveGroup(request.groupId, context.getUser().getId());
    }

    @RPCMethodAnnotation
    public RPCCheckAllianceGroupName.Response checkAllianceGroupName(RequestContext context, RPCCheckAllianceGroupName.Request request) {
        UserInfo user = context.getUser();
        RPCCheckAllianceGroupName.Response response = new RPCCheckAllianceGroupName.Response();
        String newName = GameUtility.eraseEmojis(request.name);
        boolean preCheck = newName.trim().length() >= 2 && newName.trim().length() <= 16 && BadWordManager.instance.getInvalidWords(user.getId(), newName).size() == 0;
        if (!preCheck) {
            response.nameOk = false;
            return response;
        }
        if (MessageAuditService.instance.needAudit(user.getRegisterChannel(), user.getLoginChannel(), newName)) {
            response.nameOk = MessageAuditService.instance.checkContent(user.getId(), "createAllianceGroup", newName);
        }
        else {
            response.nameOk = true;
        }
        return response;
    }

    @RPCMethodAnnotation
    public void leaveAllianceGroup(RequestContext context, RPCJoinAllianceGroup.Request request) {
        UserInfo user = context.getUser();
        if (GSService.instance.isCNGroup(ConstantConfig.server_id)) {
            MessageAuditService.instance.checkGroupChatRestricted(user.getId(), user.getAllianceId());
        }
        AllianceGroupService.instance.joinGroup(request.groupId, context.getUser().getId(), request.joinUsers);
    }

    @RPCMethodAnnotation
    public RPCGetRedPackageInfo.Response getRedPackageInfo(RequestContext context, RPCGetRedPackageInfo.Request request) {
        RPCGetRedPackageInfo.Response response = new RPCGetRedPackageInfo.Response();
        response.info = AllianceRedPackageService.instance.getRedPackageInfo(context.getUser(), request.packageId);
        return response;
    }

    @RPCMethodAnnotation
    public RPCOpenRedPackage.Response openRedPackage(RequestContext context, RPCOpenRedPackage.Request request) {
        RPCOpenRedPackage.Response response = new RPCOpenRedPackage.Response();
        response.info = AllianceRedPackageService.instance.giveRedPackageReward(context.getUser(), request.packageId, request.userId);
        return response;
    }

    @RPCMethodAnnotation
    public void sendRedPackage(RequestContext context, RPCSendRedPackage.Request request) {
        FunctionForbiddenManager.instance.check(context.getUser().getId(), FunctionForbiddenManager.ALLIANCE_RED_PACKAGE);
        AllianceRedPackageService.instance.sendRedPackage(context.getUser(), request.gid, request.level, request.count, request.mojo, request.message);
    }
    
    
    @RPCMethodAnnotation
    public RPCGetMarchSpeedPackageInfo.Response getMarchSpeedPackageInfo(RequestContext context, RPCGetMarchSpeedPackageInfo.Request request) {
        RPCGetMarchSpeedPackageInfo.Response response = new RPCGetMarchSpeedPackageInfo.Response();
        response.info = AllianceMarchSpeedPackageService.instance.getMarchSpeedPackageInfo(context.getUser(), request.packageId);
        return response;
    }

    @RPCMethodAnnotation
    public RPCOpenMarchSpeedPackage.Response openMarchSpeedPackage(RequestContext context, RPCOpenMarchSpeedPackage.Request request) {
        RPCOpenMarchSpeedPackage.Response response = new RPCOpenMarchSpeedPackage.Response();
        response.info = AllianceMarchSpeedPackageService.instance.giveMarchSpeedPackageReward(context.getUser(), request.packageId, request.userId);
        return response;
    }

    @RPCMethodAnnotation
    public void sendMarchSpeedPackage(RequestContext context, RPCSendMarchSpeedPackage.Request request) {
        FunctionForbiddenManager.instance.check(context.getUser().getId(), FunctionForbiddenManager.MARCH_SPEED_PACKAGE);
        AllianceMarchSpeedPackageService.instance.sendMarchSpeedPackage(context.getUser(), request.gid, request.level, request.count, request.message);
    }

    @RPCMethodAnnotation
    public void sharePos(RequestContext context, RPCSharePos.Request request) {
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(context.getUser().getId(), FunctionForbiddenManager.SHARE_POS);
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.AllianceChat), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        AllianceChat chatMsg = ChatService.instance.addSharePosMesage(user, request.x, request.y, request.gid, request.serverId, request.desc);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
    }
    
    @RPCMethodAnnotation
    public void shareCrossMine(RequestContext context, RPCShareCrossMine.Request request) {
        UserInfo user = context.getUser();
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.AllianceChat), RPCErrorType.ErrorBanUserChat, "user %d is a ban user",
                user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        AllianceChat chatMsg = ChatService.instance.addShareCrossMineMessage(user, request.nodeId, request.level, request.desc, request.miningCount);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
    }

    @RPCMethodAnnotation
    public void shareAllianceRallyInfo(RequestContext context, RPCAllianceRallyInfoShare.Request request) {
        UserInfo user = context.getUser();
        AllianceChat chatMsg = ChatService.instance.shareCrossRally(user, request.tid, request.toX, request.toY, request.name);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
    }
    
    @RPCMethodAnnotation
    public void sharePowerAssessInfo(RequestContext context, RPCPowerAssessInfoShare.Request request) {
        UserInfo user = context.getUser();
        ViewSharePowerAssess view = new ViewSharePowerAssess();
        view.assessedPower = request.assessedPower;
        view.partPower = request.partPower;
        view.buildingPower = request.buildingPower;
        view.equipPower = request.equipPower;
        view.titanPower = request.titanPower;
        view.zombiePower = request.zombiePower;
        view.heroPower = request.heroPower;
        view.fighterPower = request.fighterPower;
        
        if (request.isWorld != null && request.isWorld) {
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareAssessedPowerMojo());
            TopicInfo topic = ChatService.instance.sharePowerAssessToWorld(user, view);
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        }
        else {
            AllianceChat chatMsg = ChatService.instance.sharePowerAssessToAlliance(user, view);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }
    
    @RPCMethodAnnotation
    public void needAlliShopItem(RequestContext context, RPCNeedAlliShopItem.Request request) {
        UserInfo user = context.getUser();

        ChatService.instance.checkAlliChatFrequency(user.getId(), request.gid, request.level);

        AllianceChat chatMsg = ChatService.instance.addNeedAlliShopItem(user, request.gid, request.level);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        AllianceItemService.instance.increaseTarget(user.getAllianceId(), request.gid, request.level, 1);

        ChatService.instance.recordAlliChatFrequency(user.getId(), request.gid, request.level);
    }

    public static void main(String[] args) {
        String text = "senin  te amk.orospu evladi\uD83E\uDD23\uD83E\uDD23\uD83E\uDD23\uD83E\uDD23\uD83E\uDD23\uD83E\uDD23\uD83E\uDD23\uD83E\uDD23\uD83E\uDD23\uD83E\uDD23\uD83E\uDD23\uD83E\uDD23\uD83E\uDD23";
        text = BadWordManager.instance.removeInvalidWords(text);
        String defText = text.trim();
        String oriMD5 = MD5.Encoder(defText);
        System.out.println(oriMD5);
    }

    private boolean checkMD5(long userId, String defText, String md5) {
        defText = BadWordManager.instance.removeInvalidWords(userId, defText);
        defText = defText.trim();
        String oriMD5 = MD5.Encoder(defText);
        return md5.equals(oriMD5);
    }

    @RPCMethodAnnotation
    public void updateTranslateText(RequestContext context, RPCUpdateTranslateText.Request request) {
        final GameLanguage lan = IdEnum.get(GameLanguage.class, request.lan);
        final List<String> list = request.list;
        final long userId = context.getUser().getId();
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                int step = 3;
                if (list.size() % 4 == 0) {
                    step = 4;
                }
                for (int idx = 0; idx < list.size(); idx += step) {
                    int type = Integer.parseInt(list.get(idx));
                    long id = Long.parseLong(list.get(idx + 1));
                    String str = list.get(idx + 2);
                    String md5 = null;
                    if (step == 4) {
                        md5 = list.get(idx + 3);
                    }
                    if (type == 1) {
                        TopicInfo topic = ChatService.instance.findTopic(id);
                        if (topic != null) {
                            TopicContentText content = TextService.instance.getText(TopicContentText.class, topic.getTextId());
                            if (content != null && content.getDefaultLan() != lan) {
                                if (!Strings.isNullOrEmpty(md5)) {
                                    String defText = content.getText(content.getDefaultLan());
                                    if (defText == null) {
                                        LoggerService.error("updateTranslateText topic text null! id {} str {}", id, str);
                                    } else {
                                        if (!checkMD5(userId, defText, md5)) {
                                            LoggerService.debug("updateTranslateText topic md5 error! id {} md5 {} defText {} str {} lan {}", id, md5, defText, str, lan);
//                                    return;
                                        }
                                    }
                                } else {
                                    LoggerService.debug("updateTranslateText topic md5 empty! id {} str {}", id, str);
                                }
                                TopicContentTextTranslate tran = TextService.instance.findTopicContentTextTranslate(content.getId(), lan.id());
                                if (tran == null) {
                                    tran = new TopicContentTextTranslate();
                                    tran.setContentId(content.getId());
                                    tran.setTranLan(lan.id());
                                    tran.setTranText(str);
                                    tran.setFromClient(true);
                                    TextService.instance.createTopicContentTextTranslate(tran);
                                }
                            }
                        }
                    } else if (type == 2) {
                        TopicCommentText comment = ChatService.instance.findComment(id);
                        if (comment != null && comment.getDefaultLan() != lan) {
                            if (!Strings.isNullOrEmpty(md5)) {
                                String defText = comment.getText(comment.getDefaultLan());
                                if (defText == null) {
                                    LoggerService.error("updateTranslateText topic comment text null! id {} str {}", id, str);
                                } else {
                                    if (!checkMD5(userId, defText, md5)) {
                                        LoggerService.debug("updateTranslateText topic comment md5 error! id {} md5 {} defText {} str {} lan {}", id, md5, defText, str, lan);
//                                    return;
                                    }
                                }
                            } else {
                                LoggerService.debug("updateTranslateText topic comment md5 empty! id {} str {}", id, str);
                            }
                            TopicCommentTextTranslate tran = TextService.instance.findTopicCommentTextTranslate(comment.getId(), lan.id());
                            if (tran == null) {
                                tran = new TopicCommentTextTranslate();
                                tran.setCommentId(comment.getId());
                                tran.setTranLan(lan.id());
                                tran.setTranText(str);
                                tran.setFromClient(true);
                                TextService.instance.createTopicCommentTextTranslate(tran);
                            }
                        }
                    } else if (type == 3) {
                        AllianceChat chat = ChatService.instance.findAllianceChat(id);
                        if (chat != null) {
                            AllianceChatText content = TextService.instance.getText(AllianceChatText.class, chat.getTextId());
                            if (content != null && content.getDefaultLan() != lan && Strings.isNullOrEmpty(content.getText(lan))) {
                                if (!Strings.isNullOrEmpty(md5)) {
                                    String defText = content.getText(content.getDefaultLan());
                                    if (defText == null) {
                                        LoggerService.error("updateTranslateText alliance chat text null! id {} str {}", id, str);
                                    } else {
                                        if (!checkMD5(userId, defText, md5)) {
                                            LoggerService.debug("updateTranslateText alliance chat md5 error! id {} md5 {} defText {} str {} lan {}", id, md5, defText, str, lan);
//                                    return;
                                        }
                                    }
                                } else {
                                    LoggerService.debug("updateTranslateText alliance chat md5 empty! id {} str {}", id, str);
                                }
                                content.setText(lan, str);
                                TextService.instance.update(content);
                            }
                        }
                    }
                }
            }
        });
    }
    
    
    @RPCMethodAnnotation
    public void updateAllianceAgendaTranslateText(RequestContext context, RPCUpdateAllianceAgendaTranslateText.Request request) {
    	UserInfo userInfo = context.getUser();
    	AllianceInfo alliance = AllianceService.instance.getAllianceInfo(userInfo);
    	if(alliance == null) {
    		return;
    	}
        final GameLanguage lan = IdEnum.get(GameLanguage.class, request.lan);
        LoggerService.debug("updateAllianceAgendaTranslateText...lan :{} ",lan);
        final List<String> list = request.list;
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                for (int idx = 0; idx < list.size(); idx += 3) {
                    long id = Long.parseLong(list.get(idx));
                    String str  = list.get(idx + 1);
                	String str1 = list.get(idx + 2);
                	List<AllianceAgenda> allianceAgendas = AllianceAgendaService.instance.getAllianceAgenda(alliance.getId());
                	AllianceAgenda allianceAgenda = null;
                	for(AllianceAgenda agenda :  allianceAgendas) {
                		if(agenda.getId() == id) {
                			allianceAgenda = agenda;
                		}
                	}
                	if(allianceAgenda != null) {
                		AllianceAgendaTitleText titleText = TextService.instance.getText(AllianceAgendaTitleText.class, allianceAgenda.getTitleTextId());
                    	AllianceAgendaCommentText contentText = TextService.instance.getText(AllianceAgendaCommentText.class, allianceAgenda.getContentTextId());
                    	if(titleText != null && titleText.getDefaultLan() != lan && Strings.isNullOrEmpty(titleText.getText(lan))) {
                    		titleText.setText(lan, str);
                            TextService.instance.update(titleText);
                    	}
                    	
                    	if(contentText != null && contentText.getDefaultLan() != lan && Strings.isNullOrEmpty(contentText.getText(lan))) {
                    		contentText.setText(lan, str1);
                            TextService.instance.update(contentText);
                    	}
                	}
                }
            }
        });
    }

    @RPCMethodAnnotation(auth = false)
    public void dismissEnemyRally(RequestContext context, RPCDismissEnemyRally.Request request) {
        //这个方法在wao里面不是客户端调用，而是服务器跨服调用，所以auth=false
        ChatService.instance.addDismissEnemyRallyMessage(request.allianceId, request.dismissName, request.dismissX, request.dismissY);
    }
    
    @RPCMethodAnnotation
    public void shareEquipInfo(RequestContext context, RPCShareEquipInfo.Request request) {
        UserInfo user = context.getUser();
        if (request.world != null && request.world) {
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareEquipMojo());
            TopicInfo topic = ChatService.instance.addTopicEquipShare(user, request.gid, request.level, request.excellentGid, request.excellentValue, request.strengthLvl);
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        } else {
            AllianceChat chatMsg = ChatService.instance.addAllianceEquipShare(user, request.gid, request.level, request.excellentGid, request.excellentValue, request.strengthLvl);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }

    @RPCMethodAnnotation
    public void equipDetailShare(RequestContext context, RPCEquipDetailShare.Request request) {
        UserInfo user = context.getUser();
        EquipInfo equip = EquipService.instance.findById(user.getId(), request.id);
        Assertion.notNull(equip, RPCErrorType.ErrorDataError, "equip not find user %d id %d", user.getId(), request.id);
        if (request.world != null && request.world) {
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareEquipMojo());
            TopicInfo topic = ChatService.instance.addTopicEquipDetailShare(user, equip);
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        } else {
            AllianceChat chatMsg = ChatService.instance.addAllianceEquipDetailShare(user, equip);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }
    
    @RPCMethodAnnotation
    public void shareHeroUpgradeStarLv(RequestContext context, RPCShareHeroUpgradeStarLv.Request request){
        UserInfo user = context.getUser();
        ViewShareHero shareHero = HeroService.instance.getHeroShareInfo(user.getId(), request.heroGid, 0);
        if (request.world != null && request.world == true) {
            TopicInfo topic = ChatService.instance.shareHeroToWorld(user, shareHero);
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareHeroMojo());
        } else {
            AllianceChat chatMsg = ChatService.instance.shareHeroToAlliance(user, shareHero);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }
    
    @RPCMethodAnnotation
    public void shareCityWarResult(RequestContext context, RPCShareCityWarResult.Request request){
        UserInfo user = context.getUser();
        if (SystemConfigService.instance.isCityWarABTest()) {
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            Assertion.isTrue(cityLevel >= GlobalConf.instance.getInCityWarABTestShareLevel(), RPCErrorType.ErrorCheckCodeLevel,
                    "level required! user=%d, level=%d, requiredLevel=%d", user.getId(), cityLevel, GlobalConf.instance.getInCityWarABTestShareLevel());
        }

        if (request.world != null && request.world) {
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getInCityWarShareGold());
            TopicInfo topic = ChatService.instance.addTopicCityWarResult(user, request.point);
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        } else {
            AllianceChat chatMsg = ChatService.instance.addAllianceCityWarShare(user, request.point);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }
    
    @RPCMethodAnnotation
    public void syncAlliChatMsg(RequestContext context, RPCSyncAlliChatMsg.Request request) {
        UserInfo user = context.getUser();
        if (user.hasAlliance() && request.chatIds != null && request.chatIds.size() > 0) {
            long minChatId = Collections.min(request.chatIds);
            List<Integer> excludeType = Lists.newArrayList(ViewChatType.CrossKingdomWarMessage.id(), ViewChatType.CrossKingdomWarMessageShare.id(), ViewChatType.AlliBattle.id(),
                    ViewChatType.AlliBattleSpy.id(), ViewChatType.AlliBattleCommand.id());
            List<AllianceChat> allianceMsgs = ChatService.instance.getStorageManager().getDbTool().queryList("select * from " + AllianceChat.EntryTableName + " where alliance_id=" + user
                    .getAllianceId() + " and id>" + minChatId + " and id not in (" + GameUtility.convertListToString(request.chatIds) + ") and type not in (" + GameUtility.convertListToString(
                            excludeType) + ")", AllianceChat.class, new Object[] {});
            for (AllianceChat chat : allianceMsgs) {
                ChatService.instance.sendAllianceChatMsg(user.getId(), chat);
            }
        }
    }
    
    @RPCMethodAnnotation(noReturn = true)
    public RPCGoogleCloudTranslate.Response googleCloudTranslate(RequestContext context, RPCGoogleCloudTranslate.Request request) {
        CamelCloudTranslator.instance.doTranslate(context.getUser().getId(), request.chatType, request.chatId, request.commonRequest.sid);
        RPCGoogleCloudTranslate.Response resp = new RPCGoogleCloudTranslate.Response();
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCGetPresidentPackageInfo.Response getPresidentPackageInfo(RequestContext context, RPCGetPresidentPackageInfo.Request request) {
        RPCGetPresidentPackageInfo.Response response = new RPCGetPresidentPackageInfo.Response();
        response.info = KingdomService.instance.getKingdomPresidentPackageInfo(context.getUser(), request.packageId);
        return response;
    }

    @RPCMethodAnnotation
    public void sendPresidentPackage(RequestContext context, RPCSendPresidentPackage.Request request) {
        FunctionForbiddenManager.instance.check(context.getUser().getId(), FunctionForbiddenManager.PRESIDENT_PACKAGE);
        KingdomService.instance.sendKingdomPresidentPackage(context.getUser(), request.gid, request.level, request.count, request.message);
    }

    @RPCMethodAnnotation
    public RPCOpenPresidentPackage.Response openPresidentPackage(RequestContext context, RPCOpenPresidentPackage.Request request) {
        RPCOpenPresidentPackage.Response response = new RPCOpenPresidentPackage.Response();
        response.info = KingdomService.instance.giveKingdomPresidentPackageReward(context.getUser(), request.packageId, request.userId);
        return response;
    }

    @RPCMethodAnnotation
    public void teamRacingTeamShare(RequestContext context, RPCTeamRacingTeamShare.Request request) {
        UserInfo user = context.getUser();
        UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());
        TeamRacingTeamInfo teamInfo = null;
        List<String> colorAndLvs = Lists.newArrayList();
        if (userAct != null) {
            teamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), userAct.getActivityId());

            UserTeamRacingMotor motor = TeamRacingMotorService.instance.getMotorInUse(userAct.getUserId(), userAct.getActivityId());
            colorAndLvs.add(String.valueOf(motor.getColor()));
            colorAndLvs.add(String.valueOf(motor.getLevel()));

            colorAndLvs.add(String.valueOf(motor.getGrowOil()));
            colorAndLvs.add(String.valueOf(motor.getGrowSpeed()));
        }
        if (teamInfo == null || colorAndLvs.size() == 0) {
            LoggerService.debug("team racing user {} share team info , team no exists", user.getId());
            return;
        }
        if (request.world != null && request.world) {
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareHeroMojo());
            TopicInfo topic = ChatService.instance.addTopicShareTeam(user, teamInfo.getId(), teamInfo.getName(), teamInfo.getLimitColor(), teamInfo.getLimitLv(),
                    colorAndLvs, teamInfo.getActivityId());
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        } else {
            AllianceChat chatMsg = ChatService.instance.addShareAllianceTeamMessage(user, teamInfo.getName(), teamInfo.getId(), teamInfo.getLimitColor(),
                    teamInfo.getLimitLv(), colorAndLvs, teamInfo.getActivityId());
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }

    @RPCMethodAnnotation
    public void uraniumWishCardShare(RequestContext context, RPCUraniumWishCardShare.Request request) {
        UserInfo user = context.getUser();
        UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            return;
        }
        // UserUraniumWishCard userWishCard = UraniumWishCardActivityService.instance.getUserUraniumWishCard(user.getId(), activityConf.id());
        // if (userWishCard == null) {
        //     return;
        // }
        int count = request.count;
        if (request.world != null && request.world) {
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareHeroMojo());
            TopicInfo topic = ChatService.instance.addTopicUraniumWishCard(user, count);
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        } else {
            AllianceChat chatMsg = ChatService.instance.addShareUraniumWishCardMessage(user, count);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }

    @RPCMethodAnnotation
    public void bigHitShare(RequestContext context, RPCBigHitShare.Request request) {
        UserInfo user = context.getUser();
        BigHitActivityConf actConf = BigHitActivityManager.instance.getCurrentActivity();

        if (actConf == null) {
            LoggerService.debug("share big hit, act no exists");
            return;
        }
        UserBigHitAct userAct = BigHitActivityService.instance.getUserAct(user.getId(), actConf);
        if (userAct == null) {
            LoggerService.debug("share big hit, user act no exists");
            return;
        }

        if (userAct.getTakeRewardStatus() != GameEnums.BigHitTakeState.taked.id()) {
            LoggerService.debug("share big hit, user act is not taked state");
            return;
        }


        if (request.world != null && request.world) {
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareHeroMojo());
            TopicInfo topic = ChatService.instance.addTopicShareBigHit(user, userAct.getHitMojo());
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        } else {
            AllianceChat chatMsg = ChatService.instance.addShareAllianceBighitMessage(user, userAct.getHitMojo());
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }

    @RPCMethodAnnotation
    public void shareTitan(RequestContext context, RPCTitanShare.Request request) {
        UserInfo user = context.getUser();
        if (request.world != null && request.world) {
            FunctionForbiddenManager.instance.check(context.getUser().getId(), FunctionForbiddenManager.WORLD_SHARE_TITAN);
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareHeroMojo());
            Titan titan = TitanService.instance.getTitan(user.getId(), request.type);
            Assertion.notNull(titan, RPCErrorType.ErrorDataError, "shareTitan is null userId: %d,type : %d", user.getId(), request.type);
            TitanShareInfo titanShareInfo = new TitanShareInfo(titan);
            titanShareInfo.setEquipGid(request.equipGid);
            TopicInfo topic = ChatService.instance.addTopicShareTitan(user, titanShareInfo);
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        } else {
            FunctionForbiddenManager.instance.check(context.getUser().getId(), FunctionForbiddenManager.ALLIANCE_SHARE_TITAN);
        	AllianceChat chatMsg = TitanService.instance.shareTitan(user, request);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }
    
    @RPCMethodAnnotation
    public void shareTitanSkin(RequestContext context, RPCTitanSkinShare.Request request) {
    	UserInfo user = context.getUser();
    	if (request.world != null && request.world) {
            FunctionForbiddenManager.instance.check(context.getUser().getId(), FunctionForbiddenManager.WORLD_SHARE_TITAN);
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareHeroMojo());
            TitanSkin titanSkin = TitanService.instance.getTitanSkinsByGid(user.getId(), request.gid);
    		Assertion.notNull(titanSkin, RPCErrorType.ErrorDataError, "shareTitanSkin is null userId: %d,gid : %d",user.getId(),request.gid);
    		Titan titan = TitanService.instance.getTitan(user.getId(), titanSkin.getTitanType());
            Assertion.notNull(titan, RPCErrorType.ErrorDataError, "shareTitanSkin is null userId: %d,type : %d",user.getId(), titanSkin.getTitanType());
            TitanShareInfo titanShareInfo = new TitanShareInfo(titan);
            titanShareInfo.setTitanSkin(titanSkin);
            titanShareInfo.setEquipGid(request.equipGid);
            int skinTotalStar = TitanService.instance.getTitanSkinTotalStar(titan);
            titanShareInfo.setSkinTotalStar(skinTotalStar);
            TopicInfo topic = ChatService.instance.addTopicShareTitanSkin(user, titanShareInfo);
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        } else {
            FunctionForbiddenManager.instance.check(context.getUser().getId(), FunctionForbiddenManager.ALLIANCE_SHARE_TITAN);
            AllianceChat chatMsg = TitanService.instance.shareTitanSkin(user, request);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }
    
    @RPCMethodAnnotation
    public void valleyWarPos(RequestContext context, RPCValleyWarPos.Request request) {
        UserInfo user = context.getUser();
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.AllianceChat), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        AllianceChat chatMsg = ChatService.instance.addValleyWarMesage(user, request.nodeId, request.serverId, request.desc);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
    }
    
    @RPCMethodAnnotation
    public void shareValleyNodePos(RequestContext context, RPCShareValleyWarNodePos.Request request) {
        UserInfo user = context.getUser();
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.AllianceChat), RPCErrorType.ErrorBanUserChat, "user %d is a ban user",
                user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        AllianceChat chatMsg = ChatService.instance.addShareValleyNodePosMessage(user, request.nodeId, request.serverId, request.allianceShortName,request.spy,request.warId, request.alliId);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
    }
    
    @RPCMethodAnnotation
    public void shareSurvivalNodePos(RequestContext context, RPCSWShareNodePos.Request request) {
        UserInfo user = context.getUser();
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.AllianceChat), RPCErrorType.ErrorBanUserChat, "user %d is a ban user",
                user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d not have war", user.getId());
        AllianceChat chatMsg = ChatService.instance.addShareSurvivalNodePosMessage(user, request.nodeId, request.serverId, request.allianceShortName,request.spy,war.getId());
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
    }
    
    @RPCMethodAnnotation
    public RPCSendEmoji.Response sendEmoji(RequestContext context, RPCSendEmoji.Request request) {
        UserInfo user = context.getUser();
        RPCSendEmoji.Response resp = new RPCSendEmoji.Response();
        if (request.type == EmojiChatType.Topic.id()) {
            FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.WORLD_TOPIC);
            Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.Topic), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());
            ChatService.instance.isNewValidToPushByWorld(user, RPCErrorType.ErrorLessThanMinChatLevel);
            ChatService.instance.checkChatFrequency(user.getId());
            TopicInfo topic = ChatService.instance.addTopicEmoji(user, request.gid, false);
            
            ChatService.instance.recordChatFrequency(user.getId());

            // 世界频道广播
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
            OperateLogService.instance.logChatNum(user.getId());
            
            BattlePassService.instance.asynRecord(user, BattlePassTaskType.WorldChat, 1);
        } else if (request.type == EmojiChatType.TopicComment.id()) {
            FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.WORLD_COMMENT);
            Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.Topic), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());
            ChatService.instance.isValidToPush(user, RPCErrorType.ErrorLessThanMinChatLevel);
            TopicInfo topic = ChatService.instance.findById(TopicInfo.class, request.topicId);
            Assertion.notNull(topic, RPCErrorType.ErrorTopicNotExists, "Topic %d doesn't exists", request.topicId);
            if (!WorldUserManager.getInstance().isLocalUser(topic.getUserId())) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
            WorldUser topicUser = WorldUserManager.getInstance().getUserRead(topic.getUserId());

            if (topicUser == null) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }

            ChatService.instance.checkCommentFrequency(user.getId());

            TopicCommentText commentText = ChatService.instance.addTopicCommentEmoji(user, topic, request.gid);
            
            if (user.getId() != topic.getUserId()) {
                boolean isFollow = ChatService.instance.isFollow(user.getId(), request.topicId);
                if (!isFollow) {
                    TopicFollow follow = new TopicFollow();
                    follow.setUserId(user.getId());
                    follow.setTopicId(request.topicId);
                    ChatService.instance.createTopicFollow(follow);
                }
            }

            ChatService.instance.pushCreateTopicMessageToWorld(topic);
            ChatService.instance.pushUpdateTopicSimple(topic);

            ChatService.instance.recordCommentFrequency(user.getId());

            TopicHot10Manager.instance.recordTopicCommentNum(topic);
            
            OperateLogService.instance.logChatNum(user.getId());
            
            resp.comment = ViewService.instance.createViewTopicComment(topic.getId(), commentText.getId(), user.getId());
            
        } else if (request.type == EmojiChatType.Alliance.id()) {
            FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.ALLIANCE_CHAT);
            Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.AllianceChat), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());

            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

            AllianceChat chatMsg = ChatService.instance.addAllianceMessageEmoji(user, request.gid);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg, true);
            OperateLogService.instance.logChatNum(user.getId());
        } else if (request.type == EmojiChatType.SingleChat.id()) {
            FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.SINGLE_MAIL);
            Assertion.isTrue(request.receiver != null, RPCErrorType.ErrorDataError, "receiver is null");
            UserInfo recver = AccountService.instance.getUserInfo(request.receiver);
            ChatService.instance.isNewValidToPushByMail(user, RPCErrorType.ErrorLessThanMailChatLevel);

            Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.Mail), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());
            Assertion.isTrue(WorldUserManager.getInstance().isLocalUser(user.getId()), RPCErrorType.ErrorDataError, "user %d not in this server",
                    request.receiver);

            Assertion.isTrue(user.getFromServerId() == recver.getFromServerId(), RPCErrorType.ErrorCloseSingleChat, "user %d send msg to %d error", user.getId(), request.receiver);
            
            if (GSService.instance.isCNGroup(ConstantConfig.server_id)) {
                boolean banned = MessageAuditService.instance.isSingleChatRestricted(user.getId());
                if (banned) {
                    return resp;
                }
            }
            
            ViewUserSimple viewSender =  ViewService.instance.createSimplestUserInfoViewForMail(user.getId());
            ViewUserSimple viewReceiver =  ViewService.instance.createSimplestUserInfoViewForMail(recver.getId());

            SingleChatMail sendMail = Mails.sendSingleChatEmojiMail(viewSender, viewReceiver, viewSender.id, request.gid/*, request.gif*/);
            SingleChatMail recvMail = Mails.sendSingleChatEmojiMail(viewSender, viewReceiver, viewReceiver.id, request.gid /*, request.gif*/);

            List<MailBasic> localList = Lists.newArrayList();
            if (sendMail != null) {
                localList.add(sendMail);
            }
            if (recvMail != null) {
                localList.add(recvMail);
            }
            MailService.instance.createLocalMails(localList, false);
            OperateLogService.instance.logChatNum(user.getId());
        } else if (request.type == EmojiChatType.Group.id()) {
            FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.GROUP_CHAT);
            AllianceGroup group = AllianceGroupService.instance.findById(context.getUser().getAllianceId(), request.groupId);
            Assertion.notNull(group, RPCErrorType.ErrorDataError, "alliance group %d not exists", request.groupId);

            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must join an alliance", user.getAllianceId());
            Assertion.isTrue(group.getMembers().contains(user.getId()), RPCErrorType.ErrorDataError, "user %d must in group %d , otherwise not able to talk", user.getId(), group.getId());
            Assertion.isTrue(group.getMembers().size() >= 2, RPCErrorType.ErrorGroupChat1, "one person in group cannot bb anymore");
            
            
            Mails.sendAllianceGroupMailEmoji(group, user, request.gid);

            group.setLastTime(Time.nowLong());
            AllianceGroupService.instance.update(group);
            OperateLogService.instance.logChatNum(user.getId());
            
        } else if (request.type == EmojiChatType.AllianceMail.id()) {
            FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.GROUP_CHAT);
            Set<Long> notifyUsers = Sets.newHashSet();
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());
            for (AllianceMember member : members) {
                notifyUsers.add(member.getUserId());
            }
            Long topicId = 0L;
            if (request.topicId == null || request.topicId == 0) {
                if (GSService.instance.isCNGroup(ConstantConfig.server_id)) {
                    MessageAuditService.instance.checkGroupChatRestricted(user.getId(), user.getAllianceId());
                }
                topicId = Mails.sendGroupChatMailTopicEmoji(user, request.gid);
                notifyUsers.remove(user.getId());
            } else {
                topicId = request.topicId;
            }
            for (long receiverId : notifyUsers) {
                Mails.sendGroupChatMailCommentEmoji(user, receiverId, topicId, request.gid);
            }
            resp.topicId = topicId;
        }
        return resp;
    }

    @RPCMethodAnnotation
    public void tkWarPos(RequestContext context, RPCTkWarPos.Request request) {
        UserInfo user = context.getUser();
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.AllianceChat), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        AllianceChat chatMsg = ChatService.instance.addTkWarMesage(user, request.nodeId, request.serverId, request.desc);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
    }

    @RPCMethodAnnotation
    public void shareTkNodePos(RequestContext context, RPCTkShareWarNodePos.Request request) {
        UserInfo user = context.getUser();
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.AllianceChat), RPCErrorType.ErrorBanUserChat, "user %d is a ban user",
                user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        AllianceChat chatMsg = ChatService.instance.addShareTkNodePosMessage(user, request.nodeId, request.serverId, request.allianceShortName,request.spy,request.warId, request.alliId);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
    }

    @RPCMethodAnnotation
    public void shareDecorateDocks(RequestContext context, RPCDecorateShareDocks.Request request) {
        UserInfo user = context.getUser();
        List<ViewDecorateBuilding> viewDecorateDock = Lists.newArrayList();
        Map<Integer, DecorateDock> userDockMap = DecorateService.instance.getDecorateDocks(user.getId()).stream().collect(Collectors.toMap(DecorateDock::getGid, decorateDock -> decorateDock));
        Set<Integer> docksGidConf = ConfigManager.getInstance().getDecorateDockConf().keySet();
        for (Integer gid : docksGidConf) {
            ViewDecorateBuilding view = null;
            DecorateDock dock = userDockMap.get(gid);
            if (dock != null) {
                view = dock.toView();
            } else {
                view = new ViewDecorateBuilding();
                view.gid = gid;
                // 等级-1表示没有
                view.level = -1;
            }
            viewDecorateDock.add(view);
        }
        Assertion.isFalse(viewDecorateDock.isEmpty(), RPCErrorType.ErrorDataError, "user %d not have decorate buildings.", user.getId());
        if (request.world != null && request.world) {
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareHeroMojo());
            TopicInfo topic = ChatService.instance.addTopicDecorateDock(user, viewDecorateDock);
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        } else {
            AllianceChat chatMsg = ChatService.instance.addAllianceDecorateDock(user, viewDecorateDock);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }

    private void putDecoreateView(Map<Integer, ViewDecorateBuilding> map, ViewDecorateBuilding view) {
        if (!map.containsKey(view.gid)) {
            map.put(view.gid, view);
        } else {
            ViewDecorateBuilding cache = map.get(view.gid);
            if (cache.level < view.level) {
                map.put(view.gid, view);
            }
        }
    }

    @RPCMethodAnnotation
    public void shareDecorateBuildings(RequestContext context, RPCDecorateShareBuildings.Request request) {
        UserInfo user = context.getUser();
        List<ViewDecorateBuilding> viewDecorateBuildings = Lists.newArrayList();
        DecorateBuilding building = DecorateService.instance.getDecorateBuilding(user.getId(), request.id);
        Assertion.notNull(building, RPCErrorType.ErrorDataError, "decorateBuilding is null. userId: %d, request id: %d", user.getId(), request.id);
        DecorateConf conf = DecorateConfManager.getDecorateConf(building.getGid());
        if (conf.isSuit()) {
            List<DecorateBuilding> buildings = DecorateService.instance.getDecorateBuildings(user.getId());
            List<DecorateItem> items = DecorateService.instance.getDecorateItems(user.getId());
            Map<Integer, ViewDecorateBuilding> map = Maps.newHashMap();
            if (conf.isSuitBase()) {
                putDecoreateView(map, building.toShareView());
                for (int gid : conf.getUnits()) {
                    for (DecorateBuilding b : buildings) {
                        if (b.getGid() == gid) {
                            putDecoreateView(map, b.toShareView());
                        }
                    }
                    for (DecorateItem i : items) {
                        if (i.getGid() == gid) {
                            putDecoreateView(map, i.toShareView());
                        }
                    }
                }
            } else {
                int baseGid = conf.getSuitBaseGid();
                DecorateConf baseConf = DecorateConfManager.getDecorateConf(baseGid);
                for (DecorateBuilding b : buildings) {
                    if (b.getGid() == baseGid) {
                        putDecoreateView(map, b.toShareView());
                    }
                }
                for (DecorateItem i : items) {
                    if (i.getGid() == baseGid) {
                        putDecoreateView(map, i.toShareView());
                    }
                }
                for (int gid : baseConf.getUnits()) {
                    for (DecorateBuilding b : buildings) {
                        if (b.getGid() == gid) {
                            putDecoreateView(map, b.toShareView());
                        }
                    }
                    for (DecorateItem i : items) {
                        if (i.getGid() == gid) {
                            putDecoreateView(map, i.toShareView());
                        }
                    }
                }
            }
            viewDecorateBuildings.addAll(map.values());
        } else {
            viewDecorateBuildings.add(building.toView());
        }

        Assertion.isFalse(viewDecorateBuildings.isEmpty(), RPCErrorType.ErrorDataError, "user %d not have decorate buildings, error id %d.", user.getId(), request.id);
        if (request.world != null && request.world) {
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareHeroMojo());
            TopicInfo topic = ChatService.instance.addTopicDecorateBuilding(user, viewDecorateBuildings);
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        } else {
            AllianceChat chatMsg = ChatService.instance.addAllianceDecorateBuilding(user, viewDecorateBuildings);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }

    @RPCMethodAnnotation
    public void shareFighter(RequestContext context, RPCFighterShare.Request request) {
        UserInfo user = context.getUser();
        Fighter fighter = FighterService.instance.getUserFighterById(user.getId(), request.id);
        FighterService.instance.checkFighter(fighter, user.getId(), request.id);
        if (request.world != null && request.world) {
            FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.WORLD_SHARE_FIGHTER);
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareHeroMojo());
            FighterShareInfo fighterShareInfo = new FighterShareInfo(fighter);
            TopicInfo topic = ChatService.instance.addTopicShareFighter(user, fighterShareInfo);
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        } else {
            FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.ALLIANCE_SHARE_FIGHTER);
            AllianceChat chatMsg = FighterService.instance.shareFighter(user, request.id);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }
}
