package com.camelgames.doomsdayserver.bean.allibattle;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "alli_b_u")
public class AlliBattleFlagUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "alli_battle_flag_user";

    private long id;
    private long warId;
    private long allianceId;
    private long userId;
    private boolean protect;
    private boolean settle;
    private List<Integer> winerRewards = Lists.newArrayList();
    private List<Integer> loserRewards = Lists.newArrayList();
    private List<Integer> diffRewards = Lists.newArrayList();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.allianceId = rs.getLong("alliance_id");
        this.userId = rs.getLong("user_id");
        this.protect = rs.getBoolean("protect");
        this.settle = rs.getBoolean("settle");
        this.winerRewards = GameUtility.convertStringToList(rs.getString("winer_rewards"), Integer.class);
        this.loserRewards = GameUtility.convertStringToList(rs.getString("loser_rewards"), Integer.class);
        this.diffRewards = GameUtility.convertStringToList(rs.getString("diff_rewards"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "alliance_id", "user_id", "protect", "settle", "winer_rewards", "loser_rewards", "diff_rewards" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.allianceId, this.userId, this.protect, this.settle, GameUtility.convertListToString(this.winerRewards), GameUtility.convertListToString(
                this.loserRewards), GameUtility.convertListToString(this.diffRewards) };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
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
        return new long[] { this.warId };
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

    public long getWarId() {
        return warId;
    }

    public long getUserId() {
        return userId;
    }

    public boolean isProtect() {
        return protect;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setProtect(boolean protect) {
        this.protect = protect;
    }

    public boolean isSettle() {
        return settle;
    }

    public void setSettle(boolean settle) {
        this.settle = settle;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public List<Integer> getWinerRewards() {
        return winerRewards;
    }

    public List<Integer> getLoserRewards() {
        return loserRewards;
    }

    public List<Integer> getDiffRewards() {
        return diffRewards;
    }

    public void setWinerRewards(List<Integer> winerRewards) {
        this.winerRewards = winerRewards;
    }

    public void setLoserRewards(List<Integer> loserRewards) {
        this.loserRewards = loserRewards;
    }

    public void setDiffRewards(List<Integer> diffRewards) {
        this.diffRewards = diffRewards;
    }

}
