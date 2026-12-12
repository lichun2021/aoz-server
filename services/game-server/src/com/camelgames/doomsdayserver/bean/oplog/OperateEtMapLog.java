package com.camelgames.doomsdayserver.bean.oplog;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CacheAnnotation(prefix = "op_et_m_log")
public class OperateEtMapLog extends OperateLog {
    private static final long serialVersionUID = 1L;
    public static final String EntryTableName = "operate_et_map_log";

    private long activityId;
    private int mapId;
    // key1:nodeId key2:gid val:count
    private Map<Integer, Map<Integer, Integer>> nodeItemCount = Maps.newTreeMap();
    // 在该图击杀镜像的总数
    private int killCount;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
        this.mapId = rs.getInt("map_id");
        this.nodeItemCount = convertStrToDoubleIntMap(rs.getString("node_item_count"));
        this.killCount = rs.getInt("kill_count");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "user_id", "uid", "date_id", "last_time", "city_level",
                "activity_id", "map_id", "node_item_count", "kill_count"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                id, userId, uid, dateId, lastTime, cityLevel,
                activityId, mapId, convertDoubleIntMapToStr(nodeItemCount), killCount
        };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    private String convertDoubleIntMapToStr(Map<Integer, Map<Integer, Integer>> rewardMap) {
        List<Integer> str = Lists.newArrayList();
        for(Map.Entry<Integer, Map<Integer, Integer>> ent : rewardMap.entrySet()) {
            for(Map.Entry<Integer, Integer> subEnt : ent.getValue().entrySet()) {
                str.add(ent.getKey());
                str.add(subEnt.getKey());
                str.add(subEnt.getValue());
            }
        }
        return GameUtility.convertListToString(str);
    }

    private Map<Integer, Map<Integer, Integer>> convertStrToDoubleIntMap(String str) {
        Map<Integer, Map<Integer, Integer>> doubleIntMap = Maps.newTreeMap();
        List<Integer> list = GameUtility.convertStringToList(str, Integer.TYPE);
        for(int idx = 0; idx < list.size(); idx += 3) {
            Map<Integer, Integer> subMap = doubleIntMap.computeIfAbsent(list.get(idx), k -> new HashMap<>());
            subMap.put(list.get(idx + 1), list.get(idx + 2));
        }
        return doubleIntMap;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getMapId() {
        return mapId;
    }

    public void setMapId(int mapId) {
        this.mapId = mapId;
    }

    public Map<Integer, Map<Integer, Integer>> getNodeItemCount() {
        return nodeItemCount;
    }

    public void setNodeItemCount(Map<Integer, Map<Integer, Integer>> nodeItemCount) {
        this.nodeItemCount = nodeItemCount;
    }

    public void addItem(int nodeId, int gid, int count) {
        this.nodeItemCount.computeIfAbsent(nodeId, v -> new HashMap<>()).merge(gid, count, Integer::sum);
    }

    public int getKillCount() {
        return killCount;
    }

    public void setKillCount(int killCount) {
        this.killCount = killCount;
    }
}
