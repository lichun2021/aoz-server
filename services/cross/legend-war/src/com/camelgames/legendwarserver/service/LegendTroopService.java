package com.camelgames.legendwarserver.service;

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
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.bean.LegendWarArmy;
import com.camelgames.legendwarserver.bean.LegendWarFighter;
import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.bean.LegendWarTitan;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.rpc.LegendCommonResponse;
import com.camelgames.legendwarserver.schedule.LegendFinishMarchEvent;
import com.camelgames.legendwarserver.schedule.LegendScheduleEvent;
import com.camelgames.legendwarserver.schedule.LegendScheduleEventManager;
import com.camelgames.legendwarserver.service.battle.LegendBattleService;
import com.camelgames.legendwarserver.world.LegendAllianceBattleManager;
import com.camelgames.legendwarserver.world.LegendBattle;
import com.camelgames.legendwarserver.world.LegendCityNode;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.LegendMapNodeTroopManager;
import com.camelgames.legendwarserver.world.LegendMarchingTroop;
import com.camelgames.legendwarserver.world.LegendMarchingTroopManager;
import com.camelgames.legendwarserver.world.LegendNpc1Node;
import com.camelgames.legendwarserver.world.LegendTowerManager;
import com.camelgames.legendwarserver.world.WorldLegendAlliance;
import com.camelgames.legendwarserver.world.WorldLegendAllianceManager;
import com.camelgames.legendwarserver.world.WorldLegendBattleManager;
import com.camelgames.legendwarserver.world.WorldLegendMessageManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class LegendTroopService {

    public static LegendTroopService instance;

    public GameStorageManager storageManager;

    public LegendTroopService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public List<LegendWarTroop> getTroopInfoListByWarId(long warId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + LegendWarTroop.EntryName + " where war_id=" + warId, LegendWarTroop.class, new Object[] {});
    }

    public List<LegendWarTroop> getTroopInfoList(long userId) {
        List<LegendWarTroop> ret = Lists.newArrayList();
        if (userId != UserInfo.NPC_USER) {
            WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
            List<LegendWarTroop> troops = storageManager.query(LegendWarTroop.class, userId);
            for (LegendWarTroop troop : troops) {
                if (troop.getWarId() == user.getJoinWarId()) {
                    ret.add(troop);
                }
            }
        }
        return ret;
    }

    public Map<Long, ReinforceUser> getReinforceUserViewList(long nodeId, long warId) {
        Map<Long, ReinforceUser> reinforceUser = Maps.newHashMap();
        for (LegendWarTroop troop : LegendTroopService.instance.getDefendTroopList(nodeId, warId)) {
            ReinforceUser tempUser = new ReinforceUser();
            WorldLegendUser worldUser = WorldLegendUserManager.getInstance().getUserRead(troop.getUserId());
            tempUser.setUserId(worldUser.getId());
            tempUser.setName(worldUser.getName());
            tempUser.setLevel(worldUser.getUserLevel());
            tempUser.setCustomIcon(worldUser.getCustomIcon());
            tempUser.setSystemIcon(worldUser.getSystemIcon());
            tempUser.setSoliders(troop.getSoldiers());
            if (LegendPetService.instance.soldiersConstainsPet(troop.getSoldiers())) {
                tempUser.setPet(LegendPetService.instance.getSpyPetList(troop.getUserId()));
                // TODO
                // tempUser.setPetSkills(PetService.instance.getSpyPetSkillList(troop.getUserId()));
                tempUser.setPetName(LegendPetService.instance.getSpyPetName(troop.getUserId()));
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

    public List<LegendWarTroop> getDefendTroopList(long nodeId, long warId) {
        LegendMapNode node = LegendMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
        List<LegendWarTroop> ret = new ArrayList<LegendWarTroop>();
        for (Entry<Long, Long> entry : node.getDefendTroops().entrySet()) {
            LegendWarTroop troop = LegendTroopService.instance.getTroopInfo(entry.getKey());
            if (troop != null) {
                ret.add(troop);
            } else {
                LoggerService.error("not found defend troop {} {} in {}", entry.getValue(), entry.getKey(), nodeId);
                LegendMapNodeTroopManager.removeDefendingTroop(node.getId(), node.getWarId(), entry.getKey());
            }
        }
        return ret;
    }

    public List<LegendWarTroop> getMarchingTroopList(long nodeId, long warId) {
        LegendMapNode node = LegendMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
        List<LegendWarTroop> ret = new ArrayList<LegendWarTroop>();
        for (Entry<Long, Long> entry : node.getMarchingTroops().entrySet()) {
            LegendWarTroop troop = LegendTroopService.instance.getTroopInfo(entry.getKey());
            if (troop != null) {
                ret.add(troop);
            } else {
                LoggerService.error("not found marching troop {} {} in {}", entry.getValue(), entry.getKey(), nodeId);
                LegendMapNodeTroopManager.removeMarchingTroop(node.getId(), node.getWarId(), entry.getKey());
            }
        }
        return ret;
    }

    public LegendWarTroop getTroopInfo(long troopId) {
        LegendWarTroop troop = storageManager.get(LegendWarTroop.class, troopId);
        if (troop == null) {
            LoggerService.debug("troop not found {}", troopId);
        }
        return troop;
    }

    public List<LegendWarTroop> getReinforceTroops(long uid) {
        List<LegendWarTroop> list = getTroopInfoList(uid);
        List<LegendWarTroop> result = new ArrayList<LegendWarTroop>();
        for (LegendWarTroop t : list) {
            if (t.getMarchType() == MarchType.reinforce) {
                result.add(t);
            }
        }

        return result;
    }

    public void delete(LegendWarTroop troopInfo) {
        StackTraceElement[] traceElements = new RuntimeException().getStackTrace();
        LoggerService.debug("remove troopInfo {}, user {}, when {} {} {} {}", new Object[] { troopInfo.getId(), troopInfo.getUserId(), traceElements[0].toString(), traceElements[1].toString(),
                traceElements[2].toString(), traceElements[3].toString() });
        storageManager.delete(troopInfo);
        LegendCommonResponse.addDeleteView(troopInfo.getUserId(), ViewTroop.class, troopInfo.getId());
    }

    public void update(LegendWarTroop troopInfo) {
        storageManager.update(troopInfo);
        LegendCommonResponse.addUpdateView(troopInfo.getUserId(), LegendViewService.instance.createTroopView(troopInfo));
        if (troopInfo.isRallyLeader()) {
            for (LegendWarTroop partnerTroop : LegendRallyService.instance.getPartnerTroops(troopInfo)) {
                if (troopInfo.getStatus() == partnerTroop.getStatus()) {
                    LegendCommonResponse.addUpdateView(partnerTroop.getUserId(), LegendViewService.instance.createRallyTroopView(troopInfo));
                }
            }
        }
    }

    public void create(LegendWarTroop troopInfo) {
        storageManager.create(troopInfo);
        LegendCommonResponse.addCreateView(troopInfo.getUserId(), LegendViewService.instance.createTroopView(troopInfo));
    }

    public int getMarchTime(LegendWarTroop troopInfo, LegendMapNode fromNode, LegendMapNode targetNode) {
        double distance = LegendMapNode.distance(fromNode, targetNode);
        Segment segment = LegendMapNode.getSegment(fromNode, targetNode);
        float pveMarchRate = 0f;
        if (troopInfo.getMarchType() == MarchType.attackLegendMonster || targetNode.isLegendMonster()) {
            pveMarchRate = troopInfo.getMarchPveRate();
        }
        double blacklandDistance = 0d;
        int marchTime = (int) ((Math.ceil((10 + (distance - blacklandDistance) / troopInfo.getMarchSpeed() + blacklandDistance / (GlobalConf.instance.getBlacklandSpeedRate() * troopInfo
                .getMarchSpeed()))) / (1 + pveMarchRate)) * Time.Second);
        LoggerService.debug("userId {} troop {} marchTime {} distance {} blacklandDistance {} marchSpeed {} pveMarchRate {}", troopInfo.getUserId(), troopInfo.getId(), marchTime, distance,
                blacklandDistance, troopInfo.getMarchSpeed(), pveMarchRate);

        return marchTime;
    }

    public void startTroop(LegendWarTroop troopInfo) {
        LegendMarchingTroop marchingTroop = LegendMarchingTroopManager.getInstance(troopInfo.getWarId()).getTroopWrite(troopInfo.getId());
        boolean create = marchingTroop == null;
        if (create) {
            marchingTroop = new LegendMarchingTroop(troopInfo.getId(), troopInfo.getWarId());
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
        marchingTroop.setWithdrawing(LegendTroopService.instance.isWithdraw(troopInfo));
        marchingTroop.genBlacklandIntersection();
        marchingTroop.setLastSpeedUpTime(0);
        marchingTroop.setSpeedUpCount(0);
        marchingTroop.setFighterAdvanceLevel(LegendFighterService.instance.getFighterAdvanceLevel(troopInfo.getUserId(), troopInfo.getFighterId()));
        marchingTroop.setFighterSkinGid(LegendFighterService.instance.getFighterSkinGid(troopInfo.getUserId(), troopInfo.getFighterId()));
        if (create) {
            marchingTroop.create();
        } else {
            marchingTroop.update();
        }
        addMarchingTroopInNode(marchingTroop);
        LoggerService.debug("troopInfo.getTimeLeft()=" + troopInfo.getTimeLeft());
        if (troopInfo.getTimeLeft() > 0) {
            LegendScheduleEventManager.instance.submit(new LegendFinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.getTimeLeft(), troopInfo.getWarId()));
        } else {
            new LegendFinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.getTimeLeft(), troopInfo.getWarId()).exec();
        }
    }

    public LegendWarTroop startMarch(LegendUserInfo userInfo, Map<Integer, Integer> soldiers, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource, float marchSpeed,
            float marchPveRate, int power, int troopPowerLimit) {
        return startMarch(userInfo, soldiers, null, targetNodeId, marchType, resource, marchSpeed, marchPveRate, power, troopPowerLimit);
    }

    public LegendWarTroop startMarch(LegendUserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource, float marchSpeed,
            float marchPveRate, int power, int troopPowerLimit) {
        if (marchType == MarchType.spy) {
            soldiers = null;
        }
        LegendWarNodeCity army = LegendCityNodeService.instance.getCity(userInfo.getId());
        if(army == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",userInfo.getId());
        }
        LegendWarTroop troopInfo = LegendArmyService.instance.createTroop(userInfo, soldiers, fighterId, marchSpeed, marchPveRate, power, troopPowerLimit);
        return startMarch(troopInfo, army.getNodeId(), targetNodeId, marchType, resource);
    }

    public LegendWarTroop startMarch(LegendWarTroop troopInfo, long fromNodeId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource) {
        return startMarch(troopInfo, fromNodeId, targetNodeId, marchType, resource, MarchTimeType.Calc);
    }

    public LegendWarTroop startMarch(LegendWarTroop troopInfo, long fromNodeId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource, MarchTimeType marchTimeType) {
        LegendMapNode fromNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(fromNodeId); // 锁起始点
        LegendMapNode targetNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(targetNodeId);
        if (targetNode.isCity()) {
            LegendUserInfo targetUser = LegendService.instance.findLegendUser(targetNode.getUserId());
            LegendWarNodeCity targetArmy = LegendCityNodeService.instance.getCity(targetNode.getUserId());
            if(targetArmy == null){
            	LoggerService.debug("startMarch targetArmy null userid:{} nodeId : {} warId: {}",targetNode.getUserId(),targetNode.getId(),targetNode.getWarId());
            }
            
            if(targetUser == null){
            	LoggerService.debug("startMarch targetUser null userid:{}",targetNode.getUserId(),targetNode.getId(),targetNode.getWarId());
            }
            
            if (troopInfo.getUserId() != targetUser.getId() && targetNode.getId() != targetArmy.getNodeId()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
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
            for (LegendWarTroop partnerTroop : LegendRallyService.instance.getPartnerTroops(troopInfo)) {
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
        LegendTroopService.instance.setTroopStatus(troopInfo, TroopStatus.marching);
        startTroop(troopInfo);
        return troopInfo;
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
        maxSoliderNum = (int) Math.ceil(maxSoliderNum * (1 + LegendBuffService.instance.getTroopSoldierLimitPercent(userId) / ConstantConfig.base_percent_value));
        LoggerService.debug("checkTroopSoldierCountLimit userId :{},buffAdd :{}",userId,LegendBuffService.instance.getTroopSoldierLimitPercent(userId) / ConstantConfig.base_percent_value);
        Assertion.isTrue(total <= maxSoliderNum, RPCErrorType.ErrorTroopSoliderLimit, "user %d troop solider limit ,max %d, current %d", userId, maxSoliderNum, total);
    }

    public LegendWarTroop startAttackMarch(LegendUserInfo user, List<Integer> list, Long fighterId, long targetNodeId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(user.getId());
        if(city == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",user.getId());
        }
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        LegendMapNode targetNode = LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(targetNodeId);
        if (targetNode.isCity()) {
            Assertion.isFalse(targetNode.hasProtect(), RPCErrorType.ErrorShieldOpen, "target user %d open peace shield", targetNode.getUserId());
        } else if (targetNode.isNpc9()) {

        } else {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        WorldLegendAlliance targetNodeAlliance = WorldLegendAllianceManager.getInstance().getMapNodeAlliance(targetNode);
        if (targetNodeAlliance != null) {
        }

        LegendOfflineMsgService.instance.pushOffline(targetNode.getUserId(), NoticeType.AttackBegin, targetNode.getTypeId());
        LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(LegendCityNodeService.instance.getCityNode(user.getId())).removeProtect();

        return startMarch(user, soldiers, fighterId, targetNode.getId(), MarchType.attack, null, marchSpeed, marchPveRate, power, troopPowerLimit);
    }

    public void startAttackLegendMonsterMarch(LegendUserInfo user, List<Integer> list, Long fighterId, long targetNodeId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(user.getId());
        if(city == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",user.getId());
        }
        Map<Integer, Integer> soliders = GameUtility.convertIntListToMap(list);
        LegendMapNode targetNode = LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(targetNodeId);
        Assertion.isTrue(targetNode.isLegendMonster(), RPCErrorType.ErrorDataError, "node:{} type:{}is not actNpcNode", targetNodeId, targetNode.getType());
        startMarch(user, soliders, fighterId, targetNodeId, MarchType.attackLegendMonster, null, marchSpeed, marchPveRate, power, troopPowerLimit);
    }

    public void startMonsterMarch(LegendUserInfo user, List<Integer> list, Long fighterId, long targetNodeId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(user.getId());
        if(city == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",user.getId());
        }
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        LegendMapNode targetNode = LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(targetNodeId);
        if (!targetNode.isNpc1()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        startMarch(user, soldiers, fighterId, targetNodeId, MarchType.npc, null, marchSpeed, marchPveRate, power, troopPowerLimit);
    }

    public void startSpyMartch(LegendUserInfo user, long targetNodeId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(user.getId());
        if(city == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",user.getId());
        }
        List<Long> friends = LegendService.instance.findLegendMemberIdList(user.getAllianceId());

        LegendMapNode targetNode = LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(targetNodeId);

        Assertion.isFalse(targetNode.isInBattle(), RPCErrorType.ErrorDataError, "target %d is in battle, cannot spy", targetNode.getId());
        LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(LegendCityNodeService.instance.getCityNode(user.getId())).removeProtect();

        WorldLegendAlliance targetNodeAlliance = WorldLegendAllianceManager.getInstance().getMapNodeAlliance(targetNode);
        if (targetNodeAlliance != null) {
        }

        if (targetNode.isNpc()) {
            throw RPCExceptions.unknow();
        } else if (targetNode.isCity()) {
            LegendUserInfo spyUser = LegendService.instance.findLegendUser(targetNode.getUserId());
            if (spyUser != null) {
                Assertion.isTrue(canUserSpy(user, spyUser.getCityLevel()), RPCErrorType.ErrorSpyLevelLimit, "user can not spy city. userId: %d, spy city level %d", user.getId(), spyUser.getCityLevel());
            } else {
                LoggerService.error("");
            }
            LegendOfflineMsgService.instance.pushOffline(targetNode.getUserId(), NoticeType.BeSpyed, 0);
        }

        LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(LegendCityNodeService.instance.getCityNode(user.getId())).removeProtect();

        LegendTroopService.instance.startMarch(user, null, targetNodeId, MarchType.spy, null, marchSpeed, marchPveRate, power, troopPowerLimit);
    }

    private boolean canUserSpy(LegendUserInfo user, int spyCityLevel) {
        SpyLimitConf spyLimitConf = ConfigManager.getInstance().getSpyLimitConf(user.getCityLevel());
        if (spyLimitConf != null) {
            return spyLimitConf.getSpyCityLevel() >= spyCityLevel;
        }
        return true;
    }

    public void startReinforceMartch(LegendUserInfo user, List<Integer> soldiersList, Long fighterId, long targetNodeId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(user.getId());
        if(city == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",user.getId());
        }
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(soldiersList);
        LegendMapNode targetNode = LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(targetNodeId);
        if (targetNode.isCity()) {
            if (targetNode.getDefendTroops().values().contains(user.getId())) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        } else if (targetNode.isNpc9()) {
            LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(LegendCityNodeService.instance.getCityNode(user.getId())).removeProtect();
        } else {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        if (LegendBattleService.instance.isEnemy(targetNode.getUserId(), user.getId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        LegendTroopService.instance.startMarch(user, soldiers, fighterId, targetNodeId, MarchType.reinforce, null, marchSpeed, marchPveRate, power, troopPowerLimit);
    }

    public void safeRemove(LegendWarTroop troopInfo) {
        if (troopInfo.isRallyLeader()) {
            this.withdrawAllAttackingRallyPartnerTroops(troopInfo);
            LegendRallyService.instance.removeRallyLeader(troopInfo);
        }
        if (troopInfo.isRallyPartner()) {
            LegendRallyService.instance.removeRallyPartner(troopInfo);
        }

        LegendArmyService.instance.returnTroopSoldiers(troopInfo);
        removeTroopInfo(troopInfo);
        LegendTitanService.instance.titanBack(troopInfo.getUserId(), troopInfo.getId());
        LegendFighterService.instance.FighterBackFromTroop(troopInfo.getUserId(), troopInfo.getId());
        LegendArmyService.instance.updateViewLWUserData(troopInfo.getUserId());
    }

    public void withdraw(LegendWarTroop troopInfo, MarchTimeType marchTimeType) {
        if (isWithdraw(troopInfo)) {
            if (troopInfo.getEndMarchTime() < Time.nowLong()) {
                LoggerService.error("found withdraw arrived troop withdraw again, {} {}", troopInfo.getUserId(), troopInfo.getId());
                safeRemove(troopInfo);
            } else {
                LoggerService.error("found withdraw not arrived troop withdraw again, {} {}", troopInfo.getUserId(), troopInfo.getId());
            }
            return;
        }
        LegendMapNodeManager.getInstance(troopInfo.getWarId()).lockNode(troopInfo.getToNodeId()); // 锁起始点

        LegendMapNode toNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        LegendMapNode fromNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        LegendUserInfo user = LegendService.instance.findLegendUser(troopInfo.getUserId());
        returnStamina(troopInfo);

        boolean isToCity = troopInfo.getToNodeId() == LegendCityNodeService.instance.getCityNode(user.getId());
        boolean sameNode = troopInfo.getToNodeId() == troopInfo.getFromNodeId();
        if (isToCity || sameNode) {
            safeRemove(troopInfo);
        } else {
            fromNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(LegendCityNodeService.instance.getCityNode(user.getId()));
            if (troopInfo.isRallyLeader()) {
                withdrawAllAttackingRallyPartnerTroops(troopInfo);
                LegendRallyService.instance.removeRallyLeader(troopInfo);
            }
            if (troopInfo.isRallyPartner()) {
                LegendRallyService.instance.removeRallyPartner(troopInfo);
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

    public void withdraw(LegendWarTroop troopInfo) {
        withdraw(troopInfo, MarchTimeType.Calc);
    }

    public List<LegendMapNode> getTroopMapNodes(LegendWarTroop troopInfo) {
        long[] nodeIds = new long[] { troopInfo.getFromNodeId(), troopInfo.getToNodeId() };
        Arrays.sort(nodeIds);
        List<LegendMapNode> nodes = new ArrayList<LegendMapNode>();
        for (long nodeId : nodeIds) {
            nodes.add(LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(nodeId));
        }
        return nodes;
    }

    private void removeTroopInfo(LegendWarTroop troopInfo) {
        removeMarchingTroop(troopInfo);
        removeWaitingAttackTroopInNode(troopInfo);
        removeDefencingTroopInNode(troopInfo);
        removeRallyTroopInNode(troopInfo);
        delete(troopInfo);
    }

    public void removeDefencingTroopInNode(LegendWarTroop troopInfo) {
        List<LegendMapNode> nodes = getTroopMapNodes(troopInfo);
        for (LegendMapNode node : nodes) {
            if (node.getDefendTroops().containsKey(troopInfo.getId())) {
                LegendTowerManager.instance.beforeRemoveDefenceTroop(node, troopInfo);
                LegendMapNodeTroopManager.removeDefendingTroop(node.getId(), troopInfo.getWarId(), troopInfo.getId());
                LegendTowerManager.instance.afterRemoveDefenceTroop(node, troopInfo);
                if (node.getUserId() == UserInfo.NO_USER) {
                    LegendAllianceBattleManager.getInstance(troopInfo.getWarId()).removeAllianceBattleWithDefendingTroop(troopInfo, node);
                }
                LegendAllianceBattleManager.getInstance(troopInfo.getWarId()).delete(troopInfo);
                if (node.isCity()) {
                    LegendCommonResponse.getUpdate(node.getUserId()).reinforced = LegendMapNodeManager.getInstance(troopInfo.getWarId()).isReinfored(LegendMapNodeManager.getInstance(troopInfo
                            .getWarId()).getMapNodeRead(node.getId())) ? 1 : 0;
                } else {
                    resortDefendsTroops(node);
                }
                if (node.getId() == troopInfo.getFromNodeId()) {
                    LoggerService.debug("troop id {} user {} found in from node {} defending troops", troopInfo.getId(), troopInfo.getUserId(), node.getId());
                }
            }
        }
    }

    public void resortDefendsTroops(LegendMapNode node) {
        if (!node.getDefendTroops().isEmpty()) {
            long maxRallyCountTroop = 0;
            int maxCount = 0;
            Map<Long, Long> troops = node.getDefendTroops();
            for (long troopId : troops.keySet()) {
                long userId = troops.get(troopId);
                int count = LegendRallyService.instance.getMaxRallySoldierCount(userId);
                if (maxCount < count) {
                    maxCount = count;
                    maxRallyCountTroop = troopId;
                }
            }
            LegendMapNodeTroopManager.setFirstDefendTroop(node.getId(), node.getWarId(), maxRallyCountTroop);
        }
    }

    public void addDefencingTroopInNode(LegendWarTroop troopInfo) {
        removeMarchingTroop(troopInfo);
        removeWaitingAttackTroopInNode(troopInfo);
        LegendMapNode node = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        LegendTowerManager.instance.beforeAddDefenceTroop(node, troopInfo);
        LegendMapNodeTroopManager.addDefendingTroop(node.getId(), node.getWarId(), troopInfo.getId(), troopInfo.getUserId());
        LegendTowerManager.instance.afterAddDefenceTroop(node, troopInfo);
        LegendAllianceBattleManager.getInstance(troopInfo.getWarId()).add(troopInfo);
        if (node.isCity()) {
            LegendCommonResponse.getUpdate(node.getUserId()).reinforced = LegendMapNodeManager.getInstance(troopInfo.getWarId()).isReinfored(LegendMapNodeManager.getInstance(troopInfo.getWarId())
                    .getMapNodeRead(node.getId())) ? 1 : 0;
        }
    }

    public void removeWaitingAttackTroopInNode(LegendWarTroop troopInfo) {
        List<LegendMapNode> nodes = getTroopMapNodes(troopInfo);
        for (LegendMapNode node : nodes) {
            if (node.getWaitingAttackTroops().containsKey(troopInfo.getId())) {
                LegendMapNodeTroopManager.removeWaitingAttackTroop(node.getId(), node.getWarId(), troopInfo.getId(),null);
                LegendAllianceBattleManager.getInstance(troopInfo.getWarId()).delete(troopInfo);
                if (node.getId() == troopInfo.getFromNodeId()) {
                    LoggerService.debug("troop id {} user {} found in from node {} attacking troops", troopInfo.getId(), troopInfo.getUserId(), node.getId());
                }
            }
        }
    }

    public void addWaitingAttackTroopInNode(LegendWarTroop troopInfo) {
        LegendMapNodeTroopManager.addWaitingAttackTroop(troopInfo.getToNodeId(), troopInfo.getWarId(), troopInfo.getId(), troopInfo.getUserId());
        LegendAllianceBattleManager.getInstance(troopInfo.getWarId()).add(troopInfo);
    }

    public void removeRallyTroopInNode(LegendWarTroop troopInfo) {
        if (troopInfo.isRallyTroop()) {
            LegendMapNode node = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getRallyNodeId());
            if (node != null && node.getRallyingTroops().containsKey(troopInfo.getId())) {
                LegendTowerManager.instance.removeRallyTroop(node, troopInfo);
                LegendMapNodeTroopManager.removeRallyingTroop(node.getId(), troopInfo.getWarId(), troopInfo.getId());
                LegendAllianceBattleManager.getInstance(troopInfo.getWarId()).delete(troopInfo);
            }
        }
    }

    public void addOrUpdateRallyingTroopInNode(LegendWarTroop troopInfo) {
        if (troopInfo.isRallyTroop()) {
            LegendMapNode node = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getRallyNodeId());
            LegendTowerManager.instance.addRallyTroop(node, troopInfo);
            LegendMapNodeTroopManager.addRallyingTroop(node.getId(), troopInfo.getWarId(), troopInfo.getId(), troopInfo.getUserId());
            LegendAllianceBattleManager.getInstance(troopInfo.getWarId()).add(troopInfo);
        }
    }

    public void addMarchingTroopInNode(LegendMarchingTroop troop) {
        LegendMapNode toNode = LegendMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.getTo());
        LegendWarTroop troopInfo = this.getTroopInfo(troop.getId());
        if (toNode.isInBattle()) {
            // to node 没锁有可能有脏数据
            LegendBattle battle = WorldLegendBattleManager.getInstance(toNode.getWarId()).getBattleRead(toNode.getBattleId());
            if (battle != null && !LegendBattleService.instance.needWaitBattle(troopInfo, toNode)) {
                LegendBattleService.instance.addMarchingArmyToBattleWatcher(toNode, troop.getId(), true);
            }
        }
        LegendTowerManager.instance.addMarchingTroop(toNode, troopInfo);
        LegendMapNodeTroopManager.addMarchingTroop(troop.getTo(), troopInfo.getWarId(), troop.getId(), troop.getUserId());
        LegendAllianceBattleManager.getInstance(troopInfo.getWarId()).add(troopInfo);
    }

    public void removeMarchingTroop(LegendWarTroop troopInfo) {
        LegendMarchingTroop troop = LegendMarchingTroopManager.getInstance(troopInfo.getWarId()).getTroopWrite(troopInfo.getId());
        if (troop != null) {
            troop.delete();
            List<LegendMapNode> nodes = getTroopMapNodes(troopInfo);
            for (LegendMapNode node : nodes) {
                if (node.getMarchingTroops().containsKey(troopInfo.getId())) {
                    LegendTowerManager.instance.removeMarchingTroop(node, troopInfo);
                    LegendMapNodeTroopManager.removeMarchingTroop(node.getId(), troopInfo.getWarId(), troopInfo.getId());
                    if (node.isInBattle()) {
                        if (troopInfo.getStatus() == TroopStatus.marching) {
                            LegendBattleService.instance.removeMarchingArmyToBattle(node, troop);
                        }
                    }

                    LegendAllianceBattleManager.getInstance(troopInfo.getWarId()).delete(troopInfo);

                    if (node.getId() == troopInfo.getFromNodeId()) {
                        LoggerService.debug("troop id {} user {} found in from node {} marching troops", troopInfo.getId(), troopInfo.getUserId(), node.getId());
                    }
                }
            }
        }
    }

    public void arriveNode(LegendWarTroop troopInfo) {
        LegendUserInfo troopUser = LegendService.instance.findLegendUser(troopInfo.getUserId());
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
        LegendTroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);

        boolean isEnemy = LegendBattleService.instance.isEnemy(troopUser, mapNode);
        boolean isNodeInBattle = mapNode.isInBattle();
        boolean isWarTroop = !mapNode.isNpc() && troopInfo.canJoinPVPBattle();
        if (isWarTroop) {
            if (isNodeInBattle) {
                if (LegendBattleService.instance.needWaitBattle(troopInfo, mapNode)) {
                    LegendBattleService.instance.waitBattle(troopInfo);
                } else {
                    LegendBattleService.instance.joinBattle(troopInfo, mapNode);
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
        LegendWarTroop troopInfo = getTroopInfo(troopId);
        if(troopInfo == null)
        	return;
        LegendMarchingTroop troop = LegendMarchingTroopManager.getInstance(troopInfo.getWarId()).getTroopWrite(troopId);
        if (troop == null) {
            return;
        }

        if (troop.getTo() != troopInfo.getToNodeId()) {
            throw RPCExceptions.unknow();
        }
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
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
    public void spyNode(LegendWarTroop troopInfo, LegendMapNode toNode) {
        if (toNode.isEmpty()) {
            LegendMailService.instance.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.NodeEmpty);
        } else {
            if (LegendBattleService.instance.isEnemy(troopInfo, toNode)) {
                if (toNode.isInBattle()) {
                    LegendMailService.instance.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.Battle);
                } else if (toNode.hasFog()) {
                    LegendMailService.instance.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.Fog);
                } else if (toNode.hasProtect()) {
                    LegendMailService.instance.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.Protect);
                } else {
                    LegendMailService.instance.sendSpyActiveMailSuccess(troopInfo, toNode);
                    LegendMailService.instance.sendSpyPassiveMail(troopInfo, toNode);
                }
            }
        }
        withdraw(troopInfo);
    }

    public void enterNode(LegendWarTroop troopInfo, LegendMapNode mapNode) {
        LegendTroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);
        if (mapNode.isBlock() || mapNode.isEmpty()) {
            withdraw(troopInfo);
            return;
        }
        switch (mapNode.getType()) {
        case mapNpc9:
            if (troopInfo.isRallyLeader()) {
                LegendRallyService.instance.rallyReinforce(troopInfo);
            } else {
                enterReinforceNode(troopInfo);
            }
            break;
        case mapCity:
            arriveCity(troopInfo, (LegendCityNode) mapNode);
            break;
        case mapNpc1:
            LegendNpcService.instance.arriveNpc1(troopInfo, (LegendNpc1Node) mapNode);
            break;
        default:
            throw RPCExceptions.unknow();
        }
    }

    private void attackNode(LegendWarTroop troopInfo, LegendMapNode mapNode) {
        if (mapNode.hasProtect()) {
            this.withdraw(troopInfo);
        } else {
            if (!LegendBattleService.instance.isEnemy(troopInfo, mapNode)) {
                this.withdraw(troopInfo);
            } else {
                LegendBattleService.instance.startBattle(mapNode);
                LegendBattleService.instance.joinBattle(troopInfo, mapNode);
            }
        }
    }

    private void arriveCity(LegendWarTroop troopInfo, LegendCityNode cityNode) {
        if (cityNode.getUserId() == troopInfo.getUserId()) {
            update(troopInfo);
            safeRemove(troopInfo);

            if (troopInfo.getMarchType() == MarchType.spy) {
                LegendOfflineMsgService.instance.pushOffline(troopInfo.getUserId(), NoticeType.SpyTroopReturnCity, 0);
            } else if (troopInfo.getMarchType() == MarchType.attack) {
                LegendOfflineMsgService.instance.pushOffline(troopInfo.getUserId(), NoticeType.AttackReturn, 0);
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
                LegendRallyService.instance.joinRally(troopInfo);
                break;
            default:
                withdraw(troopInfo);
                break;
            }
        }
    }

    public void enterReinforceNode(final LegendWarTroop troopInfo) {
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
        LegendTroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);

        if (troopInfo.getMarchType() == MarchType.spy) {
            spyNode(troopInfo, mapNode);
            return;
        }
        if (LegendBattleService.instance.isEnemy(troopInfo, mapNode)) {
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
        final LegendUserInfo troopUser = LegendService.instance.findLegendUser(troopInfo.getUserId());
        // 判断目标玩家是否满足被协防的条件
        if (mapNode.getType() == GlobalType.mapCity) {
            LegendCommonResponse.getUpdate(mapNode.getUserId()).reinforced = 1;
        }

        int reforcementLeftCount = getReforcementSoliderCountLeft(mapNode, troopInfo);
        if (reforcementLeftCount <= 0) {
            LegendScheduleEventManager.instance.submit(new LegendScheduleEvent() {
                @Override
                public void exec() {
                    WorldLegendMessageManager.instance.sendToUser(troopInfo.getUserId(), LegendViewService.instance.createReinforceSoldierLimitErrorResponse(troopUser));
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
            LegendWarTroop withdrawTroop = troopInfo.clone();
            withdrawTroop.clearResource();
            withdrawTroop.setSoldiers(backSoliderMap);
            LegendTroopService.instance.create(withdrawTroop);
            LegendScheduleEventManager.instance.submit(new LegendScheduleEvent() {

                @Override
                public void exec() {
                    WorldLegendMessageManager.instance.sendToUser(troopInfo.getUserId(), LegendViewService.instance.createReinforceSoldierLimitErrorResponse(troopUser));
                }

            });
            withdraw(withdrawTroop);
            troopInfo.setSoldiers(reforcementSoliderMap);
            LegendTroopService.instance.update(troopInfo);
            List<LegendWarTitan> titans = LegendTitanService.instance.getTitans(troopInfo.getUserId());
            for (LegendWarTitan titan : titans) {
                if (backSoliderMap.getOrDefault(titan.getGid(), 0) > 0) {
                    titan.setTroopId(withdrawTroop.getId());
                    LegendTitanService.instance.updateTitan(titan);
                }
            }
            for (Entry<Integer, Integer> entry : backSoliderMap.entrySet()) {
                if (GlobalType.isFighter(entry.getKey()) && entry.getValue() > 0) {
                    LegendWarFighter fighter = LegendFighterService.instance.getFighter(troopInfo.getUserId(), withdrawTroop.getFighterId());
                    fighter.setTroopId(withdrawTroop.getId());
                    LegendFighterService.instance.updateFighter(fighter);
                }
            }
        }
        addDefencingTroopInNode(troopInfo);
    }

    public static void main(String[] args) {
        int i = 500;
        double c = i / 1000.0f;
        System.out.println(c);
    }

    private double getSendTitanSoldierPencentLimit(int cityLevel) {
        List<Integer> titanBattleLimit = GlobalConf.instance.getTitanBattleLimit();
        double soldierPencentLimit = cityLevel <= ConfUtil.getDataLevel(titanBattleLimit.get(0)) ? titanBattleLimit.get(1) / ConstantConfig.base_percent_value :
                titanBattleLimit.get(2) / ConstantConfig.base_percent_value;
        return soldierPencentLimit;
    }

    public void createCityDefenceTroop(LegendMapNode node) {
        if (!node.isCity()) {
            throw RPCExceptions.unknow();
        }
        LegendUserInfo userInfo = LegendService.instance.findLegendUser(node.getUserId());

        Map<Integer, Integer> soldiers = Maps.newHashMap(LegendArmyService.instance.getUserArmySoldiers(userInfo.getId()));
        int soldiersCount = WarriorConfManager.getInstance().getSoldierCount(soldiers);
        if (soldiersCount >= GlobalConf.instance.getTitanDefendSoldierLimit()) {
            List<LegendWarTitan> titans = LegendTitanService.instance.getTitans(userInfo.getId());
            for(LegendWarTitan titan : titans) {
                if(titan.isTitanIdle()) {
                    soldiers.put(titan.getGid(), 1);
                }
            }
        }
        Long fighterId = null;
        if (soldiersCount >= GlobalConf.instance.getFighterDefendSoldierLimit()) {
            LegendWarFighter fighter = LegendFighterService.instance.findHighestPowerFighter(userInfo.getId());
            if (fighter != null) {
                soldiers.put(fighter.getGid(), 1);
                fighterId = fighter.getGameFighterId();
            }
        }
        LegendWarArmy army = LegendArmyService.instance.getUserArmy(userInfo.getId());
        Map<Integer, Integer> puppets = army.getPuppetMap();
        army.clearPuppet();
        LegendArmyService.instance.update(army);
        soldiers.putAll(puppets);
        LegendWarTroop troopInfo = LegendArmyService.instance.createTroop(userInfo, soldiers, fighterId, 0, 0, 0, 0);
        troopInfo.setFromNodeId(node.getId());
        troopInfo.setToNodeId(node.getId());
        troopInfo.setMarchType(MarchType.defence);
        this.update(troopInfo);
        LegendTroopService.instance.setTroopStatus(troopInfo, TroopStatus.battle);
        LegendTroopService.instance.addDefencingTroopInNode(troopInfo);
    }

    public void processLogin(long userId) {
        List<LegendWarTroop> troopInfos = this.getTroopInfoList(userId);
        for (LegendWarTroop troopInfo : troopInfos) {
            try {
                LegendMapNode mapNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());

                switch (troopInfo.getStatus()) {
                case rallying:
                    if (troopInfo.isRallyPartner() && Time.nowLong() - troopInfo.getEndMarchTime() > 15000) {
                        LegendWarTroop leaderTroopInfo = LegendRallyService.instance.getLeaderTroop(troopInfo);
                        if (leaderTroopInfo == null) {
                            LoggerService.error("not found leader troopinfo in rallying, id {}, user {} node {}, withdraw it!", new Object[] { troopInfo.getId(), troopInfo.getUserId(), mapNode
                                    .getId() });
                            LegendTroopService.instance.withdraw(troopInfo);
                        }
                    }
                    break;
                case marching:
                    if (Time.nowLong() - troopInfo.getEndMarchTime() > 120000) {
                        LoggerService.error("found timeout troopinfo in marching, id {}, user {} node {}, withdraw it!", new Object[] { troopInfo.getId(), troopInfo.getUserId(), mapNode.getId() });
                        LegendTroopService.instance.withdraw(troopInfo);
                    }
                    break;
                case waitingAttack:
                    if (Time.nowLong() - troopInfo.getEndMarchTime() > 600000) {
                        if (!mapNode.isInBattle()) {
                            LoggerService.error("found troopinfo in waitingAttack without battle object, id {}, user {} node {}, withdraw it!", new Object[] { troopInfo.getId(), troopInfo.getUserId(),
                                    mapNode.getId() });
                            LegendTroopService.instance.withdraw(troopInfo);
                        } else {
                            LegendBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                    }
                    break;
                case battle:
                    if (Time.nowLong() - troopInfo.getEndBattleTime() > 600000) {
                        if (!mapNode.isInBattle()) {
                            LoggerService.error("found troopinfo in battle without battle object, id {}, user {} node {}, safeRemove it!", new Object[] { troopInfo.getId(), troopInfo.getUserId(),
                                    mapNode.getId() });
                            LegendTroopService.instance.safeRemove(troopInfo);
                        } else {
                            LegendBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                    }
                    break;
                case stay:
                    switch (troopInfo.getMarchType()) {
                    case defence:
                        if (!mapNode.isInBattle()) {
                            this.safeRemove(troopInfo);
                        } else {
                            LegendBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                        break;
                    case reinforce:
                        if (mapNode.getId() == LegendCityNodeService.instance.getCityNode(userId)) {
                            this.safeRemove(troopInfo);
                        } else if (!mapNode.getDefendTroops().containsKey(troopInfo.getId())) {
                            LegendTroopService.instance.enterReinforceNode(troopInfo);
                        }
                        if (mapNode.isInBattle()) {
                            LegendBattleService.instance.checkBattleIsFailed(mapNode);
                        }
                        break;
                    case attack:
                        LegendTroopService.instance.withdraw(troopInfo);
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
                LegendTroopService.instance.withdraw(troopInfo);
            }
        }
    }

    public void recallMarch(long userId, long troopId) {
        LegendWarTroop troopInfo = getTroopInfo(troopId);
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
        LegendWarTroop troopInfo = this.getTroopInfo(troopId);
        troopInfo.setMarchType(MarchType.sendback);
        update(troopInfo);
        LegendMapNode defCity = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
        if (defCity.isInBattle()) {
            return;
        }
        withdraw(troopInfo, marchTimeType);
    }

    public void sendBackRally(LegendWarTroop troopInfo) {
        LegendMapNode defCity = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeWrite(troopInfo.getToNodeId());
        if (defCity.isInBattle()) {
            return;
        }
        withdraw(troopInfo);
    }

    public int getUserTroopFightPower(LegendUserInfo user) {
        int result = 0;
        List<LegendWarTroop> list = getTroopInfoList(user.getId());
        for (LegendWarTroop t : list) {
            result += WarriorConfManager.getInstance().getWarriorPower(t.getSoldiers());
        }
        return result;
    }

    public void setTroopStatus(LegendWarTroop troopInfo, TroopStatus status) {
        troopInfo.setStatus(status);
        LegendTroopService.instance.update(troopInfo);
    }

    public List<LegendWarTroop> getReinforcingTroops(LegendMapNode node) {
        List<LegendWarTroop> ret = new ArrayList<LegendWarTroop>();
        for (Entry<Long, Long> entry : node.getDefendTroops().entrySet()) {
            if (entry.getValue() != node.getUserId()) {
                LegendWarTroop troopInfo = getTroopInfo(entry.getKey());
                if (troopInfo != null) {
                    ret.add(troopInfo);
                }
            }
        }
        return ret;
    }

    public void safeRemoveTroops(long userId) {
        List<LegendWarTroop> troops = LegendTroopService.instance.getTroopInfoList(userId);
        for (LegendWarTroop troop : troops) {
            LegendTroopService.instance.safeRemove(troop);
        }
    }

    public boolean isToSelfCity(LegendWarTroop troopInfo) {
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        return (mapNode.getUserId() == troopInfo.getUserId() && mapNode.isCity());
    }

    public boolean isWithdraw(LegendWarTroop troopInfo) {
        return LegendTroopService.instance.isToSelfCity(troopInfo);
    }

    /**
     * 退盟时,召回所有已经驻防在联盟建筑, 联盟其他玩家, 或者正在采集超级采集点的部队
     */
    public void recallTroopsWhenLeaveAlliance(long allianceId, long userId) {
        List<LegendWarTroop> troops = LegendTroopService.instance.getTroopInfoList(userId);
        for (LegendWarTroop troop : troops) {
            if (troop.getStatus() == TroopStatus.stay) {
                LegendMapNode tempNode = LegendMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.getToNodeId());
                if (LegendBattleService.instance.isEnemy(userId, tempNode))
                    LegendTroopService.instance.withdraw(troop);
            }
        }
    }

    /**
     * 退盟时,遣返所有已经驻防的友军
     */
    public void deportacionTroopsWhenLeaveAlliance(LegendUserInfo userInfo) {
        Set<LegendWarTroop> troops = Sets.newHashSet();
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(userInfo.getId());
        if(city == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",userInfo.getId());
        }
        LegendMapNode node = LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeRead(LegendCityNodeService.instance.getCityNode(userInfo.getId()));
        for (LegendWarTroop troop : LegendTroopService.instance.getDefendTroopList(node.getId(), city.getWarId())) {
            if (LegendBattleService.instance.isEnemy(troop.getUserId(), userInfo.getId())) {
                troops.add(troop);
            }
        }
        for (LegendWarTroop troopInfo : troops) {
            LegendTroopService.instance.withdraw(troopInfo);
        }
    }

    public int getReforcementSoliderCountLeft(LegendMapNode mapNode, LegendWarTroop troopInfo) {
        int reforcementCapacity = getReforcementSoliderMaxCount(mapNode, troopInfo);
        int count = 0;
        for (LegendWarTroop troop : LegendTroopService.instance.getDefendTroopList(mapNode.getId(), mapNode.getWarId())) {
            if (mapNode.isCity() && troop.getUserId() == mapNode.getUserId()) {
                continue;
            }
            count += troop.getSoldierPop();
        }

        return reforcementCapacity - count;
    }

    public int getReforcementSoliderMaxCount(LegendMapNode mapNode, LegendWarTroop troopInfo) {
        int reforcementCapacity = 0;
        if (mapNode.getType() != null) {
            switch (mapNode.getType()) {
            case mapCity:
                WorldLegendUser wu = WorldLegendUserManager.getInstance().getUserRead(mapNode.getUserId());
                if (wu == null) {
                    LoggerService.error("getReforcementSoliderMaxCount in cityNode not found user, {} {}", mapNode.getId(), mapNode.getUserId());
                    reforcementCapacity = 0;
                } else {
                    reforcementCapacity = wu.getMaxReinforce();
                }
                break;
            case mapNpc9:
                List<Long> userIds = Lists.newArrayList();
                if (troopInfo != null) {
                    userIds.add(troopInfo.getUserId());
                }
                userIds.addAll(mapNode.getDefendTroops().values());
                for (long userId : userIds) {
                    int count = LegendRallyService.instance.getMaxRallySoldierCount(userId);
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

    public void withdrawAllAttackingRallyPartnerTroops(LegendWarTroop leaderTroop) {
        for (LegendWarTroop partnerTroop : LegendRallyService.instance.getPartnerTroops(leaderTroop)) {
            if (partnerTroop != null) {
                if (partnerTroop.isRallyPartnerInRallyMarching() || partnerTroop.isRallyPartnerInWaiting()) {
                    this.withdraw(partnerTroop);
                }
            }
        }
    }

    public void speedUpTroop(LegendWarTroop troopInfo, int timeLeft, int marchTime) {
        long oldEndMarchTime = troopInfo.getEndMarchTime();
        troopInfo.setMarchTime(marchTime);
        troopInfo.setStartPosition(troopInfo.getCurrentPosition());
        troopInfo.setStartMarchTime(Time.nowLong());
        troopInfo.setEndMarchTime(troopInfo.getStartMarchTime() + timeLeft);
        LegendTroopService.instance.update(troopInfo);

        if (troopInfo.isRallyLeader()) {
            for (LegendWarTroop partnerTroop : LegendRallyService.instance.getPartnerTroops(troopInfo)) {
                partnerTroop.setMarchTime(marchTime);
                partnerTroop.setStartPosition(troopInfo.getStartPosition());
                partnerTroop.setStartMarchTime(troopInfo.getStartMarchTime());
                partnerTroop.setEndMarchTime(troopInfo.getEndMarchTime());
                LegendTroopService.instance.update(partnerTroop);
            }
        }
        LegendMarchingTroop marchingTroop = LegendMarchingTroopManager.getInstance(troopInfo.getWarId()).getTroopWrite(troopInfo.getId());
        marchingTroop.setEndMarchTime(troopInfo.getEndMarchTime());
        marchingTroop.setMarchTime(marchTime);
        marchingTroop.addSpeedUpCount();
        marchingTroop.update();
        updateBattleOnSpeedUpMarching(troopInfo, oldEndMarchTime);
        updateTroopViewOnSpeedUpMarching(troopInfo);
        LegendScheduleEventManager.instance.submit(new LegendFinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.getTimeLeft(), troopInfo.getWarId()));
    }

    public void updateTroopViewOnSpeedUpMarching(LegendWarTroop troopInfo) {
        LegendMapNode mapNode = null;
        if (troopInfo.isRallyTroop() && !LegendTroopService.instance.isWithdraw(troopInfo)) {
            mapNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getRallyNodeId());
        } else {
            mapNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        }
        boolean isEmptyNpc9Node = mapNode.getDefendTroops().isEmpty() && mapNode.isNpc9();
        Set<Long> userIds = new HashSet<Long>();
        if (LegendBattleService.instance.isEnemy(troopInfo, mapNode) || isEmptyNpc9Node) {
            WorldLegendAlliance defendAlliance = WorldLegendAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                userIds.addAll(LegendService.instance.findLegendMemberIdList(defendAlliance.getId()));
            }
            WorldLegendAlliance troopAlliance = WorldLegendAllianceManager.getInstance().getTroopAlliance(troopInfo);
            if (troopAlliance != null) {
                userIds.addAll(LegendService.instance.findLegendMemberIdList(troopAlliance.getId()));
            }
        } else {
            WorldLegendAlliance defendAlliance = WorldLegendAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                userIds.addAll(LegendService.instance.findLegendMemberIdList(defendAlliance.getId()));
            }
            for (WorldLegendAlliance attackAlliance : LegendAllianceBattleManager.getInstance(troopInfo.getWarId()).getAttackingAlliances(mapNode)) {
                userIds.addAll(LegendService.instance.findLegendMemberIdList(attackAlliance.getId()));
            }
        }
        userIds.add(troopInfo.getUserId());
        userIds.add(mapNode.getUserId());
        LegendOptimizeManager.sendUpdateSpeedUpAllianceBattleTroopMessage(userIds, troopInfo);
    }

    private void updateBattleOnSpeedUpMarching(LegendWarTroop troopInfo, long oldEndMarchTime) {
        LegendMapNode node = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        if (node.isInBattle()) {
            LegendBattle battle = WorldLegendBattleManager.getInstance(node.getWarId()).getBattleRead(node.getBattleId());
            if (battle != null && !LegendBattleService.instance.needWaitBattle(troopInfo, node)) {
                boolean fullData = oldEndMarchTime > battle.getFinishTime();
                LegendBattleService.instance.addMarchingArmyToBattleWatcher(node, troopInfo.getId(), fullData);
            }
        }
    }

    public void returnStamina(LegendWarTroop troopInfo) {
        if (troopInfo.getUsedStamina() > 0) {
            troopInfo.setUsedStamina(0);
            this.update(troopInfo);
        }
        if (troopInfo.getPetStamina() > 0) {
            troopInfo.setPetStamina(0);
            this.update(troopInfo);
        }
    }

}
