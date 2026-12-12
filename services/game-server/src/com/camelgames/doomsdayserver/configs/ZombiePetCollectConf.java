package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ZombiePetCollectConf extends MessageBase {
    int gid;
	int petGid;
	int groupGid;
	int storyGid;
    int scenario1;
    int scenario2;
    int scenario3;
    int scenario4;
    List<Integer> rewards = Lists.newArrayList();
    String storyName;
    int healthLevel;
    int intimacyLevel;
    String scenarioName1;


	public void init(Row row) {
        gid = row.getInt("gid");
        petGid = row.getInt("petGid");
        groupGid = row.getInt("groupGid");
        storyGid = row.getInt("storyGid");
        scenario1 = row.getInt("scenario1");
        scenario2 = row.getInt("scenario2");
        scenario3 = row.getInt("scenario3");
        scenario4 = row.getInt("scenario4");
        rewards = GameUtility.convertStringToList(row.getString("reward"), Integer.class);
        storyName = row.getString("storyName");
        healthLevel = row.getInt("healthLevel");
        intimacyLevel = row.getInt("intimacyLevel");
        scenarioName1 = row.getString("scenarioName1");
    }
    
    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }


    @MessageField(name = "reward")
	public List<Integer> getRewards() {
		return rewards;
	}

    @MessageField(name = "p_gid")
	public int getPetGid() {
		return petGid;
	}
    
    @MessageField(name = "gr_gid")
    public int getGroupGid() {
		return groupGid;
	}
    

    @MessageField(name = "st_gid")
	public int getStoryGid() {
		return storyGid;
	}


    @MessageField(name = "scena1")
	public int getScenario1() {
		return scenario1;
	}
    
    @MessageField(name = "scena2")
   	public int getScenario2() {
   		return scenario2;
   	}
    
    @MessageField(name = "scena3")
   	public int getScenario3() {
   		return scenario3;
   	}
    
    @MessageField(name = "scena4")
   	public int getScenario4() {
   		return scenario4;
   	}

    @MessageField(name = "story_name")
    public String getStoryName() {
		return storyName;
	}

    @MessageField(name = "hea_lv")
    public int getHealthLevel() {
		return healthLevel;
	}

    @MessageField(name = "inti_lv")
	public int getIntimacyLevel() {
		return intimacyLevel;
	}
    
    @MessageField(name = "s_na1")
    public String getScenarioName1() {
		return scenarioName1;
	}

}
