package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;
import com.camelgames.doomsdayserver.bean.Reward;

public class AllianceTreasureQuestRewardConf {
    private int questId;
    private int questTypeId;
    private int questPoint;
    private int scoreReward;
    private List<Reward> questRewards;
    
    public AllianceTreasureQuestRewardConf() {}
    
    public AllianceTreasureQuestRewardConf(Row row) {
        questId = row.getCellByName("questID").getInt();
        questTypeId = row.getCellByName("questTypeID").getInt();
        questPoint = row.getCellByName("questPoint").getInt();
        scoreReward = row.getCellByName("scoreReward").getInt();
        questRewards = ConfUtil.parseRewardStr(row.getCellByName("questReward").getString());
        questRewards = Collections.unmodifiableList(questRewards);
    }
    
    public int getLevel() {
        return questId;
    }
    
    public int getQuestTypeId() {
        return questTypeId;
    }
    
    public int getQuestPoint() {
        return questPoint;
    }
    
    public int getScoreReward() {
        return scoreReward;
    }
    
    public List<Reward> getQuestRewards() {
        return questRewards;
    }
}
