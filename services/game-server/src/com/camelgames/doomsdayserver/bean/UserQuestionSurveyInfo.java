package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "u_qu_su")
public class UserQuestionSurveyInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 968977432116517619L;
    long userId;
    long activityId;
    List<Integer> questionIds;
    int rightCount;
    int lastRefreshTime;
    int questionIndex;
    transient private Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getInt("user_id");
        activityId = rs.getLong("activity_id");
        questionIds = GameUtility.splitAsIntegerList(rs.getString("question_ids"), ",");
        lastRefreshTime = rs.getInt("last_refresh_time");
        questionIndex = rs.getInt("question_index");
        rightCount = rs.getInt("right_count");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "activity_id", "question_ids", "last_refresh_time", "question_index", "right_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, activityId, GameUtility.convertListToString(questionIds), lastRefreshTime, questionIndex, rightCount };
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryTableName() {
        return "user_question";
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public List<Integer> getQuestionIds() {
        return questionIds;
    }

    public void setQuestionIds(List<Integer> questionIds) {
        this.questionIds = questionIds;
    }

    public int getRightCount() {
        return rightCount;
    }

    public void setRightCount(int rightCount) {
        this.rightCount = rightCount;
    }

    public int getLastRefreshTime() {
        return lastRefreshTime;
    }

    public void setLastRefreshTime(int lastRefreshTime) {
        this.lastRefreshTime = lastRefreshTime;
    }

    public int getQuestionIndex() {
        return questionIndex;
    }

    public void setQuestionIndex(int questionIndex) {
        this.questionIndex = questionIndex;
    }

    public int getCurrentQuestionId() {
        return this.getQuestionIds().get(questionIndex);
    }
}
