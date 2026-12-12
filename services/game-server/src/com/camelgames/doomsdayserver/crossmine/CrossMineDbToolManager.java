package com.camelgames.doomsdayserver.crossmine;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActInfo;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineNewsFeed;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineServerConfig;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;

public class CrossMineDbToolManager {

    public static CrossMineDbToolManager instance = new CrossMineDbToolManager();

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossMineDbTool();
    }


    @SuppressWarnings("unchecked")
    public int findMineServerId(int gameServerId) {
        JdbcDBTool readDbTool = this.getReadDbTool();
        if (readDbTool == null) {
            return 0;
        }
        List<Integer> list = (List<Integer>) this.getReadDbTool().getJdbcTemplate().queryForList(
                        "select mine_server_id from cross_mine_group_config where group_id in (select group_id from cross_mine_game_group_mapping where game_server_id="
                        + gameServerId + ")",
                Integer.class);
        return list.size() > 0 ? list.get(0) : 0;
    }

    @SuppressWarnings("unchecked")
    public int findGroupId(int gameServerId) {
        JdbcDBTool readDbTool = this.getReadDbTool();
        if (readDbTool == null) {
            return 0;
        }

        List<Integer> list = (List<Integer>) this.getReadDbTool().getJdbcTemplate().queryForList(
                "select group_id from cross_mine_game_group_mapping where game_server_id=" + gameServerId,
                Integer.class);
        return list.size() > 0 ? list.get(0) : 0;
    }

    public List<CrossMineServerConfig> findServerConfigList() {
        if (this.getReadDbTool() != null) {
            return this.getReadDbTool().queryList("select * from " + CrossMineServerConfig.EntryTableName + " where status=1", CrossMineServerConfig.class,
                    new Object[] {});
        } else {
            return Lists.newArrayList();
        }
    }

    public List<CrossLabaActInfo> findCrossLabaActInfoList() {
        return this.getReadDbTool().queryList("select * from " + CrossLabaActInfo.EntryTableName + " where id>0", CrossLabaActInfo.class, new Object[] {});
    }

    public List<CrossMineNewsFeed> queryNewsFeed(int groupId, long id, int maxFeedCount) {
        JdbcDBTool readDbTool = this.getReadDbTool();
        if (readDbTool == null) {
            return Lists.newArrayList();
        }
        String sql = "select * from " + CrossMineNewsFeed.EntryTableName + " where group_id=? and id>? order by id desc limit ?";
        return readDbTool.queryList(sql, CrossMineNewsFeed.class, new Object[]{groupId, id, maxFeedCount});
    }

}
