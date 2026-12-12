package com.camelgames.doomsdayserver.service.battle;

import com.camelgames.doomsdayserver.BurningBuild;
import com.camelgames.doomsdayserver.CrossOptimizeManager;
import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameEnums.AllianceBossNpcState;
import com.camelgames.doomsdayserver.GameEnums.AllianceLogType;
import com.camelgames.doomsdayserver.GameEnums.BattleCharacter;
import com.camelgames.doomsdayserver.GameEnums.HeroSkillType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.OperateBattleType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.ServerEnums.SkillType;
import com.camelgames.doomsdayserver.bean.AllianceBossNpcInfo;
import com.camelgames.doomsdayserver.bean.AllianceBossState;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.Army;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.HeroActiveSkill;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.SpaceWarHospital;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserAllianceBoss;
import com.camelgames.doomsdayserver.bean.UserBattleStatistic;
import com.camelgames.doomsdayserver.bean.UserBattleStatistic.UserBattleStatType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.bean.ZombiePetHospital;
import com.camelgames.doomsdayserver.bean.activity.common.SlaughterCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.configs.AllianceBossConfManager;
import com.camelgames.doomsdayserver.configs.BattleSceneConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.ResourceMineManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleArmyData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny.Request;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny.Response;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.rpc.impl.TestHandler;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleTechService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.CheaterService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.GoldFarmerService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.RandomTaskService;
import com.camelgames.doomsdayserver.service.RefugeeService;
import com.camelgames.doomsdayserver.service.SlaughterCarnivalActivityService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.UserProtectService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.UserTaskService;
import com.camelgames.doomsdayserver.service.UserUndeadSoldierService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WallService;
import com.camelgames.doomsdayserver.service.ZombiePetService;
import com.camelgames.doomsdayserver.service.activity.common.SlaughterCarnivalActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UserPromoteTaskActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceMissionService;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarFightService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalDbToolManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalFightService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalHospitalService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRobScoreLog;
import com.camelgames.doomsdayserver.supercycle.SuperCycleManager;
import com.camelgames.doomsdayserver.world.AllianceFlagNode;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.Battle;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.MarchingTroop;
import com.camelgames.doomsdayserver.world.MarchingTroopManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.UserReviewPopManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldBattleManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BattleResultService {
    MyMessagePack msgpack = new MyMessagePack();
    GameStorageManager storageManager;
    public static BattleResultService instance;

    public BattleResultService() {
        instance = this;
    }

    private Map<Long, Map<Integer, Integer>> computeAllUserSoldiers(List<BattleTroopData> joinedTroopDataList) {
        Map<Long, Map<Integer, Integer>> allUserSoldiers = new HashMap<>();
        for (BattleTroopData troopData : joinedTroopDataList) {
            long userId = troopData.userId;
            Map<Integer, Integer> soldiers = allUserSoldiers.computeIfAbsent(userId, k -> new HashMap<>());
            for (BattleTroopWarriorData warrior : troopData.warriors) {
                for (Entry<Integer, Double> entry : warrior.soldiers.entrySet()) {
                    soldiers.put(entry.getKey(), soldiers.getOrDefault(entry.getKey(), 0) + (int) entry.getValue().doubleValue());
                }
            }
        }
        return allUserSoldiers;
    }

    private ViewUserSimple findUserViewFromBattleData(BattleData battleData, long userId) {
        for (BattleTroopData troopData : battleData.marchingTroops) {
            if (troopData.userId.longValue() == userId) {
                return troopData.userView;
            }
        }
        return null;
    }

    public void testBattleResult(Request request, Response response) throws IOException {
        RPCBattleFight.Request battleRequest = TestHandler.parseBase64BattleReplay(request.v1);
        if (battleRequest == null) {
            response.result = "输入数据无法正确转换为数据库保存的BattleData类型或者录像文件中使用的PCBattleFight.Request类型";
            return;
        }
        int lostRateConf = (int) request.v4.doubleValue();
        int woundedRateConf = (int) request.v5.doubleValue();

        response.resultList = new ArrayList<>();
        try {
            RPCBattleFight.Response luaBattleResponse = BattleService.instance.getEngineWrapper().processFightRequest(battleRequest);

            BattleResult result = processBattleForTest(luaBattleResponse.finalBattleData, lostRateConf, woundedRateConf);
            response.resultList.add("进攻方" + (result.isAttackerWin ? "胜利" : "失败"));
            String delimiter = ",";
            response.resultList.add("=====================进攻方=====================");
            StringBuffer sb = new StringBuffer();
            sb.append("id" + delimiter + "name" + delimiter+ "兵种" + delimiter + "gid" + delimiter + "存活" + delimiter + "受伤" + delimiter + "死亡" + delimiter + "击杀\r\n");
            for (long attacker : result.attackers) {
                ViewUserSimple view = findUserViewFromBattleData(battleRequest.battleData, attacker);
                generateUserData(view, result, delimiter, attacker, sb);
            }
            response.resultList.add(sb.toString());
            response.resultList.add("=====================防守方=====================");
            sb = new StringBuffer();
            sb.append("id" + delimiter + "name" + delimiter+ "兵种" + delimiter + "gid" + delimiter + "存活" + delimiter + "受伤" + delimiter + "死亡" + delimiter + "击杀\r\n");
            for (long defender : result.defenders) {
                ViewUserSimple view = findUserViewFromBattleData(battleRequest.battleData, defender);
                generateUserData(view, result, delimiter, defender, sb);
            }
            response.resultList.add(sb.toString());
        } catch (Exception e) {
            LoggerService.error("process battle lua engine version error!", e);
            response.resultList.add("Lua版本战斗计算失败!");
        }
    }

    private void generateUserData(ViewUserSimple view, BattleResult result, String delimiter, long userId, StringBuffer sb) {
        String name = view != null ? (view.allianceShortName != null ? "(" + view.allianceShortName + ")" + view.name : view.name) : "未知";
        Map<Integer, Integer> survivedSoldierMap = result.survivedSoldierMap.getOrDefault(userId, new HashMap<>());
        Map<Integer, Integer> woundedSoliderMap = result.woundedSoliderMap.getOrDefault(userId, new HashMap<>());
        Map<Integer, Integer> deathSoliderMap = result.deathSoliderMap.getOrDefault(userId, new HashMap<>());
        Map<Integer, Integer> killSoliderMap = result.killSoliderMap.getOrDefault(userId, new HashMap<>());
        List<Integer> gids = Stream.of(survivedSoldierMap, woundedSoliderMap, deathSoliderMap, killSoliderMap)
                .flatMap(m -> m.keySet().stream())
                .distinct().sorted(new Comparator<Integer>() {
                    @Override
                    public int compare(Integer o1, Integer o2) {
                        WarriorConf conf1 = WarriorConfManager.getInstance().getWarriorConf(o1);
                        WarriorConf conf2 = WarriorConfManager.getInstance().getWarriorConf(o2);
                        return Integer.valueOf(conf1.getOrder()).compareTo(Integer.valueOf(conf2.getOrder()));
                    }
                })
                .collect(Collectors.toList());
        for (int gid : gids) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
            String warrior = "LV" + (conf.getLevel() + 1) + conf.getName();
            String temp = userId + delimiter + name + delimiter + gid + delimiter + warrior + delimiter;
            temp += survivedSoldierMap.getOrDefault(gid, 0) + delimiter;
            temp += woundedSoliderMap.getOrDefault(gid, 0) + delimiter;
            temp += deathSoliderMap.getOrDefault(gid, 0) + delimiter;
            temp += killSoliderMap.getOrDefault(gid, 0) + "\r\n";
            sb.append(temp);
        }
    }

    /**
     * 尝试解析战斗结果
     *
     * @param battleData
     */
    public BattleResult processBattleForTest(BattleData battleData, int lostRateConf, int woundRateConf) {
        Set<Long> attackers = Sets.newHashSet();
        Set<Long> defenders = Sets.newHashSet();

        for (BattleTroopData troopData : battleData.joinedTroopDataList) {
            if (troopData.armySourceId.longValue() == battleData.attackArmySourceId.longValue()) {
                attackers.add(troopData.userId);
            } else {
                defenders.add(troopData.userId);
            }
        }

        Map<Long, Map<Integer, Integer>> fallSoldierMap = computeFallSoldierMap(battleData.scores);
        Map<Long, Map<Integer, Integer>> survivedSoldierMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> woundedSoliderMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> deathSoliderMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> allUserSoldiers = computeAllUserSoldiers(battleData.joinedTroopDataList);

        processAllSoldiersInBattle(attackers, allUserSoldiers, fallSoldierMap, survivedSoldierMap, woundedSoliderMap, deathSoliderMap, lostRateConf, woundRateConf);

        Map<Long, Map<Integer, Integer>> killSoliderMap = processKilledSoldiersInBattle(battleData.scores, attackers, survivedSoldierMap, woundedSoliderMap, deathSoliderMap);
        Map<Long, Map<Integer, Integer>> killSoldierPopMap = processKilledSoldiersPopInBattle(battleData.scores, attackers, survivedSoldierMap, woundedSoliderMap, deathSoliderMap);
        boolean isAttackerWin = battleData.attackerWin;
        BattleResult result = new BattleResult(isAttackerWin, attackers, defenders, survivedSoldierMap, woundedSoliderMap, deathSoliderMap, killSoliderMap, killSoldierPopMap);
        return result;
    }

    public BattleResult processBattle(Battle battle) {
        battle = WorldBattleManager.getInstance().getBattleWrite(battle.getId());
        BattleData battleData = battle.getFinalBattleData();
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(battle.getNodeId());
        mapNode.setInBattle(false);
        mapNode.needSync();
        mapNode.update();

        List<Long> userIds = new ArrayList<Long>();
        Set<Long> retreatUserIds = Sets.newHashSet();
        Set<Long> attackers = Sets.newHashSet();
        Set<Long> defenders = Sets.newHashSet();
        List<Long> allianceIds = new ArrayList<Long>();
        // 剩余兵处理
        Map<Long, Map<Integer, Integer>> fallSoldierMap = computeFallSoldierMap(battleData.scores);
        Map<Long, Map<Integer, Integer>> survivedSoldierMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> woundedSoliderMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> deathSoliderMap = Maps.newHashMap();
        Map<Long, Map<Integer, Double>> specialArmyDamageMap = computeSpecialDamage(battle, battleData.specialArmyDamageSource);
        boolean isAttackerWin = battleData.attackerWin;

        retreatUserIds = new HashSet<Long>(battleData.retreatedUserSoldiers.keySet());

        Set<Long> petStaminaUserIds = Sets.newHashSet();
        ArrayList<TroopInfo> allTroops = new ArrayList<TroopInfo>();
        // 生成参与的troopinfo和userid集合
        for (TroopInfo troopInfo : BattleService.instance.getBattleJoinedTroopList(battle.getFinalBattleData())) {
            long userId = troopInfo.getUserId();
            if (userId != UserInfo.NPC_USER) {
                TroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);
                allTroops.add(troopInfo);
                UserInfo userInfo = AccountService.instance.getUserInfo(userId);

                if (userInfo.hasAlliance() && allianceIds.contains(userInfo.getAllianceId())) {
                    allianceIds.add(userInfo.getAllianceId());
                }
                if (!userIds.contains(userId)) {
                    userIds.add(userId);
                    if (BattleService.instance.isEnemy(userId, mapNode)) {
                        attackers.add(userId);
                    } else {
                        defenders.add(userId);
                    }
                }
            }
            if (troopInfo.getPetStamina() > 0) {
                petStaminaUserIds.add(troopInfo.getUserId());
            }
        }
        Set<Long> sosUserIds = Sets.newHashSet();
        Map<Long, Integer> beforeBattlePowerMap = getUserTroopPowers(allTroops);
        Set<Long> massacreUserIds = Sets.newHashSet();
        Map<Integer, Integer> massacreToDeathMap = Maps.newHashMap();
        
        Set<Long> heroWoundToSurvivedUserIds = Sets.newHashSet();
        Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap = Maps.newHashMap();//伤转活
        Set<Long> heroWoundToDeathUserIds = Sets.newHashSet();
        Map<Integer, Integer> heroWoundToDeathMap = Maps.newHashMap();
        Set<Long> heroDeadToWoundUserIds = Sets.newHashSet();
        Map<Long, Map<Integer, Integer>> heroDeadToWoundMap = Maps.newHashMap();//有死转伤的英雄技能的玩家
        Map<Long, Map<Integer, Integer>> zombieHospitalMap = Maps.newHashMap();//进生化医院的士兵
        
        long localCarnivalId = 0;
        long crossCarnivalId = 0;

        SlaughterCarnivalActivityConf conf = SlaughterCarnivalActivityManager.instance.getCurrentActivity();
        if (conf != null) {
            if (SlaughterCarnivalActivityService.instance.isPvpNode(mapNode.getGid())) {
                localCarnivalId = conf.getId();
            }
        }

        SuperCarnivalWar superCarnivalWar = SuperCarnivalService.instance.getCurrentWar();
        if (superCarnivalWar != null && superCarnivalWar.isFight()) {
            crossCarnivalId = superCarnivalWar.getId();
        }

        // 0071371: 跨服激战优化：激战结束后的伤兵会立刻参与到战斗中
        // 期望：从活动开始到活动结束的五分钟内,参与战斗的所有部队,如果有一只属于激战中的部队,这场战斗结算就按照激战的规则结算
        if (crossCarnivalId == 0) {
            for (TroopInfo troopInfo : BattleService.instance.getBattleJoinedTroopList(battle.getFinalBattleData())) {
                if (troopInfo.getCrossCarnivalId() > 0) {
                    crossCarnivalId = troopInfo.getCrossCarnivalId();
                    break;
                }
            }
            superCarnivalWar = SuperCarnivalService.instance.getWarMap().get(crossCarnivalId);
            if (superCarnivalWar == null || superCarnivalWar.getFinishTime() + 5 * Time.Minute < Time.nowLong()) {
                crossCarnivalId = 0;
            }
        }

        processTroopsInBattle(allTroops, fallSoldierMap, survivedSoldierMap, mapNode, woundedSoliderMap, deathSoliderMap, attackers, battle, sosUserIds,
                massacreUserIds, massacreToDeathMap, localCarnivalId, crossCarnivalId,
                heroWoundToSurvivedUserIds,heroWoundToSurvivedMap,
                heroWoundToDeathUserIds,heroWoundToDeathMap,
                heroDeadToWoundUserIds,heroDeadToWoundMap,zombieHospitalMap);
        // 刷新玩家战力
        for (long userId : userIds) {
            UserInfo userInfo = AccountService.instance.getUserInfo(userId);
            UserStatisticService.instance.refreshAfterBattle(userInfo);
            Map<Integer, Integer> deathMap = deathSoliderMap.containsKey(userId) ? deathSoliderMap.get(userId) : new HashMap<Integer, Integer>();
            Map<Integer, Integer> woundMap = woundedSoliderMap.containsKey(userId) ? woundedSoliderMap.get(userId) : new HashMap<Integer, Integer>();
            OperateLogService.instance.logBattleTroop(mapNode, userId, deathMap, woundMap);
        }
        Map<Long, Integer> powerLoseMap = processPowerLose(woundedSoliderMap, deathSoliderMap);

        boolean needBattleReport = true;
        if (mapNode.isNpc4()) {
            needBattleReport = false;
            for (TroopInfo troopInfo : BattleService.instance.getBattleJoinedTroopList(battle.getFinalBattleData())) {
                if (troopInfo.getMarchType() == MarchType.remKill || troopInfo.getMarchType() == MarchType.challengeNpc4) {
                    needBattleReport = true;
                }
            }
        }
        BattleReport battleReport = needBattleReport ? createBattleReport(mapNode, battle) : null;// npc4远古遗迹没有战斗录像
        Map<Long, Map<Integer, Integer>> killSoliderMap = processKilledSoldiersInBattle(battle, attackers, survivedSoldierMap, woundedSoliderMap, deathSoliderMap);
        Map<Long, Map<Integer, Integer>> killSoldierPopMap = processKilledSoldiersPopInBattle(battle, attackers, survivedSoldierMap, woundedSoliderMap, deathSoliderMap);

        boolean kwfirst = mapNode.isKingdomNode() || mapNode.isKingdomTower() || mapNode.isViceCityNode();
        boolean kwsecond = false;
        // if (mapNode.isAllianceCity() && isAttackerWin) {
        //     AllianceCityNode allianceCity = (AllianceCityNode) mapNode;
        //     if (KingdomWarService.instance.isCrownAlliance(allianceCity.getAllianceId()) && KingdomWarService.instance.isInCrownGuard()) {
        //         kwsecond = true;
        //     }
        // }
        Map<Long, Map<Integer, Integer>> titanStaminaCostMap = getTitanStaminaCost(battle.getFinalBattleData().getAttackUserTitanHpLeft());
        long attackAlli = Math.max(battleData.attackArmySourceId != null ? battleData.attackArmySourceId : 0, 0);
        long defendAlli = Math.max(battleData.defenceArmySourceId != null ? battleData.defenceArmySourceId : 0, 0);

        BattleResult result = new BattleResult(mapNode, battle, isAttackerWin, allTroops, userIds, attackers, defenders, attackAlli, defendAlli, powerLoseMap, beforeBattlePowerMap,
                battleReport, survivedSoldierMap, woundedSoliderMap, deathSoliderMap, killSoliderMap, killSoldierPopMap, retreatUserIds, sosUserIds, petStaminaUserIds, kwfirst,
                kwsecond, massacreUserIds, heroWoundToDeathUserIds, massacreToDeathMap, localCarnivalId, crossCarnivalId, heroWoundToSurvivedMap, heroWoundToDeathMap,
                heroDeadToWoundMap, zombieHospitalMap, titanStaminaCostMap, specialArmyDamageMap);

        battle.delete();
        if (!mapNode.isNpc()) {
            LoggerService.logBattle(result);
        }
        UserPromoteTaskActivityManager.instance.addkillSoldierPowerLoseScore(killSoliderMap);
        if (kwfirst || kwsecond) {
            for (long userId : userIds) {
                OperateLogService.instance.logBattle(userId, OperateBattleType.KingdomWar);
            }
        }
        for(Entry<Long, Map<Integer, Integer>> entry:killSoldierPopMap.entrySet()){
            long userId = entry.getKey();
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if(user == null){
                continue;
            }
            Map<Integer, Integer> value = entry.getValue();
            int totalPopulation = 0;
            for(Entry<Integer, Integer> i:value.entrySet()){
                totalPopulation += i.getValue();
            }
            BattlePassService.instance.asynRecord(user, BattlePassTaskType.KilledEnemy, totalPopulation);
        }
        if (!battle.isQuickFight() && mapNode.isCity()) {
            LoggerService.logBattleStat(battleReport.getId(), battle.getTotalTime(), battleData);
        }
        return result;
    }
    
    /**
     * 处理
     * @param titanHpLeftRate
     */
    private Map<Long, Map<Integer, Integer>> getTitanStaminaCost(Map<Long, Map<Integer, Double>> titanHpLeftRate) {
    	Map<Long, Map<Integer, Integer>> resultMap = Maps.newHashMap();
    	for(Long userId : titanHpLeftRate.keySet()) {
    		Map<Integer, Double> titanHpRateMap = titanHpLeftRate.get(userId);
    		Map<Integer, Integer> titanCost = Maps.newHashMap();
    		if(titanHpRateMap != null) {
    			for(Entry<Integer, Double> entry : titanHpRateMap.entrySet()) {
    				int type = entry.getKey();
    				double rate = entry.getValue();
    				int costStamina = (int)(GlobalConf.instance.getTitanMarchingStaminaMin() * (1-rate));
    				costStamina = Math.max(costStamina, GlobalConf.instance.getTitanStaminaRatio());
    				titanCost.put(type, costStamina);
    			}
    			resultMap.put(userId, titanCost);
    		}
    	}
    	
    	return resultMap;
	}

    private Map<Long, Map<Integer, Double>> computeSpecialDamage(Map<Long, Map<Integer, Map<Long, Double>>> specialArmyDamageSource) {
        Map<Long, Map<Integer, Double>> ret = Maps.newHashMap();
        for (Entry<Long, Map<Integer, Map<Long, Double>>> entry : specialArmyDamageSource.entrySet()) {
            Map<Integer, Map<Long, Double>> gidDmgs = entry.getValue();
            for (Entry<Integer, Map<Long, Double>> gEntry: gidDmgs.entrySet()) {
                int gid = gEntry.getKey();
                Map<Long, Double> userDmgs = gEntry.getValue();
                for (Entry<Long, Double> udEntry : userDmgs.entrySet()) {
                    long userId = udEntry.getKey();
                    double dmg = udEntry.getValue();
                    Map<Integer, Double> dmgMap = ret.computeIfAbsent(userId, k -> new HashMap<>());
                    dmgMap.put(gid, dmgMap.getOrDefault(gid, 0d) + dmg);
                }
            }
        }
        return ret;
    }

    /**
     *
     * @param specialArmyDamageSource <defUserId, <gid, <atkUserId, dmg>>>
     * @return <atkUserId, <gid, dmg>>
     */
    private Map<Long, Map<Integer, Double>> computeSpecialDamage(Battle battle, Map<Long, Map<Integer, Map<Long, Double>>> specialArmyDamageSource) {
        Map<Long, Map<Integer, Double>> ret = Maps.newHashMap();
        if (specialArmyDamageSource != null) {
            LoggerService.debug("BattleResultService computeSpecialDamage battle {} specialArmyDamageSource {}", battle.getId(), specialArmyDamageSource.toString());
        } else {
            return ret;
        }
        return computeSpecialDamage(specialArmyDamageSource);
    }

    private Map<Long, Map<Integer, Integer>> computeFallSoldierMap(Map<Long, Map<Integer, List<Double>>> scores) {
        Map<Long, Map<Integer, Integer>> r = Maps.newHashMap();
        for (Entry<Long, Map<Integer, List<Double>>> entry : scores.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, Integer> gidAndLoss = Maps.newHashMap();
            for (Entry<Integer, List<Double>> gidAndStats : entry.getValue().entrySet()) {
                int gid = gidAndStats.getKey();
                //加一个很小的数值主要是处理数值精度问题，例如用户有100个士兵，损失可能是100.0000000000001，经过ceil有可能得到101
                int loss = (int) Math.ceil(gidAndStats.getValue().get(1) - 0.000001f);
                gidAndLoss.put(gid, loss);
            }
            if (!SystemConfigService.instance.isNoCasualties()) {
                r.put(userId, gidAndLoss);
            } else {
                r.put(userId, new HashMap<>());
            }
        }
        return r;
    }

    public Map<Long, Integer> getUserTroopPowers(List<TroopInfo> troops) {
        Map<Long, Integer> powers = Maps.newHashMap();
        for (TroopInfo troop : troops) {
            Integer power = powers.get(troop.getUserId());
            if (power == null) {
                power = 0;
            }
            power += WarriorConfManager.getInstance().getWarriorPower(troop.getSoldiers(), troop.getUserId(), troop.getFighterId());
            powers.put(troop.getUserId(), power);
        }
        return powers;
    }

    public void sendQuickFightResult(long troopId, MapNode mapNode, boolean isAttackerWin) {
        Set<Long> watcherIds = Sets.newHashSet(WorldMapManager.instance.findWatchersWithNode(mapNode));
        CrossOptimizeManager.sendQuickFightBattleResultMessage(watcherIds, troopId, mapNode, isAttackerWin);
    }

    public void processPvpResult(BattleResult battleResult) {
        MapNode mapNode = battleResult.mapNode;
        Battle battle = battleResult.battle;
        boolean isAttackerWin = battleResult.isAttackerWin;
        ArrayList<TroopInfo> troops = battleResult.troops;
        List<Long> userIds = battleResult.userIds;
        Set<Long> attackers = battleResult.attackers;
        Set<Long> defenders = battleResult.defenders;
        Map<Long, Integer> powerBeforeBattleMap = battleResult.powerBeforeBattleMap;
        Map<Long, Integer> powerLoseMap = battleResult.powerLoseMap;
        BattleReport battleReport = battleResult.battleReport;
        Map<Long, Map<Integer, Integer>> survivedSoldierMap = battleResult.survivedSoldierMap;
        Map<Long, Map<Integer, Integer>> woundedSoliderMap = battleResult.woundedSoliderMap;
        Map<Long, Map<Integer, Integer>> deathSoliderMap = battleResult.deathSoliderMap;
        Map<Long, Map<Integer, Integer>> killSoliderMap = battleResult.killSoliderMap;
        Map<Long, Map<Integer, Integer>> killSoldierPopMap = battleResult.killSoldierPopMap;
        if (attackers.size() == 0)
            throw RPCExceptions.unknow();
        Map<Long, List<Integer>> robResMap = Maps.newHashMap();

        Map<Long, Map<Integer, Integer>> attackerSurvivedSoldiers = new HashMap<Long, Map<Integer, Integer>>();
        for (Long userId : survivedSoldierMap.keySet()) {
            if (attackers.contains(userId)) {
                attackerSurvivedSoldiers.put(userId, survivedSoldierMap.get(userId));
            }
        }

        int refugeeLoss = 0;
        boolean refugeeLossLimit = false;
        int refugeeCapacity = 0;
        int refugeeRemain = 0;
        if (isAttackerWin && mapNode.isCity() && (battleResult.localCarnivalId == 0 && battleResult.crossCarnivalId == 0)) {
            robResMap = processRob(mapNode, attackerSurvivedSoldiers, killSoliderMap);
            UserInfo nodeUser = AccountService.instance.getUserInfo(mapNode.getUserId());
            refugeeLoss = RefugeeService.instance.processCityAttack(nodeUser);
            refugeeCapacity = CityService.instance.getUserEffectValue(nodeUser, TechEffectType.refugeeCount);
            refugeeRemain = RefugeeService.instance.getRefugeeCount(nodeUser.getId());
            if (refugeeLoss == 0) {
                refugeeLossLimit = refugeeRemain > 0;
            }

            for (long userId : attackers) {
                UserTaskService.instance.recordAttackCityVictory(userId, mapNode);
                RandomTaskService.instance.recordAttackCityWin(userId);
            }
        }
        
        boolean isAtkRally = false;
        Map<Long, Integer> increasePetXpMap = Maps.newHashMap();
        for (TroopInfo troop : troops) {
            if (robResMap.containsKey(troop.getUserId()) && attackers.contains(troop.getUserId())) {
                troop.setResources(GameUtility.convertIntListToMap(robResMap.get(troop.getUserId())));
            }
            
            if (troop.getMarchType() == MarchType.joinRally || troop.getMarchType() == MarchType.rally) {
                isAtkRally = true;
            }
        }
        BurningBuild burningBuild = null;
        if (isAttackerWin && !mapNode.isSuperCarnivalCity()) {
            int attackTotalPower = 0;
            for (long userId : userIds) {
                if (attackers.contains(userId) && powerBeforeBattleMap.containsKey(userId)) {
                    attackTotalPower += powerBeforeBattleMap.get(userId);
                }
            }
            burningBuild = damageMapNode(attackerSurvivedSoldiers, mapNode, battleReport, attackTotalPower);
        }

        CrossOptimizeManager.sendGetBattleResultMessage(battle.getWatcherIds(), battle.getId(), isAttackerWin);
        
        GoldFarmerService.instance.logBattle(mapNode, userIds, attackers, defenders, isAttackerWin, battle.isQuickFight(), powerLoseMap, survivedSoldierMap, woundedSoliderMap, deathSoliderMap,
                killSoliderMap, robResMap);
        
        createPvpMail(mapNode, burningBuild, battle.isQuickFight(), isAttackerWin, userIds, attackers, defenders, powerLoseMap, battleReport, survivedSoldierMap, woundedSoliderMap, deathSoliderMap,
                killSoliderMap, killSoldierPopMap, robResMap, battleResult, increasePetXpMap, refugeeLoss, refugeeLossLimit, refugeeCapacity, refugeeRemain,
                battleResult.localCarnivalId, battleResult.crossCarnivalId, battleResult.titanStaminaCostMap);

        /**
         * 注意代码运行到此处时, 队伍都已经进入MapNode中, 或者已经withdraw
         */
        WorldUser firstAttacker = WorldUserManager.getInstance().getUserRead(battle.getFirstAttackerId());
        WorldUser firstDefender = null;
        if (mapNode.isAllianceNode() && !mapNode.isSuperCarnivalCity()) {
        	if(firstAttacker == null) {
        		LoggerService.debug("firstAttacker null FirstAttackerId :{}",battle.getFirstAttackerId());
        	}
            WorldAllianceManager.getInstance().getAllianceLogger(((AllianceMapNode) mapNode).getAllianceId()).addBattleLog(firstAttacker, null, mapNode, isAttackerWin, battle.isQuickFight(),
                    battleReport);
        } else {
            firstDefender = defenders.size() == 0 ? null : WorldUserManager.getInstance().getUserRead(battle.getFirstDefenderId());
            if (firstDefender != null && firstDefender.hasAlliance()) { // 更新防守方的联盟战争记录
                WorldAllianceManager.getInstance().getAllianceLogger(firstDefender.getAllianceId()).addBattleLog(firstAttacker, firstDefender, mapNode, isAttackerWin, battle.isQuickFight(),
                        battleReport);
            }
        }
        if (firstAttacker.hasAlliance() && !mapNode.isSuperCarnivalCity()) { // 更新进攻方的联盟战争记录
            WorldAllianceManager.getInstance().getAllianceLogger(firstAttacker.getAllianceId()).addBattleLog(firstAttacker, firstDefender, mapNode, isAttackerWin, battle.isQuickFight(), battleReport);
        }

        if (isAttackerWin && mapNode.isCity()) {
            if (battleResult.localCarnivalId > 0) {
                SlaughterCarnivalActivityService.instance.updateAttackRecord(attackers, defenders, mapNode.getUserId(), woundedSoliderMap, deathSoliderMap,
                        battleResult.localCarnivalId);
            } else if (battleResult.crossCarnivalId > 0) {

            } else {
                CycleGroupRankActManager.instance.setSkillSoldierLimit(attackers, defenders, mapNode.getUserId(), woundedSoliderMap, deathSoliderMap);
                SuperCycleManager.instance.setSkillSoldierLimit(attackers, defenders, mapNode.getUserId(), woundedSoliderMap, deathSoliderMap);
            }
        }


        Map<Long, Map<Integer, Integer>> woundedSoldierPopMap = createSoldierPopMap(woundedSoliderMap);
        Map<Long, Map<Integer, Integer>> deathSoldierPopMap = createSoldierPopMap(deathSoliderMap);

        if (battleResult.crossCarnivalId > 0) {
            processStatsCrossCarnival(mapNode, isAttackerWin, userIds, attackers, defenders, woundedSoldierPopMap, deathSoldierPopMap, killSoldierPopMap,
                    isAtkRally, battleResult.crossCarnivalId, battleResult.specialArmyDamage);
        } else if (battleResult.localCarnivalId > 0) {
            processStatsLocalCarnival(mapNode, isAttackerWin, userIds, attackers, defenders, woundedSoldierPopMap, deathSoldierPopMap, killSoldierPopMap,
                    isAtkRally, battleResult.localCarnivalId, battleResult.specialArmyDamage);
        } else {
            processStats(mapNode, isAttackerWin, userIds, attackers, defenders, woundedSoldierPopMap, deathSoldierPopMap, killSoldierPopMap, isAtkRally, battleResult.specialArmyDamage);
            RandomTaskService.instance.recordRobRes(robResMap);
            AllianceMissionService.instance.recordRobRes(robResMap);
        }
//        if (!mapNode.isAllianceNode()) {
//            for (long defenderId : defenders) {
//                OfflineMsgService.instance.recordMessage(defenderId, NoticeType.AttackEnd, 0);
//            }
//        }
        for (long userId : userIds) {
            if (deathSoliderMap.containsKey(userId)) {
                Map<Integer, Integer> undeadMap = UserUndeadSoldierService.instance.deadSoldiersConvertToUndeads(userId, deathSoliderMap.get(userId), "add_undead");
                processDeadSoldierToSpaceWarHospital(userId, GameUtility.dec(deathSoliderMap.get(userId), undeadMap));
            }
        }
        
        OfflineMsgService.instance.recordAttackEndMsg(mapNode, defenders);
    }

    private void processStatsCrossCarnival(MapNode mapNode, boolean isAttackerWin, List<Long> userIds, Set<Long> attackers, Set<Long> defenders,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> killSoliderMap, boolean isAtkRally, long crossCarnivalId, Map<Long, Map<Integer, Double>> specialArmyDamageMap) {
        float globalKillRate = mapNode.isResourceNode() ? GlobalConf.instance.getResourceNodeKillScoreRate() : 1.0f;
        for (long userId : userIds) {
            if (userId == UserInfo.NO_USER)
                continue;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (user != null && killSoliderMap.containsKey(userId)) {
                SuperCarnivalFightService.instance.recordKillScore(user, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders,
                        globalKillRate, isAttackerWin, specialArmyDamageMap,mapNode.isSuperCarnivalCity());
                //RandomTaskService.instance.recordKillSolider(userId, killSoliderMap.get(userId));
                //AllianceMissionService.instance.recordKillEnemy(killSoliderMap);
                //BattlePassService.instance.recordKillSolider(user, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders);
                SuperCycleManager.instance.recordCarnivalKill(user, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders, globalKillRate, specialArmyDamageMap, mapNode.isSuperCarnivalCity());
                //RealmTaskRecordService.instance.recordKillSolider(user, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders);
            }
        }
        //激战争夺殿在争夺殿战斗次数在分数记录外层
        if(attackers.size() > 0 && mapNode.isSuperCarnivalCity()) {
        	long firstAttackerId = attackers.iterator().next();
        	WorldUser firstAttacker = WorldUserManager.getInstance().getUserRead(firstAttackerId);
        	if(firstAttacker != null && firstAttacker.getAllianceId() > 0) {
        		 SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
    	         if (war != null && war.isFight()) {
    	        	 SuperCarnivalWarRobScoreLog robScoreLog = SuperCarnivalDbToolManager.instance.findWarRobScoreLog(war.getId(), firstAttacker.getAllianceId());
    	        	 if(robScoreLog != null) {
    	        		 robScoreLog.setBattleCount(robScoreLog.getBattleCount() + 1);
    	        		 SuperCarnivalDbToolManager.instance.updateWarRobScoreLog(robScoreLog);
    	        	 }
    	         }
        	}
        }
        
        if(defenders.size() > 0 && mapNode.isSuperCarnivalCity()) {
        	long firstDefenderId = defenders.iterator().next();
        	WorldUser firstDefender = WorldUserManager.getInstance().getUserRead(firstDefenderId);
        	if(firstDefender != null && firstDefender.getAllianceId() > 0) {
        		 SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
    	         if (war != null && war.isFight()) {
    	        	 SuperCarnivalWarRobScoreLog robScoreLog = SuperCarnivalDbToolManager.instance.findWarRobScoreLog(war.getId(), firstDefender.getAllianceId());
    	        	 if(robScoreLog != null) {
    	        		 robScoreLog.setBattleCount(robScoreLog.getBattleCount() + 1);
    	        		 SuperCarnivalDbToolManager.instance.updateWarRobScoreLog(robScoreLog);
    	        	 }
    	         }
        	}
        }
        
    }

    private Map<Long, Map<Integer, Integer>> createSoldierPopMap(Map<Long, Map<Integer, Integer>> m) {
        Map<Long, Map<Integer, Integer>> r = new HashMap<Long, Map<Integer, Integer>>();
        for (Entry<Long, Map<Integer, Integer>> userEntry : m.entrySet()) {
            Long userId = userEntry.getKey();
            Map<Integer, Integer> soldierPopMap = new HashMap<Integer, Integer>();
            for (Entry<Integer, Integer> soldierAndCount : userEntry.getValue().entrySet()) {
                int gid = soldierAndCount.getKey();
                int count = soldierAndCount.getValue();
                soldierPopMap.put(gid, count * WarriorConfManager.getInstance().getWarriorPopulation(gid));
            }
            r.put(userId, soldierPopMap);
        }
        return r;
    }

    private void processStatsLocalCarnival(MapNode mapNode, boolean isAttackerWin, List<Long> userIds, Set<Long> attackers, Set<Long> defenders,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> killSoliderMap, boolean isAtkRally, long slaughterCarnivalId, Map<Long, Map<Integer, Double>> specialDamageMap) {
        float globalKillRate = mapNode.isResourceNode() ? GlobalConf.instance.getResourceNodeKillScoreRate() : 1.0f;
        for (long userId : userIds) {
            if (userId == UserInfo.NO_USER)
                continue;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (user != null && killSoliderMap.containsKey(userId)) {
                SlaughterCarnivalActivityService.instance.recordKillSoldier(user, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders,
                        globalKillRate, isAttackerWin && mapNode.isCity(), slaughterCarnivalId, specialDamageMap, mapNode.isSuperCarnivalCity());
            }
        }
    }

    private void processStats(MapNode mapNode, boolean isAttackerWin, List<Long> userIds, Set<Long> attackers, Set<Long> defenders,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> killSoliderMap,boolean isAtkRally, Map<Long, Map<Integer, Double>> specialDamageMap) {
        // 任务统计
        Set<Long> refreshUserList = Sets.newHashSet();
        Set<Long> refreshAllianceList = Sets.newHashSet();
        float globalKillRate = mapNode.isResourceNode() ? GlobalConf.instance.getResourceNodeKillScoreRate() : 1.0f;
        for (long userId : userIds) {
            if (userId == UserInfo.NO_USER)
                continue;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            UserBattleStatistic ubs = UserStatisticService.instance.getBattleStatByUid(userId);

            if (killSoliderMap.containsKey(userId)) {
                UserTaskService.instance.recordKillSolider(userId, killSoliderMap.get(userId));
                RandomTaskService.instance.recordKillSolider(userId, killSoliderMap.get(userId));
                boolean isUserRateLimit = isAttackerWin && mapNode.isCity();
                CycleGroupRankActManager.instance.recordKillSolider(user, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders,
                        globalKillRate, isUserRateLimit, specialDamageMap);
                SuperCycleManager.instance.recordKill(user, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders, globalKillRate,
                        isUserRateLimit, specialDamageMap);
                SpaceWarFightService.instance.recordKillScore(user, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders, attackers,
                        isAttackerWin, globalKillRate, specialDamageMap);

                ubs.addBattleStatSoldierForKill(UserBattleStatType.killCount, killSoliderMap.get(userId));
                UserAchieveService.instance.recordAch(userId, AchieveCate.KillSoldier, null, null, killSoliderMap.get(userId));

//                if (isAtkRally && attackers.contains(userId)) {
//                    UserAchieveService.instance.recordAch(userId, AchieveCate.RallyKillSoldier, null, null, killSoliderMap.get(userId));
//                }
            }

            if (deathSoliderMap.containsKey(userId)) {
                ubs.addBattleStatSolider(UserBattleStatType.deathCount, deathSoliderMap.get(userId));
            }

            if (attackers.contains(userId)) {
                if (isAttackerWin) {
                    ubs.addBattleStat(UserBattleStatType.attackWin, 1);
                } else {
                    ubs.addBattleStat(UserBattleStatType.attackLose, 1);
                }
            } else {
                if (!isAttackerWin) {
                    ubs.addBattleStat(UserBattleStatType.defenceWin, 1);
                }
            }
            if (!attackers.contains(userId) && mapNode.isCity() && mapNode.getUserId() == userId && isAttackerWin) {
                ubs.addBattleStat(UserBattleStatType.defenceLose, 1);
            }
            UserStatisticService.instance.update(ubs);
            
            if (mapNode.isCity() && attackers.contains(userId) && isAttackerWin) {
                UserAchieveService.instance.recordAch(userId, AchieveCate.AttackCityWin, null, null, null);
            }
            
            refreshUserList.add(userId);
            refreshAllianceList.add(user.getAllianceId());
        }

        // 刷新排行榜
        for (long refreshUserId : refreshUserList) {
            WorldUserManager.getInstance().refreshUser(refreshUserId);
            RankingManager.instance.recordRanking(RankInfoType.UserKillEnemy, refreshUserId);
        }
        refreshAllianceList.remove(AllianceInfo.NO_ALLIANCE);
        for (long refreshAllianceId : refreshAllianceList) {
            WorldAllianceManager.getInstance().refreshAlliance(refreshAllianceId);
            RankingManager.instance.recordRanking(RankInfoType.AllianceKillEnemy, refreshAllianceId);
        }
        AllianceMissionService.instance.recordKillEnemy(killSoliderMap);

        for (Entry<Long, Map<Integer, Integer>> ent : woundedSoliderMap.entrySet()) {
            UserRealmTaskService.instance.recordSolider(ent.getKey(), RealmTaskType.LoseSoldier, ent.getValue());
        }
        for (Entry<Long, Map<Integer, Integer>> ent : deathSoliderMap.entrySet()) {
            UserRealmTaskService.instance.recordSolider(ent.getKey(), RealmTaskType.LoseSoldier, ent.getValue());
        }
        for (Entry<Long, Map<Integer, Integer>> ent : killSoliderMap.entrySet()) {
            UserRealmTaskService.instance.recordSolider(ent.getKey(), RealmTaskType.KillSoldier, ent.getValue());
        }
    }

    private Map<Long, List<Integer>> processRob(MapNode mapNode, final Map<Long, Map<Integer, Integer>> survivedSoldiers, Map<Long, Map<Integer, Integer>> killSoliderMap) {
        if (!mapNode.isCity()) {
            throw RPCExceptions.unknow();
        }
        Map<Long, List<Integer>> ret = new HashMap<Long, List<Integer>>();
        UserInfo nodeUser = AccountService.instance.getUserInfo(mapNode.getUserId());
        ArrayList<Long> userIds = new ArrayList<Long>(survivedSoldiers.keySet());
        int totalLoad = 0;
        for (Long userId : userIds) {
            totalLoad += TroopService.instance.getTroopLoad(userId, survivedSoldiers.get(userId));
        }
        Map<Integer, Long> robRes = CityService.instance.robResource(nodeUser, totalLoad);
        Map<Integer, Long> robRes2 = new HashMap<Integer, Long>(robRes);

        Map<Integer, Long> defenderLossRes = new HashMap<Integer, Long>();
        for (Entry<Integer, Long> entry : robRes.entrySet()) {
            defenderLossRes.put(entry.getKey(), -entry.getValue());
        }

        Map<Long, Map<Integer, Long>> userRobResMap = Maps.newHashMap();
        for (int i = 0; i < userIds.size(); i++) {
            long userId = userIds.get(i);
            int load = TroopService.instance.getTroopLoad(userId, survivedSoldiers.get(userId));
            float rate = load / (float) totalLoad;
            Map<Integer, Long> userRobRes = null;
            if (i < userIds.size() - 1) {
                userRobRes = GameUtility.multiIntLongMap(robRes2, rate);
            } else {
                userRobRes = new HashMap<Integer, Long>(robRes);
            }
            robRes = GameUtility.decIntLongMap(robRes, userRobRes);
            userRobResMap.put(userId, userRobRes);
        }

        for (Entry<Long, Map<Integer, Long>> e1 : userRobResMap.entrySet()) {
            long userId = e1.getKey();
            Map<Integer, Long> realRobRes = e1.getValue();
            Map<Integer, Long> userRobRes = Maps.newHashMap();
            int cityLvl = CityService.instance.getCityLevel(userId);
            for (int gid : realRobRes.keySet()) {
                boolean canRob = false;
                if (gid == GlobalType.food.id() || gid == GlobalType.oil.id()) {
                    canRob = true;
                }
                if (gid == GlobalType.iron.id() && cityLvl >= ResourceMineManager.instance.getIronMineUnlockLvl()) {
                    canRob = true;
                }
                if (gid == GlobalType.rareEarth.id() && cityLvl >= ResourceMineManager.instance.getRareEarthMineUnlockLvl()) {
                    canRob = true;
                }
                if (canRob) {
                    userRobRes.put(gid, realRobRes.get(gid));
                } else {
                    LoggerService.debug("attacker {} defender {} lose resource {} {}", userId, nodeUser.getId(), gid, realRobRes.get(gid));
                }
            }
            ret.put(userId, GameUtility.convertIntLongMapToIntList(userRobRes));
        }

        ret.put(mapNode.getUserId(), GameUtility.convertIntLongMapToIntList(defenderLossRes));
        Map<Integer, Integer> mayResTradeMap = GameUtility.convertIntListToMap(ret.get(nodeUser.getId()));

        try {
            if (CheaterService.instance.mayResTrade(mapNode.getUserId(), userIds)) {
                CheaterService.instance.addSellerAttackedLog(mapNode.getUserId(), mayResTradeMap);
                for (long buyerId : userIds) {
                    CheaterService.instance.addBuyerAttackLog(buyerId, mapNode.getUserId(), GameUtility.convertIntListToMap(ret.get(buyerId)));
                }
            }
            for (long buyerId : userIds) {
                CheaterService.instance.addTransferResLog(buyerId, mapNode.getUserId(), "attack", GameUtility.convertIntListToMap(ret.get(buyerId)));
            }
        } catch (Exception e) {
            LoggerService.error("res trade check failed.", e);
        }
        return ret;
    }

    private Map<Long, Integer> processPowerLose(Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        Map<Long, Integer> powerLoseMap = Maps.newHashMap();
        for (Long userId : woundedSoliderMap.keySet()) {
            int power = WarriorConfManager.getInstance().getWarriorPower(woundedSoliderMap.get(userId));
            if (powerLoseMap.containsKey(userId)) {
                power += powerLoseMap.get(userId);
            }
            powerLoseMap.put(userId, power);
        }
        for (Long userId : deathSoliderMap.keySet()) {
            int power = WarriorConfManager.getInstance().getWarriorPower(deathSoliderMap.get(userId));
            if (powerLoseMap.containsKey(userId)) {
                power += powerLoseMap.get(userId);
            }
            powerLoseMap.put(userId, power);
        }
        PaymentService.instance.AddAccumulatePowerLose(powerLoseMap);
        return powerLoseMap;
    }

    private void createPvpMail(MapNode mapNode, BurningBuild burningBuild, boolean isQuickFight, boolean isAtkWin, List<Long> userIds, Set<Long> attackers, Set<Long> defenders,
            Map<Long, Integer> powerLoseMap, BattleReport battleReport, Map<Long, Map<Integer, Integer>> survivedSoliderMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap,
            Map<Long, Map<Integer, Integer>> killSoldierPopMap, Map<Long, List<Integer>> robResMap, BattleResult battleResult,
            Map<Long, Integer> increasePetXpMap, int refugeeLoss, boolean refugeeLossLimit, int refugeeCapacity, int refugeeRemain, long localCarnivalId,
            long crossCarnivalId, Map<Long, Map<Integer, Integer>> titanStaminaCostMap) {
        /**
         * 设置进攻方，防守方数据
         */
        Map<Long, PvpUser> attackerMap = Maps.newHashMap();
        Map<Long, PvpUser> defenderMap = Maps.newHashMap();
        for (long userId : userIds) {
            UserInfo uInfo = AccountService.instance.getUserInfo(userId);
            if (uInfo == null)
                continue;
            PvpUser pvpUser = new PvpUser();
            pvpUser.setUserId(userId);
            pvpUser.setPowerLose(powerLoseMap.get(userId));
            // 设置资源量
            if (robResMap != null && robResMap.containsKey(userId)) {
                pvpUser.setResource(robResMap.get(userId));
            }

            // 设置战斗数据详细信息
            pvpUser.addSurvived(survivedSoliderMap.get(userId));
            pvpUser.addWounded(woundedSoliderMap.get(userId));
            pvpUser.addDeath(deathSoliderMap.get(userId));
            pvpUser.addKill(killSoliderMap.get(userId));
            pvpUser.addKillPop(killSoldierPopMap.get(userId));
            pvpUser.setTechs(BattleService.instance.getBattleTechsFromBattleResult(battleResult, userId));
            pvpUser.setTitanBattleInfo(BattleService.instance.getTitanBattleInfoFromBattleResult(battleResult, userId));
            pvpUser.setTitanSkinInfo(BattleService.instance.getTitanSkinInfoFromBattleResult(battleResult, userId));
            pvpUser.setFightBattleInfo(BattleService.instance.getFighterBattleInfoFromBattleResult(battleResult, userId));
            pvpUser.setNodeId(uInfo.getCityNodeId());

            if (attackers.contains(userId))
                attackerMap.put(pvpUser.getUserId(), pvpUser);
            else
                defenderMap.put(pvpUser.getUserId(), pvpUser);

            pvpUser.setAllianceId(uInfo.getAllianceId());

            pvpUser.setFullData(1);
            pvpUser.setUserName(uInfo.getName());

            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            pvpUser.setUserSysIcon(worldUser.getSystemIcon());
            pvpUser.setUserCusIcon(worldUser.getCustomIcon());
            pvpUser.setIconBox(worldUser.getIconBox());
            
            if(titanStaminaCostMap.containsKey(userId)) {
            	Map<Integer, Integer> titanCostMap = titanStaminaCostMap.get(userId);
            	pvpUser.setTitanStaminaCostMap(titanCostMap);
            }
            
            if (uInfo.hasAlliance()) {
                WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(uInfo.getAllianceId());
                if (worldAlliance != null) {
                    pvpUser.setAllianceFullName(worldAlliance.getName());
                    pvpUser.setAllianceShortName(worldAlliance.getShortName());
                    pvpUser.setAllianceFlag(worldAlliance.getAllianceCustomFlagStr());
                }
            }
            pvpUser.setServerId(uInfo.getFromServerId());
        }

        Map<Integer, Integer> totalRobRes = Maps.newHashMap();
        for (long userId : attackers) {
            if (robResMap != null && robResMap.containsKey(userId)) {
                Map<Integer, Integer> robMap = GameUtility.convertIntListToMap(robResMap.get(userId));
                totalRobRes = GameUtility.add(totalRobRes, robMap);
            }
        }

        if (mapNode.isCity()) {
            if (defenderMap.containsKey(mapNode.getUserId())) { // 防守
                if (!isAtkWin) {
                    UserReviewPopManager.instance.recordDefenceVictory(mapNode.getUserId(), attackerMap, defenderMap);
                }
            }

            if (isAtkWin) {
                for (long attackerId : attackers) {
                    UserReviewPopManager.instance.recordAttackVictory(attackerId, attackerMap, defenderMap, totalRobRes);
                }
            }
        }

        if (mapNode.getType() == GlobalType.mapAlliancePortalGate && isAtkWin) {
            WorldAlliance wa = WorldAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (wa != null && wa.getId() != AllianceInfo.NO_ALLIANCE)
                WorldAllianceManager.getInstance().getAllianceLogger(wa.getId()).addPortableGateEvent(AllianceLogType.eventDefencePortableTowerFailed);
        }

        for (long userId : userIds) {
            boolean sos = battleResult.sosUserIds != null && battleResult.sosUserIds.size() > 0;
            boolean massacre = battleResult.massacreUserIds != null && battleResult.massacreUserIds.size() > 0;
            boolean heroWoundToDeath = battleResult.heroWoundToDeathUserIds != null && battleResult.heroWoundToDeathUserIds.size() > 0;
            
            Mails.sendPvpMail(userId, mapNode, burningBuild, isQuickFight, isAtkWin, battleReport, attackerMap, defenderMap, totalRobRes, sos, increasePetXpMap,
                    refugeeLoss, refugeeLossLimit, refugeeCapacity, refugeeRemain, massacre, heroWoundToDeath, battleResult.massacreToDeathMap,
                    battleResult.heroDeadToWoundMap, battleResult.heroWoundToDeathMap, battleResult.heroWoundToSurvivedMap, battleResult.zombieHospitalMap,
                    localCarnivalId, crossCarnivalId);
            UserProtectService.instance.recordDefenceLog(userId, defenderMap);
        }
    }

    private void processAllSoldiersInBattle(Set<Long> attackers, Map<Long, Map<Integer, Integer>> allUserSoldiers, Map<Long, Map<Integer, Integer>> fallSoldiers,
                                            Map<Long, Map<Integer, Integer>> allSurvivedSoldiers, Map<Long, Map<Integer, Integer>> allWoundedSolider,
                                            Map<Long, Map<Integer, Integer>> allDeadSolider, int lostRateConf, int woundRateConf) {
        allSurvivedSoldiers.clear();
        int attackerPower = 0;
        int defenderPower = 0;
        for (Entry<Long, Map<Integer, Integer>> entry : allUserSoldiers.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, Integer> survivedSoldiers = GameUtility.dec(entry.getValue(), fallSoldiers.get(userId));
            //有时候从战斗引擎计算的fallSoldiers会超过玩家的实际士兵（一般是四舍五入精度引起的），加一个判断处理一下
            List<Integer> problemGids = Lists.newArrayList();
            for (Entry<Integer, Integer> gidAndCount : survivedSoldiers.entrySet()) {
                if (gidAndCount.getValue() < 0) {
                    problemGids.add(gidAndCount.getKey());
                }
            }
            for (Integer gid : problemGids) {
                survivedSoldiers.put(gid, 0);
            }
            allSurvivedSoldiers.put(userId, survivedSoldiers);
        }
        for (Entry<Long, Map<Integer, Integer>> entry : allUserSoldiers.entrySet()) {
            if (attackers.contains(entry.getKey())) {
                attackerPower += WarriorConfManager.getInstance().getWarriorPower(entry.getValue());
            } else {
                defenderPower += WarriorConfManager.getInstance().getWarriorPower(entry.getValue());
            }
        }
        double powerRate = defenderPower > attackerPower ? attackerPower * 1.0 / defenderPower : defenderPower * 1.0 / attackerPower;
        for (Entry<Long, Map<Integer, Integer>> entry : allUserSoldiers.entrySet()) {
            Map<Integer, Integer> userSoldiers = entry.getValue();
            Map<Integer, Integer> survivedSoldiers = allSurvivedSoldiers.get(entry.getKey());
            if (survivedSoldiers == null) {
                survivedSoldiers = Maps.newHashMap();
                allSurvivedSoldiers.put(entry.getKey(), survivedSoldiers);
            }

            Map<Integer, Integer> deadSoldiers = allDeadSolider.get(entry.getKey());
            if (deadSoldiers == null) {
                deadSoldiers = Maps.newHashMap();
                allDeadSolider.put(entry.getKey(), deadSoldiers);
            }

            Map<Integer, Integer> woundedSoldiers = allWoundedSolider.get(entry.getKey());
            if (woundedSoldiers == null) {
                woundedSoldiers = Maps.newHashMap();
                allWoundedSolider.put(entry.getKey(), woundedSoldiers);
            }
            processSoldiersInBattle(userSoldiers, survivedSoldiers, woundedSoldiers, deadSoldiers, powerRate, lostRateConf, woundRateConf);
        }
        allSurvivedSoldiers = Maps.newHashMap(allSurvivedSoldiers);
    }


    public void processTroopsInBattle(List<TroopInfo> allTroops, Map<Long, Map<Integer, Integer>> fallSoldiers,
            Map<Long, Map<Integer, Integer>> allSurvivedSoldiers, MapNode mapNode, Map<Long, Map<Integer, Integer>> allWoundedSolider,
            Map<Long, Map<Integer, Integer>> allDeadSolider, Set<Long> attackers, Battle battle, Set<Long> sosUserIds, Set<Long> massacreUserIds,
            Map<Integer, Integer> massacreToDeathMap, long localCarnivalId, long crossCarnivalId,
            Set<Long> heroWoundToSurvivedUserIds,Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap,
            Set<Long> heroWoundToDeathUserIds,Map<Integer, Integer> heroWoundToDeathMap,
            Set<Long> heroDeadToWoundUserIds ,Map<Long, Map<Integer, Integer>> heroDeadToWoundMap,Map<Long, Map<Integer, Integer>> zombieHospitalMap) {
        
        Map<Long, Map<Integer, Integer>> allUserSoldiers = new LinkedHashMap<Long, Map<Integer, Integer>>();
        int attackerPower = 0;
        int defenderPower = 0;
        for (TroopInfo troopInfo : allTroops) {
            Map<Integer, Integer> soldiers = allUserSoldiers.get(troopInfo.getUserId());
            Map<Integer, Integer> soldiers2 = troopInfo.getSoldiers();
            soldiers = GameUtility.add(soldiers, soldiers2);
            allUserSoldiers.put(troopInfo.getUserId(), soldiers);
            troopInfo.setSoldiers(null);
        }

        allSurvivedSoldiers.clear();
        for (Entry<Long, Map<Integer, Integer>> entry : allUserSoldiers.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, Integer> survivedSoldiers = GameUtility.dec(entry.getValue(), fallSoldiers.get(userId));
            //有时候从战斗引擎计算的fallSoldiers会超过玩家的实际士兵（一般是四舍五入精度引起的），加一个判断处理一下
            List<Integer> problemGids = Lists.newArrayList();
            for (Entry<Integer, Integer> gidAndCount : survivedSoldiers.entrySet()) {
                if (gidAndCount.getValue() < 0) {
                    LoggerService.error("survivedCount below zero!user {} gid {} survived {} battle {}", userId, gidAndCount.getKey(), gidAndCount.getValue(),
                            battle != null ? battle.getId() : 0L);
                    problemGids.add(gidAndCount.getKey());
                }
            }
            for (Integer gid : problemGids) {
                survivedSoldiers.put(gid, 0);
            }
            allSurvivedSoldiers.put(userId, survivedSoldiers);
        }

        for (Entry<Long, Map<Integer, Integer>> entry : allUserSoldiers.entrySet()) {
            if (attackers.contains(entry.getKey())) {
                attackerPower += WarriorConfManager.getInstance().getWarriorPower(entry.getValue());
            } else {
                defenderPower += WarriorConfManager.getInstance().getWarriorPower(entry.getValue());
            }
        }
        double powerRate = defenderPower > attackerPower ? attackerPower * 1.0 / defenderPower : defenderPower * 1.0 / attackerPower;

        Map<Long, Double> sosRateMap = Maps.newHashMap();
        Map<Long, Double> massacreRateMap = Maps.newHashMap();
        Map<Long,Double> heroWoundToDeathRateMap = Maps.newHashMap();
        if (attackers.size() == 1 && (mapNode.isCity() || mapNode.isResourceNode())) {
            if (localCarnivalId == 0 && crossCarnivalId == 0) {
                long attackUserId = attackers.iterator().next();
                computeSSORateMap(attackUserId, sosRateMap, sosUserIds, mapNode);
                computeMassacreRateMap(allUserSoldiers, attackUserId, massacreRateMap, massacreUserIds, mapNode);
                computeHeroWoundToDeathRateMap(allUserSoldiers, attackUserId, heroWoundToDeathRateMap, heroWoundToDeathUserIds, mapNode);
            }
        }
        
        Map<Long,Double> heroWoundToSurvivedRateMap = Maps.newHashMap();
        Map<Long,Double> heroDeadToWoundRateMap = Maps.newHashMap();
        //英雄伤转活  死转活技能都是所有战斗生效
        
        for(long attackUserId : attackers){
            computeHeroDeadToWoundRateMap(attackUserId,heroDeadToWoundRateMap,heroDeadToWoundUserIds,mapNode);
        }
        for(long userId : allUserSoldiers.keySet()){
            computeHeroWoundToSurvivedRateMap(userId, heroWoundToSurvivedRateMap, heroWoundToSurvivedUserIds, mapNode);
        } 
        
        for (Entry<Long, Map<Integer, Integer>> entry : allUserSoldiers.entrySet()) {
            UserInfo userInfo = AccountService.instance.getUserInfo(entry.getKey());
            Map<Integer, Integer> userSoldiers = entry.getValue();
            Map<Integer, Integer> survivedSoldiers = allSurvivedSoldiers.get(entry.getKey());
            if (survivedSoldiers == null) {
                survivedSoldiers = Maps.newHashMap();
                allSurvivedSoldiers.put(entry.getKey(), survivedSoldiers);
            }

            Map<Integer, Integer> deadSoldiers = allDeadSolider.get(entry.getKey());
            if (deadSoldiers == null) {
                deadSoldiers = Maps.newHashMap();
                allDeadSolider.put(entry.getKey(), deadSoldiers);
            }

            Map<Integer, Integer> woundedSoldiers = allWoundedSolider.get(entry.getKey());
            if (woundedSoldiers == null) {
                woundedSoldiers = Maps.newHashMap();
                allWoundedSolider.put(entry.getKey(), woundedSoldiers);
            }
            processSoldiersInBattle(userInfo, userSoldiers, survivedSoldiers, mapNode, woundedSoldiers, deadSoldiers, powerRate, attackers, battle, sosRateMap,
                    massacreRateMap, massacreToDeathMap, localCarnivalId, crossCarnivalId, heroWoundToDeathRateMap, heroWoundToDeathMap,
                    heroWoundToSurvivedRateMap, heroWoundToSurvivedMap, heroDeadToWoundRateMap, heroDeadToWoundMap, zombieHospitalMap);
        }
        allSurvivedSoldiers = Maps.newHashMap(allSurvivedSoldiers);
        for (TroopInfo troopInfo : allTroops) {
            troopInfo.setSoldiers(allSurvivedSoldiers.remove(troopInfo.getUserId()));
            TroopService.instance.update(troopInfo);
        }
        
        for(long attackUserId : attackers){
            UserInfo userInfo = AccountService.instance.getUserInfo(attackUserId);
            //英雄突破技能打点
            if(CityService.instance.getUserEffectValue(userInfo, TechEffectType.battleShield) > 0){
                HeroService.instance.recordSkillEffectLog(userInfo.getId(), HeroSkillType.battleShield.id(), TechEffectType.battleShield.id(), Time.nowInt());
            }
            
            if(CityService.instance.getUserEffectValue(userInfo, TechEffectType.deadToWound) > 0){
                HeroService.instance.recordSkillEffectLog(userInfo.getId(), HeroSkillType.firstAid.id(), TechEffectType.deadToWound.id(), Time.nowInt());
            }
        }
       
    }

    private void computeMassacreRateMap(Map<Long, Map<Integer, Integer>> allUserSoldiers, long attackUserId, Map<Long, Double> massacreRateMap,
            Set<Long> massacreUserIds, MapNode mapNode) {
        // 使用技能后的单人进攻战斗，将对方在该战斗中产生的10%伤兵消灭。（仅限攻打地其他领主城堡或资源田，以最先完成战斗结算的场次为准。该效果对援军生效。）
        UserSkill massacreSkill = SkillService.instance.findSkillByGid(attackUserId, SkillType.Massacre.id());
        if (massacreSkill != null && massacreSkill.isInBuff()) {
            double massacreRate = 0;
            UserInfo userInfo = AccountService.instance.getUserInfo(attackUserId);
            massacreRate = ConfigManager.getInstance().getUserSkillConfMap().get(SkillType.Massacre.id()).getEffect(TechEffectType.battleMassacre.id()) / ConstantConfig.base_percent_value;
            massacreUserIds.add(attackUserId);
            LoggerService.debug("user {} skillatk massacre mapNode {} success, massacreRate {}, massacre user {}", attackUserId, mapNode.getId(), massacreRate,
                    attackUserId);
            addSSOLog("massacre_take_effect", attackUserId, mapNode.getId(), massacreRate, attackUserId, 0);
            SkillService.instance.useInCDSkill(attackUserId, SkillType.Massacre);

            for (long userId : allUserSoldiers.keySet()) {
                if (userId == attackUserId)
                    continue;
                massacreRateMap.put(userId, massacreRate);
                LoggerService.debug("user {} skillatk massacre mapNode {} success, massacreRate {}, massacre user {}", userId, mapNode.getId(), -massacreRate,
                        userId);
                addSSOLog("massacre_take_effect", userId, mapNode.getId(), -massacreRate, userId, 0);
            }
        }
    }
    /**
     * 英雄小屠戮效果（伤兵转死兵）
     * @param allUserSoldiers
     * @param attackUserId
     * @param heroWoundToDeathRateMap
     * @param heroWoundToDeathUserIds
     * @param mapNode
     */
    private void computeHeroWoundToDeathRateMap(Map<Long, Map<Integer, Integer>> allUserSoldiers, long attackUserId, Map<Long, Double> heroWoundToDeathRateMap,
            Set<Long> heroWoundToDeathUserIds, MapNode mapNode) {
        UserInfo userInfo = AccountService.instance.getUserInfo(attackUserId);
        HeroInfo hero = HeroService.instance.getUserHero(userInfo.getId(), GlobalType.HeroPanda.id());
        if(hero == null)
        	return;
        HeroActiveSkill activeSkill = HeroService.instance.getHeroActiveSkill(userInfo.getId(), hero.getActiveSkillId());
        if(activeSkill == null)
        	return;
        if(activeSkill.isInBuff()) {
        	double woundToDeathRate = ConfigManager.getInstance().getHeroActiveSkillConfMap().get(HeroSkillType.killSolider.id()).getEffectMapByLevel(activeSkill.getLevel()).get(TechEffectType.killSolider.id()) / ConstantConfig.base_percent_value;
        	heroWoundToDeathUserIds.add(attackUserId);
        	LoggerService.debug("user {} heroskillatk woundToDeath mapNode {} success, woundToDeathRate {}, woundToDeath user {}", attackUserId, mapNode.getId(), woundToDeathRate,
                    attackUserId);
            addSSOLog("woundToDeath_take_effect", attackUserId, mapNode.getId(), woundToDeathRate, attackUserId, 0);
            HeroService.instance.recordSkillEffectLog(userInfo.getId(), HeroSkillType.killSolider.id(), TechEffectType.killSolider.id(), Time.nowInt());
            HeroService.instance.useInCDSkill(attackUserId, GlobalType.HeroPanda.id());
            CityService.instance.refreshUserEffects(userInfo);
            
            for (long userId : allUserSoldiers.keySet()) {
                if (userId == attackUserId)
                    continue;
                heroWoundToDeathRateMap.put(userId, woundToDeathRate);
                LoggerService.debug("user {} heroskillatk woundToDeath mapNode {} success, woundToDeathRate {}, woundToDeath user {}", userId, mapNode.getId(), -woundToDeathRate,
                        userId);
                addSSOLog("woundToDeath_take_effect", userId, mapNode.getId(), -woundToDeathRate, userId, 0);
            }
        }
    }

    private void computeSSORateMap(long attackUserId, Map<Long, Double> sosRateMap, Set<Long> sosUserIds, MapNode mapNode) {
        UserInfo userInfo = AccountService.instance.getUserInfo(attackUserId);
        // 使用技能后的首次单人出征战斗，损失的士兵全部会成为伤兵，直到医院的伤兵上限已满。（仅限攻打其他领主城堡或资源田）
        // 联盟建筑暂时不计效果(与王城战逻辑相关)
        UserSkill sosSkill = SkillService.instance.findSkillByGid(userInfo.getId(), SkillType.BattleFieldFirstAid.id());
        if (sosSkill.isInBuff()) {
            CityService.instance.refreshUserEffects(userInfo);
            double addWoundedRate = (CityService.instance.getUserEffectValue(userInfo, TechEffectType.battleFieldFirstAdd) / ConstantConfig.base_percent_value);
            sosRateMap.put(userInfo.getId(), addWoundedRate);
            SkillService.instance.useInCDSkill(userInfo.getId(), SkillType.BattleFieldFirstAid);
            LoggerService.debug("user {} skillatk sso attack mapNode {} success, woundRate {}", userInfo.getId(), mapNode.getId(), addWoundedRate);
            sosUserIds.add(userInfo.getId());
        }
    }
    
    /**
     * 英雄技能 伤兵转活兵
     * @param attackUserId
     * @param heroWoundToSurvivedRateMap
     * @param heroWoundToSurvivedUserIds
     * @param mapNode
     */
    private void computeHeroWoundToSurvivedRateMap(long attackUserId, Map<Long, Double> heroWoundToSurvivedRateMap, Set<Long> heroWoundToSurvivedUserIds, MapNode mapNode) {
        UserInfo userInfo = AccountService.instance.getUserInfo(attackUserId);
        double addWoundedRate = (CityService.instance.getUserEffectValue(userInfo, TechEffectType.recoverWound) / ConstantConfig.base_percent_value);
        if (addWoundedRate > 0) {
            heroWoundToSurvivedRateMap.put(userInfo.getId(), addWoundedRate);
            LoggerService.debug("user {} skillatk heroSso attack mapNode {} success, woundRate {}", userInfo.getId(), mapNode.getId(), addWoundedRate);
            heroWoundToSurvivedUserIds.add(userInfo.getId());
        }
    }
    
    /**
     * 英雄技能 死兵转伤兵
     * @param attackUserId
     * @param heroDeadToWoundRateMap
     * @param heroDeadToWoundUserIds
     * @param mapNode
     */
    private void computeHeroDeadToWoundRateMap(long attackUserId, Map<Long, Double> heroDeadToWoundRateMap, Set<Long> heroDeadToWoundUserIds, MapNode mapNode) {
        UserInfo userInfo = AccountService.instance.getUserInfo(attackUserId);
        double addWoundedRate = (CityService.instance.getUserEffectValue(userInfo, TechEffectType.deadToWound) / ConstantConfig.base_percent_value);
        if (addWoundedRate > 0) {
            heroDeadToWoundRateMap.put(userInfo.getId(), addWoundedRate);
            LoggerService.debug("user {} skillatk heroSso attack mapNode {} success, woundRate {}", userInfo.getId(), mapNode.getId(), addWoundedRate);
            heroDeadToWoundUserIds.add(userInfo.getId());
        }
    }

    private void processSoldiersInBattle(Map<Integer, Integer> allSoldiers, Map<Integer, Integer> survivedSoldiers, Map<Integer, Integer> woundedSoldiers,
                                         Map<Integer, Integer> deadSoldiers, double powerRate, int lostRateConf, int woundRateConf) {
        double surviveRate = Math.max(0, (Math.pow(powerRate, 0.5) - 0.1) * 0.6);
        double lostRate = lostRateConf / ConstantConfig.base_percent_value;
        surviveRate = Math.max(surviveRate, 1 - lostRate);
        double woundRateInScene = woundRateConf / ConstantConfig.base_percent_value;
        woundRateInScene = Math.min(1, woundRateInScene);

        for (Entry<Integer, Integer> entry : allSoldiers.entrySet()) {
            int gid = entry.getKey();
            int totalCount = entry.getValue();
            int survivedCount = survivedSoldiers.containsKey(gid) ? survivedSoldiers.get(gid) : 0;
            if (GlobalType.isTitan(gid) || GlobalType.isFighter(gid)) {
                survivedCount = 1;
            }
            if (survivedCount - totalCount > 0) { // 战斗计算时可能有1个兵的误差，原因还没找
                survivedCount = totalCount;
                survivedSoldiers.put(gid, survivedCount);
            }
            if (survivedCount == -1) {
                survivedCount = 0;
                survivedSoldiers.put(gid, survivedCount);
            }
            int deadCount = totalCount - survivedCount;

            int surviveAdd = (int) (deadCount * surviveRate);

            survivedCount += surviveAdd;
            deadCount -= surviveAdd;

            int woundedCount = (int) (deadCount * woundRateInScene) ;
            deadCount -= woundedCount;

            if (woundedCount > 0) {
                woundedSoldiers.put(gid, woundedCount);
            }
            if (deadCount > 0) {
                deadSoldiers.put(gid, deadCount);
            }
            if (survivedCount > 0) {
                survivedSoldiers.put(gid, survivedCount);
            }
        }

    }

    public void processSoldiersInBattle(UserInfo userInfo, Map<Integer, Integer> allSoldiers, Map<Integer, Integer> survivedSoldiers, MapNode mapNode, Map<Integer, Integer> woundedSoldiers,
            Map<Integer, Integer> deadSoldiers, double powerRate, Set<Long> attackers, Battle battle, Map<Long, Double> sosRateMap,
            Map<Long, Double> massacreRateMap, Map<Integer, Integer> massacreToDeathMap, long localCarnivalId, long crossCarnivalId,
            Map<Long, Double> heroWoundToDeathRateMap,Map<Integer, Integer> heroWoundToDeathMap,
            Map<Long, Double> heroWoundToSurvivedRateMap,Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap,
            Map<Long, Double> heroDeadToWoundRateMap,Map<Long, Map<Integer, Integer>> heroDeadToWoundMap,
            Map<Long, Map<Integer, Integer>> zombieHospitalMap) {
        BattleCharacter battleChar = null;
        if (mapNode.isAllianceNode()) {
            AllianceMapNode allianceNode = ((AllianceMapNode) mapNode);
            if (allianceNode.getAllianceId() == userInfo.getAllianceId()) {
                if (battle.isAllianceBoss()) {
                    battleChar = BattleCharacter.alliance_boss_defence;
                } else {
                    battleChar = BattleCharacter.help_defence;
                }
            } else {
                battleChar = BattleCharacter.attack;
            }
        } else {
            if (BattleService.instance.isEnemy(userInfo, mapNode) || mapNode.isNpc()) {
                battleChar = BattleCharacter.attack;
            } else if ((userInfo.getId() == mapNode.getUserId() && mapNode.isCity()) || mapNode.isResourceNode() || mapNode.isTreasureNode()) {
                battleChar = BattleCharacter.defence;
            } else {
                battleChar = BattleCharacter.help_defence;
            }
        }
        MapBuildingConf buildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(mapNode.getTypeId(), 0);
        if (buildingConf == null) {
            throw RPCExceptions.unknow();
        }

        String battleSceneKey = buildingConf.getGid() + "_" + battleChar.id() + "_0";
        if (mapNode.isKingdomNode() || mapNode.isKingdomTower()) {
            CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
            if (war != null && war.inFightStage()) {
                battleSceneKey = buildingConf.getGid() + "_" + battleChar.id() + "_1";
            }
        }
        BattleSceneConf battleSceneConf = ConfigManager.getInstance().getBattleSceneConfMap().get(battleSceneKey);
        if (battleSceneConf == null) {
            battleSceneConf = BattleSceneConf.getDefaultConf();
        }
        double surviveRate = Math.max(0, (Math.pow(powerRate, 0.5) - 0.1) * 0.6);
        double lostRate = battleSceneConf.getLostRate() / ConstantConfig.base_percent_value;
        surviveRate = Math.max(surviveRate, 1 - lostRate);

        boolean ssoTakeEffect = false;

        double woundRateInScene = battleSceneConf.getWoundRate() / ConstantConfig.base_percent_value;
        double woundRateByEffect = 0;

        if (sosRateMap.containsKey(userInfo.getId())) {
            double addWoundedRate = sosRateMap.get(userInfo.getId());
            woundRateInScene += addWoundedRate;
            LoggerService.debug("user {} sso attack mapNode {} success, woundRate {}", userInfo.getId(), mapNode.getId(), addWoundedRate);
            ssoTakeEffect = true;
        }

        boolean inAllianceTerritory = userInfo.hasAlliance() && TerritoryManager.instance.isMapNodeInTerritory(mapNode.getId(), userInfo.getAllianceId());
        if (inAllianceTerritory) {
            woundRateInScene += GlobalConf.instance.getIncreaseWoundedRateInAllianceTerritory() / ConstantConfig.base_percent_value;
        }
        woundRateInScene = Math.min(1, woundRateInScene);
        woundRateByEffect += CityService.instance.getUserEffectValue(userInfo, TechEffectType.woundedRate) / ConstantConfig.base_percent_value;
        woundRateByEffect += AlliBattleTechService.instance.getTechEffectValue(userInfo, TechEffectType.woundedRate) / ConstantConfig.base_percent_value;
        woundRateByEffect = Math.min(1, woundRateByEffect);
        LoggerService.debug("user {} surviveRate {} woundRateInScene {} woundRateByEffect{} survivedSoldiers {} allSoldiers{} ", userInfo.getId(), surviveRate,
                woundRateInScene, woundRateByEffect, JsonUtils.toString(survivedSoldiers), JsonUtils.toString(allSoldiers));
        if (ssoTakeEffect) {
            addSSOLog("sso_take_effect", userInfo.getId(), mapNode.getId(), surviveRate, 0, woundRateInScene);
        }
        
        //英雄技能的伤兵直接转活兵
        double heroWoundToSurvivedRate = 0;
        if(heroWoundToSurvivedRateMap.containsKey(userInfo.getId())){
            heroWoundToSurvivedRate = heroWoundToSurvivedRateMap.get(userInfo.getId());
        }
        //英雄技能 死兵转伤兵
        double heroDeadToWoundRate = 0;
        if(heroDeadToWoundRateMap.containsKey(userInfo.getId())){
            heroDeadToWoundRate = heroDeadToWoundRateMap.get(userInfo.getId());
        }
        boolean containsZombie = false;
        

        for (Entry<Integer, Integer> entry : allSoldiers.entrySet()) {
            int gid = entry.getKey();
            if(GlobalType.isZombieSolider(gid)){
                containsZombie = true;
            }
            int totalCount = entry.getValue();
            int survivedCount = survivedSoldiers.containsKey(gid) ? survivedSoldiers.get(gid) : 0;
            if (GlobalType.isTitan(gid) || GlobalType.isFighter(gid)) {
                survivedCount = 1;
            }
            if (survivedCount - totalCount > 0) { // 战斗计算时可能有1个兵的误差，原因还没找
                LoggerService.error("survivedCount - totalCount > 0 user {} gid {} total {} survived {} ", userInfo.getId(), gid, totalCount, survivedCount);
                survivedCount = totalCount;
                survivedSoldiers.put(gid, survivedCount);
            }
            if (survivedCount == -1) {
                LoggerService.error("survivedCount is -1 user {} gid {} total {} survived {} ", userInfo.getId(), gid, totalCount, survivedCount);
                survivedCount = 0;
                survivedSoldiers.put(gid, survivedCount);
            }
            int deadCount = totalCount - survivedCount;

            int surviveAdd = (int) (deadCount * surviveRate);

            survivedCount += surviveAdd;
            deadCount -= surviveAdd;
            if (mapNode.isWorldBoss()) {
                deadCount = (int) Math.pow(deadCount, GlobalConf.instance.getWorldBossWoundRate());
                survivedCount = totalCount - deadCount;
            }
            
//            if(GlobalType.isZombieSolider(gid)){
//                if (deadCount > 0) {
//                    deadSoldiers.put(gid, deadCount);
//                }
//                if (survivedCount > 0) {
//                    survivedSoldiers.put(gid, survivedCount);
//                }
//                continue;//如果是丧尸兵就不计算伤兵了
//            }

            int woundedCount = (int) (deadCount * woundRateInScene + (deadCount-(deadCount * woundRateInScene)) * woundRateByEffect) ;
            if (crossCarnivalId > 0 || localCarnivalId > 0) {
                woundedCount = deadCount;
            }

            deadCount -= woundedCount;
            if (deadCount < 0) {
                throw RPCExceptions.unknow(String.format("gid %d total %d survived %d dead %d lostAdd %d wounded %d ", gid, totalCount, survivedCount, deadCount, surviveAdd, woundedCount));
            }
            
            if(heroDeadToWoundRate > 0){
                int deadToWoundCount = Math.min((int)(deadCount * heroDeadToWoundRate), deadCount);
                deadCount -= deadToWoundCount;
                woundedCount += deadToWoundCount;
                
                Map<Integer, Integer> deadToWoundMap = heroDeadToWoundMap.get(userInfo.getId());
                if(deadToWoundMap == null){
                    deadToWoundMap = Maps.newHashMap();
                }
                deadToWoundMap.put(gid, deadToWoundCount);
                
                heroDeadToWoundMap.put(userInfo.getId(), deadToWoundMap);
                LoggerService.debug("user {} heroDeadToWound gid {} count {}",userInfo.getId(),gid,deadToWoundCount );
            }
            
            if(heroWoundToSurvivedRate > 0){
                int woundToSurvivedCount =  Math.min((int) (woundedCount * heroWoundToSurvivedRate), woundedCount);
                woundedCount -= woundToSurvivedCount;
                survivedCount += woundToSurvivedCount;
                
                Map<Integer, Integer> woundToSurvivedMap = heroWoundToSurvivedMap.get(userInfo.getId());
                if(woundToSurvivedMap == null){
                    woundToSurvivedMap = Maps.newHashMap();
                }
                woundToSurvivedMap.put(gid, woundToSurvivedCount);
                
                heroWoundToSurvivedMap.put(userInfo.getId(), woundToSurvivedMap);
                LoggerService.debug("user {} woundedCount {} heroWoundToSurvived gid {} count {} heroWoundToSurvivedRate {}",userInfo.getId(),woundedCount,gid,woundToSurvivedCount ,heroWoundToSurvivedRate);
            }
            
            
            if (woundedCount > 0) {
                woundedSoldiers.put(gid, woundedCount);
            }
            if (deadCount > 0) {
                deadSoldiers.put(gid, deadCount);
            }
            if (survivedCount > 0) {
                survivedSoldiers.put(gid, survivedCount);
            }
        }
        LoggerService.logSoldiers(userInfo.getId(), deadSoldiers, "dead_soldiers");
        if(containsZombie && battle.isPVP()){
            ZombiePetService.instance.logOperateZombieSolider(userInfo.getId(), 0, 0, 1);
        }
        
        double massacreRate = massacreRateMap.containsKey(userInfo.getId()) ? massacreRateMap.get(userInfo.getId()) : 0;
        double heroWoundToDeathRate = heroWoundToDeathRateMap.containsKey(userInfo.getId()) ? heroWoundToDeathRateMap.get(userInfo.getId()) : 0;

        if (crossCarnivalId > 0) {
            SuperCarnivalHospitalService.instance.addWoundedSoldiers(userInfo, crossCarnivalId, woundedSoldiers);
        } else if (localCarnivalId > 0) {
            SlaughterCarnivalActivityService.instance.addWoundedSoldiers(userInfo, localCarnivalId, woundedSoldiers);
        } else {
            processWoundedSoldiers(userInfo, woundedSoldiers, deadSoldiers, massacreRate, massacreToDeathMap,heroWoundToDeathRate,heroWoundToDeathMap,zombieHospitalMap);
        }
//        processDeadSoldierToSpaceWarHospital(userInfo, deadSoldiers);
    }

    private void processDeadSoldierToSpaceWarHospital(long userId, Map<Integer, Integer> deadSoldiers) {
        if (!ValveManager.instance.isOpenSpaceWarHospital()) {
            return;
        }
        if (deadSoldiers.isEmpty()) {
            return;
        }
        SpaceWar war = SpaceWarService.instance.getCurrentWar();
        if (war != null && war.isFight()) {
            SpaceWarHospital hospital = SpaceWarService.instance.refreshSWHospital(war, userId);
            int hospitalPop = hospital.getDeadPop();
            int capacity = GlobalConf.instance.getSpaceWarHospitalCapacity();
            int leftHospitalPop = capacity - hospitalPop;
            if (leftHospitalPop <= 0) {
                LoggerService.debug("processDeadSoldierToSpaceWarHospital hospital pop {} capacity {}", hospitalPop, capacity);
                return;
            }

            /*
             * 转化上限单位数T=min(总死兵*转化比例, 医院剩余容量)
             *
             * 伪代码实现
             * Map<L, List<G>> L是等级，List<G>按兵种人口倒序
             * for (max(L)->min(L)) 按等级从高到低判断
             *      if (TotalPop(List<G>) > T) 该等级人口数大于转化数，按比例进医院
             *          TT = T
             *          for (G : List<G>)
             *              intoHospital(G)=Ceil(Dead(G)/TotalPop(List<G>)*TT) 至少放1个进去尝试
             *              while (Pop(intoHospital(G)) > T) 该单位向上取整超出容量了，减少到能放入医院
             *                  intoHospital(G)--
             *              if (intoHospital(G) > 0) 实际有放入时再保存
             *                  hospital save
             *                  T -= Pop(intoHospital(G))
             *          end
             *          循环完成后可能会查少量人口，继续在下一等级去寻找
             *      else 该等级人口数小于转化数，该等级所有兵全进医院，计算剩余转化数，进入下一等级的判断
             *          T-=TotalPop(List<G>)
             *          intoHospital(G)=Dead(G)
             *      end
             *      if (T=0) break
             *  end
             *
             */
            Map<Integer, Integer> deadMap = hospital.getDeadMap();

            int deadPop = (int) Math.ceil(WarriorConfManager.getInstance().getWarriorPopulation(deadSoldiers) * GlobalConf.instance.getSpaceWarHospitalRate());
            int realPop = Math.min(deadPop, leftHospitalPop);

            Map<Integer, List<Integer>> levelGids = Maps.newHashMap();
            Map<Integer, Integer> levelPops = Maps.newHashMap();
            for (Entry<Integer, Integer> entry : deadSoldiers.entrySet()) {
                int gid = entry.getKey();
                int count = entry.getValue();
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
                int level = conf.getLevel();
                if (!levelGids.containsKey(conf.getLevel())) {
                    List<Integer> gids = Lists.newArrayList(gid);
                    levelGids.put(level, gids);
                } else {
                    List<Integer> gids = levelGids.get(level);
                    gids.add(gid);
                }
                levelPops.put(level, levelPops.getOrDefault(level, 0) + conf.getPopulation() * count);
            }
            List<Integer> lvs = Lists.newArrayList(levelGids.keySet());
            lvs.sort(Comparator.reverseOrder());
            for (int level : lvs) {
                List<Integer> gids = levelGids.get(level);
                int levelPop = levelPops.get(level);
                if (levelPop >= realPop) {
                    double tempPop = realPop;
                    gids.sort(new Comparator<Integer>() {
                        @Override
                        public int compare(Integer gid1, Integer gid2) {
                            WarriorConf conf1 = WarriorConfManager.getInstance().getWarriorConf(gid1);
                            WarriorConf conf2 = WarriorConfManager.getInstance().getWarriorConf(gid2);
                            if (conf1.getPopulation() == conf2.getPopulation()) {
                                return conf1.getOrder() - conf2.getOrder();
                            }
                            return conf2.getPopulation() - conf1.getPopulation();
                        }
                    });
                    for (int gid : gids) {
                        int count = deadSoldiers.get(gid);
                        WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
                        if (conf.getPopulation() > realPop) {
                            continue;
                        }
                        int sendToHospital = (int) Math.ceil((tempPop / levelPop) * count);
                        while (sendToHospital * conf.getPopulation() > realPop) {
                            sendToHospital--;
                        }
                        if (sendToHospital > 0) {
                            deadMap.put(gid, deadMap.getOrDefault(gid, 0) + sendToHospital);
                            realPop -= (sendToHospital * conf.getPopulation());
                        }
                    }
                } else {
                    realPop -= levelPop;
                    for (int gid : gids) {
                        int count = deadSoldiers.get(gid);
                        deadMap.put(gid, deadMap.getOrDefault(gid, 0) + count);
                    }
                }
                if (realPop == 0) {
                    break;
                }
            }
            SpaceWarService.instance.updateHospital(hospital);
            CommonResponse.getUpdate(userId).spaceWarHospital = ViewService.instance.createSpaceWarHospitalView(userId);
        }
    }

    private void processWoundedSoldiersInSlaughterCarnival(UserInfo userInfo, Map<Integer, Integer> woundedSoldiers, long slaughterCarnivalId) {
       
    }

    public void processWoundedSoldiers(UserInfo userInfo, Map<Integer, Integer> woundedSoldiers, Map<Integer, Integer> deadSoldiers,
            double massacreRate,Map<Integer, Integer> massacreToDeathMap,
            double heroWoundToDeathRate,Map<Integer, Integer> heroWoundToDeathMap,
            Map<Long, Map<Integer, Integer>> zombieHospitalMap
            ) {
        
        int hospitalCapacity = CityService.instance.getHospitalCapacityLeft(userInfo, true);
        List<Integer> allGid = new ArrayList<Integer>(WarriorConfManager.getInstance().getWarriorConfMap().keySet());
        allGid.remove((Integer) GlobalType.warriorPupplet.id());
        allGid.add(0, (Integer) GlobalType.warriorPupplet.id());
        Map<Integer, Integer> woundedToDead = new HashMap<Integer, Integer>();
        List<Integer> processedGid = new ArrayList<Integer>();
        for (int level = 99; level >= 0; level--) {
            List<Integer> currentGids = new ArrayList<Integer>();
            for (Integer gid : allGid) {
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
                if (conf == null) {
                    continue;
                }
                if (!processedGid.contains(gid) && (conf.getLevel() == level || gid == GlobalType.warriorPupplet.id()) && woundedSoldiers.containsKey(gid)) {
                    currentGids.add(gid);
                    processedGid.add(gid);
                }
            }
            if (!currentGids.isEmpty()) {
                int currentTotalPop = 0;
                for (Integer gid : currentGids) {
                    currentTotalPop += woundedSoldiers.get(gid) * WarriorConfManager.getInstance().getWarriorPopulation(gid);
                }
                double rate = Math.min(currentTotalPop, hospitalCapacity) * 1.0 / currentTotalPop;
                currentTotalPop = Math.min(currentTotalPop, hospitalCapacity);
                //hospitalCapacity -= currentTotal;
                for (int i = 0; i < currentGids.size(); i++) {
                    int gid = currentGids.get(i);
                    int count = (int) (woundedSoldiers.get(gid) * rate);
                    if (i == currentGids.size() - 1) {
                        count = Math.min(woundedSoldiers.get(gid), currentTotalPop / WarriorConfManager.getInstance().getWarriorPopulation(gid));
                    }
                    int woundPop = count * WarriorConfManager.getInstance().getWarriorPopulation(gid);
                    currentTotalPop -= woundPop;
                    hospitalCapacity -= woundPop;
                    int dead = woundedSoldiers.get(gid) - count;
                    if (dead > 0) {
                        if (deadSoldiers.containsKey(gid)) {
                            deadSoldiers.put(gid, deadSoldiers.get(gid) + dead);
                        } else {
                            deadSoldiers.put(gid, dead);
                        }
                        woundedToDead.put(gid, dead);
                    }
                    woundedSoldiers.put(gid, count);
                }
            }
        }

        Map<Integer, Integer> tempMassacreToDeath = Maps.newHashMap();
        Map<Integer,Integer> tempHeroWoundToDeath = Maps.newHashMap();
        if (massacreRate > 0 || heroWoundToDeathRate > 0) {
            for (int gid : woundedSoldiers.keySet()) {
                int massacreDead = (int) (woundedSoldiers.get(gid) * massacreRate);
                int heroWoundDead = (int)(woundedSoldiers.get(gid) * heroWoundToDeathRate);
                int reallyWoundToDead = Math.min(woundedSoldiers.get(gid), massacreDead + heroWoundDead);
                if (massacreDead > 0 || heroWoundDead > 0) {
                    int wounded = Math.max(0, woundedSoldiers.get(gid) - massacreDead - heroWoundDead);
                    if (wounded > 0) {
                        woundedSoldiers.put(gid, wounded);
                    } else {
                        woundedSoldiers.remove(gid);
                    }
                    if (deadSoldiers.containsKey(gid)) {
                        deadSoldiers.put(gid, deadSoldiers.get(gid) + reallyWoundToDead);
                    } else {
                        deadSoldiers.put(gid, reallyWoundToDead);
                    }
                    if (massacreToDeathMap.containsKey(gid)) {
                        massacreToDeathMap.put(gid, massacreToDeathMap.get(gid) + massacreDead);
                    } else {
                        massacreToDeathMap.put(gid, massacreDead);
                    }
                    if (heroWoundToDeathMap.containsKey(gid)) {
                        heroWoundToDeathMap.put(gid, heroWoundToDeathMap.get(gid) + heroWoundDead);
                    } else {
                        heroWoundToDeathMap.put(gid, heroWoundDead);
                    }
                    if (tempMassacreToDeath.containsKey(gid)) {
                        tempMassacreToDeath.put(gid, tempMassacreToDeath.get(gid) + massacreDead);
                    } else {
                        tempMassacreToDeath.put(gid, massacreDead);
                    }
                    
                    if (tempHeroWoundToDeath.containsKey(gid)) {
                        tempHeroWoundToDeath.put(gid, tempHeroWoundToDeath.get(gid) + heroWoundDead);
                    } else {
                        tempHeroWoundToDeath.put(gid, heroWoundDead);
                    }
                }
            }
        }
        
        Map<Integer, Integer> notWoundToDeadMap = GameUtility.dec(deadSoldiers, woundedToDead);
        Map<Integer, Integer> zombieHospitalSolidersMap = Maps.newHashMap();
        
        Map<Integer, Integer> hosipitalFullToZomHospitalMap = new HashMap<>();
        processDeadSolidersToZombieHospital(userInfo, woundedSoldiers, deadSoldiers, woundedToDead, true, zombieHospitalSolidersMap,hosipitalFullToZomHospitalMap);
        processDeadSolidersToZombieHospital(userInfo, woundedSoldiers, deadSoldiers, notWoundToDeadMap, false, zombieHospitalSolidersMap,null);
        
        
        if(zombieHospitalSolidersMap.size() > 0){
            zombieHospitalMap.put(userInfo.getId(), zombieHospitalSolidersMap);
        }
        Army army = ArmyService.instance.getUserArmy(userInfo.getId());
        if(army.getZombieHospitalReset() == 1) {
        	Map<Integer,Integer> normalHospitalMap = GameUtility.decAbs(woundedSoldiers, zombieHospitalSolidersMap);
            ArmyService.instance.addWoundedSoldiers(userInfo, normalHospitalMap);
        }else {
        	ArmyService.instance.addWoundedSoldiers(userInfo, woundedSoldiers);
		}
        
        Map<Integer, Integer> normalHospitalFullDeadMap = GameUtility.dec(woundedToDead, hosipitalFullToZomHospitalMap);
        int fullDeadCount = WarriorConfManager.getInstance().getWarriorPopulation(normalHospitalFullDeadMap);
        if (fullDeadCount > 0) { //这边有一个问题，就是如果医院没有满，那么被屠戮的玩家并不知道自己被屠戮杀死了多少部队，只不过感觉影响应该不大
            Mails.sendHospitalFullMail(userInfo, normalHospitalFullDeadMap, tempMassacreToDeath, tempHeroWoundToDeath);
        }
    }
    
    /**
     * 死兵进生化医院
     * @param userInfo
     * @param deadSoldiers
     */
    public void processDeadSolidersToZombieHospital(UserInfo userInfo, Map<Integer, Integer> woundedSoldiers, Map<Integer, Integer> deadSoldiers, Map<Integer, Integer> targetDeadSoliders,boolean isWoundToDead,
    		Map<Integer, Integer> zombieHospitalSolidersMap, Map<Integer, Integer> hosipitalFullToZomHospitalMap){
        if(targetDeadSoliders == null || targetDeadSoliders.size() == 0)
            return;
        ZombiePetHospital hospital = ZombiePetService.instance.getZombiePetHospital(userInfo.getId());
        if(hospital == null){
            LoggerService.debug("user {} processDeadSolidersToZombieHospital hospital is null ",userInfo.getId());
            return;
        }
        
        int hospitalCapacity = CityService.instance.getZombieHospitalCapacityLeft(userInfo);
        
        double deadToZombieHospitalRate = 0;
        if(isWoundToDead){
            deadToZombieHospitalRate = 1;
        }else {
            deadToZombieHospitalRate += CityService.instance.getUserEffectValue(userInfo, TechEffectType.deadToZombieHospitalRate) / ConstantConfig.base_percent_value;
        }
        if(deadToZombieHospitalRate <= 0)
            return;
        Map<Integer, Integer> deadToZombieHospitalTemp = Maps.newHashMap();//不是真正进生化医院的 之后计算生化医院容量
        for (Entry<Integer, Integer> entry : targetDeadSoliders.entrySet()) {
//            if(GlobalType.isZombieSolider(entry.getKey())){
//                continue;
//            }
            int deadCount = entry.getValue();
            int deadToHospitalCount = Math.min((int)(deadCount * deadToZombieHospitalRate), deadCount);
            
            deadToZombieHospitalTemp.put(entry.getKey(), deadToHospitalCount);
            LoggerService.debug("user {} deadToZombieHospitalTemp gid {} count {}",userInfo.getId(),entry.getKey() ,deadToHospitalCount);
        }
        
        Map<Integer, Integer> deadToZombieHospitalReal = Maps.newHashMap();//真正进入生化医院的
        
        
        List<Integer> allGid = new ArrayList<Integer>(WarriorConfManager.getInstance().getWarriorConfMap().keySet());
        List<Integer> processedGid = new ArrayList<Integer>();
        for (int level = 99; level >= 0; level--) {
            List<Integer> currentGids = new ArrayList<Integer>();
            for (Integer gid : allGid) {
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
                if (conf == null) {
                    continue;
                }
                if (!processedGid.contains(gid) && (conf.getLevel() == level) && deadToZombieHospitalTemp.containsKey(gid)) {
                    currentGids.add(gid);
                    processedGid.add(gid);
                }
            }
            if (!currentGids.isEmpty()) {
                int currentTotalPop = 0;
                for (Integer gid : currentGids) {
                    currentTotalPop += deadToZombieHospitalTemp.get(gid) * WarriorConfManager.getInstance().getWarriorPopulation(gid);
                }
                double rate = Math.min(currentTotalPop, hospitalCapacity) * 1.0 / currentTotalPop;
                currentTotalPop = Math.min(currentTotalPop, hospitalCapacity);
                for (int i = 0; i < currentGids.size(); i++) {
                    int gid = currentGids.get(i);
                    int count = (int) (deadToZombieHospitalTemp.get(gid) * rate);
                    if (i == currentGids.size() - 1) {
                        count = Math.min(deadToZombieHospitalTemp.get(gid), currentTotalPop / WarriorConfManager.getInstance().getWarriorPopulation(gid));
                    }
                    int woundPop = count * WarriorConfManager.getInstance().getWarriorPopulation(gid);
                    currentTotalPop -= woundPop;
                    hospitalCapacity -= woundPop;
                    
                    if(count > 0){
                        deadToZombieHospitalReal.put(gid, count);
                    }
                }
            }
        }

      
        for (Entry<Integer, Integer> entry : deadToZombieHospitalReal.entrySet()) {
            int gid = entry.getKey();
            int count = entry.getValue();
            deadSoldiers.put(gid, Math.max(deadSoldiers.get(gid) - count, 0));
            woundedSoldiers.put(gid, woundedSoldiers.get(gid) == null ? count : woundedSoldiers.get(gid) + count);
        }
        if(hospital.getWoundedMap() == null || hospital.getWoundedMap().size() == 0){
            if(deadToZombieHospitalReal.size() > 0){
                hospital.setLastUpdateFluidTime(Time.nowInt());
            }
        }
        
        hospital.addWoundeds(deadToZombieHospitalReal);
        Map<Integer, Integer> tempZombieHospitalSolidersMap = Maps.newHashMap();
        tempZombieHospitalSolidersMap = GameUtility.add(zombieHospitalSolidersMap, deadToZombieHospitalReal);
        if(isWoundToDead) {
        	hosipitalFullToZomHospitalMap.putAll(deadToZombieHospitalReal);
        }
        zombieHospitalSolidersMap.clear();
        zombieHospitalSolidersMap.putAll(tempZombieHospitalSolidersMap);
        
        ZombiePetService.instance.updateZombiePetHospital(hospital);

//        ArmyService.instance.addZombieHospitalWoundedSoldiersLog(userInfo.getId(), deadToZombieHospitalReal);

        CommonResponse.getUpdate(userInfo.getId()).zombieHospital = ViewService.instance.createZombieHospitalView(userInfo.getId());
    }

    private Map<Long, Map<Integer, Integer>> processKilledSoldiersInBattle(Map<Long, Map<Integer, List<Double>>> scores, Set<Long> attackers, Map<Long, Map<Integer, Integer>> survivedSoldierMap,
                                                                           Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        Map<Long, Map<Integer, Integer>> killMap = getKillMapFromScore(attackers, scores, 0);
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
            computeTotalLoss(attackers, woundedSoliderMap, totalKills);
            computeTotalLoss(attackers, deathSoliderMap, totalKills);
            attackerFinalTotalKill = totalKills[1];
            defenderFinalTotalKill = totalKills[0];
        }

        adjustKilledSoldierMap(killMap, attackers, attackerTotalKill, defenderTotalKill, attackerFinalTotalKill, defenderFinalTotalKill);
        return killMap;
    }


    // 战斗引擎算出来的杀兵数和战斗结果算出来的杀兵数是不一致的，一个是真实的杀兵，一个是要算拆损存活的，所以用一个比值重算一遍
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersInBattle(Battle battle, Set<Long> attackers, Map<Long, Map<Integer, Integer>> survivedSoldierMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        return processKilledSoldiersInBattle(battle.getFinalBattleData().scores, attackers, survivedSoldierMap, woundedSoliderMap, deathSoliderMap);
    }

    private Map<Long, Map<Integer, Integer>> processKilledSoldiersPopInBattle(Map<Long, Map<Integer, List<Double>>> scores, Set<Long> attackers,
                                                                              Map<Long, Map<Integer, Integer>> survivedSoldierMap,
                                                                              Map<Long, Map<Integer, Integer>> woundedSoliderMap,
                                                                              Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        Map<Long, Map<Integer, Integer>> killMap = getKillMapFromScore(attackers, scores, 2);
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
            computeTotalLossPop(attackers, woundedSoliderMap, totalKills);
            computeTotalLossPop(attackers, deathSoliderMap, totalKills);
            attackerFinalTotalKill = totalKills[1];
            defenderFinalTotalKill = totalKills[0];
        }

        adjustKilledSoldierMap(killMap, attackers, attackerTotalKill, defenderTotalKill, attackerFinalTotalKill, defenderFinalTotalKill);
        return killMap;
    }

    // 战斗引擎算出来的杀兵数和战斗结果算出来的杀兵数是不一致的，一个是真实的杀兵，一个是要算拆损存活的，所以用一个比值重算一遍
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersPopInBattle(Battle battle, Set<Long> attackers,
            Map<Long, Map<Integer, Integer>> survivedSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        return processKilledSoldiersPopInBattle(battle.getFinalBattleData().scores, attackers, survivedSoldierMap, woundedSoliderMap, deathSoliderMap);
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

    private Map<Long, Map<Integer, Integer>> getKillMapFromScore(Set<Long> attackers, Map<Long, Map<Integer, List<Double>>> scores, int index) {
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

/*
        for (Entry<Long, Map<Integer, List<Double>>> entry : battle.getFinalBattleData().scores.entrySet()) {
            long userId = entry.getKey();
            boolean isAttacker = attackers.contains(userId);
            Map<Integer, List<Double>> scores = entry.getValue();
            Map<Integer, Integer> killedScores = new HashMap<Integer, Integer>();
            for (Entry<Integer, List<Double>> scoreItem : scores.entrySet()) {
                Integer score = scoreItem.getValue().get(0).intValue();
                killedScores.put(scoreItem.getKey(), score);
                if (isAttacker) {
                    attackerTotalKill += score;
                } else {
                    defenderTotalKill += score;
                }
            }
            killMap.put(userId, killedScores);
        }
        for (Entry<Long, Map<Integer, Integer>> entry : woundedSoliderMap.entrySet()) {
            long userId = entry.getKey();
            boolean isAttacker = attackers.contains(userId);
            if (isAttacker) {
                defenderFinalTotalKill += WarriorConfManager.getInstance().getWarriorPopulation(entry.getValue());
            } else {
                attackerFinalTotalKill += WarriorConfManager.getInstance().getWarriorPopulation(entry.getValue());
            }
        }
        for (Entry<Long, Map<Integer, Integer>> entry : deathSoliderMap.entrySet()) {
            long userId = entry.getKey();
            boolean isAttacker = attackers.contains(userId);
            if (isAttacker) {
                defenderFinalTotalKill += WarriorConfManager.getInstance().getWarriorPopulation(entry.getValue());
            } else {
                attackerFinalTotalKill += WarriorConfManager.getInstance().getWarriorPopulation(entry.getValue());
            }
        }
        float attackerKillRate = attackerTotalKill == 0 ? 0 : ((float) attackerFinalTotalKill) / attackerTotalKill;
        float defenderKillRate = defenderTotalKill == 0 ? 0 : ((float) defenderFinalTotalKill) / defenderTotalKill;
        for (Entry<Long, Map<Integer, Integer>> entry : killMap.entrySet()) {
            long userId = entry.getKey();
            boolean isAttacker = attackers.contains(userId);
            for (Entry<Integer, Integer> soldierItem : entry.getValue().entrySet()) {
                if (isAttacker) {
                    soldierItem.setValue(Math.round(soldierItem.getValue() * attackerKillRate));
                } else {
                    soldierItem.setValue(Math.round(soldierItem.getValue() * defenderKillRate));
                }
            }
        }
        return killMap;
    }
*/
    private void addSoldier(Map<Long, Map<Integer, Integer>> soldiers, long userId, int type, int count) {
        Map<Integer, Integer> userSoldiers = soldiers.get(userId);
        if (userSoldiers == null) {
            userSoldiers = new HashMap<Integer, Integer>();
            soldiers.put(userId, userSoldiers);
        }
        Integer currentCount = userSoldiers.get(type);
        if (currentCount != null) {
            count += currentCount;
        }
        userSoldiers.put(type, count);
    }

    private BurningBuild damageMapNode(Map<Long, Map<Integer, Integer>> attackerSoldiers, MapNode mapNode, BattleReport battleReport, long attackTotalPower) {
        BurningBuild burningBuild = null;
        if (mapNode.isAllianceNode()) {
            AllianceMapNode allianceMapNode = (AllianceMapNode) mapNode;
            AllianceBuildingInfo allianceBuilding = AllianceBuildingService.instance.getAllianceBuilding(allianceMapNode.getAllianceId(), allianceMapNode.getBuildingId());
            if (attackerSoldiers.keySet().size() > 0) {
                allianceBuilding.setLastAttacker(Lists.newArrayList(attackerSoldiers.keySet()).get(0));
            } else {
                allianceBuilding.setLastAttacker(UserInfo.ADMIN_USER);
            }
            allianceBuilding.setBattleId(battleReport == null ? BattleReport.NO_REPORT : battleReport.getId());
            burningBuild = AllianceBuildingService.instance.damage(allianceBuilding, attackTotalPower);
            AllianceBuildingService.instance.update(allianceBuilding);
        } else if (mapNode.isCity()) {
            CityNode cityNode = (CityNode) mapNode;
            UserInfo userInfo = AccountService.instance.getUserInfo(cityNode.getUserId());
            burningBuild = WallService.instance.damage(userInfo);
        }
        return burningBuild;
    }

    private BattleReport createBattleReport(MapNode mapNode, Battle battle) {
        List<BattleTroopData> joinedTroopDataList = battle.getFinalBattleData().joinedTroopDataList;
        BattleTroopData defendTroop = null;
        for (BattleTroopData troopData : joinedTroopDataList) {
            if (!BattleService.instance.isEnemy(troopData.userId, mapNode)) {
                defendTroop = troopData;
                break;
            }
        }
        if (defendTroop == null) {
            return null;
        }
        BattleData battleData = BattleService.instance.createInitBattleData(mapNode, battle);
        battleData.marchingTroops = joinedTroopDataList;
        battleData.retreatUsers = battle.getRetreatUsers();
        battleData.attacker = battle.getFirstAttackerId();
        battleData.attackerLastPathX = battle.getFirstAttackerPosX();
        battleData.attackerLastPathY = battle.getFirstAttackerPosY();
        battleData.defender = battle.getFirstDefenderId();
        battleData.setArmySourceId();
        battleData.isWorldBoss = battle.getCurrentBattleData().isWorldBoss;
        if (battle.isPVP() && GlobalConf.instance.getPvpDamageRate() != 0) {
            battleData.pvpDamageRate = GlobalConf.instance.getPvpDamageRate();
        }
        battleData.attackRangeRate = battle.getCurrentBattleData().attackRangeRate;

        BattleReport battleReport = new BattleReport();
        battleReport.setNodeId(mapNode.getId());
        battleReport.setStartTime((int) (battle.getStartTime() / 1000));
        battleReport.setEndTime((int) (battle.getFinishTime() / 1000));

        try {
            battleReport.setData(MyMessagePack.getInstance().write(battleData));
        } catch (IOException e) {
            throw RPCExceptions.unknow(e);
        }
        storageManager.create(battleReport);
        return battleReport;

    }
    
    public BattleReport createBattleReport(long nodeId, int startTime, int finishTime, BattleData battleData) {
        BattleReport battleReport = new BattleReport();
        battleReport.setNodeId(nodeId);
        battleReport.setStartTime(startTime);
        battleReport.setEndTime(finishTime);

        try {
            battleReport.setData(MyMessagePack.getInstance().write(battleData));
        } catch (IOException e) {
            throw RPCExceptions.unknow(e);
        }
        storageManager.create(battleReport);
        return battleReport;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    // 联盟boss的结果处理,要计算联盟的得分
    public List<MarchingTroop> processAllianceNpcResult(Battle battle, BattleResult processResult) {
        AllianceFlagNode flagNode = (AllianceFlagNode) MapNodeManager.getInstance().getMapNodeRead(battle.getNodeId());
        long allianceId = flagNode.getAllianceId();
        CrossOptimizeManager.sendGetBattleResultMessage(battle.getWatcherIds(), battle.getId(), processResult.isAttackerWin);

        MarchingTroop attackTroop = null;
        List<MarchingTroop> attackTroops = new ArrayList<MarchingTroop>();
        BattleData battleData = battle.getFinalBattleData();
        for (BattleTroopData troopData : battleData.joinedTroopDataList) {
            long troopId = troopData.troopId;
            long userId = troopData.userId;
            if (userId == UserInfo.NPC_USER) {
                TroopInfo troopInfo = TroopService.instance.getTroopInfo(userId, troopId);
                if (troopInfo == null) {
                    LoggerService.error("processAllianceNpcResult, find npc troop is null!battleId={}, troopId={}", battle.getId(), troopId);
                }
                TroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);
                attackTroop = MarchingTroopManager.getInstance().getTroopRead(troopId);
                attackTroops.add(attackTroop);
                break;
            }
        }

        // 联盟事件记录 暂时不加

        AllianceBossNpcInfo npcInfo = AllianceBossService.instance.getAllianceBossNpcById(allianceId, attackTroop.getNpcId());
        Map<Integer, Double> bossLeftHpMap = new HashMap<Integer, Double>();
        bossLeftHpMap.putAll(npcInfo.getSoldiers());
        Map<Long, Integer> damageScoreMap = calcAllianceBossScore(battle, bossLeftHpMap, attackTroop);
        Map<Long, long[]> mailScoreMap = new HashMap<Long, long[]>();
        AllianceBossState bossState = AllianceBossService.instance.getCurrentAllianceBossState(allianceId);
        // 计算积分,刷新排行榜,积分计算由于是浮点会出现一些误差
        long totalDps = 0;
        for (Long userId : damageScoreMap.keySet()) {
            int dps = damageScoreMap.get(userId);
            int score = dps / 10000;
            UserAllianceBoss userAllianceBoss = AllianceBossService.instance.getCurrentUserAllianceBoss(userId);
            if (userAllianceBoss == null) {
                userAllianceBoss = AllianceBossService.instance.createUserAllianceBoss(userId, bossState);
            }
            userAllianceBoss.addScore(score);
            userAllianceBoss.addFightCount();
            if (!processResult.isAttackerWin) {
                userAllianceBoss.addKillCount();
            }
            if (score > 0) {
                BattlePassService.instance.asynRecord(AccountService.instance.getUserInfo(userId), BattlePassTaskType.AllianceNPC, 1);
            }
            AllianceBossService.instance.updateUserAllianceBoss(userAllianceBoss);
            long[] scoreArr = new long[] { dps, score, userAllianceBoss.getScore() };
            mailScoreMap.put(userId, scoreArr);
            totalDps += dps;

            RankingManager.instance.recordAlianceBossRanking(RankInfoType.AllianceBossUserRank, userId, userAllianceBoss.getScore(), Time.nowLong());
        }
        LoggerService.debug("processAllianceNpcResult battleId:{},nodeId:{},totalDps:{} allianceId {}", battle.getId(), battle.getNodeId(), totalDps, allianceId);
        bossState.addScore((int) (totalDps / 10000));
        AllianceBossService.instance.updateAllianceBossState(bossState);

        sendAllianceBossMail(processResult, attackTroop, mailScoreMap);

        if (!processResult.isAttackerWin) {
            // 增加联盟积分
            int killScore = AllianceBossConfManager.instance.getKillScore(npcInfo.getGid(), npcInfo.getLevel());
            bossState.addScore(killScore);
            npcInfo.setState(AllianceBossNpcState.killed.id());
            AllianceBossService.instance.updateAllianceBossNpc(npcInfo);

        } else {
            // 存储怪物血量
            npcInfo.setSoldiders(bossLeftHpMap);
            AllianceBossService.instance.updateAllianceBossNpc(npcInfo);
        }

        RankingManager.instance.recordAlianceBossRanking(RankInfoType.AllianceBossRank, allianceId, bossState.getScore(), bossState.getFinishTime());
        return attackTroops;
    }

    // 计算当前战斗用户积分,消耗boss的血量比例
    private Map<Long, Integer> calcAllianceBossScore(Battle battle, Map<Integer, Double> bossLeftHpMap, MarchingTroop attackTroop) {
        Map<Long, Double> killMap = Maps.newHashMap();
        BattleData battleData = battle.getFinalBattleData();
        AllianceBossNpcInfo npcInfo = AllianceBossService.instance.getAllianceBossNpc(attackTroop.getNpcId());
        for (Entry<Long, Map<Integer, List<Double>>> entry : battle.getFinalBattleData().scores.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, List<Double>> scores = entry.getValue();
            double totalScore = 0;
            for (Entry<Integer, List<Double>> scoreItem : scores.entrySet()) {
                totalScore += scoreItem.getValue().get(0);
            }
            killMap.put(userId, totalScore);
        }
        if (bossLeftHpMap.size() > 0) {
            for (int gid : bossLeftHpMap.keySet()) {
                double leftHp = battle.getFinalBattleData().leftAttackBossHpRate;
                bossLeftHpMap.put(gid, leftHp);
                LoggerService.debug("alliboss hp battleId:{},gid:{},hp:{}", battle.getId(), gid, leftHp);
                break;
            }
        }
        Map<Long, Integer> retMap = new HashMap<Long, Integer>();
        for (Long userId : killMap.keySet()) {
            if (userId.equals(UserInfo.NPC_USER)) {
                continue;
            } else {
                double dps = killMap.get(userId);
                // boss总血量
                WarriorConf wConf = WarriorConfManager.getInstance().getWarriorConf(npcInfo.getGid());
                long bossTotalHp = wConf.getHp();
                int addScore = 0;
                // 浮点数会出现 1.0000000000000004 这种情况
                if (dps > 0) {
                    addScore = (int) (bossTotalHp * dps);
                    addScore = (int) Math.min(addScore, bossTotalHp);
                    if (addScore < 0) {
                        LoggerService.debug("calcAllianceBossScore error dps:{},addScore:{},totalHp:{} overflow", dps, addScore, bossTotalHp);
                        addScore = 0;
                    }
                } else {
                    addScore = 0;
                }
                if (!retMap.containsKey(userId)) {
                    retMap.put(userId, 0);
                }
                retMap.put(userId, retMap.get(userId) + addScore);
            }
        }
        return retMap;

    }

    private void sendAllianceBossMail(BattleResult result, MarchingTroop npcTroop, Map<Long, long[]> killedMap) {
        MapNode mapNode = result.mapNode;
        boolean isAttackerWin = result.isAttackerWin;
        List<TroopInfo> troops = result.troops;
        Map<Long, Integer> powerLoseMap = result.powerLoseMap;
        Map<Long, Integer> totalPowerMap = result.powerBeforeBattleMap;
        BattleReport battleReport = result.battleReport;
        Map<Long, Map<Integer, Integer>> survivedSoldierMap = result.survivedSoldierMap;
        Map<Long, Map<Integer, Integer>> woundedSoliderMap = result.woundedSoliderMap;
        Map<Long, Map<Integer, Integer>> deathSoliderMap = result.deathSoliderMap;
        Map<Long, Map<Integer, Integer>> killSoliderMap = result.killSoliderMap;

        long bossId = npcTroop.getNpcId();
        AllianceBossNpcInfo npcInfo = AllianceBossService.instance.getAllianceBossNpc(bossId);

        Map<Long, PvpUser> defenderMap = Maps.newHashMap();
        Set<Long> defenders = result.defenders;
        for (long userId : defenders) {
            UserInfo uInfo = AccountService.instance.getUserInfo(userId);
            if (uInfo == null) {
                continue;
            }
            PvpUser pvpUser = new PvpUser();
            pvpUser.setUserId(userId);
            pvpUser.setPowerLose(powerLoseMap.get(userId));

            // 设置战斗数据详细信息
            pvpUser.addSurvived(survivedSoldierMap.get(userId));
            pvpUser.addWounded(woundedSoliderMap.get(userId));
            pvpUser.addDeath(deathSoliderMap.get(userId));
            pvpUser.addKill(killSoliderMap.get(userId));
            pvpUser.setTechs(BattleService.instance.getBattleTechsFromBattleResult(result, userId));
            pvpUser.setTitanBattleInfo(BattleService.instance.getTitanBattleInfoFromBattleResult(result, userId));
            pvpUser.setTitanSkinInfo(BattleService.instance.getTitanSkinInfoFromBattleResult(result, userId));
            pvpUser.setFightBattleInfo(BattleService.instance.getFighterBattleInfoFromBattleResult(result, userId));
            pvpUser.setNodeId(uInfo.getCityNodeId());
            defenderMap.put(pvpUser.getUserId(), pvpUser);
            pvpUser.setAllianceId(uInfo.getAllianceId());

        }

        Mails.sendAllianceBossMail(mapNode, !isAttackerWin, troops, powerLoseMap, totalPowerMap, battleReport, survivedSoldierMap, woundedSoliderMap, deathSoliderMap, killedMap, npcInfo, defenderMap,
                result);
    }

    public NpcBattleResult processActivityNpcResult(Battle battle, BattleResult battleResult, NpcConf conf) {
        //        Map<Integer, Double> bossLeftHpMap = getNpcLeftHp(battle);
        Map<Long, Double> userDamageMap = getNpcBattleUserDamageMap(battle);
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(conf.getSoldierGid());
        Map<Long, Long> damageScoreMap = getScoreMap(userDamageMap, warriorConf);

        NpcBattleResult npcBattleResult = new NpcBattleResult();
        //        npcBattleResult.bossLeftHpMap = bossLeftHpMap;
        npcBattleResult.bossLeftHpRate = battle.getFinalBattleData().leftBossHpRate;
        npcBattleResult.userDamageMap = userDamageMap;
        npcBattleResult.conf = conf;
        npcBattleResult.damageScoreMap = damageScoreMap;
        return npcBattleResult;
    }

    private Map<Long, Long> getScoreMap(Map<Long, Double> killMap, WarriorConf warriorConf) {
        Map<Long, Long> retMap = new HashMap<Long, Long>();
        for (Long userId : killMap.keySet()) {
            if (userId.equals(UserInfo.NPC_USER)) {
                continue;
            } else {
                double dps = killMap.get(userId);
                // boss总血量
                long bossTotalHp = warriorConf.getHp();
                long addScore = 0;
                if (dps > 1) {
                    addScore = (int) bossTotalHp;
                } else if (dps > 0) {
                    addScore = (int) (bossTotalHp * dps);
                } else {
                    addScore = 0;
                }
                if (!retMap.containsKey(userId)) {
                    retMap.put(userId, 0l);
                }
                retMap.put(userId, retMap.get(userId) + addScore);
            }
        }
        return retMap;
    }

    private Map<Long, Double> getNpcBattleUserDamageMap(Battle battle) {
        Map<Long, Double> killMap = new HashMap<Long, Double>();
        for (Entry<Long, Map<Integer, List<Double>>> entry : battle.getFinalBattleData().scores.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, List<Double>> scores = entry.getValue();
            double totalScore = 0;
            for (Entry<Integer, List<Double>> scoreItem : scores.entrySet()) {
                totalScore += scoreItem.getValue().get(0);
            }
            killMap.put(userId, totalScore);
        }
        return killMap;
    }

    protected Map<Integer, Double> getNpcLeftHp(Battle battle) {
        Map<Integer, Double> retMap = new HashMap<Integer, Double>();
        BattleData battleData = battle.getFinalBattleData();
        for (BattleArmyData armyData : battleData.snapData.armies) {
            for (BattleWarriorData warriorData : armyData.warriors) {
                for (Entry<Long, Map<Integer, Double>> entry : warriorData.soldiers.entrySet()) {
                    long userId = entry.getKey();
                    if (userId == UserInfo.NPC_USER) {
                        for (Entry<Integer, Double> entry2 : entry.getValue().entrySet()) {
                            int gid = entry2.getKey();
                            double leftHp = entry2.getValue();
                            retMap.put(gid, leftHp);
                        }
                    }
                }
            }
        }
        return retMap;
    }

    public void addSSOLog(String name, long userId, long nodeId, double surviveRate, double sceneWoundRate, double techWoundRate) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(nodeId), String.valueOf(surviveRate), String.valueOf(sceneWoundRate),
                    String.valueOf(techWoundRate));
            log.setLogName(name);
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add sso take effect log error");
        }
    }
}
