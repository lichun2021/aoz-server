package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.SortComparator;
import com.camelgames.doomsdayserver.GameEnums.DrawType;
import com.camelgames.doomsdayserver.configs.DrawProbConf.DrawProbTimesConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class DrawConfManager {

    public static List<Integer> refreshDraw(DrawType drawType, int cityLevel) {
        List<Integer> ret = Lists.newArrayList();
        Assertion.isTrue(drawType != DrawType.Boom, "error draw type");
        DrawGroupConf groupConf = null;

        if (drawType == DrawType.Lucky) {
            SortedSet<Integer> pools = new TreeSet<Integer>(SortComparator.desc(Integer.class));
            for (DrawGroupConf conf : ConfigManager.getInstance().getDrawGroupConfMap().values()) {
                if (conf.getType() == drawType.id()) {
                    pools.add(conf.getPool());
                }
            }
            for (int poolId : pools) {
                DrawGroupConf temp = ConfigManager.getInstance().getDrawGroupConfMap().get(poolId);
                if (temp.getNeedLevel() <= cityLevel) {
                    groupConf = temp;
                    break;
                }
            }
        } else {
            RandomElementFactory<Integer> poolFactory = new RandomElementFactory<Integer>();
            for (DrawGroupConf conf : ConfigManager.getInstance().getDrawGroupConfMap().values()) {
                if (conf.getType() == drawType.id()) {
                    poolFactory.add(conf.getPool(), conf.getProbability());
                }
            }

            int maxLoopNum = 10000;
            do {
                DrawGroupConf temp = ConfigManager.getInstance().getDrawGroupConfMap().get(poolFactory.get());
                if (temp.getNeedLevel() <= cityLevel) {
                    groupConf = temp;
                }
                maxLoopNum--;
            } while (groupConf == null && maxLoopNum >= 0);
        }

        if (groupConf == null) {
            LoggerService.debug("draw group is empty");
            return ret;
        }

        Map<Integer, Integer> groupNumMap = Maps.newHashMap();
        for (Entry<Integer, List<Integer>> ent : groupConf.getGroupRateMap().entrySet()) {
            int groupId = ent.getKey();
            RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
            for (int index = 0; index < ent.getValue().size(); index += 2) {
                int num = ent.getValue().get(index);
                int prob = ent.getValue().get(index + 1);
                if (prob > 0)
                    factory.add(num, prob);
            }
            int groupIdNum = factory.get();
            if (groupIdNum > 0) {
                groupNumMap.put(groupId, groupIdNum);
            }
        }

        int group0Num = 0;
        if (drawType == DrawType.Lucky) {
            group0Num = GlobalConf.instance.getDrawLuckSize();
        } else {
            group0Num = GlobalConf.instance.getDrawDivineSize();
        }
        for (int num : groupNumMap.values()) {
            group0Num -= num;
        }
        if (group0Num > 0) {
            groupNumMap.put(0, group0Num);
        }

        Map<Integer, RandomElementFactory<Integer>> factoryMap = Maps.newHashMap();
        if (drawType == DrawType.Lucky) {
            for (DrawLuckyConf conf : ConfigManager.getInstance().getDrawLuckyConfMap().values()) {
                RandomElementFactory<Integer> factory = factoryMap.get(conf.getGroup());
                if (factory == null) {
                    factory = new RandomElementFactory<Integer>();
                    factoryMap.put(conf.getGroup(), factory);
                }
                factory.add(conf.getId(), conf.getWeight());
            }
        } else {
            for (DrawLuckyConf conf : ConfigManager.getInstance().getDrawDivineConfMap().values()) {
                RandomElementFactory<Integer> factory = factoryMap.get(conf.getGroup());
                if (factory == null) {
                    factory = new RandomElementFactory<Integer>();
                    factoryMap.put(conf.getGroup(), factory);
                }
                factory.add(conf.getId(), conf.getWeight());
            }
        }

        for (Entry<Integer, Integer> ent : groupNumMap.entrySet()) {
            int groupId = ent.getKey();
            int groupNum = ent.getValue();

            List<Integer> temp = Lists.newArrayList();
            RandomElementFactory<Integer> factory = factoryMap.get(groupId);

            int maxLoopNum = 10000;
            while (temp.size() < groupNum && maxLoopNum >= 0) {
                maxLoopNum--;
                int itemId = factory.get();
                if (temp.contains(itemId))
                    continue;
                temp.add(itemId);
            }

            ret.addAll(temp);
        }

        return ret;
    }

    public static int randomLucky(List<Integer> lucky, List<Integer> luckyTake) {
        List<Integer> left = Lists.newArrayList(lucky);
        left.removeAll(luckyTake);

        Set<Integer> leftGroup = Sets.newHashSet();
        for (int luckId : left) {
            DrawLuckyConf conf = ConfigManager.getInstance().getDrawLuckyConfMap().get(luckId);
            leftGroup.add(conf.getGroup());
        }

        int times = luckyTake.size() + 1;
        DrawProbTimesConf timesConf = ConfigManager.getInstance().getDrawProbConfMap().get(DrawType.Lucky.id()).find(times);
        RandomElementFactory<Integer> groupFactory = new RandomElementFactory<Integer>();
        for (Entry<Integer, Integer> ent : timesConf.getGroupRateMap().entrySet()) {
            if (ent.getValue() > 0 && leftGroup.contains(ent.getKey())) {
                groupFactory.add(ent.getKey(), ent.getValue());
            }
        }

        RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
        if (!groupFactory.isEmpty()) {
            int groupId = groupFactory.get();
            for (int luckId : left) {
                DrawLuckyConf luckyConf = ConfigManager.getInstance().getDrawLuckyConfMap().get(luckId);
                if (luckyConf.getGroup() == groupId) {
                    factory.add(luckId, luckyConf.getWeight());
                }
            }
        }

        if (factory.isEmpty()) {
            for (int luckId : left) {
                factory.add(luckId, 100);
            }
        }

        return factory.get();
    }

    // 当占卜抽奖开始第3次抽奖时，如果此时奖池内还剩下3个倍率道具卡，则必中倍率卡；
    // 当第5次抽取时还剩2个倍率卡，则必中倍率卡；
    // 当第8次抽取时还剩1个倍率卡，则必中倍率卡。
    public static int randomDivine(List<Integer> divine, List<Integer> divineTake) {
        List<Integer> left = Lists.newArrayList(divine);
        left.removeAll(divineTake);

        Set<Integer> leftGroup = Sets.newHashSet();
        for (int divineId : left) {
            DrawLuckyConf conf = ConfigManager.getInstance().getDrawDivineConfMap().get(divineId);
            leftGroup.add(conf.getGroup());
        }

        Map<Integer, Integer> hitCritRateMap = Maps.newHashMap();
        hitCritRateMap.put(3, 3);
        hitCritRateMap.put(5, 2);
        hitCritRateMap.put(8, 1);

        int divineTimes = divineTake.size() + 1;

        int critRateNum = 0;
        for (int itemId : left) {
            DrawLuckyConf conf = ConfigManager.getInstance().getDrawDivineConfMap().get(itemId);
            if (GlobalType.isCritRate(conf.getGid())) {
                critRateNum += 1;
            }
        }

        RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
        if (hitCritRateMap.containsKey(divineTimes) && critRateNum >= hitCritRateMap.get(divineTimes)) {
            for (int divineId : left) {
                DrawLuckyConf conf = ConfigManager.getInstance().getDrawDivineConfMap().get(divineId);
                if (GlobalType.isCritRate(conf.getGid())) {
                    factory.add(conf.getId(), conf.getWeight());
                }
            }
        } else {
            DrawProbTimesConf timesConf = ConfigManager.getInstance().getDrawProbConfMap().get(DrawType.FreeDivine.id()).find(divineTimes);
            RandomElementFactory<Integer> groupFactory = new RandomElementFactory<Integer>();
            for (Entry<Integer, Integer> ent : timesConf.getGroupRateMap().entrySet()) {
                if (ent.getValue() > 0 && leftGroup.contains(ent.getKey()))
                    groupFactory.add(ent.getKey(), ent.getValue());
            }
            if (!groupFactory.isEmpty()) {
                int groupId = groupFactory.get();
                for (int divineId : left) {
                    DrawLuckyConf conf = ConfigManager.getInstance().getDrawDivineConfMap().get(divineId);
                    if (conf.getGroup() == groupId) {
                        factory.add(divineId, conf.getWeight());
                    }
                }
            }
        }

        if (factory.isEmpty()) {
            for (int divineId : left) {
                DrawLuckyConf conf = ConfigManager.getInstance().getDrawDivineConfMap().get(divineId);
                factory.add(divineId, conf.getWeight());
            }
        }
        return factory.get();
    }

}
