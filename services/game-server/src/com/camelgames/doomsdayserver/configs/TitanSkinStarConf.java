package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class TitanSkinStarConf extends MessageBase {
    
    int titanType;
    List<TitanSkinStarLevelConf> levelConfs = Lists.newArrayList();
    
	public static class TitanSkinStarLevelConf extends MessageBase{
    	int starLv;
    	List<Integer> attributeEffect = Lists.newArrayList();
    	int power;
    	String text;
    	
    	public TitanSkinStarLevelConf() {
    		
    	}
    	
		public TitanSkinStarLevelConf(Row row) {
            starLv = row.getCellByName("starLv").getInt();
            power = row.getCellByName("power").getInt();
            text = row.getCellByName("text").getString();
            if(!StringUtil.isNullOrTrimEmpty(row.getCellByName("attributeEffect").getString())) {
            	attributeEffect = GameUtility.convertStringToList(row.getCellByName("attributeEffect").getString(), Integer.class);
            }
        }
    	@MessageField(name = "s_lv")
    	public int getStarLv() {
    		return starLv;
    	}
    	@MessageField(name = "att_eff")
    	public List<Integer> getAttributeEffect() {
    		return attributeEffect;
    	}
    	
    	@MessageField(name = "power")
    	public int getPower() {
			return power;
		}
    	
    	@MessageField(name = "text")
    	public String getText() {
    		return text;
    	}
    }
	
	public void init(Row row) {
	      this.titanType = row.getCellByName("titanType").getInt();
    }

    @MessageField(name = "t_type")
	public int getTitanType() {
		return titanType;
	}
    
    @MessageField(name = "lv_confs")
    public List<TitanSkinStarLevelConf> getLevelConfs() {
		return levelConfs;
	}
    
    public void addLevelConf(Row row) {
    	TitanSkinStarLevelConf conf = new TitanSkinStarLevelConf(row);
    	levelConfs.add(conf);
    }
    
    public TitanSkinStarLevelConf geTitanSkinStarLevelConf(int level) {
    	for(TitanSkinStarLevelConf levelConf : levelConfs) {
    		if(levelConf.getStarLv() == level) {
    			return levelConf;
    		}
    	}
    	return null;
    }


}
