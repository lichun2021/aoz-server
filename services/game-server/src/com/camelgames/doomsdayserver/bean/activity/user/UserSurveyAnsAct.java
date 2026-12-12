package com.camelgames.doomsdayserver.bean.activity.user;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "UserSurveyAnsAct_")
public class UserSurveyAnsAct extends UserActivityBasic {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "user_survey_ans_act";

    private int questId;
    private int answerId;
    private String answerStr;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.questId = rs.getInt("quest_id");
        this.answerId = rs.getInt("answer_id");
        try {
            this.answerStr = URLDecoder.decode(rs.getString("answerStr"), "utf-8");
        } catch (Exception e) {
        }
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "quest_id", "answer_id", "answer_str" };
    }

    @Override
    protected Object[] getExtraValues() {
        String text = "";
        try {
            text = URLEncoder.encode(this.answerStr, "utf8");
        } catch (Exception e) {

        }
        return new Object[] { this.questId, this.answerId, text };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getQuestId() {
        return questId;
    }

    public void setQuestId(int questId) {
        this.questId = questId;
    }

    public int getAnswerId() {
        return answerId;
    }

    public void setAnswerId(int answerId) {
        this.answerId = answerId;
    }

    public String getAnswerStr() {
        return answerStr;
    }

    public void setAnswerStr(String answerStr) {
        this.answerStr = answerStr;
    }

}
