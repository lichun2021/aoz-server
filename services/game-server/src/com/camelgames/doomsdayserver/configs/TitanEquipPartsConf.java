package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class TitanEquipPartsConf extends MessageBase {
    int gid;
	List<TitanEquipPartsLevelConf> levelConfs = Lists.newArrayList();
	int equipmentGid;
	String text;
	public static class TitanEquipPartsLevelConf extends MessageBase {
    	int level;
        int titanType;
        
        List<Reward> costItem = Lists.newArrayList();
    	int power;
		List<Integer> attributeEffect = Lists.newArrayList();
		public TitanEquipPartsLevelConf() {
			
		}

    	public TitanEquipPartsLevelConf(Row row) {
            level = row.getCellByName("level").getInt();
            titanType = row.getCellByName("titanType").getInt();
            power = row.getCellByName("fightPower").getInt();
            if(!StringUtil.isNullOrTrimEmpty(row.getCellByName("attributeEffect").getString())) {
            	attributeEffect = GameUtility.convertStringToList(row.getCellByName("attributeEffect").getString(), Integer.class);
            }
            if(!StringUtil.isNullOrTrimEmpty(row.getCellByName("costItem").getString())) {
            	costItem = RewardUtil.from(row.getCellByName("costItem").getString());
            }
        }
    	

    	@MessageField(name = "lv")
    	public int getLevel() {
    		return level;
    	}

    	@MessageField(name = "t_type")
    	public int getTitanType() {
    		return titanType;
    	}


    	@MessageField(name = "att_eff")
    	public List<Integer> getAttributeEffect() {
    		return attributeEffect;
    	}
    	@MessageField(name = "power")
    	public int getPower() {
			return power;
		}
    	
    	@MessageField(name = "cost_i")
	    public List<Reward> getCostItem() {
			return costItem;
		}

    }
    
    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.equipmentGid = row.getCellByName("equipmentGid").getInt();
        this.text = row.getCellByName("text").getString("");
    }
    
    @MessageField(name = "gid")
    public int getGid() {
		return gid;
	}

    @MessageField(name = "lv_confs")
	public List<TitanEquipPartsLevelConf> getLevelConfs() {
		return levelConfs;
	}
    
    @MessageField(name = "e_gid")
	public int getEquipGid() {
		return equipmentGid;
	}
    
    @MessageField(name = "text")
    public String getText() {
		return text;
	}
    
    public void addLevelConf(Row row) {
    	TitanEquipPartsLevelConf levelConf = new TitanEquipPartsLevelConf(row);
    	levelConfs.add(levelConf);
    }
    
    public TitanEquipPartsLevelConf getMinLevelConf() {
    	return levelConfs.get(0);
    }
    
    public TitanEquipPartsLevelConf getMaxLevelConf() {
    	return levelConfs.get(levelConfs.size()-1);
    }
    
    public TitanEquipPartsLevelConf geTitanEquipPartsLevelConf(int level) {
    	for(TitanEquipPartsLevelConf levelConf : levelConfs) {
    		if(levelConf.getLevel() == level) {
    			return levelConf;
    		}
    	}
    	return null;
    }

}
