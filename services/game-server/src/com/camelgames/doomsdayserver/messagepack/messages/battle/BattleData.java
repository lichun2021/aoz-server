package com.camelgames.doomsdayserver.messagepack.messages.battle;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.TreeMap;

public class BattleData extends MessageBase implements Cloneable {

    @MessageField(name = "id")
    public long id;
    @MessageField(name = "marchingTroops")
    public List<BattleTroopData> marchingTroops = new ArrayList<BattleTroopData>();
    @MessageField(name = "enteringTroops")
    public List<BattleTroopData> enteringTroops = new ArrayList<BattleTroopData>();
    @MessageField(name = "retreatingUsers")
    public List<BattleRetreatUser> retreatUsers = new ArrayList<BattleRetreatUser>();
    @MessageField(name = "scores")
    public Map<Long, Map<Integer, List<Double>>> scores = new HashMap<Long, Map<Integer, List<Double>>>(); // List<Double> 第一个为kill数量,有时候为击杀的怪物血量,第二个为Death数量,第三个为kill的人口数
    @MessageField(name = "specialArmyDamageSource")
    public Map<Long, Map<Integer, Map<Long, Double>>> specialArmyDamageSource = new HashMap<>();
    @MessageField(name = "retreatedUserSoldiers")
    public Map<Long, Map<Integer, Integer>> retreatedUserSoldiers = new HashMap<Long, Map<Integer, Integer>>();
    @MessageField(name = "joinedTroopDataList")
    public List<BattleTroopData> joinedTroopDataList = new ArrayList<BattleTroopData>();

    @MessageField(name = "users")
    public Map<Long, ViewUserSimple> users = new HashMap<Long, ViewUserSimple>();
    @MessageField(name = "max_w")
    public int maxWarriorInBattle;
    @MessageField(name = "skipFrame")
    public int skipFrame;
    @MessageField(name = "snap")
    public BattleSnapData snapData = new BattleSnapData();
    @MessageField(name = "att")
    public long attacker;

    @MessageField(name = "a_x") //客户端大地图战场方向显示用，第一个进攻者路径最后一个拐点的坐标
    public Integer attackerLastPathX;

    @MessageField(name = "a_y")
    public Integer attackerLastPathY;
    
    @MessageField(name = "a_l_p_sw_nid")
    public Long attackerLastPathSWNodeId;

    @MessageField(name = "def")
    public long defender;

    @MessageField(name = "dis_t")
    public boolean disableTech;

    @MessageField(name = "nos_t")
    public boolean noSideTech;

    @MessageField(name = "al_bt_fa_nid")
    public Integer alliBattleFirstAttackNodeId;

    @MessageField(name = "a_aid")
    public Long attackArmySourceId;

    @MessageField(name = "d_aid")
    public Long defenceArmySourceId;

    @MessageField(name = "a_w")
    public Boolean attackerWin; //战斗引擎在finalData里面返回java 进程战斗是否胜利的标志位

    @MessageField(name = "leftBossHp")
    public double leftBossHpRate; //作为防守方boss剩下的血量比例，是一个0到1之间的数字

    @MessageField(name = "leftAttackBossHp")
    public double leftAttackBossHpRate; //作为进攻方boss剩下的血量比例，是一个0到1之间的数字

    @MessageField(name = "worldDamage")
    public Double worldBossDamager;

    @MessageField(name = "is_wb")
    public Boolean isWorldBoss;

    @MessageField(name = "bt", comments = "战斗类型区分字段，0或者空表示默认类型，1表示跨服抢矿战斗")
    public Integer battleType;

    @MessageField(name = "d_pr", comments = "防守方战力加成")
    public Integer defendProwerRadio;
    
    @MessageField(name = "p_r", comments = "pvp战斗免伤系数，如果没有默认值为0")
    public Integer pvpDamageRate;

    @MessageField(name = "ar_r", comments = "攻击范围缩放比例,不传默认值是1")
    public Double attackRangeRate;

    @MessageField(name = "attackTitanHp", comments = "进攻方的泰坦血量,key是warrior type, value是0-1之间的数字")
    public Map<Integer, Double> attackTitanHp;

    @MessageField(name = "r_s", comments = "随机的战斗种子")
    public Integer randomSeed;

    private static Random random = new Random();

    public static List<Integer> randomSeeds = Lists.newArrayList(6646, 2376, 7783, 5677, 5072);

    public void createRandomSeed() {
        randomSeed = 2000 + random.nextInt(6000); // [2000,8000)
    }

    public void setRandomSeed(int seed) {
        Assertion.isTrue(seed > 0 && seed <= 100000, "Wrong seed");
        this.randomSeed = seed;
    }

    public BattleData copy() {
        BattleData battleData = new BattleData();
        battleData.id = id;
        battleData.marchingTroops = new ArrayList<BattleTroopData>(marchingTroops);
        battleData.enteringTroops = new ArrayList<BattleTroopData>(enteringTroops);
        battleData.retreatUsers = new ArrayList<BattleRetreatUser>(retreatUsers);
        battleData.scores = new HashMap<Long, Map<Integer, List<Double>>>(scores);
        battleData.specialArmyDamageSource = specialArmyDamageSource != null ? new HashMap<>(specialArmyDamageSource) : new HashMap<>();
        battleData.retreatedUserSoldiers = new HashMap<Long, Map<Integer, Integer>>(retreatedUserSoldiers);
        battleData.joinedTroopDataList = new ArrayList<BattleTroopData>(joinedTroopDataList);
        battleData.users = new HashMap<Long, ViewUserSimple>(users);
        battleData.maxWarriorInBattle = maxWarriorInBattle;
        battleData.snapData = snapData.copy();
        battleData.skipFrame = skipFrame;
        battleData.attacker = attacker;
        battleData.defender = defender;
        battleData.attackArmySourceId = attackArmySourceId;
        battleData.defenceArmySourceId = defenceArmySourceId;
        battleData.disableTech = disableTech;
        battleData.noSideTech = noSideTech;
        battleData.attackerWin = attackerWin;
        battleData.attackerLastPathX = attackerLastPathX;
        battleData.attackerLastPathY = attackerLastPathY;
        battleData.leftBossHpRate = leftBossHpRate;
        battleData.leftAttackBossHpRate = leftAttackBossHpRate;
        battleData.worldBossDamager = worldBossDamager;
        battleData.isWorldBoss = isWorldBoss;
        battleData.battleType = battleType;
        battleData.defendProwerRadio = defendProwerRadio;
        battleData.attackTitanHp = attackTitanHp;
        battleData.pvpDamageRate = pvpDamageRate;
        battleData.attackRangeRate = attackRangeRate;
        battleData.randomSeed = randomSeed;
        return battleData;
    }

    public boolean setArmySourceId() {
        for (BattleTroopData troopData : this.marchingTroops) {
            if (troopData.userId == attacker) {
                this.attackArmySourceId = troopData.armySourceId;
            } else if (troopData.userId == defender) {
                this.defenceArmySourceId = troopData.armySourceId;
            }
        }
        if (this.attackArmySourceId != null && this.defenceArmySourceId != null) {
            return true;
        }

        //下面针对的是某些特殊情况打补丁，例如attacker/defender定义了玩家，但是在troop里面没有找到
        //现在看到的都是在秘境中出现的情况,所以采用了-2的判断
        if (this.attackArmySourceId != null && this.attackArmySourceId.longValue() == UserInfo.NPC_USER) {
            for (BattleTroopData troopData : this.marchingTroops) {
                if (troopData.armySourceId != null && troopData.armySourceId.longValue() != UserInfo.NPC_USER) {
                    this.defenceArmySourceId = troopData.armySourceId;
                    break;
                }
            }
        } else if (this.defenceArmySourceId != null && this.defenceArmySourceId.longValue() == UserInfo.NPC_USER) {
            for (BattleTroopData troopData : this.marchingTroops) {
                if (troopData.armySourceId != null && troopData.armySourceId.longValue() != UserInfo.NPC_USER) {
                    this.attackArmySourceId = troopData.armySourceId;
                    break;
                }
            }
        }
        // 2022.08.22新增保护性代码
        if (this.attackArmySourceId == null && this.defenceArmySourceId == null) {
            return false;
        } else if (this.attackArmySourceId == null) {
            for (BattleTroopData troopData : this.marchingTroops) {
                if (troopData.armySourceId != null && troopData.armySourceId.longValue() != UserInfo.NPC_USER
                        && troopData.armySourceId.longValue() != this.defenceArmySourceId) {
                    this.attackArmySourceId = troopData.armySourceId;
                    break;
                }
            }
        } else if (this.defenceArmySourceId == null) {
            for (BattleTroopData troopData : this.marchingTroops) {
                if (troopData.armySourceId != null && troopData.armySourceId.longValue() != UserInfo.NPC_USER
                        && troopData.armySourceId.longValue() != this.attackArmySourceId) {
                    this.defenceArmySourceId = troopData.armySourceId;
                    break;
                }
            }
        }
        return false;
    }

    public boolean isPVP() {
        return this.attacker > 0 && this.defender > 0;
    }

    public BattleData getCopyForBattleEngine() { //Java版本战斗引擎使用的copy
        try {
            BattleData copy = (BattleData) super.clone();
            copy.marchingTroops = getCopyForBattleEngine(this.marchingTroops);

            copy.enteringTroops = getCopyForBattleEngine(this.enteringTroops);

            copy.retreatUsers = getRetreatUserCopyForBattleEngine(this.retreatUsers);

            copy.scores = getScoreMapCopyForBattleEngine(this.scores);

            copy.retreatedUserSoldiers = getRetreatedUserSoldiersCopyForBattleEngine(this.retreatedUserSoldiers);

            copy.joinedTroopDataList = getCopyForBattleEngine(this.joinedTroopDataList);

            copy.users = new TreeMap<>(this.users);

            if (this.attackTitanHp == null) {
                copy.attackTitanHp = null;
            } else {
                copy.attackTitanHp = new TreeMap<>(this.attackTitanHp);
            }
            return copy;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static List<BattleTroopData> getCopyForBattleEngine(List<BattleTroopData> list) {
        List<BattleTroopData> copy = new ArrayList<>();
        for (BattleTroopData d : list) {
            copy.add(d.getCopyForBattleEngine());
        }
        return copy;
    }

    public static Map<Long, Map<Integer, List<Double>>> getScoreMapCopyForBattleEngine(Map<Long, Map<Integer, List<Double>>> scores) {
        Map<Long, Map<Integer, List<Double>>> copy = new TreeMap<>();
        for (Entry<Long, Map<Integer, List<Double>>> entry : scores.entrySet()) {
            copy.put(entry.getKey(), getCopyForBattleEngine1(entry.getValue()));
        }
        return copy;
    }

    private static Map<Integer, List<Double>> getCopyForBattleEngine1(Map<Integer, List<Double>> m) {
        Map<Integer, List<Double>> copy = new TreeMap<>();
        for (Entry<Integer, List<Double>> entry : m.entrySet()) {
            copy.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        return copy;
    }

    public static Map<Long, Map<Integer, Map<Long, Double>>> getCopyForBattleEngine(Map<Long, Map<Integer, Map<Long, Double>>> specialArmyDamageSource) {
        Map<Long, Map<Integer, Map<Long, Double>>> copy = new HashMap<>();
        if (specialArmyDamageSource == null) {
            return copy;
        }
        for (Entry<Long, Map<Integer, Map<Long, Double>>> entry : specialArmyDamageSource.entrySet()) {
            long hurtUserId = entry.getKey();
            Map<Integer, Map<Long, Double>> hurtMap = entry.getValue();
            Map<Integer, Map<Long, Double>> copyHurtMap = new HashMap<>();
            for (Entry<Integer, Map<Long, Double>> wEntry : hurtMap.entrySet()) {
                int gid = wEntry.getKey();
                Map<Long, Double> damage = wEntry.getValue();
                copyHurtMap.put(gid, new HashMap<>(damage));
            }
            copy.put(hurtUserId, copyHurtMap);
        }
        return copy;
    }

    public static Map<Long, Map<Integer, List<Double>>> transformScoreMapCopyForBattleEngine(Map<Long, Map<Integer, double[]>> scores) {
        Map<Long, Map<Integer, List<Double>>> copy = new TreeMap<>();
        for (Entry<Long, Map<Integer, double[]>> entry : scores.entrySet()) {
            copy.put(entry.getKey(), transformForBattleEngine(entry.getValue()));
        }
        return copy;
    }

    private static Map<Integer, List<Double>> transformForBattleEngine(Map<Integer, double[]> m) {
        Map<Integer, List<Double>> copy = new TreeMap<>();
        for (Entry<Integer, double[]> entry : m.entrySet()) {
            double[] scoreArray = entry.getValue();
            List<Double> list = new ArrayList<>();
            if (scoreArray != null) {
                for (double score: scoreArray) {
                    list.add(score);
                }
            }
            copy.put(entry.getKey(), list);
        }
        return copy;
    }


    public static List<BattleRetreatUser> getRetreatUserCopyForBattleEngine(List<BattleRetreatUser> retreatUsers) {
        List<BattleRetreatUser> copy = new ArrayList<>();
        for (BattleRetreatUser d : retreatUsers) {
            copy.add(d.getCopyForBattleEngine());
        }
        return copy;
    }

    public static Map<Long, Map<Integer, Integer>> getRetreatedUserSoldiersCopyForBattleEngine(Map<Long, Map<Integer, Integer>> soldiers) {
        Map<Long, Map<Integer, Integer>> copy = new TreeMap<>();
        for (Entry<Long, Map<Integer, Integer>> entry : soldiers.entrySet()) {
            copy.put(entry.getKey(), new TreeMap<Integer, Integer>(entry.getValue()));
        }
        return copy;
    }

    /*
     * key: userId;
     * 
     * value
     *      
     *      key: titan warrior type
     *      
     *      value: hpleft
     */
    public Map<Long, Map<Integer, Double>> getAttackUserTitanHpLeft() {
        Map<Long, Map<Integer, Double>> result = new TreeMap<>();
        for (BattleTroopData troopData : this.joinedTroopDataList) {
            if (this.attackArmySourceId.equals(troopData.armySourceId)) {
                for (BattleTroopWarriorData warrior : troopData.warriors) {
                    for (int gid : warrior.soldiers.keySet()) {
                        WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
                        if (conf != null && WarriorType.isTitan(conf.getWtype())) {
                            double hpLeft = 1;
                            if (this.attackTitanHp != null) {
                                hpLeft = this.attackTitanHp.get(conf.getWtype().id());
                            }
                            long userId = troopData.userId;
                            if (!result.containsKey(userId)) {
                                result.put(userId, new TreeMap<>());
                            }
                            result.get(userId).put(conf.getWtype().id(), hpLeft);
                        }
                    }
                }
            }
        }
        return result;
    }
}
