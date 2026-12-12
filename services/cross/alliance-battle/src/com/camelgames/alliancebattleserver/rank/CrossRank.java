package com.camelgames.alliancebattleserver.rank;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class CrossRank {

    private Map<Long, Long> powerMap = Maps.newHashMap();
    private Map<Long, Integer> scoreMap = Maps.newHashMap();
    private List<Long> rankList = Lists.newArrayList();

    public synchronized void load(final Map<Long, Long> newPowerMap, final Map<Long, Integer> newScoreMap) {
        List<Long> newRankList = Lists.newArrayList(newScoreMap.keySet());
        Collections.sort(newRankList, new Comparator<Long>() {
            @Override
            public int compare(Long o1, Long o2) {
                int s1 = newScoreMap.containsKey(o1) ? newScoreMap.get(o1) : 0;
                int s2 = newScoreMap.containsKey(o2) ? newScoreMap.get(o2) : 0;
                if (s1 == s2) {
                    long p1 = newPowerMap.containsKey(o1) ? newPowerMap.get(o1) : 0L;
                    long p2 = newPowerMap.containsKey(o2) ? newPowerMap.get(o2) : 0L;
                    if (p1 == p2) {
                        return o1 > o2 ? 1 : 1;
                    }
                    return p1 > p2 ? -1 : 1;
                }
                return s1 > s2 ? -1 : 1;
            }
        });
        this.powerMap = newPowerMap;
        this.scoreMap = newScoreMap;
        this.rankList = newRankList;
    }

    public synchronized void update(long allianceId, int score, int power) {
        int newScore = this.scoreMap.containsKey(allianceId) ? this.scoreMap.get(allianceId) + score : score;
        this.scoreMap.put(allianceId, newScore);

        long newPower = this.powerMap.containsKey(allianceId) ? this.powerMap.get(allianceId) + power : power;
        this.powerMap.put(allianceId, newPower);

        if (!this.rankList.contains(allianceId))
            this.rankList.add(allianceId);

        Collections.sort(this.rankList, new Comparator<Long>() {
            @Override
            public int compare(Long o1, Long o2) {
                int s1 = scoreMap.containsKey(o1) ? scoreMap.get(o1) : 0;
                int s2 = scoreMap.containsKey(o2) ? scoreMap.get(o2) : 0;
                if (s1 == s2) {
                    long p1 = powerMap.containsKey(o1) ? powerMap.get(o1) : 0L;
                    long p2 = powerMap.containsKey(o2) ? powerMap.get(o2) : 0L;
                    if (p1 == p2) {
                        return o1 > o2 ? 1 : 1;
                    }
                    return p1 > p2 ? -1 : 1;
                }
                return s1 > s2 ? -1 : 1;
            }
        });
    }

    public synchronized void remove(long allianceId) {
        this.rankList.remove(allianceId);
        this.scoreMap.remove(allianceId);
        this.powerMap.remove(allianceId);
    }

    public int getScore(long allianceId) {
        return this.scoreMap.containsKey(allianceId) ? this.scoreMap.get(allianceId) : 0;
    }

    public int getRank(long allianceId) {
        return this.rankList.contains(allianceId) ? this.rankList.indexOf(allianceId) : this.rankList.size();
    }

    public List<Long> getAllRanksBySort(long allianceId) {
        List<Long> ret = Lists.newArrayList();

        List<Long> all = Lists.newArrayList(this.rankList);
        int allianceRank = all.indexOf(allianceId);

        int min = Math.max(0, allianceRank - GlobalConf.instance.getAlliBattleMatchRankUp());
        int max = allianceRank + GlobalConf.instance.getAlliBattleMatchRankDown();

        for (int index = 0; index < all.size(); index++) {
            long tempId = all.get(index);
            if (index >= min && index <= max && tempId != allianceId) {
                ret.add(tempId);
            }
        }

        Collections.shuffle(ret);
        return ret;
    }

    public List<Long> topN(int n) {
        return this.rankList.size() >= n ? this.rankList.subList(0, n) : this.rankList;
    }

}
