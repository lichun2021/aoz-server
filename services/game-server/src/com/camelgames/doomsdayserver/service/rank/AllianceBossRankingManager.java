package com.camelgames.doomsdayserver.service.rank;

import com.camelgames.doomsdayserver.GameEnums.AllianceBossStateType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceBossGlobalState;
import com.camelgames.doomsdayserver.bean.AllianceBossState;
import com.camelgames.doomsdayserver.bean.UserAllianceBoss;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBossGlobalState;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossWarManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import org.jboss.netty.util.internal.ConcurrentHashMap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

public class AllianceBossRankingManager {
    private static AtomicBoolean rankStarted = new AtomicBoolean(false);
    private Map<Long, Ranking> allianceBossRanking = new ConcurrentHashMap<Long, Ranking>();
    private Map<Long, Ranking> userAllianceBossRanking = new ConcurrentHashMap<Long, Ranking>();
    private List<Long> allAllianceBossGlobalIds = new CopyOnWriteArrayList<Long>();

    public void loadCurrentGlobalRank() {
        long start = Time.nowLong();
        ViewAllianceBossGlobalState globalState = AllianceBossWarManager.instance.getViewGlobalState();
        if (globalState != null) {
            initAllianceBossRanking(globalState.getId(), false);
            LoggerService.debug("activityId{} loading {} rank completed , used {} ms", globalState.getId(), RankInfoType.AllianceBossRank, Time.nowLong() - start);
            initUserAllianceBossRanking(globalState.getId(), false);
            LoggerService.debug("activityId{} loading {} rank completed , used {} ms", globalState.getId(), RankInfoType.AllianceBossUserRank, Time.nowLong() - start);

            initAllAllianceBossGlobalIds();
        }
        rankStarted.set(true);
    }

    private void initAllAllianceBossGlobalIds() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        String sql = "select id from " + AllianceBossGlobalState.EntryTableName;
        List<Map> resultList = dbTool.getList(sql, new Object[0]);
        List<Long> idList = new ArrayList<Long>();
        for (Map m : resultList) {
            idList.add(((Number) m.get("id")).longValue());
        }

        allAllianceBossGlobalIds = new CopyOnWriteArrayList<Long>(idList);
    }

    public int getAllianceBossRank(long globalStateId, long allianceId) {
        Ranking ranking = getRankingByType(RankInfoType.AllianceBossRank, globalStateId);
        return getRankById(allianceId, ranking);
    }

    public int getUserAllianceBossRank(long globalStateId, long userId) {
        Ranking ranking = userAllianceBossRanking.get(globalStateId);
        return getRankById(userId, ranking);
    }

    protected int getRankById(long id, Ranking ranking) {
        RankUnit unit = ranking.findById(id);
        if (unit != null) {
            return unit.getIndex();
        } else {
            return -1;
        }
    }

    public void addGlobalStateId(long globalStateId) {
        if (!allAllianceBossGlobalIds.contains(globalStateId)) {
            allAllianceBossGlobalIds.add(globalStateId);
        }
    }

    public List<Long> getOlderIds(long oldId) {
        List<Long> retList = new ArrayList<Long>();
        for (Long id : allAllianceBossGlobalIds) {
            if (id < oldId) {
                retList.add(id);
            }
        }
        if (retList.size() > 10) {
            int startIndex = retList.size() - 10;
            startIndex = startIndex >= 0 ? startIndex : 0;
            return retList.subList(startIndex, retList.size());
        } else {
            return retList;
        }
    }

    public List<Long> getNewerIds(long newestId) {
        List<Long> retList = new ArrayList<Long>();
        for (Long id : allAllianceBossGlobalIds) {
            if (id > newestId) {
                retList.add(id);
            }
        }

        if (retList.size() > 10) {
            return retList.subList(0, 10);
        } else {
            return retList;
        }
    }

    public List<RankUnit> topCount(RankInfoType type, long globalStateId, int count) {
        Ranking ranking = null;
        if (type == RankInfoType.AllianceBossRank) {
            ranking = allianceBossRanking.get(globalStateId);
            if (ranking == null) {
                initAllianceBossRanking(globalStateId, true);
                ranking = allianceBossRanking.get(globalStateId);
            }
        } else if (type == RankInfoType.AllianceBossUserRank) {
            ranking = userAllianceBossRanking.get(globalStateId);
            if (ranking == null) {
                initUserAllianceBossRanking(globalStateId, true);
                ranking = userAllianceBossRanking.get(globalStateId);
            }
        }

        if (ranking == null) {
            LoggerService.error("rankType:" + type + " globalStateId:" + globalStateId + " is empty");
            return new ArrayList<RankUnit>();
        } else {
            return ranking.topN(count);
        }
    }

    public List<RankUnit> top10(RankInfoType type, long globalStateId) {
        Ranking ranking = null;
        if (type == RankInfoType.AllianceBossRank) {
            ranking = allianceBossRanking.get(globalStateId);
            if (ranking == null) {
                initAllianceBossRanking(globalStateId, true);
                ranking = allianceBossRanking.get(globalStateId);
            }
        } else if (type == RankInfoType.AllianceBossUserRank) {
            ranking = userAllianceBossRanking.get(globalStateId);
            if (ranking == null) {
                initUserAllianceBossRanking(globalStateId, true);
                ranking = userAllianceBossRanking.get(globalStateId);
            }
        }

        if (ranking == null) {
            LoggerService.error("rankType:" + type + " globalStateId:" + globalStateId + " is empty");
            return new ArrayList<RankUnit>();
        } else {
            return ranking.topN(10);
        }
    }

    private Ranking getRankingByType(RankInfoType type, long globalStateId) {
        if (type == RankInfoType.AllianceBossRank) {
            return allianceBossRanking.get(globalStateId);
        } else if (type == RankInfoType.AllianceBossUserRank) {
            return userAllianceBossRanking.get(globalStateId);
        }
        return null;
    }

    private void initAllianceBossRanking(long globalStateId, boolean top10) {
        synchronized (allianceBossRanking) {
            Ranking ranking = getRankingByType(RankInfoType.AllianceBossRank, globalStateId);
            if (ranking != null) {
                return;
            }
            ranking = new Ranking(RankInfoType.AllianceBossRank);
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<Map> resultMap = dbTool
                    .getList("select alliance_id,score,state,end_time from " + AllianceBossState.EntryTableName + " where global_state_id = ? order by score desc", new Object[] { globalStateId });
            int rankCount = 0;
            for (Map map : resultMap) {
                long allianceId = ((Number) map.get("alliance_id")).longValue();
                int score = ((Number) map.get("score")).intValue();
                int state = ((Number) map.get("state")).intValue();
                long endTime = ((Number) map.get("end_time")).longValue();
                long finishTime = state == AllianceBossStateType.complete.id() ? endTime : Long.MAX_VALUE;
                ranking.recordRanking(allianceId, score, finishTime * -1);
                rankCount++;
                if (top10 && rankCount == 10) {
                    break;
                }
            }
            allianceBossRanking.put(globalStateId, ranking);
        }
    }

    private void initUserAllianceBossRanking(long globalStateId, boolean top10) {
        synchronized (userAllianceBossRanking) {
            Ranking userRanking = getRankingByType(RankInfoType.AllianceBossUserRank, globalStateId);
            if (userRanking != null) {
                return;
            }

            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<Map> userResultMap = dbTool.getList("select user_id,score, last_refresh_time from " + UserAllianceBoss.EntryTableName + " where global_state_id=? order by score desc", new Object[] { globalStateId });
            userRanking = new Ranking(RankInfoType.AllianceBossUserRank);
            int rankCount = 0;
            for (Map map : userResultMap) {
                long userId = ((Number) map.get("user_id")).longValue();
                int score = ((Number) map.get("score")).intValue();
                long time = ((Number) map.get("last_refresh_time")).longValue();
                time = time == 0 ? Long.MAX_VALUE : time;
                userRanking.recordRanking(userId, score, time * -1);
                rankCount++;
                if (top10 && rankCount == 50) {
                    break;
                }
            }
            userAllianceBossRanking.put(globalStateId, userRanking);

        }

    }

    public void recordRanking(RankInfoType type, long id, int score, long finishTime) {
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        Ranking ranking = getRankingByType(type, globalStateId);
        if (ranking != null) {
            ranking.recordRanking(id, score, finishTime * -1);
        } else {
            loadCurrentGlobalRank();
            ranking = getRankingByType(type, globalStateId);
            if (ranking != null) {
                ranking.recordRanking(id, score, finishTime * -1);
            } else {
                LoggerService.error("recordRanking null error type:{},id:{},score:{}", type, id, score);
            }
        }

    }

    public long getRankScore(RankInfoType type, long stateId, long id) {
        Ranking ranking = getRankingByType(type, stateId);
        if (ranking == null) {
            return 0;
        } else {
            return ranking.getScore(id);
        }

    }

    public RankUnit getRankUnit(RankInfoType type, long globalStateId, long id) {
        Ranking ranking = getRankingByType(type, globalStateId);
        if (ranking == null) {
            return null;
        } else {
            if (ranking.hasRanking(id)) {
                return ranking.findById(id);
            } else {
                return null;
            }
        }
    }

    public List<Long> getAllianceBossStateIds() {
        return Collections.unmodifiableList(allAllianceBossGlobalIds);
    }

    public void removeAllianceRank(long allianceId, long globalStateId) {
        Ranking ranking = getRankingByType(RankInfoType.AllianceBossRank, globalStateId);
        if (ranking != null) {
            ranking.remove(allianceId);
        }
    }

    public void removeUserBossRank(long userId, long globalStateId) {
        Ranking ranking = getRankingByType(RankInfoType.AllianceBossUserRank, globalStateId);
        if (ranking != null) {
            ranking.remove(userId);
        }
    }

}
