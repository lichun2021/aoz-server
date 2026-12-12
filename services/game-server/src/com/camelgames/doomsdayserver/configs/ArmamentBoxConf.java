package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ArmamentBoxConf extends MessageBase {
    int gid;
    int level;
	int number;
    int rewardGrade;//奖励档次
    int commonWeight;//普通权重
	int seniorWeight;//高级权重
    
    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        this.rewardGrade = row.getCellByName("rewardGrade").getInt();
        this.commonWeight = row.getCellByName("commonWeight").getInt();
        this.seniorWeight = row.getCellByName("seniorWeight").getInt();
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "lv")
    public int getLevel() {
		return level;
	}

    @MessageField(name = "number")
	public int getNumber() {
		return number;
	}

    @MessageField(name = "r_g")
	public int getRewardGrade() {
		return rewardGrade;
	}

    @MessageField(name = "c_w")
    public int getCommonWeight() {
		return commonWeight;
	}

    @MessageField(name = "s_w")
	public int getSeniorWeight() {
		return seniorWeight;
	}
}
