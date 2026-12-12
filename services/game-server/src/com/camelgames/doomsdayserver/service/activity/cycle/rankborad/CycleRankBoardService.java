package com.camelgames.doomsdayserver.service.activity.cycle.rankborad;

import com.camelgames.doomsdayserver.GameEnums.CycleGroupActivityTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.cycle.CycleGroupActRankBoard;
import com.camelgames.doomsdayserver.bean.activity.cycle.SubActivityConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.storage.mysql.JdbcDBTool;
import org.jboss.netty.util.internal.ConcurrentHashMap;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class CycleRankBoardService {

    public static CycleRankBoardService instance;

    private ConcurrentHashMap<Integer, ConcurrentHashMap<CycleGroupActivityTaskType, CycleRankBoardLogger>> subLoggers = new ConcurrentHashMap<Integer, ConcurrentHashMap<CycleGroupActivityTaskType, CycleRankBoardLogger>>();
    private ConcurrentHashMap<Integer, CycleRankBoardLogger> totalLoggers = new ConcurrentHashMap<Integer, CycleRankBoardLogger>();
    private GameStorageManager storageManager;

    public CycleRankBoardService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(CycleGroupActRankBoard rankboard) {
        storageManager.create(rankboard);
    }

    public void update(CycleGroupActRankBoard rankboard) {
        storageManager.update(rankboard);
    }

    public void delete(CycleGroupActRankBoard rankboard) {
        storageManager.delete(rankboard);
    }

    @SuppressWarnings("rawtypes")
    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        // 加载排行榜数据
        List<Map> rankboardMap = dbTool.getList("select * from " + CycleGroupActRankBoard.EntryTableName, new Object[] {});
        for (Map row : rankboardMap) {
            int number = ((Number) row.get("num")).intValue();
            int type = ((Number) row.get("type")).intValue();
            long userId = ((Number) row.get("user_id")).longValue();
            long score = ((Number) row.get("score")).longValue();
            if (type > 0) {
                this.getLogger(number, CycleGroupActivityTaskType.get(type)).initAdd(userId, score);
            } else {
                this.getTotalLogger(number).initAdd(userId, score);
            }

        }
    }

    public CycleGroupActRankBoard find(long userId, int num, CycleGroupActivityTaskType type) {
        List<CycleGroupActRankBoard> ranks = this.storageManager.query(CycleGroupActRankBoard.class, userId);
        for (CycleGroupActRankBoard rank : ranks) {
            if (rank.getCycleNum() == num && rank.getType() == type.id())
                return rank;
        }
        return null;
    }

    public CycleGroupActRankBoard findTotalScore(long userId, int num) {
        List<CycleGroupActRankBoard> ranks = this.storageManager.query(CycleGroupActRankBoard.class, userId);
        for (CycleGroupActRankBoard rank : ranks) {
            if (rank.getCycleNum() == num && rank.getType() == 0)
                return rank;
        }
        return null;
    }

    public void addScore(long userId, int cycleNumber, SubActivityConf subActivity, Map<Integer, Long> valueMap) {
        if (subActivity == null) {
            return;
        }
        // 更新数据库排行榜数据
        CycleGroupActRankBoard rankBoard = CycleRankBoardService.instance.find(userId, cycleNumber, subActivity.getTargetType());
        if (rankBoard == null) {
            rankBoard = new CycleGroupActRankBoard();
            rankBoard.setType(subActivity.getTargetType().id());
            rankBoard.setCycleNum(cycleNumber);
            rankBoard.setUserId(userId);
            CycleRankBoardService.instance.create(rankBoard);
        }
        rankBoard.addValue(valueMap);

        long score = subActivity.getScore(rankBoard.getValue());
        rankBoard.setScore(score);
        CycleRankBoardService.instance.update(rankBoard);
        addTotalScore(userId, cycleNumber, subActivity, rankBoard.getScore());
        this.getLogger(cycleNumber, subActivity.getTargetType()).setScore(userId, score);
        activityScoreLog(subActivity, userId, valueMap, 1.0f, rankBoard.getScore());
    }

    public void addKillSoliderScore(long userId, int cycleNumber, SubActivityConf subActivity, Map<Integer, Long> valueMap, Map<Integer, Double> specialDamage, float rate) {
        if (subActivity == null) {
            return;
        }
        // 更新数据库排行榜数据
        CycleGroupActRankBoard rankBoard = CycleRankBoardService.instance.find(userId, cycleNumber, subActivity.getTargetType());
        if (rankBoard == null) {
            rankBoard = new CycleGroupActRankBoard();
            rankBoard.setType(subActivity.getTargetType().id());
            rankBoard.setCycleNum(cycleNumber);
            rankBoard.setUserId(userId);
            CycleRankBoardService.instance.create(rankBoard);
        }
        rankBoard.addValue(valueMap);

        long score = (long) (subActivity.getScore(valueMap) * rate);
        score += (long) (subActivity.getSpecialDamageScore(specialDamage) * rate);
        rankBoard.setScore(rankBoard.getScore() + score);
        LoggerService.debug("CycleGroupActRankBoard addKillSoliderScore! addScore={}, newTotalScore={}, rate={}", score, rankBoard.getScore(), rate);
        CycleRankBoardService.instance.update(rankBoard);
        addTotalScore(userId, cycleNumber, subActivity, rankBoard.getScore());
        this.getLogger(cycleNumber, subActivity.getTargetType()).setScore(userId, rankBoard.getScore());
        activityScoreLog(subActivity, userId, valueMap, rate, rankBoard.getScore());
    }

    private void activityScoreLog(SubActivityConf subActivity, long userId, Map<Integer, Long> soldiers, float rate, long total) {
        try {
            Map<Integer, Long> singleMap = new HashMap<Integer, Long>();
            for (Entry<Integer, Long> entry : soldiers.entrySet()) {
                singleMap.put(entry.getKey(), entry.getValue());
                long score = subActivity.getScore(singleMap);
                RewardLog log = new RewardLog(entry.getKey(), entry.getValue().intValue(), String.valueOf(score), String.valueOf(rate), String.valueOf(total));
                log.setLogName(subActivity.getTargetType().name());
                RequestContext.addRewardLog(userId, log);
                singleMap.clear();
            }
        } catch (Exception e) {
            LoggerService.error("cycle rank board add score log error,sub activity=" + subActivity.getTargetType().name(), e);
        }
    }

    public boolean updateReward(long userId, int cycleNumber, SubActivityConf subActivity, int rewardRuleId) {
        if (subActivity == null) {
            return false;
        }
        // 更新数据库排行榜数据
        CycleGroupActRankBoard rankBoard = CycleRankBoardService.instance.find(userId, cycleNumber, subActivity.getTargetType());
        if (rankBoard == null) {
            return false;
        }
        if (rankBoard.isSubTaskReward(rewardRuleId)) {
            return false;
        }
        if (rankBoard.addSubTaskReward(rewardRuleId)) {
            CycleRankBoardService.instance.update(rankBoard);
            return true;
        } else {
            return false;
        }
    }

    public List<RankUnit> topN(int cycleNumber, CycleGroupActivityTaskType type, int topN) {
        return this.getLogger(cycleNumber, type).topN(topN);
    }

    public List<RankUnit> getTopRanksByScore(int cycleNumber, CycleGroupActivityTaskType type, int min, int max) {
        return this.getLogger(cycleNumber, type).queryInScoreRange(min, max);
    }

    public RankUnit findById(int cycleNumber, CycleGroupActivityTaskType type, long userId) {
        return this.getLogger(cycleNumber, type).findById(userId);
    }

    public CycleRankBoardLogger getLogger(int cycleNumber, CycleGroupActivityTaskType type) {
        CycleRankBoardLogger logger = null;
        if (!subLoggers.containsKey(cycleNumber)) {
            subLoggers.put(cycleNumber, new ConcurrentHashMap<CycleGroupActivityTaskType, CycleRankBoardLogger>());
        }
        logger = subLoggers.get(cycleNumber).get(type);
        if (logger == null) {
            logger = new CycleRankBoardLogger();
            subLoggers.get(cycleNumber).put(type, logger);
        }
        return logger;
    }

    public void removeLogger(int num) {
        this.subLoggers.remove(num);
        this.totalLoggers.remove(num);
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        // 加载排行榜数据
        int count = dbTool.executeUpdate("delete from " + CycleGroupActRankBoard.EntryTableName + " where num <?", new Object[] { num - 2 });
        LoggerService.debug("delete cycle activity num={} count={}", num, count);
    }

    public void addTotalScore(long userId, int cycleNumber, SubActivityConf subActivity, long score) {
        // subActiScoreMap.pu
        // 更新数据库排行榜数据
        try {
            CycleGroupActRankBoard rankBoard = CycleRankBoardService.instance.findTotalScore(userId, cycleNumber);
            if (rankBoard == null) {
                rankBoard = new CycleGroupActRankBoard();
                rankBoard.setType(0);
                rankBoard.setCycleNum(cycleNumber);
                rankBoard.setUserId(userId);
                CycleRankBoardService.instance.create(rankBoard);
            }
            rankBoard.setValue(subActivity.getId(), score);
            Collection<Long> valueList = rankBoard.getValue().values();
            long totalScore = 0;
            for (Long v : valueList) {
                totalScore = totalScore + v;
            }
            rankBoard.setScore(totalScore);
            CycleRankBoardService.instance.update(rankBoard);

            this.getTotalLogger(cycleNumber).setScore(userId, totalScore);
        } catch (Exception e) {
            LoggerService.error("CycleRankBoardService.addTotalScore error userId=" + userId + " cycleNumber=" + cycleNumber, e);
        }
    }

    private CycleRankBoardLogger getTotalLogger(int cycleNumber) {
        CycleRankBoardLogger logger = totalLoggers.get(cycleNumber);
        if (logger == null) {
            logger = new CycleRankBoardLogger();
            totalLoggers.put(cycleNumber, logger);
        }
        return logger;
    }

    public List<RankUnit> totalTopN(int cycleNumber, int topN) {
        return this.getTotalLogger(cycleNumber).topN(topN);
    }

    public RankUnit findTotalRankById(int cycleNumber, long userId) {
        return this.getTotalLogger(cycleNumber).findById(userId);
    }

    public boolean updateTotalReward(long userId, int cycleNumber, int rewardRuleId) {

        // 更新数据库排行榜数据
        CycleGroupActRankBoard rankBoard = CycleRankBoardService.instance.findTotalScore(userId, cycleNumber);
        if (rankBoard == null) {
            return false;
        }
        if (rankBoard.isSubTaskReward(rewardRuleId)) {
            return false;
        }
        if (rankBoard.addSubTaskReward(rewardRuleId)) {
            CycleRankBoardService.instance.update(rankBoard);
            return true;
        } else {
            return false;
        }

    }

    public boolean updateRankReward(long userId, int cycleNumber, int stepId) {

        // 更新数据库排行榜数据
        CycleGroupActRankBoard rankBoard = CycleRankBoardService.instance.findTotalScore(userId, cycleNumber);
        if (rankBoard == null) {
            return false;
        }
        if (rankBoard.isSubTaskReward(stepId)) {
            return false;
        }
        if (rankBoard.addSubTaskReward(stepId)) {
            CycleRankBoardService.instance.update(rankBoard);
            return true;
        } else {
            return false;
        }

    }

    public void clearRank(long userId) {
        List<CycleGroupActRankBoard> ranks = this.storageManager.query(CycleGroupActRankBoard.class, userId);
        for (CycleGroupActRankBoard rank : ranks) {
            storageManager.delete(rank);
            try {
                if (rank.getType() > 0 && subLoggers.containsKey(rank.getCycleNum())) {
                    if (subLoggers.get(rank.getCycleNum()).contains(CycleGroupActivityTaskType.get(rank.getType()))) {
                        CycleRankBoardLogger logger = subLoggers.get(rank.getCycleNum()).get(CycleGroupActivityTaskType.get(rank.getType()));
                        if (logger != null) {
                            logger.remove(userId);
                        }
                    }

                } else if (totalLoggers.containsKey(rank.getCycleNum())) {
                    totalLoggers.get(rank.getCycleNum()).remove(userId);
                }

            } catch (Exception e) {
                LoggerService.error("remove user cycle activity rank error.", e);
            }
        }
    }

    public int getHistoryMaxCycleGroupRankAckNum() {
        String sql = "select max(num)  num from cycle_group_act_rank_board";
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        int num = (Integer) dbTool.getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getInt("num");
                }
                return new Integer(0);
            }

        });
        return num;
    }
}
