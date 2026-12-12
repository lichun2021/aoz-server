package com.camelgames.doomsdayserver.bean.chat;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "topic_sur_share_")
public class TopicSurvivalShare extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -1365494393629896471L;

    public static final String EntryTableName = "topic_survival_share";
    private long id;
    /**
     * 堡垒录像分享
     */
    private long survivalWarId;
    private String survivalAlli = "";
    private long survivalSeason;
    private long survivalLoop;
    private int survivalRank;

    protected transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.survivalWarId = rs.getLong("sur_w");
        this.survivalAlli = rs.getString("sur_a");
        this.survivalSeason = rs.getLong("sur_s");
        this.survivalLoop = rs.getLong("sur_l");
        this.survivalRank = rs.getInt("sur_r");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "sur_w", "sur_a", "sur_s", "sur_l", "sur_r" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.survivalWarId, this.survivalAlli, this.survivalSeason, this.survivalLoop, this.survivalRank };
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
        return new String[] { "id" };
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
        return new long[] { this.id };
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

    public long getSurvivalWarId() {
        return survivalWarId;
    }

    public void setSurvivalWarId(long survivalWarId) {
        this.survivalWarId = survivalWarId;
    }

    public String getSurvivalAlli() {
        return survivalAlli;
    }

    public void setSurvivalAlli(String survivalAlli) {
        this.survivalAlli = survivalAlli;
    }

    public long getSurvivalSeason() {
        return survivalSeason;
    }

    public void setSurvivalSeason(long survivalSeason) {
        this.survivalSeason = survivalSeason;
    }

    public long getSurvivalLoop() {
        return survivalLoop;
    }

    public void setSurvivalLoop(long survivalLoop) {
        this.survivalLoop = survivalLoop;
    }

    public int getSurvivalRank() {
        return survivalRank;
    }

    public void setSurvivalRank(int survivalRank) {
        this.survivalRank = survivalRank;
    }
}
