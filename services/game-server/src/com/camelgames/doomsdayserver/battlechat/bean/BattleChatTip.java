package com.camelgames.doomsdayserver.battlechat.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "BattleChatTip_")
public class BattleChatTip extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1;

    public static final String EntryTableName = "battle_chat_tip";

    private long id;
    private long topicId;
    private long battleId;
    private long userId;
    private int changeNum;
    private long createTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.topicId = rs.getLong("topic_id");
        this.battleId = rs.getLong("battle_id");
        this.userId = rs.getLong("user_id");
        this.changeNum = rs.getInt("change_num");
        this.createTime = rs.getLong("create_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "topic_id", "battle_id", "user_id", "change_num", "create_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.topicId, this.battleId, this.userId, this.changeNum, this.createTime };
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
        return new String[] { "topic_id" };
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
        return new long[] { this.topicId };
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

    public long getTopicId() {
        return topicId;
    }

    public void setTopicId(long topicId) {
        this.topicId = topicId;
    }

    public long getBattleId() {
        return battleId;
    }

    public void setBattleId(long battleId) {
        this.battleId = battleId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getChangeNum() {
        return changeNum;
    }

    public void setChangeNum(int changeNum) {
        this.changeNum = changeNum;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public void addTip() {
        this.changeNum += 1;
    }

    public void clearTip() {
        this.changeNum = 0;
    }

}
