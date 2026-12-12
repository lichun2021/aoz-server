package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.KingdomWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.GameEnums.ViewChatType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceLogItem;
import com.camelgames.doomsdayserver.bean.ArtifactBossNodeInfo;
import com.camelgames.doomsdayserver.bean.FighterShareInfo;
import com.camelgames.doomsdayserver.bean.SummonMonsterNodeInfo;
import com.camelgames.doomsdayserver.bean.TitanShareInfo;
import com.camelgames.doomsdayserver.bean.TreasureNodeInfo;
import com.camelgames.doomsdayserver.bean.UserGifLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AlliBattleShareReport;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.AllianceMarchSpeedPackage;
import com.camelgames.doomsdayserver.bean.chat.AllianceRedPackage;
import com.camelgames.doomsdayserver.bean.chat.AllianceShare;
import com.camelgames.doomsdayserver.bean.chat.ChatBasic;
import com.camelgames.doomsdayserver.bean.chat.TopicFollow;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.chat.TopicSurvivalShare;
import com.camelgames.doomsdayserver.bean.items.EquipInfo;
import com.camelgames.doomsdayserver.bean.oplog.OperateRepeatChatLog;
import com.camelgames.doomsdayserver.bean.trans.AllianceChatText;
import com.camelgames.doomsdayserver.bean.trans.TopicCommentText;
import com.camelgames.doomsdayserver.bean.trans.TopicContentText;
import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.doomsdayserver.configs.ChatKeywordConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarChatManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliBattleShareReportSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareGiveFlower;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareHero;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSharePowerAssess;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicSimple;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.chat.ChatLogger;
import com.camelgames.doomsdayserver.service.chat.WorldTopicLogger;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.trans.TranslateEvent;
import com.camelgames.doomsdayserver.trans.TranslateManager;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.TopicFollowerManager;
import com.camelgames.doomsdayserver.world.TopicHot10Manager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.MD5;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChatService {

    public static ChatService instance;
    protected GameStorageManager storageManager;
    private WorldTopicLogger worldTopicLogger;
    private final ConcurrentHashMap<Long, ChatLogger> allianceLogger = new ConcurrentHashMap<Long, ChatLogger>();
    private final ConcurrentHashMap<Long, Integer> lastChatTimeMap = new ConcurrentHashMap<Long, Integer>();
    private final ConcurrentHashMap<Long, Integer> lastCommentTimeMap = new ConcurrentHashMap<Long, Integer>();
    private final ConcurrentHashMap<String, Long> alliShopTimeMap = new ConcurrentHashMap<String, Long>();
    private final ConcurrentHashMap<Long, ConcurrentHashMap<Long, Long>> pvpRallyShareMap = new ConcurrentHashMap<Long, ConcurrentHashMap<Long, Long>>(); /// userId -> (troopId -> chatMsgId)
    
    public ChatService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends ChatBasic> void create(T t) {
        this.storageManager.create(t);
    }

    public <T extends ChatBasic> void delete(T t) {
        this.storageManager.delete(t);
    }

    public <T extends ChatBasic> void update(T t) {
        this.storageManager.update(t);
    }

    public <T extends ChatBasic> T findById(Class<T> clazz, long id) {
        return this.storageManager.get(clazz, id);
    }

    public <T extends ChatBasic> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }

    public void create(AllianceShare allianceShare) {
        this.storageManager.create(allianceShare);
    }

    public void delete(AllianceShare allianceShare) {
        this.storageManager.delete(allianceShare);
    }

    public void update(AllianceShare allianceShare) {
        this.storageManager.update(allianceShare);
    }

    public void create(AlliBattleShareReport report) {
        this.storageManager.create(report);
    }

    public void delete(AlliBattleShareReport report) {
        this.storageManager.delete(report);
    }

    public void create(TopicSurvivalShare share) {
        this.storageManager.create(share);
    }

    public TopicSurvivalShare findShare(long shareId) {
        return this.storageManager.get(TopicSurvivalShare.class, shareId);
    }

    public AllianceShare findAllianceShareById(long id) {
        return this.storageManager.get(AllianceShare.class, id);
    }

    public AlliBattleShareReport findAlliBattleShareReport(long id) {
        return this.storageManager.get(AlliBattleShareReport.class, id);
    }

    public List<AllianceShare> findAllianceShareByAllianceId(long allianceId) {
        return this.storageManager.query(AllianceShare.class, allianceId);
    }

    @SuppressWarnings("rawtypes")
    public ChatLogger getAllianceLogger(long allianceId) {
        List<Integer> allibattleType = Lists.newArrayList(ViewChatType.AlliBattle.id(), ViewChatType.AlliBattleSpy.id());
        ChatLogger logger = allianceLogger.get(allianceId);
        if (logger == null) {
            logger = new ChatLogger(AllianceChat.class);
            List<Map> resultMap = GameStorageManager.getInstance().getDbTool().getList(
                    "select id from " + AllianceChat.EntryTableName + " where alliance_id=" + allianceId + " and type not in (" + GameUtility.convertListToString(allibattleType) + ")",
                    new Object[]{});
            for (Map row : resultMap) {
                logger.addMessage(((Number) row.get("id")).longValue());
            }
            allianceLogger.put(allianceId, logger);
        }
        return logger;
    }

    @SuppressWarnings("rawtypes")
    public synchronized WorldTopicLogger getWorldTopicLogger() {
        WorldTopicLogger temp = worldTopicLogger;
        if (temp == null) {
            temp = new WorldTopicLogger();
            List<Map> resultMap = GameStorageManager.getInstance().getDbTool().getList("select id,last_comment_time from " + TopicInfo.EntryTableName + " where only_sender=0;", new Object[]{});
            for (Map row : resultMap) {
                long id = ((Number) row.get("id")).longValue();
                int lastCommentTime = ((Number) row.get("last_comment_time")).intValue();
                temp.recordTopic(id, lastCommentTime);
            }
            worldTopicLogger = temp;
        }
        return temp;
    }

    public List<AllianceChat> queryTop(long startId, long allianceId, int count) {
        return this.getAllianceLogger(allianceId).queryTop(startId, count);
    }

    public List<TopicInfo> queryTop(UserInfo requestUser, long startId, int count) {
        return this.getWorldTopicLogger().queryTop(requestUser, startId, count);
    }

    public void processLogin(UserInfo user) {
        pushTopicLogin(user, 0L, true);
        pushAllianceChats(user, 0L, true);
        pushCrossKingdomWarChats(user, 0L, true);
    }

    public void pushTopicLogin(UserInfo user, long startId, boolean processLogin) {
        List<TopicInfo> topicMsgs = queryTop(user, startId, GlobalConf.instance.getLoginChatMsgNum());
        for (TopicInfo topic : topicMsgs) {
            pushTopic(user.getId(), topic, processLogin);
        }
    }

    public void pushTopic(UserInfo user, long startId, boolean processLogin) {
        List<TopicInfo> topicMsgs = queryTop(user, startId, GlobalConf.instance.getRefreshChatMsgNum());
        for (TopicInfo topic : topicMsgs) {
            pushTopic(user.getId(), topic, processLogin);
        }
    }

    public void pushTopic(final long userId, final TopicInfo topic, final boolean processLogin) {
        if (!WorldUserManager.getInstance().isLocalUser(userId)) {
            return;
        }
        if (!WorldUserManager.getInstance().isLocalUser(topic.getUserId()))
            return;
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user != null) {
            if (processLogin || user.isOnline()) {
                WorldUser talker = WorldUserManager.getInstance().getUserRead(topic.getUserId());
                if (talker == null)
                    return;
                if (topic.getEquipGid() != 0 || topic.getDrawId() != 0 || topic.getBattleReport() != 0 || topic.getAlliBattleReport() != 0 || topic.getHeroGid() != 0
                        || topic.getCityWarPoint() != -1 || topic.getPresidentPackageId() != 0 || !StringUtil.isNullOrTrimEmpty(topic.getTitan()) || !StringUtil.isNullOrTrimEmpty(topic.getShareHeroStr())
                        || !StringUtil.isNullOrTrimEmpty(topic.getV1())
                        || !StringUtil.isNullOrTrimEmpty(topic.getPartPower())
                        || !StringUtil.isNullOrTrimEmpty(topic.getTeam()) || topic.getEmojiGid() != 0
                        || !StringUtil.isNullOrTrimEmpty(topic.getBigHit())
                        || !StringUtil.isNullOrTrimEmpty(topic.getDecorateDock())
                        || !StringUtil.isNullOrTrimEmpty(topic.getDecorateBuilding())
                        || !StringUtil.isNullOrTrimEmpty(topic.getFighter())
                        || !StringUtil.isNullOrTrimEmpty(topic.getGiveFlower())
                        || topic.getType() == ViewChatType.UnrivaledMonthly.id()
                        || topic.getType() == ViewChatType.SurvivalWarReplay.id()
                ) {
                    sendTopicMsg(userId, topic);
                } else {
                    TopicContentText content = TextService.instance.getText(TopicContentText.class, topic.getTextId());
                    if (content == null)
                        return;
                    boolean needTranslate = TextService.instance.needTranslate(user, content);
                    if (needTranslate) {
                        GameLanguage toLan = user.getLanguage();
                        TranslateEvent event = new TranslateEvent(content, toLan);
                        event.addCallback(new Runnable() {
                            @Override
                            public void run() {
                                sendTopicMsg(userId, topic);
                            }
                        });
                        TranslateManager.instance.submit(event);
                    }
                    sendTopicMsg(userId, topic);
                }
            }
        }
    }

    public void pushUpdateTopicSimple(TopicInfo topic) {
        List<Long> members = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : members) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            if (user != null && user.isOnline()) {
                ViewTopicSimple vt = new ViewTopicSimple();
                vt.id = topic.getId();
                vt.isLiked = topic.getLikes().contains(userId);
                vt.likeNum = topic.getLikes().size();
                vt.commentNum = topic.getCommentNum();
                vt.lastCommentTime = topic.getLastCommentTime();
                vt.follow = TopicFollowerManager.instance.isFollow(topic.getId(), userId);
                vt.followNum = TopicFollowerManager.instance.getFollowNum(topic.getId());
                CommonResponse.addUpdateView(userId, vt);
            }
        }
    }

    public void pushUpdateTopicMessageToWorld(ViewTopic vt) {
        List<Long> members = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : members) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            if (user != null && user.isOnline()) {
                CommonResponse.addUpdateView(userId, vt);
            }
        }
    }

    private void sendTopicMsg(long userId, TopicInfo topic) {
        ViewTopic vt = ViewService.instance.createViewTopic(topic.getId(), userId);
        if (vt != null)
            CommonResponse.addCreateView(userId, vt);
    }

    public void pushCreateTopicMessageToWorldCN(TopicInfo topic) {
        List<Long> members = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        UserInfo sender = AccountService.instance.getUserInfo(topic.getUserId());
        Set<Long> forceCNUsers = new HashSet<Long>(Mails.findForceCNUsers(sender, members));
        for (long userId : forceCNUsers) {
            pushTopic(userId, topic, false);
        }
    }

    public void pushCreateTopicMessageToWorld(TopicInfo topic) {
        List<Long> members = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        UserInfo sender = AccountService.instance.getUserInfo(topic.getUserId());
        Set<Long> forceCNUsers = new HashSet<Long>(Mails.findForceCNUsers(sender, members));
        long topicTextId = topic.getTextId();
        for (long userId : members) {
            if (forceCNUsers.contains(userId)) {
                if (SystemConfigService.instance.isForceForbiddenCN()) {
                    continue;
                }
                if (topicTextId != TransBasic.NO_TEXT && SystemConfigService.instance.isForceTranslateCN()) {
                    continue;
                }
            }
            pushTopic(userId, topic, false);
        }
    }

    public void pushDeleteTopicMessageToWorld(long topicId, List<Long> commentIds) {
        List<Long> members = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : members) {
            CommonResponse.addDeleteView(userId, ViewTopic.class, topicId);

            for (long commentId : commentIds) {
                CommonResponse.addDeleteView(userId, ViewTopicComment.class, commentId);
            }
        }
    }

    public void pushAllianceChats(UserInfo user, long startId, boolean processLogin) {
        if (!user.hasAlliance())
            return;
        List<AllianceChat> allianceMsgs = queryTop(startId, user.getAllianceId(), GlobalConf.instance.getRefreshChatMsgNum());
        for (final AllianceChat chat : allianceMsgs) {
            pushAllianceChat(user.getId(), chat, processLogin);
        }
        if (processLogin && allianceMsgs.size() > 0) {
            AllianceRedPackageService.instance.findAndSendNewNotice(user.getAllianceId(), user.getId(), -1);
            AllianceMarchSpeedPackageService.instance.findAndSendNewNotice(user.getAllianceId(), user.getId(), -1);
        }
    }

    private void pushCrossKingdomWarChats(UserInfo user, long startId, boolean processLogin) {
        if (CrossKingdomWarChatManager.instance.isCrossKingdomWarChatOpen(user.getAllianceId())) {
            List<AllianceChat> allianceMsgs = queryTop(startId, AllianceChat.CrossKingdomWarAllianceId, GlobalConf.instance.getRefreshChatMsgNum());
            for (final AllianceChat chat : allianceMsgs) {
                pushAllianceChat(user.getId(), chat, processLogin);
            }
        }
    }

    private void pushAllianceChat(long userId, final AllianceChat chat, boolean processLogin) {
        if (!WorldUserManager.getInstance().isLocalUser(userId)) {
            return;
        }
        final WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user != null) {
            if (processLogin || user.isOnline()) {
                if (chat.getType() == ViewChatType.CrossKingdomWarMessage || chat.getType() == ViewChatType.CrossKingdomWarMessageShare) {
                    sendAllianceChatMsg(user.getId(), chat);
                } else if (chat.getType() == ViewChatType.AlliBattle || chat.getType() == ViewChatType.AlliBattleSpy
                        || chat.getType() == ViewChatType.AlliBattleCommand) {
                    AlliBattleService.instance.tryPushAlliBattleChat(userId, chat);
                } else if (chat.getType() == ViewChatType.Message) {
                    AllianceChatText text = TextService.instance.getText(AllianceChatText.class, chat.getTextId());
                    if (text != null) {
                        if (!WorldUserManager.getInstance().isLocalUser(chat.getUserId())) {
                            return;
                        }
                        WorldUser talker = WorldUserManager.getInstance().getUserRead(chat.getUserId());
                        if (talker != null) {
                            boolean needTranslate = TextService.instance.needTranslate(user, text);
                            LoggerService.debug("user {} text {} needTranslate {}", user.getId(), text.getId(), needTranslate);
                            if (needTranslate) {
                                TranslateEvent event = new TranslateEvent(text, user.getLanguage());
                                event.addCallback(new Runnable() {
                                    @Override
                                    public void run() {
                                        sendAllianceChatMsg(user.getId(), chat);
                                    }
                                });
                                TranslateManager.instance.submit(event);
                            }
                            sendAllianceChatMsg(user.getId(), chat);
                        }
                    }
                } else {
                    sendAllianceChatMsg(user.getId(), chat);
                }
            }
        }
    }

    public void pushAllianceChatToAlliance(AllianceChat chat, boolean needForceForbidden) {
        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(chat.getAllianceId());
        UserInfo sendUser = AccountService.instance.getUserInfo(chat.getUserId());
        for (Long userId : members) {
            if (needForceForbidden && SystemConfigService.instance.isForceForbiddenCN() && sendUser.getLanguage() != GameLanguage.zh_CN) {
                LoggerService.debug("pushAllianceChatToAlliance forceForbidden! user={}, lan={}, chatId={}", sendUser.getId(), sendUser.getLanguage(),
                        chat.getId());
            } else {
                pushAllianceChat(userId, chat, false);
            }
        }
    }

    public void pushAllianceChatToAlliance(AllianceChat chat) {
        pushAllianceChatToAlliance(chat, false);
    }

    public void sendAllianceChatMsg(long userId, AllianceChat chat) {
        ViewChat view = ViewService.instance.createViewChat(userId, chat);
        if (view != null) {
            CommonResponse.addCreateView(userId, view);
        }
    }

    public List<ViewTopic> getTopicsByUserId(long userId, long receiverId) {
        List<ViewTopic> vts = Lists.newArrayList();

        List<TopicInfo> topics = ChatService.instance.findByOwnerId(TopicInfo.class, userId);
        Collections.sort(topics, new Comparator<TopicInfo>() {
            @Override
            public int compare(TopicInfo t1, TopicInfo t2) {
                if (t1.getId() == t2.getId())
                    return 0;
                return t2.getId() > t1.getId() ? 1 : -1;
            }
        });

        for (TopicInfo topic : topics) {
            ViewTopic viewTopic = ViewService.instance.createViewTopic(topic.getId(), receiverId);
            if (viewTopic != null)
                vts.add(viewTopic);
        }
        return vts;
    }
    
    public AllianceChat shareCrossRally(UserInfo user, long troopId, int x, int y, String name) {
        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        int serverId = user.getFromServerId();
        boolean isCross = false;
        
        if (wu.getExpeditionWarId() > 0) {
            ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
            if (war != null) {
                serverId = war.getBattleServerId();
                isCross = true;
            }
            LoggerService.debug("shareCrossRally user {} troopId {} expeditionWarId {} battleServerId {}", user.getId(), troopId, wu.getExpeditionWarId(), serverId);
        }
        else if (wu.getLegendWar() > 0) {
            LegendWar war = LegendWarService.instance.getCurrentWar();
            if (war != null) {
                serverId = war.getBattleServerId();
                isCross = true;
            }
            LoggerService.debug("shareCrossRally user {} troopId {} legendWarId {} battleServerId {}", user.getId(), troopId, wu.getLegendWar(), serverId);
        }
        else if (wu.isJumpedCrossWar() && SpaceWarService.instance.isWarInFightTime()) {
            serverId = wu.getJumpedServerId();
            isCross = true;
            LoggerService.debug("shareCrossRally user {} troopId {} spaceWarJumpedServerId {}", user.getId(), troopId, serverId);
        }
        else if (wu.isJumpedCrossWar() && SuperCarnivalService.instance.isWarInFightTime()) {
            serverId = wu.getJumpedServerId();
            isCross = true;
            LoggerService.debug("shareCrossRally user {} troopId {} SuperCarnivalJumpedServerId {}", user.getId(), troopId, serverId);
        }
        else if (wu.isJumpedCrossWar()) {
            CrossKingdomWar currentWar = CrossKingdomWarService.instance.getCurrentWar();
            if (currentWar != null && currentWar.getStatus() != KingdomWarStatus.waitingNext) {
                serverId = -1;
                isCross = true;
            }
            LoggerService.debug("shareCrossRally user {} troopId {} crossKingdomWarServerId {}", user.getId(), troopId, serverId);
        }
        
        AllianceChat chatMsg = ChatService.instance.addAlliancePvpRallyShare(user, troopId, serverId, x, y, name, isCross);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        return chatMsg;
    }
    
    public AllianceChat addAllianceMessageEmoji(UserInfo user, int emoji) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.Emoji);
        chatMsg.setEmojiGid(emoji);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public AllianceChat addAllianceMessage(UserInfo user, String message, Long atUserId) {
        long textId = TextService.instance.createAllianceChatText(user.getLanguage(), message).getId();
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setTextId(textId);
        chatMsg.setType(ViewChatType.Message);
        if (atUserId != null && atUserId != UserInfo.ADMIN_USER && atUserId != UserInfo.NO_USER) {
            chatMsg.setAtUserId(atUserId);
        }
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addAlliBattleMessage(UserInfo user, String message, Long atUserId, Integer gif) {
        long textId = TextService.instance.createAllianceChatText(user.getLanguage(), message).getId();
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.AlliBattle);
        if (atUserId != null && atUserId != UserInfo.ADMIN_USER && atUserId != UserInfo.NO_USER) {
            chatMsg.setAtUserId(atUserId);
        }
        chatMsg.setTextId(textId);
        if (gif != null) {
            chatMsg.setGif(gif);
        }
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public AllianceChat addAlliBattleCommandMessage(UserInfo user, String message, Integer commandType) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.AlliBattleCommand);
        chatMsg.setAlliBattleCommandStr1(message);
        chatMsg.setAlliBattleCommandType(commandType);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    
    public AllianceChat addSurvivalWarMessage(UserInfo user, String message, Long atUserId, Integer gif) {
        long textId = TextService.instance.createAllianceChatText(user.getLanguage(), message).getId();
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.SurvivalWar);
        if (atUserId != null && atUserId != UserInfo.ADMIN_USER && atUserId != UserInfo.NO_USER) {
            chatMsg.setAtUserId(atUserId);
        }
        chatMsg.setTextId(textId);
        if (gif != null) {
            chatMsg.setGif(gif);
        }
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public AllianceChat addSurvivalWarCommandMessage(UserInfo user, String message, Integer commandType) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.SurvivalWarCommand);
        chatMsg.setAlliBattleCommandStr1(message);
        chatMsg.setAlliBattleCommandType(commandType);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addAllianceBattleSpyMessage(UserInfo user, long spyId) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setTextId(spyId);
        chatMsg.setType(ViewChatType.AlliBattleSpy);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addAllianceJoinMessage(UserInfo user, long allianceId) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(allianceId);
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.JoinAlliance);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addAllianceSkillMessage(long allianceId, long allianceLeader, int skillGid, int skillLevel, int targetGid, Long kickUserId) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setAllianceId(allianceId);
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.AlliSkill);
        chatMsg.setUserId(UserInfo.ADMIN_USER);
        chatMsg.setAlliSkillChief(allianceLeader);
        chatMsg.setAlliSkillGid(skillGid);
        chatMsg.setAlliSkillLevel(skillLevel);
        chatMsg.setTargetGid(targetGid);
        chatMsg.setAlliSkillKickUser(getDname(kickUserId));
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public String getDname(Long kickUserId) {
        String dname = "";
        if (kickUserId != null) {
            UserInfo kickUser = AccountService.instance.getUserInfo(kickUserId);
            if (kickUser.hasAlliance()) {
                AllianceInfo alliance = AllianceService.instance.getAllianceInfo(kickUser.getAllianceId());
                dname = "(" + alliance.getShortName() + ")" + kickUser.getName();
            } else {
                dname = kickUser.getName();
            }
        }
        return dname;
    }

    public AllianceChat addAllianceRuinsShare(UserInfo user, int x, int y) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.Ruins);
        chatMsg.setShareX(x);
        chatMsg.setShareY(y);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addAllianceSummonMonster(UserInfo user, SummonMonsterNodeInfo monster) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.SummonMonster);
        chatMsg.setSummonMonsterGid(monster.getGid());
        chatMsg.setSummonMonsterLevel(monster.getLevel());
        chatMsg.setSummonMonsterNode(monster.getNodeId());
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addAllianceSummonTreasure(UserInfo user, TreasureNodeInfo monster) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.SummonMonster);
        chatMsg.setSummonMonsterGid(monster.getGid());
        chatMsg.setSummonMonsterLevel(monster.getLevel());
        chatMsg.setSummonMonsterNode(monster.getNodeId());
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    private void addAllianceChat(AllianceChat chat) {
        ChatLogger logger = this.getAllianceLogger(chat.getAllianceId());
        ChatService.instance.create(chat);
        if (chat.getType() == ViewChatType.AlliBattle || chat.getType() == ViewChatType.AlliBattleSpy)
            return;
        logger.addMessage(chat.getId());
    }

    public AllianceChat addAllianceLog(AllianceLogItem logItem) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setAllianceId(logItem.getAllianceId());
        chatMsg.setType(ViewChatType.Log);
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setTextId(logItem.getId());
        chatMsg.setUserId(UserInfo.ADMIN_USER);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public TopicInfo addTopicEmoji(UserInfo user, int gid, boolean onlySender) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setEmojiGid(gid);
        ChatService.instance.create(topic);
        if (!onlySender) {
            this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        }
        return topic;
    }
    
    public TopicInfo addTopic(UserInfo user, String content, boolean onlySender, Boolean useTicker) {
        TopicContentText topicContent = TextService.instance.createTopicContentText(user.getLanguage(), content);
        if (useTicker != null && useTicker) {
            ItemService.instance.costItem(user, GlobalType.itemTextTicker.id(), 0);
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.TickerItem.id();
            if (user.hasAlliance()) {
                AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
                if (alliance != null) {
                    ticker.value1 = "(" + alliance.getShortName() + ")" + user.getName();
                }
            } else {
                ticker.value1 = user.getName();
            }
            ticker.value2 = BadWordManager.instance.removeInvalidWords(user.getId(), topicContent.getText(user.getLanguage()));
            List<Long> users = WorldUserManager.getInstance().getAllOnlineUserIdList();
            for (long uid : users) {
                CommonResponse.addUpdateView(uid, ticker);
            }
        }
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setTextId(topicContent.getId());
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(onlySender);
        if (useTicker != null && useTicker) {
            topic.setTicker(true);
        }
        ChatService.instance.create(topic);
        if (!onlySender) {
            this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        }
        return topic;
    }

    public TopicInfo addTopicBattleReportShare(UserInfo user, AllianceShare shareMail) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setTextId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setBattleReport(shareMail.getId());

        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }

    public TopicInfo addTopicAlliBattleReportShare(UserInfo user, long alliBattleReport, ViewAlliBattleShareReportSimple extData) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setTextId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setAlliBattleReport(alliBattleReport);
        topic.setAlliBattleReportSimple(extData);

        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }

    public TopicCommentText addTopicCommentEmoji(UserInfo user, TopicInfo topic, int gid) {
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        if (cityLevel > GlobalConf.instance.getChatOnTop()) {
            topic.setLastCommentTime(Time.nowInt());
        }
        TopicCommentText commentText = TextService.instance.createTopicCommentText(user, topic.getId(), gid);
        topic.getComments().add(commentText.getId());
        ChatService.instance.update(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return commentText;
        
    }
    
    public TopicCommentText addTopicComment(UserInfo user, TopicInfo topic, String comment, Long atUserId) {
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        if (cityLevel > GlobalConf.instance.getChatOnTop()) {
            topic.setLastCommentTime(Time.nowInt());
        }
        TopicCommentText commentText = TextService.instance.createTopicCommentText(user, comment, atUserId, topic.getId(), null);
        topic.getComments().add(commentText.getId());
        ChatService.instance.update(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return commentText;
    }

    public AllianceChat addAllianceShare(UserInfo user, AllianceShare shareMail) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setTextId(shareMail.getId());
        chatMsg.setType(ViewChatType.Share);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addAllianceRedPackage(UserInfo user, AllianceRedPackage redPackage) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setTextId(redPackage.getId());
        chatMsg.setType(ViewChatType.AllianceRedPacakage);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addAllianceGetRedPackage(UserInfo user, AllianceRedPackage redPackage) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setTextId(redPackage.getId());
        chatMsg.setType(ViewChatType.AllianceGetRedPacakage);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public AllianceChat addAllianceMarchSpeedPackage(UserInfo user, AllianceMarchSpeedPackage marchSpeedPackage, ViewChatType chatType) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setTextId(marchSpeedPackage.getId());
        chatMsg.setType(chatType);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addAllianceGetMarchSpeedPackage(UserInfo user, AllianceMarchSpeedPackage marchSpeedPackage,  ViewChatType chatType) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setTextId(marchSpeedPackage.getId());
        chatMsg.setType(chatType);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    

    public AllianceChat addAllianceShareAlliBattleReport(UserInfo user, long alliBattleReport, ViewAlliBattleShareReportSimple extData) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setTextId(alliBattleReport);
        chatMsg.setType(ViewChatType.ShareAlliBattle);
        chatMsg.setAlliBattleReportSimple(extData);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public TopicFollow findTopicFollowById(long id) {
        return this.storageManager.get(TopicFollow.class, id);
    }

    public List<TopicFollow> findTopicFollowByUserId(long userId) {
        List<TopicFollow> follows = Lists.newArrayList();
        List<TopicFollow> dbs = this.storageManager.query(TopicFollow.class, userId);
        for (TopicFollow tf : dbs) {
            if (tf.getUserId() == userId)
                follows.add(tf);
        }
        return follows;
    }

    @SuppressWarnings("unchecked")
    public List<Long> findTopicFollowByTopicId(long topicId) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        return dbTool.getJdbcTemplate().queryForList("select id from " + TopicFollow.EntryTableName + " where topic_id=" + topicId, Long.class);
    }

    public boolean isFollow(long userId, long topicId) {
        return this.storageManager.getDbTool().getJdbcTemplate()
                .queryForInt("select count(1) from " + TopicFollow.EntryTableName + " where user_id=" + userId + " and topic_id=" + topicId) > 0;
    }

    public void deleteTopicFollow(TopicFollow topicFollow) {
        this.storageManager.delete(topicFollow);
        TopicFollowerManager.instance.unfollow(topicFollow.getTopicId(), topicFollow.getUserId());
    }

    public void createTopicFollow(TopicFollow topicFollow) {
        this.storageManager.create(topicFollow);
        TopicFollowerManager.instance.follow(topicFollow.getTopicId(), topicFollow.getUserId());
    }

    public void checkChatFrequency(long userId) {
        int time = this.lastChatTimeMap.containsKey(userId) ? this.lastChatTimeMap.get(userId) : 0;
        Assertion.isTrue(Time.nowInt() - time >= GlobalConf.instance.getChatFrequency(), RPCErrorType.ErrorChatFrequency, "user %d chat too much", userId);
    }

    public void recordChatFrequency(long userId) {
        this.lastChatTimeMap.put(userId, Time.nowInt());
    }

    public void isValidToPush(UserInfo user, RPCErrorType err) {
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= GlobalConf.instance.getMinChatLevel(), err, "user %d city level %d is less than", user.getId(), cityLevel, GlobalConf.instance.getMinChatLevel());
    }

    public void isValidToPushActivity(UserInfo user, RPCErrorType err) {
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= GlobalConf.instance.getMinActivityChatLevel(), err, "user %d city level %d is less than", user.getId(), cityLevel, GlobalConf.instance.getMinActivityChatLevel());
    }

    public void isNewValidToPushByWorld(UserInfo user, RPCErrorType err) {
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        int serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime();
        int serverOpenDays = Time.getServerOpenDaysToNow(serverOpenTime*Time.Second);
        Integer targetLevel = GlobalConf.instance.getWorldChatCityLevelMap().get(serverOpenDays);
        if(targetLevel != null){
            Assertion.isTrue(cityLevel >= targetLevel, err, "user %d city level %d is less than", user.getId(), cityLevel, targetLevel);
        }
    }
    
    public void isNewValidToPushByMail(UserInfo user, RPCErrorType err) {
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        int serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime();
        int serverOpenDays = Time.getServerOpenDaysToNow(serverOpenTime*Time.Second);
        Integer targetLevel = GlobalConf.instance.getMailChatCityLevelMap().get(serverOpenDays);
        if(targetLevel != null){
            Assertion.isTrue(cityLevel >= targetLevel, err, "user %d city level %d is less than", user.getId(), cityLevel, targetLevel);
        }
    }
    
    public void deleteTopic(long userId, long topicId) {
        TopicInfo topic = ChatService.instance.findById(TopicInfo.class, topicId);
        if (topic != null) {

            if (userId != UserInfo.ADMIN_USER) {
                Assertion.isTrue(userId == topic.getUserId(), RPCErrorType.ErrorDataError, "user %d can't delete other user %d 's topic %d", userId, topic.getUserId(), topicId);
            }

            TextService.instance.delete(TopicContentText.class, topic.getTextId());

            for (long commentId : topic.getComments()) {
                TextService.instance.delete(TopicCommentText.class, commentId);
            }

            ChatService.instance.delete(topic);
            ChatService.instance.pushDeleteTopicMessageToWorld(topicId, Lists.newArrayList(topic.getComments()));

            TopicHot10Manager.instance.remove(topicId);

            TopicFollowerManager.instance.removeTopic(topicId);

            List<Long> followIds = ChatService.instance.findTopicFollowByTopicId(topicId);
            for (long followId : followIds) {
                TopicFollow topicFollow = ChatService.instance.findTopicFollowById(followId);
                if (topicFollow != null)
                    ChatService.instance.deleteTopicFollow(topicFollow);
            }

            TopicHot10Manager.instance.remove(topicId);
        }
    }

    public int getFestvialId(TransBasic content) {
        if (content != null && Time.nowLong() - content.getSendTime() * Time.Second <= 5 * Time.Minute) {
            synchronized (content.getTexts()) {
                for (String str : content.getTexts().values()) {
                    if (StringUtil.isNullOrTrimEmpty(str))
                        continue;
                    for (ChatKeywordConf conf : ConfigManager.getInstance().getChatKeywordConfMap().values()) {
                        for (String keyword : conf.getTexts()) {
                            if (str.toLowerCase().contains(keyword.trim().toLowerCase()))
                                return conf.getFestivalId();
                        }
                    }
                }
            }
        }
        return 0;
    }

    public AllianceChat addCrossKingdomWarMessage(UserInfo user, String message, Long atUserId) {
        long textId = TextService.instance.createAllianceChatText(user.getLanguage(), message).getId();
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(AllianceChat.CrossKingdomWarAllianceId);
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setTextId(textId);
        chatMsg.setType(ViewChatType.CrossKingdomWarMessage);
        if (atUserId != null && atUserId != UserInfo.ADMIN_USER && atUserId != UserInfo.NO_USER) {
            chatMsg.setAtUserId(atUserId);
        }
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addCrossKingdomWarMessageShare(UserInfo user, AllianceShare shareMail) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(AllianceChat.CrossKingdomWarAllianceId);
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setTextId(shareMail.getId());
        chatMsg.setType(ViewChatType.CrossKingdomWarMessageShare);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public void pushCrossKingdomWarMessage(AllianceChat chatMsg) {
        List<Long> users = CrossKingdomWarChatManager.instance.getAllJoinedUser();
        for (Long userId : users) {
            pushAllianceChat(userId, chatMsg, false);
        }
    }

    public void checkCommentFrequency(long userId) {
        int time = this.lastCommentTimeMap.containsKey(userId) ? this.lastCommentTimeMap.get(userId) : 0;
        Assertion.isTrue(Time.nowInt() - time >= GlobalConf.instance.getCommentFrequency(), RPCErrorType.ErrorChatFrequency, "user %d comment too much", userId);
    }

    public void recordCommentFrequency(long userId) {
        this.lastCommentTimeMap.put(userId, Time.nowInt());
    }

    public void deleteTopicByUserId(long userId) {
        List<TopicInfo> topics = ChatService.instance.findByOwnerId(TopicInfo.class, userId);
        for (TopicInfo info : topics) {
            this.deleteTopic(userId, info.getId());
        }
        storageManager.getDbTool().getJdbcTemplate().execute("delete from " + TopicFollow.EntryTableName + " where user_id=" + userId);

    }

    public int getTodayCreateTopicNum(long userId) {
        long now = Time.nowLong();
        int dayOfStart = (int) (Time.startOfDay(now) / Time.Second);
        int dayOfEnd = (int) (Time.startOfDay(now + Time.Day) / Time.Second);
        return this.storageManager.getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + TopicInfo.EntryTableName + " where user_id=" + userId + " and send_time>=" + dayOfStart
                + " and send_time<=" + dayOfEnd);
    }

    public AllianceChat addSharePosMesage(UserInfo user, int x, int y, int gid, int serverId, String sharePos) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.SharePosition);
        chatMsg.setSharePos(sharePos);
        chatMsg.setShareX(x);
        chatMsg.setShareY(y);
        chatMsg.setShareGid(gid);
        chatMsg.setShareServerId(serverId);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public AllianceChat addShareCrossMineMessage(UserInfo user, long nodeId, int level, String desc, int miningCount) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.ShareCrossMine);
        chatMsg.setShareCrossMineInfo(nodeId, level, desc, miningCount);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public AllianceChat addShareValleyNodePosMessage(UserInfo user, int nodeId, int serverId, String allianceShortName, int spy,long warId, long alliId) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.ShareValleyNodePos);
        chatMsg.setShareValleyWarNodePos(nodeId, serverId, allianceShortName,spy,warId, alliId);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public AllianceChat addShareSurvivalNodePosMessage(UserInfo user, int nodeId, int serverId, String allianceShortName, int spy,long warId) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.ShareSurvivalNodePos);
        chatMsg.setShareSurvivalWarNodePos(nodeId, serverId, allianceShortName,spy,warId);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public void checkAlliChatFrequency(long userId, int gid, int level) {
        String key = "alli_shop_" + userId + "_" + gid + "_" + level;
        long time = this.alliShopTimeMap.containsKey(key) ? this.alliShopTimeMap.get(key) : 0;
        Assertion.isTrue(Time.nowLong() - time >= GlobalConf.instance.getAlliShopReplenishmentTime() * Time.Second, RPCErrorType.ErrorFrequentOperation, "user %d alli chat too much", userId);
    }
    
    public AllianceChat addNeedAlliShopItem(UserInfo user, int gid, int level) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.NeedAlliShop);
        chatMsg.setEquipGid(gid);
        chatMsg.setEquipLevel(level);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public void recordAlliChatFrequency(long userId, int gid, int level) {
        String key = "alli_shop_" + userId + "_" + gid + "_" + level;
        this.alliShopTimeMap.put(key, Time.nowLong());
    }

    public TopicInfo findTopic(long id) {
        return this.storageManager.get(TopicInfo.class, id);
    }

    public TopicCommentText findComment(long id) {
        return this.storageManager.get(TopicCommentText.class, id);
    }

    public AllianceChat findAllianceChat(long id) {
        return this.storageManager.get(AllianceChat.class, id);
    }
    
    public Long getRecentRallyChat(long userId, long troopId) {
        if (!pvpRallyShareMap.containsKey(userId)) {
            return 0L;
        }
        ConcurrentHashMap<Long, Long> troopMap = pvpRallyShareMap.get(userId);
        return troopMap.getOrDefault(troopId, 0L);
    }
    
    public void addDismissEnemyRallyMessage(long allianceId, String dismissName, int dismissX, int dismissY) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setAllianceId(allianceId);
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.DismissEnemyRally);
        chatMsg.setUserId(UserInfo.ADMIN_USER);
        chatMsg.setDismissName(dismissName);
        chatMsg.setDismissX(dismissX);
        chatMsg.setDismissY(dismissY);
        addAllianceChat(chatMsg);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
    }
    
    public TopicInfo addTopicEquipShare(UserInfo user, int gid, int level, Integer excellentGid, Integer excellentValue, Integer strengthLvl) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setEquipGid(gid);
        topic.setEquipLevel(level);
        if (excellentGid != null) {
            topic.setEquipExcellentGid(excellentGid);
        }
        if (excellentValue != null) {
            topic.setEquipExcellentValue(excellentValue);
        }
        if (strengthLvl != null) {
            topic.setEquipStrengthLvl(strengthLvl);
        }
        topic.setDiamonds(Lists.newArrayList(0, 0, 0));
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }
    
    public TopicInfo addTopicEquipDetailShare(UserInfo user, EquipInfo equip) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setEquipGid(equip.getGid());
        topic.setEquipLevel(equip.getLevel());
        topic.setDiamonds(equip.getDiamonds());
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }

    public TopicInfo addTopicCityWarResult(UserInfo user, int point) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setCityWarPoint(point);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }
    
    public TopicInfo addKingdomPresidentPackage(UserInfo user, long presidentPackageId, String message) {
        TopicContentText topicContent = TextService.instance.createTopicContentText(user.getLanguage(), message);
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setTextId(topicContent.getId());
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setPresidentPackageId((int) presidentPackageId);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }
    
    public AllianceChat addAllianceEquipShare(UserInfo user, int gid, int level, Integer excellentGid, Integer excellentValue, Integer strengthLvl) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.EquipDetail);
        chatMsg.setEquipGid(gid);
        chatMsg.setEquipLevel(level);
        if (excellentGid != null) {
            chatMsg.setEquipExcellentGid(excellentGid);
        }
        if (excellentValue != null) {
            chatMsg.setEquipExcellentValue(excellentValue);
        }
        if (strengthLvl != null) {
            chatMsg.setEquipStrengthLvl(strengthLvl);
        }
        chatMsg.setDiamonds(Lists.newArrayList(0, 0, 0));
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public AllianceChat addAllianceEquipDetailShare(UserInfo user, EquipInfo equip) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.EquipDetail);
        chatMsg.setEquipGid(equip.getGid());
        chatMsg.setEquipLevel(equip.getLevel());
        chatMsg.setDiamonds(equip.getDiamonds());
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addAllianceCityWarShare(UserInfo user, int point) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.ShareCityWar);
        chatMsg.setCityWarPoint(point);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public AllianceChat addAllianceRallyArtifactBoss(UserInfo user, ArtifactBossNodeInfo boss) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.RallyArtifactBoss);
        chatMsg.setSummonMonsterGid(boss.getGid());
        chatMsg.setSummonMonsterLevel(boss.getLevel());
        chatMsg.setSummonMonsterNode(boss.getNodeId());
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addAllianceRallySummon(UserInfo user, SummonMonsterNodeInfo boss) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.RallyArtifactBoss);
        chatMsg.setSummonMonsterGid(boss.getGid());
        chatMsg.setSummonMonsterLevel(boss.getLevel());
        chatMsg.setSummonMonsterNode(boss.getNodeId());
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public AllianceChat addAlliancePvpRallyShare(UserInfo user, long troopId, int serverId, int x, int y, String name, boolean isCrossWar) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.PvpRallyShare);
        chatMsg.setShareTroopId(troopId);
        chatMsg.setShareServerId(serverId);
        chatMsg.setShareX(x);
        chatMsg.setShareY(y);
        chatMsg.setSharePos(name);
        chatMsg.setCrossWar(isCrossWar);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public void addGifLog(long userId, Integer gif) {
        if (gif != null) {
            UserGifLog log = new UserGifLog();
            log.setUserId(userId);
            log.setGif(gif);
            this.storageManager.create(log);
        }
    }
    
    
    public void logRepeatLog(long userId, String defText) {
        OperateRepeatChatLog log = new OperateRepeatChatLog();
        log.setMd5(MD5.Encoder(defText));
        log.setDefText(defText);
        log.setUserId(userId);
        log.setDateId(OperateLogService.instance.getDateId(Time.nowLong()));
        this.storageManager.create(log);
    }

    public AllianceChat addAllianceBossNext(UserInfo user, int next) {
        AllianceInfo alli = AllianceService.instance.getAllianceInfo(user.getAllianceId());

        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.AllianceBossNext);
        chatMsg.setV1("" + AllianceService.instance.getAllianceMemberRank(user.getAllianceId(), user.getId()));
        chatMsg.setV2("(" + alli.getShortName() + ")" + user.getName());
        chatMsg.setV3("" + next);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addShareAllianceTeamMessage(UserInfo user, String name, long tid, int limitColor, int limitLv, List<String> colorAndLvs, long actId) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.TeamRacingTeamShare);
        chatMsg.setShareTeamInfo(name, tid, limitColor, limitLv, colorAndLvs, actId);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addShareAllianceBighitMessage(UserInfo user, int hitMojo) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.BigHitShare);
        chatMsg.setShareBigHit(user.getId(), hitMojo);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addShareUraniumWishCardMessage(UserInfo user, int count) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.UraniumWishCard);
        chatMsg.setShareUraniumWishCard(user.getId(), count);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addShareTitanMessage(UserInfo user, String name, int gid, int type, int xp, int advanceLevel, int advanceStage, int power, List<Integer> skills) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.ShareTitan);
        chatMsg.setShareTitanInfo(name, gid, type, xp, advanceLevel, advanceStage, power, skills);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    /**
     * 分享Titan信息
     * 
     * @param user
     * @param titanShareInfo Titan信息集合
     * @return
     */
    public AllianceChat addShareTitanMessage(UserInfo user, TitanShareInfo titanShareInfo) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.ShareTitan);
        chatMsg.setShareTitanInfo(titanShareInfo);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addShareTitanSkinMessage(UserInfo user, String name, int gid, int type, int xp, int advanceLevel, int advanceStage, int power, List<Integer> skills, int skinGid, int skinLevel) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.ShareTitanSkin);
        chatMsg.setShareTitanSkinInfo(name, gid, type, xp, advanceLevel, advanceStage, power, skills, skinGid, skinLevel);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    /**
     * 分享Titan信息
     * 
     * @param user
     * @param titanShareInfo Titan信息集合
     * @return
     */
    public AllianceChat addShareTitanSkinMessage(UserInfo user, TitanShareInfo titanShareInfo) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.ShareTitanSkin);
        chatMsg.setShareTitanSkinInfo(titanShareInfo);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addAllianceDecorateBuilding(UserInfo user, List<ViewDecorateBuilding> viewDecorateBuildings) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.DecorateBuilding);
        chatMsg.setDecorateBuilding(viewDecorateBuildings);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addAllianceDecorateDock(UserInfo user, List<ViewDecorateBuilding> viewDecorateDocks) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.DecorateDock);
        chatMsg.setDecorateBuilding(viewDecorateDocks);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public TopicInfo addTopicShareTeam(UserInfo user, long teamId, String name, int limitColor, int limitLv, List<String> colorAndLvs, long actId) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setShareTeamInfo(name, teamId, limitColor, limitLv, colorAndLvs, actId);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }

    public TopicInfo addTopicShareBigHit(UserInfo user, int hitMojo) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setShareBigHit(user, hitMojo);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }

    public TopicInfo addTopicUraniumWishCard(UserInfo user, int count) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setShareUraniumWishCard(user, count);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }

    public TopicInfo addTopicShareTitan(UserInfo user, String name, int gid, int type, int xp, int advanceLevel, int advanceStage, int power, List<Integer> skills) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setShareTitanInfo(name, gid, type, xp, advanceLevel, advanceStage, power, skills);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }

    /**
     * 分享Titan信息
     * 
     * @param user
     * @param titanShareInfo Titan信息集合
     * @return
     */
    public TopicInfo addTopicShareTitan(UserInfo user, TitanShareInfo titanShareInfo) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setShareTitanInfo(titanShareInfo);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }
    
    public TopicInfo addTopicShareTitanSkin(UserInfo user,String name,int gid,int type, int xp,int advanceLevel,int advanceStage,int power,List<Integer> skills, int skinGid, int skinLevel) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setShareTitanSkinInfo(name, gid, type, xp, advanceLevel, advanceStage, power, skills, skinGid, skinLevel);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }
    
    /**
     * 分享Titan信息
     * 
     * @param user
     * @param titanShareInfo Titan信息集合
     * @return
     */
    public TopicInfo addTopicShareTitanSkin(UserInfo user, TitanShareInfo titanShareInfo) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setShareTitanSkinInfo(titanShareInfo);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }

    public TopicInfo addTopicDecorateBuilding(UserInfo user, List<ViewDecorateBuilding> viewDecorateBuildings) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setDecorateBuilding(viewDecorateBuildings);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }

    public TopicInfo addTopicDecorateDock(UserInfo user, List<ViewDecorateBuilding> viewDecorateDocks) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setDecorateDock(viewDecorateDocks);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }
    
    public AllianceChat shareHeroToAlliance(UserInfo user, ViewShareHero shareHero) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.ShareHero);
        chatMsg.setShareHero(shareHero);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public TopicInfo shareHeroToWorld(UserInfo user, ViewShareHero shareHero) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setShareHero(shareHero);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }
    
    public AllianceChat sharePowerAssessToAlliance(UserInfo user, ViewSharePowerAssess view) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.powerAssessShare);
        chatMsg.setPowerAssessShare(view);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public TopicInfo sharePowerAssessToWorld(UserInfo user, ViewSharePowerAssess view) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setPowerAssessShare(view);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }
    
    public AllianceChat addValleyWarMesage(UserInfo user, int nodeId, int serverId, String sharePos) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.valleyWar);
        chatMsg.setSharePos(sharePos);
        chatMsg.setShareX(0);
        chatMsg.setShareY(0);
        chatMsg.setShareGid(nodeId);
        chatMsg.setShareServerId(serverId);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public AllianceChat addSystemValleyWarMessage(long allianceId, String desc) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(0);
        chatMsg.setAllianceId(allianceId);
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.valleyWar);
        chatMsg.setSharePos(desc);
        chatMsg.setShareX(0);
        chatMsg.setShareY(0);
        chatMsg.setShareGid(1);
        chatMsg.setShareServerId(ConstantConfig.server_id);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addTkWarMesage(UserInfo user, int nodeId, int serverId, String sharePos) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.TkWar);
        chatMsg.setSharePos(sharePos);
        chatMsg.setShareX(0);
        chatMsg.setShareY(0);
        chatMsg.setShareGid(nodeId);
        chatMsg.setShareServerId(serverId);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addShareTkNodePosMessage(UserInfo user, int nodeId, int serverId, String allianceShortName, int spy,long warId, long shareAlliId) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.TkShareNodePos);
        chatMsg.setShareTkWarNodePos(nodeId, serverId, allianceShortName,spy,warId, shareAlliId);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addSystemTkWarMessage(long allianceId, String desc) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(0);
        chatMsg.setAllianceId(allianceId);
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.TkWar);
        chatMsg.setSharePos(desc);
        chatMsg.setShareX(0);
        chatMsg.setShareY(0);
        chatMsg.setShareGid(1);
        chatMsg.setShareServerId(ConstantConfig.server_id);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public TopicInfo addTopicShareFighter(UserInfo user, FighterShareInfo fighterShareInfo) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setShareFighterInfo(fighterShareInfo);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }

    public AllianceChat addShareFighterMessage(UserInfo user, FighterShareInfo fighterShareInfo) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.Fighter);
        chatMsg.setShareFighter(fighterShareInfo);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public TopicInfo addTopicShareGiveFlower(UserInfo user, ViewShareGiveFlower view) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setShareGiveFlower(view);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }

    public AllianceChat addShareGiveFlowerMessage(UserInfo user, ViewShareGiveFlower view) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.GiveFlower);
        chatMsg.setShareGiveFlower(view);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public TopicInfo addTopicSurvivalWar(UserInfo user, long survivalWarId, String survivalAlli, long survivalSeason, long survivalLoop, int survivalRank) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setType(ViewChatType.SurvivalWarReplay.id());
        TopicSurvivalShare share = new TopicSurvivalShare();
        share.setSurvivalWarId(survivalWarId);
        share.setSurvivalAlli(survivalAlli);
        share.setSurvivalSeason(survivalSeason);
        share.setSurvivalLoop(survivalLoop);
        share.setSurvivalRank(survivalRank);
        ChatService.instance.create(share);
        topic.setSurvivalShareId(share.getId());
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }

    public AllianceChat addSurvivalWarReplay(UserInfo user, long survivalWarId, String survivalAlli, long survivalSeason, long survivalLoop, int survivalRank) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.SurvivalWarReplay);
        TopicSurvivalShare share = new TopicSurvivalShare();
        share.setSurvivalWarId(survivalWarId);
        share.setSurvivalAlli(survivalAlli);
        share.setSurvivalSeason(survivalSeason);
        share.setSurvivalLoop(survivalLoop);
        share.setSurvivalRank(survivalRank);
        ChatService.instance.create(share);
        chatMsg.setSurvivalShareId(share.getId());
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    public AllianceChat addSurvivalWarInspire(UserInfo user, String cost, String score) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.SurvivalWarInspire);
        chatMsg.setV1(cost);
        chatMsg.setV2(score);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
	public AllianceChat addSurvivalWarSpy(UserInfo user, String warId, String nodeId) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.SurvivalWarSpy);
        chatMsg.setV1(warId);
        chatMsg.setV2(nodeId);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    /**
             * 使用强化道具给自己联盟发聊天
     * @param user
     * @param warId
     * @param nodeId
     * @return
     */
    public AllianceChat addSurvivalWarUseItem1(UserInfo user, String gid, String nodeId,String score) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.SurvivalWarUseItem1);
        chatMsg.setV1(gid);
        chatMsg.setV2(nodeId);
        chatMsg.setV3(score);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    
    /**
     * 1 玩家所在联盟占领的节点被别人使用了道具推送聊天
     * @param user
     * @param warId
     * @param nodeId
     * @param gid
     * @param score
     * @return
     */
    public AllianceChat addSurvivalWarUseItem2(long allianceId, String nodeId,String score,String fromUserName, String fromAlliShortName) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(UserInfo.ADMIN_USER);
        chatMsg.setAllianceId(allianceId);
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.SurvivalWarUseItem2);
        chatMsg.setV1(String.valueOf(GlobalType.itemSurvivalNodeWeak.id()));
        chatMsg.setV2(nodeId);
        chatMsg.setV3(score);
        chatMsg.setV4(fromUserName);
        chatMsg.setV5(fromAlliShortName);
        addAllianceChat(chatMsg);
        return chatMsg;
    }
    

    public TopicInfo addTopicUnrivaledMonthly(UserInfo user, int score) {
        TopicInfo topic = new TopicInfo();
        topic.setUserId(user.getId());
        topic.setTitleId(TransBasic.NO_TEXT);
        topic.setShare(true);
        topic.setSendTime(Time.nowInt());
        topic.setLastCommentTime(Time.nowInt());
        topic.setOnlySender(false);
        topic.setType(ViewChatType.UnrivaledMonthly.id());
        topic.setUnrivaledMonthlyScore(score);
        ChatService.instance.create(topic);
        this.getWorldTopicLogger().recordTopic(topic.getId(), topic.getLastCommentTime());
        return topic;
    }

    public AllianceChat addUnrivaledMonthlyMessage(UserInfo user, int score) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(user.getId());
        chatMsg.setAllianceId(user.getAllianceId());
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.UnrivaledMonthly);
        chatMsg.setUnrivaledMonthlyScore(score);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

    public AllianceChat addExpeditionWarPrepareMessage(long allianceId, String userName, int skillGid) {
        AllianceChat chatMsg = new AllianceChat();
        chatMsg.setUserId(UserInfo.ADMIN_USER);
        chatMsg.setAllianceId(allianceId);
        chatMsg.setSendTime(Time.nowInt());
        chatMsg.setType(ViewChatType.ExpeditionWarPrepareUseSkill);
        chatMsg.setEwPrepareSkillChat(userName, skillGid);
        addAllianceChat(chatMsg);
        return chatMsg;
    }

}
