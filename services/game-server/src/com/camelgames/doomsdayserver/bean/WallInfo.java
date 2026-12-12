package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "wall")
public class WallInfo extends BurnableBuilding implements SqlObject {
    private static final long serialVersionUID = -7120254335691776997L;

    /**
     * burnTime 存储的是 开始燃烧 + 燃烧时间. startBurnTime 存储的是 开始燃烧 因为灭火的时候要检查开始燃烧到触发灭火事件
     * 共燃烧掉多少hp.如果剩余hp <= 燃烧hp 则触发随机飞城
     * */
    long userId;
    int level;
    /**
     * 城防傀儡部队 key: gid value: count
     */
    private HashMap<Integer, Integer> puppetMap = new HashMap<Integer, Integer>();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        userId = rs.getLong("user_id");
        level = rs.getInt("level");
        puppetMap = GameUtility.parseTypeCountStringToMap(rs.getString("puppet_map"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "burning", "hp", "start_burn_time", "finish_burn_time", "start_recover_time", "puppet_map", "level", "recovering" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, burning, hp, startBurnTime, finishBurnTime, startRecoverTime, GameUtility.parseTypeCountMapToString(this.puppetMap), level, recovering };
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
    public String getEntryTableName() {
        return "wall_info";
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Map<Integer, Integer> getPuppetMap() {
        return new HashMap<Integer, Integer>(Collections.unmodifiableMap(puppetMap));
    }

    public void removePuppet(int gid, int count) {
        Integer oldCount = puppetMap.get(gid);
        if (oldCount == null || oldCount < count) {
            throw RPCExceptions.unknow();
        }
        if (oldCount - count == 0)
            puppetMap.remove(gid);
        else
            puppetMap.put(gid, oldCount - count);
    }

    public void addPuppets(Map<Integer, Integer> puppets) {
        for (Integer gid : puppets.keySet()) {
            int newCount = 0;
            int count = puppets.get(gid);
            if (puppetMap.containsKey(gid)) {
                newCount = puppetMap.get(gid) + count;
            } else {
                newCount = count;
            }
            puppetMap.put(gid, newCount);
        }
    }

    public void clearPuppet() {
        puppetMap.clear();
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int maxHp() {
        UserInfo user = AccountService.instance.getUserInfo(this.userId);
        return CityService.instance.getUserEffectValue(user, TechEffectType.wallHpLimit);
    }

    public boolean isFullHp() {
        return getHp() == maxHp();
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}