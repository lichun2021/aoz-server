package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

public class TrailBuffConf extends MessageBase {
    int id;
    List<Map<Integer, Integer>> buffProb = new ArrayList<>();

    public void init(Row row) {
        id = row.getInt("id");
        for (int i = 1; i <=3;i++) {
            Map<Integer, Integer> prob = GameUtility.convertStringToIntMap(row.getString("buff" + i));
            buffProb.add(prob);
        }
    }

    public int getId() {
        return id;
    }

    public List<Map<Integer, Integer>> getBuffProb() {
        return buffProb;
    }

    public int getRandomBuff(int index) {
        return getRandomBuff(index, null, 0);
    }

    /**
     * 
     * @param index 前中后排
     * @param groupIdFilter 过滤掉已有的ID
     * @param rank 指定BUFF品质(1~5)
     * @return
     */
    public int getRandomBuff(int index, List<Integer> groupIdFilter, int rank) {
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        final Map<Integer, Integer> prob = Maps.newHashMap(buffProb.get(index));
        if (rank > 0) {
            // prob = prob.entrySet().stream().filter((ent) -> { return ConfigManager.getInstance().getTrailBuffGroupConfMap().get(ent.getKey()).rank == rank; }).;
            prob.keySet().stream()
                    .filter(id -> ConfigManager.getInstance().getTrailBuffGroupConfMap().get(id).rank != rank)
                    .collect(Collectors.toSet())
                    .forEach(prob::remove);
            if (prob.isEmpty()) {
                ConfigManager.getInstance().getTrailBuffConfMap().values().stream()
                        .flatMap(o -> o.buffProb.stream().flatMap(o2 -> o2.keySet().stream()))
                        .filter(id -> ConfigManager.getInstance().getTrailBuffGroupConfMap().get(id).rank == rank)
                        .collect(Collectors.toSet())
                        .forEach(id -> prob.put(id, 100));
                // if (prob.isEmpty()) {
                //     ConfigManager.getInstance().getTrailBuffGroupConfMap().values().stream()
                //             .filter(buff -> buff.rank == rank)
                //             .map(buff -> buff.id)
                //             .collect(Collectors.toSet())
                //             .forEach(id -> prob.put(id, 100));
                // }
                if (prob.isEmpty()) {
                    prob.putAll(buffProb.get(index));
                }
            }
        }
        for (Entry<Integer, Integer> entry : prob.entrySet()) {
            if (groupIdFilter != null && groupIdFilter.contains(entry.getKey())) {
                continue;
            }
            fac.add(entry.getKey(), entry.getValue());
        }
        return fac.get();
    }
}
