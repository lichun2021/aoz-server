package com.camelgames.doomsdayserver.service.dungeonexplorer;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonArmy;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerActivity;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerEffectType;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.DungeonBattleResult;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

/**
 * @Title: DungeonExplorerBattleResultService
 * @ClassName: com.camelgames.doomsdayserver.service.dungeonexplorer.DungeonExplorerBattleResultService.java
 * @Description: 地牢战斗结果运算服务，含伤兵，奖励计算
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-08-27
 */
public class DungeonExplorerBattleResultService {

    public static DungeonExplorerBattleResultService instance;

    public DungeonExplorerBattleResultService() {
        instance = this;
    }

    public DungeonBattleResult processBattle(BattleData battleData, BattleData finalBattleDate, int startTime, UserDungeonArmy army,
                                             UserDungeonExplorerActivity activity, boolean isGenWounded) {
        BattleReport battleReport = saveCommonBattleReportForBackPlay(battleData, startTime);
        Long attacker = finalBattleDate.attacker;
        Long defender = finalBattleDate.defender;
        UserInfo userInfo = AccountService.instance.getUserInfo(activity.getUserId());

        Map<Integer, Integer> survivedSoldierMap = Maps.newHashMap();
        Map<Integer, Integer> woundedSoliderMap = Maps.newHashMap();
        boolean isAttackerWin = finalBattleDate.attackerWin;

        if (isGenWounded) {
            // 剩余兵处理
            Map<Integer, Integer> fallSoldierMap = computeFallSoldierMap(finalBattleDate.scores);
            Map<Integer, Integer> joinSoliderMap = Maps.newHashMap();
            for (BattleTroopData troopData : finalBattleDate.joinedTroopDataList) {
                for (BattleTroopWarriorData wd : troopData.warriors) {
                    //仅仅添加玩家的兵力数据
                    if (troopData.userId > 0) {
                        for (Map.Entry<Integer, Double> soldierEntry : wd.soldiers.entrySet()) {
                            GameUtility.add(joinSoliderMap, soldierEntry.getKey(), soldierEntry.getValue().intValue());
                        }
                    }
                }
            }
            processSoldiersInBattle(userInfo, fallSoldierMap, survivedSoldierMap, woundedSoliderMap, army, activity);
        }

        return new DungeonBattleResult(isAttackerWin, attacker, defender, battleReport, survivedSoldierMap, woundedSoliderMap);
    }

    /**
     * 保存通用战斗报告供回放拉取
     *
     * @param battleData
     * @param startTime
     * @return
     */
    private BattleReport saveCommonBattleReportForBackPlay(BattleData battleData, int startTime) {
        BattleReport battleReport = new BattleReport();
        battleReport.setNodeId(-1L);
        battleReport.setStartTime(startTime);
        battleReport.setEndTime(Time.nowInt());
        try {
            battleReport.setData(MyMessagePack.getInstance().write(battleData));
        } catch (IOException e) {
            throw RPCExceptions.unknow(e);
        }
        DungeonExplorerService.instance.createBattleReport(battleReport);
        return battleReport;
    }

    private Map<Integer, Integer> computeFallSoldierMap(Map<Long, Map<Integer, List<Double>>> scores) {
        Map<Integer, Integer> r = Maps.newHashMap();
        for (Entry<Long, Map<Integer, List<Double>>> entry : scores.entrySet()) {
            long userId = entry.getKey();

            if (userId < 0) {
                continue;
            }

            Map<Integer, Integer> gidAndLoss = Maps.newHashMap();
            for (Entry<Integer, List<Double>> gidAndStats : entry.getValue().entrySet()) {
                int gid = gidAndStats.getKey();
                //加一个很小的数值主要是处理数值精度问题，例如用户有100个士兵，损失可能是100.0000000000001，经过ceil有可能得到101
                int loss = (int) Math.ceil(gidAndStats.getValue().get(1) - 0.000001f);
                gidAndLoss.put(gid, loss);
            }
            return gidAndLoss;
        }


        return r;
    }

    public void processSoldiersInBattle(UserInfo user, Map<Integer, Integer> fallSoldierMap, Map<Integer, Integer> oneUserSuriviveSoldierMap,
                                        Map<Integer, Integer> oneUserWoundedSoldierMap, UserDungeonArmy userDungeonArmy,
                                        UserDungeonExplorerActivity userDungeonExplorerActivity) {

        double lostRate = GlobalConf.instance.getDungeonLostRate() / ConstantConfig.base_percent_value;
        double surviveRate = 1 - lostRate;
        double woundRateInScene = GlobalConf.instance.getDungeonWoundRate() / ConstantConfig.base_percent_value;
        woundRateInScene = Math.min(1, woundRateInScene);

        for (Entry<Integer, Integer> entry : fallSoldierMap.entrySet()) {
            int gid = entry.getKey();

            //丧尸兵不损耗，不死不伤;泰坦也是不死不伤
            if (GlobalType.isZombieSolider(gid) || GlobalType.isTitan(gid) || GlobalType.isFighter(gid)) {
                //LoggerService.debug("Dungeon explorer cal battle: uid {},  gid {} is zombie soldier , no wound", userDungeonExplorerActivity.getUserId(),gid);
                continue;
            }
            int beforeFightSoldierNum = entry.getValue();

            //战斗引擎返回的数据中如果没有死亡数时不执行运算
            if (beforeFightSoldierNum <= 0) {
                /*LoggerService.debug("Dungeon Explorer cal buff:Jump cal:jump soldier because fallNum is zero:{}", entry.getKey());*/
                continue;
            }


            int survivedNum = oneUserSuriviveSoldierMap.containsKey(gid) ? oneUserSuriviveSoldierMap.get(gid) : 0;


            // 战斗计算时可能有1个兵的误差，原因还没找
            if (survivedNum - beforeFightSoldierNum > 0) {
                LoggerService.error("survivedCount - totalCount > 0 user {} gid {} total {} survived {} ", user.getId(), gid, beforeFightSoldierNum, survivedNum);
                survivedNum = beforeFightSoldierNum;
                oneUserSuriviveSoldierMap.put(gid, survivedNum);
            }
            if (survivedNum == -1) {
                LoggerService.error("survivedCount is -1 user {} gid {} total {} survived {} ", user.getId(), gid, beforeFightSoldierNum, survivedNum);
                survivedNum = 0;
                oneUserSuriviveSoldierMap.put(gid, survivedNum);
            }
            int deadNum = beforeFightSoldierNum - survivedNum;

            int surviveAdd = (int) (deadNum * surviveRate);

            survivedNum += surviveAdd;
            deadNum -= surviveAdd;
            //累乘衰减率
            double lowerWoundRate = userDungeonExplorerActivity.getWoundDecreaseBuffEffectValue(DungeonExplorerEffectType.LowerInjuryRate.id());
            int woundedCount = (int) (deadNum * woundRateInScene);

            //最终受伤数
            int finalWoundedCount = (int) (woundedCount * lowerWoundRate);


            //返还存活数，生成最终存活数
            int dungeonEffectRecover = deadNum - finalWoundedCount;
            survivedNum += dungeonEffectRecover;
            //对死亡数处理为0
            deadNum -= dungeonEffectRecover;

            deadNum -= finalWoundedCount;
            if (deadNum != 0) {
                throw RPCExceptions.unknow(String.format("gid %d total %d survived %d dead %d lostAdd %d wounded %d ", gid, beforeFightSoldierNum, survivedNum, deadNum, surviveAdd, woundedCount));
            }

            if (finalWoundedCount > 0) {
                oneUserWoundedSoldierMap.put(gid, finalWoundedCount);
            }

            if (survivedNum > 0) {
                oneUserSuriviveSoldierMap.put(gid, survivedNum);
            }


        }

        userDungeonArmy.setSoldierMap(GameUtility.dec(userDungeonArmy.getSoldierMap(), oneUserWoundedSoldierMap));
        userDungeonArmy.setWoundedMap(GameUtility.add(userDungeonArmy.getWoundedMap(), oneUserWoundedSoldierMap));

        DungeonExplorerService.instance.updateUserDungeonArmy(userDungeonArmy);

        dealUserLifeExtension(userDungeonArmy, userDungeonExplorerActivity);
    }

    private void dealUserLifeExtension(UserDungeonArmy army, UserDungeonExplorerActivity activity) {
        long woundedPop = WarriorConfManager.getInstance().getWarriorPopulation(army.getWoundedMap());
        long alivePop = WarriorConfManager.getInstance().getWarriorPopulation(army.getSoldierMap());
        if (woundedPop * GlobalConf.instance.getDungeonCureRate() >= alivePop) {
            if (GlobalConf.instance.getDungeonCureTimesLimit() - activity.getCureTimes() > 0) {
                activity.setLifeExtension(GameEnums.DungeonLifeExtensionState.NeedCure.id());
                DungeonExplorerService.instance.updateUserActivity(activity);
            }
        }
    }


}
