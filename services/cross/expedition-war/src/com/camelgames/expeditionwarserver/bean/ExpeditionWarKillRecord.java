package com.camelgames.expeditionwarserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.IdEnum;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "expedition_war_kill_recrod_")
public class ExpeditionWarKillRecord extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "expedition_war_kill_recrod";

    private long id;
    private long userId;
    private long warId;
    private ExpeditionWarStatus warStatus = ExpeditionWarStatus.Fight1;
    private Map<Long, Integer> atkMap = Maps.newHashMap();// 1.攻击同个玩家城堡多次后，获取的积分递减
    private Map<Long, Integer> defMap = Maps.newHashMap();// 2.自己的城堡防守同个玩家多次后，获取的积分递减

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.warStatus = IdEnum.get(ExpeditionWarStatus.class, rs.getInt("war_status"));
        this.atkMap = JSON.parseObject(rs.getString("atk_map"), new TypeReference<Map<Long, Integer>>() {
        });
        this.defMap = JSON.parseObject(rs.getString("def_map"), new TypeReference<Map<Long, Integer>>() {
        });
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "war_status", "atk_map", "def_map" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, this.warStatus.id(), JSON.toJSONString(this.atkMap), JSON.toJSONString(this.defMap) };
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
    public OwnerType getOwnerType() {
        return OwnerType.None;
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public ExpeditionWarStatus getWarStatus() {
        return warStatus;
    }

    public void setWarStatus(ExpeditionWarStatus warStatus) {
        this.warStatus = warStatus;
    }

    public Map<Long, Integer> getAtkMap() {
        return atkMap;
    }

    public void setAtkMap(Map<Long, Integer> atkMap) {
        this.atkMap = atkMap;
    }

    public Map<Long, Integer> getDefMap() {
        return defMap;
    }

    public void setDefMap(Map<Long, Integer> defMap) {
        this.defMap = defMap;
    }

    public void addAttackUserId(long uid) {
        int num = 1;
        if (this.atkMap.containsKey(uid)) {
            num += this.atkMap.get(uid);
        }
        this.atkMap.put(uid, num);
    }

    public void addDefendUserId(long uid) {
        int num = 1;
        if (this.defMap.containsKey(uid)) {
            num += this.defMap.get(uid);
        }
        this.defMap.put(uid, num);
    }

}
