package com.camelgames.doomsdayserver.supercycle.bean.gamedb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "super_cycle_war_kill_record")
public class SuperCycleKillRecord extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "super_cycle_war_kill_record";

    public static TypeReference<Map<Long, Integer>> LongIntType = new TypeReference<Map<Long, Integer>>() {
    };
    public static TypeReference<Map<String, Integer>> StringIntType = new TypeReference<Map<String, Integer>>() {
    };
    public static TypeReference<Map<Integer, Long>> IntLongType = new TypeReference<Map<Integer, Long>>() {
    };

    private long id;
    private long userId;
    private long warId;
    private Map<Long, Integer> defUserMap = Maps.newHashMap();
    private Map<String, Integer> defIpMap = Maps.newHashMap();
    private Map<String, Integer> defDevMap = Maps.newHashMap();
    private Map<Integer, Long> powerMap = Maps.newHashMap();
    private Map<Integer, Long> recruitMap = Maps.newHashMap();
    private Map<Integer, Long> farmMap = Maps.newHashMap();
    private Map<Integer, Long> npcMap = Maps.newHashMap();
    private Map<Integer, Long> killMap = Maps.newHashMap();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.defUserMap = JSON.parseObject(rs.getString("def_user_map"), LongIntType);
        this.defIpMap = JSON.parseObject(rs.getString("def_ip_map"), StringIntType);
        this.defDevMap = JSON.parseObject(rs.getString("def_dev_map"), StringIntType);
        this.powerMap = JSON.parseObject(rs.getString("power_map"), IntLongType);
        this.recruitMap = JSON.parseObject(rs.getString("recruit_map"), IntLongType);
        this.farmMap = JSON.parseObject(rs.getString("farm_map"), IntLongType);
        this.npcMap = JSON.parseObject(rs.getString("npc_map"), IntLongType);
        this.killMap = JSON.parseObject(rs.getString("kill_map"), IntLongType);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "def_user_map", "def_ip_map", "def_dev_map", "power_map", "recruit_map", "farm_map", "npc_map", "kill_map" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, JSON.toJSONString(this.defUserMap), JSON.toJSONString(this.defIpMap), JSON.toJSONString(this.defDevMap), JSON.toJSONString(
                this.powerMap), JSON.toJSONString(this.recruitMap), JSON.toJSONString(this.farmMap), JSON.toJSONString(this.npcMap), JSON.toJSONString(this.killMap) };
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
        return null;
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

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public long getWarId() {
        return warId;
    }

    public Map<Long, Integer> getDefUserMap() {
        return defUserMap;
    }

    public Map<String, Integer> getDefIpMap() {
        return defIpMap;
    }

    public Map<String, Integer> getDefDevMap() {
        return defDevMap;
    }

    public Map<Integer, Long> getPowerMap() {
        return powerMap;
    }

    public Map<Integer, Long> getRecruitMap() {
        return recruitMap;
    }

    public Map<Integer, Long> getFarmMap() {
        return farmMap;
    }

    public Map<Integer, Long> getNpcMap() {
        return npcMap;
    }

    public Map<Integer, Long> getKillMap() {
        return killMap;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setDefUserMap(Map<Long, Integer> defUserMap) {
        this.defUserMap = defUserMap;
    }

    public void setDefIpMap(Map<String, Integer> defIpMap) {
        this.defIpMap = defIpMap;
    }

    public void setDefDevMap(Map<String, Integer> defDevMap) {
        this.defDevMap = defDevMap;
    }

    public void setPowerMap(Map<Integer, Long> powerMap) {
        this.powerMap = powerMap;
    }

    public void setRecruitMap(Map<Integer, Long> recruitMap) {
        this.recruitMap = recruitMap;
    }

    public void setFarmMap(Map<Integer, Long> farmMap) {
        this.farmMap = farmMap;
    }

    public void setNpcMap(Map<Integer, Long> npcMap) {
        this.npcMap = npcMap;
    }

    public void setKillMap(Map<Integer, Long> killMap) {
        this.killMap = killMap;
    }

    public void setData(Long defUser, String defIp, String defDev, SuperCycleType type, Map<Integer, Long> map) {
        if (defUser != null) {
            int cnt = 1;
            if (this.defUserMap.containsKey(defUser)) {
                cnt += this.defUserMap.get(defUser);
            }
            this.defUserMap.put(defUser, cnt);
        }
        if (!Strings.isNullOrEmpty(defIp)) {
            int cnt = 1;
            if (this.defIpMap.containsKey(defIp)) {
                cnt += this.defIpMap.get(defIp);
            }
            this.defIpMap.put(defIp, cnt);
        }
        if (!Strings.isNullOrEmpty(defDev)) {
            int cnt = 1;
            if (this.defDevMap.containsKey(defDev)) {
                cnt += this.defDevMap.get(defDev);
            }
            this.defDevMap.put(defDev, cnt);
        }
        if (type != null) {
            if (type == SuperCycleType.power_score) {
                this.powerMap = GameUtility.addIntLongMap(this.powerMap, map);
            } else if (type == SuperCycleType.recruit_score) {
                this.recruitMap = GameUtility.addIntLongMap(this.recruitMap, map);
            } else if (type == SuperCycleType.farm_score) {
                this.farmMap = GameUtility.addIntLongMap(this.farmMap, map);
            } else if (type == SuperCycleType.npc_score) {
                this.npcMap = GameUtility.addIntLongMap(this.npcMap, map);
            } else if (type == SuperCycleType.kill_score) {
                this.killMap = GameUtility.addIntLongMap(this.killMap, map);
            }
        }
    }

}