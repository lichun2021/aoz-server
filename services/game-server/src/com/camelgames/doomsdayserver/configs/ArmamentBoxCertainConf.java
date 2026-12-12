package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ArmamentBoxCertainConf extends MessageBase {
	int id;
	int divisor;//除数
    int times;//余数
	int gid;//道具ID
    int level;//等级
    int number;//数量
	int rewardGrade;//奖励档次
    
    public void init(Row row) {
    	this.id = row.getCellByName("id").getInt();
    	this.divisor = row.getCellByName("divisor").getInt();
    	this.times = row.getCellByName("times").getInt();
        gid = row.getCellByName("gid").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        number = ConfUtil.getDataLevel(row.getCellByName("number").getInt());
        this.rewardGrade = row.getCellByName("rewardGrade").getInt();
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
    
    @MessageField(name = "d")
    public int getDivisor() {
		return divisor;
	}

    @MessageField(name = "t")
	public int getTimes() {
		return times;
	}

    @MessageField(name = "id")
    public int getId() {
		return id;
	}

}
