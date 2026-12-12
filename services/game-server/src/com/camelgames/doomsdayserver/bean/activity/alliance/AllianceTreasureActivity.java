package com.camelgames.doomsdayserver.bean.activity.alliance;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "alliance_treasure_alliance")
public class AllianceTreasureActivity extends EntryObject implements SqlObject {
    
    private static final long serialVersionUID = 2210943320439175322L;
    public static final String EntryTableName = "alliance_treasure_info";
    private transient Object[] oldColumnValue;

    private long id;
    private long activityId;
    private long allianceId;
    private long createTime;
    private int boundTotalMembers;
    private int boundMojoMembers;
    private long basicScore;
    private long totalScore;
    private float totalAmount;
    private int questOne;
    private int questTwo;
    private int maxMembers;
    private int treasureLevel;
    private int buffRewardTime;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.allianceId = rs.getLong("alliance_id");
        this.createTime = rs.getLong("create_time");
        this.boundTotalMembers = rs.getInt("bound_total_members");
        this.boundMojoMembers = rs.getInt("bound_mojo_members");
        this.basicScore = rs.getLong("basic_score");
        this.totalScore = rs.getLong("total_score");
        this.totalAmount = rs.getFloat("total_amount");
        this.questOne = rs.getInt("quest_1");
        this.questTwo = rs.getInt("quest_2");
        this.maxMembers = rs.getInt("max_members");
        this.treasureLevel = rs.getInt("treasure_level");
        this.buffRewardTime = rs.getInt("buff_reward_time");
    }
    
    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }
    
    @Override
    public String[] getEntryColunms() {
        return new String[] {"id", "activity_id", "alliance_id", "create_time",
                "bound_total_members", "bound_mojo_members",
                "basic_score", "total_score", "total_amount", "quest_1", "quest_2",
                "max_members", "treasure_level", "buff_reward_time"};
    }
    
    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {id, activityId, allianceId, createTime,
                boundTotalMembers, boundMojoMembers,
                basicScore, totalScore, totalAmount, questOne, questTwo,
                maxMembers, treasureLevel, buffRewardTime};
    }
    
    
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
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
        return new String[] { "alliance_id" };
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
        return new long[] { allianceId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }
    
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public long getAllianceId() {
        return allianceId;
    }
    
    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }
    
    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }
    
    public long getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(long time) {
        this.createTime = time;
    }
    
    public int getBoundTotalMembers() {
        return boundTotalMembers;
    }
    
    public void setBoundTotalMembers(int boundTotalMembers) {
        this.boundTotalMembers = boundTotalMembers;
    }
    
    public int getBoundMojoMembers() {
        return boundMojoMembers;
    }
    
    public void setBoundMojoMembers(int boundMojoMembers) {
        this.boundMojoMembers = boundMojoMembers;
    }
    
    public long getBasicScore() {
        return basicScore;
    }
    
    public void setBasicScore(long basicScore) {
        this.basicScore = basicScore;
    }
    
    public long getTotalScore() {
        return totalScore;
    }
    
    public void setTotalScore(long totalScore) {
        this.totalScore = totalScore;
    }
    
    public float getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(float amount) {
        this.totalAmount = amount;
    }
    
    public int getQuestOne() {
        return questOne;
    }
    
    public void setQuestOne(int questOne) {
        this.questOne = questOne;
    }
    
    public int getQuestTwo() {
        return questTwo;
    }
    
    public void setQuestTwo(int questTwo) {
        this.questTwo = questTwo;
    }
    
    public int getMaxMembers() {
        return maxMembers;
    }
    
    public void setMaxMembers(int members) {
        this.maxMembers = members;
    }
    
    public int getTreasureLevel() {
        return treasureLevel;
    }
    
    public void setTreasureLevel(int treasureLevel) {
        this.treasureLevel = treasureLevel;
    }

    public int getBuffRewardTime() {
        return buffRewardTime;
    }

    public void setBuffRewardTime(int buffRewardTime) {
        this.buffRewardTime = buffRewardTime;
    }
}
