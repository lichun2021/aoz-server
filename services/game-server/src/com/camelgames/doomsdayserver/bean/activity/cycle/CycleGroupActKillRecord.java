package com.camelgames.doomsdayserver.bean.activity.cycle;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
@CacheAnnotation(prefix = "cgak_record")
public class CycleGroupActKillRecord  extends EntryObject implements SqlObject {


    /**
     * 
     */
    private static final long serialVersionUID = -2403037244256879734L;
    public static final transient String EntryTableName = "cycle_group_act_kill_record";
    private long userId;
    private int cycleNum;    
    private Map<Long, Integer> value = Maps.newHashMap();
    private Map<String, Integer> ipMap = Maps.newHashMap();
    private Map<String, Integer> deviceMap = Maps.newHashMap();

    private transient Object[] oldColumnValue;
   
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.cycleNum = rs.getInt("num");
      
        String tvalue = rs.getString("value");

        if (tvalue != null && tvalue.length() > 0) {
            value = new HashMap<Long, Integer>();
            Map<String, Integer> tmpMap = JsonUtils.fromStringToMap(tvalue);
            if (tmpMap != null) {
                for (Entry<String, Integer> ent : tmpMap.entrySet()) {
                    value.put(Long.parseLong(ent.getKey()), ent.getValue());
                }
            }
        } else {
            value = new HashMap<Long, Integer>();
        }
    
        String ipStr = rs.getString("ip_map");
        if (! StringUtil.isNullOrTrimEmpty(ipStr)) {
            this.ipMap = JSON.parseObject(ipStr, new TypeReference<Map<String, Integer>>() {
            });
        }
        String devStr = rs.getString("dev_map");
        if (!StringUtil.isNullOrTrimEmpty(devStr)) {
            this.deviceMap = JSON.parseObject(devStr, new TypeReference<Map<String, Integer>>() {
            });
        }

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "num", "value", "ip_map", "dev_map" };
    }

    @Override
    public Object[] getEntryColunmValues() {        
        return new Object[] { this.userId, this.cycleNum, JsonUtils.toString(this.value == null ? new HashMap<Integer, Integer>() : this.value),
                JSON.toJSONString(this.ipMap), JSON.toJSONString(this.deviceMap) };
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

    public int getCycleNum() {
        return cycleNum;
    }

    public void setCycleNum(int num) {
        this.cycleNum = num;
    }

    public Map<Long, Integer> getValue() {
        return value;
    }

    public void setValue(Map<Long, Integer> value) {
        this.value = value;
    }
    public void resetValue() {
        this.value = new HashMap<Long, Integer> ();
    }
    public void setValue(Long userId, int count) {
        if (this.value == null) {
            this.value = new HashMap<Long, Integer>();
        }
        this.value.put(userId, count);
    }

    public void addValue(long userId, int count) {
        if (this.value == null) {
            this.value = new HashMap<Long, Integer>();
        }
        if (this.value.containsKey(userId)) {
            this.value.put(userId, this.value.get(userId) + count);
        } else {
            this.value.put(userId, count);
        }
    }

    public int getValue(long userId) {
        if (this.value == null || !this.value.containsKey(userId)) {
            return 0;
        }
        return this.getValue(userId);
    }

    public void addValue(Map<Long, Integer> values) {
        if (this.value == null) {
            this.value = new HashMap<Long, Integer>();
        }
        for (Entry<Long, Integer> ent : values.entrySet()) {
            if (this.value.containsKey(ent.getKey())) {
                int newValue = this.value.get(ent.getKey()) + ent.getValue();
                this.value.put(ent.getKey(), newValue > 0 ? newValue : 0);
            } else {
                this.value.put(ent.getKey(), ent.getValue() > 0 ? ent.getValue() : 0);
            }
        }

    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public Map<String, Integer> getIpMap() {
        return ipMap;
    }

    public void setIpMap(Map<String, Integer> ipMap) {
        this.ipMap = ipMap;
    }

    public Map<String, Integer> getDeviceMap() {
        return deviceMap;
    }

    public void setDeviceMap(Map<String, Integer> deviceMap) {
        this.deviceMap = deviceMap;
    }

    public void addIp(String ip) {
        if (Strings.isNullOrEmpty(ip)) {
            return;
        }
        int cnt = 1;
        if (this.ipMap.containsKey(ip)) {
            cnt += this.ipMap.get(ip);
        }
        this.ipMap.put(ip, cnt);
    }

    public void addDevice(String deviceId) {
        if (Strings.isNullOrEmpty(deviceId)) {
            return;
        }
        int cnt = 1;
        if (this.deviceMap.containsKey(deviceId)) {
            cnt += this.deviceMap.get(deviceId);
        }
        this.deviceMap.put(deviceId, cnt);
    }

}