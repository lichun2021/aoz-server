package com.camelgames.doomsdayserver.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.user.UserWorldBossActivity;
import com.camelgames.doomsdayserver.bean.oplog.OperateWorldBossItemStat;
import com.camelgames.doomsdayserver.bean.oplog.OperateWorldBossNewItemStat;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossNewActivityManager;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.storage.mysql.JdbcDBTool;

public class WorldBossService {

    public static WorldBossService instance;

    private GameStorageManager storageManager;

    public WorldBossService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public int getHistoryMaxNum(int activityType) {
        String sql = "select max(num)  num from user_world_boss_activity where activity_type=" + activityType;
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

    public int computeWorldBossLevel() {
        //原来是根据一个算法算出来的，后来取消了。。。。。。
        return 0;
    }

    public long getWorldBossEvaluationPower() {
        Ranking ranking = RankingManager.instance.get(RankInfoType.UserPower);
        List<RankUnit> units = ranking.topN(20);
        if (units.size() == 0) {
            return 0;
        } else {
            long total = 0;
            for (RankUnit u : units) {
                total += u.getScore();
            }
            return total / units.size();
        }

    }

    public Ranking loadRank(long activityId, int num, int count, int activityType) {
        String sql = "select user_id as k, damage as v from " + UserWorldBossActivity.EntryTableName
                + " where num = ? and damage > 0 and activity_type=? order by damage desc, user_id ";
        if (count > 0) {
            sql += "limit " + count;
        }
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();

        List<Map> resultMap = dbTool.getList(sql, new Object[] { num, activityType });
        Ranking ranking = new Ranking(RankInfoType.WorldBossDamageRank);
        for (Map row : resultMap) {
            if (row.get("v") == null) {
                continue;
            }
            long k = ((Number) row.get("k")).longValue();
            long v = ((Number) row.get("v")).longValue();

            ranking.recordRanking(k, v);
        }
        LoggerService.debug("load world boss rank!activity id ={}, num={}, count={}", activityId, num, resultMap.size());
        return ranking;
    }

    public void addAttackWorldBossItemLog(int id, int level) {
        long num = WorldBossActivityManager.instance.getCurrentActivityNum();
        if (num == -1) {
            LoggerService.error("add worldboss item log error! num={}", num);
        } else {
            OperateWorldBossItemStat stat = storageManager.get(OperateWorldBossItemStat.class, num);
            if (stat == null) {
                stat = new OperateWorldBossItemStat();
                stat.setId(id);
                stat.addLevelCount(level);
                storageManager.create(stat);
            } else {
                stat.addLevelCount(level);
                storageManager.update(stat);
            }
        }
    }

    public void addAttackWorldBossNewItemLog(int id, int level) {
        long num = WorldBossNewActivityManager.instance.getCurrentActivityNum();
        if (num == -1) {
            LoggerService.error("add worldboss item log error! num={}", num);
        } else {
            OperateWorldBossNewItemStat stat = storageManager.get(OperateWorldBossNewItemStat.class, num);
            if (stat == null) {
                stat = new OperateWorldBossNewItemStat();
                stat.setId(id);
                stat.addLevelCount(level);
                storageManager.create(stat);
            } else {
                stat.addLevelCount(level);
                storageManager.update(stat);
            }
        }
    }

}
