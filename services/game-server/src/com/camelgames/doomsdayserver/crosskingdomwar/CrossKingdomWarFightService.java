package com.camelgames.doomsdayserver.crosskingdomwar;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.CrossKingdomWarResult;
import com.camelgames.doomsdayserver.GameEnums.KingdomWarStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomWar;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf.MapFixNodeConfPos;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServerExt;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWarUserFlag;
import com.camelgames.doomsdayserver.crosskingdomwar.schedule.ClearJumpedCityNodeEvent;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarEnd;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarOfficerUpdate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarUpdateView;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossKingdomWarStatus;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewKingdomWar;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SSOService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.world.KingdomNode;
import com.camelgames.doomsdayserver.world.KingdomTowerNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;

public class CrossKingdomWarFightService {

    public static CrossKingdomWarFightService instance = new CrossKingdomWarFightService();
    private long updateScoreInterval = Time.Minute;
    private long lastUpdateTime = Time.nowLong();

    public void onBootstrap() {
        CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
        if (war != null) {
            if (war.isDefSvrInWar()) {
                if (war.getStatus() == KingdomWarStatus.crownFight) {
                    openNodeShield(false);
                }
            }
        }
    }

    public void update() {
        CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
        if (war != null && war.isDefSvrInWar()) {
            long now = Time.nowLong();
            switch (war.getStatus()) {
            case waitingFirst:
                if (now >= war.getStartTime()) {
                    war.setStatus(KingdomWarStatus.crownFight);
                    CrossKingdomWarDataManager.instance.updateWar(war);
                    startWar(war);
                    openNodeShield(false);
                    broadcastWarStatus(war);
                }
                break;
            case crownFight:
                if (now >= war.getFinishTime()) {
                    finishWar(war);
                    openNodeShield(true);
                    broadcastWarStatus(war);
                } else {
                    updateScore();
                }
                break;
            case waitingNext:
                if (war.getEndviewTime() <= now && now <= war.getEndviewTime() + Time.Second * 10) {
                    broadcastWarStatus(war);
                }
                break;
            // case crownGuard:
            // case crownMarching:
            //     throw RPCExceptions.unknow("cross_kingdom_war {} not allowed states", war.getId());
            default:
                break;
            }
        }
    }

    public void startWar(CrossKingdomWar war) {
        for (int svrId : war.getBattleServers()) {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(svrId);
            KingdomWar kingdomWar = dbTool.findUniqueBy(KingdomWar.class, "id", KingdomWarService.instance.currentWarId);
            kingdomWar.setStatus(KingdomWarStatus.crownFight);
            dbTool.update(kingdomWar);
        }
        KingdomService.instance.clearCurrentKingdomData();

        for (int svrId : war.getBattleServers()) {
            SSOService.instance.changeServerKing(svrId, KingdomInfo.DefaultKingdomName, KingdomInfo.DefaultKingName, null, null, KingdomInfo.NotQueen, 0);
        }
    }

    public void finishWar(CrossKingdomWar war) {

        String sql = "select user_id from " + CrossKingdomWarUserFlag.EntryTableName + " where war_id=" + war.getId();
        final List<Long> atkSvrUsers = GameStorageManager.getInstance().getDbToolByServerId(war.getAttackServerId()).getJdbcTemplate().queryForList(sql, Long.class);
        leaveWar(atkSvrUsers);
        war = CrossKingdomWarDataManager.instance.findWarFromDB(war.getId());
        war.setStatus(KingdomWarStatus.waitingNext);
        // 计算获胜王国,获胜联盟
        long attackWinAllianceId = AllianceInfo.NO_ALLIANCE;
        long defendWinAllianceId = AllianceInfo.NO_ALLIANCE;
        int atkSvrTotalScore = war.getSvrTotalScore(true);
        int defSvrTotalScore = war.getSvrTotalScore(false);
        if (atkSvrTotalScore > defSvrTotalScore) {
            war.setResult(CrossKingdomWarResult.AtkWin);
            attackWinAllianceId = war.getSvrTopAlliance(true);
        } else {
            war.setResult(CrossKingdomWarResult.DefWin);
            attackWinAllianceId = war.getSvrTopAlliance(true);
            defendWinAllianceId = war.getSvrTopAlliance(false);
        }
        war.setAttackWinAllianceId(attackWinAllianceId);
        war.setDefendWinAllianceId(defendWinAllianceId);

        // 计算xp
        CrossKingdomServerExt atkSvrExt = CrossKingdomWarDataManager.instance.findServerExtFromDB(war.getAttackServerId());
        CrossKingdomServerExt defSvrExt = CrossKingdomWarDataManager.instance.findServerExtFromDB(war.getDefendServerId());

        war.setAttackOldXp(atkSvrExt.getXp());
        war.setDefendOldXp(defSvrExt.getXp());

        double d1 = 1.0d;
        double ea = d1 / (d1 + Math.pow(10, (defSvrExt.getXp() - atkSvrExt.getXp()) * d1 / GlobalConf.instance.getKingdomCrossWarXpRatio1()));
        double eb = d1 / (d1 + Math.pow(10, (atkSvrExt.getXp() - defSvrExt.getXp()) * d1 / GlobalConf.instance.getKingdomCrossWarXpRatio1()));

        int atkSA = war.getResult() == CrossKingdomWarResult.AtkWin ? 1 : 0;
        int atkAddXp = (int) Math.round(GlobalConf.instance.getKingdomCrossWarXpRatio2() * (atkSA - ea));
        int defAddXp = (int) Math.round(GlobalConf.instance.getKingdomCrossWarXpRatio2() * ((1 - atkSA) - eb));

        atkSvrExt.addXp(atkAddXp);
        defSvrExt.addXp(defAddXp);

        war.setAttackNewXp(atkSvrExt.getXp());
        war.setDefendNewXp(defSvrExt.getXp());
        CrossKingdomWarDataManager.instance.updateWar(war);

        atkSvrExt.addBattleResult(war.getResult() == CrossKingdomWarResult.AtkWin);
        CrossKingdomWarDataManager.instance.updateServerExt(atkSvrExt);

        defSvrExt.addBattleResult(war.getResult() == CrossKingdomWarResult.DefWin);
        CrossKingdomWarDataManager.instance.updateServerExt(defSvrExt);
        LoggerService.debug("finish cross_kingdom_war {} , attack_old:{}, attack_new:{}, defend_old:{} defend_new:{}", war.getId(), war.getAttackOldXp(), war.getAttackNewXp(), war.getDefendOldXp(),
                war.getDefendNewXp());

        createKingdomInfoInSvr(war, war.getAttackServerId(), war.getAttackWinAllianceId());
        createKingdomInfoInSvr(war, war.getDefendServerId(), war.getResult() == CrossKingdomWarResult.AtkWin ? war.getAttackWinAllianceId() : war.getDefendWinAllianceId());

        List<Long> defSvrUsers = GameStorageManager.getInstance().getDbToolByServerId(war.getDefendServerId()).getJdbcTemplate().queryForList(sql, Long.class);

        KingdomService.instance.finishWar();

        syncServerSetKingMsg(war.getAttackWinAllianceId());
        syncServerSetKingMsg(war.getDefendWinAllianceId());

        SSOService.instance.changeServerKing(war.getAttackServerId(), KingdomInfo.DefaultKingdomName, KingdomInfo.DefaultKingName, null, null, KingdomInfo.NotQueen, 0);
        SSOService.instance.changeServerKing(war.getDefendServerId(), KingdomInfo.DefaultKingdomName, KingdomInfo.DefaultKingName, null, null, KingdomInfo.NotQueen,
                war.getResult() == CrossKingdomWarResult.AtkWin ? war.getAttackServerId() : 0);

        pushGameOverMsg(war, atkSvrUsers, defSvrUsers);
    }

    private void pushGameOverMsg(CrossKingdomWar war, List<Long> atkJoinUsers, List<Long> defJoinUsers) {
        pushGameOverMsg(war, atkJoinUsers, true, true);
        pushGameOverMsg(war, defJoinUsers, false, true);

        List<Long> atkOther = CrossKingdomWarMailManager.instance.findActiveUserInSvr(war.getAttackServerId());
        atkOther.removeAll(atkJoinUsers);

        List<Long> defOther = CrossKingdomWarMailManager.instance.findActiveUserInSvr(war.getDefendServerId());
        defOther.removeAll(defJoinUsers);

        pushGameOverMsg(war, atkOther, true, false);
        pushGameOverMsg(war, defOther, false, false);
    }

    private void pushGameOverMsg(CrossKingdomWar war, List<Long> users, boolean attacker, boolean joinWar) {
        RPCCrossKingdomWarEnd.Response msg = new RPCCrossKingdomWarEnd.Response();
        msg.success = true;
        msg.attacker = attacker;
        if (attacker) {
            msg.win = war.getResult() == CrossKingdomWarResult.AtkWin;
        } else {
            msg.win = war.getResult() == CrossKingdomWarResult.DefWin;
        }
        msg.enemyServerId = attacker ? war.getDefendServerId() : war.getAttackServerId();
        msg.xp = war.getChangeXp(attacker);
        msg.joinWar = joinWar;
        WorldMessageManager.instance.send(users, msg);
    }

    private void createKingdomInfoInSvr(CrossKingdomWar war, int serverId, long winAllianceId) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);

        KingdomInfo kingdomInfo = new KingdomInfo();
        kingdomInfo.setWarId(war.getId());
        kingdomInfo.setAllianceId(winAllianceId);
        kingdomInfo.setStartTime(Time.nowInt());
        kingdomInfo.setFinishTime((int) (war.getOccupyEndTime() / Time.Second));
        kingdomInfo.setCrossWar(true);
        kingdomInfo.setCrossWarResult(war.getResult());
        kingdomInfo.setCrossWarAttackServerId(war.getAttackServerId());
        kingdomInfo.setCrossWarDefendServerId(war.getDefendServerId());
        kingdomInfo.setCrossWarAttackWinAllianceId(war.getAttackWinAllianceId());
        kingdomInfo.setCrossWarDefendWinAllianceId(war.getDefendWinAllianceId());
        dbTool.save(kingdomInfo);

        KingdomWar kingdomWar = dbTool.findUniqueBy(KingdomWar.class, "id", 0);
        kingdomWar.setStatus(KingdomWarStatus.waitingNext);
        kingdomWar.setLastKingdomInfoId(kingdomInfo.getId());

        KingdomWar backupWar = kingdomWar.clone();
        int id = dbTool.getJdbcTemplate().queryForInt("SELECT max(id)+1 FROM " + KingdomWar.EntryTableName);
        backupWar.setId(id);
        backupWar.setCrossWarId(war.getId());
        backupWar.setStartCrownFightTime(war.getStartTimeInt());
        dbTool.save(backupWar);

        int startTime = (int) (KingdomWarService.getNextStartTime(war.getStartTime(),false) / 1000);
        kingdomWar.setStartCrownFightTime(startTime);
        kingdomWar.setStartCrownMarchTime(0);
        kingdomWar.setStartCrownGuardTime(0);
        kingdomWar.setFinishWarTime(0);
        kingdomWar.setCrownAllianceId(0);
        kingdomWar.setWinAllianceId(0);
        kingdomWar.setCrownMarchTroopId(0);
        kingdomWar.clearScore();
        kingdomWar.setCrossWarId(0l);
        dbTool.update(kingdomWar);
    }

    private void syncServerSetKingMsg(long allianceId) {
        if (allianceId > AllianceInfo.NO_ALLIANCE) {
            AllianceMember chief = AllianceService.instance.getAllianceChief(allianceId);
            if (chief != null) {
                CommonResponse.getUpdate(chief.getUserId()).setKing = KingdomService.instance.getSetKing(chief.getUserId());
            }
        }
    }

    private void openNodeShield(boolean open) {
        for (long nodeId : getKingdomNodeIds()) {
            MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
            if (node instanceof KingdomNode) {
                ((KingdomNode) node).setProtect(open);
            } else if (node instanceof KingdomTowerNode) {
                ((KingdomTowerNode) node).setProtect(open);
            }
            if (open) {
                for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(nodeId)) {
                    TroopService.instance.withdraw(troopInfo);
                }
            }
            node.update();
            node.needSync();
        }
    }

    private List<Long> getKingdomNodeIds() {
        List<Long> nodeIds = Lists.newArrayList();
        Map<Integer, MapFixNodeConf> confs = ConfigManager.getInstance().getMapFixNodeConfigs();
        for (MapFixNodeConf conf : confs.values()) {
            int gid = conf.getGid();
            GlobalType type = GlobalType.get(gid);
            MapBuildingConf mapNodeConf = MapBuildingConfManager.getInstance().getMapBuildingConf(gid, 0);
            for (MapFixNodeConfPos pos : conf.getPosConfs()) {
                long nodeId = MapNode.toId(pos.getX() - mapNodeConf.getWidth() / 2, pos.getY() - mapNodeConf.getHeight() / 2);
                switch (type) {
                case mapKingdom:
                case mapKingdomTower:
                    nodeIds.add(nodeId);
                    break;
                default:
                    break;
                }
            }
        }
        return nodeIds;
    }

    private void updateScore() {
        long now = Time.nowLong();
        if (now - this.lastUpdateTime >= updateScoreInterval) {
            CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
            for (long nodeId : this.getKingdomNodeIds()) {
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
                if (node.getDefendTroops().isEmpty())
                    continue;
                int score = 0;
                if (node.isKingdomNode()) {
                    score = GlobalConf.instance.getKingdomCrossWarKingdomNodeScore();
                } else if (node.isKingdomTower()) {
                    score = GlobalConf.instance.getKingdomCrossWarKingdomTowerScore();
                }
                UserInfo user = AccountService.instance.getUserInfo(node.getUserId());
                if (user != null && user.hasAlliance()) {
                    war.addScore(user.getAllianceId(), score);
                    CrossKingdomWarDataManager.instance.updateWar(war);
                }
            }
            this.lastUpdateTime = now;
            LoggerService.debug("update score crossKingdomWar {}", war.toString());
        }
    }

    private void broadcastWarStatus(CrossKingdomWar war) {
        ViewCrossKingdomWarStatus message = CrossKingdomWarService.instance.getCrossKingdomWarStatus();
        if (message != null && war.isDefSvrInWar()) {
            ViewKingdomWar view = KingdomWarService.instance.getKingdomWarView();
            // 通知本服
            List<Long> members = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            RPCSync.Response response = new RPCSync.Response();
            response.commonResponse.getUpdate().crossKingdomWarStatus = message;
            if (view != null) {
                response.commonResponse.getUpdate().kingdomWar = view;
            }
            response.success = true;
            response.sid = 0;
            WorldMessageManager.instance.send(members, response);

            // 通知跨服
            tryUpdateWarToAtkSvr(war);
        }
    }

    public void test(KingdomWarStatus status) {
        CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
        if (war != null && war.isDefSvrInWar()) {
            switch (status) {
            case waitingFirst:
                break;
            case crownFight:
                war.setStartTime(Time.nowLong() + 2 * Time.Minute);
                war.setStatus(KingdomWarStatus.waitingFirst);
                CrossKingdomWarDataManager.instance.updateWar(war);
                break;
            case waitingNext:
                Assertion.isTrue(war.getStatus() == KingdomWarStatus.crownFight, "error status");
                war.setFinishTime(Time.nowLong() + 2 * Time.Minute);
                war.setStatus(KingdomWarStatus.crownFight);
                CrossKingdomWarDataManager.instance.updateWar(war);
                break;
            // case crownGuard:
            // case crownMarching:
            //     throw RPCExceptions.unknow("cross_kingdom_war {} not allowed states", war.getId());
            default:
                break;
            }
            syncWarView(war);
            tryUpdateWarToAtkSvr(war);
        }
    }

    private void tryUpdateWarToAtkSvr(CrossKingdomWar war) {
        RPCCrossKingdomWarUpdateView.Request request = new RPCCrossKingdomWarUpdateView.Request();
        request.fromServerId = war.getDefendServerId();
        request.toServerId = war.getAttackServerId();
        GSService.instance.sendCrossRequest(request);
    }

    public void syncWarView(CrossKingdomWar war) {
        ViewCrossKingdomWarStatus viewCross = CrossKingdomWarService.instance.getCrossKingdomWarStatus();
        ViewKingdomWar viewKingdom = KingdomWarService.instance.getKingdomWarView();
        if (viewCross != null || viewKingdom != null) {
            List<Long> members = WorldUserManager.getInstance().getAllOnlineUserIdList();
            RPCSync.Response response = new RPCSync.Response();
            if (viewCross != null) {
                response.commonResponse.getUpdate().crossKingdomWarStatus = viewCross;
            }
            if (viewKingdom != null) {
                response.commonResponse.getUpdate().kingdomWar = viewKingdom;
            }
            response.success = true;
            response.sid = 0;
            WorldMessageManager.instance.send(members, response);
        }
    }

    public void tryUpdateOfficerToAtkSvr(CrossKingdomWar war, int serverId) {
        if (GSService.instance.isBattleSvrMerged(war.getBattleServers())) {
            return;
        }
        RPCCrossKingdomWarOfficerUpdate.Request request = new RPCCrossKingdomWarOfficerUpdate.Request();
        request.fromServerId = serverId;
        request.toServerId = serverId == war.getAttackServerId() ? war.getDefendServerId() : war.getAttackServerId();
        GSService.instance.sendCrossRequest(request);
    }

    public void leaveWar(final List<Long> atkSvrUserIdList) {
        LoggerService.debug("space war leave war user_ids {} ", GameUtility.convertListToString(atkSvrUserIdList));

        List<Long> lockLists = Lists.newArrayList();
        for (long userId : atkSvrUserIdList) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            long jumpedCityNodeId = user.getJumpedCityNodeId();
            lockLists.add(jumpedCityNodeId);
        }
        MapNodeManager.getInstance().lockNodes(lockLists.toArray(new Long[0]));

        for (long userId : atkSvrUserIdList) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            long jumpedCityNodeId = user.getJumpedCityNodeId();

            LoggerService.debug("leave space war user_id {} {} {} safe remove troops start", user.getId(), user.isJumpedCrossWar(), user.getJumpedCityNodeId());
            TroopService.instance.safeRemoveTroops(user.getId());
            user.setJumpedCityNodeId(0);
            user.setJumpedServerId(-1);
            user.setJumpedCrossWar(false);
            AccountService.instance.update(user);
            LoggerService.debug("leave space war user_id {} clear city node", userId);
            ScheduleEventManager.instance.submit(new ClearJumpedCityNodeEvent(userId, jumpedCityNodeId, 0));
            LoggerService.debug("leave space war user_id {} clear user schedule", userId);
            ScheduleEventManager.instance.clearUserSchedule(userId);
            LoggerService.debug("leave space war user_id {} remove world user", userId);
        }
        for (final long userId : atkSvrUserIdList) {
            ScheduleEventManager.instance.submit(new ScheduleEvent(Time.Minute) {
                @Override
                public void exec() {
                    WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(userId);
                    worldUser.delete();
                }
            });
        }
    }

}
