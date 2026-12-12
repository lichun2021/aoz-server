package com.camelgames.doomsdayserver.configs.threekingdom;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class TKDiceConf extends MessageBase{
    private int gid;
    private int weight;
    private int cost;//开启消耗
    private int fresh;//刷新消耗
    private int freshLimit;//刷新次数限制
    private int privateTime;//私人可见倒计时
    private String icon_res;
    private int dicePoint;//开启后获得个人荣耀
	private int freshPoint;//刷新后获得个人荣耀
    
	public void init(Row row) {
    	gid = row.getCellByName("id").getInt();
    	weight = row.getCellByName("weight").getInt();
    	cost = row.getCellByName("cost").getInt();
    	fresh = row.getCellByName("fresh").getInt();
    	freshLimit = row.getCellByName("fresh_limit").getInt();
    	privateTime = row.getCellByName("private_time").getInt();
    	icon_res = row.getCellByName("icon_res").getString();
    	dicePoint = row.getCellByName("dice_point").getInt();
    	freshPoint = row.getCellByName("fresh_point").getInt();
    	
    }
	
	@MessageField(name = "gid")
	public int getGid() {
		return gid;
	}

	@MessageField(name = "w")
	public int getWeight() {
		return weight;
	}

	@MessageField(name = "c")
	public int getCost() {
		return cost;
	}

	@MessageField(name = "fresh")
	public int getFresh() {
		return fresh;
	}

	@MessageField(name = "f_l")
	public int getFreshLimit() {
		return freshLimit;
	}

	@MessageField(name = "p_t")
	public int getPrivateTime() {
		return privateTime;
	}

	@MessageField(name = "i_r")
	public String getIcon_res() {
		return icon_res;
	}
   
	@MessageField(name = "d_p")
	public int getDicePoint() {
		return dicePoint;
	}

	@MessageField(name = "f_p")
	public int getFreshPoint() {
		return freshPoint;
	}
}
