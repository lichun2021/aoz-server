package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class WorldStageConf extends MessageBase {
    int stage;
    int stageTimeNormal;
    int stageTimeMax;
    Map<Integer, Integer> effectMap = new TreeMap<Integer, Integer>();
    String worldStageOpen; 
    List<Reward> worldStageReward = Lists.newArrayList();
    int rewardLevelLimit;

    public void init(Row row) {
        stage = ConfUtil.getDataLevel(row.getInt("worldStage"));
        stageTimeNormal = row.getInt("stageTime");
        stageTimeMax = row.getInt("stageTimeMax");
        rewardLevelLimit = row.getInt("rewardLevelLimit");
        String buffStr = row.getString("buff", "");
        if (!StringUtils.isEmpty(buffStr)) {
            List<Integer> list = GameUtility.splitAsIntegerList(buffStr.replaceAll(";", ","), ",");
            for (int i = 0; i < list.size(); i += 2) {
                effectMap.put(list.get(i), list.get(i + 1));
            }
        }
        worldStageOpen = row.getString("worldStageOpen");
        String worldStageRewardStr = row.getCellByName("worldStageReward").getString();
        if(worldStageRewardStr != null && !"0".equals(worldStageRewardStr)){
            worldStageReward = ConfUtil.parseRewardStr(worldStageRewardStr);
        }
    }

    @MessageField(name = "effs")
    public List<Integer> getEffects() {
        List<Integer> list = new ArrayList<Integer>();
        for (Entry<Integer, Integer> entry : effectMap.entrySet()) {
            list.add(entry.getKey());
            list.add(entry.getValue());
        }
        return list;
    }

    @MessageField(name = "stage")
    public int getStage() {
        return stage;
    }
    
    @MessageField(name = "stage_open")
    public String getWorldStageOpen(){
        return worldStageOpen;
    }
    
    @MessageField(name = "stage_reward")
    public List<Reward> getWorldStageReward(){
        return worldStageReward;
    }
    
    @MessageField(name = "re_lv_li")
    public int getRewardLevelLimit() {
        return rewardLevelLimit;
    }



    public int getStageTimeNormal() {
        return stageTimeNormal;
    }

    public int getStageTimeMax() {
        return stageTimeMax;
    }

    public Map<Integer, Integer> getEffectMap() {
        return effectMap;
    }


}
