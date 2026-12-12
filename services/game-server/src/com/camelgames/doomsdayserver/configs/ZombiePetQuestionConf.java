package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ZombiePetQuestionConf extends MessageBase {
    int gid;
    String question;
    String answer1;
	String answer2;
	String answer3;
    String rightAnswer;
    int reward;
    int petGid;
    String rightFeedback;
    String wrongFeedback;
    String rightAction;
    String wrongAction;
    String rightSound;
    String wrongSound;


	public void init(Row row) {
        gid = row.getInt("gid");
        question = row.getString("question");
        answer1 = row.getString("answer1");
        answer2 = row.getString("answer2");
        answer3 = row.getString("answer3");
        rightAnswer = row.getString("rightAnswer");
        reward = row.getInt("reward");
        petGid = row.getInt("petGid");
        rightFeedback = row.getString("rightFeedback");
        wrongFeedback = row.getString("wrongFeedback");
        rightAction = row.getString("rightAction");
        wrongAction = row.getString("wrongAction");
        rightSound = row.getString("rightSound");
        wrongSound = row.getString("wrongSound");
    }
    
    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "que")
    public String getQuestion() {
		return question;
	}


    @MessageField(name = "reward")
	public int getReward() {
		return reward;
	}

    @MessageField(name = "p_gid")
	public int getPetGid() {
		return petGid;
	}

    @MessageField(name = "r_fb")
	public String getRightFeedback() {
		return rightFeedback;
	}

    @MessageField(name = "w_fb")
	public String getWrongFeedback() {
		return wrongFeedback;
	}

    @MessageField(name = "r_act")
	public String getRightAction() {
		return rightAction;
	}

    @MessageField(name = "w_act")
	public String getWrongAction() {
		return wrongAction;
	}

    @MessageField(name = "r_sou")
	public String getRightSound() {
		return rightSound;
	}

    @MessageField(name = "w_sou")
	public String getWrongSound() {
		return wrongSound;
	}
    
    @MessageField(name = "ans1")
    public String getAnswer1() {
		return answer1;
	}

    @MessageField(name = "ans2")
	public String getAnswer2() {
		return answer2;
	}

    @MessageField(name = "ans3")
	public String getAnswer3() {
		return answer3;
	}

    
    @MessageField(name = "ri_ans")
	public String getRightAnswer() {
		return rightAnswer;
	}


}
