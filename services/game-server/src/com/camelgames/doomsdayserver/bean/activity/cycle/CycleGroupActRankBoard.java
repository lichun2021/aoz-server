package com.camelgames.doomsdayserver.bean.activity.cycle;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "cgarb")
public class CycleGroupActRankBoard extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = -4592376506463412614L;

    public static final transient String EntryTableName = "cycle_group_act_rank_board";

    private long id;
    private int cycleNum;
    private int type;
    private long userId;
    private long score;
    private Map<Integer, Long> value = Maps.newHashMap();
    private transient Object[] oldColumnValue;
    private List<Integer> rewards = Lists.newArrayList();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.cycleNum = rs.getInt("num");
        this.type = rs.getInt("type");
        this.userId = rs.getLong("user_id");
        this.score = rs.getLong("score");

        String tvalue = rs.getString("value");

        if (tvalue != null && tvalue.length() > 0) {
            value = new HashMap<Integer, Long>();
            Map<String, Number> tmpMap = JsonUtils.fromStringToMap(tvalue);
            if (tmpMap != null) {
                for (Entry<String, Number> ent : tmpMap.entrySet()) {
                    value.put(Integer.parseInt(ent.getKey()), ent.getValue().longValue());
                }
            }
        } else {
            value = new HashMap<Integer, Long>();
        }
        String rewardStr = rs.getString("rewards");
        this.rewards = GameUtility.convertStringToList(rewardStr, Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "num", "type", "user_id", "score", "value", "rewards" };
    }

    @Override
    public Object[] getEntryColunmValues() {        
        return new Object[] { this.id, this.cycleNum, type, this.userId, this.score, JsonUtils.toString(this.value==null?new HashMap<Integer, Integer>():this.value), GameUtility.convertListToString(this.rewards) };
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
        return new String[] { "score" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getCycleNum() {
        return cycleNum;
    }

    public void setCycleNum(int num) {
        this.cycleNum = num;
    }

    public long getScore() {
        return score;
    }

    public void setScore(long score) {
        this.score = score;
    }

    public Map<Integer, Long> getValue() {
        return value;
    }

    public void setValue(Map<Integer, Long> value) {
        this.value = value;
    }

    public void setValue(int type, long value) {
        if (this.value == null) {
            this.value = new HashMap<Integer, Long>();
        }
        this.value.put(type, value);
    }

    public void addValue(int type, long count) {
        if (this.value == null) {
            this.value = new HashMap<Integer, Long>();
        }
        if (this.value.containsKey(type)) {
            this.value.put(type, this.value.get(type) + count);
        } else {
            this.value.put(type, count);
        }
    }

    public void addValue(Map<Integer, Long> values) {
        if (this.value == null) {
            this.value = new HashMap<Integer, Long>();
        }
        for (Entry<Integer, Long> ent : values.entrySet()) {
            if (this.value.containsKey(ent.getKey())) {
                long newValue = this.value.get(ent.getKey()) + ent.getValue();
                this.value.put(ent.getKey(), newValue > 0 ? newValue : 0L);
            } else {
                this.value.put(ent.getKey(), ent.getValue() > 0 ? ent.getValue() : 0L);
            }
        }

    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public List<Integer> getRewards() {
        if (this.rewards == null) {
            this.rewards = new ArrayList<Integer>();
        }
        return this.rewards;
    }

    public void setRewards(List<Integer> rewards) {
        this.rewards = rewards;
    }

    public boolean addSubTaskReward(int value) {
        if (rewards.contains(value)) {
            return false;
        }
        rewards.add(value);
        return true;
    }

    public boolean isSubTaskReward(int value) {
        return getRewards().contains(value);
    }

    public void clearCycleCurrentReward() {
        getRewards().clear();
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
