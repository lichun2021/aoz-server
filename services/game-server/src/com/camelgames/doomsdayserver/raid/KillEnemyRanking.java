package com.camelgames.doomsdayserver.raid;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;

import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.google.common.collect.Lists;

public class KillEnemyRanking {

    private ConcurrentSkipListMap<Long, RankUnit> unitMap = new ConcurrentSkipListMap<Long, RankUnit>();

    private ConcurrentSkipListSet<RankUnit> sortSet = new ConcurrentSkipListSet<RankUnit>(new Comparator<RankUnit>() {
        @Override
        public int compare(RankUnit l1, RankUnit l2) {
            if (l1.getScore() == l2.getScore()) {
                if (l1.getId() == l2.getId()) {
                    return 0;
                }
                return l1.getId() > l2.getId() ? -1 : 1;
            }
            return l1.getScore() > l2.getScore() ? -1 : 1;
        }
    });

    public synchronized void recordRanking(long id, int score) {
        RankUnit unit = unitMap.get(id);
        if (unit != null) {
            this.sortSet.remove(unit);
            this.unitMap.remove(id);
        }
        RankUnit ru = new RankUnit().setId(id).setScore(score);
        this.unitMap.put(id, ru);
        this.sortSet.add(ru);
    }

    public synchronized void remove(long id) {
        RankUnit ru = this.unitMap.get(id);
        if (ru != null) {
            this.sortSet.remove(ru);
            this.unitMap.remove(id);
        }
    }

    public long getScore(long id) {
        RankUnit temp = unitMap.get(id);
        return temp == null ? 0 : temp.getScore();
    }

    public List<RankUnit> getAll() {
        List<RankUnit> list = Lists.newArrayList();
        for (RankUnit ru : this.sortSet) {
            list.add(ru.copyNew());
        }
        return list;
    }

}
