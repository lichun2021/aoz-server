package com.camelgames.doomsdayserver.bean.activity.user;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

@CacheAnnotation(prefix = "UserSlaughterCarnivalActivity_")
public class UserSlaughterCarnivalActivity extends UserActivityBasic {

    private static final long serialVersionUID = 1l;

    public static final String EntryTableName = "user_slaughter_carnival_activity";

    private long score;
    private long attackScore;
    private long defenceScore;
    /**
     * key: gid
     * 
     * value: count
     */
    private Map<Integer, Integer> woundMap = new TreeMap<Integer, Integer>();
    private Map<Integer, Integer> cureMap = new TreeMap<Integer, Integer>();
    /**
     * key: userId (被攻击的玩家id)
     * 
     * value: count(被攻击次数)
     */
    private Map<Long, Integer> attackRecordMap = new TreeMap<Long, Integer>();
    /*
     * key: ip(被攻击的IP)
     * 
     * value: count(攻击次数)
     */
    private Map<String, Integer> ipMap = Maps.newHashMap();

    /**
     * key: deviceId
     * 
     * value: count
     */
    private Map<String, Integer> deviceMap = Maps.newHashMap();

    private boolean returnWoundSoldier;
    private long returnWoundTime;
    private long cureFinishTime; //治疗结束时间，如果这个数值为0表示没有部队在治疗

    private int userCityLevel; //进入活动时候的玩家主城等级
    private int taskLevel; //玩家阶段任务的等级
    private List<Integer> finishTargets = Lists.newArrayList(); //已经完成的任务阶段编号,取值是0，1，2，...

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        score = rs.getLong("score");
        attackScore = rs.getLong("attack_score");
        defenceScore = rs.getLong("defence_score");

        woundMap = GameUtility.parseTypeCountStringToMap(rs.getString("wound_soldier"));
        cureMap = GameUtility.parseTypeCountStringToMap(rs.getString("cure_soldier"));
        returnWoundSoldier = rs.getBoolean("return_wound_soldier");
        returnWoundTime = rs.getLong("return_wound_time");
        cureFinishTime = rs.getLong("cure_finish_time");

        attackRecordMap = new TreeMap<Long, Integer>();
        String tvalue = rs.getString("attack_record");
        if (tvalue != null && tvalue.length() > 0) {
            Map<String, Integer> tmpMap = JsonUtils.fromStringToMap(tvalue);
            if (tmpMap != null) {
                for (Entry<String, Integer> ent : tmpMap.entrySet()) {
                    attackRecordMap.put(Long.parseLong(ent.getKey()), ent.getValue());
                }
            }
        }

        userCityLevel = rs.getInt("user_city_level");
        taskLevel = rs.getInt("task_level");
        finishTargets = GameUtility.convertStringToList(rs.getString("finish_targets"), Integer.class);
        String ipStr = rs.getString("ip_map");
        if (!StringUtil.isNullOrTrimEmpty(ipStr)) {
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
    protected String[] getExtraColumns() {
        return new String[] { "score", "attack_score", "defence_score", "wound_soldier", "cure_soldier", "return_wound_time", "return_wound_soldier",
                "cure_finish_time", "attack_record", "user_city_level", "task_level", "finish_targets", "ip_map", "dev_map" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { score, attackScore, defenceScore, GameUtility.parseTypeCountMapToString(woundMap), GameUtility.parseTypeCountMapToString(cureMap),
                returnWoundTime, returnWoundSoldier, cureFinishTime, JsonUtils.toString(attackRecordMap), userCityLevel, taskLevel,
                GameUtility.convertListToString(finishTargets), JSON.toJSONString(this.ipMap), JSON.toJSONString(this.deviceMap) };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getScore() {
        return score;
    }

    public void setScore(long score) {
        this.score = score;
    }

    public boolean isReturnWoundSoldier() {
        return returnWoundSoldier;
    }

    public void setReturnWoundSoldier(boolean returnWoundSoldier) {
        this.returnWoundSoldier = returnWoundSoldier;
    }

    public void addWounds(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if (GlobalType.isWarrior(ent.getKey())) {
                addWounded(ent.getKey(), ent.getValue());
            } else {
                LoggerService.error("user {} soldier {} is not warrior!", this.userId, ent.getKey());
            }
        }
    }

    public void removeCuredSoldiers() {
        for (Entry<Integer, Integer> ent : this.cureMap.entrySet()) {
            addWounded(ent.getKey(), -ent.getValue());
        }
        cureMap.clear();
        this.cureFinishTime = 0;
    }

    private void addToMap(Map<Integer, Integer> map, int gid, int count) {
        int newCount = count;
        if (map.containsKey(gid)) {
            newCount += map.get(gid);
        }
        if (newCount < 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "user:%d  solider:%d addcount %d, resultCount %d, current solider:%s", this.userId, gid,
                    count, newCount, JsonUtils.toString(map));
        } else if (newCount == 0) {
            map.remove(gid);
        } else {
            map.put(gid, newCount);
        }
    }

    private void addWounded(int gid, int count) {
        addToMap(woundMap, gid, count);
    }

    public Map<Long, Integer> getAttackRecordMap() {
        return attackRecordMap;
    }

    public void addAttackRecord(long defenderId, int count) {
        Integer oldCount = attackRecordMap.get(defenderId);
        attackRecordMap.put(defenderId, count + (oldCount != null ? oldCount.intValue() : 0));
    }

    public boolean hasSoldier() {
        return woundMap.size() > 0;
    }

    public boolean needHint() {
        if (cureMap.size() > 0) {
            return this.cureFinishTime < Time.nowLong();
        } else {
            return woundMap.size() > 0;
        }
    }

    public Map<Integer, Integer> getWoundMap() {
        return woundMap;
    }

    public Map<Integer, Integer> getCureMap() {
        return cureMap;
    }

    public void setCureMap(Map<Integer, Integer> cureMap) {
        this.cureMap.clear();
        this.cureMap.putAll(cureMap);
    }

    public long getCureFinishTime() {
        return cureFinishTime;
    }

    public void setCureFinishTime(long cureFinishTime) {
        this.cureFinishTime = cureFinishTime;
    }

    public int getUserCityLevel() {
        return userCityLevel;
    }

    public void setUserCityLevel(int userCityLevel) {
        this.userCityLevel = userCityLevel;
    }

    public int getTaskLevel() {
        return taskLevel;
    }

    public void setTaskLevel(int taskLevel) {
        this.taskLevel = taskLevel;
    }

    public boolean isFinishTarget(int target) {
        return this.finishTargets.contains(target);
    }

    public void addFinishTarget(int target) {
        this.finishTargets.add(target);
    }

    public long getReturnWoundTime() {
        return returnWoundTime;
    }

    public void setReturnWoundTime(long returnWoundTime) {
        this.returnWoundTime = returnWoundTime;
    }

    public void finishReturn() {
        this.returnWoundSoldier = true;
        this.returnWoundTime = Time.nowLong();
        this.woundMap.clear();
        this.cureMap.clear();
    }

    public long getAttackScore() {
        return attackScore;
    }

    public void setAttackScore(long attackScore) {
        this.attackScore = attackScore;
    }

    public long getDefenceScore() {
        return defenceScore;
    }

    public void setDefenceScore(long defenceScore) {
        this.defenceScore = defenceScore;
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
