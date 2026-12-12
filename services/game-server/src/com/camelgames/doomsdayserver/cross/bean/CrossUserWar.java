package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "cross_u_w")
public class CrossUserWar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 6369857089831457275L;

    private long id;
    private long userId;
    private long warId;
    private Map<Integer, Integer> killedSoldierCount = new HashMap<Integer, Integer>();

    transient private Object[] oldColumnValue;

    public static String EntryTableName = "cross_user_war";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        String str = rs.getString("killed_soldier_count");
        if (StringUtils.isBlank(str)) {
            killedSoldierCount = new HashMap<Integer, Integer>();
        } else {
            killedSoldierCount = GameUtility.convertListStringToMap(str);
        }

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "killed_soldier_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, warId, GameUtility.convertIntMapToStr(killedSoldierCount) };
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
        return new String[] { "war_id" };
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
        return new long[] { warId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;

    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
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

    public Map<Integer, Integer> getKilledLevelCount() {
        return Collections.unmodifiableMap(killedSoldierCount);
    }

    public void addKilledSoldier(Map<Integer, Integer> map) {
        if (map == null) {
            return;
        }
        for (Integer gid : map.keySet()) {
            if (!killedSoldierCount.containsKey(gid)) {
                killedSoldierCount.put(gid, map.get(gid));
            } else {
                killedSoldierCount.put(gid, killedSoldierCount.get(gid) + map.get(gid));
            }
        }

    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
