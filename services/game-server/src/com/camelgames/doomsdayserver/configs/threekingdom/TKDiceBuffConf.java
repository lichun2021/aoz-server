package com.camelgames.doomsdayserver.configs.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class TKDiceBuffConf extends MessageBase{
    private int gid;
    private int level;
	private int type;
    private int quality;//品质
    private List<Integer> effect = Lists.newArrayList();//效果
    private int weight1;
    private int weight2;
    private String icon;
    
	public void init(Row row) {
    	gid = row.getCellByName("gid").getInt();
    	level = row.getCellByName("level").getInt();
    	type = row.getCellByName("type").getInt();
    	quality = row.getCellByName("quality").getInt();
    	effect = GameUtility.convertStringToList(row.getCellByName("effect").getString(), Integer.class);
    	weight1 = row.getCellByName("weight1").getInt();
    	weight2 = row.getCellByName("weight2").getInt();
    	icon = row.getCellByName("icon").getString();
    }
	
	@MessageField(name = "gid")
	public int getGid() {
		return gid;
	}

	@MessageField(name = "lv")
	public int getLevel() {
		return level;
	}

	@MessageField(name = "type")
	public int getType() {
		return type;
	}

	@MessageField(name = "quality")
	public int getQuality() {
		return quality;
	}

	@MessageField(name = "eff")
	public List<Integer> getEffect() {
		return effect;
	}

	@MessageField(name = "wei1")
	public int getWeight1() {
		return weight1;
	}

	@MessageField(name = "wei2")
	public int getWeight2() {
		return weight2;
	}

	@MessageField(name = "icon")
	public String getIcon() {
		return icon;
	}
   
}
