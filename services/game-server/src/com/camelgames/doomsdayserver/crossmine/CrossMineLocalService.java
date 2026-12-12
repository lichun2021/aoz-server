package com.camelgames.doomsdayserver.crossmine;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameEnums.CrossMineBattleResult;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.configs.BuildingConfManager;
import com.camelgames.doomsdayserver.configs.CrossMineGlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineLocalMsgLog;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineLocalUser;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineServerAlliance;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineServerMsgLog;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineServerUserBase;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineServerUserEffect;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCHarvestMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCOccupyMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCRobMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.crossmine.ViewCrossMineNode;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.RefreshCrossMineUserCountEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.battle.BattleResultService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentSkipListSet;

public class CrossMineLocalService {

    public static CrossMineLocalService instance;

    private GameStorageManager storageManager;

    private ConcurrentSkipListSet<Long> needUpdateAlliances = new ConcurrentSkipListSet<>();
    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public CrossMineLocalService() {
        instance = this;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(CrossMineLocalUser localUser) {
        this.storageManager.create(localUser);
    }

    public void update(CrossMineLocalUser localUser) {
        this.storageManager.update(localUser);
    }

    public void create(CrossMineLocalMsgLog msgLog) {
        this.storageManager.create(msgLog);
    }

    public CrossMineLocalUser getCrossMineLocalUser(long userId) {
        return storageManager.getCross(CrossMineLocalUser.class, userId);
    }

    public void onBootstrap() {
        loadInitData();
        initNeedUpdateAlliances();
        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                loadInitData();
            }

            @Override
            public String getId() {
                return CrossMineLocalService.class.getSimpleName();
            }
        }, Time.Second * 5, Time.Minute);

        ScheduleEventManager.instance.submitWithFixedDelay(new RefreshCrossMineUserCountEvent(), Time.Minute * 3, Time.Hour);
    }

    public void addUpdateAlliance(long allianceId) {
        this.needUpdateAlliances.add(allianceId);
    }

    public boolean needUpdateAlliance(long allianceId) {
        return this.needUpdateAlliances.contains(allianceId);
    }

    @SuppressWarnings("unchecked")
    private void initNeedUpdateAlliances() {
        String sql = "SELECT distinct(alliance_id) as alliance FROM alliance_member where user_id in (select user_id from user_building where gid=? and level >=?)";
        List<Long> allianceIds = (List<Long>) this.storageManager.getDbTool().getJdbcTemplate().queryForList(sql, new Object[]{GlobalType.cityMagicCrystalOre.id(), BuildingConfManager.getInstance().getCrossMineMinCityLevel()},Long.class);
        needUpdateAlliances = new ConcurrentSkipListSet<>();
        needUpdateAlliances.addAll(allianceIds);
    }

    private void loadInitData() {
        CrossMineDataManager.instance.loadServerConfigMap();
        CrossMineDataManager.instance.loadServerMapping();
        CrossMineDataManager.instance.refreshNewsFeed();
    }

    public boolean checkFarmCrossMineCityLevel(long userId) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser.getCityLevel() < BuildingConfManager.getInstance().getCrossMineMinCityLevel()) {
            return false;
        } else {
            return true;
        }
    }

    public boolean canFarmCrossMine(UserInfo user) {
        boolean checkCityLevel = checkFarmCrossMineCityLevel(user.getId());
        if (!checkCityLevel) {
            return false;
        }
        Building building = CityService.instance.getBuilding(user, GlobalType.cityMagicCrystalOre.id());
        return building != null && building.getStatus() != BuildingStatus.inactive;
    }

    public void activeBuilding(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        CrossMineLocalUser crossMineLocalUser = getAndRefreshCrossMineLocalUser(user);
        if (crossMineLocalUser != null) {
            CommonResponse.getUpdate(user.getId()).mineBuyAttackCount = crossMineLocalUser.getBuyCount();
            CommonResponse.getUpdate(user.getId()).mineFreeAttackCount = crossMineLocalUser
                    .getFreeAttackCount(CrossMineGlobalConf.instance.getFreeAttackCount());
            CommonResponse.getUpdate(userId).mineRemind = CrossMineLocalService.instance.computeMineRemindStatus(userId);
        }
    }

    public void processLogin(UserInfo user) {
        CrossMineLocalUser localUser = getAndRefreshCrossMineLocalUser(user);
        if (localUser != null && localUser.getAttackTime() > 0 && Time.nowLong() - localUser.getAttackTime() > 2 * CrossMineLocalUser.ERROR_RECOVER_TIMEOUT
                && !StringUtils.isEmpty(localUser.getAttackUUID())) {
            LoggerService.error("crossmine processLogin, clear attackUUID! user=%d, uuid=%s, attack time=%d, now=%d", user.getId(), localUser.getAttackUUID(),
                    localUser.getAttackTime(), Time.nowLong());
            localUser.setAttackTime(0L);
            localUser.setAttackUUID(null);
            this.update(localUser);
        }
    }

    public CrossMineLocalUser getAndRefreshCrossMineLocalUser(UserInfo user) {
        if (!canFarmCrossMine(user)) {
            return null;
        }

        CrossMineLocalUser localUser = this.getCrossMineLocalUser(user.getId());
        if (localUser == null) {
            localUser = new CrossMineLocalUser();
            localUser.setUserId(user.getId());
            localUser.setCreateTime(Time.nowLong());
            localUser.setAttackCount(0);
            localUser.setBuyCount(0);
            localUser.setRefreshTime(Time.nowLong());
            localUser.setAttackTime(0);
            localUser.setErrorRecoverCount(0);
            this.create(localUser);
        } else {
            refresh(localUser);
        }
        return localUser;
    }

    private void refresh(CrossMineLocalUser localUser) {
        long timeNow = Time.nowLong();
        if (!Time.isSameDay(localUser.getRefreshTime(), timeNow)) {
            localUser.setAttackCount(0);
            localUser.setBuyCount(0);
            localUser.setRefreshTime(timeNow);
            localUser.setErrorRecoverCount(0);
            this.update(localUser);
        }
    }

    public void buyAttackCount(UserInfo user, int cost) {
        CrossMineLocalUser crossMineLocalUser = getAndRefreshCrossMineLocalUser(user);
        Assertion.isTrue(crossMineLocalUser != null, "can not open crossmine!user=%d", user.getId());
        List<Integer> buyCost = CrossMineGlobalConf.instance.getBuyCosts();
        
        Assertion.isTrue(crossMineLocalUser.getBuyCount() < buyCost.size(), "user can not buy attack count!user=%d, buy count=%d , max buy count=%d", user.getId(), crossMineLocalUser.getBuyCount(), buyCost.size());
        int expectCost = buyCost.get(crossMineLocalUser.getBuyCount());
        Assertion.isTrue(cost == expectCost, "buy cost not match!user=%d, buy count=%d, expect cost=%d, input cost=%d", user.getId(), crossMineLocalUser.getBuyCount(), expectCost, cost);

        crossMineLocalUser.setBuyCount(crossMineLocalUser.getBuyCount() + 1);
        this.update(crossMineLocalUser);
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), cost);

        CommonResponse.getUpdate(user.getId()).mineBuyAttackCount = crossMineLocalUser.getBuyCount();
        CommonResponse.getUpdate(user.getId()).mineFreeAttackCount = crossMineLocalUser.getFreeAttackCount(CrossMineGlobalConf.instance.getFreeAttackCount());
    }

    public CrossMineLocalUser prepareAttackMine(UserInfo user, List<Integer> soldiers) {
        CrossMineLocalUser crossMineLocalUser = getAndRefreshCrossMineLocalUser(user);
        Assertion.isTrue(crossMineLocalUser.getFreeAttackCount(CrossMineGlobalConf.instance.getFreeAttackCount()) > 0, "has no attack count!");
        Assertion.isTrue(StringUtils.isEmpty(crossMineLocalUser.getAttackUUID()), RPCErrorType.ErrorCrossMineInternalError, "can not attack, msg uuid=%s",
                crossMineLocalUser.getAttackUUID());

        TroopService.instance.checkTroopSoldierCountLimit(user, GameUtility.convertIntListToMap(soldiers), false, true);
        crossMineLocalUser.setAttackCount(crossMineLocalUser.getAttackCount() + 1);
        crossMineLocalUser.setAttackTime(Time.nowLong());
        crossMineLocalUser.setAttackUUID(UUID.randomUUID().toString());
        this.update(crossMineLocalUser);
        CommonResponse.getUpdate(user.getId()).mineBuyAttackCount = crossMineLocalUser.getBuyCount();
        CommonResponse.getUpdate(user.getId()).mineFreeAttackCount = crossMineLocalUser.getFreeAttackCount(CrossMineGlobalConf.instance.getFreeAttackCount());
        if (user.hasAlliance()) {
            this.needUpdateAlliances.add(user.getAllianceId());
        }
        return crossMineLocalUser;
    }

    public void createMsgLog(long userId, String msgUUID, int action, long responseTime, Long requestSendMessageTime) {
        CrossMineLocalMsgLog log = new CrossMineLocalMsgLog();
        log.setMsgType(action);
        log.setMsgUUID(msgUUID);
        log.setResponseTime(responseTime);
        log.setUserId(userId);
        if (requestSendMessageTime != null) {
            int costTime = (int) (Time.nowLong() - requestSendMessageTime);
            log.setCostTime(costTime);
        } else {
            log.setCostTime(0);
        }
        this.create(log);
    }

    public boolean hasMsgLog(String msgUUID) {
        return this.getStorageManager().getDbTool().getJdbcTemplate()
                .queryForInt("select count(*) from " + CrossMineLocalMsgLog.EntryTableName + " where msg_uuid=?", new Object[] { msgUUID }) >= 1;
    }

    public void checkAttackUUID(long userId, String msgUUID) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        CrossMineLocalUser crossMineLocalUser = getAndRefreshCrossMineLocalUser(user);
        if (StringUtils.equals(msgUUID, crossMineLocalUser.getAttackUUID())) {
            //这个表示游戏服务器发消息给中心服务器以后，在规定事件里面没有得到答复，需要重置玩家的攻击次数
            recoverAttackCount("check event", userId, msgUUID, crossMineLocalUser, true);
        }

    }

    private void recoverAttackCount(String methodName, long userId, String msgUUID, CrossMineLocalUser crossMineLocalUser, boolean needCheckErrorRecoverCount) {
        if (crossMineLocalUser.getErrorRecoverCount() < CrossMineLocalUser.MAX_ERROR_RECOVER_COUNT || !needCheckErrorRecoverCount) {
            if (crossMineLocalUser.getAttackCount() <= 0) {
                LoggerService.error("crossmine check attack UUID, attack count is zero!method={}, user={}, uuid={}", methodName, userId, msgUUID);
            } else {
                crossMineLocalUser.setAttackCount(crossMineLocalUser.getAttackCount() - 1);
                if (needCheckErrorRecoverCount) {
                    crossMineLocalUser.setErrorRecoverCount(crossMineLocalUser.getErrorRecoverCount() + 1);
                }
            }
            crossMineLocalUser.setAttackTime(0L);
            crossMineLocalUser.setAttackUUID(null);
            this.update(crossMineLocalUser);
            CommonResponse.getUpdate(userId).mineBuyAttackCount = crossMineLocalUser.getBuyCount();
            CommonResponse.getUpdate(userId).mineFreeAttackCount = crossMineLocalUser
                    .getFreeAttackCount(CrossMineGlobalConf.instance.getFreeAttackCount());
            CommonResponse.getUpdate(userId).mineRemind = CrossMineLocalService.instance.computeMineRemindStatus(userId);
            LoggerService.error(
                    "crossmine check attack UUID, recover attack count!method={}, user={}, attackCount={}, errorrecovercount={}, needCheckErrorRecoverCount={}",
                    methodName, userId, crossMineLocalUser.getAttackCount(), crossMineLocalUser.getErrorRecoverCount(), needCheckErrorRecoverCount);
        } else {
            LoggerService.error(
                    "crossmine check attack UUID, max recover count!method={}, user={}, errorRecovercount={}, uuid={}, needCheckErrorRecoverCount={}",
                    methodName, userId, crossMineLocalUser.getErrorRecoverCount(), msgUUID, needCheckErrorRecoverCount);
            crossMineLocalUser.setAttackTime(0L);
            crossMineLocalUser.setAttackUUID(null);
            this.update(crossMineLocalUser);
        }
    }

    public void updateCrossMineUserBase(long userId) {
        JdbcDBTool writeDbTool = this.storageManager.getWriteCrossMineDbTool();
        JdbcDBTool readDbTool = this.storageManager.getReadCrossMineDbTool();
        if (writeDbTool == null || readDbTool == null) {
            return;
        }
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser != null && worldUser.isLocalUser()) {
            long now = Time.nowLong();
            CrossMineServerUserBase userBase = new CrossMineServerUserBase();
            userBase.setUserId(userId);
            userBase.setName(worldUser.getName());
            userBase.setAllianceId(worldUser.getAllianceId());
            userBase.setCusIcon(worldUser.getCustomIcon());
            userBase.setSysIcon(worldUser.getSystemIcon());
            userBase.setServerId(worldUser.getFromServerId());
            userBase.setUpdateTime(now);
            userBase.setCityLevel(worldUser.getCityLevel());
            if (readDbTool.get(CrossMineServerUserBase.class, userId) != null) {
                writeDbTool.update(userBase);
            } else {
                writeDbTool.save(userBase);
            }

        }
    }

    public void updateCrossMineUserEffect(long userId) {
        JdbcDBTool writeDbTool = this.storageManager.getWriteCrossMineDbTool();
        JdbcDBTool readDbTool = this.storageManager.getReadCrossMineDbTool();
        if (writeDbTool == null || readDbTool == null) {
            return;
        }
        CrossMineServerUserEffect userEffect = new CrossMineServerUserEffect();
        userEffect.setUserId(userId);
        userEffect.setEffects(BattleService.instance.getCrossMineBattleEffects(userId));
        if (readDbTool.get(CrossMineServerUserEffect.class, userId) != null) {
            writeDbTool.update(userEffect);
        } else {
            writeDbTool.save(userEffect);
        }
    }

    public void updateCrossMineAlliance(long allianceId) {
        JdbcDBTool writeDbTool = this.storageManager.getWriteCrossMineDbTool();
        JdbcDBTool readDbTool = this.storageManager.getReadCrossMineDbTool();
        if (writeDbTool == null || readDbTool == null) {
            return;
        }
        CrossMineServerAlliance alliance = new CrossMineServerAlliance();
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        if (worldAlliance != null) {
            alliance.setAllianceId(worldAlliance.getId());
            alliance.setName(worldAlliance.getName());
            alliance.setShortName(worldAlliance.getShortName());
            alliance.setServerId(worldAlliance.getFromServerId());
            alliance.setUpdateTime(Time.nowLong());
            if (readDbTool.get(CrossMineServerAlliance.class, allianceId) != null) {
                writeDbTool.update(alliance);
            } else {
                writeDbTool.save(alliance);
            }
        }
    }

    public void processOccupyResponse(RPCOccupyMineNode.Response response) {
        if (StringUtils.isEmpty(response.msgUUID)) {
            LoggerService.error("find occupy response with no UUID!message={}", response.toString());
            return;
        } else if (this.hasMsgLog(response.msgUUID)) {
            this.setCrossMineServerResponseTime(response.msgUUID);
            LoggerService.debug("find duplicate message! uuid={}", response.msgUUID);
            return;
        }

        UserInfo user = AccountService.instance.getUserInfo(response.userId);
        CrossMineLocalUser localUser = this.getAndRefreshCrossMineLocalUser(user);

        if (response.isDefenderMessage()) {
            if (response.battleResult == CrossMineBattleResult.AttackWin.id()) {
                localUser.setMineNodeId(0);
                this.update(localUser);
                CommonResponse.getUpdate(user.getId()).mineRemind = CrossMineLocalService.instance.computeMineRemindStatus(user.getId());
                BattleData battle = response.battle;
                long attackerUserId = battle.attacker;
                ViewUserSimple attacker = battle.users.get(attackerUserId);
                String str = "#" + attacker.serverId + " " + attacker.name; 
                OfflineMsgService.instance.recordCrossMineMessage(user.getId(), NoticeType.crossMineOccupy, str);
            }
        } else {
            if (StringUtils.equals(localUser.getAttackUUID(), response.msgUUID)) {
                localUser.setAttackTime(0);
                localUser.setAttackUUID(null);
                if (response.battleResult == CrossMineBattleResult.AttackWin.id()) {
                    localUser.setMineNodeId(response.node.id);
                    ViewCrossMineNode node = response.node;
                    if (response.robResource > 0) {
                        RewardService.getInstance().giveReward(user, GlobalType.itemMagicCrystal.id(), response.robResource);
                        LoggerService.debug("user {} occupy and rob {} mine ore from node {}", response.userId, response.robResource, response.node.id);
                    }
                    if (response.battle == null) {
                        Mails.sendCrossMineOccupyEmptyMail(user.getId(), node.id, node.level);
                    }

                } else if (response.battleResult == CrossMineBattleResult.BattleFailed.id()) {
                    recoverAttackCount("occupy mine", user.getId(), response.msgUUID, localUser, false);
                }
                this.update(localUser);
                CommonResponse.getUpdate(user.getId()).mineRemind = CrossMineLocalService.instance.computeMineRemindStatus(user.getId());
            }
        }

        if (response.battle != null) {
            sendCrossMineBattleMail(response.userId, MailType.CrossMineOccupyBattle, response.battleResult == CrossMineBattleResult.AttackWin.id(),
                    response.robResource, response.attackPreNodeId, response.node.id, response.battle);
        }
        this.createMsgLog(user.getId(), response.msgUUID, response.getAction(), Time.nowLong(), response.requestSendTimestamp);
        this.setCrossMineServerResponseTime(response.msgUUID);
    }

    private void setCrossMineServerResponseTime(String msgUUID) {
        JdbcDBTool writeCrossMineDbTool = this.getStorageManager().getWriteCrossMineDbTool();
        if (writeCrossMineDbTool == null) {
            LoggerService.error("cross mine db tools not config! ", new RuntimeException());
            return;
        }
        writeCrossMineDbTool.executeUpdate("update " + CrossMineServerMsgLog.EntryTableName + " set status=1, response_time=? where msg_uuid=? and status=0",
                new Object[] { Time.nowLong(), msgUUID });
    }

    public void processRobMineNodeResponse(RPCRobMineNode.Response response) {
        if (StringUtils.isEmpty(response.msgUUID)) {
            LoggerService.error("find rob response with no UUID!message={}", response.toString());
            return;
        } else if (this.hasMsgLog(response.msgUUID)) {
            this.setCrossMineServerResponseTime(response.msgUUID);
            LoggerService.debug("find duplicate message! uuid={}", response.msgUUID);
            return;
        }

        UserInfo user = AccountService.instance.getUserInfo(response.userId);
        CrossMineLocalUser localUser = this.getAndRefreshCrossMineLocalUser(user);

        if (!response.isDefenderMessage()) {
            if (StringUtils.equals(localUser.getAttackUUID(), response.msgUUID)) {
                localUser.setAttackTime(0);
                localUser.setAttackUUID(null);
                this.update(localUser);
                if (response.battleResult == CrossMineBattleResult.AttackWin.id()) {
                    if (response.robResource > 0) {
                        RewardService.getInstance().giveReward(user, GlobalType.itemMagicCrystal.id(), response.robResource);
                        LoggerService.debug("user {} rob {} mine ore from node {}", response.userId, response.robResource, response.node.id);
                    }
                } else if (response.battleResult == CrossMineBattleResult.BattleFailed.id()) {
                    recoverAttackCount("rob mine", user.getId(), response.msgUUID, localUser, false);
                }
            }
        } else {
            if (response.battleResult == CrossMineBattleResult.AttackWin.id()) {
                BattleData battle = response.battle;
                long attackerUserId = battle.attacker;
                ViewUserSimple attacker = battle.users.get(attackerUserId);
                String str = "#" + attacker.serverId + " " + attacker.name; 
                OfflineMsgService.instance.recordCrossMineMessage(user.getId(), NoticeType.crossMineRobed, str);
            }
        }

        if (response.battle != null) {
            sendCrossMineBattleMail(response.userId, MailType.CrossMineRobBattle, response.battleResult == CrossMineBattleResult.AttackWin.id(),
                    response.robResource, response.attackPreNodeId, response.node.id, response.battle);
        }

        this.createMsgLog(user.getId(), response.msgUUID, response.getAction(), Time.nowLong(), response.requestSendTimestamp);
        this.setCrossMineServerResponseTime(response.msgUUID);
    }
    
    private Map<Long, Map<Integer, Integer>> computeDeathSoldierMap(Map<Long, Map<Integer, List<Double>>> scores) {
        Map<Long, Map<Integer, Integer>> r = Maps.newHashMap();
        for (Entry<Long, Map<Integer, List<Double>>> entry : scores.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, Integer> gidAndLoss = Maps.newHashMap();
            for (Entry<Integer, List<Double>> gidAndStats : entry.getValue().entrySet()) {
                int gid = gidAndStats.getKey();
                //加一个很小的数值主要是处理数值精度问题，例如用户有100个士兵，损失可能是100.0000000000001，经过ceil有可能得到101
                int loss = (int) Math.ceil(gidAndStats.getValue().get(1) - 0.000001f);
                if (GlobalType.isTitan(gid) || GlobalType.isFighter(gid)) {
                    loss = 0;
                }
                gidAndLoss.put(gid, loss);
            }
            r.put(userId, gidAndLoss);
        }
        return r;
    }
    
    private Map<Long, Map<Integer, Integer>> computeKillSoldierMap(Map<Long, Map<Integer, List<Double>>> scores, int index) {
        Map<Long, Map<Integer, Integer>> killMap = Maps.newHashMap();
        for (Entry<Long, Map<Integer, List<Double>>> entry : scores.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, List<Double>> scoresMap = entry.getValue();
            Map<Integer, Integer> killedScores = new HashMap<Integer, Integer>();
            for (Entry<Integer, List<Double>> scoreItem : scoresMap.entrySet()) {
                Integer score = scoreItem.getValue().get(index).intValue();
                killedScores.put(scoreItem.getKey(), score);
            }
            killMap.put(userId, killedScores);
        }
        return killMap;
    }
    
    private void computeTotalKill(Set<Long> attackers, Map<Long, Map<Integer, Integer>> statMap, int[] totalKills) {
        for (Entry<Long, Map<Integer, Integer>> entry : statMap.entrySet()) {
            Long userId = entry.getKey();
            if (attackers.contains(userId)) {
                for (int count : entry.getValue().values()) {
                    totalKills[0] += count;
                }
            } else {
                for (int count : entry.getValue().values()) {
                    totalKills[1] += count;
                }
            }
        }
    }
    
    private void computeTotalLoss(Set<Long> attackers, Map<Long, Map<Integer, Integer>> statMap, int[] totalKills) {
        for (Entry<Long, Map<Integer, Integer>> entry : statMap.entrySet()) {
            Long userId = entry.getKey();
            if (attackers.contains(userId)) {
                totalKills[0] += WarriorConfManager.getInstance().getWarriorCount(entry.getValue());
            } else {
                totalKills[1] += WarriorConfManager.getInstance().getWarriorCount(entry.getValue());
            }
        }
    }
    
    private void computeTotalLossPop(Set<Long> attackers, Map<Long, Map<Integer, Integer>> statMap, int[] totalKills) {
        for (Entry<Long, Map<Integer, Integer>> entry : statMap.entrySet()) {
            Long userId = entry.getKey();
            if (attackers.contains(userId)) {
                totalKills[0] += WarriorConfManager.getInstance().getWarriorPopulation(entry.getValue());
            } else {
                totalKills[1] += WarriorConfManager.getInstance().getWarriorPopulation(entry.getValue());
            }
        }
    }
    
    private void adjustKilledSoldierMap(Map<Long, Map<Integer, Integer>> killMap, Set<Long> attackers, int attackerTotalKill, int defenderTotalKill,
            int attackerFinalTotalKill, int defenderFinalTotalKill) {
        float attackerKillRate = attackerTotalKill == 0 ? 0 : ((float) attackerFinalTotalKill) / attackerTotalKill;
        float defenderKillRate = defenderTotalKill == 0 ? 0 : ((float) defenderFinalTotalKill) / defenderTotalKill;

        Entry<Integer, Integer> firstAttackSoldierItem = null;
        Entry<Integer, Integer> firstDefenceSoldierItem = null;
        int remainAttackerKill = attackerFinalTotalKill;
        int remainDefencerKill = defenderFinalTotalKill;
        for (Entry<Long, Map<Integer, Integer>> entry : killMap.entrySet()) {
            long userId = entry.getKey();
            boolean isAttacker = attackers.contains(userId);
            for (Entry<Integer, Integer> soldierItem : entry.getValue().entrySet()) {
                if (isAttacker) {
                    int newValue = Math.round(soldierItem.getValue() * attackerKillRate);
                    if (newValue > remainAttackerKill) {
                        newValue = remainAttackerKill;
                    }
                    soldierItem.setValue(newValue);
                    remainAttackerKill -= newValue;

                    if (firstAttackSoldierItem == null) {
                        firstAttackSoldierItem = soldierItem;
                    }
                } else {
                    int newValue = Math.round(soldierItem.getValue() * defenderKillRate);
                    if (newValue > remainDefencerKill) {
                        newValue = remainDefencerKill;
                    }
                    soldierItem.setValue(newValue);
                    remainDefencerKill -= newValue;

                    if (firstDefenceSoldierItem == null) {
                        firstDefenceSoldierItem = soldierItem;
                    }
                }
            }
        }
        if (firstAttackSoldierItem != null && remainAttackerKill > 0) {
            firstAttackSoldierItem.setValue(firstAttackSoldierItem.getValue() + remainAttackerKill);
        }

        if (firstDefenceSoldierItem != null && remainDefencerKill > 0) {
            firstDefenceSoldierItem.setValue(firstDefenceSoldierItem.getValue() + remainDefencerKill);
        }
    }
    
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersInBattle(Map<Long, Map<Integer, List<Double>>> scores, Set<Long> attackers, Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        Map<Long, Map<Integer, Integer>> killMap = computeKillSoldierMap(scores, 0);
        int attackerTotalKill = 0;
        int defenderTotalKill = 0;
        {
            int[] totalKills = new int[2];
            computeTotalKill(attackers, killMap, totalKills);
            attackerTotalKill = totalKills[0];
            defenderTotalKill = totalKills[1];
        }

        int attackerFinalTotalKill = 0;
        int defenderFinalTotalKill = 0;
        {
            int[] totalKills = new int[2];
            computeTotalLoss(attackers, deathSoliderMap, totalKills);
            attackerFinalTotalKill = totalKills[1];
            defenderFinalTotalKill = totalKills[0];
        }
        
        adjustKilledSoldierMap(killMap, attackers, attackerTotalKill, defenderTotalKill, attackerFinalTotalKill, defenderFinalTotalKill);
        return killMap;
    }

    // 战斗引擎算出来的杀兵数和战斗结果算出来的杀兵数是不一致的，一个是真实的杀兵，一个是要算拆损存活的，所以用一个比值重算一遍
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersPopInBattle(Map<Long, Map<Integer, List<Double>>> scores, Set<Long> attackers,
            Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        Map<Long, Map<Integer, Integer>> killMap = computeKillSoldierMap(scores, 2);
        int attackerTotalKill = 0;
        int defenderTotalKill = 0;
        {
            int[] totalKills = new int[2];
            computeTotalKill(attackers, killMap, totalKills);
            attackerTotalKill = totalKills[0];
            defenderTotalKill = totalKills[1];
        }

        int attackerFinalTotalKill = 0;
        int defenderFinalTotalKill = 0;
        {
            int[] totalKills = new int[2];
            computeTotalLossPop(attackers, deathSoliderMap, totalKills);
            attackerFinalTotalKill = totalKills[1];
            defenderFinalTotalKill = totalKills[0];
        }

        adjustKilledSoldierMap(killMap, attackers, attackerTotalKill, defenderTotalKill, attackerFinalTotalKill, defenderFinalTotalKill);
        return killMap;
    }
    

    private void sendCrossMineBattleMail(long userId, MailType mailType, boolean attackWin, int robResource, long attackerPreNodeId, long defenderPreNodeId,
            BattleData battle) {
        int nowInt = Time.nowInt();
        BattleReport report = BattleResultService.instance.createBattleReport(defenderPreNodeId, nowInt, nowInt, battle);
        long attackerUserId = battle.attacker;
        long defenderUserId = battle.defender;
        
        Map<Long, Map<Integer, Integer>> deathSoldierMap = computeDeathSoldierMap(battle.scores);
        Map<Long, Map<Integer, Integer>> killSoldierMap = processKilledSoldiersInBattle(battle.scores, Sets.newHashSet(attackerUserId), deathSoldierMap);
        Map<Long, Map<Integer, Integer>> killSoldierPopMap = processKilledSoldiersPopInBattle(battle.scores, Sets.newHashSet(attackerUserId), deathSoldierMap);
        LoggerService.debug("scores", battle.scores);
        LoggerService.debug("deathSoldierMap {}", deathSoldierMap);
        LoggerService.debug("killSoldierMap {}", killSoldierMap);
        LoggerService.debug("killSoldierPopMap {}", killSoldierPopMap);
        
        PvpUser attacker = createPvpUser(attackerUserId, battle.users.get(attackerUserId), battle.marchingTroops, deathSoldierMap.get(attackerUserId), killSoldierMap.get(attackerUserId), killSoldierPopMap.get(attackerUserId));
        Assertion.isTrue(attacker != null, "something wrong with user=%d, battledata=%s", attackerUserId, battle.toString());

        PvpUser defender = createPvpUser(defenderUserId, battle.users.get(defenderUserId), battle.marchingTroops, deathSoldierMap.get(defenderUserId), killSoldierMap.get(defenderUserId), killSoldierPopMap.get(defenderUserId));
        Assertion.isTrue(defender != null, "something wrong with user=%d, battledata=%s", defenderUserId, battle.toString());

        Mails.sendCrossMineBattleMail(userId, mailType, attackWin, report.getId(), robResource, attackerPreNodeId, attacker, defenderPreNodeId, defender);
    }

    private PvpUser createPvpUser(long userId, ViewUserSimple viewUserSimple, List<BattleTroopData> marchingTroops, Map<Integer, Integer> death, Map<Integer, Integer> kill, Map<Integer, Integer> killPop) {
        BattleTroopData troopData = null;
        for (BattleTroopData t : marchingTroops) {
            if (t.userId.longValue() == userId) {
                troopData = t;
            }
        }
        if (troopData == null) {
            return null;
        }
        PvpUser pvpUser = new PvpUser();
        pvpUser.setUserId(userId);
        pvpUser.setUserName(viewUserSimple.name);
        pvpUser.setUserSysIcon(viewUserSimple.icon);
        pvpUser.setUserCusIcon(viewUserSimple.customIcon != null ? viewUserSimple.customIcon.longValue() : 0);
        pvpUser.setAllianceId(viewUserSimple.allianceId);
        if (viewUserSimple.armySourceId > 0) {
            pvpUser.setAllianceId(viewUserSimple.armySourceId); // 战斗引擎中armySourceId是存的联盟id，这里特殊处理一下
        }
        if (pvpUser.getAllianceId() != null && pvpUser.getAllianceId() > 0) {
            pvpUser.setAllianceShortName(viewUserSimple.allianceShortName);
            pvpUser.setAllianceFullName(viewUserSimple.allianceFullName);
        }
        pvpUser.setTechs(troopData.userView.battleTechs);
        pvpUser.setTitanBattleInfo(troopData.userView.titanBattleInfo);
        pvpUser.setTitanSkinInfo(troopData.userView.titanSkinInfo);
        pvpUser.setFightBattleInfo(troopData.userView.fighterBattleInfo);

        //这个是一个很特殊的实现，由于这个战斗用的都是镜像兵种，我们假设双方都没有任何损失
        Map<Integer, Integer> soldiersMap = new TreeMap<Integer, Integer>();
        for (BattleTroopWarriorData warriorData : troopData.warriors) {
            for (Entry<Integer, Double> entry : warriorData.soldiers.entrySet()) {
                int gid = entry.getKey();
                int count = entry.getValue().intValue();
                Integer oldCount = soldiersMap.get(gid);
                soldiersMap.put(gid, oldCount == null ? count : count + oldCount);
            }
        }
        Map<Integer, Integer> survival = GameUtility.dec(soldiersMap, death);
        pvpUser.setSurvivals(survival);
        if (viewUserSimple.serverId != null) {
            pvpUser.setServerId(viewUserSimple.serverId);
        }
        pvpUser.addDeath(death);;
        pvpUser.addKill(kill);
        pvpUser.addKillPop(killPop);
        return pvpUser;
    }

    public void processHarvestMineNodeResponse(long userId, long nodeId, int level, int harvestResource, int farmTime, boolean needRefreshMineNode,
            RPCHarvestMineNode.Response response) {
        if (StringUtils.isEmpty(response.msgUUID)) {
            LoggerService.error("find harvest response with no UUID!message={}", response.toString());
        } else if (this.hasMsgLog(response.msgUUID)) {
            this.setCrossMineServerResponseTime(response.msgUUID);
            LoggerService.debug("find duplicate message! uuid={}", response.msgUUID);
            return;
        }

        UserInfo user = AccountService.instance.getUserInfo(userId);

        RewardService.getInstance().giveReward(user, GlobalType.itemMagicCrystal.id(), harvestResource);
        Mails.sendCrossMineFarmMail(userId, nodeId, level, harvestResource, farmTime);

        if (needRefreshMineNode) {
            CrossMineLocalUser localUser = this.getAndRefreshCrossMineLocalUser(user);
            localUser.setMineNodeId(0);
            this.update(localUser);
            CommonResponse.getUpdate(userId).mineRemind = CrossMineLocalService.instance.computeMineRemindStatus(userId);
        }

        if (!StringUtils.isEmpty(response.msgUUID)) {
            this.createMsgLog(user.getId(), response.msgUUID, response.getAction(), Time.nowLong(), response.requestSendTimestamp);
            this.setCrossMineServerResponseTime(response.msgUUID);
        }
    }

    /**
     * 检查错误消息的UUID,做相关设置处理
     * 
     * @param error
     * @param msgUUID
     * @return
     */
    public boolean processErrorMsg(long userId, int action, int error, String msgUUID) {
        if (StringUtils.isEmpty(msgUUID)) {
            return true;
        } else if (this.hasMsgLog(msgUUID)) {
            this.setCrossMineServerResponseTime(msgUUID);
            LoggerService.debug("find duplicate error message! uuid={}, error={}, user={}", msgUUID, error, userId);
            return false;
        }

        UserInfo user = AccountService.instance.getUserInfo(userId);
        CrossMineLocalUser localUser = this.getAndRefreshCrossMineLocalUser(user);
        if (StringUtils.equals(localUser.getAttackUUID(), msgUUID)) {
            this.recoverAttackCount("error msg", userId, msgUUID, localUser, false);
        }
        this.createMsgLog(user.getId(), msgUUID, action, Time.nowLong(), null);
        return true;
    }

    public boolean computeMineRemindStatus(long userId) {
        if (!CrossMineDataManager.instance.isServerOpen()) {
            return false;
        }
        CrossMineLocalUser crossMineLocalUser = CrossMineLocalService.instance.getCrossMineLocalUser(userId);

        if (crossMineLocalUser == null || crossMineLocalUser.getMineNodeId() != 0) {
            return false;
        } else {
            int mineBuyAttackCount = crossMineLocalUser.getBuyCount();
            int mineFreeAttackCount = crossMineLocalUser.getFreeAttackCount(CrossMineGlobalConf.instance.getFreeAttackCount());
            return mineFreeAttackCount > 0 || mineBuyAttackCount < CrossMineGlobalConf.instance.getBuyCosts().size();
        }
    }

    @SuppressWarnings("unchecked")
    public List<Long> findAllCrossMineUserIds() {
        return (List<Long>) this.storageManager.getDbTool().getJdbcTemplate().queryForList("select user_id from " + CrossMineLocalUser.EntryTableName,
                new Object[] {}, Long.class);
    }
}
