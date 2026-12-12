package com.camelgames.doomsdayserver.raid.manager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;

import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.google.common.collect.Lists;

public class AllianceRaidRankManager {

    public static AllianceRaidRankManager instance = new AllianceRaidRankManager();

    private ConcurrentHashMap<Integer, AllianceRaidRank> map = new ConcurrentHashMap<Integer, AllianceRaidRank>();

    public synchronized void record(AllianceRaid raid) {
        if (raid.getEndTime() == 0 || raid.getUseTime() == 0 || !raid.isWin())
            return;
        AllianceRaidRank rank = this.map.get(raid.getGroupId());
        if (rank == null) {
            rank = new AllianceRaidRank(raid.getGroupId());
            this.map.put(raid.getGroupId(), rank);
        }
        rank.record(raid.getAllianceId(), raid.getUseTime(), raid.getStartTime());
    }

    public synchronized void dismissAlliance(long allianceId) {
        for (AllianceRaidRank rank : this.map.values()) {
            rank.remove(allianceId);
        }
    }

    public List<RankUnit> findTop100(int groupId) {
        AllianceRaidRank rank = this.map.get(groupId);
        return rank == null ? new ArrayList<RankUnit>() : rank.findTop100();
    }

    public int getRank(int groupId, long allianceId) {
        AllianceRaidRank rank = this.map.get(groupId);
        if (rank != null) {
            RankUnit unit = rank.findById(allianceId);
            if (unit != null)
                return unit.getIndex() + 1;
        }
        return -1;
    }

    private final static class AllianceRaidRank {

        private ConcurrentSkipListMap<Long, RankUnit> unitMap = new ConcurrentSkipListMap<Long, RankUnit>();

        private ConcurrentSkipListSet<RankUnit> sortSet = new ConcurrentSkipListSet<RankUnit>(new Comparator<RankUnit>() {
            @Override
            public int compare(RankUnit l1, RankUnit l2) {
                if (l1.getScore() == l2.getScore()) {
                    if (l1.getScore2() == l2.getScore2()) {
                        return Long.compare(l1.getId(), l2.getId());
                    }
                    return Long.compare(l1.getScore2(), l2.getScore2());
                }
                return Long.compare(l1.getScore(), l2.getScore());
            }
        });

        private final int groupId;

        public AllianceRaidRank(int groupId) {
            this.groupId = groupId;
        }

        public void record(long allianceId, int duration, long startTime) {
            RankUnit oldUnit = unitMap.get(allianceId);
            if (oldUnit != null) {
                if (oldUnit.getScore() <= duration) {
                    return;
                }
                this.sortSet.remove(oldUnit);
                this.unitMap.remove(allianceId);
            }

            RankUnit newUnit = new RankUnit().setId(allianceId).setScore(duration).setScore2(startTime);
            this.unitMap.put(newUnit.getId(), newUnit);
            this.sortSet.add(newUnit);
        }

        public void remove(long allianceId) {
            RankUnit ru = this.unitMap.get(allianceId);
            if (ru != null) {
                this.sortSet.remove(ru);
                this.unitMap.remove(allianceId);
            }
        }

        public List<RankUnit> findTop100() {
            List<RankUnit> list = Lists.newArrayList();
            for (RankUnit ru : this.sortSet) {
                if (list.size() >= 100)
                    break;
                list.add(ru.copyNew());
            }
            return list;
        }

        public RankUnit findById(long userId) {
            if (!unitMap.containsKey(userId)) {
                return null;
            }
            RankUnit temp = unitMap.get(userId);
            long score = temp.getScore();
            int index = sortSet.headSet(temp).size();
            return new RankUnit().setId(userId).setIndex(index).setScore(score);
        }
    }

}
