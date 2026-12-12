package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class TitanEquipSkillsConf extends MessageBase {
    int gid;
	List<TitanEquipSkillsLevelConf> levelConfs = Lists.newArrayList();
	int equipmentGid;
    public static class TitanEquipSkillsLevelConf extends MessageBase {
    	int level;
        int titanType;
        List<Reward> costItem = Lists.newArrayList();
    	int power;
    	int needLv;
    	public List<Float> castData = Lists.newArrayList();
		String preview;

		List<Integer> attributeEffect = Lists.newArrayList();
		public TitanEquipSkillsLevelConf() {
			
		}

    	public TitanEquipSkillsLevelConf(Row row) {
            level =  row.getCellByName("level").getInt() - 1;
            needLv = row.getCellByName("needLv").getInt();
            titanType = row.getCellByName("titanType").getInt();
            power = row.getCellByName("fightPower").getInt(0);
            if(!StringUtil.isNullOrTrimEmpty(row.getCellByName("attributeEffect").getString())) {
            	attributeEffect = GameUtility.convertStringToList(row.getCellByName("attributeEffect").getString(), Integer.class);
            }
            if(!StringUtil.isNullOrTrimEmpty(row.getCellByName("costItem").getString())) {
            	costItem = RewardUtil.from(row.getCellByName("costItem").getString());
            }
            if(!StringUtil.isNullOrTrimEmpty(row.getCellByName("castData").getString())) {
            	castData = GameUtility.convertStringToList(row.getCellByName("castData").getString(), Float.class);
            }
			preview = row.getString("battleSpellPreview");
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
    	
    	@MessageField(name = "need_lv")
    	public int getNeedLv() {
			return needLv;
		}
    	
    	@MessageField(name = "cost_i")
	    public List<Reward> getCostItem() {
			return costItem;
		}
    	
    	@MessageField(name = "cast_data")
	    public List<Float> getCastData() {
			return castData;
		}

		@MessageField(name = "pr")
		public String getPreview() {
			return preview;
		}
	}
    
    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        equipmentGid = row.getCellByName("equipmentGid").getInt();
    }
    
    @MessageField(name = "gid")
    public int getGid() {
		return gid;
	}

    @MessageField(name = "lv_confs")
	public List<TitanEquipSkillsLevelConf> getLevelConfs() {
		return levelConfs;
	}
    
    @MessageField(name = "e_gid")
	public int getEquipGid() {
		return equipmentGid;
	}
    
    public void addLevelConf(Row row) {
    	TitanEquipSkillsLevelConf levelConf = new TitanEquipSkillsLevelConf(row);
    	levelConfs.add(levelConf);
    }
    
    public TitanEquipSkillsLevelConf getMinLevelConf() {
    	return levelConfs.get(0);
    }
    
    public TitanEquipSkillsLevelConf getMaxLevelConf() {
    	return levelConfs.get(levelConfs.size()-1);
    }
    
    public TitanEquipSkillsLevelConf geTitanEquipSkillLevelConf(int level) {
    	for(TitanEquipSkillsLevelConf levelConf : levelConfs) {
    		if(levelConf.getLevel() == level) {
    			return levelConf;
    		}
    	}
    	return null;
    }

}
