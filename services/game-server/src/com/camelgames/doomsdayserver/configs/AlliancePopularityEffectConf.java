package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AlliancePopularityEffectConf extends MessageBase {

    int gid;
    List<Integer> pickColor;
	List<Integer> pickEffect;

    public void init(Row row) {
    	gid = row.getCellByName("gid").getInt();
    	pickColor = GameUtility.convertStringToList(row.getCellByName("pickColor").getString(), Integer.class);
    	pickEffect = GameUtility.convertStringToList(row.getCellByName("pickEffect").getString(), Integer.class);
    }
    
    @MessageField(name = "gid")
    public int getGid() {
		return gid;
	}

    @MessageField(name = "p_c")
	public List<Integer> getPickColor() {
		return pickColor;
	}

    @MessageField(name = "p_e")
	public List<Integer> getPickEffect() {
		return pickEffect;
	}

}
