package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;

public class HeroRecruitConf {
    int id;
    Reward reward;
    int grade;
    int commonWeight;
    int seniorWeight;
    int commonCount;
    int seniorCount;
    boolean isTS;
    public void init(Row row) {
        id = row.getCellByName("id").getInt();
        int gid = row.getCellByName("gid").getInt();
        int level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        int count = row.getCellByName("number").getInt();
        reward = new Reward(gid, level, count);
        grade = row.getCellByName("rewardGrade").getInt();
        commonWeight = row.getCellByName("commonRecruit").getInt();
        seniorWeight = row.getCellByName("seniorRecruit").getInt();
        commonCount = row.getCellByName("commonNumber").getInt();
        seniorCount = row.getCellByName("seniorNumber").getInt();
        isTS = row.getCellByName("isJoin").getInt() == 1;
    }

    public void initSpecialHero(int id, int gid) {
        reward = new Reward(gid, 1);
        commonWeight = seniorWeight = commonCount = seniorCount = 0;
        grade = 0;
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public Reward getReward() {
        return reward;
    }

    public int getGrade() {
        return grade;
    }

    public int getCommonWeight() {
        return commonWeight;
    }

    public int getSeniorWeight() {
        return seniorWeight;
    }

    public int getCommonCount() {
        return commonCount;
    }

    public int getSeniorCount() {
        return seniorCount;
    }
    
    public boolean isTSConf() {
        return isTS;
    }

    public String toDebugMsg(boolean common) {
        int weight = common?commonWeight:seniorWeight;
        int count = common? commonCount: seniorCount;
        return "配置编号:" + id + " 奖励档次:" + grade + " 权重:" + weight + " 需要累积次数:" + count;
    }

}
