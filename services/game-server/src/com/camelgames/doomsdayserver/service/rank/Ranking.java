package com.camelgames.doomsdayserver.service.rank;

import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.google.common.collect.Lists;

import java.util.Comparator;
import java.util.List;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;

public class Ranking {

    public static final int DefaultScore = 0;

    private RankInfoType rankType;

    public Ranking(RankInfoType rankType) {
        this.rankType = rankType;
    }

    private ConcurrentSkipListMap<Long, RankUnit> unitMap = new ConcurrentSkipListMap<Long, RankUnit>();

    private ConcurrentSkipListSet<RankUnit> sortSet = new ConcurrentSkipListSet<RankUnit>(new Comparator<RankUnit>() {
        @Override
        public int compare(RankUnit l1, RankUnit l2) {
            if (l1.getScore() == l2.getScore()) {
                if (l1.getScore2() == l2.getScore2()) {
                    if (l1.getScore3() == l2.getScore3()) {
                        if (l1.getId() == l2.getId())
                            return 0;
                        return l1.getId() > l2.getId() ? -1 : 1;
                    }
                    return l1.getScore3() > l2.getScore3() ? -1 : 1;
                }
                return l1.getScore2() > l2.getScore2() ? -1 : 1;
            }
            return l1.getScore() > l2.getScore() ? -1 : 1;
        }
    });

    public synchronized void recordRanking(long id, long score) {
        this.recordRanking(id, score, id);
    }

    public synchronized void recordRanking(long id, long score, long value2) {
        this.recordRanking(id, score, value2, -1);
    }

    public synchronized void recordRanking(long id, long score, long score2, long score3) {
        RankUnit unit = unitMap.get(id);
        if (unit != null) {
            this.sortSet.remove(unit);
            this.unitMap.remove(id);
        }
        RankUnit ru = new RankUnit().setId(id).setScore(score).setScore2(score2).setScore3(score3);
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

    public RankInfoType getRankType() {
        return rankType;
    }

    public List<RankUnit> topN(int n) {
        List<RankUnit> list = Lists.newArrayList();
        for (RankUnit ru : this.sortSet) {
            if (list.size() >= n)
                break;
            list.add(findById(ru.getId()));
        }
        return list;
    }

    public synchronized RankUnit findById(long id) {
        RankUnit temp = unitMap.get(id);
        if (temp == null) {
            temp = new RankUnit().setId(id).setScore(0).setScore2(id).setScore3(0);
            unitMap.put(id, temp);
            this.sortSet.add(temp);
        }
        long score = temp.getScore();
        int index = this.sortSet.headSet(temp).size();
        return new RankUnit().setId(id).setScore(score).setIndex(index).setScore2(temp.getScore2()).setScore3(temp.getScore3());
    }

    public boolean hasRanking(long id) {
        return unitMap.containsKey(id);
    }

    public long getScore(long id) {
        RankUnit temp = unitMap.get(id);
        return temp == null ? 0 : temp.getScore();
    }

    public List<Long> greatThan(int score1) {
        List<Long> list = Lists.newArrayList();
        for (RankUnit ru : this.sortSet) {
            if (ru.getScore() >= score1)
                list.add(ru.getId());
            else
                break;
        }
        return list;
    }
    
    public int size() {
        return sortSet.size();
    }

    /**
     * 以userId所在位置向前(递增)找forward个id，向后(递减)找backward个id<p>
     * 玩家池尽量在积分上下平均分布，即积分相近范围内向上(递增)取25个向下取25个，如不满足平均分布的条件，则优先向上选取，否则向下选取
     * 
     * @param id 中心位置
     * @param forward 向前(递增)找N个
     * @param backward 向后(递减)找N个
     * @return
     */
    public List<RankUnit> interval(long id, final int forward, final int backward) {
        int fw = forward;
        int bw = backward;
        if (unitMap.isEmpty()) {
            return null;
        }
        RankUnit myRankUnit = unitMap.get(id);
        if (myRankUnit != null && myRankUnit.getScore() < 0) {
            return null;
        }
        RankUnit lastRank = unitMap.lastEntry().getValue();
        if (lastRank == null) {
            // 没有最后一名，符合配置条件的排行榜为空
            return null;
        }
        int forwardSize = size();
        NavigableSet<RankUnit> forwardSet = sortSet;
        if (myRankUnit != null) {
            forwardSet = sortSet.headSet(myRankUnit);
        }
        forwardSize = forwardSet.size();
        // 如果>0则说明前边的不够
        int addBackward = fw - forwardSize;
        // 如果>0则说明后边的不够
        int addForward = bw - (Math.max(size() - forwardSize - 1, 0));
        if (addBackward > 0 && addForward > 0) {
            fw = forwardSize;
            bw = Math.max(size() - forwardSize - 1, 0);
        } else if (addForward > 0) {
            fw += addForward;
            bw = size() - forwardSize - 1;
        } else if (addBackward > 0) {
            fw = forwardSize;
            bw += addBackward;
        }
        int skip = forwardSize - fw;
        List<RankUnit> intervalList = Lists.newArrayList();
        int i = 0;
        for (RankUnit unit : forwardSet) {
            if (i++ < skip) {
                continue;
            }
            RankUnit copyNew = unit.copyNew();
            copyNew.setIndex(sortSet.headSet(unit).size() + 1);
            intervalList.add(copyNew);
        }
        int j = 0;
        for (RankUnit unit : sortSet) {
            if (j++ < forwardSize + 1) {
                // 跳过前边以及自己的记录
                continue;
            }
            RankUnit copyNew = unit.copyNew();
            copyNew.setIndex(sortSet.headSet(unit).size() + 1);
            intervalList.add(copyNew);
            if (j > (fw + bw + 1)) {
                break;
            }
        }
        return intervalList;
    }

    public void clear() {
        this.sortSet.clear();
        this.unitMap.clear();
    }

}
