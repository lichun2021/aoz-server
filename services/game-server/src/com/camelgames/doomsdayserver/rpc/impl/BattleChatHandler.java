package com.camelgames.doomsdayserver.rpc.impl;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ShareToType;
import com.camelgames.doomsdayserver.battlechat.BattleChatIdManager;
import com.camelgames.doomsdayserver.battlechat.BattleChatService;
import com.camelgames.doomsdayserver.battlechat.BattleChatType;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatComment;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatLike;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatShare;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTip;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopic;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.giveflower.GiveFlowerDBToolManager;
import com.camelgames.doomsdayserver.giveflower.GiveFlowerService;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCCreateBattleChatComment;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCCreateBattleChatTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCDeleteBattleChatComment;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCDeleteBattleChatTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCLikeBattleChatTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCQueryBattleChatPlayback;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCQueryBattleChatPvp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCQueryBattleChatTip;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCRefreshBattleChatComment;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCRefreshBattleChatTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCShareBattleChatGiveFlower;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCShareBattleChatPvp;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailPvp;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareGiveFlower;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.FunctionForbiddenManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryGiveFlowerActivityManager;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.BlackListManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RPCAnnotation
public class BattleChatHandler {

    @RPCMethodAnnotation(noReturn = true)
    public void createBattleChatTopic(RequestContext context, RPCCreateBattleChatTopic.Request request) {
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.BATTLE_CHAT);
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, GameEnums.BanChatType.ExpeditionWar), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());
        ChatService.instance.isValidToPushActivity(user, RPCErrorType.ErrorLessThanMinActivityChatLevel);
        ChatService.instance.addGifLog(user.getId(), request.gif);
        request.warId = BattleChatService.instance.getBattleChatWarId(user.getId(), request.warType);
        Assertion.isTrue(request.warId > 0, RPCErrorType.ErrorBCWarEnd, "user %d wartype %d error", user.getId(), request.warType);
        if (request.warType == BattleChatType.GiveFlower.id()) {
            FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
            Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid fifthanniversary give flower activity conf");
            BattleChatService.instance.checkGiveFlowerChatFrequency(user.getId(), conf.getChatCD());
        }
        request.warServerIds = BattleChatService.instance.getBattleChatServerIds(user.getId(), request.warType);
        request.viewUser = ViewService.instance.createSimplestUserInfoView(user.getId());
        request.viewUser.serverId = user.getFromServerId();
        request.mojoOk = BattleChatService.instance.isUserMojoOk(user, request.warType);
        request.language = user.getLanguage().id();
        routeMsg(user, request);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void deleteBattleChatTopic(RequestContext context, RPCDeleteBattleChatTopic.Request request) {
        UserInfo user = context.getUser();
        request.warId = BattleChatService.instance.getBattleChatWarId(user.getId(), request.warType);
        Assertion.isTrue(request.warId > 0, RPCErrorType.ErrorBCWarEnd, "user %d wartype %d error", user.getId(), request.warType);
        request.viewUser = ViewService.instance.createSimplestUserInfoView(user.getId());
        request.viewUser.serverId = user.getFromServerId();
        routeMsg(user, request);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void createBattleChatComment(RequestContext context, RPCCreateBattleChatComment.Request request) {
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.BATTLE_CHAT);
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, GameEnums.BanChatType.ExpeditionWar), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());
        ChatService.instance.isValidToPushActivity(user, RPCErrorType.ErrorLessThanMinActivityChatLevel);
        ChatService.instance.addGifLog(user.getId(), request.gif);
        request.warId = BattleChatService.instance.getBattleChatWarId(user.getId(), request.warType);
        Assertion.isTrue(request.warId > 0, RPCErrorType.ErrorBCWarEnd, "user %d wartype %d error", user.getId(), request.warType);
        if (request.warType == BattleChatType.GiveFlower.id()) {
            FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
            Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid fifthanniversary give flower activity conf");
            BattleChatService.instance.checkGiveFlowerCommentFrequency(user.getId(), conf.getChatCD());
        }
        request.warServerIds = BattleChatService.instance.getBattleChatServerIds(user.getId(), request.warType);
        request.viewUser = ViewService.instance.createSimplestUserInfoView(user.getId());
        request.viewUser.serverId = user.getFromServerId();
        request.mojoOk = user.getMojoAndFreeMojo() >= GlobalConf.instance.getBattleChatComment();
        request.language = user.getLanguage().id();
        routeMsg(user, request);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void deleteBattleChatComment(RequestContext context, RPCDeleteBattleChatComment.Request request) {
        UserInfo user = context.getUser();
        request.warId = BattleChatService.instance.getBattleChatWarId(user.getId(), request.warType);
        Assertion.isTrue(request.warId > 0, RPCErrorType.ErrorBCWarEnd, "user %d wartype %d error", user.getId(), request.warType);
        request.viewUser = ViewService.instance.createSimplestUserInfoView(user.getId());
        request.viewUser.serverId = user.getFromServerId();
        routeMsg(user, request);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void likeBattleChatTopic(RequestContext context, RPCLikeBattleChatTopic.Request request) {
        UserInfo user = context.getUser();
        request.warId = BattleChatService.instance.getBattleChatWarId(user.getId(), request.warType);
        Assertion.isTrue(request.warId > 0, RPCErrorType.ErrorBCWarEnd, "user %d wartype %d error", user.getId(), request.warType);
        request.viewUser = ViewService.instance.createSimplestUserInfoView(user.getId());
        request.viewUser.serverId = user.getFromServerId();
        routeMsg(user, request);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void shareBattleChatPvp(RequestContext context, RPCShareBattleChatPvp.Request request) {
        UserInfo user = context.getUser();
        ChatService.instance.isValidToPushActivity(user, RPCErrorType.ErrorLessThanMinActivityChatLevel);
        request.warId = BattleChatService.instance.getBattleChatWarId(user.getId(), request.warType);
        Assertion.isTrue(request.warId > 0, RPCErrorType.ErrorBCWarEnd, "user %d wartype %d error", user.getId(), request.warType);
        request.mojoOk = user.getMojoAndFreeMojo() >= GlobalConf.instance.getBattleChatShare();
        request.viewUser = ViewService.instance.createSimplestUserInfoView(user.getId());
        request.viewUser.serverId = user.getFromServerId();
        request.warServerIds = BattleChatService.instance.getBattleChatServerIds(user.getId(), request.warType);
        MailBasic mailBasic = MailService.instance.findById(PvpMail.class, user.getId(), request.mailId);
        Assertion.notNull(mailBasic, RPCErrorType.ErrorBattleReportMailExpired, "mail %d has expired!", request.mailId);
        request.mailData = JSON.toJSONString(mailBasic);
        BattleReport battleReport = BattleService.instance.getBattleReport(((PvpMail) mailBasic).getPlayBackId());
        if (battleReport != null) {
            request.battleData = battleReport.getData();
        }
        routeMsg(user, request);
    }

    @RPCMethodAnnotation()
    public RPCRefreshBattleChatComment.Response refreshBattleChatComment(RequestContext context, RPCRefreshBattleChatComment.Request request) {
        UserInfo user = context.getUser();
        JdbcDBTool readDbTool = BattleChatService.instance.getReadDbTool();
        List<BattleChatComment> comments = readDbTool.queryList("select * from " + BattleChatComment.EntryTableName + " where topic_id=" + request.topicId + " and id>" + request.maxCommentTime
                + " order by id asc", BattleChatComment.class, new Object[] {});
        List<ViewTopicComment> list = Lists.newArrayList();
        for (BattleChatComment c : comments) {
            if (BlackListManager.instance.inBlackList(user.getId(), c.getUserId())) {
                continue;
            }
            ViewTopicComment view = c.createViewComment();
            BattleChatService.instance.fillTopicComment(view, user.getLanguage());
            if (!Strings.isNullOrEmpty(view.content)) {
                view.content = BadWordManager.instance.removeInvalidWords(view.content);
            }
            if (!Strings.isNullOrEmpty(view.content2)) {
                view.content2 = BadWordManager.instance.removeInvalidWords(view.content2);
            }
            list.add(view);
        }
        JdbcDBTool writeDbTool = BattleChatService.instance.getWriteDbTool();
        List<BattleChatTip> tips = writeDbTool.queryList("select * from " + BattleChatTip.EntryTableName + " where topic_id=" + request.topicId + " and user_id=" + user.getId(), BattleChatTip.class,
                new Object[] {});
        for (BattleChatTip tip : tips) {
            tip.clearTip();
            writeDbTool.update(tip);
        }
        RPCRefreshBattleChatComment.Response resp = new RPCRefreshBattleChatComment.Response();
        resp.comments = list;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCRefreshBattleChatTopic.Response refreshBattleChatTopic(RequestContext context, RPCRefreshBattleChatTopic.Request request) {
        UserInfo user = context.getUser();
        long warId = BattleChatService.instance.getBattleChatWarId(user.getId(), request.warType);
        Assertion.isTrue(warId > 0, RPCErrorType.ErrorDataError, "user %d wartype %d error", user.getId(), request.warType);
        BattleChatType warType = IdEnum.get(BattleChatType.class, request.warType);
        long battleId = BattleChatIdManager.getBattleId(warId, warType);
        Assertion.isFalse(request.minCommentTime > 0 && request.maxCommentTime > 0, RPCErrorType.ErrorDataError, "user %d wartype %d error", user.getId(), request.warType);
        String sql = "";
        if (request.idx == 1) {// 最近发表
            if (request.minCommentTime == 0 && request.maxCommentTime == 0) {
                sql = "select * from " + BattleChatTopic.EntryTableName + " where battle_id=" + battleId + " order by change_time desc limit 10";
            } else if (request.minCommentTime > 0 && request.maxCommentTime == 0) { // 拉历史数据
                long minId = request.minCommentTime * Time.Second;
                sql = "select * from " + BattleChatTopic.EntryTableName + " where battle_id=" + battleId + " and change_time<" + minId + " order by change_time desc limit 10";
            } else if (request.minCommentTime == 0 && request.maxCommentTime > 0) { // 拉最新数据
                long maxId = request.maxCommentTime * Time.Second;
                sql = "select * from " + BattleChatTopic.EntryTableName + " where battle_id=" + battleId + " and change_time>" + maxId + " order by change_time desc limit 10";
            }
        } else if (request.idx == 2) { // 我关注的
            sql = "select * from (select * from " + BattleChatTopic.EntryTableName + " where battle_id=" + battleId + " and user_id=" + user.getId() + " union select t.* from "
                    + BattleChatTopic.EntryTableName + " t , " + BattleChatComment.EntryTableName + " c where t.battle_id=" + battleId + " and t.id=c.topic_id and c.user_id=" + user.getId()
                    + ") b order by b.change_time desc limit 100";
        }

        JdbcDBTool readDbTool = BattleChatService.instance.getReadDbTool();
        List<BattleChatTopic> topics = readDbTool.queryList(sql, BattleChatTopic.class, new Object[] {});
        List<Long> likes = readDbTool.getJdbcTemplate().queryForList("select topic_id from " + BattleChatLike.EntryTableName + " where battle_id=" + battleId + " and user_id=" + user.getId(),
                Long.class);
        Set<Long> follows = Sets.newHashSet();
        follows.addAll(readDbTool.getJdbcTemplate().queryForList("select distinct topic_id from " + BattleChatComment.EntryTableName + " where battle_id=" + battleId + " and user_id=" + user.getId(),
                Long.class));
        follows.addAll(readDbTool.getJdbcTemplate().queryForList("select id from " + BattleChatTopic.EntryTableName + " where battle_id=" + battleId + " and user_id=" + user.getId(), Long.class));

        List<Long> unreads = Lists.newArrayList();
        List<Map> unreadRows = readDbTool.getList("select topic_id, change_num from " + BattleChatTip.EntryTableName + " where battle_id=" + battleId + " and user_id=" + user.getId()
                + " and change_num>0", new Object[] {});
        Map<Long, Integer> tipMap = Maps.newHashMap();
        for (Map row : unreadRows) {
            long unreadTopic = ((Number) row.get("topic_id")).longValue();
            int unreadCount = ((Number) row.get("change_num")).intValue();
            unreads.add(unreadTopic);
            unreads.add((long) unreadCount);
            tipMap.put(unreadTopic, unreadCount);
        }

        List<ViewTopic> topicList = Lists.newArrayList();
        List<ViewChat> alliBattleList = Lists.newArrayList();
        if (warType == BattleChatType.AlliBattle) {
            for (BattleChatTopic topic : topics) {
                ViewChat view = topic.createViewChat();
                alliBattleList.add(view);
            }
        } else {
            for (BattleChatTopic topic : topics) {
                if (BlackListManager.instance.inBlackList(user.getId(), topic.getUserId())) {
                    continue;
                }
                BattleChatShare share = topic.getBattleReport() == 0 ? null : BattleChatService.instance.getBattleChatShare(topic.getBattleReport());
                ViewTopic view = topic.createViewTopic(follows.contains(topic.getId()), share, tipMap.containsKey(topic.getId()) ? tipMap.get(topic.getId()) : 0);
                if (view != null) {
                    BattleChatService.instance.fillTopicContent(view, user.getLanguage());
                    if (!Strings.isNullOrEmpty(view.content)) {
                        view.content = BadWordManager.instance.removeInvalidWords(view.content);
                    }
                    if (!Strings.isNullOrEmpty(view.content2)) {
                        view.content2 = BadWordManager.instance.removeInvalidWords(view.content2);
                    }
                    view.isLiked = likes.contains(topic.getId());
                    topicList.add(view);
                }
            }
        }
        RPCRefreshBattleChatTopic.Response resp = new RPCRefreshBattleChatTopic.Response();
        resp.list = topicList;
        resp.unreads = unreads;
        resp.alliBattleList = alliBattleList;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCQueryBattleChatPvp.Response queryBattleChatPvp(RequestContext context, RPCQueryBattleChatPvp.Request request) {
        UserInfo user = context.getUser();
        RPCQueryBattleChatPvp.Response resp = new RPCQueryBattleChatPvp.Response();
        BattleChatShare allianceShare = BattleChatService.instance.getReadDbTool().get(BattleChatShare.class, request.shareMailId);
        if (allianceShare != null) {
            MailBasic mailBasic = allianceShare.fromData();
            if (mailBasic != null) {
                ViewMail vm = mailBasic.toViewMailShare(user.getId());
                if (vm != null) {
                    resp.vm = vm;
                    if (resp.vm.extData != null && resp.vm.extData instanceof ViewMailPvp) {
                        ((ViewMailPvp) resp.vm.extData).playBackId = request.shareMailId;
                    }
                }
            }
        }
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCQueryBattleChatPlayback.Response queryBattleChatPlayback(RequestContext context, RPCQueryBattleChatPlayback.Request request) {
        Assertion.isTrue(request.id != BattleReport.NO_REPORT, RPCErrorType.ErrorQuickFightNoBattleReport, "battle report %d is quick fight", request.id);
        RPCQueryBattleChatPlayback.Response resp = new RPCQueryBattleChatPlayback.Response();

        BattleChatShare battleReport = BattleChatService.instance.getReadDbTool().get(BattleChatShare.class, request.id);
        Assertion.notNull(battleReport, RPCErrorType.ErrorBattleRecordExpired, "battle report %d expired", request.id);
        BattleData data = null;
        try {
            data = MyMessagePack.getInstance().read(battleReport.getData(), BattleData.class);
        } catch (IOException e) {
            throw RPCExceptions.error(RPCErrorType.ErrorBattleRecordExpired);
        }
        resp.battleReport = data;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCQueryBattleChatTip.Response queryBattleChatTip(RequestContext context, RPCQueryBattleChatTip.Request request) {
        UserInfo user = context.getUser();
        RPCQueryBattleChatTip.Response resp = new RPCQueryBattleChatTip.Response();
        for (int warType : request.warTypes) {
            long warId = BattleChatService.instance.getBattleChatWarId(user.getId(), warType);
            if (warId > 0) {
                long battleId = BattleChatIdManager.getBattleId(warId, IdEnum.get(BattleChatType.class, warType));
                int tipNum = BattleChatService.instance.getReadDbTool().getJdbcTemplate().queryForInt("select sum(change_num) from " + BattleChatTip.EntryTableName + " where user_id=" + user.getId()
                        + " and battle_id=" + battleId);

                resp.tipNum.add(warType);
                resp.tipNum.add(tipNum);
            }
        }
        return resp;
    }

    @RPCMethodAnnotation
    public void shareBattleChatGiveFlower(RequestContext context, RPCShareBattleChatGiveFlower.Request request) {
        UserInfo user = context.getUser();
        if (request.type == ShareToType.GiveFlower.id()) {
            ChatService.instance.isValidToPushActivity(user, RPCErrorType.ErrorLessThanMinActivityChatLevel);
        } else {
            ChatService.instance.isValidToPush(user, RPCErrorType.ErrorLessThanMinChatLevel);
        }
        request.warId = BattleChatService.instance.getBattleChatWarId(user.getId(), BattleChatType.GiveFlower.id());
        Assertion.isTrue(request.warId > 0, RPCErrorType.ErrorBCWarEnd, "user %d wartype %d error", user.getId(), BattleChatType.GiveFlower.id());
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "no valid fifthanniversary give flower activity conf");
        BattleChatService.instance.checkGiveFlowerShareFrequency(user.getId(), conf.getChatCD());
        List<ViewUserSimple> flowerRank = GiveFlowerDBToolManager.instance.queryFlowerRank(conf.getSendPoint(), conf.getPersonalRankMax());
        ViewUserSimple viewUserSimple = GiveFlowerDBToolManager.instance.createUserRank(flowerRank, user.getId(), true);
        ViewShareGiveFlower view = GiveFlowerService.instance.createViewShareGiveFlower(viewUserSimple.commnRankScore, viewUserSimple.commonRankIndex);
        if (request.type == GameEnums.ShareToType.World.id()) {
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), conf.getShareGlobal());
            TopicInfo topic = ChatService.instance.addTopicShareGiveFlower(user, view);
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        } else if (request.type == GameEnums.ShareToType.Alliance.id()) {
            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d has no alliance", user.getId());
            AllianceChat chatMsg = ChatService.instance.addShareGiveFlowerMessage(user, view);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        } else if (request.type == GameEnums.ShareToType.GiveFlower.id()) {
            request.mojoOk = user.getMojoAndFreeMojo() >= conf.getShareActivity();
            request.viewUser = ViewService.instance.createSimplestUserInfoView(user.getId());
            request.viewUser.serverId = user.getFromServerId();
            request.warServerIds = BattleChatService.instance.getBattleChatServerIds(user.getId(), BattleChatType.GiveFlower.id());
            request.viewShareGiveFlower = view;
            routeMsg(user, request);
        }
    }

    public static void routeMsg(UserInfo user, CrossRequestMessage request) {
        request.toServerId = BattleChatService.instance.findMinBattleServer();
        request.fromServerId = ConstantConfig.server_id;
        request.userId = user.getId();
        boolean active = CrossServerProxy.instance.isActive(request.toServerId);
        boolean success = CrossServerProxy.instance.sendMessage(request);
        if (!success) {
            LoggerService.debug("routeMsg error battlechat server:{},userId:{},sid:{},request:{} inactive:{}", request.toServerId, user.getId(), request.commonRequest.sid, request, active);
            WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorAllianceBattleServerMaintain));
        }
    }

}
