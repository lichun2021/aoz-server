package com.camelgames.doomsdayserver.service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;

import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.google.common.collect.Lists;

public class WorldBossRankBoardLogger {
    private ConcurrentSkipListMap<Long, RankUnit> unitMap = new ConcurrentSkipListMap<Long, RankUnit>();

    private ConcurrentSkipListSet<RankUnit> sortSet = new ConcurrentSkipListSet<RankUnit>(new Comparator<RankUnit>() {
        @Override
        public int compare(RankUnit o1, RankUnit o2) {
            if (o1.getScore() == o2.getScore()) {
                if (o1.getId() == o2.getId())
                    return 0;
                return o1.getId() > o2.getId() ? 1 : -1;
            }
            return o1.getScore() > o2.getScore() ? -1 : 1;
        }
    });

    public synchronized void initAdd(long userId, int score) {
        RankUnit newRankUnit = new RankUnit();
        newRankUnit.setId(userId);
        newRankUnit.setScore(score);
        this.sortSet.add(newRankUnit);
        this.unitMap.put(userId, newRankUnit);
    }

    public synchronized RankUnit addScore(long userId, int score) {
        int newScore = score;
        RankUnit rankUnit = this.unitMap.get(userId);
        if (rankUnit != null) {
            newScore += rankUnit.getScore();
            this.sortSet.remove(rankUnit);
            this.unitMap.remove(userId);
        }

        RankUnit newRankUnit = new RankUnit();
        newRankUnit.setId(userId);
        newRankUnit.setScore(newScore);
        this.sortSet.add(newRankUnit);
        this.unitMap.put(userId, newRankUnit);
        return newRankUnit;
    }

    public synchronized RankUnit setScore(long userId, int score) {
        int newScore = score;
        RankUnit rankUnit = this.unitMap.get(userId);
        if (rankUnit != null) {
            this.sortSet.remove(rankUnit);
            this.unitMap.remove(userId);
        }

        RankUnit newRankUnit = new RankUnit();
        newRankUnit.setId(userId);
        newRankUnit.setScore(newScore);
        this.sortSet.add(newRankUnit);
        this.unitMap.put(userId, newRankUnit);
        return newRankUnit;

    }

    public List<RankUnit> topN(long n) {
        List<RankUnit> list = Lists.newArrayList();
        Map<Long, RankUnit> tMap = new HashMap<Long, RankUnit>();
        for (RankUnit unit : this.sortSet) {
            if (list.size() >= n)
                break;
            if (tMap.containsKey(unit.getId())) {
                continue;
            } else {
                tMap.put(unit.getId(), unit);
            }
            list.add(findById(unit.getId()));
        }
        tMap.clear();
        return list;
    }

    public List<RankUnit> queryInScoreRange(int minScore, int maxScore) {
        List<RankUnit> list = Lists.newArrayList();
        for (RankUnit unit : this.sortSet) {
            if (unit.getScore() >= minScore && unit.getScore() <= maxScore) {
                list.add(findById(unit.getId()));
            }
        }
        return list;
    }

    public RankUnit findById(long userId) {
        if (!unitMap.containsKey(userId)) {
            addScore(userId, 0);
        }
        RankUnit temp = unitMap.get(userId);
        long score = temp.getScore();
        int index = sortSet.headSet(temp).size();
        return new RankUnit().setId(userId).setIndex(index).setScore(score);
    }

    public void remove(long userId) {
        if (unitMap.containsKey(userId)) {
            unitMap.remove(userId);
        }
    }

}
