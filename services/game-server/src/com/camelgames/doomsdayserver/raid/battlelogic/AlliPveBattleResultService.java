package com.camelgames.doomsdayserver.raid.battlelogic;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlefield.BattleFieldBattleResult;
import com.camelgames.doomsdayserver.battlefield.BattleProcessUtils;
import com.camelgames.doomsdayserver.battlefield.BattleResultProcessorPattern;
import com.camelgames.doomsdayserver.battlefield.DefaultBattleLogic;
import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveBattleReport;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveBattleReportResult;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveNpcTroopExtra;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidArmy;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidFlagUser;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.configs.AllianceRaidConfManager;
import com.camelgames.doomsdayserver.configs.AllianceRaidTroopConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.raid.AllianceRaidArmyService;
import com.camelgames.doomsdayserver.raid.AllianceRaidFlagService;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidMailManager;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AlliPveTroopService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCExceptions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class AlliPveBattleResultService extends BattleResultProcessorPattern {

    public static AlliPveBattleResultService instance;

    GameStorageManager storageManager;

    public AlliPveBattleResultService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public DefaultBattleLogic getBattleLogic() {
        return battleLogic;
    }

    public void setBattleLogic(DefaultBattleLogic battleLogic) {
        this.battleLogic = battleLogic;
    }

    @Override
    protected void processWoundedSoldiers(long userId, Map<Integer, Integer> woundedSoldiers, Map<Integer, Integer> deatSoldiers) {
        AllianceRaidArmy army = AllianceRaidArmyService.instance.getRaidArmy(userId);
        army.addWoundedSoldier(woundedSoldiers);
        AllianceRaidArmyService.instance.update(army);
    }

    @Override
    public BattleFieldBattleResult processBattleResult(BattlefieldNodeBattle battle) {
        BattleFieldMapNode mapNode = battleLogic.getWriteNode(battle.getNodeId());

        BattleFieldBattleResult result = createGeneralBattleResult(battle);
        addKillSoldierCount(result, result.mapNode.getAllianceWarId());

        List<PvpUser> attackerMap = createPvpUserList(result.attackers, result);
        List<PvpUser> defenderMap = createPvpUserList(result.defenders, result);

        Set<Long> users = Sets.newHashSet();
        users.addAll(result.attackers);
        users.addAll(result.defenders);

        AlliPveBattleReport battleReport = createBattleReport(mapNode, battle);//
        Map<Integer, List<Long>> resultIds = new HashMap<Integer, List<Long>>();
        for (Long userId : users) {
            if (UserInfo.NPC_USER == userId) {
                continue;
            }
            WorldUser attUser = WorldUserManager.getInstance().getUserRead(userId);
            if (attUser != null) {
                // 创建reportResult
                AlliPveBattleReportResult attackResult = new AlliPveBattleReportResult();
                attackResult.setAttack(result.attackers.contains(userId));
                attackResult.setEndTime(battleReport.getEndTime());
                attackResult.setNodeId(mapNode.getNodeId());
                attackResult.setPlayBackId(battleReport.getId());
                int tServerId = ConstantConfig.server_id;
                attackResult.setServerId(tServerId);
                attackResult.setUserId(userId);
                attackResult.setWin(result.isAttackerWin);
                attackResult.setAttackerList(attackerMap);
                attackResult.setDefenderList(defenderMap);
                attackResult.setQuickFight(battle.isQuickFight());
                createReportResult(attackResult);
                List<Long> list = resultIds.get(tServerId);
                if (list == null) {
                    list = new ArrayList<Long>();
                    resultIds.put(tServerId, list);
                }
                list.add(attackResult.getId());
            }
        }
        result.serverReportResultIds = resultIds;
        return result;
    }

    private void addKillSoldierCount(BattleFieldBattleResult result, long raidId) {
        Map<Long, Map<Integer, Integer>> killMap = result.userKilledSoldierMap;
        Map<Long, AllianceRaidFlagUser> map = AllianceRaidFlagService.instance.getFlagMap(raidId);
        for (Long uid : killMap.keySet()) {
            if (uid == UserInfo.NPC_USER) {
                continue;
            }
            Map<Integer, Integer> soldierMap = killMap.get(uid);
            AllianceRaidFlagUser flagUser = map.get(uid);
            if (flagUser == null) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(uid);
                flagUser = AllianceRaidFlagService.instance.createUserFlag(raidId, uid, user.getAllianceId());
            }
            flagUser.addKillSolider(soldierMap);
            AllianceRaidFlagService.instance.update(flagUser);

            // 下发个人积分变化
            int userScore = AllianceRaidMailManager.calcKillScore(flagUser);
            RequestContext.getAlliBattleUpdateUserData(uid).personalScore = userScore;
            RequestContext.getAlliBattleUpdateUserData(uid).killScore = AllianceRaidFlagService.instance.calcKillSoliderScore(flagUser.getWarId(), flagUser.getUserId());
        }
    }

    private void createReportResult(AlliPveBattleReportResult reportResult) {
        storageManager.create(reportResult);
    }

    private List<PvpUser> createPvpUserList(Set<Long> users, BattleFieldBattleResult result) {
        Map<Long, Map<Integer, Integer>> survivedSoldierMap = result.survivedSoldierMap;
        Map<Long, Map<Integer, Integer>> woundedSoliderMap = result.woundedSoliderMap;
        Map<Long, Map<Integer, Integer>> killSoliderMap = result.killSoliderMap;
        Map<Long, Map<Integer, Integer>> killSoliderPopMap = result.killSoldierPopMap;
        List<BattleUnit> troops = result.troops;
        List<PvpUser> retList = Lists.newArrayList();
        if (users == null || users.isEmpty()) {
            return retList;
        }

        if (users.iterator().next() == UserInfo.NPC_USER) {
            Map<Integer, Integer> npcSoldierTotalDifficultyMap = new HashMap<Integer, Integer>();

            for (BattleUnit tr : troops) {
                if (tr.getUserId() != UserInfo.NPC_USER) {
                    continue;
                }
                PvpUser pu = createNpcUser(tr.getBattleUnitId(), tr.getUserId(), survivedSoldierMap, woundedSoliderMap, killSoliderMap,killSoliderPopMap);
                pu.setSurvivals(tr.getMailSurvivesSoldiers());
                pu.setDeaths(calcDeadSoldiers(result.npcTroopAllSoldierBefore.get(tr.getBattleUnitId()), tr.getSoldiers()));
                AlliPveNpcTroopExtra extra = AlliPveTroopService.instance.getAlliPveExtra(tr.getBattleUnitId());
                if (extra != null) {
                    AllianceRaidTroopConf troopConf = AllianceRaidConfManager.instance.getNpcTroopConf(extra.getConfId());
                    if (troopConf != null) {
                        pu.setDifficulty(troopConf.getDifficulty());
                        retList.add(pu);

                        Map<Integer, Integer> soldierMap = GameUtility.convertIntListToMap(troopConf.npcList);
                        for (Integer key : soldierMap.keySet()) {
                            Integer df = npcSoldierTotalDifficultyMap.get(key);
                            df = df == null ? 0 : df;
                            df = df + troopConf.getDifficulty();
                            npcSoldierTotalDifficultyMap.put(key, df);
                        }
                    }
                }
            }

//            Map<Integer, Integer> npcKillCountMap = killSoliderMap.get(UserInfo.NPC_USER);
//            if (npcKillCountMap != null) {
//                for (PvpUser pu : retList) {
//                    int difficulty = pu.getDifficulty();
//                    long troopId = pu.getTroopId();
//                    AlliPveNpcTroopExtra extra = AlliPveTroopService.instance.getAlliPveExtra(troopId);
//                    Map<Integer, Integer> trKillMap = new HashMap<Integer, Integer>();
//                    if (extra != null) {
//                        AllianceRaidTroopConf troopConf = AllianceRaidConfManager.instance.getNpcTroopConf(extra.getConfId());
//                        Map<Integer, Integer> soldierMap = GameUtility.convertIntListToMap(troopConf.npcList);
//                        for (Integer key : soldierMap.keySet()) {
//                            float p = (float) (difficulty * 1.0 / npcSoldierTotalDifficultyMap.get(key));
//                            if (npcKillCountMap.containsKey(key)) {
//                                GameUtility.addAnyValue(trKillMap, key, (int) (npcKillCountMap.get(key) * p));
//                            }
//                        }
//                        pu.setKills(trKillMap);
//                    }
//                }
//            } else {
//                LoggerService.debug("alliPveBattleResult quickly error battleId:{}", result.battle.getId());
//            }
            
            Map<Integer, Integer> npcKillPopMap = killSoliderPopMap.get(UserInfo.NPC_USER);
            Map<Integer, Integer> npcKillPopMapCopy = Maps.newHashMap();
            if (npcKillPopMap != null) {
                
                for(Entry<Integer, Integer> entry : npcKillPopMap.entrySet()){
                    npcKillPopMapCopy.put(entry.getKey(), entry.getValue());
                }
                
                for (PvpUser pu : retList) {
                    int difficulty = pu.getDifficulty();
                    long troopId = pu.getTroopId();
                    AlliPveNpcTroopExtra extra = AlliPveTroopService.instance.getAlliPveExtra(troopId);
                    Map<Integer, Integer> trKillMap = new HashMap<Integer, Integer>();
                    if (extra != null) {
                        AllianceRaidTroopConf troopConf = AllianceRaidConfManager.instance.getNpcTroopConf(extra.getConfId());
                        Map<Integer, Integer> soldierMap = GameUtility.convertIntListToMap(troopConf.npcList);
                        for (Integer key : soldierMap.keySet()) {
                            float p = (float) (difficulty * 1.0 / npcSoldierTotalDifficultyMap.get(key));
                            if (npcKillPopMap.containsKey(key)) {
                                int newValue = Math.round(npcKillPopMap.get(key) * p);
                                int remainKill = npcKillPopMapCopy.get(key);
                                if (newValue > remainKill) {
                                    newValue = remainKill;
                                }
                                GameUtility.addAnyValue(trKillMap, key, newValue);
                                remainKill -= newValue;
                                npcKillPopMapCopy.put(key, remainKill);
                            }
                        }
                        pu.addKillPop(trKillMap);
//                        pu.addKillPop(killSoliderPopMap.get(pu.getUserId()));
                    }
                }
            } else {
                LoggerService.debug("alliPveBattleResult quickly error battleId:{}", result.battle.getId());
            }

        } else {
            for (BattleUnit tr : troops) {
                if (tr.getUserId() == UserInfo.NPC_USER) {
                    continue;
                }
                long userId = tr.getUserId();
                PvpUser pu = createPvpUser(userId, survivedSoldierMap, woundedSoliderMap, killSoliderMap,killSoliderPopMap, tr);
                if (pu != null) {
                    retList.add(pu);
                }
            }
        }
        return retList;
    }

    // 特殊处理monster的死兵数量
    private Map<Integer, Integer> calcDeadSoldiers(Map<Integer, Integer> beforeSoldiers, Map<Integer, Integer> afterSoldiers1) {
        Map<Integer, Integer> deadMap = GameUtility.dec(beforeSoldiers, afterSoldiers1);
        Map<Integer, Integer> retMap = new HashMap<Integer, Integer>();
        for (Integer key : deadMap.keySet()) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(key);
            if (conf.isMonster()) {
                int deadCount = deadMap.get(key);
                if (deadCount >= beforeSoldiers.get(key)) {
                    retMap.put(key, 1);
                }
            } else {
                retMap.put(key, deadMap.get(key));
            }
        }
        return retMap;
    }

    private PvpUser createPvpUser(long userId, Map<Long, Map<Integer, Integer>> survivedSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderPopMap, BattleUnit troop) {
        PvpUser pu = null;
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (wu != null) {
            pu = new PvpUser();
            pu.setUserId(userId);
            Map<Integer, Integer> survivied = Maps.newHashMap();
            if (survivedSoldierMap.containsKey(userId))
                survivied = survivedSoldierMap.get(userId);
            pu.setSurvivals(survivied);

            Map<Integer, Integer> wounded = Maps.newHashMap();
            if (woundedSoliderMap.containsKey(userId))
                wounded = woundedSoliderMap.get(userId);
            pu.setWounded(wounded);

            Map<Integer, Integer> kill = Maps.newHashMap();
            if (killSoliderMap.containsKey(userId)) {
                // 过滤过怪物
                kill = killSoliderMap.get(userId);
                Map<Integer, Integer> newKill = Maps.newHashMap();
                for (Integer key : kill.keySet()) {
                    WarriorConf wConf = WarriorConfManager.getInstance().getWarriorConf(key);
                    if (wConf.isMonster()) {
                        continue;
                    }
                    newKill.put(key, kill.get(key));
                }

                kill = newKill;
            }
            pu.setKills(kill);
            pu.addKillPop(killSoliderPopMap.get(userId));

            pu.setTechs(AlliPveBattleLogic.instance.getBattleTechs(userId, troop));
            pu.setAllianceId(wu.getAllianceId());
        }
        return pu;
    }

    private PvpUser createNpcUser(long troopId, long userId, Map<Long, Map<Integer, Integer>> survivedSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> killSoliderMap,Map<Long, Map<Integer, Integer>> killSoliderPopMap) {
        PvpUser pu = null;
        if (userId == UserInfo.NPC_USER) {
            Map<Integer, Integer> survivied = Maps.newHashMap();
            Map<Integer, Integer> wounded = Maps.newHashMap();
            Map<Integer, Integer> kill = Maps.newHashMap();
            pu = new PvpUser();
            pu.setUserId(userId);
            if (survivedSoldierMap.containsKey(userId))
                survivied = survivedSoldierMap.get(userId);
            pu.setSurvivals(survivied);

            if (woundedSoliderMap.containsKey(userId))
                wounded = woundedSoliderMap.get(userId);
            pu.setDeaths(wounded);

            if (killSoliderMap.containsKey(userId))
                kill = killSoliderMap.get(userId);
            pu.setKills(kill);
            if(killSoliderPopMap.containsKey(userId)){
                pu.addKillPop(killSoliderMap.get(userId));
            }

            pu.setTroopId(troopId);

            pu.setAllianceId(userId);
            pu.setUserId(userId);
        }
        return pu;
    }

    private AlliPveBattleReport createBattleReport(BattleFieldMapNode mapNode, BattlefieldNodeBattle battle) {
        List<BattleTroopData> joinedTroopDataList = battle.getFinalBattleData().joinedTroopDataList;
        BattleTroopData defendTroop = null;
        for (BattleTroopData troopData : joinedTroopDataList) {
            if (!battleLogic.isEnemy(mapNode, troopData.userId)) {
                defendTroop = troopData;
                break;
            }
        }
        if (defendTroop == null) {
            return null;
        }
        BattleData battleData = BattleProcessUtils.createInitBattleData(mapNode, battle);
        battleData.marchingTroops = joinedTroopDataList;
        battleData.retreatUsers = battle.retreatUsers;
        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();
        battleData.alliBattleFirstAttackNodeId = 1;
        AlliPveBattleReport battleReport = new AlliPveBattleReport();
        battleReport.setNodeId(mapNode.getId());
        battleReport.setStartTime((int) (battle.getStartTime() / 1000));
        battleReport.setEndTime((int) (battle.getFinishTime() / 1000));
        battleReport.setNodeId(mapNode.getNodeId());
        battleReport.setWarId(mapNode.getAllianceWarId());
        battleData.setArmySourceId();

        try {
            battleReport.setData(MyMessagePack.getInstance().write(battleData));
        } catch (IOException e) {
            throw RPCExceptions.unknow(e);
        }
        storageManager.create(battleReport);
        return battleReport;
    }

    @Override
    protected void processTroopUnitAfterBattle(BattleFieldBattleResult result) {
        Map<Long, Map<Integer, Integer>> allSurvivedSoldiers = new HashMap<Long, Map<Integer, Integer>>(result.survivedSoldierMap);
        List<BattleUnit> allTroops = result.troops;
        List<BattleUnit> npcTroops = new ArrayList<BattleUnit>();
        Map<Integer, Integer> npcTroopSoldierTotalCount = new HashMap<Integer, Integer>();
        for (BattleUnit troopInfo : allTroops) {
            if (troopInfo.getUserId() != UserInfo.NPC_USER) {
                troopInfo.setSoldiers(allSurvivedSoldiers.remove(troopInfo.getUserId()));
                battleLogic.updateTroopUnit(troopInfo);
            } else {
                npcTroopSoldierTotalCount = GameUtility.add(npcTroopSoldierTotalCount, troopInfo.getSoldiers());
                npcTroops.add(troopInfo);
            }
        }

        Map<Integer, Integer> npcTotalDeadCount = GameUtility.add(result.woundedSoliderMap.get(UserInfo.NPC_USER), result.deathSoliderMap.get(UserInfo.NPC_USER));
        Map<Long, Map<Integer, Integer>> npcTroopDeadSoldiers = new HashMap<Long, Map<Integer, Integer>>();
        for (Integer soldierGid : npcTotalDeadCount.keySet()) {
            int soldierCount = npcTotalDeadCount.get(soldierGid);
            double deadProp = soldierCount * 1.0 / npcTroopSoldierTotalCount.get(soldierGid);
            for (BattleUnit npcUnit : npcTroops) {
                int currentTrDeadCount = (int) Math.round(npcUnit.getSoldierCount(soldierGid) * deadProp);
                if (currentTrDeadCount > 0) {
                    Map<Integer, Integer> troopDeadMap = npcTroopDeadSoldiers.get(npcUnit.getBattleUnitId());
                    // 当npc没有伤亡的时候 ,troopDeadSoldiers是空map
                    if (troopDeadMap == null) {
                        troopDeadMap = new HashMap<Integer, Integer>();
                        npcTroopDeadSoldiers.put(npcUnit.getBattleUnitId(), troopDeadMap);
                    }
                    troopDeadMap.put(soldierGid, currentTrDeadCount);
                }
            }
        }

        Map<Long, Map<Integer, Integer>> troopBeforeCount = new HashMap<Long, Map<Integer, Integer>>();
        for (BattleUnit npcUnit : npcTroops) {
            troopBeforeCount.put(npcUnit.getBattleUnitId(), npcUnit.getSoldiers());
            Map<Integer, Integer> troopDeadMap = npcTroopDeadSoldiers.get(npcUnit.getBattleUnitId());
            if (troopDeadMap != null) {
                Map<Integer, Integer> survSoldier = GameUtility.dec(npcUnit.getSoldiers(), troopDeadMap);
                npcUnit.setSoldiers(survSoldier);
                battleLogic.updateTroopUnit(npcUnit);
            }
        }
        result.npcTroopAllSoldierBefore = troopBeforeCount;
    }
}
