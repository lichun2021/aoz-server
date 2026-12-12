package com.camelgames.doomsdayserver.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Armament;
import com.camelgames.doomsdayserver.bean.ArmamentAchievement;
import com.camelgames.doomsdayserver.bean.ArmamentCounter;
import com.camelgames.doomsdayserver.bean.ArmamentSkill;
import com.camelgames.doomsdayserver.bean.ArmamentSlot;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.oplog.OperateArmamentLog;
import com.camelgames.doomsdayserver.configs.ArmamentAchievementConf;
import com.camelgames.doomsdayserver.configs.ArmamentBoxCertainConf;
import com.camelgames.doomsdayserver.configs.ArmamentBoxConf;
import com.camelgames.doomsdayserver.configs.ArmamentDetailsConf;
import com.camelgames.doomsdayserver.configs.ArmamentSkillConf;
import com.camelgames.doomsdayserver.configs.ArmamentSkillConf.ArmamentSkillLevelConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewArmamentCounter;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class ArmamentService {
    public static ArmamentService instance;
    protected GameStorageManager storageManager;

    public ArmamentService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createArmament(Armament armament) {
        this.storageManager.create(armament);
        CommonResponse.addCreateView(armament.getUserId(), ViewService.instance.createArmamentView(armament));
        
        StackTraceElement[] traceElements = new RuntimeException().getStackTrace();
        int threadStep = 6;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < threadStep && i < traceElements.length; ++i) {
            sb.append(traceElements[i].toString());
            sb.append(" ");
        }
        LoggerService.debug("createArmament view, user {}, contextName {}, thread {}, when {}",
                new Object[] { armament.getUserId(), RequestContext.getCurrentContextName(), Thread.currentThread().getId(),
                        sb.toString() });
    }

    public void updateArmament(Armament armament) {
        this.storageManager.update(armament);
        CommonResponse.addUpdateView(armament.getUserId(), ViewService.instance.createArmamentView(armament));
    }
    
    public void deleteArmament(Armament armamament) {
        this.storageManager.delete(armamament);
    }
    
    public void createArmamentAchievement(ArmamentAchievement armamentAchievement) {
        this.storageManager.create(armamentAchievement);
        CommonResponse.addCreateView(armamentAchievement.getUserId(), ViewService.instance.createArmamentAchevementView(armamentAchievement));
    }

    public void updateArmamentAchievement(ArmamentAchievement armamentAchievement) {
        this.storageManager.update(armamentAchievement);
        CommonResponse.addUpdateView(armamentAchievement.getUserId(), ViewService.instance.createArmamentAchevementView(armamentAchievement));
    }
    
    public void deleteArmamentAchievement(ArmamentAchievement armamamentAchievement) {
        this.storageManager.delete(armamamentAchievement);
    }
    
    
    public void createArmamentSlot(ArmamentSlot armamentSlot) {
        this.storageManager.create(armamentSlot);
        CommonResponse.addCreateView(armamentSlot.getUserId(), ViewService.instance.createArmamentSlotView(armamentSlot));
    }

    public void updateArmamentSlot(ArmamentSlot armamentSlot) {
        this.storageManager.update(armamentSlot);
        CommonResponse.addUpdateView(armamentSlot.getUserId(), ViewService.instance.createArmamentSlotView(armamentSlot));
    }
    
    public void deleteArmamentSlot(ArmamentSlot armamamentSlot) {
        this.storageManager.delete(armamamentSlot);
    }
    
    public void createArmamentCounter(ArmamentCounter armamentCounter) {
        this.storageManager.create(armamentCounter);
    }

    public void updateArmamentCounter(ArmamentCounter armamentCounter) {
        this.storageManager.update(armamentCounter);
        CommonResponse.getMessage(armamentCounter.getId()).getCreate().viewArmamentCounter = this.createArmamentCounterView(armamentCounter.getId());
    }
    
    public ArmamentCounter getArmamentCounter(long userId) {
        return this.findById(ArmamentCounter.class, userId);
    }

    public <T extends EntryObject> T findById(Class<T> clazz, long id) {
        return this.storageManager.getCross(clazz, id);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }

    public void createArmamentSkill(ArmamentSkill skill) {
        this.storageManager.create(skill);
        CommonResponse.getMessage(skill.getUserId()).getCreate().add(ViewService.instance.createArmamentSkillView(skill));
        UserInfo userInfo = AccountService.instance.getUserInfo(skill.getUserId());
        if(userInfo != null) {
        	CityService.instance.refreshUserEffects(userInfo);
        }
        UserStatisticService.instance.refreshArmament(skill.getUserId());
    }


    public void updateArmamentSkill(ArmamentSkill skill) {
        this.storageManager.update(skill);
        CommonResponse.getMessage(skill.getUserId()).getUpdate().add(ViewService.instance.createArmamentSkillView(skill));
        UserInfo userInfo = AccountService.instance.getUserInfo(skill.getUserId());
        if(userInfo != null) {
        	CityService.instance.refreshUserEffects(userInfo);
        }
        UserStatisticService.instance.refreshArmament(skill.getUserId());
    }

    public void deleteArmamentSkill(ArmamentSkill skill) {
        this.storageManager.delete(skill);
    }
    
    
    public Armament getArmament(long userId,int gid) {
    	List<Armament> armamentList = getArmaments(userId);
    	Armament armament = null;
    	for(Armament a : armamentList) {
    		if(a.getGid() == gid) {
    			armament = a;
    			break;
    		}
    	}
        return armament;
    }
    
    public List<Armament> getArmamentsByType(long userId, int type) {
    	List<Armament> armaments = getArmaments(userId);
    	List<Armament> typeArmaments = Lists.newArrayList();
    	
    	for(Armament a : armaments) {
    		if(a.getType() == type) {
    			typeArmaments.add(a);
    		}
    	}
    	
    	return typeArmaments;
    }
    
    public List<Armament> getArmaments(long userId){
    	return this.findByOwnerId(Armament.class, userId);
    }
    
    public List<ArmamentAchievement> getArmamentAchievements(long userId){
    	return this.findByOwnerId(ArmamentAchievement.class, userId);
    }
    
    public List<ArmamentSlot> getArmamentSlots(long userId){
    	return this.findByOwnerId(ArmamentSlot.class, userId);
    }

    public ArmamentSkill getArmamentSkillByGid(long userId, int gid) {
        List<ArmamentSkill> list = getArmamentSkills(userId);
        for (ArmamentSkill skill : list) {
            if (skill.getGid() == gid) {
                return skill;
            }
        }
        return null;
    }

    public List<ArmamentSkill> getArmamentSkills(long userId) {
        return this.findByOwnerId(ArmamentSkill.class, userId);
    }
    

    public void onBootstrap() {
    }

    public void processLogin(UserInfo user) {
    	ArmamentCounter counter = getArmamentCounter(user.getId());
    	if(counter == null) {
    		counter = new ArmamentCounter();
    		counter.setId(user.getId());
    		this.createArmamentCounter(counter);
    	}
    	
    	if(counter.getSlotsInit() == 0) {
    		Map<Integer, ArmamentDetailsConf> armamentConfMap = ConfigManager.getInstance().getArmamentDetailsConfMap();
        	for(ArmamentDetailsConf conf : armamentConfMap.values()) {
        		ArmamentSlot slot = getSlotByType(user.getId(), conf.getType());
        		if(slot == null) {
        			slot = new ArmamentSlot();
        			slot.setUserId(user.getId());
        			slot.setType(conf.getType());
        			createArmamentSlot(slot);
        		}
        	}
        	
        	Map<Integer,ArmamentAchievementConf> achievementConfs = ConfigManager.getInstance().getArmamentAchievementConfMap();
        	for(ArmamentAchievementConf achievementConf : achievementConfs.values()) {
        		ArmamentAchievement achievement = getAchievementByGid(user.getId(), achievementConf.getGid());
        		if(achievement == null) {
        			achievement = new ArmamentAchievement();
        			achievement.setUserId(user.getId());
        			achievement.setGid(achievementConf.getGid());
        			achievement.setConditionType(achievementConf.getConditionType());
        			
        			createArmamentAchievement(achievement);
        		}
        	}
        	
        	
        	counter.setSlotsInit(1);
        	this.updateArmamentCounter(counter);
    	}
    	
    	if(counter != null) {
    		if(!Time.isSameMonth(counter.getLastUseBoxTime() * 1000, Time.nowLong())) {
    			counter.setLastUseBoxTime(Time.nowInt());
    			counter.setMonthCount(0);
    			this.updateArmamentCounter(counter);
    		}
    	}
    }
    
	public int getAllArmamentPower(UserInfo user) {
		int power = 0;
		List<ArmamentSkill> skills = getArmamentSkills(user.getId());
		for(ArmamentSkill skill : skills) {
			ArmamentSkillConf conf = ConfigManager.getInstance().getArmamentSkillConfMap().get(skill.getGid());
			ArmamentSkillLevelConf levelConf = conf.getSkillLevelConf(skill.getLevel());
			power += levelConf.getPower();
		}
		return power;
	}

	public void addArmament(long userId, int confGid,boolean checkSlots) {
		ArmamentBoxConf conf = ConfigManager.getInstance().getArmamentBoxConfMap().get(confGid);
		Armament armament = getArmament(userId, conf.getGid());
		ArmamentDetailsConf armamentDetailsConf = ConfigManager.getInstance().getArmamentDetailsConfMap().get(conf.getGid());
		if(armament == null) {
			armament = new Armament();
			armament.setUserId(userId);
			armament.setGid(conf.getGid());
			armament.setType(armamentDetailsConf.getType());
			armament.setRank(armamentDetailsConf.getRank());
			armament.setCount(1);
			createArmament(armament);
			List<Integer> skillList = armamentDetailsConf.getSkills();
			for(Integer gid : skillList) {
				ArmamentSkillConf skillConf = ConfigManager.getInstance().getArmamentSkillConfMap().get(gid);
				ArmamentSkill skill = getArmamentSkillByGid(userId, gid);
				if(skill == null) {
					skill = new ArmamentSkill();
					skill.setGid(gid);
					skill.setUserId(userId);
					skill.setLevel(0);
					skill.setType(skillConf.getType());
					createArmamentSkill(skill);
				}
			}
			LoggerService.debug("addArmament first time userId :{},gid:{}",userId,conf.getGid());
		}else {
			armament.setCount(armament.getCount() + 1);
			updateArmament(armament);
			LoggerService.debug("updateArmament count+1 userId :{},gid:{}",userId,conf.getGid());
		}
		if(checkSlots) {
			checkArmamentSlots(userId);
		}
		
		checkAchievements(userId);
	}
	
	private void checkAchievements(long userId) {
		List<ArmamentAchievement> achievements = getArmamentAchievements(userId);
		for(ArmamentAchievement achievement : achievements) {
			boolean change = false;
			ArmamentAchievementConf conf = ConfigManager.getInstance().getArmamentAchievementConfMap().get(achievement.getGid());
			if(conf.getConditionType() == 1) {//收集类型
				List<Integer> collectGids = conf.getCondition();
				for(Integer gid : collectGids) {
					Armament armament = getArmament(userId, gid);
					if(armament != null && !achievement.getCondition().contains(gid)) {
						change = true;
						achievement.getCondition().add(gid);
						if(collectGids.size() == achievement.getCondition().size()) {
							logOperateArmament(userId, 3, 0, 0, 0, 0, 0, 0, conf.getGid());
						}
					}
				}
				
			}else {//战力类型
				int power = 0;
				List<ArmamentDetailsConf> armamentDetailsConfs = getArmamentDetailsConfsByGroup(conf.getGroupId());
				List<Integer> groupSkillGidList = Lists.newArrayList();
				for(ArmamentDetailsConf dConf : armamentDetailsConfs) {
					List<Integer> skillList = dConf.getSkills();
					for(Integer skillGid : skillList) {
						if(!groupSkillGidList.contains(skillGid)) {
							groupSkillGidList.add(skillGid);
						}
					}
				}
				for(Integer sGid : groupSkillGidList) {
					ArmamentSkill skill = getArmamentSkillByGid(userId, sGid);
					if(skill != null) {
						ArmamentSkillConf skillConf = ConfigManager.getInstance().getArmamentSkillConfMap().get(skill.getGid());
						ArmamentSkillLevelConf levelConf = skillConf.getSkillLevelConf(skill.getLevel());
						if(levelConf != null) {
							power += levelConf.getPower();
//							LoggerService.debug("Armament checkAchievements userid:{},skillGid : {} ,skillLevel:{} ,levelPower:{},afterPower:{}",userId,skill.getGid(),skill.getLevel(),levelConf.getPower(),power);
						}
					}
				}
				if(power > achievement.getPower()) {
					int conditionPower = conf.getCondition().get(0);
					if(achievement.getPower() < conditionPower && power >= conditionPower) {
						logOperateArmament(userId, 3, 0, 0, 0, 0, 0, 0, conf.getGroupId());
					}
					achievement.setPower(power);
					change = true;
				}
			}
			
			if(change) {
				updateArmamentAchievement(achievement);
			}
		}
		
	}

	public void subArmament(long userId,int gid) {
		Armament armament = getArmament(userId, gid);
		if(armament != null && armament.getCount() > 0) {
			armament.setCount(armament.getCount() -1);
			updateArmament(armament);
		}
	}
	
	/**
	 * 检查是否有更好品质的军备自动替换上
	 * @param userId
	 */
	public boolean checkArmamentSlots(long userId) {
		List<ArmamentSlot> slots = getArmamentSlots(userId);
		boolean change = false;
		for(ArmamentSlot slot : slots) {
			Armament armament = getMaxRankArmament(userId, slot.getType());
			if(armament != null) {
				if(slot.getGid() == 0) {
					slot.setGid(armament.getGid());
					armament.setCount(armament.getCount() -1);
					change = true;
				}else {
					ArmamentDetailsConf conf = ConfigManager.getInstance().getArmamentDetailsConfMap().get(slot.getGid());
					if(armament.getRank() > conf.getRank()) {
						addArmament(userId, slot.getGid(), false);
						slot.setGid(armament.getGid());
						armament.setCount(armament.getCount() - 1);
						change = true;
					}
				}
				if(change) {
					updateArmament(armament);
					updateArmamentSlot(slot);
				}
			}
		}
		
		return change;
	}
	
	public Armament getMaxRankArmament(long userId,int type) {
		Armament armament = null;
		List<Armament> armaments = getArmamentsByType(userId, type);
		if(armaments.size() == 0)
			return null;
		int rank = 0;
		for(Armament a :armaments) {
			if(a.getCount() > 0 && a.getRank() > rank) {
				rank = a.getRank();
				armament = a;
			}
		}
		
		return armament;
	}

	public List<ArmamentBoxConf> getArmamentBoxConfsByGrade(int grade){
		Map<Integer,ArmamentBoxConf> confs = ConfigManager.getInstance().getArmamentBoxConfMap();
		List<ArmamentBoxConf> results = Lists.newArrayList();
		for(ArmamentBoxConf conf : confs.values()) {
			if(conf.getRewardGrade() == grade) {
				results.add(conf);
			}
		}
		return results;
	}
	
	public List<ArmamentDetailsConf> getArmamentDetailsConfsByGroup(int group){
		Map<Integer,ArmamentDetailsConf> confs = ConfigManager.getInstance().getArmamentDetailsConfMap();
		List<ArmamentDetailsConf> result = Lists.newArrayList();
		for(ArmamentDetailsConf conf : confs.values()) {
			if(conf.getGroupId() == group) {
				result.add(conf);
			}
		}
		
		return result;
	}
	
	public ArmamentSlot getSlotByType(long userId,int type) {
		List<ArmamentSlot> slots = getArmamentSlots(userId);
		ArmamentSlot slot = null;
		for(ArmamentSlot s : slots) {
			if(s.getType() == type) {
				slot = s;
				break;
			}
		}
		
		return slot;
	}
	
	public ArmamentAchievement getAchievementByGid(long userId,int gid) {
		List<ArmamentAchievement> achievements = getArmamentAchievements(userId);
		ArmamentAchievement achievement = null;
		for(ArmamentAchievement a : achievements) {
			if(a.getGid() == gid) {
				achievement = a;
				break;
			}
		}
		return achievement;
	}


	/**
	 * 升级技能
	 * @param user
	 * @param gid
	 */
	public void upgradeSkill(UserInfo user, int gid) {
		ArmamentSkill skill = getArmamentSkillByGid(user.getId(), gid);
		Assertion.notNull(skill, RPCErrorType.ErrorDataError, "user %d upgrade armament skill %d is null",user.getId(),gid);
		ArmamentSkillConf skillConf = ConfigManager.getInstance().getArmamentSkillConfMap().get(gid);
		int maxLevel = skillConf.getSkillMaxLevel();
		Assertion.isTrue(skill.getLevel() < maxLevel, RPCErrorType.ErrorDataError, "user %d armament skill %d is maxLevel",user.getId(),gid);
		
		ArmamentSkillLevelConf levelConf = skillConf.getSkillLevelConf(skill.getLevel());
		Reward cost = levelConf.getCostItem();
		RewardService.getInstance().pay(user, cost);
		skill.setLevel(skill.getLevel() + 1);
		
		ArmamentService.instance.logOperateArmament(user.getId(), 2, 0, 0, gid, skillConf.getType(), skillConf.getSort(), skill.getLevel(), 0);
		
		updateArmamentSkill(skill);
		
		checkAchievements(user.getId());
	}
	
	public List<Integer> getNextCertainCount(long userId) {
		int count = 0;
		List<Integer> nextCertainList = Lists.newArrayList();
		List<ArmamentBoxCertainConf> certainConfs = ConfigManager.getInstance().getArmamentBoxCertainConfList();
		ArmamentCounter armamentCounter = ArmamentService.instance.getArmamentCounter(userId);
		if(armamentCounter == null) {
			LoggerService.error("user : {} armamentCounter is null",userId);
			return nextCertainList;
		}
		int boxCount = armamentCounter.getArmamentBoxCount();
		int confId = 1;
		for(ArmamentBoxCertainConf certainConf : certainConfs) {
			 if((boxCount +1) % certainConf.getDivisor() <= certainConf.getTimes()) {
				 count = certainConf.getTimes() - (boxCount +1) % certainConf.getDivisor() + 1;
				 confId = certainConf.getId();
				 break;
			 }
		}
		nextCertainList.add(count);
		nextCertainList.add(confId);
		return nextCertainList;
	}

	/**
	 * 只有配置类型是1的技能是加属性的
	 * @param user
	 * @return
	 */
	public Map<Integer, Integer> getSkillEffects(UserInfo user) {
		Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
		List<ArmamentSkill> skills = getArmamentSkills(user.getId());
		for(ArmamentSkill skill : skills) {
			ArmamentSkillConf conf = ConfigManager.getInstance().getArmamentSkillConfMap().get(skill.getGid());
			if(conf != null && conf.getEffectType() == 1) {
				ArmamentSkillLevelConf levelConf = conf.getSkillLevelConf(skill.getLevel());
				if(levelConf != null ) {
					effects = GameUtility.add(effects, GameUtility.convertIntListToMap(levelConf.getEffects()));
				}
			}
		}
    	return effects;
	}
	
	/**
	 * 
	 * @param user
	 * @return
	 */
	public Map<Integer, Integer> getAchievementsEffects(UserInfo user) {
		Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
		List<ArmamentAchievement> achievements = getArmamentAchievements(user.getId());
		for(ArmamentAchievement achievement : achievements) {
			boolean complete = true;
			ArmamentAchievementConf conf = ConfigManager.getInstance().getArmamentAchievementConfMap().get(achievement.getGid());
			if(conf.getConditionType() == 1) {//收集类型
				List<Integer> collectGids = conf.getCondition();
				for(Integer gid : collectGids) {
					if(!achievement.getCondition().contains(gid)) {
						complete = false;
						break;
					}
				}
				
			}else {//战力类型
				int power = 0;
				List<ArmamentDetailsConf> armamentDetailsConfs = getArmamentDetailsConfsByGroup(conf.getGroupId());
				List<Integer> groupSkillGidList = Lists.newArrayList();
				for(ArmamentDetailsConf dConf : armamentDetailsConfs) {
					List<Integer> skillList = dConf.getSkills();
					for(Integer skillGid : skillList) {
						if(!groupSkillGidList.contains(skillGid)) {
							groupSkillGidList.add(skillGid);
						}
					}
				}
				for(Integer sGid : groupSkillGidList) {
					ArmamentSkill skill = getArmamentSkillByGid(user.getId(), sGid);
					if(skill != null) {
						ArmamentSkillConf skillConf = ConfigManager.getInstance().getArmamentSkillConfMap().get(skill.getGid());
						ArmamentSkillLevelConf levelConf = skillConf.getSkillLevelConf(skill.getLevel());
						if(levelConf != null) {
							power += levelConf.getPower();
						}
					}
				}
				if(power < conf.getCondition().get(0)) {
					complete = false;
				}
			}
			
			if(complete) {
				effects = GameUtility.add(effects, GameUtility.convertIntListToMap(conf.getEffect()));
			}
		}
    	return effects;
	}

	/**
	 * gid，lv,gid,lv
	 * @param user
	 * @return
	 */
	public List<Integer> getSkillBattleInfo(long userId){
		List<Integer> skillBattleInfo = Lists.newArrayList();
		List<ArmamentSkill> skills = getArmamentSkills(userId);
		for(ArmamentSkill skill : skills) {
			ArmamentSkillConf conf = ConfigManager.getInstance().getArmamentSkillConfMap().get(skill.getGid());
			if(conf != null && conf.getEffectType() == 2) {
				skillBattleInfo.add(skill.getGid());
				skillBattleInfo.add(skill.getLevel());
			}
		}
		
		return skillBattleInfo;
	}
	/**
	 * 
	 * @param userId
	 * @param operateType //1:抽箱子 2 ：升级技能 3：达成成就 
	 * @param boxGid
	 * @param boxCount
	 * @param skillGid
	 * @param skillType
	 * @param skillSort
	 * @param skillLevel
	 * @param achieveGid
	 */
	public void logOperateArmament(long userId, int operateType, int boxGid, int boxCount, int skillGid,int skillType,int skillSort,int skillLevel,int achieveGid) {
        OperateArmamentLog log = new OperateArmamentLog();
        log.setUserId(userId);
        log.setOperateType(operateType);
        log.setBoxGid(boxGid);
        log.setBoxCount(boxCount);
        log.setSkillGid(skillGid);
        log.setSkillType(skillType);
        log.setSkillSort(skillSort);
        log.setSkillLevel(skillLevel);
        log.setAchieveGid(achieveGid);
        
        this.storageManager.create(log);
    }

	public void addMonthBoxCount(long userId, int count) {
		ArmamentCounter counter = getArmamentCounter(userId);
		counter.setMonthCount(counter.getMonthCount() + count);
		
		if(counter.getMonthCount() >= GlobalConf.instance.getArmamentMonthTimes()) {
			counter.setMonthCount(counter.getMonthCount() - GlobalConf.instance.getArmamentMonthTimes());
			counter.setMonthCanReward(counter.getMonthCanReward() + 1);
		}
		counter.setLastUseBoxTime(Time.nowInt());
		
		updateArmamentCounter(counter);
	}
	
	public ViewArmamentCounter createArmamentCounterView(long userId) {
		ArmamentCounter counter = this.getArmamentCounter(userId);
		if(counter == null) {
			LoggerService.debug("createArmamentCounterView is null userId :{}", userId);
			return null;
		}
		ViewArmamentCounter viewArmamentCounter = new ViewArmamentCounter();
		viewArmamentCounter.monthBoxCount = counter.getMonthCount();
		viewArmamentCounter.canRewardCount = counter.getMonthCanReward();
		
		return viewArmamentCounter;
	}
}
