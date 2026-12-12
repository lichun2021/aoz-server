package com.camelgames.doomsdayserver.configs.newminigame;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;

import java.util.List;

public class UnrivaledGameChallengeConf {
    private int levelId;
    private int chapterId;
    private int sectionId;
    private List<Reward> rewards;
    private List<List<String>> unlock = Lists.newArrayList();

    public void init(Row row) {
        String[] level = row.getString("levelid").split("_");
        this.chapterId = Integer.valueOf(level[0]);
        this.sectionId = Integer.valueOf(level[1]);
        this.levelId = getLevel(chapterId, sectionId);
        this.rewards = ConfUtil.parseRewardStr(row.getString("reward"));
        String[] unlockdata = row.getString("unlockdata").split(";");
        for (String data : unlockdata) {
            List<String> u = Lists.newArrayList();
            String[] d = data.split(",");
            for (String i : d) {
                u.add(i);
            }
            unlock.add(u);
        }
    }

    public int getLevelId() {
        return levelId;
    }

    public int getChapterId() {
        return chapterId;
    }

    public int getSectionId() {
        return sectionId;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public List<List<String>> getUnlock() {
        return unlock;
    }

    public static int getLevel(int chapterId, int sectionId) {
        return (chapterId << 16) | sectionId;
    }

    public static void main(String[] args) {
        System.out.println(getLevel(2,1));
    }
}
