package com.camelgames.doomsdayserver.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;

import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class AllianceDonateUnit {

    private final long allianceId;

    private ConcurrentSkipListMap<Long, RankUnit> units = new ConcurrentSkipListMap<Long, RankUnit>();
    private ConcurrentSkipListSet<RankUnit> ranks = new ConcurrentSkipListSet<RankUnit>(new Comparator<RankUnit>() {
        @Override
        public int compare(RankUnit userId1, RankUnit userId2) {
            if (userId1.getScore() == userId2.getScore()) {
                if (userId1.getScore2() == userId2.getScore2()) {
                    if (userId1.getId() == userId2.getId())
                        return 0;
                    return userId1.getId() > userId2.getId() ? -1 : 1;
                }
                return userId1.getScore2() > userId2.getScore2() ? -1 : 1;
            }
            return userId1.getScore() > userId2.getScore() ? -1 : 1;
        }
    });

    public AllianceDonateUnit(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public synchronized void update(long userId, int score, long time) {
        int newScore = score;
        RankUnit historyUnit = this.units.get(userId);
        if (historyUnit != null) {
            newScore += historyUnit.getScore();
            this.ranks.remove(historyUnit);
            this.units.remove(userId);
        }

        RankUnit newHistoryUnit = new RankUnit().setId(userId).setScore(newScore).setScore2(time);
        this.units.put(userId, newHistoryUnit);
        this.ranks.add(newHistoryUnit);
    }

    public synchronized void remove(long userId) {
        RankUnit historyUnit = this.units.get(userId);
        if (historyUnit != null) {
            this.ranks.remove(historyUnit);
            this.units.remove(userId);
        }
    }

    public List<Long> getRanks() {
        List<Long> list = Lists.newArrayList();
        for (RankUnit unit : this.ranks) {
            list.add(unit.getId());
        }
        return list;
    }

    public Map<Long, Long> getScoreMap() {
        Map<Long, Long> map = Maps.newHashMap();
        for (RankUnit unit : this.units.values()) {
            map.put(unit.getId(), unit.getScore());
        }
        return map;
    }

    public long getScore(long userId) {
        RankUnit unit = this.units.get(userId);
        return unit == null ? 0 : unit.getScore();
    }

    public int getScore2(long userId) {
        RankUnit unit = this.units.get(userId);
        return unit == null ? 0 : (int) (unit.getScore2());
    }

}
