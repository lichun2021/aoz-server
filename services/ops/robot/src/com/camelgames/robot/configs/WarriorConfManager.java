package com.camelgames.robot.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class WarriorConfManager {
    private static WarriorConfManager instance;
    public final static int footman1Type = 201;
    public final static int archer1Type = 202;
    public final static int spyModelType = 300;
    public final static int transportModelType = 301;
    public final static int farmModelType = 310;
    public final static int crownMarchType = 320;
    public final static int visitNpcType = 12;
    public final static int angle = 701;
    public final static int[] formationConf = new int[] {10000, 30000, 50000};
    public final static Map<Integer, Integer> formationCol = new LinkedHashMap<Integer, Integer>();
    public List<Integer> warriorOrder = null;

    static {
        formationCol.put(31, 4);
        formationCol.put(32, 3);
        formationCol.put(21, 4);
        formationCol.put(22, 3);
        formationCol.put(1, 4);
        formationCol.put(2, 3);
        formationCol.put(11, 4);
        formationCol.put(12, 3);
    }

    public static WarriorConfManager getInstance() {
        if (instance == null) {
            instance = new WarriorConfManager();
        }
        return instance;
    }

    private WarriorConfManager() {

    }

    public WarriorConf getWarriorConf(int gid) {
        return getWarriorConfMap().get(gid);
    }

    public Map<Integer, WarriorConf> getWarriorConfMap() {
        return ConfigManager.getInstance().getWarriorConfMap();
    }

    /*
     * 小兵排序
     */
    public synchronized List<Integer> getWarriorOrder() {
        if (warriorOrder == null) {
            synchronized(this) {
                if (warriorOrder == null) {
                    this.warriorOrder = Lists.newArrayList();
                    Map<Integer, WarriorConf> warriorMap = getWarriorConfMap();
                    List<WarriorConf> confList = new ArrayList<WarriorConf>(warriorMap.values());
                    Collections.sort(confList, new Comparator<WarriorConf>() {
                        @Override
                        public int compare(WarriorConf o1, WarriorConf o2) {
                            if (o1.getLevel() > o2.getLevel()) {
                                return -1;
                            } else if (o1.getLevel() < o2.getLevel()) {
                                return 1;
                            }
                            if (o1.getAttackRange() < o2.getAttackRange()) {
                                return -1;
                            } else if (o1.getAttackRange() > o2.getAttackRange()) {
                                return 1;
                            }
                            if (o1.getWtype().id() > o2.getWtype().id()) {
                                return -1;
                            } else if (o1.getWtype().id() < o2.getWtype().id()) {
                                return 1;
                            }
                            return o1.getGid() - o2.getGid();
                        }
                    });
                    for (WarriorConf conf : confList) {
                        if (conf.isCanProduce()) {
                            warriorOrder.add(conf.getGid());
                        }
                    }
                }
            }
        }
        return this.warriorOrder;
    }

    // 计算当前 soldierMap 可携带的最大资源数
    public int getLoad(Map<Integer, Integer> soldiers) {
        int result = 0;
        for (Entry<Integer, Integer> ent : soldiers.entrySet()) {
            WarriorConf soldierConf = getWarriorConf(ent.getKey());
            result += soldierConf.getLoad() * ent.getValue();
        }
        return result;
    }

    public int getWarriorPower(Map<Integer, Integer> soldiers) {
        return (int) getDoubleWarriorPower(soldiers);
    }

    public int getWarriorPower(Map<Integer, Integer> soldiers, long userId, Long fighterId) {
        return (int) getDoubleWarriorPower(soldiers, userId, fighterId);
    }

    public double getDoubleWarriorPower(Map<Integer, Integer> soldiers) {
        return getDoubleWarriorPower(soldiers, 0L, null);
    }

    public double getDoubleWarriorPower(Map<Integer, Integer> soldiers, long userId, Long fighterId) {
        double power = 0;
        for (Entry<Integer, Integer> ent : soldiers.entrySet()) {
            WarriorConf soldierConf = getWarriorConf(ent.getKey());
            if (soldierConf != null) {
                if (userId > 0L && GlobalType.isTitan(ent.getKey())) {
                    int titanPower = TitanService.instance.getTitanPower(userId, ent.getKey());
                    if (titanPower < 0) {
                        power += soldierConf.getPower() * ent.getValue();
                    } else {
                        power += titanPower;
                    }
                    continue;
                }
                if (userId > 0L && GlobalType.isFighter(ent.getKey()) && fighterId != null) {
                    Fighter fighter = FighterService.instance.getUserFighterById(userId, fighterId);
                    int fighterPower = FighterService.instance.getFighterPower(fighter);
                    power += fighterPower;
                    continue;
                }
                power += soldierConf.getPower() * ent.getValue();
            } else {
                LoggerService.error("GetWarriorPower, can not find soldier conf!soldier={}", ent.getKey());
            }
        }
        return power;
    }

    public int getWarriorPowerWithoutTitanAndFighter(Map<Integer, Integer> soldiers) {
        double power = 0;
        for (Entry<Integer, Integer> ent : soldiers.entrySet()) {
            if (GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())) {
                continue;
            }
            WarriorConf soldierConf = getWarriorConf(ent.getKey());
            if (soldierConf != null) {
                power += soldierConf.getPower() * ent.getValue();
            } else {
                LoggerService.error("GetWarriorPower, can not find soldier conf!soldier={}", ent.getKey());
            }
        }
        return (int) power;
    }

    public int getWarriorPopulation(int gid) {
        WarriorConf soldierConf = getWarriorConf(gid);
        return soldierConf != null ? soldierConf.getPopulation() : 0;
    }

    public Map<Integer, Integer> converPopToCountMap(Map<Integer, Integer> m) {
        Map<Integer, Integer> r = new HashMap<Integer, Integer>();
        for (Entry<Integer, Integer> entry : m.entrySet()) {
            int gid = entry.getKey();
            int pop = entry.getValue();
            int soldierPop = getWarriorPopulation(gid);
            if (soldierPop == 0) {
                throw new RuntimeException("can not find " + gid + " config!!");
            }
            r.put(gid, pop / soldierPop);
        }
        return r;
    }

    public int getWarriorPowerByDouble(Map<Integer, Double> soldiers) {
        float power = 0;
        for (Entry<Integer, Double> ent : soldiers.entrySet()) {
            if (GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey()))
                continue;
            WarriorConf soldierConf = getWarriorConf(ent.getKey());
            power += soldierConf.getPower() * ent.getValue();
        }
        return (int) power;

    }

    public int getWarriorPowerDouble(Map<Integer, Double> soldiers) {
        float power = 0;
        for (Entry<Integer, Double> ent : soldiers.entrySet()) {
            if (GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey()))
                continue;
            WarriorConf soldierConf = getWarriorConf(ent.getKey());
            power += soldierConf.getPower() * ent.getValue();
        }
        return (int) power;
    }

    public int getWarriorCount(Map<Integer, Integer> soldiers) {
        int count = 0;
        for (Entry<Integer, Integer> ent : soldiers.entrySet()) {
            count += ent.getValue();
        }
        return count;
    }

    public int getWarriorPopulation(Map<Integer, Integer> soldiers) {
        int pop = 0;
        for (Entry<Integer, Integer> ent : soldiers.entrySet()) {
            if (!GlobalType.isTitan(ent.getKey()) && !GlobalType.isFighter(ent.getKey())) {
                pop += this.getWarriorPopulation(ent.getKey()) * ent.getValue();
            }
        }
        return pop;
    }

    public int getWarriorPopulationIncludeTitan(Map<Integer, Integer> soldiers) {
        int pop = 0;
        for (Entry<Integer, Integer> ent : soldiers.entrySet()) {
            pop += this.getWarriorPopulation(ent.getKey()) * ent.getValue();
        }
        return pop;
    }

    public int getMilitaryCost(Map<Integer, Integer> soldiers) {
        int result = 0;
        for (Entry<Integer, Integer> ent : soldiers.entrySet()) {
            WarriorConf soldierConf = getWarriorConf(ent.getKey());
            result += soldierConf.getUpkeep() * ent.getValue();
        }
        return result;
    }

    public List<Reward> calcWarriorCost(List<BuildingProduction> prodList, float offs) {
        return calcWarriorCost(prodList, offs, null);
    }

    /**
     * 医院治疗不消耗 守护之力
     */
    public List<Reward> calcHospitalCost(List<BuildingProduction> prodList, float offs) {
        return calcWarriorCost(prodList, offs, Lists.newArrayList(GlobalType.guardianXp.id()));
    }

    private List<Reward> calcWarriorCost(List<BuildingProduction> prodList, float offs, List<Integer> excludeRes) {
        Map<Integer, Integer> costMap = new HashMap<Integer, Integer>();
        for (BuildingProduction bp : prodList) {
            WarriorConf soldierConf = WarriorConfManager.getInstance().getWarriorConf(bp.getProductionType());
            for (Reward r : soldierConf.getCost()) {
                if (excludeRes != null && excludeRes.contains(r.getId())) {
                    continue;
                }
                GameUtility.add(costMap, r.getId(), r.getCount() * bp.getProductionCount());
            }
        }
        List<Reward> result = new ArrayList<Reward>();
        for (Entry<Integer, Integer> entry : costMap.entrySet()) {
            result.add(new Reward(entry.getKey(), Math.round(entry.getValue() * (1 - offs))));
        }
        return result;
    }

    public int calcFinishTime(List<BuildingProduction> prodList) {
        long useTime = 0l;
        List<Integer> curePercentList = GlobalConf.instance.getCureTimePercentList();
        for (BuildingProduction bp : prodList) {
            WarriorConf soldierConf = WarriorConfManager.getInstance().getWarriorConf(bp.getProductionType());
            long t = soldierConf.getRecruitTime();
            long c = bp.getProductionCount();
            int per = soldierConf.getLevel() >= curePercentList.size() - 1 ? curePercentList.get(curePercentList.size() - 1) : curePercentList.get(soldierConf.getLevel());
            useTime += (long) ((float) (t * c * per) / ConstantConfig.base_percent_value);
        }
        return (int) Math.min(ConstantConfig.resourceLimit - Time.nowInt(), useTime);
    }

    public int calcRecuteFinishTime(List<BuildingProduction> prodList) {
        int useTime = 0;
        for (BuildingProduction bp : prodList) {
            WarriorConf soldierConf = WarriorConfManager.getInstance().getWarriorConf(bp.getProductionType());
            useTime += soldierConf.getRecruitTime() * bp.getProductionCount();
        }
        return useTime;
    }

    /**
     * 部队单位数量, 不计算泰坦和丧尸部队的单位数量...注意不是"人头数", 是"单位数量"
     *
     * @param soldiers
     * @return
     */
    public int getSoldierCount(Map<Integer, Integer> soldiers) {
        return getSoldierCount(soldiers, true);
    }

    /**
     * @param soldiers
     * @param excZombies 不计算丧尸部队, 如: 集结部队
     * @return
     */
    public int getSoldierCount(Map<Integer, Integer> soldiers, boolean excZombies) {
        int ret = 0;
        for (Entry<Integer, Integer> ent : soldiers.entrySet()) {
            if (excZombies && GlobalType.isZombieSolider(ent.getKey())) {
                continue;
            }
            if (GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey()))
                continue;
            ret += this.getWarriorPopulation(ent.getKey()) * ent.getValue();
        }
        return ret;
    }

    /**
     * 规则:从高级兵到低级兵排序,优先计算泰坦，战机
     */
    public Map<Integer, Integer> getTopNSolider(Map<Integer, Integer> reforcementSoliderMap, int leftPop) {
        Map<Integer, Integer> map = Maps.newHashMap();
        List<Integer> warriorOrderList = getWarriorOrder();
        for (int warriorGid : reforcementSoliderMap.keySet()) {
            if (GlobalType.isTitan(warriorGid)) {
                int count = reforcementSoliderMap.get(warriorGid);
                int pop = this.getWarriorPopulation(warriorGid);
                if (leftPop == 0) {
                    break;
                }
                if (pop * count <= leftPop) {
                    map.put(warriorGid, count);
                    leftPop -= count * pop;
                } else {
                    int leftCount = leftPop / pop;
                    map.put(warriorGid, leftCount);
                    leftPop -= leftCount * pop;
                }
            }
            if (GlobalType.isFighter(warriorGid)) {
                int count = reforcementSoliderMap.get(warriorGid);
                int pop = this.getWarriorPopulation(warriorGid);
                if (leftPop == 0) {
                    break;
                }
                if (pop * count <= leftPop) {
                    map.put(warriorGid, count);
                    leftPop -= count * pop;
                } else {
                    int leftCount = leftPop / pop;
                    map.put(warriorGid, leftCount);
                    leftPop -= leftCount * pop;
                }
            }
        }
        for (int warriorGid : warriorOrderList) {
            if (reforcementSoliderMap.containsKey(warriorGid)) {
                int count = reforcementSoliderMap.get(warriorGid);
                int pop = this.getWarriorPopulation(warriorGid);
                if (leftPop == 0)
                    break;

                if (pop * count <= leftPop) {
                    map.put(warriorGid, count);
                    leftPop -= count * pop;
                } else {
                    int leftCount = leftPop / pop;
                    map.put(warriorGid, leftCount);
                    leftPop -= leftCount * pop;
                }
            }
        }
        return map;
    }

    /**
     * 规则:从高级兵到低级兵排序
     */
    public Map<Integer, Integer> getTopNSolider(Map<Integer, Integer> reforcementSoliderMap, int leftPop, int totalLimit, double titanSoldierPencentBase, double fighterSoldierPercentBase) {
        Map<Integer, Integer> map = Maps.newHashMap();
        List<Integer> warriorOrderList = getWarriorOrder();
        double soldierPencent = (double) leftPop / totalLimit;
        boolean isRemoveTitan = false;
        boolean isRemoveFighter = false;
        if (soldierPencent < titanSoldierPencentBase) {
            isRemoveTitan = true;
        }
        if (soldierPencent < fighterSoldierPercentBase) {
            isRemoveFighter = true;
        }

        for (int warriorGid : reforcementSoliderMap.keySet()) {
            if (GlobalType.isTitan(warriorGid)) {
                if (isRemoveTitan) {
                    LoggerService.debug("Join Rally not suit for titan, gid:{}", warriorGid);
                    continue;
                } else {
                    int count = reforcementSoliderMap.get(warriorGid);
                    int pop = this.getWarriorPopulation(warriorGid);
                    if (leftPop == 0) {
                        break;
                    }
                    if (pop * count <= leftPop) {
                        map.put(warriorGid, count);
                        leftPop -= count * pop;
                    } else {
                        int leftCount = leftPop / pop;
                        map.put(warriorGid, leftCount);
                        leftPop -= leftCount * pop;
                    }
                }
            }
            if (GlobalType.isFighter(warriorGid)) {
                if (isRemoveFighter) {
                    LoggerService.debug("Join Rally not suit for fighter, gid:{}", warriorGid);
                } else {
                    int count = reforcementSoliderMap.get(warriorGid);
                    int pop = this.getWarriorPopulation(warriorGid);
                    if (leftPop == 0) {
                        break;
                    }
                    if (pop * count <= leftPop) {
                        map.put(warriorGid, count);
                        leftPop -= count * pop;
                    } else {
                        int leftCount = leftPop / pop;
                        map.put(warriorGid, leftCount);
                        leftPop -= leftCount * pop;
                    }
                }
            }
        }

        for (int warriorGid : warriorOrderList) {
            if (reforcementSoliderMap.containsKey(warriorGid)) {
                int count = reforcementSoliderMap.get(warriorGid);
                int pop = this.getWarriorPopulation(warriorGid);
                if (leftPop == 0) {
                    break;
                }

                if (pop * count <= leftPop) {
                    map.put(warriorGid, count);
                    leftPop -= count * pop;
                } else {
                    int leftCount = leftPop / pop;
                    map.put(warriorGid, leftCount);
                    leftPop -= leftCount * pop;
                }
            }
        }

        return map;
    }

    public Map<Integer, Integer> reduceMap(Map<Integer, Integer> parentMap, Map<Integer, Integer> childMap) {
        Map<Integer, Integer> map = Maps.newHashMap();
        for (Entry<Integer, Integer> ent : parentMap.entrySet()) {
            int value = ent.getValue();
            if (childMap.containsKey(ent.getKey())) {
                value = ent.getValue() - childMap.get(ent.getKey());
            }
            if (value > 0) {
                map.put(ent.getKey(), value);
            }
        }
        return map;
    }

    // 战斗引擎使用的,将monster的个数变为血量
    public Map<Integer, Double> convertSoldiersIntToSoldiersDouble(Map<Integer, Integer> soldierMap) {
        Map<Integer, Double> formationMap = new HashMap<Integer, Double>();
        for (Integer key : soldierMap.keySet()) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(key);
            Double hp = 0d;
            if (conf == null) {
                continue;
            } else if (conf.isMonster()) {
                hp = soldierMap.get(key) * 1.0 / conf.getHp();
            } else {
                hp = new Double(soldierMap.get(key));
            }
            formationMap.put(key, hp);
        }
        return formationMap;
    }

    /**
     * 计算治疗士兵需要的生化研究所培养液数量
     *
     * @param woundMap
     * @return
     */
    public int calcFluidCost(Map<Integer, Integer> woundMap) {
        int fluid = 0;
        if (woundMap == null || woundMap.size() == 0)
            return 0;
        for (Entry<Integer, Integer> entry : woundMap.entrySet()) {
            WarriorConf soldierConf = WarriorConfManager.getInstance().getWarriorConf(entry.getKey());
            int f = soldierConf.getFluidCost() * entry.getValue();
            fluid += f;
        }
        return fluid;
    }

}