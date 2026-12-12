package com.camelgames.doomsdayserver.bean.newminigame;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameTalentConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

@CacheAnnotation(prefix = "user_unrivaled_talent")
public class UserUnrivaledTalent extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -67900857770900200L;
    public static final String EntryTableName = "user_unrivaled_talent";
    private long id;
    private long userId;
    private int groupId;
    private Map<Integer, Integer> levels = new HashMap<>();
    private boolean complete;
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.groupId = rs.getInt("group_id");
        this.levels = GameUtility.convertListStringToMap(rs.getString("levels"));
        this.complete = rs.getBoolean("complete");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "group_id", "levels", "complete" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, groupId, GameUtility.convertIntMapToStr(levels), complete };
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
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
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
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
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public Map<Integer, Integer> getLevels() {
        return levels;
    }

    public void setLevels(Map<Integer, Integer> levels) {
        this.levels = levels;
    }

    public boolean isComplete() {
        return complete;
    }

    public void setComplete(boolean complete) {
        this.complete = complete;
    }

    public void checkComplete() {
        boolean complete = true;
        Map<Integer, UnrivaledGameTalentConf> map = ConfigManager.getInstance().getUnrivaledGameTalentConfs().get(groupId);
        for (Entry<Integer, UnrivaledGameTalentConf> entry : map.entrySet()) {
            int id = entry.getKey();
            UnrivaledGameTalentConf conf = entry.getValue();
            if (levels.getOrDefault(id, -1) < conf.getMaxLevel()) {
                complete = false;
                break;
            }
        }
        this.complete = complete;
    }
}
