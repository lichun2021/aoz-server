package com.camelgames.doomsdayserver.bean.newminigame;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "user_unrivaled_challenge")
public class UserUnrivaledChallenge extends UserNewMiniGame {
    private static final long serialVersionUID = -67900857770900200L;
    public static final String EntryTableName = "user_unrivaled_challenge";
    private int talentPoint;
    protected List<Integer> groupRewarded = Lists.newArrayList();

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.talentPoint = rs.getInt("talent_point");
        this.groupRewarded = GameUtility.convertStringToList(rs.getString("group_rewarded"), Integer.class);
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "finished_task", "passed_task", "rewarded_task", "talent_point", "group_rewarded", "tips" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, GameUtility.convertListToString(this.finishedTask), GameUtility.convertListToString(this.passedTask),
                GameUtility.convertListToString(this.rewardedTask), talentPoint, GameUtility.convertListToString(this.groupRewarded), GameUtility.convertListToString(this.tips) };
    }

    public int getTalentPoint() {
        return talentPoint;
    }

    public void setTalentPoint(int talentPoint) {
        this.talentPoint = talentPoint;
    }

    public List<Integer> getGroupRewarded() {
        return groupRewarded;
    }

    public void setGroupRewarded(List<Integer> groupRewarded) {
        this.groupRewarded = groupRewarded;
    }
}
