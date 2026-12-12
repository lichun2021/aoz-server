package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ZombiePetPlayConf extends MessageBase {
    int gid;
    String scenario;
    String text;
    String nextScenario;
    String operation;
    String name;
    String background;
    String fadeIn;
    String fadeOut;
    String res;
    String action1;
    String soundEffect;
    String narratage;
    int isTransparent;
    int scenarioPoint;
    int stageStory;


	public void init(Row row) {
        gid = row.getInt("gid");
        scenario = row.getString("scenario");
        text = row.getString("text");
        nextScenario = row.getString("nextScenario");
        operation = row.getString("operation");
        name = row.getString("name");
        background = row.getString("background");
        fadeIn = row.getString("fadeIn");
        fadeOut = row.getString("fadeOut");
        res = row.getString("res");
        action1 = row.getString("action");
        soundEffect = row.getString("soundEffect");
        narratage = row.getString("narratage");
        isTransparent = row.getInt("isTransparent");
        scenarioPoint = row.getInt("scenarioPoint");
        stageStory = row.getInt("stageStory");
    }
    
    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "sce")
    public String getScenario() {
        return scenario;
    }

    @MessageField(name = "tex")
    public String getText() {
        return text;
    }

    @MessageField(name = "n_sce")
    public String getNextScenario() {
        return nextScenario;
    }

    @MessageField(name = "op")
    public String getOperation() {
        return operation;
    }

    @MessageField(name = "name")
    public String getName() {
        return name;
    }

    @MessageField(name = "b_g")
    public String getBackground() {
        return background;
    }

    @MessageField(name = "f_i")
    public String getFadeIn() {
        return fadeIn;
    }

    @MessageField(name = "f_o")
    public String getFadeOut() {
        return fadeOut;
    }

    @MessageField(name = "res")
    public String getRes() {
        return res;
    }

    @MessageField(name = "act")
    public String getAction1() {
        return action1;
    }
    
    @MessageField(name = "s_e")
    public String getSoundEffect() {
        return soundEffect;
    }
    
    @MessageField(name = "narr")
    public String getNarratage() {
        return narratage;
    }
    
    @MessageField(name = "isTran")
    public int getIsTransparent() {
		return isTransparent;
	}
    
    @MessageField(name = "sce_p")
    public int getScenarioPoint() {
		return scenarioPoint;
	}

    @MessageField(name = "st_s")
    public int getStageStory() {
		return stageStory;
	}

}
