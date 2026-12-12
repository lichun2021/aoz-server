package com.camelgames.crossmineserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * 玩家的战斗记录，记录玩家当前的矿以及被掠夺的情况
 * 
 * @author ocean
 *
 */
@CacheAnnotation(prefix = "cross_mine_server_user_battle")
public class CrossMineServerUserBattle extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "cross_mine_user_battle";

    private long userId;
    private long nodeId;
    /**
     * key: 进攻的userId
     * 
     * value: 进攻的次数
     */
    private Map<Long, Integer> defenceRecord = new TreeMap<>();
    private long refreshTime;

    /**
     * key: regionId
     * 
     * value: 最近一次占的矿的id
     * 
     */
    private Map<Integer, Long> historyRecord = new TreeMap<>();
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.nodeId = rs.getLong("node_id");
        this.refreshTime = rs.getLong("refresh_time");
        this.defenceRecord = parseStringToDefenceRecord(rs.getString("defence_record"));
        this.historyRecord = parseStringToHistoryRecord(rs.getString("history_record"));
    }

    private Map<Integer, Long> parseStringToHistoryRecord(String s) {
        Map<Integer, Long> r = new TreeMap<>();
        if (!StringUtils.isEmpty(s)) {
            List<Long> list = GameUtility.splitAsLongList(s, ",");
            for (int i = 0; i < list.size(); i += 2) {
                int regionId = list.get(i).intValue();
                long nodeId = list.get(i + 1).longValue();
                r.put(regionId, nodeId);
            }
        }
        return r;
    }

    private Map<Long, Integer> parseStringToDefenceRecord(String s) {
        Map<Long, Integer> r = new TreeMap<>();
        if (!StringUtils.isEmpty(s)) {
            List<Long> list = GameUtility.splitAsLongList(s, ",");
            for (int i = 0; i < list.size(); i += 2) {
                long u = list.get(i);
                int count = list.get(i + 1).intValue();
                r.put(u, count);
            }
        }
        return r;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "node_id", "refresh_time", "defence_record", "history_record" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.nodeId, this.refreshTime, defenceRecordToStr(this.defenceRecord), historyRecordToStr(historyRecord) };
    }

    private String defenceRecordToStr(Map<Long, Integer> defenceRecord) {
        if (defenceRecord == null || defenceRecord.size() == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Entry<Long, Integer> entry : defenceRecord.entrySet()) {
            sb.append(entry.getKey()).append(",").append(entry.getValue()).append(",");
        }
        return sb.substring(0, sb.length() - 1);
    }

    private String historyRecordToStr(Map<Integer, Long> historyRecord) {
        if (historyRecord == null || historyRecord.size() == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Entry<Integer, Long> entry : historyRecord.entrySet()) {
            sb.append(entry.getKey()).append(",").append(entry.getValue()).append(",");
        }
        return sb.substring(0, sb.length() - 1);
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public void addDefenceRecord(long attackUser) {
        this.defenceRecord.merge(attackUser, 1, (v1, v2) -> v1 + 1);
    }

    public int getTotalDefenceCount() {
        int total = 0;
        for (int c : defenceRecord.values()) {
            total += c;
        }
        return total;
    }

    public int getUserAttackCount(long attackUser) {
        return defenceRecord.getOrDefault(attackUser, 0);
    }

    public Map<Long, Integer> getDefenceRecord() {
        return Collections.unmodifiableMap(defenceRecord);
    }

    public void clear() {
        this.defenceRecord.clear();
    }

    public void putHistoryNode(int regionId, long nodeId) {
        this.historyRecord.put(regionId, nodeId);
    }

    public long getHistoryNode(int regionId) {
        Long r = historyRecord.get(regionId);
        return r != null ? r.longValue() : 0;
    }

    public Map<Integer, Long> getHistoryRecord() {
        return Collections.unmodifiableMap(historyRecord);
    }

}
