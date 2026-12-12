package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.BanChatType;
import com.camelgames.doomsdayserver.GameEnums.CrossKingdomWarResult;
import com.camelgames.doomsdayserver.GameEnums.KingdomWarStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.ViewChatType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.AllianceShare;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.MailCo;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.SpyActiveMail;
import com.camelgames.doomsdayserver.bean.mail.SpyPassiveMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarDataManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarDbToolManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarFightService;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomAlliance;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServer;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServerExt;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomUser;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarDeclare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarEnemyList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarHistory;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarJump;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarLogin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarMailSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarMessageShare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarOfficerUpdate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarScoreInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarUpdateView;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarXpRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCRefreshCKWarChatMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossKingdomWarHistoryDetail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossKingdomWarScore;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossKingdomWarSimpleInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossKingdomWarStatus;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossKingdomWarXpRank;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.world.MailManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@RPCAnnotation
public class CrossKingdomWarHandler {

    @RPCMethodAnnotation(auth = false)
    public void crossLogin(RequestContext context, RPCCrossKingdomWarLogin.Request request) {
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        WorldUserManager.getInstance().setOnline(user.getId(), context.getIoSession(), false);
        CityService.instance.checkCityNodeExist(user);
        TroopService.instance.processLogin(user);
        SkillService.instance.loadUserAllSkillEvent(user);
        HeroService.instance.loadUserAllHeroSkillEvent(user);
        CommonResponse.getMessage(user.getId()).all = ViewService.instance.createUserAllView(user.getId());
    }

    /**
     * 防守方 1.黑土->黑土外 2.黑土外->黑土 3.黑土->黑土
     * 
     * 2.进攻方服->防守方黑土(第一次免费) 在防守方黑土内飞(扣费)
     */
    @RPCMethodAnnotation(noReturn = true)
    public void joinWar(RequestContext context, RPCCrossKingdomWarJoin.Request request) {
        UserInfo user = context.getUser();
        SpaceWarService.instance.checkJoinSpecialWarLimit2(user);
        long nodeId = MapNode.toId(request.x, request.y);
        CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "cross kingdom war not existed, user id %d", context.getUser().getId());
        Assertion.isTrue(war.inMoveCityStage(), RPCErrorType.ErrorDataError, "cross kingdom war %d is not in war time", war.getId());
        Assertion.isTrue(war.getDefendServerId() == request.serverId, RPCErrorType.ErrorDataError,
                "user id %d join error cross kingdom war, request server is not equals defend server, war id %d defend server %d request server %d", user.getId(), war.getId(),
                war.getDefendServerId(), request.serverId);
        Assertion.isTrue(war.getAttackServerId() == ConstantConfig.server_id, RPCErrorType.ErrorDataError,
                "user id %d join error cross kingdom war, user server is not equals attack server, war id %d attack server %d user server %d", user.getId(), war.getId(), war.getAttackServerId(),
                ConstantConfig.server_id);
        Assertion.isTrue(war.getAttackAlliance().contains(user.getAllianceId()), RPCErrorType.ErrorDataError, "user %d alliance %d is not allowed to join corss kingdom war %d", user.getId(), user
                .getAllianceId(), war.getId());
        Assertion.isTrue(user.getJumpedCityNodeId() != nodeId, RPCErrorType.ErrorDataError, "user %d already jumped to cross kingdom war, oldNode:%d, newNode:%d", user.getId(), user
                .getJumpedCityNodeId(), nodeId);

        Assertion.isFalse(WorldUserManager.getInstance().hasBattleTroop(user.getId()), RPCErrorType.ErrorDataError, "user %d has troop in battle, not allowed to recall", user.getId());

        TroopService.instance.safeRemoveTroops(user.getId());

        RPCCrossKingdomWarJump.Request jumpReq = new RPCCrossKingdomWarJump.Request();

        jumpReq.commonRequest.sid = request.commonRequest.sid;
        jumpReq.warId = war.getId();
        jumpReq.x = request.x;
        jumpReq.y = request.y;
        CrossKingdomWarService.instance.routeToSvr(context, request.serverId, jumpReq);
    }

    /**
     * attack server转发到 defend server
     */
    @RPCMethodAnnotation(auth = false)
    public RPCCrossKingdomWarJump.Response crossKingdomJumpServer(RequestContext context, RPCCrossKingdomWarJump.Request request) {
        long newNodeId = MapNode.toId(request.x, request.y);
        UserInfo user = AccountService.instance.getUserInfo(request.userId);

        WorldUserManager.getInstance().setOnline(user.getId(), context.getIoSession(), false);

        CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "cross kingdom war not existed, user id %d", user.getId());
        Assertion.isTrue(war.getId() == request.warId, RPCErrorType.ErrorDataError, "war %d ");
        Assertion.isTrue(war.inMoveCityStage(), RPCErrorType.ErrorDataError, "cross kingdom war %d is not in war time", war.getId());
        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(request.userId);
        Assertion.isTrue(troops == null || troops.size() == 0, RPCErrorType.ErrorDataError, "cross kingdom war user %d has troop outside, can not join other server", user.getId());
        Assertion.isTrue(WorldMapManager.instance.isCityRectClear(newNodeId) && WorldMapManager.instance.isCityRectInBlacklanRect(newNodeId), RPCErrorType.ErrorDataError,
                "cross kingdom war %d ,user %d new city node (%d, %d) not in black land", war.getId(), user.getId(), request.x, request.y);

        CrossKingdomWarService.instance.joinWar(user, war, request.x, request.y);

        RPCCrossKingdomWarJump.Response resp = new RPCCrossKingdomWarJump.Response();
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(noReturn = true)
    public void crossKingdomWarDeclare(RequestContext context, RPCCrossKingdomWarDeclare.Request request) {
        KingdomInfo last = CrossKingdomWarService.instance.getLastKingdomInfo(ConstantConfig.server_id);
        UserInfo user = context.getUser();
        boolean lastKing = last != null && last.getKingId() == user.getId();
        if (!lastKing) {
            WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorCrossKingdomWarDeclareLastKingError));
            return;
        }
        routeToRaceSvr(context, request);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void crossKingdomWarEnemyList(RequestContext context, RPCCrossKingdomWarEnemyList.Request request) {
        routeToRaceSvr(context, request);
    }

    @RPCMethodAnnotation
    public RPCCrossKingdomWarHistory.Response crossKingdomWarHistory(RequestContext context, RPCCrossKingdomWarHistory.Request request) {
        List<ViewCrossKingdomWarHistoryDetail> list = Lists.newArrayList();
        for (CrossKingdomWar war : CrossKingdomWarDataManager.instance.getWarMap().values()) {
            if (war.getStatus() == KingdomWarStatus.waitingFirst || war.getStatus() == KingdomWarStatus.crownFight)
                continue;
            ViewCrossKingdomWarHistoryDetail view = new ViewCrossKingdomWarHistoryDetail();
            view.warId = war.getId();
            view.kingName = "---";
            if (war.getAttackServerId() == ConstantConfig.server_id) {
                view.attack = true;
                view.win = war.getResult() == CrossKingdomWarResult.AtkWin;
                view.serverId = war.getDefendServerId();
                view.score = war.getAttackNewXp() - war.getAttackOldXp();
                view.kingName = CrossKingdomWarDataManager.instance.findServer(war.getDefendServerId()).getKingdomName();
            } else {
                view.attack = false;
                view.win = war.getResult() == CrossKingdomWarResult.DefWin;
                view.serverId = war.getAttackServerId();
                view.score = war.getDefendNewXp() - war.getDefendOldXp();
                view.kingName = CrossKingdomWarDataManager.instance.findServer(war.getAttackServerId()).getKingdomName();
            }
            view.warTime = (int) (war.getFinishTime() / Time.Second);
            list.add(view);
        }
        Collections.sort(list, new Comparator<ViewCrossKingdomWarHistoryDetail>() {
            @Override
            public int compare(ViewCrossKingdomWarHistoryDetail o1, ViewCrossKingdomWarHistoryDetail o2) {
                return Long.compare(o2.warTime, o1.warTime);
            }
        });
        RPCCrossKingdomWarHistory.Response resp = new RPCCrossKingdomWarHistory.Response();
        resp.list = list;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCrossKingdomWarInfo.Response crossKingdomWarInfo(RequestContext context, RPCCrossKingdomWarInfo.Request request) {
        RPCCrossKingdomWarInfo.Response resp = new RPCCrossKingdomWarInfo.Response();

        long now = Time.nowLong();

        CrossKingdomServer svr = CrossKingdomWarDataManager.instance.findServer(ConstantConfig.server_id);
        CrossKingdomServerExt svrExt = CrossKingdomWarDataManager.instance.findServerExt(ConstantConfig.server_id);

        List<ViewCrossKingdomWarSimpleInfo> views = Lists.newArrayList();
        for (CrossKingdomWar war : CrossKingdomWarDataManager.instance.getWarMap().values()) {
            if (war.getStatus() == KingdomWarStatus.waitingNext)
                continue;
            ViewCrossKingdomWarSimpleInfo view = new ViewCrossKingdomWarSimpleInfo();
            view.warId = war.getId();
            view.attack = war.getAttackServerId() == svr.getId();

            CrossKingdomServer enemySvr = CrossKingdomWarDataManager.instance.findServer(war.enemySvrId(svr.getId()));
            CrossKingdomServerExt enemySvrExt = CrossKingdomWarDataManager.instance.findServerExt(war.enemySvrId(svr.getId()));
            view.serverId = enemySvr.getId();

            AllianceInfo enemyAlli = AllianceService.instance.getAllianceInfo(enemySvr.getKingdomAllianceId());
            if (enemyAlli == null)
                continue;
            view.allianceId = enemyAlli.getId();
            view.allianceShortName = enemyAlli.getShortName();
            view.allianceName = enemyAlli.getName();

            long timeLeft = 0l;
            if (now < war.getStartTime()) {
                view.inBattle = false;
                timeLeft = war.getStartTime();
            } else if (now > war.getFinishTime()) {
                continue;
            } else {
                view.inBattle = true;
                timeLeft = war.getFinishTime();
            }
            view.timeLeft = (int) ((timeLeft - now) / Time.Second);
            view.xpRank = CrossKingdomWarDataManager.instance.getXpRank(enemySvr.getId());
            view.xp = enemySvrExt.getXp();
            view.winRate = enemySvrExt.getWinRate();
            view.kingAlliPower = enemySvr.getKingAlliPower();
            view.startTime = war.getStartTimeInt();
            view.serverFlag = enemySvr.getKingdomFlag();
            view.kingdomName = enemySvr.getKingdomName();
            view.kingName = enemySvr.getKingName();
            views.add(view);
        }
        ViewCrossKingdomWarStatus status = CrossKingdomWarService.instance.getCrossKingdomWarStatus();
        resp.stage = status.status;
        resp.stageTimeLeft = status.timeLeft;
        resp.xpRank = CrossKingdomWarDataManager.instance.getXpRank(svr.getId());
        resp.xp = svrExt.getXp();
        resp.kingdomNum = CrossKingdomWarDataManager.instance.getOpenKingdomNum();
        resp.winCount = svrExt.getWinCount();
        resp.loseCount = svrExt.getLoseCount();
        resp.warList = views;

        return resp;
    }

    @RPCMethodAnnotation
    public RPCCrossKingdomWarXpRank.Response crossKingdomWarXpRank(RequestContext context, RPCCrossKingdomWarXpRank.Request request) {
        List<ViewCrossKingdomWarXpRank> viewList = Lists.newArrayList();
        for (CrossKingdomServer svr : CrossKingdomWarDataManager.instance.getServerMap().values()) {
            CrossKingdomServerExt svrExt = CrossKingdomWarDataManager.instance.findServerExt(svr.getId());
            if (svrExt.isOpenCrossWar()) {
                ViewCrossKingdomWarXpRank view = new ViewCrossKingdomWarXpRank();
                view.serverId = svr.getId();
                view.commnRankScore = svrExt.getXp();
                view.serverName = svr.getKingdomName();
                viewList.add(view);
            }
        }
        Collections.sort(viewList, new Comparator<ViewCrossKingdomWarXpRank>() {
            @Override
            public int compare(ViewCrossKingdomWarXpRank o1, ViewCrossKingdomWarXpRank o2) {
                int o1Score = o1.commnRankScore != null ? o1.commnRankScore.intValue() : 0;
                int o2Score = o2.commnRankScore != null ? o2.commnRankScore.intValue() : 0;
                if (o1Score == o2Score) {
                    return Integer.compare(o1.serverId, o2.serverId);
                }
                return Integer.compare(o2Score, o1Score);
            }
        });
        int selfRank = -1;
        for (int i = 0; i < viewList.size(); i++) {
            viewList.get(i).commonRankIndex = i + 1;
            if (viewList.get(i).serverId == ConstantConfig.server_id) {
                selfRank = i + 1;
            }
        }
        RPCCrossKingdomWarXpRank.Response resp = new RPCCrossKingdomWarXpRank.Response();
        if (viewList.size() >= 100) {
            resp.ranks = viewList.subList(0, 100);
        } else {
            resp.ranks = viewList;
        }
        resp.rank = selfRank == -1 ? null : selfRank;
        return resp;
    }

    @RPCMethodAnnotation
    public void crossKingdomWarMessage(RequestContext context, RPCCrossKingdomWarMessage.Request request) {
        UserInfo user = context.getUser();

        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.AllianceChat), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        String newStr = request.message;
        Assertion.isTrue(newStr.length() <= 10000, RPCErrorType.ErrorDataError, "alliance chat content length bigger than %d char", 10000);

        AllianceChat chatMsg = ChatService.instance.addCrossKingdomWarMessage(user, newStr, request.atUserId);
        ChatService.instance.pushCrossKingdomWarMessage(chatMsg);
    }

    @RPCMethodAnnotation
    public void crossKingdomWarMessageShare(RequestContext context, RPCCrossKingdomWarMessageShare.Request request) {
        UserInfo user = context.getUser();
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.Mail), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());

        MailCo mailCo = MailService.instance.findById(MailCo.class, user.getId(), request.mailId);
        Assertion.notNull(mailCo, RPCErrorType.ErrorBattleReportMailExpired, "mail %d has expired!", request.mailId);

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        Assertion.isTrue(mailCo.getMailType() == MailType.Pvp || mailCo.getMailType() == MailType.SpyActive || mailCo.getMailType() == MailType.SpyPassive, RPCErrorType.ErrorDataError,
                "share mail type error");
        MailBasic mailBasic = null;
        if (mailCo.getMailType() == MailType.Pvp) {
            mailBasic = MailService.instance.findById(PvpMail.class, user.getId(), request.mailId);
        } else if (mailCo.getMailType() == MailType.SpyActive) {
            mailBasic = MailService.instance.findById(SpyActiveMail.class, user.getId(), request.mailId);
        } else if (mailCo.getMailType() == MailType.SpyPassive) {
            mailBasic = MailService.instance.findById(SpyPassiveMail.class, user.getId(), request.mailId);
        }

        Assertion.notNull(mailBasic, RPCErrorType.ErrorBattleReportMailExpired, "mail %d has expired!", request.mailId);

        AllianceShare shareMail = new AllianceShare();
        shareMail.setAllianceId(user.getAllianceId());
        shareMail.setSenderId(user.getId());
        shareMail.setMailType(mailCo.getMailType());
        shareMail.setData(mailBasic);
        shareMail.setSendTime(Time.nowInt());
        ChatService.instance.create(shareMail);

        AllianceChat chatMsg = ChatService.instance.addCrossKingdomWarMessageShare(user, shareMail);
        ChatService.instance.pushCrossKingdomWarMessage(chatMsg);
    }

    @RPCMethodAnnotation
    public RPCRefreshCKWarChatMessage.Response refreshCKWarChatMessage(RequestContext context, RPCRefreshCKWarChatMessage.Request request) {
        RPCRefreshCKWarChatMessage.Response response = new RPCRefreshCKWarChatMessage.Response();

        UserInfo user = context.getUser();
        List<AllianceChat> allianceMsgs = ChatService.instance.queryTop(request.startId, AllianceChat.CrossKingdomWarAllianceId, GlobalConf.instance.getRefreshChatMsgNum());
        for (final AllianceChat chat : allianceMsgs) {
            if (chat.getType() == ViewChatType.CrossKingdomWarMessage || chat.getType() == ViewChatType.CrossKingdomWarMessageShare) {
                ViewChat view = ViewService.instance.createViewChat(user.getId(), chat);
                if (view != null) {
                    response.chats.add(view);
                }
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCCrossKingdomWarScoreInfo.Response crossKingdomWarScoreInfo(RequestContext context, RPCCrossKingdomWarScoreInfo.Request request) {
        CrossKingdomWar war = CrossKingdomWarDataManager.instance.getWarMap().get(request.warId);
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "war %d not exists", request.warId);

        ViewCrossKingdomWarScore scoreInfo = new ViewCrossKingdomWarScore();

        int atkSvrScore = 0;
        int defSvrScore = 0;

        Map<Integer, List<Long>> allianceIdMap = Maps.newHashMap();
        allianceIdMap.put(war.getAttackServerId(), war.getAttackAlliance());
        allianceIdMap.put(war.getDefendServerId(), war.getDefendAlliance());

        List<Long> allAlliances = Lists.newArrayList();
        allAlliances.addAll(war.getAttackAlliance());
        allAlliances.addAll(war.getDefendAlliance());

        List<ViewAlliance> scoreList = Lists.newArrayList();
        if (allAlliances.size() > 0) {
            List<Map> resultMap = CrossKingdomWarDbToolManager.instance.getDbTool().getList(
                    "select a.id as aid, a.name as aname, a.short_name as asname, a.server_id as server_id, a.flag as flag, u.id as uid, u.name as uname from " + CrossKingdomAlliance.EntryTableName
                            + " as a, " + CrossKingdomUser.EntryTableName + " as u where a.id in (" + GameUtility.convertListToString(allAlliances) + ") and a.chief_id=u.id and a.chief_id>0;",
                    new Object[] {});
            for (Map row : resultMap) {
                ViewAlliance v = new ViewAlliance();
                v.id = ((Number) row.get("aid")).longValue();
                v.name = (String) row.get("aname");
                v.shortName = (String) row.get("asname");
                v.serverId = ((Number) row.get("server_id")).intValue();
                v.flag = (String) row.get("flag");

                long score = war.getAllianceScore(v.id);
                v.commnRankScore = score;
                if (v.serverId == war.getAttackServerId()) {
                    atkSvrScore += score;
                } else {
                    defSvrScore += score;
                }

                long uid = ((Number) row.get("uid")).longValue();
                if (uid > 0) {
                    v.chiefInfo = new ViewUserSimple();
                    v.chiefInfo.id = uid;
                    v.chiefInfo.name = (String) row.get("uname");
                }
                scoreList.add(v);
            }
        }
        Collections.sort(scoreList, new Comparator<ViewAlliance>() {
            @Override
            public int compare(ViewAlliance o1, ViewAlliance o2) {
                if (o1.commnRankScore.longValue() == o2.commnRankScore.longValue())
                    return Long.compare(o1.id, o2.id);
                return Long.compare(o2.commnRankScore, o1.commnRankScore);
            }
        });
        scoreInfo.scoreList = scoreList;

        CrossKingdomServer atkSvr = CrossKingdomWarDataManager.instance.findServer(war.getAttackServerId());
        scoreInfo.attackserverId = atkSvr.getId();
        scoreInfo.attackKingdomName = atkSvr.getKingdomName();
        scoreInfo.attackScore = atkSvrScore;

        CrossKingdomServer defSvr = CrossKingdomWarDataManager.instance.findServer(war.getDefendServerId());
        scoreInfo.defenceserverId = defSvr.getId();
        scoreInfo.defenceKingdomName = defSvr.getKingdomName();
        scoreInfo.defenceScore = defSvrScore;

        RPCCrossKingdomWarScoreInfo.Response resp = new RPCCrossKingdomWarScoreInfo.Response();
        resp.innerReq = request;
        resp.scoreInfo = scoreInfo;
        return resp;
    }

    private void routeToRaceSvr(RequestContext context, CrossRequestMessage request) {
        UserInfo user = context.getUser();
        int sid = request.commonRequest.sid;
        request.toServerId = CrossKingdomWarDataManager.instance.getMinRaceServerId();
        request.userId = context.getUser().getId();
        request.fromServerId = ConstantConfig.server_id;

        boolean active = CrossServerProxy.instance.isActive(request.toServerId);
        boolean success = CrossServerProxy.instance.sendMessage(request);
        if (!success) {
            LoggerService.debug("routeMsg error allivs server:{},userId:{},sid:{},request:{} inactive:{}", request.toServerId, user.getId(), sid, request, active);
            WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorAllianceBattleServerMaintain));
        }
    }

    @RPCMethodAnnotation(auth = false)
    public void crossKingdomWarWarUpdateView(RequestContext context, RPCCrossKingdomWarUpdateView.Request request) {
        CrossKingdomWarDataManager.instance.loadWar();
        CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
        CrossKingdomWarFightService.instance.syncWarView(war);
        if (war.getStatus() == KingdomWarStatus.crownFight) {
            KingdomService.instance.clearCurrentKingdomData();
        } else if (war.getStatus() == KingdomWarStatus.waitingNext) {
            KingdomService.instance.finishWar();
            CrossKingdomWarService.instance.attackersBackToLocalServer(war);
        }
    }

    @RPCMethodAnnotation(auth = false)
    public void crossKingdomWarOfficerUpdate(RequestContext context, RPCCrossKingdomWarOfficerUpdate.Request request) {
        KingdomService.instance.finishWar();
    }

    @RPCMethodAnnotation(auth = false)
    public void crossKingdomWarMailSync(RequestContext context, RPCCrossKingdomWarMailSync.Request request) {
        for (int index = 0; index < request.mailIds.size(); index += 2) {
            long userId = request.mailIds.get(index);
            long mailId = request.mailIds.get(index + 1);
            MailCo mailCo = MailService.instance.findById(MailCo.class, userId, mailId);
            if (mailCo == null)
                return;
            Class<? extends MailBasic> clazz = MailManager.MailTypeCo.get(mailCo.getMailType());
            MailBasic mail = MailService.instance.findById(clazz, userId, mailId);
            if (mail == null)
                return;
            MailService.instance.tryPush(mail);
        }
    }

}
