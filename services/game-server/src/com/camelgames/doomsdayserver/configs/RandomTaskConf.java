package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class RandomTaskConf extends MessageBase {
    int id;
    int type;
    int belongType;
    int targetGid;
    int targetLevel; // 服务器需要的字段
    int targetLevelClient; // 客户端需要的,如果excel中配了0，传nil给客户端,主要是为了用老的文本拼字符串
    int targetCount;
    int guide;
    int difficulty;
    String desc;
    int castleMinimumRating = 22;
    int castleMaxmumRating = 100;
    List<Reward> rewards;

    public RandomTaskConf() {
    }

    public RandomTaskConf(Row row) {
        id = row.getCellByName("taskId").getInt();
        type = row.getCellByName("requireType").getInt();
        belongType = row.getCellByName("belongType").getInt();
        targetGid = row.getCellByName("targetGid").getInt();
        targetLevel = ConfUtil.getDataLevel(row.getCellByName("targetLevel").getInt(0));
        targetLevelClient = row.getCellByName("targetLevel").getInt(0);
        targetCount = row.getCellByName("targetCount").getInt();
        guide = row.getCellByName("guide").getInt();
        difficulty = row.getCellByName("difficulty").getInt();
        desc = row.getCellByName("desc").getString("");
        castleMinimumRating = ConfUtil.getDataLevel(row.getCellByName("castleMinimumRating").getInt());
        castleMaxmumRating = ConfUtil.getDataLevel(row.getCellByName("castleMaxmumRating").getInt(100));
        rewards = new ArrayList<Reward>();
        for (int index = 1; index <= 5; index++) {
            int gid = row.getCellByName("rewardGid" + index).getInt(0);
            if (gid > 0) {
                int level = ConfUtil.getDataLevel(row.getCellByName("rewardLvl" + index).getInt(0));
                int count = row.getCellByName("rewardAmount" + index).getInt(0);
                rewards.add(new Reward(gid, level, count));
            }
        }

    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "gid")
    public int getTargetGid() {
        return targetGid;
    }

    public int getTargetLevel() {
        return targetLevel;
    }

    @MessageField(name = "count")
    public int getTargetCount() {
        return targetCount;
    }

    @MessageField(name = "guide")
    public int getGuide() {
        return guide;
    }

    @MessageField(name = "diff")
    public int getDifficulty() {
        return difficulty;
    }

    public String getDesc() {
        return desc;
    }

    @MessageField(name = "rew")
    public List<Reward> getRewards() {
        return rewards;
    }

    @MessageField(name = "lv")
    public Integer getTargetLevelClient() {
        if (targetLevelClient == 0)
            return null;
        return targetLevelClient;
    }

    public int getCastleMinimumRating() {
        return castleMinimumRating;
    }

    public int getCastleMaxmumRating() {
        return castleMaxmumRating;
    }

}
