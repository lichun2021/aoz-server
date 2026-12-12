package com.camelgames.doomsdayserver.service.activity.common;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;

import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.google.common.collect.Lists;

public class OpenPowerImproveRanking {
    private ConcurrentSkipListMap<Long, RankUnit> unitMap = new ConcurrentSkipListMap<Long, RankUnit>();
    private ConcurrentSkipListSet<RankUnit> ranking = new ConcurrentSkipListSet<RankUnit>(new Comparator<RankUnit>() {
        @Override
        public int compare(RankUnit l1, RankUnit l2) {
            if (l1.getScore() == l2.getScore()) {
                if (l1.getScore2() == l2.getScore2()) {
                    if (l1.getId() == l2.getId())
                        return 0;
                    return l1.getId() > l2.getId() ? -1 : 1;
                }
                return l1.getScore2() > l2.getScore2() ? 1 : -1;
            }
            return l1.getScore() > l2.getScore() ? -1 : 1;
        }
    });
    
    public synchronized void recordRanking(long id, long score, long value2) {
        RankUnit unit = unitMap.get(id);
        if (unit != null) {
            ranking.remove(unit);
            unitMap.remove(id);
        }
        RankUnit ru = new RankUnit().setId(id).setScore(score).setScore2(value2);
        unitMap.put(id, ru);
        ranking.add(ru);
    }
    
    public List<RankUnit> topN(int n) {
        List<RankUnit> list = Lists.newArrayList();
        for (RankUnit ru : ranking) {
            if (ru.getScore() == 0)
                continue;
            if (list.size() >= n)
                break;
            list.add(findById(ru.getId()));
        }
        return list;
    }
    
    public synchronized RankUnit findById(long id) {
        RankUnit temp = unitMap.get(id);
        if (temp == null) {
            temp = new RankUnit().setId(id).setScore(0).setScore2(id);
            unitMap.put(id, temp);
            ranking.add(temp);
        }
        long score = temp.getScore();
        int index = ranking.headSet(temp).size();
        return new RankUnit().setId(id).setScore(score).setIndex(index).setScore2(temp.getScore2());
    }
    
    public synchronized boolean isUserInRanking(long userId) {
        return unitMap.containsKey(userId);
    }

    public synchronized void removeUser(long userId) {
        RankUnit unit = unitMap.get(userId);
        if (unit != null) {
            ranking.remove(unit);
            unitMap.remove(userId);
        }
    }
}
