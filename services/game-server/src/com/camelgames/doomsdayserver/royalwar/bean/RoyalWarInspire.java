package com.camelgames.doomsdayserver.royalwar.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "royal_war_inspire")
public class RoyalWarInspire extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "royal_war_inspire";

    private long id;
    private long warId;
    private long userId;
    private List<Integer> effects;
    private int lastInspireTime; // 用来刷新次数
    private int inspireCount; // 当前阶段强化次数
    private int inspireTotalCount; // 用来判断是否出高级属性
    private RoyalWarStatus status = RoyalWarStatus.Wait1; // 当前状态

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.userId = rs.getLong("user_id");
        this.effects = GameUtility.convertStringToList(rs.getString("effects"), Integer.class);
        this.lastInspireTime = rs.getInt("last_inspire_time");
        this.inspireCount = rs.getInt("inspire_count");
        this.inspireTotalCount = rs.getInt("inspire_total_count");
        this.status = IdEnum.get(RoyalWarStatus.class, rs.getInt("status"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "user_id", "effects", "last_inspire_time", "inspire_count", "inspire_total_count", "status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, warId, userId, GameUtility.convertListToString(effects), lastInspireTime, inspireCount, inspireTotalCount, status.id() };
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
        return new long[] { userId };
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
        return id;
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

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public List<Integer> getEffects() {
        return effects;
    }

    public void setEffects(List<Integer> effects) {
        this.effects = effects;
    }

    public int getLastInspireTime() {
        return lastInspireTime;
    }

    public void setLastInspireTime(int lastInspireTime) {
        this.lastInspireTime = lastInspireTime;
    }

    public int getInspireCount() {
        return inspireCount;
    }

    public void setInspireCount(int inspireCount) {
        this.inspireCount = inspireCount;
    }

    public void inspire() {
        this.inspireCount++;
    }

    public int getEffectLevel() {
        return effects.stream().mapToInt(s -> s).sum();
    }

    public int getInspireTotalCount() {
        return inspireTotalCount;
    }

    public void setInspireTotalCount(int inspireTotalCount) {
        this.inspireTotalCount = inspireTotalCount;
    }

    public RoyalWarStatus getStatus() {
        return status;
    }

    public void setStatus(RoyalWarStatus status) {
        this.status = status;
    }
}
