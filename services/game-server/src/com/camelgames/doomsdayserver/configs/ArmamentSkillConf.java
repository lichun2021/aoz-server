package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ArmamentSkillConf extends MessageBase {
    int gid;
	int type;//类型
	int sort;//排序
	int effectType;//技能类型
	
	List<ArmamentSkillLevelConf> levelConfs = Lists.newArrayList();
	public static class ArmamentSkillLevelConf extends MessageBase {
		public int level;
		public Reward costItem;
		List<Integer> effects = Lists.newArrayList();
		public int power;
		
		@MessageField(name = "lv")
		public int getLevel() {
			return level;
		}
		@MessageField(name = "c_i")
		public Reward getCostItem() {
			return costItem;
		}
		@MessageField(name = "power")
		public int getPower() {
			return power;
		}
		
		@MessageField(name = "effects")
		public List<Integer> getEffects(){
			return effects;
		}
	}
    
    public void init(Row row) {
    	 this.gid = row.getCellByName("gid").getInt();
         this.type = row.getCellByName("type").getInt();
         this.sort = row.getCellByName("sort").getInt();
         this.effectType = row.getCellByName("effectType").getInt();
         
         String costStr = row.getCellByName("costItem").getString();
         List<Integer> levelCostList = GameUtility.convertStringToList(costStr.replace(";", ","), Integer.class);
         int lv = 0;
         for (int index = 0; index < levelCostList.size(); index += 3) {
        	 ArmamentSkillLevelConf lvConf = new ArmamentSkillLevelConf();
            int costGid = levelCostList.get(index);
            int costlv = ConfUtil.getDataLevel(levelCostList.get(index+1));
            int costCount = levelCostList.get(index+2);
            lvConf.level = lv;
            lvConf.costItem = new Reward(costGid,costlv,costCount);
            levelConfs.add(lvConf);
            lv ++;
         }
         String skillsStr = row.getCellByName("skills").getString();
         String[] levelSkills = skillsStr.split(";");
    	 for (int index = 0; index < levelSkills.length; index ++) {
        	 ArmamentSkillLevelConf lvConf = levelConfs.get(index);
        	 lvConf.effects = GameUtility.convertStringToList(levelSkills[index], Integer.class);
          }
         String powerStr = row.getCellByName("power").getString();
         List<Integer> powers = GameUtility.convertStringToList(powerStr.replace(";", ","), Integer.class);
         int lv3 = 0;
         for (int index = 0; index < powers.size(); index ++) {
        	 ArmamentSkillLevelConf lvConf = levelConfs.get(lv3);
        	 lvConf.power = powers.get(index);
             lv3 ++;
          }
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "type")
    public int getType() {
		return type;
	}

    @MessageField(name = "sort")
	public int getSort() {
		return sort;
	}

    @MessageField(name = "lv_confs")
	public List<ArmamentSkillLevelConf> getLevelConfs() {
		return levelConfs;
	}
    
    public ArmamentSkillLevelConf getSkillLevelConf(int lv) {
    	return levelConfs.get(lv);
    }
    
    public int getSkillMaxLevel() {
    	return levelConfs.size() - 1;
    }
    
    @MessageField(name = "e_t")
    public int getEffectType() {
		return effectType;
	}
}
