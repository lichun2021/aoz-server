package com.camelgames.doomsdayserver.service;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.ZombiePetSkillStatus;
import com.camelgames.doomsdayserver.GameEnums.ZombiePetSkillType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Army;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.ZombiePet;
import com.camelgames.doomsdayserver.bean.ZombiePetExporeReward;
import com.camelgames.doomsdayserver.bean.ZombiePetHospital;
import com.camelgames.doomsdayserver.bean.ZombiePetSkill;
import com.camelgames.doomsdayserver.bean.ZombieTech;
import com.camelgames.doomsdayserver.bean.oplog.OperateZombiePetLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateZombieSoliderLog;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.ZombieGeneConf;
import com.camelgames.doomsdayserver.configs.ZombiePetConf;
import com.camelgames.doomsdayserver.configs.ZombiePetConf.ZombiePetHealthLevelConf;
import com.camelgames.doomsdayserver.configs.ZombiePetConf.ZombiePetIntimacyLevelConf;
import com.camelgames.doomsdayserver.configs.ZombiePetExploreRewardConf;
import com.camelgames.doomsdayserver.configs.ZombiePetSkillLevelConf;
import com.camelgames.doomsdayserver.configs.ZombieTechConf;
import com.camelgames.doomsdayserver.configs.ZombieTechConf.ZombieTechLevelConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseZombiePetSkill;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishZombiePetExploreEvent;
import com.camelgames.doomsdayserver.schedule.FinishZombiePetSkillEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceHelpService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;

public class ZombiePetService {

    public static ZombiePetService instance;
    public GameStorageManager storageManager;

    public ZombiePetService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    public List<ZombiePet> getZombiePets(long userId) {
        List<ZombiePet> zombieList = storageManager.query(ZombiePet.class, userId);
        return zombieList;
    }
    
    public boolean isUnlock(long userId, int gid) {
        if (gid == GlobalType.zombiePet1.id()) {
            // Official 1.3.885 (TLOZ_BattlePart_1/2/3, PetCDUI, ZombiePetParamConf):
            // TLOZ/block accounts (tutIdx 6,8,9,10) do NOT unlock XRescue (zombiePet1) in Area 1 (Lv1..6)
            // or Area 2 (Lv7..12 Titan Plan); baby1 unlocks in Area 3 (tlousMax >= baby1UnlockLevel=13) or cityLv >= 6.
            int tutIdx = AccountExtService.instance != null
                    ? AccountExtService.instance.getUserTutorialIndex(userId) : 0;
            if (tutIdx == 6 || tutIdx == 8 || tutIdx == 9 || tutIdx == 10) {
                com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ZombiePetParamConf paramConf =
                        com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getZombiePetParamConf();
                int unlockStage = (paramConf != null && paramConf.baby1UnlockLevel != null && paramConf.baby1UnlockLevel.intValue() > 0)
                        ? paramConf.baby1UnlockLevel.intValue() : 13;
                int unlockCityLv = (paramConf != null && paramConf.baby1UnlockCityLevel != null && paramConf.baby1UnlockCityLevel.intValue() > 0)
                        ? paramConf.baby1UnlockCityLevel.intValue() : 6;
                int tlousMax = com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getUserTlousMainMaxStage(userId);
                int cityLevel = CityService.instance != null ? CityService.instance.getCityLevel(userId) : 0;
                return tlousMax >= unlockStage || (cityLevel + 1 >= unlockCityLv);
            }
            return true;
        } else {
            List<ZombiePet> pets = this.getZombiePets(userId);
            if (gid == GlobalType.zombiePet2.id()) {
                UserInfo user = AccountService.instance != null ? AccountService.instance.getUserInfo(userId) : null;
                for (ZombiePet p : pets) {
                    if (p.getGid() == GlobalType.zombiePet1.id()) {
                        if (p.getHealthLevel() >= ConfUtil.getDataLevel(GlobalConf.instance.getZombiePet2OpenLevel())) {
                            return true;
                        }
                        return isPetActivated(user, p);
                    }
                }
                return false;
            }
            return false;
        }
    }

    /**
     * AOZ 1.3.885 X拯救计划(转化者2.0): 判断宝宝是否已激活 (status=1).
     * 满足以下任意条件即视为已激活:
     *  - 已有康复/亲密养成等级 (healthLevel > 0 或 intimacyLevel > 0)
     *  - Baby(201326762): 已建生化研究所(16842794) / 主堡>=6级(0-based>=5) / TLOUS主线>=22关
     *  - Saya(201326792): 主堡>=15级(0-based>=14) / TLOUS主线>=34关
     */
    public boolean isPetActivated(UserInfo user, ZombiePet pet) {
        if (pet == null) {
            return false;
        }
        if (pet.getHealthLevel() > 0 || pet.getIntimacyLevel() > 0) {
            return true;
        }
        if (user == null) {
            user = AccountService.instance != null ? AccountService.instance.getUserInfo(pet.getUserId()) : null;
        }
        if (user == null) {
            return false;
        }
        com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ZombiePetParamConf paramConf =
                com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getZombiePetParamConf();
        int cityLevel = CityService.instance != null ? CityService.instance.getCityLevel(user.getId()) : 0;
        int tlousMax = com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getUserTlousMainMaxStage(user.getId());
        if (pet.getGid() == GlobalType.zombiePet1.id()) {
            if (CityService.instance != null && CityService.instance.getBuilding(user, GlobalType.zombiePetBuilding.id()) != null) {
                return true;
            }
            int activeCityLv = (paramConf != null && paramConf.baby1ActiveCityLevel != null) ? paramConf.baby1ActiveCityLevel.intValue() : 6;
            int activeStage = (paramConf != null && paramConf.baby1ActiveLevel != null && paramConf.baby1ActiveLevel.intValue() > 0)
                    ? paramConf.baby1ActiveLevel.intValue() : 22;
            return (cityLevel + 1 >= activeCityLv) || (tlousMax >= activeStage);
        } else if (pet.getGid() == GlobalType.zombiePet2.id()) {
            int activeCityLv = (paramConf != null && paramConf.baby2ActiveCityLevel != null) ? paramConf.baby2ActiveCityLevel.intValue() : 15;
            int activeStage = (paramConf != null && paramConf.baby2ActiveLevel != null && paramConf.baby2ActiveLevel.intValue() > 0)
                    ? paramConf.baby2ActiveLevel.intValue() : 34;
            return (cityLevel + 1 >= activeCityLv) || (tlousMax >= activeStage);
        }
        return false;
    }

    /**
     * AOZ 1.3.885: 未激活宝宝的倒计时结束时间戳(秒), 确保 status=0 时 fi > now 以便主城 PetCDUI 展示 X拯救计划 / X拯救计划II.
     */
    public int getPetActivationFinishTime(UserInfo user, ZombiePet pet) {
        if (pet == null || isPetActivated(user, pet)) {
            return 0;
        }
        com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ZombiePetParamConf paramConf =
                com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getZombiePetParamConf();
        int duration = 86400;
        if (paramConf != null) {
            if (pet.getGid() == GlobalType.zombiePet1.id() && paramConf.baby1UnlockTime != null && paramConf.baby1UnlockTime.intValue() > 0) {
                duration = paramConf.baby1UnlockTime.intValue();
            } else if (pet.getGid() == GlobalType.zombiePet2.id() && paramConf.baby2UnlockTime != null && paramConf.baby2UnlockTime.intValue() > 0) {
                duration = paramConf.baby2UnlockTime.intValue();
            }
        }
        int now = Time.nowInt();
        int base = pet.getLastOperateTime();
        if (base > 0 && base + duration > now) {
            return base + duration;
        }
        return now + duration;
    }

    /**
     * AOZ 1.3.885: 计算单个宝宝的总战力 (康复战力 + 亲密战力 + 潜能部件与战斗技能战力).
     */
    public int calcZombiePetPower(ZombiePet pet) {
        if (pet == null) {
            return 0;
        }
        int totalPower = 0;
        ZombiePetConf conf = ConfigManager.getInstance().getZombiePetConfMap().get(pet.getGid());
        if (conf != null) {
            ZombiePetHealthLevelConf healthConf = conf.getHealthLevelConf(pet.getHealthLevel());
            if (healthConf != null) {
                totalPower += healthConf.getFightPower();
            }
            ZombiePetIntimacyLevelConf intimacyConf = conf.getIntimacyLevelConf(pet.getIntimacyLevel());
            if (intimacyConf != null) {
                totalPower += intimacyConf.getFightPower();
            }
        }
        totalPower += com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getPetPotentialPower(pet.getUserId(), pet.getGid());
        return totalPower;
    }

    /**
     * AOZ 1.3.885 转化者2.0 去掉了旧版手动治疗按钮, 宝宝激活后自动保证康复等级就绪(满级),
     * 以免亲密度/探索/生化科技/Saya技能被旧 healthLevel 门槛阻断. 未激活宝宝绝不修改其 DB 状态.
     */
    public void ensureActivatedPetHealthReady(UserInfo user, ZombiePet pet) {
        if (pet == null || !isPetActivated(user, pet)) {
            return;
        }
        ZombiePetConf conf = ConfigManager.getInstance().getZombiePetConfMap().get(pet.getGid());
        if (conf == null || conf.getHealthLevelConfs() == null || conf.getHealthLevelConfs().isEmpty()) {
            return;
        }
        int maxHealthLv = conf.getHealthLevelConfs().size() - 1;
        if (pet.getHealthLevel() < maxHealthLv) {
            pet.setHealthLevel(maxHealthLv);
            this.updateZombiePet(pet);
        }
    }

    public List<ZombiePetExporeReward> getZombiePetExporeRewards(long userId) {
        List<ZombiePetExporeReward> zombiePetExporeRewards = storageManager.query(ZombiePetExporeReward.class, userId);
        return zombiePetExporeRewards;
    }
    
    public List<ZombiePetExporeReward> getZombiePetExporeRewardsByPetGid(long userId, int petGid){
        List<ZombiePetExporeReward> zombiePetExporeRewards = getZombiePetExporeRewards(userId);
        List<ZombiePetExporeReward> petRewards = Lists.newArrayList();
        for(ZombiePetExporeReward re : zombiePetExporeRewards){
            if(re.getPetGid() == petGid){
                petRewards.add(re);
            }
        }
        return petRewards;
    }
    
    public ZombiePetExporeReward getZombiePetExporeReward(long userId,long id){
        List<ZombiePetExporeReward> zombiePetExporeRewards = getZombiePetExporeRewards(userId);
        for(ZombiePetExporeReward re : zombiePetExporeRewards){
            if(re.getId() == id){
                return re;
            }
        }
        return null;
    }
    
    public void createExporeReward(ZombiePetExporeReward reward) {
        storageManager.create(reward);
    }
    
    public void deleteZombiePetExporeReward(ZombiePetExporeReward reward) {
        storageManager.delete(reward);
    }
    
    public ZombiePet getZombiePet(long userId, int gid){
        List<ZombiePet> zombiePetList = getZombiePets(userId);
        for (ZombiePet zombiePet : zombiePetList) {
            if (zombiePet.getGid() == gid) {
                return zombiePet;
            }
        }
        return null;
    }

    public boolean zombiePetIntimacyMax(long userId) {
        List<ZombiePet> zombiePetList = getZombiePets(userId);
        for (ZombiePet zombiePet : zombiePetList) {
            ZombiePetConf petConf = ConfigManager.getInstance().getZombiePetConfMap().get(zombiePet.getGid());
            if (zombiePet.getIntimacyLevel() < petConf.getIntimacyLevelConfs().size() - 1) {
                return false;
            }
        }
        return true;
    }
    
    public int getZombiePetMaxHealthLevel(long userId){
        int max = 0;
        List<ZombiePet> zombiePetList = getZombiePets(userId);
        for (ZombiePet zombiePet : zombiePetList) {
            if (zombiePet.getHealthLevel() > max) {
                max = zombiePet.getHealthLevel();
            }
        }
        return max;
    }
    
    public void updateZombiePet(ZombiePet zombiePet) {
        storageManager.update(zombiePet);
        CommonResponse.addUpdateView(zombiePet.getUserId(), ViewService.instance.createZombiePetView(zombiePet));
    }
    
    public void deleteZombiePet(ZombiePet zombiePet) {
        storageManager.delete(zombiePet);
    }
    
    public void create(ZombiePet zombiePet) {
        storageManager.create(zombiePet);
        CommonResponse.addCreateView(zombiePet.getUserId(), ViewService.instance.createZombiePetView(zombiePet));
    }
    
    public void createZombiePetHospital(ZombiePetHospital hospital){
        storageManager.create(hospital);
    }
    
    public void updateZombiePetHospital(ZombiePetHospital hospital) {
        storageManager.update(hospital);
    }
    
    public List<ZombiePetHospital> getZombiePetHospitals(long userId) {
        List<ZombiePetHospital> hospitalList = storageManager.query(ZombiePetHospital.class, userId);
        return hospitalList;
    }
    
    public ZombiePetHospital getZombiePetHospital(long userId){
        List<ZombiePetHospital> hospitalList = getZombiePetHospitals(userId);
        if(hospitalList.size() > 0){
            return hospitalList.get(0);
        }
        return null;
    }
    
    public void processLogin(UserInfo user){
        initZombiePet(user);
        initHospital(user);
        findTechByUserId(user.getId());
        
        List<ZombiePet> petList = getZombiePets(user.getId());
        for(ZombiePet pet : petList){
            if(pet.needReset()){
                pet.reset();
                this.updateZombiePet(pet);
            }
            ensureActivatedPetHealthReady(user, pet);
            checkPetExploreStatus(pet);
            checkLightUpGroupReward(pet);
            checkZombiePetSkills(pet);
        }
    }
    
    public void checkZombiePetSkills(ZombiePet pet) {
        ZombiePetHealthLevelConf levelConf = this.getZombiePetHealthLevelConf(pet.getGid(), pet.getHealthLevel());
        if (levelConf != null) {
            for (Entry<Integer, Integer> entry : levelConf.getAllOpenSkillMap().entrySet()) {
                int skillGid = entry.getKey();
                if (!ZombiePetSkillType.isPermanetSkill(skillGid)) {
                    ZombiePetSkill petSkill = this.getZombiePetSkill(pet.getUserId(), pet.getGid(), skillGid);
                    if (petSkill == null) {
                        petSkill = new ZombiePetSkill();
                        petSkill.setGid(skillGid);
                        petSkill.setPetGid(pet.getGid());
                        petSkill.setUserId(pet.getUserId());
                        petSkill.markStateAvailable();
                        this.create(petSkill);
                    } else if (petSkill.inCD() && petSkill.getFinishTime() < Time.nowLong() + 60 * Time.Second) { //避开定时事件的同时操作
                        petSkill.markStateAvailable();
                        this.update(petSkill, false);
                    }
                }
            }
        }
        // AOZ 1.3.885: 确保 Saya 的合并主动技能 50462958 (造物主) 已创建并刷新 CD
        if (pet.getGid() == GlobalType.zombiePet2.id()) {
            int creatorGid = ZombiePetSkillType.Creator.id();
            ZombiePetSkill creatorSkill = this.getZombiePetSkill(pet.getUserId(), pet.getGid(), creatorGid);
            if (creatorSkill == null) {
                creatorSkill = new ZombiePetSkill();
                creatorSkill.setGid(creatorGid);
                creatorSkill.setPetGid(pet.getGid());
                creatorSkill.setUserId(pet.getUserId());
                creatorSkill.markStateAvailable();
                this.create(creatorSkill);
            } else if (creatorSkill.inCD() && creatorSkill.getFinishTime() < Time.nowLong() + 60 * Time.Second) {
                creatorSkill.markStateAvailable();
                this.update(creatorSkill, false);
            }
        }
    }

    /**
     * 点亮收集剧情奖励
     * @param pet
     */
    public void checkLightUpGroupReward(ZombiePet pet) {
		int healthLv = pet.getHealthLevel();
		int intimacyLv = pet.getIntimacyLevel();
		ZombiePetConf petConf = ConfigManager.getInstance().getZombiePetConfMap().get(pet.getGid());
		for(int i = 0; i <= healthLv; i++) {
			ZombiePetHealthLevelConf healthLevelConf = petConf.getHealthLevelConf(i);
			if(healthLevelConf == null)
				continue;
			List<Integer> openConditions = healthLevelConf.getOpenConditon();
			if(openConditions.get(0) != 0) {
				for(Integer group : openConditions) {
					if(!pet.hasGotGroupReward(group) && !pet.canGroupReward(group)) {
						pet.markGroupReward(group, 0);
					}
				}
			}
		}
		ZombiePetHealthLevelConf currHealthLevelConf = petConf.getHealthLevelConf(healthLv);
		List<Integer> unlocks = currHealthLevelConf.getUnlock();
		for(int storyGid : unlocks) {
			if(!pet.getCollectGid().contains(storyGid)) {
				pet.getCollectGid().add(storyGid);
			}
		}
		
		for(int i = 0; i <= intimacyLv; i++) {
			ZombiePetIntimacyLevelConf intimacyLevelConf = petConf.getIntimacyLevelConf(i);
			if(intimacyLevelConf == null)
				continue;
			List<Integer> openConditions = intimacyLevelConf.getOpenConditon();
			if(openConditions.get(0) != 0) {
				for(Integer group : openConditions) {
					if(!pet.hasGotGroupReward(group) && !pet.canGroupReward(group)) {
						pet.markGroupReward(group, 0);
					}
				}
			}
		}
		
		updateZombiePet(pet);
	}

	private void checkPetExploreStatus(ZombiePet pet) {
        
        if(pet.getExploreStatus() == 1 && Time.nowInt() > pet.getExploreEndTime()){
            pet.setExploreStatus(2);//可收获状态
            ZombiePetService.instance.updateZombiePet(pet);
            UserInfo user = AccountService.instance.getUserInfo(pet.getUserId());
            Building building = CityService.instance.getBuilding(user, GlobalType.zombiePetBuilding.id());
            AllianceHelpService.instance.tryRemoveAllianceHelpRequest(building);
            
            LoggerService.debug("checkPetExploreStatus user {} setStatus harvest now {}",pet.getUserId(), Time.nowLong());
        }
        
    }

    private void initHospital(UserInfo user) {
        ZombiePetHospital hospital = getZombiePetHospital(user.getId());
        
        if(hospital == null){
            hospital = new ZombiePetHospital();
            hospital.setUserId(user.getId());
            hospital.setLastUpdateFluidTime(Time.nowInt());
            createZombiePetHospital(hospital);
        }else {
        	Army army = ArmyService.instance.getUserArmy(user.getId());
        	if(army != null && army.getZombieHospitalReset() == 0) {
        		checkZombiepetHospital(user, hospital);
        		army.setZombieHospitalReset(1);
        		ArmyService.instance.update(army);
        	}
		}
    }
    
    private void checkZombiepetHospital(UserInfo user,ZombiePetHospital hospital) {
//		Map<Integer, Integer> normalHospitalMap = CityService.instance.getNormalHospitalMap(user);
    	Map<Integer, Integer> woundMap = ArmyService.instance.getUserArmyWoundeds(user.getId());
    	Map<Integer, Integer> zombieWoundMap = hospital.getWoundedMap();
    	
    	Building build = CityService.instance.getBuilding(user, GlobalType.cityHospital.id());
    	Map<Integer, Integer> productionMap = new HashMap<>();
    	if(build != null && !build.getProduction().isEmpty()) {
			for (BuildingProduction pro : build.getProduction()) {
				productionMap.put(pro.getProductionType(), pro.getProductionCount());
			}
		}
    	
    	Map<Integer, Integer> removeMap = Maps.newHashMap();
    	
    	if(!zombieWoundMap.isEmpty()) {
    		for(Entry<Integer, Integer> entry : zombieWoundMap.entrySet()) {
    			int gid = entry.getKey();
    			if(woundMap.containsKey(entry.getKey())) {
    				int value = woundMap.get(entry.getKey());
    				if(productionMap.containsKey(entry.getKey())) {
    					value = Math.max(0, woundMap.get(entry.getKey()) - productionMap.get(entry.getKey()));
    				}
    				int value2 = Math.min(value,  entry.getValue());
    				removeMap.put(gid, value2);
    			}
    		}
    	}
    	
    	ArmyService.instance.forceRemoveWoundedSoldiers(user, removeMap);
    	LoggerService.debug("checkZombiepetHospital user:{},clear : {}",user.getId(),removeMap);
//		boolean hasDuty = false;
//		
//		if(normalHospitalMap.size() > 0) {
//			for(Entry<Integer, Integer> entry : normalHospitalMap.entrySet()) {
//				if(entry.getValue() < 0) {
//					hasDuty = true;
//					dutyMap.put(entry.getKey(), entry.getValue());
//				}
//			}
//			if(hasDuty) {
//				LoggerService.debug("checkZombiepetHospital user:{},clear : {}",user.getId(),hospital.getWoundedMap());
//			    ZombiePetService.instance.addClearZombieHospitalLog(user.getId(),JsonUtils.toString(hospital.getWoundedMap()));
//				hospital.setWoundedMap(new HashMap<>());
//				ZombiePetService.instance.updateZombiePetHospital(hospital);
//			}
//		}
//		return hasDuty;
	}

    public void addClearZombieHospitalLog(long userId, String desc) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, desc);
            log.setLogName("zombie_hospital_clear");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add addExploreTimeLeftLog  error");
        }
    }

	private void initZombiePet(UserInfo user) {
        Map<Integer, ZombiePetConf> zombiePetConfs = ConfigManager.getInstance().getZombiePetConfMap();
        for(ZombiePetConf zombiePetConf : zombiePetConfs.values()){
            ZombiePet pet = getZombiePet(user.getId(), zombiePetConf.getGid());
            if (pet == null && this.isUnlock(user.getId(), zombiePetConf.getGid())) {
                pet = new ZombiePet();
                pet.setGid(zombiePetConf.getGid());
                pet.setUserId(user.getId());
                pet.setName("");
                create(pet);
            }
        }
    }

    public void onBootstrap() {
        List<ZombiePetSkill> skills = this.storageManager.getDbTool().getList("select * from " + ZombiePetSkill.EntryTableName + " where state=?",
                new Object[] { ZombiePetSkillStatus.inCD.id() }, ZombiePetSkill.class);
        for (ZombiePetSkill skill : skills) {
            ScheduleEventManager.instance.submit(new FinishZombiePetSkillEvent(skill.getUserId(), skill.getPetGid(), skill.getGid(), skill.getFinishTime()));
        }
    }

    /**
     * 免费自动刷新
     */
    public void refreshZombiePetExploreRewards(long userId) {
        long now = Time.nowLong();
        List<ZombiePet> pets = getZombiePets(userId);
        for(ZombiePet pet : pets){
            if(pet.getHealthLevel() < GlobalConf.instance.getZombiePetSearchOpenLevel())
                return;
            if(pet.getLastExploreRewardRefreshTime() + GlobalConf.instance.getZombiePetSearchRefreshTime() > now/Time.Second){
                return;
            }
            pet.setLastExploreRewardRefreshTime((int)(now/1000));
            refreshRewards(userId, pet);
        }
    }
    
    public void refreshRewards(long userId,ZombiePet pet){
        List<ZombiePetExporeReward> oldRewards = getZombiePetExporeRewardsByPetGid(userId, pet.getGid());
        for(ZombiePetExporeReward oldR : oldRewards){
            this.deleteZombiePetExporeReward(oldR);
        }
        boolean special = false;
        ZombiePetExploreRewardConf specialConf = null;
        int lvExploreCount = pet.getLvExploreCount();
        List<ZombiePetExploreRewardConf> confs = ConfigManager.getInstance().getZombiePetExploreConfMap().get(pet.getHealthLevel());
        for(ZombiePetExploreRewardConf conf : confs){
        	if(conf.getNum() > 0 && lvExploreCount < conf.getNum()){
        		special = true;
        		specialConf =  conf;
        	}
        }
        if(special && specialConf != null){
        	ZombiePetExporeReward exploreReward1 = new ZombiePetExporeReward();
            List<Reward> rewards1 = randomRewardsByExploreConf(specialConf);
            exploreReward1.setUserId(userId);
            exploreReward1.setExploreRewards(rewards1);
            exploreReward1.setExploreTime(specialConf.getTime());
            exploreReward1.setPetGid(pet.getGid());
            exploreReward1.setGid(specialConf.getGid());
            exploreReward1.setQuality(specialConf.getQuality());
            
            createExporeReward(exploreReward1);
            
            for(int i = 0;i < 2; i++){
                ZombiePetExploreRewardConf rewardConf = randomExploreRewardConf(pet.getHealthLevel());
                ZombiePetExporeReward exploreReward = new ZombiePetExporeReward();
                List<Reward> rewards = randomRewardsByExploreConf(rewardConf);
                exploreReward.setUserId(userId);
                exploreReward.setExploreRewards(rewards);
                exploreReward.setExploreTime(rewardConf.getTime());
                exploreReward.setPetGid(pet.getGid());
                exploreReward.setGid(rewardConf.getGid());
                exploreReward.setQuality(rewardConf.getQuality());
                
                createExporeReward(exploreReward);
            }
        }else{
        	for(int i = 0;i < 3; i++){
                ZombiePetExploreRewardConf rewardConf = randomExploreRewardConf(pet.getHealthLevel());
                ZombiePetExporeReward exploreReward = new ZombiePetExporeReward();
                List<Reward> rewards = randomRewardsByExploreConf(rewardConf);
                exploreReward.setUserId(userId);
                exploreReward.setExploreRewards(rewards);
                exploreReward.setExploreTime(rewardConf.getTime());
                exploreReward.setPetGid(pet.getGid());
                exploreReward.setGid(rewardConf.getGid());
                exploreReward.setQuality(rewardConf.getQuality());
                
                createExporeReward(exploreReward);
            }
        }
        
        pet.addLevelExploreCount(pet.getHealthLevel());
        
        this.updateZombiePet(pet);
    }
    
    public ZombiePetExploreRewardConf randomExploreRewardConf(int level){
        List<ZombiePetExploreRewardConf> confs = ConfigManager.getInstance().getZombiePetExploreConfMap().get(level);
        RandomElementFactory<ZombiePetExploreRewardConf> randoms = new RandomElementFactory<ZombiePetExploreRewardConf>();
        for(ZombiePetExploreRewardConf conf : confs){
            randoms.add(conf, conf.getWeight());
        }
        
        ZombiePetExploreRewardConf rewardConf = randoms.get();
        
        return rewardConf;
    }
    
    public List<Reward> randomRewardsByExploreConf(ZombiePetExploreRewardConf conf){
        List<Reward> rewards = Lists.newArrayList();
        List<Integer> baseList = conf.getBaseItem();
        List<Integer> list1 = conf.getItem1();
        List<Integer> list2 = conf.getItem2();
        RandomElementFactory<Reward> randoms1 = new RandomElementFactory<Reward>();
        RandomElementFactory<Reward> randoms2 = new RandomElementFactory<Reward>();
        
        List<Reward> baseRewards = Lists.newArrayList();
        
        for (int index = 0; index < baseList.size(); index += 3) {
            Reward reward = new Reward(baseList.get(index), ConfUtil.getDataLevel(baseList.get(index + 1)), baseList.get(index + 2));
            baseRewards.add(reward);
        }
        for (int index = 0; index < list1.size(); index += 4) {
            Reward reward = new Reward(list1.get(index), ConfUtil.getDataLevel(list1.get(index + 1)), list1.get(index + 2));
            int probs = list1.get(index + 3);
            randoms1.add(reward, probs);
        }
        Reward reward1 = randoms1.get();
        for (int index = 0; index < list2.size(); index += 4) {
            Reward reward = new Reward(list2.get(index), ConfUtil.getDataLevel(list2.get(index + 1)), list2.get(index + 2));
            int probs = list2.get(index + 3);
            randoms2.add(reward, probs);
        }
        Reward reward2 = randoms2.get();
        
        rewards.addAll(baseRewards);
        rewards.add(reward1);
        rewards.add(reward2);
        
        return rewards;
    }
    
    
    public void refreshFluid(UserInfo user) {
        
        ZombiePetHospital hospital = getZombiePetHospital(user.getId());
        if(hospital == null)
            return;
        int intiSpeed = GlobalConf.instance.getInitRecoverFluidSpeed() + CityService.instance.getUserEffectValue(user, TechEffectType.ZombieFluidRecoverSpeed);
        
        if(ArmyService.instance.getUserArmyRead(user.getId()) == null){
            return;
        }
        
        Map<Integer, Integer> woundedMap = CityService.instance.getNormalHospitalMapRead(user);
        int woundedPop = WarriorConfManager.getInstance().getWarriorPopulation(woundedMap);
        int zombieHospitalWoundedPop = WarriorConfManager.getInstance().getWarriorPopulation(hospital.getWoundedMap());
        if(zombieHospitalWoundedPop == 0){
            return;
        }
        
        int speed = (int)( intiSpeed * (1 - (woundedPop/CityService.instance.getHospitalCapacity(user)) * 0.5 ));
        
        int count = (Time.nowInt() - hospital.getLastUpdateFluidTime()) * speed;
        
        int max = Math.min(WarriorConfManager.getInstance().calcFluidCost(hospital.getWoundedMap()), GlobalConf.instance.getZombieHospitalFluidMax()+CityService.instance.getUserEffectValue(user, TechEffectType.ZombieHospitalFluid));
        if (count > 0) {
            if (hospital.getFluid() >= max) {
                hospital.setLastUpdateFluidTime(Time.nowInt());
                updateZombiePetHospital(hospital);
            } else {
                count = Math.min(count, max - hospital.getFluid());
                RewardService.getInstance().giveReward(user, GlobalType.zombieHospitalFluid.getId(), count);
            }
        }else{
            LoggerService.debug("user {} zombieHospital speed {}, max {} ,count {},woundedPop {}, normalCapacity {}", user.getId(),speed,max, count, woundedPop , CityService.instance.getHospitalCapacity(user));
        }
    }
    
    
    /**
     * 康幅度效果值
     * @param user
     * @return
     */
    public Map<Integer, Integer> getZombiePetHealthEffect(UserInfo user) {
        Map<Integer, Integer> m = new HashMap<Integer, Integer>();
        List<ZombiePet> zombiePets = getZombiePets(user.getId());
        
        for (ZombiePet pet : zombiePets) {
            ZombiePetConf conf = ConfigManager.getInstance().getZombiePetConfMap().get(pet.getGid());
            ZombiePetHealthLevelConf healthLevelConf = conf.getHealthLevelConf(pet.getHealthLevel());
            List<Integer> effect = healthLevelConf.getEffects();
            for (int i = 0; i < effect.size(); i += 2) {
                int type = effect.get(i);
                int value = effect.get(i + 1);
                Integer oldValue = m.get(type);
                m.put(type, value + (oldValue != null ? oldValue.intValue() : 0));
            }
        }
        return m;
    }
    
    /**
     * 亲密度效果值
     * @param user
     * @return
     */
    public Map<Integer, Integer> getZombiePetIntimacyEffect(UserInfo user) {
        Map<Integer, Integer> m = new HashMap<Integer, Integer>();
        List<ZombiePet> zombiePets = getZombiePets(user.getId());
        
        for (ZombiePet pet : zombiePets) {
            ZombiePetConf conf = ConfigManager.getInstance().getZombiePetConfMap().get(pet.getGid());
            ZombiePetIntimacyLevelConf intimacyLevelConf = conf.getIntimacyLevelConf(pet.getIntimacyLevel());
            List<Integer> effect = intimacyLevelConf.getEffects();
            for (int i = 0; i < effect.size(); i += 2) {
                int type = effect.get(i);
                int value = effect.get(i + 1);
                Integer oldValue = m.get(type);
                m.put(type, value + (oldValue != null ? oldValue.intValue() : 0));
            }
        }
        return m;
    }
    
    public Map<Integer, Integer> getPetSkillEffect(UserInfo user) {
        List<ZombiePet> zombiePets = getZombiePets(user.getId());

        Map<Integer, Integer> effectMap = new HashMap<>();
        for (ZombiePet pet : zombiePets) {
            ZombiePetHealthLevelConf levelConf = this.getZombiePetHealthLevelConf(pet.getGid(), pet.getHealthLevel());
            if (levelConf != null) {
                for (Entry<Integer, Integer> entry : levelConf.getAllOpenSkillMap().entrySet()) {
                    int skillGid = entry.getKey();
                    if (ZombiePetSkillType.isPermanetSkill(skillGid)) {
                        int level = entry.getValue();
                        ZombiePetSkillLevelConf skillLevelConf = this.getZombiePetSkillLevelConf(skillGid, level);
                        if (skillLevelConf != null) {
                            List<Integer> effects = skillLevelConf.getEffects();
                            for (int i = 0; i < effects.size(); i += 2) {
                                GameUtility.add(effectMap, effects.get(i), effects.get(i + 1));
                            }
                        }
                    }
                }
            }
        }
        return effectMap;
    }
    
    
    public void createZombieTech(ZombieTech t) {
        this.storageManager.create(t);
    }

    
    public ZombieTech findTechByUserId(long userId) {
        ZombieTech tech = this.storageManager.getCross(ZombieTech.class, userId);
        if (tech == null) {
            tech = new ZombieTech();
            tech.setUserId(userId);
            ZombiePetService.instance.createZombieTech(tech);
        }
        return tech;
    }

    public List<Integer> getTech(long userId) {
        ZombieTech tech = ZombiePetService.instance.findTechByUserId(userId);
        return GameUtility.convertMapToIntList(tech.getTechs());
    }

    public int getGene(long userId) {
        ZombieTech tech = ZombiePetService.instance.findTechByUserId(userId);
        return tech.getGene();
    }

    public int calcLeftTechPoint(long userId) {
        int totalPoint = 0;

        List<ZombiePet> pets = ZombiePetService.instance.getZombiePets(userId);

        if (pets != null && pets.size() > 0) {
            for (ZombiePet pet : pets) {
                ZombiePetConf conf = ConfigManager.getInstance().getZombiePetConfMap().get(pet.getGid());
                ZombiePetIntimacyLevelConf intimacyConf = conf.getIntimacyLevelConf(pet.getIntimacyLevel());
                totalPoint += intimacyConf.getTotalTechCount();
            }
        }

        ZombieTech tech = findTechByUserId(userId);

        int usedPoint = 0;
        for (Entry<Integer, Integer> ent : tech.getTechs().entrySet())
            usedPoint += ent.getValue() + 1;

        return totalPoint - usedPoint;
    }

    public int calcLeftTechPointWithGene(long userId) {
        int totalPoint = 0;

        List<ZombiePet> pets = ZombiePetService.instance.getZombiePets(userId);

        if (pets != null && pets.size() > 0) {
            for (ZombiePet pet : pets) {
                ZombiePetConf conf = ConfigManager.getInstance().getZombiePetConfMap().get(pet.getGid());
                ZombiePetIntimacyLevelConf intimacyConf = conf.getIntimacyLevelConf(pet.getIntimacyLevel());
                totalPoint += intimacyConf.getTotalTechCount();
            }
        }

        ZombieTech tech = findTechByUserId(userId);

        int usedPoint = 0;
        for (Integer gid : ZombiePetService.instance.getGeneConfSet()) {
            if (gid <= tech.getGene()) {
                usedPoint += 1;
            } else {
                break;
            }
        }

        return totalPoint - usedPoint;
    }

    public Set<Integer> getGeneConfSet() {
        TreeSet<Integer> tree = new TreeSet();
        tree.addAll(ConfigManager.getInstance().getZombieGeneConfMap().keySet());
        return tree;
    }

    /**
     * 获取基因带来的效果值
     *
     * @param user
     * @return
     */
    public Map<Integer, Integer> getGenesEffect(UserInfo user) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        ZombieTech zombieTech = ZombiePetService.instance.storageManager.getCross(ZombieTech.class, user.getId());
        if (zombieTech != null) {
            for (Integer gid : ZombiePetService.instance.getGeneConfSet()) {
                if (gid <= zombieTech.getGene()) {
                    ZombieGeneConf geneConf = ConfigManager.getInstance().getZombieGeneConfMap().get(gid);
                    List<Integer> effects = geneConf.getEffects();
                    int size = effects.size();
                    for (int idx = 0; idx < size; idx += 2) {
                        GameUtility.addAnyValue(map, effects.get(idx), effects.get(idx + 1));
                    }
                } else {
                    break;
                }
            }
        }
        return map;
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo user) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        ZombieTech zombieTech = ZombiePetService.instance.storageManager.getCross(ZombieTech.class, user.getId());
        if (zombieTech != null) {
            for (Entry<Integer, Integer> ent : zombieTech.getTechs().entrySet()) {
                int gid = ent.getKey();
                TypeCount tc = getTypeCountByTech(gid, ent.getValue());
                if (tc != null) {
                    GameUtility.addAnyValue(map, tc.type, tc.count);
                }
            }
        }
        return map;
    }

    public int getTechEffectValue(UserInfo user, TechEffectType type) {
        int count = 0;
        ZombieTech zombieTech = findTechByUserId(user.getId());
        if (zombieTech != null) {
            for (Entry<Integer, Integer> ent : zombieTech.getTechs().entrySet()) {
                int gid = ent.getKey();
                TypeCount tc = getTypeCountByTech(gid, ent.getValue());
                if (tc != null && tc.type == type.id()) {
                    count += tc.count;
                }
            }
        }
        return count;
    }
    
    
    public TypeCount getTypeCountByTech(int gid, int lvl) {
        ZombieTechConf conf = ConfigManager.getInstance().getZombieTechConfMap().get(gid);
        if (conf != null) {
            for (ZombieTechLevelConf lvlConf : conf.getLevelConfs()) {
                if (lvl == lvlConf.getLevel()) {
                    return lvlConf.getTypeCount();
                }
            }
        } else {
            LoggerService.debug("gid :" + gid + " lvl:" + lvl);
        }
        return null;
    }
    
    
    public boolean canUpgradeTech(long userId, int techGid) {
        boolean open = false;

        ZombieTech zombieTech = findTechByUserId(userId);

        ZombieTechConf conf = ConfigManager.getInstance().getZombieTechConfMap().get(techGid);
        Assertion.notNull(conf, "user tech conf %d not exists", techGid);

        if (conf.getPreTechData().size() == 0) {
            open = true;
        } else {
            for (Reward condition : conf.getPreTechData()) {
                if (zombieTech.getTechLevel(condition.getId()) >= condition.getLevel()) {
                    open = true;
                    break;
                }
            }
        }

        return open;
    }

    public void updateZombieTech(ZombieTech zombieTech) {
        storageManager.update(zombieTech);
        //CommonResponse.getUpdate(zombieTech.getUserId()).zombieTech = getTech(zombieTech.getUserId());
        CommonResponse.getUpdate(zombieTech.getUserId()).zombiePetPoints = calcLeftTechPointWithGene(zombieTech.getUserId());
    }

    public void updateZombieGene(ZombieTech zombieTech) {
        storageManager.update(zombieTech);
        CommonResponse.getUpdate(zombieTech.getUserId()).zombieGene = getGene(zombieTech.getUserId());
        CommonResponse.getUpdate(zombieTech.getUserId()).zombiePetPoints = calcLeftTechPointWithGene(zombieTech.getUserId());
    }

    public int getGeneTutorialState(long userId) {
        //获取1号宝宝
        ZombiePet pet = getZombiePet(userId, 201326762);


        if (pet == null) {
            return 0;
        }

        ZombieTech tech = findTechByUserId(userId);

        if (tech.getGeneTutorial() == 2) {
            return 0;
        }

        if (tech.getGeneTutorial() == 0) {
            if (pet.getHealthLevel() >= 7) {
                tech.setGeneTutorial(1);
                updateZombieTech(tech);
                return 1;
            } else {
                tech.setGeneTutorial(2);
                updateZombieTech(tech);
                return 0;
            }
        } else {
            return tech.getGeneTutorial();
        }


    }

    public int getGenePower(long userId) {
        int power = 0;
        ZombieTech tech = findTechByUserId(userId);

        for (Integer gid : ZombiePetService.instance.getGeneConfSet()) {
            if (gid <= tech.getGene()) {
                ZombieGeneConf conf = ConfigManager.getInstance().getZombieGeneConfMap().get(gid);
                power += conf.getPower();
            } else {
                break;
            }
        }

        return power;
    }

    /**
     * 所有效果值 （康复度 亲密度 科技）
     *
     * @param user
     * @return
     */
    public Map<Integer, Integer> getZombiePetAllEffects(UserInfo user) {
        Map<Integer, Integer> m = new HashMap<Integer, Integer>();
        Map<Integer, Integer> healthEffects = getZombiePetHealthEffect(user);
        Map<Integer, Integer> intimacyEffects = getZombiePetIntimacyEffect(user);
        //Map<Integer, Integer> techEffects = getTechEffectMap(user);
        Map<Integer, Integer> petSkillEffects = getPetSkillEffect(user);
        Map<Integer, Integer> geneEffects = getGenesEffect(user);
        Map<Integer, Integer> potentialEffects = com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getUserZombiePetPotentialEffects(user.getId());

        m = GameUtility.add(healthEffects, intimacyEffects);
        //m = GameUtility.add(m, techEffects);
        m = GameUtility.add(m, geneEffects);
        m = GameUtility.add(m, petSkillEffects);
        m = GameUtility.add(m, potentialEffects);
        return m;
    }
    
    
    public int getZombieHospitalFluid(UserInfo user){
        ZombiePetHospital hospital = ZombiePetService.instance.getZombiePetHospital(user.getId());
        return hospital == null ? 0 : hospital.getFluid(); 
    }
    
    
    public void resetZombieTech(UserInfo user) {
        ZombieTech zombieTech = findTechByUserId(user.getId());

        Assertion.isTrue(zombieTech.getTechs().size() != 0, RPCErrorType.ErrorDataError, "user %d can't reset zombie tech, current tech %s", user.getId(), JSON.toJSONString(zombieTech.getTechs()));

        zombieTech.clearTech();
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), GlobalConf.instance.getBioTechnologyResetCost());

        updateZombieTech(zombieTech);

        CommonResponse.getUpdate(user.getId()).zombiePetPoints = calcLeftTechPoint(user.getId());
        CommonResponse.getUpdate(user.getId()).zombieTech = getTech(user.getId());

        CityService.instance.refreshUserEffects(user);
    }
    
    public void dailyReset(long userid){
        List<ZombiePet> petList = getZombiePets(userid);
        if(petList != null && petList.size() > 0){
            for (ZombiePet pet : petList) {
                pet.reset();
                updateZombiePet(pet);
            }
        }
    }
    
    public void speedUpExplore(ZombiePet pet,int time) {
        Assertion.isTrue(pet.getExploreStatus() == 1, RPCErrorType.ErrorDataError,
                "user:%d  pet:%d   curStatus:%d cannot speed up!", pet.getUserId(), pet.getGid(), pet.getExploreStatus());
        
        pet.setExploreEndTime(pet.getExploreEndTime() - time);
        updateZombiePet(pet);
        
        FinishZombiePetExploreEvent event = new FinishZombiePetExploreEvent(pet.getUserId(), pet.getGid(), pet.getExploreEndTime() * Time.Second);
        if (Time.nowInt() - pet.getExploreEndTime() >= 0) {
            event.exec();
        } else {
            ScheduleEventManager.instance.submit(event);
        }
    }
    
    public void addExploreTimeLeftLog(ZombiePet pet, String desc) {
        try {
            RewardLog log = new RewardLog(pet.getGid(), pet.getHealthLevel(), 0, String.valueOf(pet.getId()), String.valueOf(Time.nowInt() - pet.getExploreEndTime()), desc);
            log.setLogName("zombie_explore_timeleft");
            RequestContext.addRewardLog(pet.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add addExploreTimeLeftLog  error");
        }
    }
    
    
    public void logOperateZombiePet(long userId, int gid, int healType, int intimacyType, int exploreType) {
        OperateZombiePetLog log = new OperateZombiePetLog();
        log.setUserId(userId);
        log.setGid(gid);
        log.setHealType(healType);
        log.setIntimacyType(intimacyType);
        log.setExploreType(exploreType);
        log.setOperateTime(Time.nowLong());
        
        this.storageManager.create(log);
    }
    
    public void logOperateZombieSolider(long userId,int gid, int recrutCount,int fightCount){
        OperateZombieSoliderLog log = new OperateZombieSoliderLog();
        log.setUserId(userId);
        log.setGid(gid);
        log.setRecrutCount(recrutCount);
        log.setFightCount(fightCount);
        log.setOperateTime(Time.nowLong());
        
        this.storageManager.create(log);
    }
    

    public int getAllPetHealthLv(UserInfo user) {//没有减1的等级和
        int totalLv = 0;
        List<ZombiePet> pets = getZombiePets(user.getId());
        if (pets != null && pets.size() > 0) {
            for (ZombiePet pet : pets) {
                totalLv += pet.getHealthLevel() + 1;
            }
        }

        return totalLv;
    }
    
    public int getAllPetIntimacyLv(UserInfo user){//没有减1的等级和
        int totalLv = 0;
        List<ZombiePet> pets = getZombiePets(user.getId());
        if(pets != null && pets.size() > 0){
            for(ZombiePet pet : pets){
                totalLv += pet.getIntimacyLevel() + 1;
            }
        }
        
        return totalLv;
    }
  
    public int getZombieSoliderUseInDefence(UserInfo user){
        ZombieTech zombieTech = ZombiePetService.instance.findTechByUserId(user.getId());
        return zombieTech == null ? 0 : zombieTech.getUseInCityDefence();
    }
    
    public List<Integer> getZombieSoliderStoryStep(UserInfo user){
        ZombieTech zombieTech = ZombiePetService.instance.findTechByUserId(user.getId());
        return zombieTech.getStoryStep();
    }

    public ZombiePetHealthLevelConf getZombiePetHealthLevelConf(int gid, int healthLevel) {
        ZombiePetConf conf = ConfigManager.getInstance().getZombiePetConfMap().get(gid);
        return conf != null ? conf.getHealthLevelConf(healthLevel) : null;
    }

    public ZombiePetSkillLevelConf getZombiePetSkillLevelConf(int skillGid, int level) {
        List<ZombiePetSkillLevelConf> confs = ConfigManager.getInstance().getZombiePetSkillConfMap().get(skillGid);
        if (confs != null && level < confs.size()) {
            return confs.get(level);
        }
        return null;
    }

    public List<ZombiePetSkill> getZombiePetSkills(long userId) {
        return this.storageManager.query(ZombiePetSkill.class, userId);
    }

    public ZombiePetSkill getZombiePetSkill(long userId, int petGid, int skillGid) {
        for (ZombiePetSkill skill : getZombiePetSkills(userId)) {
            if (skill.getGid() == skillGid && skill.getPetGid() == petGid) {
                return skill;
            }
        }
        return null;
    }

    public void create(ZombiePetSkill skill) {
        this.storageManager.create(skill);
    }

    public void update(ZombiePetSkill skill, boolean needView) {
        this.storageManager.update(skill);
        if (needView) {
            int skillLevel = getZombiePetSkillLevel(skill.getUserId(), skill.getPetGid(), skill.getGid());
            CommonResponse.addUpdateView(skill.getUserId(),
                    ViewService.instance.createViewZombiePetSkill(skill.getUserId(), skill.getGid(), skillLevel, skill.getPetGid()));
        }
    }

    public int getZombiePetSkillLevel(long userId, int petGid, int skillGid) {
        ZombiePet pet = this.getZombiePet(userId, petGid);
        if (pet == null) {
            return 0;
        }
        if (skillGid == ZombiePetSkillType.Creator.id()) {
            List<ZombiePetSkillLevelConf> confs = ConfigManager.getInstance().getZombiePetSkillConfMap().get(skillGid);
            if (confs == null || confs.isEmpty()) {
                return 0;
            }
            int maxLv = confs.size() - 1;
            int lv = Math.min(maxLv, Math.max(0, pet.getHealthLevel() / 4));
            return lv;
        }
        ZombiePetHealthLevelConf levelConf = this.getZombiePetHealthLevelConf(pet.getGid(), pet.getHealthLevel());
        if (levelConf != null) {
            Integer level = levelConf.getAllOpenSkillMap().get(skillGid);
            return level != null ? level : 0;
        }
        return 0;
    }

    public RPCUseZombiePetSkill.Response useZombiePetSkill(ZombiePetSkill skill) {
        RPCUseZombiePetSkill.Response response = new RPCUseZombiePetSkill.Response();
        int skillLevel = this.getZombiePetSkillLevel(skill.getUserId(), skill.getPetGid(), skill.getGid());
        ZombiePetSkillLevelConf levelConf = this.getZombiePetSkillLevelConf(skill.getGid(), skillLevel);
        Assertion.notNull(levelConf, RPCErrorType.ErrorDataError, "zombie pet skill level conf not found gid=%d lv=%d", skill.getGid(), skillLevel);
        UserInfo user = AccountService.instance.getUserInfo(skill.getUserId());
        if (skill.getGid() == ZombiePetSkillType.AddBioSoldier.id()) {
            int gid = getMaxLevelZombieSoldier(user);
            Map<Integer, Integer> m = new HashMap<>();
            m.put(gid, Math.min(levelConf.getEffectCount(), GuardianService.instance.getAngleLeftNum(user)));
            ArmyService.instance.addSoldiers(user, m, "petskill");
            UserStatisticService.instance.refreshTroop(user);
            response.soldiers = GameUtility.convertMapToIntList(m);
        } else if (skill.getGid() == ZombiePetSkillType.GainBioMaterial.id()) {
            List<Reward> resultReward = levelConf.getEffectRewards();
            RewardService.getInstance().giveRewards(user, resultReward);
            response.rewards = resultReward;
        } else if (skill.getGid() == ZombiePetSkillType.Creator.id()) {
            List<Reward> resultReward = levelConf.getEffectRewards();
            if (resultReward != null && !resultReward.isEmpty()) {
                RewardService.getInstance().giveRewards(user, resultReward);
            }
            response.rewards = resultReward != null ? resultReward : Lists.<Reward>newArrayList();
            int gid = getMaxLevelZombieSoldier(user);
            int addCount = Math.max(0, Math.min(levelConf.getEffectCount(), GuardianService.instance.getAngleLeftNum(user)));
            Map<Integer, Integer> m = new HashMap<>();
            m.put(gid, addCount);
            if (gid > 0 && addCount > 0) {
                ArmyService.instance.addSoldiers(user, m, "petskill");
                UserStatisticService.instance.refreshTroop(user);
            }
            response.soldiers = GameUtility.convertMapToIntList(m);
        } else {
            Assertion.isTrue(false, "unsupport skill gid!");
        }
        skill.markStateCD(levelConf.getCd() * 1000L);
        this.update(skill, true);
        ScheduleEventManager.instance.submit(new FinishZombiePetSkillEvent(skill.getUserId(), skill.getPetGid(), skill.getGid(), skill.getFinishTime()));
        return response;
    }

    private int getMaxLevelZombieSoldier(UserInfo user) {
    	
    	Building mainBuilding = CityService.instance.getBuilding(user, GlobalType.cityMajorCity.id());
    	
        int totalIntimacyLv = ZombiePetService.instance.getAllPetIntimacyLv(user);
        Map<Integer, Integer> bioSoldierNeedIntimacySumLvMap = GlobalConf.instance.getBioSoldierNeedIntimacySumLvMap();
        int maxLevelGid = 0;
        int maxLv = -1;
        for (Entry<Integer, Integer> entry : bioSoldierNeedIntimacySumLvMap.entrySet()) {
            int soldierGid = entry.getKey();
            int needLevel = entry.getValue();
            WarriorConf wc = WarriorConfManager.getInstance().getWarriorConf(soldierGid);
            
            if(totalIntimacyLv >= needLevel && mainBuilding.getLevel() >= wc.getBuildingLevel() && wc.getLevel() > maxLv) {
            	maxLv = wc.getLevel();
            	maxLevelGid = soldierGid;
            }
        }
        //配置里面一定会有一个士兵的亲密度等级需求为0，所以一定能够返回一个合法值
        return maxLevelGid;
    }
    
    public int getZombiePetTotalHealthExp(long userId) {
        List<ZombiePet> pets = ZombiePetService.instance.getZombiePets(userId);
        if (pets == null || pets.size() == 0) {
            return 0;
        }
        int health = 0;
        for (ZombiePet pet : pets) {
            ZombiePetConf conf = ConfigManager.getInstance().getZombiePetConfMap().get(pet.getGid());
            if (pet.getHealthLevel() > 0) {
                for (int i = 1; i <= pet.getHealthLevel(); i++) {
                    ZombiePetHealthLevelConf lvConf = conf.getHealthLevelConf(i - 1);
                    health += lvConf.getExp();
                }
            }
            health += pet.getHealthExp();
        }
        return health;
    }
    
    public int getZombiePetTotalInitmacyExp(long userId) {
        List<ZombiePet> pets = ZombiePetService.instance.getZombiePets(userId);
        if (pets == null || pets.size() == 0) {
            return 0;
        }
        int intimacy = 0;
        for (ZombiePet pet : pets) {
            ZombiePetConf conf = ConfigManager.getInstance().getZombiePetConfMap().get(pet.getGid());
            if (pet.getIntimacyLevel() > 0) {
                for (int i = 1; i <= pet.getIntimacyLevel(); i++) {
                    ZombiePetIntimacyLevelConf lvConf = conf.getIntimacyLevelConf(i - 1);
                    intimacy += lvConf.getExp();
                }
            }
            intimacy += pet.getIntimacyExp();
        }
        return intimacy;
    }
    
}
