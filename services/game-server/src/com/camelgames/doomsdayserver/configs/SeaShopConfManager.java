package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class SeaShopConfManager {
    
    private static Integer shopExchangeSize = 3; // 黑市商店兑换条数
    
    public static Set<Integer> randomBuyList() {
        Set<Integer> ret = Sets.newHashSet();

        for (Entry<Integer, List<Integer>> ent : ConfigManager.getInstance().getSeaGroupConf().getGroupRateMap().entrySet()) {
            int group = ent.getKey();
            int groupNum = getGroupNum(ent.getValue());

            Set<Integer> groupSet = getRandomList(groupNum, group);
            ret.addAll(groupSet);

        }
        int groupNum0 = GlobalConf.instance.getSeaShopMaxBuyItems() - ret.size();
        if (groupNum0 > 0) {
            Set<Integer> temp = getRandomList(groupNum0, 0);
            ret.addAll(temp);
        }

        if (ret.size() > GlobalConf.instance.getSeaShopMaxBuyItems()) {
            List<Integer> list = Lists.newArrayList(ret).subList(0, GlobalConf.instance.getSeaShopMaxBuyItems());
            return Sets.newHashSet(list);
        }

        return ret;
    }
    
    /**
     * 兑换商店
     * @return
     */
    public static Set<Integer> randomBuyList2() {
        Set<Integer> ret = Sets.newHashSet();

        for (Entry<Integer, List<Integer>> ent : ConfigManager.getInstance().getSeaGroupConf2().getGroupRateMap().entrySet()) {
            int group = ent.getKey();
            int groupNum = getGroupNum(ent.getValue());

            Set<Integer> groupSet = getRandomList2(groupNum, group);
            ret.addAll(groupSet);

        }
        int groupNum0 = GlobalConf.instance.getSeaShopMaxBuyItems() - ret.size();
        if (groupNum0 > 0) {
            Set<Integer> temp = getRandomList2(groupNum0, 0);
            ret.addAll(temp);
        }

        if (ret.size() > GlobalConf.instance.getSeaShopMaxBuyItems()) {
            List<Integer> list = Lists.newArrayList(ret).subList(0, GlobalConf.instance.getSeaShopMaxBuyItems());
            return Sets.newHashSet(list);
        }

        return ret;
    }
    
    private static Set<Integer> getRandomList2(int groupNum, int group) {
        Set<Integer> ret = Sets.newHashSet();

        RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
        for (SeaBuyConf2 conf : ConfigManager.getInstance().getSeaBuyConfMap2().values()) {
            if (conf.getGroup() == group) {
                factory.add(conf.getId(), conf.getWeight());
            }
        }

        for (int i = 0; i <= 40; i++) {
            if (ret.size() >= groupNum)
                break;
            int tempId = factory.get();
            if (!ret.contains(tempId))
                ret.add(tempId);
        }
        return ret;
    }

    private static Set<Integer> getRandomList(int groupNum, int group) {
        Set<Integer> ret = Sets.newHashSet();

        RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
        for (SeaBuyConf conf : ConfigManager.getInstance().getSeaBuyConfMap().values()) {
            if (conf.getGroup() == group) {
                factory.add(conf.getId(), conf.getWeight());
            }
        }

        for (int i = 0; i <= 40; i++) {
            if (ret.size() >= groupNum)
                break;
            int tempId = factory.get();
            if (!ret.contains(tempId))
                ret.add(tempId);
        }
        return ret;
    }

    private static int getGroupNum(List<Integer> list) {
        RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
        for (int index = 0; index < list.size(); index += 2) {
            factory.add(list.get(index), list.get(index + 1));
        }
        return factory.get();
    }

    public static Set<Integer> randomSellList() {
        Set<Integer> ret = Sets.newHashSet();

        Map<Integer, RandomElementFactory<Integer>> tempMap = Maps.newHashMap();

        for (SeaSellConf conf : ConfigManager.getInstance().getSeaSellConfMap().values()) {
            RandomElementFactory<Integer> factory = tempMap.get(conf.getPos());
            if (factory == null) {
                factory = new RandomElementFactory<Integer>();
                tempMap.put(conf.getPos(), factory);
            }
            factory.add(conf.getId(), 100);
        }

        for (RandomElementFactory<Integer> factory : tempMap.values()) {
            ret.add(factory.get());
        }

        return ret;
    }

    public static Set<Integer> randomExchangeList() {
        Set<Integer> ret = Sets.newHashSet();
        Map<Integer, RandomElementFactory<Integer>> tempMap = Maps.newHashMap();
        RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
        for (SeaExchangeConf conf: ConfigManager.getInstance().getSeaExchangeConfMap().values()) {
            factory.add(conf.getId(), conf.getWeight());
        }
        int size = ret.size();
        while (size < shopExchangeSize) {
            ret.add(factory.get());
            size = ret.size();
        }
        return ret;
    }
    
    public static int getExchangeListSize() {
        return shopExchangeSize;
    }
}
