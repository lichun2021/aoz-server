package com.camelgames.doomsdayserver.configs;

import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class WorldMissionConf extends MessageBase {
    private int gid;
    private int taskStage;
    private int taskType;


    private String iconGid;
    private double target1;
    private List<Reward> reward1 = Lists.newArrayList();
    private double target2;
    private List<Reward> reward2 = Lists.newArrayList();
    private double target3;
    private List<Reward> reward3 = Lists.newArrayList();
    private double target4;
    private List<Reward> reward4 = Lists.newArrayList();
    private double target5;
    private List<Reward> reward5 = Lists.newArrayList();
    
    private List<TypeCount> rewardConditions = Lists.newArrayList();

    public WorldMissionConf() {

    }

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.taskStage = ConfUtil.getDataLevel(row.getCellByName("taskStage").getInt());
        this.taskType = row.getCellByName("taskType").getInt();
        this.iconGid = row.getCellByName("iconGid").getString();
        String conditionStr = row.getString("rewardCondition");
        if (!StringUtils.isEmpty(conditionStr)) {
            rewardConditions = GameUtility.convertStringToTypeCount(conditionStr);
        }

        this.target1 = row.getCellByName("target1").getLong();
        this.reward1 = ConfUtil.parseRewardStr(row.getCellByName("reward1").getString());
        this.target2 = row.getCellByName("target2").getLong();
        this.reward2 = ConfUtil.parseRewardStr(row.getCellByName("reward2").getString());
        this.target3 = row.getCellByName("target3").getLong();
        this.reward3 = ConfUtil.parseRewardStr(row.getCellByName("reward3").getString());
        this.target4 = row.getCellByName("target4").getLong();
        this.reward4 = ConfUtil.parseRewardStr(row.getCellByName("reward4").getString());
        this.target5 = row.getCellByName("target5").getLong();
        this.reward5 = ConfUtil.parseRewardStr(row.getCellByName("reward5").getString());
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "t")
    public int getTaskType() {
        return taskType;
    }

    @MessageField(name = "icon")
    public String getIconGid() {
        return iconGid;
    }

    public double getTarget1() {
        return target1;
    }

    public List<Reward> getReward1() {
        return reward1;
    }

    public double getTarget2() {
        return target2;
    }

    public List<Reward> getReward2() {
        return reward2;
    }

    public double getTarget3() {
        return target3;
    }

    public List<Reward> getReward3() {
        return reward3;
    }
    
    public double getTarget4() {
        return target4;
    }

    public List<Reward> getReward4() {
        return reward4;
    }
    
    public double getTarget5() {
        return target5;
    }

    public List<Reward> getReward5() {
        return reward5;
    }

    public int getTaskStage() {
        return taskStage;
    }

//    @MessageField(name = "ru_t")
//    public int getRewardUserType() {
//        return rewardUserType;
//    }
//
//    @MessageField(name = "ru_v")
//    public int getRewardUserValue() {
//        return rewardUserValue;
//    }
    
    @MessageField(name = "rew_condi")
    public List<TypeCount> getRewardConditions(){
        return rewardConditions;
    }
}
