package com.camelgames.expeditionwarserver.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.SpyResult;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.Segment;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.ReinforceUser;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.SpyLimitConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncReturnItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.expeditionwarserver.GameStorageManager;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarArmy;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarFighter;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTitan;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.rpc.ExpeditionCommonResponse;
import com.camelgames.expeditionwarserver.schedule.ExpeditionFinishMarchEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionScheduleEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionScheduleEventManager;
import com.camelgames.expeditionwarserver.service.battle.ExpeditionBattleService;
import com.camelgames.expeditionwarserver.world.ExpeditionAllianceBattleManager;
import com.camelgames.expeditionwarserver.world.ExpeditionBattle;
import com.camelgames.expeditionwarserver.world.ExpeditionCityNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeTroopManager;
import com.camelgames.expeditionwarserver.world.ExpeditionMarchingTroop;
import com.camelgames.expeditionwarserver.world.ExpeditionMarchingTroopManager;
import com.camelgames.expeditionwarserver.world.ExpeditionMineNode;
import com.camelgames.expeditionwarserver.world.ExpeditionTowerManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionAlliance;
import com.camelgames.expeditionwarserver.world.WorldExpeditionAllianceManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionBattleManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMapManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessageManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class ExpeditionTroopService {

    public static ExpeditionTroopService instance;

    public GameStorageManager storageManager;

    public ExpeditionTroopService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public List<ExpeditionWarTroop> getTroopInfoListByWarId(long warId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + ExpeditionWarTroop.EntryName + " where war_id=" + warId, ExpeditionWarTroop.class,
                new Object[] {});
    }

    public List<ExpeditionWarTroop> getTroopInfoList(long userId) {
        List<ExpeditionWarTroop> ret = Lists.newArrayList();
        if (userId != UserInfo.NPC_USER) {
            WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
            List<ExpeditionWarTroop> troops = storageManager.query(ExpeditionWarTroop.class, userId);
            for (ExpeditionWarTroop troop : troops) {
                if (troop.getWarId() == user.getJoinWarId()) {
                    ret.add(troop);
                }
            }
        }
        return ret;
    }

    public Map<Long, ReinforceUser> getReinforceUserViewList(long nodeId, long warId) {
        Map<Long, ReinforceUser> reinforceUser = Maps.newHashMap();
        for (ExpeditionWarTroop troop : ExpeditionTroopService.instance.getDefendTroopList(nodeId, warId)) {
            ReinforceUser tempUser = new ReinforceUser();
            WorldExpeditionUser worldUser = WorldExpeditionUserManager.getInstance().getUserRead(troop.getUserId());
            tempUser.setUserId(worldUser.getId());
            tempUser.setName(worldUser.getName());
            tempUser.setLevel(worldUser.getUserLevel());
            tempUser.setCustomIcon(worldUser.getCustomIcon());
            tempUser.setSystemIcon(worldUser.getSystemIcon());
            tempUser.setSoliders(troop.getSoldiers());
            if (ExpeditionPetService.instance.soldiersConstainsPet(troop.getSoldiers())) {
                tempUser.setPet(ExpeditionPetService.instance.getSpyPetList(troop.getUserId()));
                // TODO
                // tempUser.setPetSkills(PetService.instance.getSpyPetSkillList(troop.getUserId()));
                tempUser.setPetName(ExpeditionPetService.instance.getSpyPetName(troop.getUserId()));
            }
            // TODO
            List<Integer> badgeBuffs = Lists.newArrayList();
            tempUser.setBadgeBuffs(badgeBuffs);
            tempUser.setFullData(1);
            tempUser.setCityLevel(worldUser.getCityLevel());
//            tempUser.setIconBox(worldUser.getIconBox());
//            tempUser.setMagics(worldUser.getMagics());
//            tempUser.setArtifacts(worldUser.getArtifacts());
//            tempUser.setStatues(worldUser.getStatues());
            reinforceUser.put(worldUser.getId(), tempUser);
        }
        return reinforceUser;
    }

    public List<ExpeditionWarTroop> getDefendTroopList(long nodeId, long warId) {
        ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
        List<ExpeditionWarTroop> ret = new ArrayList<ExpeditionWarTroop>();
        for (Entry<Long, Long> entry : node.getDefendTroops().entrySet()) {
            ExpeditionWarTroop troop = ExpeditionTroopService.instance.getTroopInfo(entry.getKey());
            if (troop != null) {
                ret.add(troop);
            } else {
                LoggerService.error("not found defend user {} troop {} in {}", entry.getValue(), entry.getKey(), nodeId);
                ExpeditionMapNodeTroopManager.removeDefendingTroop(node.getId(), node.getWarId(), entry.getKey());
            }
        }
        return ret;
    }

    public List<ExpeditionWarTroop> getMarchingTroopList(long nodeId, long warId) {
        ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
        List<ExpeditionWarTroop> ret = new ArrayList<ExpeditionWarTroop>();
        for (Entry<Long, Long> entry : node.getMarchingTroops().entrySet()) {
            ExpeditionWarTroop troop = ExpeditionTroopService.instance.getTroopInfo(entry.getKey());
            if (troop != null) {
                ret.add(troop);
            } else {
                LoggerService.error("not found marching troop {] {} in {}", entry.getValue(), entry.getKey(), nodeId);
                ExpeditionMapNodeTroopManager.removeMarchingTroop(node.getId(), node.getWarId(), entry.getKey());
            }
        }
        return ret;
    }

    public ExpeditionWarTroop getTroopInfo(long troopId) {
        ExpeditionWarTroop troop = storageManager.get(ExpeditionWarTroop.class, troopId);
        if (troop == null) {
            LoggerService.debug("troop not found {}", troopId);
        }
        return troop;
    }

    public List<ExpeditionWarTroop> getReinforceTroops(long uid) {
        List<ExpeditionWarTroop> list = getTroopInfoList(uid);
        List<ExpeditionWarTroop> result = new ArrayList<ExpeditionWarTroop>();
        for (ExpeditionWarTroop t : list) {
            if (t.getMarchType() == MarchType.reinforce) {
                result.add(t);
            }
        }

        return result;
    }

    public void delete(ExpeditionWarTroop troopInfo) {
        StackTraceElement[] traceElements = new RuntimeException().getStackTrace();
        LoggerService.debug("remove troopInfo {}, user {}, when {} {} {} {}", new Object[] { troopInfo.getId(), troopInfo.getUserId(), traceElements[0].toString(), traceElements[1].toString(),
                traceElements[2].toString(), traceElements[3].toString() });
        storageManager.delete(troopInfo);
        ExpeditionCommonResponse.addDeleteView(troopInfo.getUserId(), ViewTroop.class, troopInfo.getId());
    }

    public void update(ExpeditionWarTroop troopInfo) {
        storageManager.update(troopInfo);
        ExpeditionCommonResponse.addUpdateView(troopInfo.getUserId(), ExpeditionViewService.instance.createTroopView(troopInfo));
        if (troopInfo.isRallyLeader()) {
            for (ExpeditionWarTroop partnerTroop : ExpeditionRallyService.instance.getPartnerTroops(troopInfo)) {
                if (troopInfo.getStatus() == partnerTroop.getStatus()) {
                    ExpeditionCommonResponse.addUpdateView(partnerTroop.getUserId(), ExpeditionViewService.instance.createRallyTroopView(troopInfo));
                }
            }
        }
    }

    public void create(ExpeditionWarTroop troopInfo) {
        storageManager.create(troopInfo);
        ExpeditionCommonResponse.addCreateView(troopInfo.getUserId(), ExpeditionViewService.instance.createTroopView(troopInfo));
    }

    public int getMarchTime(ExpeditionWarTroop troopInfo, ExpeditionMapNode fromNode, ExpeditionMapNode targetNode) {
        double distance = ExpeditionMapNode.distance(fromNode, targetNode);
        Segment segment = ExpeditionMapNode.getSegment(fromNode, targetNode);

        double blacklandDistance = segment.getIntersectDistance(WorldExpeditionMapManager.instance.getBlacklandRect());
        int marchTime = (int) ((10 + Math.ceil((distance - blacklandDistance) / troopInfo.getMarchSpeed() + blacklandDistance / (GlobalConf.instance.getExpeditionWarBlacklandSpeedRate() * troopInfo
                .getMarchSpeed()))) * Time.Second);
        LoggerService.debug("marchTime {} distance {} blacklandDistance {}", marchTime, distance, blacklandDistance);

        return marchTime;
    }

    public void startTroop(ExpeditionWarTroop troopInfo) {
        ExpeditionMarchingTroop marchingTroop = ExpeditionMarchingTroopManager.getInstance(troopInfo.getWarId()).getTroopWrite(troopInfo.getId());
        boolean create = marchingTroop == null;
        if (create) {
            marchingTroop = new ExpeditionMarchingTroop(troopInfo.getId(), troopInfo.getWarId());
        } else if (marchingTroop.isDeleted()) {
            marchingTroop.recreate();
        }

        marchingTroop.setEndMarchTime(troopInfo.getEndMarchTime());
        marchingTroop.setFrom(troopInfo.getFromNodeId());
        marchingTroop.setUserId(troopInfo.getUserId());
        marchingTroop.setMarchTime(troopInfo.getMarchTime());
        marchingTroop.setTo(troopInfo.getToNodeId());
        marchingTroop.setMarchType(troopInfo.getMarchType());
        marchingTroop.setFormationData(troopInfo.getFormationData());
        marchingTroop.setPower(troopInfo.getPower());
        marchingTroop.setWithdrawing(ExpeditionTroopService.instance.isWithdraw(troopInfo));
        marchingTroop.genBlacklandIntersection();
        marchingTroop.setLastSpeedUpTime(0);
        marchingTroop.setSpeedUpCount(0);
        marchingTroop.setFighterAdvanceLevel(ExpeditionFighterService.instance.getFighterAdvanceLevel(troopInfo.getUserId(), troopInfo.getFighterId()));
        marchingTroop.setFighterSkinGid(ExpeditionFighterService.instance.getFighterSkinGid(troopInfo.getUserId(), troopInfo.getFighterId()));
        if (create) {
            marchingTroop.create();
        } else {
            marchingTroop.update();
        }
        addMarchingTroopInNode(marchingTroop);
        LoggerService.debug("troopInfo.getTimeLeft()=" + troopInfo.getTimeLeft());
        if (troopInfo.getTimeLeft() > 0) {
            ExpeditionScheduleEventManager.instance.submit(new ExpeditionFinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.getTimeLeft(), troopInfo
                    .getWarId()));
        } else {
            new ExpeditionFinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.getTimeLeft(), troopInfo.getWarId()).exec();
        }
    }

    public ExpeditionWarTroop startMarch(ExpeditionUserInfo userInfo, Map<Integer, Integer> soldiers, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource, float marchSpeed, int power, int troopPowerLimit) {
        return startMarch(userInfo, soldiers, null, targetNodeId, marchType, resource, marchSpeed, power, troopPowerLimit,null);
    }

    public ExpeditionWarTroop startMarch(ExpeditionUserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource, float marchSpeed, int power, int troopPowerLimit,List<Integer> itemGids) {
        if (marchType == MarchType.spy) {
            soldiers = null;
        }
        checkFighterCount(userInfo, soldiers, fighterId);
        ExpeditionWarNodeCity army = ExpeditionCityNodeService.instance.getCity(userInfo.getId());
        ExpeditionWarTroop troopInfo = ExpeditionArmyService.instance.createTroop(userInfo, soldiers, fighterId, marchSpeed, power, troopPowerLimit,itemGids);
        return startMarch(troopInfo, army.getNodeId(), targetNodeId, marchType, resource);
    }

    public ExpeditionWarTroop startMarch(ExpeditionWarTroop troopInfo, long fromNodeId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource) {
        return startMarch(troopInfo, fromNodeId, targetNodeId, marchType, resource, MarchTimeType.Calc);
    }

    public ExpeditionWarTroop startMarch(ExpeditionWarTroop troopInfo, long fromNodeId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource, MarchTimeType marchTimeType) {
        ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(fromNodeId); // 锁起始点
        ExpeditionMapNode targetNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(targetNodeId);
        if (targetNode.isCity()) {
            ExpeditionUserInfo targetUser = ExpeditionService.instance.findExpeditionUser(targetNode.getUserId());
            if (targetUser != null) {
                ExpeditionWarNodeCity targetArmy = ExpeditionCityNodeService.instance.getCity(targetNode.getUserId());
                if (targetArmy != null) {
                    if (troopInfo.getUserId() != targetUser.getId() && targetNode.getId() != targetArmy.getNodeId()) {
                        throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                    }
                }
            }
        }
        int marchTime = 0;
        if (marchTimeType == MarchTimeType.Calc) {
            marchTime = getMarchTime(troopInfo, fromNode, targetNode);
        } else if (marchTimeType == MarchTimeType.Second_3) {
            marchTime = 3000;
        } else if (marchTimeType == MarchTimeType.Now) {
            marchTime = 0;
        }

        troopInfo.setFromNodeId(fromNode.getId());
        troopInfo.setToNodeId(targetNodeId);
        troopInfo.setMarchType(marchType);
        troopInfo.setStartMarchTime(Time.nowLong());

        if (marchTimeType == MarchTimeType.Calc) {
            troopInfo.setEndMarchTime((troopInfo.getStartMarchTime() + (long) (marchTime * (1 - troopInfo.getStartPosition()))));
        } else if (marchTimeType == MarchTimeType.Second_3) {
            troopInfo.setEndMarchTime(troopInfo.getStartMarchTime() + (long) marchTime);
        }
        troopInfo.setResources(resource);
        troopInfo.setMarchTime(marchTime);
        if (troopInfo.isRallyLeader() && !this.isWithdraw(troopInfo)) {
            for (ExpeditionWarTroop partnerTroop : ExpeditionRallyService.instance.getPartnerTroops(troopInfo)) {
                partnerTroop.setFromNodeId(troopInfo.getFromNodeId());
                partnerTroop.setStatus(TroopStatus.marching);
                partnerTroop.setToNodeId(troopInfo.getToNodeId());
                partnerTroop.setMarchTime(troopInfo.getMarchTime());
                partnerTroop.setStartMarchTime(troopInfo.getStartMarchTime());
                partnerTroop.setEndMarchTime(troopInfo.getEndMarchTime());
                partnerTroop.setStartPosition(0);
                this.update(partnerTroop);
            }
        }
        this.update(troopInfo);
        ExpeditionTroopService.instance.setTroopStatus(troopInfo, TroopStatus.marching);
        startTroop(troopInfo);
        return troopInfo;
    }

    private void checkFighterCount(ExpeditionUserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId) {
        if (soldiers == null || soldiers.isEmpty()) {
            return;
        }
        int count = 0;
        int fighterGid = 0;
        for (Integer gid : soldiers.keySet()) {
            if (GlobalType.isFighter(gid)) {
                count++;
                fighterGid = gid;
            }
        }
        Assertion.isTrue(count <= 1, RPCErrorType.ErrorDataError, "start march fighter count error! count = %d", count);
        if (count == 1) {
            Assertion.notNull(fighterId, RPCErrorType.ErrorDataError, "start march fighter error! no fighterId!");
            ExpeditionWarFighter fighter = ExpeditionFighterService.instance.getFighter(userInfo.getId(), fighterId);
            Assertion.notNull(fighter, RPCErrorType.ErrorDataError, "start march fighter error! no user fighter. userId: %d, fighterId: %d", userInfo.getId(), fighterId);
            Assertion.isTrue(fighterGid == fighter.getGid(), "start march fighter gid error! soldier gid: %d, fighter gid: %d", fighterGid, fighter.getGid());
        }
    }

    public void checkTroopSoldierCountLimit(long userId, List<Integer> soldiers, Integer maxSoliderNum) {
        if (soldiers == null || maxSoliderNum == null)
            return;
        Map<Integer, Integer> map = GameUtility.convertIntListToMap(soldiers);
        int total = 0;
        for (Entry<Integer, Integer> entry : map.entrySet()) {
            if (!GlobalType.isTitan(entry.getKey()) && !GlobalType.isZombieSolider(entry.getKey()) && !GlobalType.isFighter(entry.getKey())) {
                total += entry.getValue()*WarriorConfManager.getInstance().getWarriorPopulation(entry.getKey());
            }
        }
        maxSoliderNum = (int) Math.ceil(maxSoliderNum * (1 + ExpeditionBuffService.instance.getTroopSoldierLimitPercent(userId) / ConstantConfig.base_percent_value));
        Assertion.isTrue(total <= maxSoliderNum, RPCErrorType.ErrorTroopSoliderLimit, "user %d troop solider limit ,max %d, current %d", userId, maxSoliderNum, total);
    }

    public ExpeditionWarTroop startAttackMarch(ExpeditionUserInfo user, List<Integer> list, Long fighterId, long targetNodeId, float marchSpeed, int power, int troopPowerLimit,List<Integer> itemGids) {
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(user.getId());
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        ExpeditionMapNode targetNode = ExpeditionMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(targetNodeId);
        if (targetNode.isCity()) {
            Assertion.isFalse(targetNode.hasProtect(), RPCErrorType.ErrorShieldOpen, "target user %d open peace shield", targetNode.getUserId());
        } else if (targetNode.isExpeditionBaseTower() || targetNode.isExpeditionBuffTower() || targetNode.isExpeditionMine() || targetNode.isExpeditionWatchTower()) {

        } else {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        WorldExpeditionAlliance targetNodeAlliance = WorldExpeditionAllianceManager.getInstance().getMapNodeAlliance(targetNode);
        if (targetNodeAlliance != null) {
        }

        boolean removeProtect = true;
        ExpeditionOfflineMsgService.instance.pushOffline(targetNode.getUserId(), NoticeType.AttackBegin, targetNode.getTypeId());
        if (targetNode.isExpeditionMine() && targetNode.hasDefencing()) {
            WorldExpeditionUser defUser = WorldExpeditionUserManager.getInstance().getUserRead(targetNode.getFirstDefenceUser());
            if (defUser == null || defUser.getServerId() == user.getServerId()) {
                removeProtect = false;
            }
        }
        if (removeProtect) {
            ExpeditionMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(ExpeditionCityNodeService.instance.getCityNode(user.getId())).removeProtect();
        }
        return startMarch(user, soldiers, fighterId, targetNode.getId(), MarchType.attack, null, marchSpeed, power, troopPowerLimit, itemGids);
    }

    public void startSpyMartch(ExpeditionUserInfo user, long targetNodeId, float marchSpeed, int power, int troopPowerLimit) {
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(user.getId());
        List<Long> friends = ExpeditionService.instance.findExpeditionMemberIdList(user.getAllianceId());

        ExpeditionMapNode targetNode = ExpeditionMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(targetNodeId);

        Assertion.isFalse(targetNode.isInBattle(), RPCErrorType.ErrorDataError, "target %d is in battle, cannot spy", targetNode.getId());
        ExpeditionMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(ExpeditionCityNodeService.instance.getCityNode(user.getId())).removeProtect();

        WorldExpeditionAlliance targetNodeAlliance = WorldExpeditionAllianceManager.getInstance().getMapNodeAlliance(targetNode);
        if (targetNodeAlliance != null) {
        }

        if (targetNode.isCity()) {
            ExpeditionUserInfo spyUser = ExpeditionService.instance.findExpeditionUser(targetNode.getUserId());
            if (spyUser != null) {
                Assertion.isTrue(canUserSpy(user, spyUser.getCityLevel()), RPCErrorType.ErrorSpyLevelLimit, "user can not spy city. userId: %d, spy city level %d", user.getId(), spyUser.getCityLevel());
            } else {
                LoggerService.error("expedition spy targetNode user can not find. targetNodeId: %d, targetUserId: %d", targetNodeId, targetNode.getUserId());
            }
            ExpeditionOfflineMsgService.instance.pushOffline(targetNode.getUserId(), NoticeType.BeSpyed, 0);
        }

        ExpeditionMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(ExpeditionCityNodeService.instance.getCityNode(user.getId())).removeProtect();

        startMarch(user, null, targetNodeId, MarchType.spy, null, marchSpeed, power, troopPowerLimit);
    }

    private boolean canUserSpy(ExpeditionUserInfo user, int spyCityLevel) {
        SpyLimitConf spyLimitConf = ConfigManager.getInstance().getSpyLimitConf(user.getCityLevel());
        if (spyLimitConf != null) {
            return spyLimitConf.getSpyCityLevel() >= spyCityLevel;
        }
        return true;
    }

    public void startReinforceMartch(ExpeditionUserInfo user, List<Integer> soldiersList, Long fighterId, long targetNodeId, float marchSpeed, int power, int troopPowerLimit,List<Integer> itemGids) {
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(user.getId());
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(soldiersList);
        ExpeditionMapNode targetNode = ExpeditionMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(targetNodeId);
        if (targetNode.isCity()) {
            if (targetNode.getDefendTroops().values().contains(user.getId())) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        } else if (targetNode.isExpeditionBaseTower() || targetNode.isExpeditionBuffTower() || targetNode.isExpeditionMine() || targetNode.isExpeditionWatchTower()) {
            ExpeditionMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(ExpeditionCityNodeService.instance.getCityNode(user.getId())).removeProtect();
        } else {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        if (ExpeditionBattleService.instance.isEnemy(targetNode.getUserId(), user.getId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        startMarch(user, soldiers, fighterId, targetNodeId, MarchType.reinforce, null, marchSpeed, power, troopPowerLimit,itemGids);
    }

    public void safeRemove(ExpeditionWarTroop troopInfo) {
        if (troopInfo.isRallyLeader()) {
            this.withdrawAllAttackingRallyPartnerTroops(troopInfo);
            ExpeditionRallyService.instance.removeRallyLeader(troopInfo);
        }
        if (troopInfo.isRallyPartner()) {
            ExpeditionRallyService.instance.removeRallyPartner(troopInfo);
        }

        ExpeditionArmyService.instance.returnTroopSoldiers(troopInfo);
        removeTroopInfo(troopInfo);
        ExpeditionTitanService.instance.titanBack(troopInfo.getUserId(), troopInfo.getId());
        ExpeditionFighterService.instance.FighterBackFromTroop(troopInfo.getUserId(), troopInfo.getId());
        ExpeditionArmyService.instance.updateViewEWUserData(troopInfo.getUserId());
    }

    public void withdraw(ExpeditionWarTroop troopInfo, MarchTimeType marchTimeType) {
        if (isWithdraw(troopInfo)) {
            if (troopInfo.getEndMarchTime() < Time.nowLong()) {
                LoggerService.error("found withdraw arrived troop withdraw again, {} {}", troopInfo.getUserId(), troopInfo.getId());
                safeRemove(troopInfo);
            } else {
                LoggerService.debug("found withdraw not arrived troop withdraw again, {} {}", troopInfo.getUserId(), troopInfo.getId());
            }
            return;
        }
        ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).lockNode(troopInfo.getToNodeId()); // 锁起始点

        ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        ExpeditionUserInfo user = ExpeditionService.instance.findExpeditionUser(troopInfo.getUserId());
        returnStamina(troopInfo);
        
        if(troopInfo.getItemGids() != null && troopInfo.getItemGids().size() > 0) {
        	returnTroopItem(troopInfo);
        	LoggerService.debug("withdraw returnItem user:{},item:{}",troopInfo.getUserId(),troopInfo.getItemGids());
        	troopInfo.setItemGids(Lists.newArrayList());
        	ExpeditionTroopService.instance.update(troopInfo);
        }

        boolean isToCity = troopInfo.getToNodeId() == ExpeditionCityNodeService.instance.getCityNode(user.getId());
        boolean sameNode = troopInfo.getToNodeId() == troopInfo.getFromNodeId();
        if (isToCity || sameNode) {
            safeRemove(troopInfo);
        } else {
            fromNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(ExpeditionCityNodeService.instance.getCityNode(user.getId()));
            if (troopInfo.isRallyLeader()) {
                withdrawAllAttackingRallyPartnerTroops(troopInfo);
                ExpeditionRallyService.instance.removeRallyLeader(troopInfo);
            }
            if (troopInfo.isRallyPartner()) {
                ExpeditionRallyService.instance.removeRallyPartner(troopInfo);
            }
            float currentPosition = troopInfo.getCurrentPosition();
            LoggerService.debug("startTime {} endTime {} nowTime {} currentPosition{}", troopInfo.getStartMarchTime(), troopInfo.getEndMarchTime(), Time.nowLong(), troopInfo.getCurrentPosition());
            troopInfo.setStartPosition(1 - currentPosition);
            update(troopInfo);
            removeDefencingTroopInNode(troopInfo);
            removeMarchingTroop(troopInfo);
            removeWaitingAttackTroopInNode(troopInfo);

            startMarch(troopInfo, toNode.getId(), fromNode.getId(), troopInfo.getMarchType(), troopInfo.getResources(), marchTimeType);
        }
    }

    public void withdraw(ExpeditionWarTroop troopInfo) {
        withdraw(troopInfo, MarchTimeType.Calc);
    }

    public List<ExpeditionMapNode> getTroopMapNodes(ExpeditionWarTroop troopInfo) {
        long[] nodeIds = new long[] { troopInfo.getFromNodeId(), troopInfo.getToNodeId() };
        Arrays.sort(nodeIds);
        List<ExpeditionMapNode> nodes = new ArrayList<ExpeditionMapNode>();
        for (long nodeId : nodeIds) {
            nodes.add(ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(nodeId));
        }
        return nodes;
    }

    private void removeTroopInfo(ExpeditionWarTroop troopInfo) {
        removeMarchingTroop(troopInfo);
        removeWaitingAttackTroopInNode(troopInfo);
        removeDefencingTroopInNode(troopInfo);
        removeRallyTroopInNode(troopInfo);
        delete(troopInfo);
    }

    public void removeDefencingTroopInNode(ExpeditionWarTroop troopInfo) {
        List<ExpeditionMapNode> nodes = getTroopMapNodes(troopInfo);
        for (ExpeditionMapNode node : nodes) {
            if (node.getDefendTroops().containsKey(troopInfo.getId())) {
                ExpeditionTowerManager.instance.beforeRemoveDefenceTroop(node, troopInfo);
                ExpeditionMapNodeTroopManager.removeDefendingTroop(node.getId(), troopInfo.getWarId(), troopInfo.getId());
                ExpeditionTowerManager.instance.afterRemoveDefenceTroop(node, troopInfo);
                if (node.getUserId() == UserInfo.NO_USER) {
                    ExpeditionAllianceBattleManager.getInstance(troopInfo.getWarId()).removeAllianceBattleWithDefendingTroop(troopInfo, node);
                }
                ExpeditionAllianceBattleManager.getInstance(troopInfo.getWarId()).delete(troopInfo);
                if (node.isCity()) {
                    ExpeditionCommonResponse.getUpdate(node.getUserId()).reinforced = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).isReinfored(ExpeditionMapNodeManager.getInstance(
                            troopInfo.getWarId()).getMapNodeRead(node.getId())) ? 1 : 0;
                } else {
                    resortDefendsTroops(node);
                }
                if (node.getId() == troopInfo.getFromNodeId()) {
                    LoggerService.debug("troop id {} user {} found in from node {} defending troops", troopInfo.getId(), troopInfo.getUserId(), node.getId());
                }
            }
            if (node.isExpeditionBuffTower()) {
                ExpeditionBaseNodeService.instance.syncWarBuffList(troopInfo.getWarId());
            }
        }
    }

    public void resortDefendsTroops(ExpeditionMapNode node) {
        if (!node.getDefendTroops().isEmpty()) {
            long maxRallyCountTroop = 0;
            int maxCount = 0;
            Map<Long, Long> troops = node.getDefendTroops();
            for (long troopId : troops.keySet()) {
                long userId = troops.get(troopId);
                int count = ExpeditionRallyService.instance.getMaxRallySoldierCount(userId);
                if (maxCount < count) {
                    maxCount = count;
                    maxRallyCountTroop = troopId;
                }
            }
            ExpeditionMapNodeTroopManager.setFirstDefendTroop(node.getId(), node.getWarId(), maxRallyCountTroop);
        }
    }

    public void addDefencingTroopInNode(ExpeditionWarTroop troopInfo) {
        removeMarchingTroop(troopInfo);
        removeWaitingAttackTroopInNode(troopInfo);
        ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        ExpeditionTowerManager.instance.beforeAddDefenceTroop(node, troopInfo);
        ExpeditionMapNodeTroopManager.addDefendingTroop(node.getId(), node.getWarId(), troopInfo.getId(), troopInfo.getUserId());
        ExpeditionTowerManager.instance.afterAddDefenceTroop(node, troopInfo);
        ExpeditionAllianceBattleManager.getInstance(troopInfo.getWarId()).add(troopInfo);
        if (node.isCity()) {
            ExpeditionCommonResponse.getUpdate(node.getUserId()).reinforced = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).isReinfored(ExpeditionMapNodeManager.getInstance(troopInfo
                    .getWarId()).getMapNodeRead(node.getId())) ? 1 : 0;
        }
        if (node.isExpeditionBuffTower()) {
            final long warId = troopInfo.getWarId();
            syncWarBuffList(warId, Time.Second);
            syncWarBuffList(warId, Time.Second * 2);
//            ExpeditionWarSyncTickerEvent.submitTickerEvent(node.getWarId(), node.getId());
        }
    }

    private void syncWarBuffList(final long warId, final long delay) {
        ExpeditionScheduleEventManager.instance.submit(new ExpeditionScheduleEvent(delay) {
            @Override
            public void exec() {
                ExpeditionBaseNodeService.instance.syncWarBuffList(warId);
            }

            @Override
            public String getId() {
                return UUID.randomUUID().toString();
            }
        });
    }

    public void removeWaitingAttackTroopInNode(ExpeditionWarTroop troopInfo) {
        List<ExpeditionMapNode> nodes = getTroopMapNodes(troopInfo);
        for (ExpeditionMapNode node : nodes) {
            if (node.getWaitingAttackTroops().containsKey(troopInfo.getId())) {
                ExpeditionMapNodeTroopManager.removeWaitingAttackTroop(node.getId(), node.getWarId(), troopInfo.getId(), null);
                ExpeditionAllianceBattleManager.getInstance(troopInfo.getWarId()).delete(troopInfo);
                if (node.getId() == troopInfo.getFromNodeId()) {
                    LoggerService.debug("troop id {} user {} found in from node {} attacking troops", troopInfo.getId(), troopInfo.getUserId(), node.getId());
                }
            }
        }
    }

    public void addWaitingAttackTroopInNode(ExpeditionWarTroop troopInfo) {
        ExpeditionMapNodeTroopManager.addWaitingAttackTroop(troopInfo.getToNodeId(), troopInfo.getWarId(), troopInfo.getId(), troopInfo.getUserId());
        ExpeditionAllianceBattleManager.getInstance(troopInfo.getWarId()).add(troopInfo);
    }

    public void removeRallyTroopInNode(ExpeditionWarTroop troopInfo) {
        if (troopInfo.isRallyTroop()) {
            ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getRallyNodeId());
            if (node != null && node.getRallyingTroops().containsKey(troopInfo.getId())) {
                ExpeditionTowerManager.instance.removeRallyTroop(node, troopInfo);
                ExpeditionMapNodeTroopManager.removeRallyingTroop(node.getId(), troopInfo.getWarId(), troopInfo.getId());
                ExpeditionAllianceBattleManager.getInstance(troopInfo.getWarId()).delete(troopInfo);
            }
        }
    }

    public void addOrUpdateRallyingTroopInNode(ExpeditionWarTroop troopInfo) {
        if (troopInfo.isRallyTroop()) {
            ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getRallyNodeId());
            ExpeditionTowerManager.instance.addRallyTroop(node, troopInfo);
            ExpeditionMapNodeTroopManager.addRallyingTroop(node.getId(), troopInfo.getWarId(), troopInfo.getId(), troopInfo.getUserId());
            ExpeditionAllianceBattleManager.getInstance(troopInfo.getWarId()).add(troopInfo);
        }
    }

    public void addMarchingTroopInNode(ExpeditionMarchingTroop troop) {
        ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.getTo());
        ExpeditionWarTroop troopInfo = this.getTroopInfo(troop.getId());
        if (toNode.isInBattle()) {
            // to node 没锁有可能有脏数据
            ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(toNode.getWarId()).getBattleRead(toNode.getBattleId());
            if (battle != null && !ExpeditionBattleService.instance.needWaitBattle(troopInfo, toNode)) {
                ExpeditionBattleService.instance.addMarchingArmyToBattleWatcher(toNode, troop.getId(), true);
            }
        }
        ExpeditionTowerManager.instance.addMarchingTroop(toNode, troopInfo);
        ExpeditionMapNodeTroopManager.addMarchingTroop(troop.getTo(), troopInfo.getWarId(), troop.getId(), troop.getUserId());
        ExpeditionAllianceBattleManager.getInstance(troopInfo.getWarId()).add(troopInfo);
    }

    public void removeMarchingTroop(ExpeditionWarTroop troopInfo) {
        ExpeditionMarchingTroop troop = ExpeditionMarchingTroopManager.getInstance(troopInfo.getWarId()).getTroopWrite(troopInfo.getId());
        if (troop != null) {
            troop.delete();
            List<ExpeditionMapNode> nodes = getTroopMapNodes(troopInfo);
            for (ExpeditionMapNode node : nodes) {
                if (node.getMarchingTroops().containsKey(troopInfo.getId())) {
                    ExpeditionTowerManager.instance.removeMarchingTroop(node, troopInfo);
                    ExpeditionMapNodeTroopManager.removeMarchingTroop(node.getId(), troopInfo.getWarId(), troopInfo.getId());
                    if (node.isInBattle()) {
                        if (troopInfo.getStatus() == TroopStatus.marching) {
                            ExpeditionBattleService.instance.removeMarchingArmyToBattle(node, troop);
                        }
                    }

                    ExpeditionAllianceBattleManager.getInstance(troopInfo.getWarId()).delete(troopInfo);

                    if (node.getId() == troopInfo.getFromNodeId()) {
                        LoggerService.debug("troop id {} user {} found in from node {} marching troops", troopInfo.getId(), troopInfo.getUserId(), node.getId());
                    }
                }
            }
        }
    }

    public void arriveNode(ExpeditionWarTroop troopInfo) {
        ExpeditionUserInfo troopUser = ExpeditionService.instance.findExpeditionUser(troopInfo.getUserId());
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
        ExpeditionTroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);
        boolean isEnemy = ExpeditionBattleService.instance.isEnemy(troopUser, mapNode);
        boolean isNodeInBattle = mapNode.isInBattle();
        boolean isWarTroop = troopInfo.canJoinPVPBattle();
        if (isWarTroop) {
            if (isNodeInBattle) {
                if (ExpeditionBattleService.instance.needWaitBattle(troopInfo, mapNode)) {
                    ExpeditionBattleService.instance.waitBattle(troopInfo);
                } else {
                    ExpeditionBattleService.instance.joinBattle(troopInfo, mapNode);
                }
            } else {
                if (isEnemy) {
                    attackNode(troopInfo, mapNode);
                } else {
                    enterNode(troopInfo, mapNode);
                }
            }
        } else {
            enterNode(troopInfo, mapNode);
        }
    }

    public void finishMarch(long troopId) {
        ExpeditionWarTroop troopInfo = getTroopInfo(troopId);
        if (troopInfo == null) {
            LoggerService.error("finish march troop {} is null", troopId);
            return;
        }
        ExpeditionMarchingTroop troop = ExpeditionMarchingTroopManager.getInstance(troopInfo.getWarId()).getTroopWrite(troopId);
        if (troop == null) {
            return;
        }

        if (troop.getTo() != troopInfo.getToNodeId()) {
            throw RPCExceptions.unknow();
        }
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
        if (!mapNode.getMarchingTroops().containsKey(troopId)) { // 目标节点换了，部队撤回
            LoggerService.debug("finish march node {} marching troops not contain troop {} tonode {}", mapNode.getId(), troopInfo.getId(), troopInfo.getToNodeId());
            withdraw(troopInfo);
            return;
        }

        LoggerService.debug("finish march at id{} node {}, type {}", new Object[] { troopInfo.getId(), mapNode.getId(), mapNode.getType() });
        arriveNode(troopInfo);
    }

    /**
     * 侦查的三种情况: 1.侦查敌人 2.侦查敌方联盟建筑 3.侦查被非同盟玩家占领的采集点（采集点只能被玩家占领，不能被同盟占领）,不包括超级采集点
     */
    public void spyNode(ExpeditionWarTroop troopInfo, ExpeditionMapNode toNode) {
        if (toNode.isEmpty()) {
            ExpeditionMailService.instance.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.NodeEmpty);
        } else {
            if (ExpeditionBattleService.instance.isEnemy(troopInfo, toNode)) {
                if (toNode.isInBattle()) {
                    ExpeditionMailService.instance.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.Battle);
                } else if (toNode.hasFog()) {
                    ExpeditionMailService.instance.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.Fog);
                } else if (toNode.hasProtect()) {
                    ExpeditionMailService.instance.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.Protect);
                } else {
                    ExpeditionMailService.instance.sendSpyActiveMailSuccess(troopInfo, toNode);
                    ExpeditionMailService.instance.sendSpyPassiveMail(troopInfo, toNode);
                }
            }
        }
        withdraw(troopInfo);
    }

    public void enterNode(ExpeditionWarTroop troopInfo, ExpeditionMapNode mapNode) {
        ExpeditionTroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);
        if (mapNode.isBlock() || mapNode.isEmpty()) {
            withdraw(troopInfo);
            return;
        }
        switch (mapNode.getType()) {
        case mapCity:
            arriveCity(troopInfo, (ExpeditionCityNode) mapNode);
            break;
        case mapExpeditionBaseTower:
        case mapExpeditionBuffTower:
        case mapExpeditionWatchTower:
            if (troopInfo.isRallyLeader()) {
                ExpeditionRallyService.instance.rallyReinforce(troopInfo);
            } else {
                enterReinforceNode(troopInfo);
            }
            break;
        case mapExpeditionMine:
            arriveMineNode(troopInfo, mapNode);
            break;
        default:
            throw RPCExceptions.unknow();
        }
    }

    private void arriveMineNode(ExpeditionWarTroop troopInfo, ExpeditionMapNode mapNode) {
        if (troopInfo.getMarchType() == MarchType.attack) {
            ExpeditionMineNode node = (ExpeditionMineNode) ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
            if (ExpeditionBattleService.instance.isEnemy(troopInfo, node)) {
                throw RPCExceptions.unknow();
            }
            if (!mapNode.getDefendTroops().isEmpty()) {
                withdraw(troopInfo);
                return;
            }
            troopInfo.setMarchType(MarchType.reinforce);
            troopInfo.setStatus(TroopStatus.stay);
            ExpeditionTroopService.instance.update(troopInfo);
            ExpeditionTroopService.instance.addDefencingTroopInNode(troopInfo);
        } else if (troopInfo.getMarchType() == MarchType.reinforce) {

        } else if (troopInfo.getMarchType() == MarchType.spy) {
            spyNode(troopInfo, mapNode);
        } else {
            withdraw(troopInfo);
        }
    }

    private void attackNode(ExpeditionWarTroop troopInfo, ExpeditionMapNode mapNode) {
        if (mapNode.hasProtect()) {
            this.withdraw(troopInfo);
        } else {
            if (isSameRealm(mapNode, troopInfo)) {
                this.withdraw(troopInfo);
            } else if (!ExpeditionBattleService.instance.isEnemy(troopInfo, mapNode)) {
                this.withdraw(troopInfo);
            } else {
                ExpeditionBattleService.instance.startBattle(mapNode);
                ExpeditionBattleService.instance.joinBattle(troopInfo, mapNode);
            }
        }
    }

    private void arriveCity(ExpeditionWarTroop troopInfo, ExpeditionCityNode cityNode) {
        if (cityNode.getUserId() == troopInfo.getUserId()) {
            update(troopInfo);
            safeRemove(troopInfo);

            if (troopInfo.getMarchType() == MarchType.spy) {
                ExpeditionOfflineMsgService.instance.pushOffline(troopInfo.getUserId(), NoticeType.SpyTroopReturnCity, 0);
            } else if (troopInfo.getMarchType() == MarchType.attack) {
                ExpeditionOfflineMsgService.instance.pushOffline(troopInfo.getUserId(), NoticeType.AttackReturn, 0);
            }
        } else {
            switch (troopInfo.getMarchType()) {
            case reinforce:
                enterReinforceNode(troopInfo);
                break;
            case spy:
                spyNode(troopInfo, cityNode);
                break;
            case joinRally:
                ExpeditionRallyService.instance.joinRally(troopInfo);
                break;
            default:
                withdraw(troopInfo);
                break;
            }
        }
    }

    public void enterReinforceNode(final ExpeditionWarTroop troopInfo) {
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
        ExpeditionTroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);

        if (troopInfo.getMarchType() == MarchType.spy) {
            spyNode(troopInfo, mapNode);
            return;
        }
        if (ExpeditionBattleService.instance.isEnemy(troopInfo, mapNode)) {
            withdraw(troopInfo);
            return;
        }

        troopInfo.setMarchType(MarchType.reinforce);

        update(troopInfo);
        if (mapNode.getDefendTroops().containsKey(troopInfo.getId())) {
            return;
        }
        if (mapNode.getDefendTroops().containsValue(troopInfo.getUserId())) {
            if (!(mapNode.isCity() && mapNode.getUserId() == troopInfo.getUserId())) {
                withdraw(troopInfo);
                return;
            }
        }
        final ExpeditionUserInfo troopUser = ExpeditionService.instance.findExpeditionUser(troopInfo.getUserId());
        // 判断目标玩家是否满足被协防的条件
        if (mapNode.getType() == GlobalType.mapCity) {
            ExpeditionCommonResponse.getUpdate(mapNode.getUserId()).reinforced = 1;
        }

        int reforcementLeftCount = getReforcementSoliderCountLeft(mapNode, troopInfo);
        if (reforcementLeftCount <= 0) {
            ExpeditionScheduleEventManager.instance.submit(new ExpeditionScheduleEvent() {
                @Override
                public void exec() {
                    WorldExpeditionMessageManager.instance.sendToUser(troopInfo.getUserId(), ExpeditionViewService.instance.createReinforceSoldierLimitErrorResponse(troopUser));
                }
            });

            withdraw(troopInfo);
            return;
        } else if (reforcementLeftCount < troopInfo.getSoldierPop()) { // 分兵,
                                                                         // 撤回一部分士兵,
                                                                         // 分出一部分士兵
            int troopLimit = troopInfo.getTroopPowerLimit();
            double titanSoldierPencentLimit = getSendTitanSoldierPencentLimit(troopUser.getCityLevel());
            double fighterSoldierPercentLimit = GlobalConf.instance.getFighterBattleLimit() / ConstantConfig.base_percent_value;
            Map<Integer, Integer> allSoliders = Maps.newHashMap(troopInfo.getSoldiers());
            Map<Integer, Integer> reforcementSoliderMap;
            if (troopLimit > 0) {
                reforcementSoliderMap = WarriorConfManager.getInstance().getTopNSolider(allSoliders, reforcementLeftCount, troopLimit, titanSoldierPencentLimit, fighterSoldierPercentLimit);
            } else {
                reforcementSoliderMap = WarriorConfManager.getInstance().getTopNSolider(allSoliders, reforcementLeftCount);
            }
            Map<Integer, Integer> backSoliderMap = GameUtility.dec(allSoliders, reforcementSoliderMap);
            ExpeditionWarTroop withdrawTroop = troopInfo.clone();
            withdrawTroop.clearResource();
            withdrawTroop.setSoldiers(backSoliderMap);
            ExpeditionTroopService.instance.create(withdrawTroop);
            ExpeditionScheduleEventManager.instance.submit(new ExpeditionScheduleEvent() {

                @Override
                public void exec() {
                    WorldExpeditionMessageManager.instance.sendToUser(troopInfo.getUserId(), ExpeditionViewService.instance.createReinforceSoldierLimitErrorResponse(troopUser));
                }

            });
            withdraw(withdrawTroop);
            troopInfo.setSoldiers(reforcementSoliderMap);
            withdrawTroop.setItemGids(new ArrayList<>());
            ExpeditionTroopService.instance.update(troopInfo);
            List<ExpeditionWarTitan> titans = ExpeditionTitanService.instance.getTitans(troopInfo.getUserId());
            for (ExpeditionWarTitan titan : titans) {
                if (backSoliderMap.getOrDefault(titan.getGid(), 0) > 0) {
                    titan.setTroopId(withdrawTroop.getId());
                    ExpeditionTitanService.instance.updateTitan(titan);
                }
            }
            for (Entry<Integer, Integer> entry : backSoliderMap.entrySet()) {
                if (GlobalType.isFighter(entry.getKey()) && entry.getValue() > 0) {
                    ExpeditionWarFighter fighter = ExpeditionFighterService.instance.getFighter(troopInfo.getUserId(), withdrawTroop.getFighterId());
                    fighter.setTroopId(withdrawTroop.getId());
                    ExpeditionFighterService.instance.updateFighter(fighter);
                }
            }
        }
        addDefencingTroopInNode(troopInfo);
    }

    private double getSendTitanSoldierPencentLimit(int cityLevel) {
        List<Integer> titanBattleLimit = GlobalConf.instance.getTitanBattleLimit();
        double soldierPencentLimit = cityLevel <= ConfUtil.getDataLevel(titanBattleLimit.get(0)) ? titanBattleLimit.get(1) / ConstantConfig.base_percent_value :
                titanBattleLimit.get(2) / ConstantConfig.base_percent_value;
        return soldierPencentLimit;
    }

    public void createCityDefenceTroop(ExpeditionMapNode node) {
        if (!node.isCity()) {
            throw RPCExceptions.unknow();
        }
        ExpeditionUserInfo userInfo = ExpeditionService.instance.findExpeditionUser(node.getUserId());

        Map<Integer, Integer> soldiers = Maps.newHashMap(ExpeditionArmyService.instance.getUserArmySoldiers(userInfo.getId()));

        int soldiersCount = WarriorConfManager.getInstance().getSoldierCount(soldiers);
        if (soldiersCount >= GlobalConf.instance.getTitanDefendSoldierLimit()) {
            List<ExpeditionWarTitan> titans = ExpeditionTitanService.instance.getTitans(userInfo.getId());
            for(ExpeditionWarTitan titan : titans) {
                if(titan.isTitanIdle()) {
                    soldiers.put(titan.getGid(), 1);
                }
            }
        }
        Long fighterId = null;
        if (soldiersCount >= GlobalConf.instance.getFighterDefendSoldierLimit()) {
            ExpeditionWarFighter fighter = ExpeditionFighterService.instance.findHighestPowerFighter(userInfo.getId());
            if (fighter != null) {
                soldiers.put(fighter.getGid(), 1);
                fighterId = fighter.getGameFighterId();
            }
        }
        // 城防傀儡部队,不参加出征部队限制计算
        ExpeditionWarArmy army = ExpeditionArmyService.instance.getUserArmy(userInfo.getId());
        Map<Integer, Integer> puppets = army.getPuppetMap();
        army.clearPuppet();
        ExpeditionArmyService.instance.update(army);
        soldiers.putAll(puppets);
        ExpeditionWarTroop troopInfo = ExpeditionArmyService.instance.createTroop(userInfo, soldiers, fighterId, 0, 0, 0,null);
        troopInfo.setFromNodeId(node.getId());
        troopInfo.setToNodeId(node.getId());
        troopInfo.setMarchType(MarchType.defence);
        this.update(troopInfo);
        ExpeditionTroopService.instance.setTroopStatus(troopInfo, TroopStatus.battle);
        ExpeditionTroopService.instance.addDefencingTroopInNode(troopInfo);
    }

    public void processLogin(long userId) {
        List<ExpeditionWarTroop> troopInfos = this.getTroopInfoList(userId);
        for (ExpeditionWarTroop troopInfo : troopInfos) {
            try {
                ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());

                switch (troopInfo.getStatus()) {
                case rallying:
                    if (troopInfo.isRallyPartner() && Time.nowLong() - troopInfo.getEndMarchTime() > 15000) {
                        ExpeditionWarTroop leaderTroopInfo = ExpeditionRallyService.instance.getLeaderTroop(troopInfo);
                        if (leaderTroopInfo == null) {
                            LoggerService.error("not found leader troopinfo in rallying, id {}, user {} node {}, withdraw it!", new Object[] { troopInfo.getId(), troopInfo.getUserId(), mapNode
                                    .getId() });
                            ExpeditionTroopService.instance.withdraw(troopInfo);
                        }
                    }
                    break;
                case marching:
                    if (Time.nowLong() - troopInfo.getEndMarchTime() > 120000) {
                        LoggerService.error("found timeout troopinfo in marching, id {}, user {} node {}, withdraw it!", new Object[] { troopInfo.getId(), troopInfo.getUserId(), mapNode.getId() });
                        ExpeditionTroopService.instance.withdraw(troopInfo);
                    }
                    break;
                case waitingAttack:
                    if (Time.nowLong() - troopInfo.getEndMarchTime() > 600000) {
                        if (!mapNode.isInBattle()) {
                            LoggerService.error("found troopinfo in waitingAttack without battle object, id {}, user {} node {}, withdraw it!", new Object[] { troopInfo.getId(), troopInfo.getUserId(),
                                    mapNode.getId() });
                            ExpeditionTroopService.instance.withdraw(troopInfo);
                        } else {
                            ExpeditionBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                    }
                    break;
                case battle:
                    if (Time.nowLong() - troopInfo.getEndBattleTime() > 600000) {
                        if (!mapNode.isInBattle()) {
                            LoggerService.error("found troopinfo in battle without battle object, id {}, user {} node {}, safeRemove it!", new Object[] { troopInfo.getId(), troopInfo.getUserId(),
                                    mapNode.getId() });
                            ExpeditionTroopService.instance.safeRemove(troopInfo);
                        } else {
                            ExpeditionBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                    }
                    break;
                case stay:
                    switch (troopInfo.getMarchType()) {
                    case defence:
                        if (!mapNode.isInBattle()) {
                            this.safeRemove(troopInfo);
                        } else {
                            ExpeditionBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                        break;
                    case reinforce:
                        if (mapNode.getId() == ExpeditionCityNodeService.instance.getCityNode(userId)) {
                            this.safeRemove(troopInfo);
                        } else if (!mapNode.getDefendTroops().containsKey(troopInfo.getId())) {
                            ExpeditionTroopService.instance.enterReinforceNode(troopInfo);
                        }
                        if (mapNode.isInBattle()) {
                            ExpeditionBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                        break;
                    case attack:
                        ExpeditionTroopService.instance.withdraw(troopInfo);
                        break;
                    case spy:
                        break;
                    default:
                        break;
                    }
                    break;
                }
            } catch (Exception e) {
                LoggerService.error("login check of troop faield", e);
                ExpeditionTroopService.instance.withdraw(troopInfo);
            }
        }
    }

    public void recallMarch(long userId, long troopId) {
        ExpeditionWarTroop troopInfo = getTroopInfo(troopId);
        if (troopInfo == null)
            return;
        Assertion.notNull(troopInfo, RPCErrorType.ErrorDataError, "troopInfo  [%d , %d] doesn't exists", userId, troopId);
        Assertion.isFalse(isWithdraw(troopInfo), RPCErrorType.ErrorDataError, "troopInfo  [%d , %d] is withdrawing", userId, troopId);

        switch (troopInfo.getStatus()) {
        case marching:
        case rallying:
            withdraw(troopInfo);
            break;
        case stay:
            withdraw(troopInfo);
            break;
        case battle:
        case waitingAttack:
            throw RPCExceptions.error(RPCErrorType.ErrorRecallBattleTroop, "user %d recall troop %d in battle", userId, troopId);
        default:
            break;
        }
    }

    public void sendBackMarch(long userId, long troopId, MarchTimeType marchTimeType) {
        ExpeditionWarTroop troopInfo = this.getTroopInfo(troopId);
        troopInfo.setMarchType(MarchType.sendback);
        update(troopInfo);
        ExpeditionMapNode defCity = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
        if (defCity.isInBattle()) {
            return;
        }
        withdraw(troopInfo, marchTimeType);
    }

    public void sendBackRally(ExpeditionWarTroop troopInfo) {
        ExpeditionMapNode defCity = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
        if (defCity.isInBattle()) {
            return;
        }
        withdraw(troopInfo);
    }

    public int getUserTroopFightPower(ExpeditionUserInfo user) {
        int result = 0;
        List<ExpeditionWarTroop> list = getTroopInfoList(user.getId());
        for (ExpeditionWarTroop t : list) {
            result += WarriorConfManager.getInstance().getWarriorPower(t.getSoldiers());
        }
        return result;
    }

    public void setTroopStatus(ExpeditionWarTroop troopInfo, TroopStatus status) {
        troopInfo.setStatus(status);
        ExpeditionTroopService.instance.update(troopInfo);
    }

    public List<ExpeditionWarTroop> getReinforcingTroops(ExpeditionMapNode node) {
        List<ExpeditionWarTroop> ret = new ArrayList<ExpeditionWarTroop>();
        for (Entry<Long, Long> entry : node.getDefendTroops().entrySet()) {
            if (entry.getValue() != node.getUserId()) {
                ExpeditionWarTroop troopInfo = getTroopInfo(entry.getKey());
                if (troopInfo != null) {
                    ret.add(troopInfo);
                }
            }
        }
        return ret;
    }

    public void safeRemoveTroops(long userId) {
        List<ExpeditionWarTroop> troops = ExpeditionTroopService.instance.getTroopInfoList(userId);
        for (ExpeditionWarTroop troop : troops) {
            ExpeditionTroopService.instance.safeRemove(troop);
        }
    }

    public boolean isToSelfCity(ExpeditionWarTroop troopInfo) {
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        return (mapNode.getUserId() == troopInfo.getUserId() && mapNode.isCity());
    }

    public boolean isWithdraw(ExpeditionWarTroop troopInfo) {
        return ExpeditionTroopService.instance.isToSelfCity(troopInfo);
    }

    /**
     * 退盟时,召回所有已经驻防在联盟建筑, 联盟其他玩家, 或者正在采集超级采集点的部队
     */
    public void recallTroopsWhenLeaveAlliance(long allianceId, long userId) {
        List<ExpeditionWarTroop> troops = ExpeditionTroopService.instance.getTroopInfoList(userId);
        for (ExpeditionWarTroop troop : troops) {
            if (troop.getStatus() == TroopStatus.stay) {
                ExpeditionMapNode tempNode = ExpeditionMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.getToNodeId());
                if (ExpeditionBattleService.instance.isEnemy(userId, tempNode))
                    ExpeditionTroopService.instance.withdraw(troop);
            }
        }
    }

    /**
     * 退盟时,遣返所有已经驻防的友军
     */
    public void deportacionTroopsWhenLeaveAlliance(ExpeditionUserInfo userInfo) {
        Set<ExpeditionWarTroop> troops = Sets.newHashSet();
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(userInfo.getId());
        ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(ExpeditionCityNodeService.instance.getCityNode(userInfo.getId()));
        for (ExpeditionWarTroop troop : ExpeditionTroopService.instance.getDefendTroopList(node.getId(), city.getWarId())) {
            if (ExpeditionBattleService.instance.isEnemy(troop.getUserId(), userInfo.getId())) {
                troops.add(troop);
            }
        }
        for (ExpeditionWarTroop troopInfo : troops) {
            ExpeditionTroopService.instance.withdraw(troopInfo);
        }
    }

    public int getReforcementSoliderCountLeft(ExpeditionMapNode mapNode, ExpeditionWarTroop troopInfo) {
        int reforcementCapacity = getReforcementSoliderMaxCount(mapNode, troopInfo);
        int count = 0;
        for (ExpeditionWarTroop troop : ExpeditionTroopService.instance.getDefendTroopList(mapNode.getId(), mapNode.getWarId())) {
            if (mapNode.isCity() && troop.getUserId() == mapNode.getUserId()) {
                continue;
            }
            count += troop.getSoldierPop();
        }

        return reforcementCapacity - count;
    }

    public int getReforcementSoliderMaxCount(ExpeditionMapNode mapNode, ExpeditionWarTroop troopInfo) {
        int reforcementCapacity = 0;
        if (mapNode.getType() != null) {
            switch (mapNode.getType()) {
            case mapCity:
                WorldExpeditionUser wu = WorldExpeditionUserManager.getInstance().getUserRead(mapNode.getUserId());
                if (wu == null) {
                    LoggerService.error("getReforcementSoliderMaxCount in cityNode not found user, {} {}", mapNode.getId(), mapNode.getUserId());
                    reforcementCapacity = 0;
                } else {
                    reforcementCapacity = wu.getMaxReinforce();
                }
                break;
            case mapExpeditionBaseTower:
            case mapExpeditionBuffTower:
            case mapExpeditionWatchTower:
                List<Long> userIds = Lists.newArrayList();
                if (troopInfo != null) {
                    userIds.add(troopInfo.getUserId());
                }
                userIds.addAll(mapNode.getDefendTroops().values());
                for (long userId : userIds) {
                    int count = ExpeditionRallyService.instance.getMaxRallySoldierCount(userId);
                    if (count > reforcementCapacity) {
                        reforcementCapacity = count;
                    }
                }
                if (mapNode.getDefendTroops().isEmpty() && troopInfo != null) {
                    reforcementCapacity = Math.max(troopInfo.getSoldierPop(), reforcementCapacity);
                }
                break;
            default:
                break;
            }
        }
        return reforcementCapacity;
    }

    public void withdrawAllAttackingRallyPartnerTroops(ExpeditionWarTroop leaderTroop) {
        for (ExpeditionWarTroop partnerTroop : ExpeditionRallyService.instance.getPartnerTroops(leaderTroop)) {
            if (partnerTroop != null) {
                if (partnerTroop.isRallyPartnerInRallyMarching() || partnerTroop.isRallyPartnerInWaiting()) {
                    this.withdraw(partnerTroop);
                }
            }
        }
    }

    public void speedUpTroop(ExpeditionWarTroop troopInfo, int timeLeft, int marchTime) {
        long oldEndMarchTime = troopInfo.getEndMarchTime();
        troopInfo.setMarchTime(marchTime);
        troopInfo.setStartPosition(troopInfo.getCurrentPosition());
        troopInfo.setStartMarchTime(Time.nowLong());
        troopInfo.setEndMarchTime(troopInfo.getStartMarchTime() + timeLeft);
        
        ExpeditionTroopService.instance.update(troopInfo);

        if (troopInfo.isRallyLeader()) {
            for (ExpeditionWarTroop partnerTroop : ExpeditionRallyService.instance.getPartnerTroops(troopInfo)) {
                partnerTroop.setMarchTime(marchTime);
                partnerTroop.setStartPosition(troopInfo.getStartPosition());
                partnerTroop.setStartMarchTime(troopInfo.getStartMarchTime());
                partnerTroop.setEndMarchTime(troopInfo.getEndMarchTime());
                ExpeditionTroopService.instance.update(partnerTroop);
            }
        }
        ExpeditionMarchingTroop marchingTroop = ExpeditionMarchingTroopManager.getInstance(troopInfo.getWarId()).getTroopWrite(troopInfo.getId());
        marchingTroop.setEndMarchTime(troopInfo.getEndMarchTime());
        marchingTroop.setMarchTime(marchTime);
        marchingTroop.addSpeedUpCount();
        marchingTroop.update();
        updateBattleOnSpeedUpMarching(troopInfo, oldEndMarchTime);
        updateTroopViewOnSpeedUpMarching(troopInfo);
        ExpeditionScheduleEventManager.instance.submit(new ExpeditionFinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.getTimeLeft(), troopInfo
                .getWarId()));
    }

    public void updateTroopViewOnSpeedUpMarching(ExpeditionWarTroop troopInfo) {
        ExpeditionMapNode mapNode = null;
        if (troopInfo.isRallyTroop() && !ExpeditionTroopService.instance.isWithdraw(troopInfo)) {
            mapNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getRallyNodeId());
        } else {
            mapNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        }
        boolean isEmptyExpeditionNode = mapNode.getDefendTroops().isEmpty() && (mapNode.isExpeditionBaseTower() || mapNode.isExpeditionBuffTower() || mapNode.isExpeditionWatchTower() || mapNode
                .isExpeditionMine());
        Set<Long> userIds = new HashSet<Long>();
        if (ExpeditionBattleService.instance.isEnemy(troopInfo, mapNode) || isEmptyExpeditionNode) {
            WorldExpeditionAlliance defendAlliance = WorldExpeditionAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                userIds.addAll(ExpeditionService.instance.findExpeditionMemberIdList(defendAlliance.getId()));
            }
            WorldExpeditionAlliance troopAlliance = WorldExpeditionAllianceManager.getInstance().getTroopAlliance(troopInfo);
            if (troopAlliance != null) {
                userIds.addAll(ExpeditionService.instance.findExpeditionMemberIdList(troopAlliance.getId()));
            }
        } else {
            WorldExpeditionAlliance defendAlliance = WorldExpeditionAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                userIds.addAll(ExpeditionService.instance.findExpeditionMemberIdList(defendAlliance.getId()));
            }
            for (WorldExpeditionAlliance attackAlliance : ExpeditionAllianceBattleManager.getInstance(troopInfo.getWarId()).getAttackingAlliances(mapNode)) {
                userIds.addAll(ExpeditionService.instance.findExpeditionMemberIdList(attackAlliance.getId()));
            }
        }
        userIds.add(troopInfo.getUserId());
        userIds.add(mapNode.getUserId());
        ExpeditionOptimizeManager.sendUpdateSpeedUpAllianceBattleTroopMessage(userIds, troopInfo);
    }

    private void updateBattleOnSpeedUpMarching(ExpeditionWarTroop troopInfo, long oldEndMarchTime) {
        ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        if (node.isInBattle()) {
            ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(node.getWarId()).getBattleRead(node.getBattleId());
            if (battle != null && !ExpeditionBattleService.instance.needWaitBattle(troopInfo, node)) {
                boolean fullData = oldEndMarchTime > battle.getFinishTime();
                ExpeditionBattleService.instance.addMarchingArmyToBattleWatcher(node, troopInfo.getId(), fullData);
            }
        }
    }

    public void returnStamina(ExpeditionWarTroop troopInfo) {
        if (troopInfo.getUsedStamina() > 0) {
            troopInfo.setUsedStamina(0);
            this.update(troopInfo);
        }
        if (troopInfo.getPetStamina() > 0) {
            troopInfo.setPetStamina(0);
            this.update(troopInfo);
        }
    }

    /**
     * 如果是本服的其他联盟玩家,撤退
     */
    public boolean isSameRealm(ExpeditionMapNode mapNode, ExpeditionWarTroop troopInfo) {
        if (UserInfo.NO_USER != mapNode.getUserId()) {
            WorldExpeditionUser troopUser = WorldExpeditionUserManager.getInstance().getUserRead(troopInfo.getUserId());
            WorldExpeditionUser defUser = WorldExpeditionUserManager.getInstance().getUserRead(mapNode.getUserId());
            if (defUser != null && defUser.getServerId() == troopUser.getServerId() && defUser.getAllianceId() != troopUser.getAllianceId()) {
                LoggerService.debug("war {} node {} defUser {} troopUser {} the same realm {}", troopInfo.getWarId(), mapNode.getId(), defUser.getId(), troopUser.getId(), defUser.getServerId());
                this.withdraw(troopInfo);
                return true;
            }
        }
        return false;
    }

    public void returnTroopItem(ExpeditionWarTroop troopInfo) {
    	RPCEWSyncReturnItem.Response response = new RPCEWSyncReturnItem.Response();
    	response.userItems = Lists.newArrayList();
    	for(Integer itemGid : troopInfo.getItemGids()) {
    		if(itemGid > 0) {
    			response.userItems.add(troopInfo.getUserId());
            	response.userItems.add((long)itemGid);
    		}
    	}
    	response.success = true;
    	WorldExpeditionMessageManager.instance.sendToUser(troopInfo.getUserId(), response);
    }
}
