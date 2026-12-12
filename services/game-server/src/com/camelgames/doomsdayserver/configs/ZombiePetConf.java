package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ZombiePetConf extends MessageBase {

    int gid;
    String name;
    List<ZombiePetHealthLevelConf> healthLevelConfs = Lists.newArrayList();
    List<ZombiePetIntimacyLevelConf> intimacyLevelConfs = Lists.newArrayList();
    List<ZombiePetTouchLevelConf> touchLevelConfs = Lists.newArrayList();
    HashMap<Integer,List<ZombiePetCollectConf>> collectGroupConfs = new HashMap<>() ;

	public static class ZombiePetHealthLevelConf extends MessageBase {
        int level;
        int exp;
        String name;
        String newFunction;
        int operation;
        String res;
        List<Integer> effects = Lists.newArrayList();
        List<Integer> displayEffects = Lists.newArrayList();
        String value;
        int fightPower;
        int stage;
        String story;
        String icon;
        List<Integer> openConditon = Lists.newArrayList();
        List<Integer> unlock = Lists.newArrayList();

        List<Integer> skills = Lists.newArrayList(); //本次等级开启的技能和

        Map<Integer, Integer> allOpenSkillMap;
        int awakeStory;

		public ZombiePetHealthLevelConf() {

        }

        public ZombiePetHealthLevelConf(Row row) {
            this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            this.exp = row.getCellByName("exp").getInt();
            this.name = row.getCellByName("name").getString();
            this.newFunction = row.getCellByName("newFunction").getString();
            this.operation = row.getCellByName("operation").getInt();
            this.res = row.getCellByName("res").getString();
            this.effects = GameUtility.convertStringToList(row.getCellByName("effects").getString(), Integer.class);
            this.displayEffects = GameUtility.convertStringToList(row.getCellByName("effectsDisplay").getString(""), Integer.class);
            this.value = row.getCellByName("value").getString();
            this.fightPower = row.getCellByName("fightPower").getInt();
            this.stage = row.getCellByName("stage").getInt();
            this.story = row.getCellByName("story").getString();
            this.icon = row.getCellByName("icon").getString();
            this.openConditon = GameUtility.convertStringToList(row.getCellByName("openCondition").getString(), Integer.class);
            this.unlock = GameUtility.convertStringToList(row.getCellByName("unlock").getString(), Integer.class);
            this.awakeStory = row.getCellByName("awakeStory").getInt();

            this.skills = GameUtility.convertStringToList(row.getCellByName("skills").getString(null), Integer.class);
            for (int i = 0; i < skills.size(); i += 2) {
                int level = ConfUtil.getDataLevel(skills.get(i + 1));
                skills.set(i + 1, level);
            }
        }
        
        public boolean isNewSkill(int gid) {
            for (int i = 0; i < skills.size(); i += 2) {
                if (skills.get(i) == gid && skills.get(i + 1) == 0) {
                    return true;
                }
            }
            return false;
        }

        @MessageField(name = "lv")
        public int getLevel() {
            return level;
        }

        @MessageField(name = "exp")
        public int getExp() {
            return exp;
        }
        
        @MessageField(name = "name")
        public String getName() {
            return name;
        }

        @MessageField(name = "n_f")
        public String getNewFunction() {
            return newFunction;
        }

        @MessageField(name = "op")
        public int getOperation() {
            return operation;
        }
        
        @MessageField(name = "res")
        public String getRes() {
            return res;
        }
        
        public List<Integer> getEffects() {
            return effects;
        }

        @MessageField(name = "effs")
        public List<Integer> getDisplayEffects() {
            return displayEffects;
        }

        @MessageField(name = "va")
        public String getValue(){
            return value;
        }
        
        @MessageField(name = "f_p")
        public int getFightPower(){
            return fightPower;
        }
        
        @MessageField(name = "stage")
        public int getStage() {
            return stage;
        }
        
        @MessageField(name = "story")
        public String getStory() {
            return story;
        }
        
        @MessageField(name = "icon")
        public String getIcon() {
            return icon;
        }
        
        @MessageField(name = "open_con")
        public List<Integer> getOpenConditon() {
			return openConditon;
		}
        
        @MessageField(name = "skill", comments = "健康等级开启的技能，如果为空或者长度为0表示该等级没有开启技能，格式是gid,level,gid,level,.... 其中level如果显示需要做+1处理")
        public List<Integer> getSkills() {
            return skills.size() > 0 ? skills : null;
        }

        public List<Integer> getUnlock(){
        	return unlock;
        }

        public Map<Integer, Integer> getAllOpenSkillMap() {
            return allOpenSkillMap;
        }
        
        @MessageField(name = "aw_s")
        public int getAwakeStory() {
			return awakeStory;
		}


        /**
         * 
         * @param preSkillMap
         *            上一个等级开启的所有的技能map
         */
        public void initSkillMap(Map<Integer, Integer> preSkillMap) {
            allOpenSkillMap = new TreeMap<>();
            if (preSkillMap != null) {
                allOpenSkillMap.putAll(preSkillMap);
            }
            for (int i = 0; i < skills.size(); i += 2) {
                int gid = skills.get(i);
                int level = skills.get(i + 1);
                Integer preLevel = allOpenSkillMap.get(gid);
                Assertion.isTrue(preLevel == null || preLevel < level, "init zombie pet skillmap error! pet level=%d, skillGid=%d, oldLevel=%d, newLevel=%d",
                        this.level, gid, preLevel, level);
                allOpenSkillMap.put(gid, level);
            }
            allOpenSkillMap = Collections.unmodifiableMap(allOpenSkillMap);
        }

    }
    
    //亲密度
    public static class ZombiePetIntimacyLevelConf extends MessageBase {
        int level;
        int exp;
        int totalTechCount;
        String name;
        String newFunction;
        List<Integer> effects = Lists.newArrayList();
        String value;
        int fightPower;
        int stage;
        int healthLvel;
        List<Integer> openConditon = Lists.newArrayList();
        
        public ZombiePetIntimacyLevelConf() {

        }

        public ZombiePetIntimacyLevelConf(Row row) {
            this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            this.exp = row.getCellByName("exp").getInt();
            this.name = row.getCellByName("name").getString();
            this.newFunction = row.getCellByName("newFunction").getString();
            this.effects = GameUtility.convertStringToList(row.getCellByName("effects").getString(), Integer.class);
            this.value = row.getCellByName("value").getString();
            this.fightPower = row.getCellByName("fightPower").getInt();
            this.totalTechCount = row.getCellByName("totalTechCount").getInt();
            this.stage = row.getCellByName("stage").getInt();
            this.healthLvel = ConfUtil.getDataLevel(row.getCellByName("healthLvel").getInt());
            this.openConditon = GameUtility.convertStringToList(row.getCellByName("openCondition").getString(), Integer.class);
        }
        
        @MessageField(name = "lv")
        public int getLevel() {
            return level;
        }

        @MessageField(name = "exp")
        public int getExp() {
            return exp;
        }
        
        @MessageField(name = "name")
        public String getName() {
            return name;
        }

        @MessageField(name = "n_f")
        public String getNewFunction() {
            return newFunction;
        }

        @MessageField(name = "effs")
        public List<Integer> getEffects() {
            return effects;
        }
        
        @MessageField(name = "va")
        public String getValue(){
            return value;
        }
        
        @MessageField(name = "f_p")
        public int getFightPower(){
            return fightPower;
        }
        
        @MessageField(name = "to_t_c")
        public int getTotalTechCount() {
            return totalTechCount;
        }
        
        @MessageField(name = "stage")
        public int getStage() {
            return stage;
        }
        
        @MessageField(name = "hea_lv")
        public int getHealthLvel() {
            return healthLvel;
        }
        
        @MessageField(name = "open_con")
        public List<Integer> getOpenConditon() {
			return openConditon;
		}

    }
    
    
    //亲密度
    public static class ZombiePetTouchLevelConf extends MessageBase {
        int level;

		int touch1Exp;
        String text1;
        String action1;
        String soundEffect1;
        
        int touch2Exp;
        String text2;
        String action2;
        String soundEffect2;
        
        int touch3Exp;
        String text3;
        String action3;
        String soundEffect3;
        
        int touch4Exp;
        String text4;
        String action4;
        String soundEffect4;
        
        int touch5Exp;
        String text5;
        String action5;
        String soundEffect5;
       
        
        public ZombiePetTouchLevelConf() {

        }

        public ZombiePetTouchLevelConf(Row row) {
            this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            this.touch1Exp = row.getCellByName("touch1Exp").getInt();
            this.text1 = row.getCellByName("text1").getString();
            this.action1 = row.getCellByName("action1").getString();
            this.soundEffect1 = row.getCellByName("soundEffect1").getString();
            
            this.touch2Exp = row.getCellByName("touch2Exp").getInt();
            this.text2 = row.getCellByName("text2").getString();
            this.action2 = row.getCellByName("action2").getString();
            this.soundEffect2 = row.getCellByName("soundEffect2").getString();
            
            this.touch3Exp = row.getCellByName("touch3Exp").getInt();
            this.text3 = row.getCellByName("text3").getString();
            this.action3 = row.getCellByName("action3").getString();
            this.soundEffect3 = row.getCellByName("soundEffect3").getString();
            
            this.touch4Exp = row.getCellByName("touch4Exp").getInt();
            this.text4 = row.getCellByName("text4").getString();
            this.action4 = row.getCellByName("action4").getString();
            this.soundEffect4 = row.getCellByName("soundEffect4").getString();
            
            this.touch5Exp = row.getCellByName("touch5Exp").getInt();
            this.text5 = row.getCellByName("text5").getString();
            this.action5 = row.getCellByName("action5").getString();
            this.soundEffect5 = row.getCellByName("soundEffect5").getString();
           
        }
        
        @MessageField(name = "lv")
        public int getLevel() {
            return level;
        }

        @MessageField(name = "t1_exp")
        public int getTouch1Exp() {
			return touch1Exp;
		}

        @MessageField(name = "text1")
		public String getText1() {
			return text1;
		}

        @MessageField(name = "action1")
		public String getAction1() {
			return action1;
		}

        @MessageField(name = "so_ef1")
		public String getSoundEffect1() {
			return soundEffect1;
		}
        
    

        @MessageField(name = "t2_exp")
        public int getTouch2Exp() {
			return touch2Exp;
		}

        @MessageField(name = "text2")
		public String getText2() {
			return text2;
		}

        @MessageField(name = "action2")
		public String getAction2() {
			return action2;
		}

        @MessageField(name = "so_ef2")
		public String getSoundEffect2() {
			return soundEffect2;
		}
        
      

        @MessageField(name = "t3_exp")
        public int getTouch3Exp() {
			return touch3Exp;
		}

        @MessageField(name = "text3")
		public String getText3() {
			return text3;
		}

        @MessageField(name = "action3")
		public String getAction3() {
			return action3;
		}

        @MessageField(name = "so_ef3")
		public String getSoundEffect3() {
			return soundEffect3;
		}
        
       

        @MessageField(name = "t4_exp")
        public int getTouch4Exp() {
			return touch4Exp;
		}

        @MessageField(name = "text4")
		public String getText4() {
			return text4;
		}

        @MessageField(name = "action4")
		public String getAction4() {
			return action4;
		}

        @MessageField(name = "so_ef4")
		public String getSoundEffect4() {
			return soundEffect4;
		}
        
      

        @MessageField(name = "t5_exp")
        public int getTouch5Exp() {
			return touch5Exp;
		}

        @MessageField(name = "text5")
		public String getText5() {
			return text5;
		}

        @MessageField(name = "action5")
		public String getAction5() {
			return action5;
		}

        @MessageField(name = "so_ef5")
		public String getSoundEffect5() {
			return soundEffect5;
		}
        
        
        public int getTouchExpByPos(int pos){
        	if(pos == 1){
        		return touch1Exp;
        	}else if(pos == 2){
        		return touch2Exp;
        	}
        	else if(pos == 3){
        		return touch3Exp;
        	}
        	else if(pos == 4){
        		return touch4Exp;
        	}
        	else if(pos == 5){
        		return touch5Exp;
        	}
        	return 0;
        }

    }
    
    

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.name = row.getCellByName("name").getString();
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }
    
    @MessageField(name = "name")
    public String getName() {
        return name;
    }



    @MessageField(name = "he_lvls")
    public List<ZombiePetHealthLevelConf> getHealthLevelConfs() {
        return healthLevelConfs;
    }
    
    public void addHealthLevelConf(Row row) {
        ZombiePetHealthLevelConf lvlConf = new ZombiePetHealthLevelConf(row);
        ZombiePetHealthLevelConf preConf = healthLevelConfs.size() > 0 ? healthLevelConfs.get(healthLevelConfs.size() - 1) : null;
        lvlConf.initSkillMap(preConf != null ? preConf.getAllOpenSkillMap() : null);
        this.healthLevelConfs.add(lvlConf);
    }

    public ZombiePetHealthLevelConf getHealthLevelConf(int level) {
        for (ZombiePetHealthLevelConf conf : this.healthLevelConfs) {
            if (conf.getLevel() == level)
                return conf;
        }
        return null;
    }
    
    @MessageField(name = "inti_lvls")
    public List<ZombiePetIntimacyLevelConf> getIntimacyLevelConfs() {
        return intimacyLevelConfs;
    }
    
    public void addIntimacyLevelConf(Row row) {
        ZombiePetIntimacyLevelConf lvlConf = new ZombiePetIntimacyLevelConf(row);
        this.intimacyLevelConfs.add(lvlConf);
    }
    
    
    public void addTouchLevelConf(Row row) {
        ZombiePetTouchLevelConf lvlConf = new ZombiePetTouchLevelConf(row);
        this.touchLevelConfs.add(lvlConf);
    }

    public ZombiePetIntimacyLevelConf getIntimacyLevelConf(int level) {
        for (ZombiePetIntimacyLevelConf conf : this.intimacyLevelConfs) {
            if (conf.getLevel() == level)
                return conf;
        }
        return null;
    }
    
    public int getIntimacyMaxLevel() {
    	return this.intimacyLevelConfs.size() - 1;
    }
    
    @MessageField(name = "touch_lvls")
    public List<ZombiePetTouchLevelConf> getTouchLevelConfs() {
		return touchLevelConfs;
	}
    
    public ZombiePetTouchLevelConf getTouchLevelConf(int level) {
        for (ZombiePetTouchLevelConf conf : this.touchLevelConfs) {
            if (conf.getLevel() == level)
                return conf;
        }
        return null;
    }
    
    public HashMap<Integer, List<ZombiePetCollectConf>> getCollectGroupConfs() {
		return collectGroupConfs;
	}

}
