package com.camelgames.doomsdayserver.cross;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.bean.CrossStarAlliRank;
import com.camelgames.doomsdayserver.cross.bean.CrossStarUserRank;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Maps;

public class StarRankDBToolManager {

    public static StarRankDBToolManager instance = new StarRankDBToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public void update(CrossStarAlliRank power) {
        this.getWriteDbTool().update(power);
    }

    public void create(CrossStarAlliRank power) {
        this.getWriteDbTool().save(power);
    }
    
    public void delete(CrossStarAlliRank power) {
        this.getWriteDbTool().delete(power);
    }
    
    public void update(CrossStarUserRank power) {
        this.getWriteDbTool().update(power);
    }

    public void create(CrossStarUserRank power) {
        this.getWriteDbTool().save(power);
    }

    public void delete(CrossStarUserRank power) {
        this.getWriteDbTool().delete(power);
    }

    public ArrayListMultimap<Long, CrossStarAlliRank> findCrossStarAlliPowerByType(Set<Long> allianceIds, int type) {
        ArrayListMultimap<Long, CrossStarAlliRank> map = ArrayListMultimap.create();
        List<CrossStarAlliRank> list = getReadDbTool().queryList("select * from " + CrossStarAlliRank.EntryTableName + " where rank_type = " + type + " and alli_id in(" + GameUtility.convertListToString(allianceIds) + ")",
                CrossStarAlliRank.class, new Object[] {});
        for (CrossStarAlliRank power : list) {
            map.put(power.getAlliId(), power);
        }
        return map;
    }

    public List<CrossStarAlliRank> findCrossStarAlliPower(int starId, int num, int type) {
        return getReadDbTool().queryList("select * from " + CrossStarAlliRank.EntryTableName + " where star_id = " + starId + " and rank_type = " + type +" and server_id != 0"
                + " order by score desc limit " + num,
                CrossStarAlliRank.class, new Object[] {});
    }

    public List<CrossStarAlliRank> findCrossStarAlliPower(int starId, int num, int type, int scoreLimit) {
        return getReadDbTool().queryList("select * from " + CrossStarAlliRank.EntryTableName + " where star_id = " + starId + " and rank_type = " + type +" and server_id != 0 and score > " + scoreLimit
                        + " order by score desc limit " + num,
                CrossStarAlliRank.class, new Object[] {});
    }

    public ArrayListMultimap<Long, CrossStarUserRank> findCrossStarUserPowerByType(Set<Long> userIds, int type) {
        ArrayListMultimap<Long, CrossStarUserRank> map = ArrayListMultimap.create();
        List<CrossStarUserRank> list = getReadDbTool().queryList("select * from " + CrossStarUserRank.EntryTableName + " where rank_type = " + type + " and user_id in( " + GameUtility.convertListToString(userIds) + ")",
                CrossStarUserRank.class, new Object[] {});
        for (CrossStarUserRank power : list) {
            map.put(power.getUserId(), power);
        }
        return map;
    }

    public List<CrossStarUserRank> findCrossStarUserPower(int starId, int num, int type) {
        return getReadDbTool().queryList("select * from " + CrossStarUserRank.EntryTableName + " where star_id = " + starId + " and rank_type = " + type +" and server_id != 0"
                + " order by score desc , score2 desc, user_power desc limit " + num,
                CrossStarUserRank.class, new Object[] {});
    }

    public List<CrossStarUserRank> findCrossStarUserPower(int starId, int num, int type, int limitScore) {
        return getReadDbTool().queryList("select * from " + CrossStarUserRank.EntryTableName + " where star_id = " + starId + " and rank_type = " + type +" and server_id != 0 and score > " + limitScore
                        + " order by score desc , score2 desc, user_power desc limit " + num,
                CrossStarUserRank.class, new Object[] {});
    }

    /**
     * 仅测试接口时用
     *
     * @param starId 星球ID
     * @param userId 用户ID
     * @param type 排行榜类型
     * @return
     */
    public CrossStarUserRank getCrossStarUserRank(long userId, int type) {
        String sql = "SELECT * FROM " + CrossStarUserRank.EntryTableName + " WHERE user_id = ? AND rank_type = ?";
        List<CrossStarUserRank> userRanks = getReadDbTool().queryList(sql, CrossStarUserRank.class, new Object[]{userId, type});
        for (CrossStarUserRank userRank : userRanks) {
            if (userRank.getUserId() == userId && userRank.getRankType() == type) {
                return userRank;
            }
        }
        return null;
    }
}
