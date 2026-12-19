package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameEnums.TitanSkillType;
import com.camelgames.doomsdayserver.GameEnums.TitanStatus;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TitanEquip;
import com.camelgames.doomsdayserver.bean.TitanEquipPart;
import com.camelgames.doomsdayserver.bean.TitanEquipSkill;
import com.camelgames.doomsdayserver.bean.TitanLog;
import com.camelgames.doomsdayserver.bean.TitanShareInfo;
import com.camelgames.doomsdayserver.bean.TitanSkill;
import com.camelgames.doomsdayserver.bean.TitanSkin;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.mail.SpyTitan;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.PassiveSpellConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.TitanAdvanceConf;
import com.camelgames.doomsdayserver.configs.TitanConf;
import com.camelgames.doomsdayserver.configs.TitanConfManager;
import com.camelgames.doomsdayserver.configs.TitanEquipPartsConf;
import com.camelgames.doomsdayserver.configs.TitanEquipPartsConf.TitanEquipPartsLevelConf;
import com.camelgames.doomsdayserver.configs.TitanEquipSkillsConf;
import com.camelgames.doomsdayserver.configs.TitanEquipSkillsConf.TitanEquipSkillsLevelConf;
import com.camelgames.doomsdayserver.configs.TitanPassiveSpellConf;
import com.camelgames.doomsdayserver.configs.TitanSkinConf;
import com.camelgames.doomsdayserver.configs.TitanSkinConf.TitanSkinLevelConf;
import com.camelgames.doomsdayserver.configs.TitanSkinStarConf;
import com.camelgames.doomsdayserver.configs.TitanSkinStarConf.TitanSkinStarLevelConf;
import com.camelgames.doomsdayserver.configs.TitanSkillStarConf;
import com.camelgames.doomsdayserver.configs.TitanSkillStarConf.TitanSkillStarLevelConf;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.tools.ApplicationBeanFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.concurrent.ConcurrentHashMap;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanShare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanSkinShare;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitan;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanSkill;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

public class TitanService {
    public static TitanService instance;
    protected GameStorageManager storageManager;

    public TitanService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createTitan(Titan titan) {
        this.storageManager.create(titan);
        CommonResponse.addCreateView(titan.getUserId(), ViewService.instance.createTitanView(titan));
    }

    public void updateTitan(Titan titan) {
        this.storageManager.update(titan);
        CommonResponse.addUpdateView(titan.getUserId(), ViewService.instance.createTitanView(titan));
    }

    public <T extends EntryObject> T findById(Class<T> clazz, long id) {
        return this.storageManager.getCross(clazz, id);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }

    public void createTitanSkill(TitanSkill skill) {
        this.storageManager.create(skill);
        CommonResponse.getMessage(skill.getUserId()).getCreate().add(ViewService.instance.createTitanSkillView(skill));
        UserStatisticService.instance.refreshTitan(skill.getUserId());
    }


    public void updateTitanSkill(TitanSkill skill) {
        this.storageManager.update(skill);
        CommonResponse.getMessage(skill.getUserId()).getUpdate().add(ViewService.instance.createTitanSkillView(skill));
        UserStatisticService.instance.refreshTitan(skill.getUserId());
    }

    public void deleteTitanSkill(TitanSkill skill) {
        this.storageManager.delete(skill);
        CommonResponse.getMessage(skill.getUserId()).getDelete().add(ViewTitanSkill.class, skill.getId());
        UserStatisticService.instance.refreshTitan(skill.getUserId());
    }
    
    public void createTitanLog(TitanLog titanLog) {
        this.storageManager.create(titanLog);
    }
    
    public void createTitanSkin(TitanSkin titanSkin) {
        this.storageManager.create(titanSkin);
        CommonResponse.getMessage(titanSkin.getUserId()).getCreate().add(ViewService.instance.createTitanSkinView(titanSkin));
    }
    
    public void updateTitanSkin(TitanSkin titanSkin) {
        this.storageManager.update(titanSkin);
        CommonResponse.getMessage(titanSkin.getUserId()).getUpdate().add(ViewService.instance.createTitanSkinView(titanSkin));
    }
    
    public void deleteTitanSkin(TitanSkin titanSkin) {
    	this.storageManager.delete(titanSkin);
    }
    
    /**
     * 只在gmtool测试用
     * @param skill
     */
    public void deleteSkill(TitanSkill skill) {
        this.storageManager.delete(skill);
    }

    /**
     * 只在gmtool测试调用
     * @param titan
     */
    public void deleteTitan(Titan titan) {
        this.storageManager.delete(titan);
    }
    
    public void deleteEquip(TitanEquip equip) {
        this.storageManager.delete(equip);
    }
    
    public void deleteEquipPart(TitanEquipPart equipPart) {
        this.storageManager.delete(equipPart);
    }
    
    public void deleteEquipSkill(TitanEquipSkill equipSkill) {
        this.storageManager.delete(equipSkill);
    }

    
    public Titan getTitan(long userId,int type) {
    	List<Titan> titanList = getTitans(userId);
    	Titan titan = null;
    	for(Titan t : titanList) {
    		if(t.getType() == type) {
    			titan = t;
    		}
    	}
        return titan;
    }

    public Titan getTitanByGid(long userId, int titanGid) {
        Optional<Titan> titanOpt = getTitans(userId).stream().filter(titan -> {
            return titan.getGid() == titanGid;
        }).findAny();
        return titanOpt.isPresent() ? titanOpt.get() : null;
    }
    
    public List<Titan> getTitans(long userId){
    	return this.findByOwnerId(Titan.class, userId);
    }

    public TitanSkill getTitanSkillByGid(long userId, int gid) {
        List<TitanSkill> list = queryTitanSkills(userId);
        for (TitanSkill skill : list) {
            if (skill.getGid() == gid) {
                return skill;
            }
        }
        return null;
    }

    public List<TitanSkill> queryTitanSkills(long userId) {
        return this.findByOwnerId(TitanSkill.class, userId);
    }
    

    public List<TitanSkill> getActiveTitanSkills(long userId,int type) {
        List<TitanSkill> list = new ArrayList<TitanSkill>();
        Titan titan = this.getTitan(userId,type);
        if (titan == null) {
            return list;
        } else {
            List<TitanSkill> allList = queryTitanSkills(userId);
            for (TitanSkill skill : allList) {
                if (skill.getType() == TitanSkillType.active && skill.getTitanType() == type) {
                    list.add(skill);
                }
            }
            return list;
        }
    }

    public List<TitanSkill> getPassiveTitanSkills(long userId, int type) {
        List<TitanSkill> list = new ArrayList<TitanSkill>();
        Titan titan = this.getTitan(userId, type);
        if (titan == null) {
            return list;
        } else {
            List<TitanSkill> allList = queryTitanSkills(userId);
            for (TitanSkill skill : allList) {
                if (skill.getType() == TitanSkillType.passive && skill.getTitanType() == type) {
                    list.add(skill);
                }
            }
        }
        return list;
    }
    
    public List<TitanSkill> getInUseActiveTitanSkills(long userId,int type) {
        List<TitanSkill> list = new ArrayList<TitanSkill>();
        Titan titan = this.getTitan(userId,type);
        if (titan == null) {
            return list;
        } else {
            List<TitanSkill> allList = queryTitanSkills(userId);
            for (TitanSkill skill : allList) {
                if (skill.getType() == TitanSkillType.active && skill.getTitanType() == type && skill.getStatus() == 1) {
                    list.add(skill);
                }
            }
            return list;
        }
    }

    public List<TitanSkill> getInUsePassiveTitanSkills(long userId, int type) {
        List<TitanSkill> list = new ArrayList<TitanSkill>();
        Titan titan = this.getTitan(userId, type);
        if (titan == null) {
            return list;
        } else {
            List<TitanSkill> allList = queryTitanSkills(userId);
            for (TitanSkill skill : allList) {
                if (skill.getType() == TitanSkillType.passive && skill.getTitanType() == type && skill.getStatus() == 1) {
                    list.add(skill);
                }
            }
        }
        return list;
    }

    public List<TitanSkill> getUltimateSkill(long userId, int type) {
        List<TitanSkill> list = new ArrayList<TitanSkill>();
        Titan titan = this.getTitan(userId, type);
        if (titan == null) {
            return list;
        } else {
            List<TitanSkill> allList = queryTitanSkills(userId);
            for (TitanSkill skill : allList) {
                if (skill.getType() == TitanSkillType.passive && skill.getTitanType() == type) {
                    list.add(skill);
                }
            }
        }
        return list;
    }
    public void onBootstrap() {
//        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
//        List<Map> resultList = dbTool.getList("select user_id, type, finish_time from titan where status = 0 and finish_time>0;", new Object[] {});
//        for (Map row : resultList) {
//            long user_id = ((Number) row.get("user_id")).longValue();
//            int type = ((Number) row.get("type")).intValue();
//            int finish_time = ((Number) row.get("finish_time")).intValue();
//            ScheduleEventManager.instance.submit(new FinishTitanActiveEvent(user_id, type, Math.max(0, finish_time - Time.nowInt())));
//        }
    }

    public void processLogin(UserInfo user) {
        checkTitanStatus(user);
        List<Titan> titanList = this.getTitans(user.getId());
        
        for(Titan titan : titanList) {
        	  if (titan != null && !titan.isIdle()) {
                  TroopInfo troop = TroopService.instance.getTroopInfo(user.getId(), titan.getTroopId());
                  if (troop == null) {
                  	  titan.setTroopId(0);
                      this.updateTitan(titan);
                  }
              }
        }
        refreshGoldBuyStamina(user.getId());
    }
    
    public void refreshGoldBuyStamina(long userId) {
    	UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userId);
    	if(userInfoExt!=null && !Time.isSameDay(userInfoExt.getGoldBuyTitanStaminaTime(), Time.nowLong())) {
			List<Titan> titanList = this.getTitans(userId);
			if(titanList.size() == 0)
				return;
	       	for(Titan titan : titanList) {
		   		titan.setGoldBuyStaminaCount(0);
		   		this.updateTitan(titan);
	       	}
	       	userInfoExt.setGoldBuyTitanStaminaTime(Time.nowLong());
	       	 
	       	AccountExtService.instance.update(userInfoExt);
       }
    }
    
    public void checkTitanStatus(UserInfo user) {
        Map<Integer, List<TitanConf>> titanMap = ConfigManager.getInstance().getTitanConfMap();
        for (Integer titanType : titanMap.keySet()) {
            TitanConf conf = titanMap.get(titanType).get(0);
            int initGid = conf.getGid();
            Titan titan = this.getTitan(user.getId(), titanType);
            if(titan == null) {
               titan = new Titan();
               titan.setType(titanType);
               titan.setGid(initGid);
               titan.setUserId(user.getId());
               titan.setStatus(TitanStatus.inactive);
               titan.setName("");
               this.createTitan(titan);
               
               createUserTitanSkill(user,titan);
            }
            
            checkTitanEquip(user);
        }
    }
    

    private void createUserTitanSkill(UserInfo user, Titan titan) {
    	List<Integer> activeSkillGids = titan.getTitanActiveSkillGids();
        List<Integer> passiveSkillGids = titan.getTitanPassiveSkillGids();
        List<Integer> skillGids = Lists.newArrayList();
        skillGids.addAll(activeSkillGids);
        skillGids.addAll(passiveSkillGids);
        if(titan.getUltimateSkill() > 0) {
        	skillGids.add(titan.getUltimateSkill());
        }
        
        List<TitanSkill> actList = this.getActiveTitanSkills(user.getId(), titan.getType());
        List<TitanSkill> passList = this.getPassiveTitanSkills(user.getId(), titan.getType());
        Map<Integer, TitanSkill> exsitSkillMap = new HashMap<Integer, TitanSkill>();
        for(TitanSkill skill : actList) {
        	exsitSkillMap.put(skill.getGid(), skill);
        }
        
        for(TitanSkill skill : passList) {
        	exsitSkillMap.put(skill.getGid(), skill);
        }
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(titan.getGid());
        TitanAdvanceConf firstConf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(warriorConf.getWtype(), 0);
        int firstSkillGid = firstConf.getActivateSkill().get(0);
        
        for (int i = 0; i < skillGids.size(); i++) {
            int gid = skillGids.get(i);
            if(gid == 0) {
            	continue;
            }
            if (!exsitSkillMap.containsKey(gid)) {
            	TitanSkill skill = new TitanSkill();
                skill.setGid(gid);
                skill.setUserId(user.getId());
                skill.setTitanType(titan.getType());
                if(gid == firstSkillGid) {
                	skill.setStatus(1);
                }
                this.createTitanSkill(skill);
            }
        }
	}

    public void changeTitanName(UserInfo user,int type,  String name) {
        name = StringUtils.trim(name);
        name = name.replace("%", "");
        name = GameUtility.eraseEmojis(name);
        Assertion.isTrue(name.length() <= 16 && name.length() >= 2, RPCErrorType.ErrorDataError, "titan name length must in range [2,16]");
        Assertion.isTrue(ServerUtility.checkInvalidChar(name), RPCErrorType.ErrorSetNameInvalidChar, "titan %d invalid name", user.getId());
        
        BadWordManager.instance.checkInvalidName(user.getId(), name);
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= GlobalConf.instance.getPetOpenLevel(), RPCErrorType.ErrorDataError, "user %d incubate pet city level %d", user.getId(), cityLevel);
        Titan titan = this.getTitan(user.getId(),type);
        Assertion.notNull(titan, RPCErrorType.ErrorDataError, "user %d incubate titan is null", user.getId());
        int cd = titan.getNameCD() - Time.nowInt();
        Assertion.isTrue(cd <= 0, RPCErrorType.ErrorSetStarNameLimit, "user %d set titan name cd %ds", user.getId(), cd);
        int mojo = GlobalConf.instance.getTitanChangeNameMojo();
        RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), mojo);
        titan.setName(name);
        this.updateTitan(titan);
    }

    public void checkUserTitanSkill(UserInfo user, Titan titan) {
    	WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(titan.getGid());
        TitanAdvanceConf firstConf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(warriorConf.getWtype(), 0);
        int firstSkillGid = firstConf.getActivateSkill().get(0);
        TitanSkill titanSkill = this.getTitanSkillByGid(user.getId(), firstSkillGid);
        if(titanSkill.getStatus() == TitanStatus.inactive.id()) {
        	titanSkill.setStatus(1);
        	updateTitanSkill(titanSkill);
        }
         
         updateTitan(titan);
         WorldUserManager.getInstance().refreshUser(user.getId());
         CommonResponse.addUpdateView(user.getId(), ViewService.instance.createTitanView(titan));
         UserStatisticService.instance.refreshTitan(user.getId());
         CityService.instance.refreshUserEffects(user);
    }

    public ViewTitan createTitanView(UserInfo user,int type) {
        Titan titan = this.getTitan(user.getId(),type);
        if (titan != null) {
            return ViewService.instance.createTitanView(titan);
        }
        return null;
    }


    public void upgradeTitanSkill(UserInfo user, int skillGid) {
        TitanSkill skill = getTitanSkillByGid(user.getId(), skillGid);
        Titan titan = getTitan(user.getId(), skill.getTitanType());
        int preLevel = skill.getLevel();
        int maxLevel = TitanConfManager.getInstance().getTitanSkillMaxLevel(titan.getGid());
        Assertion.isTrue(skill.getLevel() < maxLevel-1, RPCErrorType.ErrorDataError, "user %d upgrade titan skill %d ,skill level %d >max level %d ", user.getId(), skill.getId(), skill.getLevel(),
                maxLevel);

        TitanLog titanLog = new TitanLog();

        TitanPassiveSpellConf levelConf = TitanConfManager.getInstance().getTitanSkill(skill.getGid(), skill.getLevel());
        
        List<Reward> costItem = levelConf.getCostItem();
        List<Reward> realCost = Lists.newArrayList();
        for(Reward reward : costItem) {
        	realCost.add(new Reward(reward.getId(), reward.getLevel()-1, reward.getCount()));
        }
        titanLog.setBeforeSkillLevel(preLevel);
        titanLog.setAfterSkillLevel(preLevel + 1);
        skill.setLevel(preLevel + 1);
        RewardService.getInstance().pay(user, realCost);
        
        this.updateTitanSkill(skill);
        this.updateTitan(titan);
        CityService.instance.refreshUserEffects(user);
        UserStatisticService.instance.refreshTitan(user.getId());
        
        titanLog.setName("upgrade_titan_skill");
        titanLog.setUserId(user.getId());
        titanLog.setGid(titan.getGid());
        titanLog.setType(titan.getType());
        titanLog.setOperateTime(Time.nowInt());
        createTitanLog(titanLog);
    }

    public void increaseTitanXp(UserInfo user,int titanType, int increaseXp) {
        Titan titan = this.getTitan(user.getId(), titanType);
        if (titan == null || titan.getStatus() != TitanStatus.active) {
            return;
        }
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(titan.getGid());

        int maxLevel = TitanConfManager.getInstance().getTitanMaxLevel(warriorConf.getWtype());
        int oldLevel = warriorConf.getLevel();
        Assertion.isTrue(oldLevel < maxLevel, RPCErrorType.ErrorDataError, "increaseTitanXp user : %d maxLevel : ",user.getId(),maxLevel);

        TitanLog titanLog = new TitanLog();
        titanLog.setBeforeLevel(oldLevel);
        titanLog.setBeforeXp(titan.getXp());
        
        int xp = titan.getXp() + increaseXp;

        int newLevel = oldLevel;

        List<TitanConf> titanConfs = TitanConfManager.getInstance().getTitanLevels(warriorConf.getWtype());

        for (int index = oldLevel; index <= maxLevel; index++) {
        	TitanConf conf = titanConfs.get(index);
            if (index >= maxLevel) {
                index = maxLevel;
                if (index >= TitanConfManager.getInstance().getTitanMaxLevel(warriorConf.getWtype())) {
                    xp = 0;
                }
                newLevel = index;
                break;
            } else {
                if (xp >= conf.getCostExp()) {
                    xp -= conf.getCostExp();
                } else {
                    newLevel = index;
                    break;
                }
            }
        }

        titan.setXp(xp);
        TitanConf tconf = TitanConfManager.getInstance().getTitanLevelConf(warriorConf.getWtype(), newLevel);

        int oldTitanGid = titan.getGid();
        titan.setGid(tconf.getGid());
        this.updateTitan(titan);

        if (titan.getGid() != oldTitanGid) {
            WorldUserManager.getInstance().refreshUser(user.getId());
        }

        CommonResponse.addUpdateView(titan.getUserId(), ViewService.instance.createTitanView(titan));
        if (oldLevel != newLevel) {
            UserStatisticService.instance.refreshTitan(user.getId());
        }
        
        WarriorConf afterWarriorConf = WarriorConfManager.getInstance().getWarriorConf(titan.getGid());
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.UpgradeTitanLevel, afterWarriorConf.getLevel());
        
        titanLog.setName("upgrade_titan_level");
        titanLog.setGid(titan.getGid());
        titanLog.setUserId(user.getId());
        titanLog.setType(titanType);
        titanLog.setAfterLevel(newLevel);
        titanLog.setAfterXp(titan.getXp());
        titanLog.setOperateTime(Time.nowInt());
        createTitanLog(titanLog);
        
    }

    public void upgradeTitan(UserInfo user,int type) {
        Titan titan = this.getTitan(user.getId(),type);
        if (titan == null || titan.getStatus() != TitanStatus.active) {
            return;
        }
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(titan.getGid());
        int maxLevel = TitanConfManager.getInstance().getTitanMaxAdvance(warriorConf.getWtype());
        int curStage = titan.getAdvanceStage();
        
        TitanAdvanceConf currConf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(warriorConf.getWtype(), titan.getAdvanceLevel());
        Assertion.isTrue(titan.getAdvanceLevel() <= maxLevel && curStage < currConf.getRankNum(), RPCErrorType.ErrorDataError, "user %d Advance titan %d ,titan Advance level %d >max level %d ", user.getId(), titan.getGid(), titan
                .getAdvanceLevel(), maxLevel);
        
        List<Reward> costItem = currConf.getCost();
        List<Reward> realCost = Lists.newArrayList();
        for(Reward reward : costItem) {
        	realCost.add(new Reward(reward.getId(), reward.getLevel()-1, reward.getCount()));
        }
        
        RewardService.getInstance().pay(user, realCost);
        
        TitanLog titanLog = new TitanLog();
        TitanAdvanceConf nextConf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(warriorConf.getWtype(), titan.getAdvanceLevel() + 1);
        int oldLv = titan.getAdvanceLevel();
        if(titan.getAdvanceLevel() == maxLevel) {
        	titan.setAdvanceStage(curStage + 1);
        	titanLog.setBeforeAdvanceStage(curStage);
        	titanLog.setAfterAdvanceStage(curStage + 1);
        }else {
        	if(curStage + 1 == currConf.getRankNum()) {
        		titanLog.setBeforeAdvanceLevel(titan.getAdvanceLevel());
        		titanLog.setAfterAdvanceLevel(titan.getAdvanceLevel() + 1);
        		titanLog.setBeforeAdvanceStage(titan.getAdvanceStage());
        		titanLog.setAfterAdvanceStage(0);
        		titan.setAdvanceLevel(titan.getAdvanceLevel() + 1);
        		titan.setAdvanceStage(0);
        	}else {
				titan.setAdvanceStage(curStage + 1);
				titanLog.setBeforeAdvanceStage(curStage);
	        	titanLog.setAfterAdvanceStage(curStage + 1);
			}
        }
        
        int newLv = titan.getAdvanceLevel();
        
        TitanAdvanceConf checkSkillsConf = null;
        
        if(oldLv != newLv) {
        	checkSkillsConf = nextConf;
        }else {
			checkSkillsConf = currConf;
		}
        
        List<Integer> activeSkillGids = checkSkillsConf.getActivateSkill();
        int activeSkillGid = activeSkillGids.get(0);
        TitanSkill acSkill = getTitanSkillByGid(user.getId(), activeSkillGid);
        if(acSkill != null && acSkill.getStatus() == TitanStatus.inactive.id()) {
        	acSkill.setStatus(TitanStatus.active.id());
        	updateTitanSkill(acSkill);
        }
        
        List<Integer> passiveUnlockList = checkSkillsConf.getPassiveUnlock();
        List<Integer> passiveSkillGids = checkSkillsConf.getPassiveSkill();
        for(int i = 0; i < passiveSkillGids.size(); i++) {
        	TitanSkill passSkill = getTitanSkillByGid(user.getId(), passiveSkillGids.get(i));
        	if(passSkill == null)
        		continue;
        	int unlockLv = passiveUnlockList.get(i);
        	if(titan.getAdvanceStage() >= unlockLv) {
        		if(passSkill.getStatus() == TitanStatus.inactive.id()) {
        			passSkill.setStatus(TitanStatus.active.id());
        			updateTitanSkill(passSkill);
        		}
        	}
        }
        
        updateTitan(titan);
        WorldUserManager.getInstance().refreshUser(user.getId());
        CommonResponse.addUpdateView(user.getId(), ViewService.instance.createTitanView(titan));
        UserStatisticService.instance.refreshTitan(user.getId());
        CityService.instance.refreshUserEffects(user);
        
        titanLog.setName("upgrade_titan");
        titanLog.setUserId(user.getId());
        titanLog.setGid(titan.getGid());
        titanLog.setType(type);
        titanLog.setOperateTime(Time.nowInt());
        createTitanLog(titanLog);
        
        checkTitanEquip(user);
    }

    public void refreshStamina(UserInfo user) {
    	List<Titan> titans = getTitans(user.getId());
    	for(Titan titan : titans) {
            if (titan == null || titan.getStatus() != TitanStatus.active) {
                continue;
            }
            float addSpeed = CityService.instance.getUserEffectValue(user, TechEffectType.petStaminaRecovery) / ConstantConfig.base_percent_value;
            int recoverCD = (int) (GlobalConf.instance.getTitanStaminaRecoverCD() / (1 + addSpeed));
            int count = (Time.nowInt() - titan.getLastUpdateStaminaTime()) / recoverCD;
            if (count > 0) {
                if (titan.getStamina() >= GlobalConf.instance.getTitanStaminaMax()) {
                	titan.setLastUpdateStaminaTime(Time.nowInt());
                    this.updateTitan(titan);
                } else {
                    count = Math.min(count, GlobalConf.instance.getTitanStaminaMax() - titan.getStamina());
                    titan.setStamina(titan.getStamina() + count);
                    titan.setLastUpdateStaminaTime(Time.nowInt());
                    this.updateTitan(titan);
                }
            }
    	}
    }

    public Map<Integer, Integer> getTitanEffect(int type, int stage, int skillLevel, int equipPartLevel) {
        List<TitanAdvanceConf> list = ConfigManager.getInstance().getTitanAdvancdConfMap().get(type);
        int advanceLevel = stage / 10; // 10 -> 1,0 40 -> 3, 10
        int advanceNum = stage % 10;
        if (advanceLevel == list.size()) {
            advanceLevel--;
            advanceNum = 10;
        }
        Map<Integer, Integer> ret = new HashMap<>();
        TitanAdvanceConf conf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(IdEnum.get(WarriorType.class, type), advanceLevel);
        int effectGid1 = conf.getEffectId1();
        int effectValue1 = conf.getEffectValue1().get(advanceLevel);
        int effectGid2 = conf.getEffectId2();
        int effectValue2 = conf.getEffectValue2().get(advanceLevel);
        int effectGid3 = conf.getEffectId3();
        int effectValue3 = conf.getEffectValue3().get(advanceLevel);
        if (effectValue1 > 0) {
            ret.put(effectGid1, effectValue1);
        }
        if (effectValue2 > 0) {
            ret.put(effectGid2, effectValue2);
        }
        if (effectValue3 > 0) {
            ret.put(effectGid3, effectValue3);
        }
        for (int i = 0; i <= advanceLevel; i++) {
            List<Integer> skills = conf.getActivateSkill();
            for (int skill : skills) {
                TitanSkillType skillType = TitanConfManager.getInstance().getTitanSkillType(skill);
                if (skillType == TitanSkillType.passive) {
                    getSkillEffect(skillLevel, ret, skill);
                }
            }
            List<Integer> unlock = conf.getPassiveUnlock();
            for (int j = 0; j < unlock.size(); j++) {
                int level = unlock.get(j);
                if (advanceLevel > i || advanceNum >= level) {
                    int skill = conf.getPassiveSkill().get(j);
                    TitanSkillType skillType = TitanConfManager.getInstance().getTitanSkillType(skill);
                    if (skillType == TitanSkillType.passive) {
                        getSkillEffect(skillLevel, ret, skill);
                    }
                }
            }

            if (advanceLevel > i || advanceNum >= conf.getEquipUnlock()) {
                int equipGid = conf.getEquipGid();
                List<TitanEquipPartsConf> partsConfs = TitanConfManager.getInstance().getEquipPartsConfs(equipGid);
                if (partsConfs != null) {
                    for (TitanEquipPartsConf partsConf : partsConfs) {
                        TitanEquipPartsLevelConf lvConf = TitanConfManager.getInstance().getEquipPartsLevelConf(partsConf.getGid(), equipPartLevel);
                        List<Integer> confEffects = lvConf.getAttributeEffect();
                        if(confEffects.size() > 0) {
                            for (int j = 0; j < confEffects.size(); j += 2) {
                                int effGid = confEffects.get(j);
                                int value = confEffects.get(j + 1);
                                ret.put(effGid, ret.getOrDefault(effGid, 0) + value);
                            }
                        }
                    }
                }
            }

        }
        return ret;
    }

    private void getSkillEffect(int skillLevel, Map<Integer, Integer> ret, int skill) {
        TitanPassiveSpellConf skillConf = TitanConfManager.getInstance().getTitanSkill(skill, skillLevel);
        List<Integer> confEffects = skillConf.getAttributeEffect();
        if(confEffects.size() > 0) {
            for (int j = 0; j < confEffects.size(); j += 2) {
                int effGid = confEffects.get(j);
                int value = confEffects.get(j + 1);
                ret.put(effGid, ret.getOrDefault(effGid, 0) + value);
            }
        }
    }

    public List<Integer> getTitanBattleInfo(int type, int stage, int skillLevel, int equipSkillLevel) {
        List<TitanAdvanceConf> list = ConfigManager.getInstance().getTitanAdvancdConfMap().get(type);
        int advanceLevel = stage / 10; // 10 -> 1,0 40 -> 3, 10
        int advanceNum = stage % 10;
        if (advanceLevel == list.size()) {
            advanceLevel--;
            advanceNum = 10;
        }
        List<Integer> ret = new ArrayList<>();
        for (int i = 0; i <= advanceLevel; i++) {
            TitanAdvanceConf conf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(IdEnum.get(WarriorType.class, type), i);
            List<Integer> skills = conf.getActivateSkill();
            for (int skill : skills) {
                TitanSkillType skillType = TitanConfManager.getInstance().getTitanSkillType(skill);
                if (skillType == TitanSkillType.active) {
                    ret.add(skill);
                    ret.add(skillLevel);
                }
            }
            List<Integer> unlock = conf.getPassiveUnlock();
            for (int j = 0; j < unlock.size(); j++) {
                int level = unlock.get(j);
                if (advanceLevel > i || advanceNum >= level) {
                    int skill = conf.getPassiveSkill().get(j);
                    TitanSkillType skillType = TitanConfManager.getInstance().getTitanSkillType(skill);
                    if (skillType == TitanSkillType.active) {
                        ret.add(skill);
                        ret.add(skillLevel);
                    }
                }
            }
            if (advanceLevel > i || advanceNum >= conf.getEquipUnlock()) {
                int equipGid = conf.getEquipGid();
                TitanEquipSkillsConf equipSkillConf = TitanConfManager.getInstance().getEquipSkillsConf(equipGid);
                if (equipSkillConf != null) {
                    TitanSkillType skillType = TitanConfManager.getInstance().getTitanSkillType(equipSkillConf.getGid());
                    if (skillType == TitanSkillType.active) {
                        ret.add(equipSkillConf.getGid());
                        ret.add(equipSkillLevel);
                    }
                }
            }
        }
        return ret;
    }

    
    public List<Integer> getTitanBattleInfo(long userId) {
    	Map<Integer, List<Integer>> titanBattleMap = new HashMap<>();
    	List<Titan> titans = this.getTitans(userId);
    	for(Titan titan : titans) {
    		List<TitanSkill> activeSkills = this.getInUseActiveTitanSkills(userId, titan.getType());
    		List<Integer> titanSkillList = Lists.newArrayList();//gid,lv,gid,lv
    		if(activeSkills.size() > 0) {
    			for(TitanSkill titanSkill : activeSkills) {
    				titanSkillList.add(titanSkill.getGid());
    				titanSkillList.add(titanSkill.getLevel());
    			}
    		}
    		
    		List<TitanEquipSkill> titanEquipSkills = getEquipSkillsByTitanType(userId, titan.getType());
    		for(TitanEquipSkill equipSkill : titanEquipSkills) {
    			if(equipSkill.getLevel() >= 0) {
    				titanSkillList.add(equipSkill.getGid());
    				titanSkillList.add(equipSkill.getLevel());
    			}
    		}
    		titanBattleMap.put(titan.getType(),titanSkillList);
    	}
    	
        return GameUtility.convertTitanBattleInfoToList(titanBattleMap);
    }
    /**
     * 战斗中显示泰坦皮肤用
     * @return
     */
    public List<Integer> getTitanSkinBattleInfo(long userId){
    	List<Integer> titanSkins = Lists.newArrayList();
    	List<Titan> titans = this.getTitans(userId);
    	for(Titan titan : titans) {
    		if(titan != null && titan.getStatus() == TitanStatus.active) {
    			titanSkins.add(titan.getType());
    			titanSkins.add(titan.getWearSkin());
    		}
    	}
    	return titanSkins;
    }

    public Map<Integer, Integer> getTitanEffects(UserInfo user){
    	Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
    	List<Titan> titans = getTitans(user.getId());
    	for(Titan titan : titans) {
    		if(titan.getStatus() == TitanStatus.active) {
    			WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(titan.getGid());
    			TitanAdvanceConf advanceConf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(warriorConf.getWtype(), titan.getAdvanceLevel());
    			int effectGid1 = advanceConf.getEffectId1();
    			int effectValue1 = advanceConf.getEffectValue1().get(titan.getAdvanceStage());
    			int effectGid2 = advanceConf.getEffectId2();
    			int effectValue2 = advanceConf.getEffectValue2().get(titan.getAdvanceStage());
    			int effectGid3 = advanceConf.getEffectId3();
    			int effectValue3 = advanceConf.getEffectValue3().get(titan.getAdvanceStage());
    			if(effectValue1 > 0) {
    				effects.put(effectGid1, effectValue1);
    			}
    			if(effectValue2 > 0) {
    				effects.put(effectGid2, effectValue2);
    			}
    			if(effectValue3 > 0) {
    				effects.put(effectGid3, effectValue3);
    			}
    			effects.put(effectGid2, effectValue2);
    			effects.put(effectGid3, effectValue3);
    			
    			List<TitanSkill> passiveSkills = getInUsePassiveTitanSkills(user.getId(), titan.getType());
    			for(TitanSkill skill : passiveSkills) {
    				 TitanPassiveSpellConf conf = TitanConfManager.getInstance().getTitanSkill(skill.getGid(), skill.getLevel());
    				 List<Integer> confEffects = conf.getAttributeEffect();
    				 if(confEffects.size() > 0) {
    					 for(int i = 0;i<confEffects.size(); i+=2) {
    						 int effGid = confEffects.get(i);
    						 int value = confEffects.get(i + 1);
    						 Integer oldValue = effects.get(effGid);
    						 effects.put(effGid, value + (oldValue != null ? oldValue.intValue() : 0));
    					 }
    				 }
    			}
    			
    			//泰坦装备
    			List<TitanEquipPart> equipParts = getEquipPartsByTitanType(user.getId(), titan.getType());
    			for(TitanEquipPart part : equipParts) {
    				TitanEquipPartsLevelConf lvConf = TitanConfManager.getInstance().getEquipPartsLevelConf(part.getGid(), part.getLevel());
    				List<Integer> confEffects = lvConf.getAttributeEffect();
   				 	if(confEffects.size() > 0) {
   					for(int i = 0;i<confEffects.size(); i+=2) {
   						 int effGid = confEffects.get(i);
   						 int value = confEffects.get(i + 1);
   						 Integer oldValue = effects.get(effGid);
   						 effects.put(effGid, value + (oldValue != null ? oldValue.intValue() : 0));
   					 }
   				 }
    			}
    		}
    		
    		
    	}
    	return effects;
    }
    
    public List<Integer> getOneTitanEffects(long userId,Integer type){
    	Titan titan = getTitan(userId, type);
    	Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
    	if(titan != null && titan.getStatus() == TitanStatus.active) {
    		WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(titan.getGid());
			TitanAdvanceConf advanceConf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(warriorConf.getWtype(), titan.getAdvanceLevel());
			int effectGid1 = advanceConf.getEffectId1();
			int effectValue1 = advanceConf.getEffectValue1().get(titan.getAdvanceStage());
			int effectGid2 = advanceConf.getEffectId2();
			int effectValue2 = advanceConf.getEffectValue2().get(titan.getAdvanceStage());
			int effectGid3 = advanceConf.getEffectId3();
			int effectValue3 = advanceConf.getEffectValue3().get(titan.getAdvanceStage());
			if(effectValue1 > 0) {
				effects.put(effectGid1, effectValue1);
			}
			if(effectValue2 > 0) {
				effects.put(effectGid2, effectValue2);
			}
			if(effectValue3 > 0) {
				effects.put(effectGid3, effectValue3);
			}
			
			List<TitanSkill> passiveSkills = getInUsePassiveTitanSkills(userId, titan.getType());
			for(TitanSkill skill : passiveSkills) {
				 TitanPassiveSpellConf conf = TitanConfManager.getInstance().getTitanSkill(skill.getGid(), skill.getLevel());
				 List<Integer> confEffects = conf.getAttributeEffect();
				 if(confEffects.size() > 0) {
					 for(int i = 0;i<confEffects.size(); i+=2) {
						 int effGid = confEffects.get(i);
						 int value = confEffects.get(i + 1);
						 Integer oldValue = effects.get(effGid);
						 effects.put(effGid, value + (oldValue != null ? oldValue.intValue() : 0));
					 }
				 }
			}
			
			//泰坦装备
			List<TitanEquipPart> equipParts = getEquipPartsByTitanType(userId, titan.getType());
			for(TitanEquipPart part : equipParts) {
				TitanEquipPartsLevelConf lvConf = TitanConfManager.getInstance().getEquipPartsLevelConf(part.getGid(), part.getLevel());
				List<Integer> confEffects = lvConf.getAttributeEffect();
				 	if(confEffects.size() > 0) {
					for(int i = 0;i<confEffects.size(); i+=2) {
						 int effGid = confEffects.get(i);
						 int value = confEffects.get(i + 1);
						 Integer oldValue = effects.get(effGid);
						 effects.put(effGid, value + (oldValue != null ? oldValue.intValue() : 0));
					 }
				 }
			}
			
			List<TitanSkin> skins = getTitanSkinsByType(userId,type);
			for(TitanSkin skin: skins) {
				Map<Integer,Integer> skinEffectsMap = getSkinEffectMap(skin);
				effects = GameUtility.add(effects, skinEffectsMap);
			}
			
			Map<Integer,Integer> titanStarEffects = getSkinStarEffectMap(titan);
			effects = GameUtility.add(effects, titanStarEffects);
    	}
    	return GameUtility.convertMapToIntList(effects);
    }
    
    public int getAllInitialTitanPower() {
        int power = 0, startLevel = 0;
        Map<Integer, List<TitanConf>> titanMap = ConfigManager.getInstance().getTitanConfMap();
        for (Integer titanType : titanMap.keySet()) {
            TitanConf tConf = titanMap.get(titanType).get(0);
            int initGid = tConf.getGid();
            WarriorConf wConf = WarriorConfManager.getInstance().getWarriorConf(initGid);
            if (wConf != null) {
                power = power + ((int) wConf.getPower());
                TitanAdvanceConf advConf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(wConf.getWtype(), startLevel);
                if (advConf != null) {
                    power = power + advConf.getFightPower().get(0);
                    int firstSkillGid = advConf.getActivateSkill().get(0);
                    PassiveSpellConf skillConf = TitanConfManager.getInstance().getTitanSkill(firstSkillGid, startLevel);
                    if (skillConf != null) {
                        power += skillConf.getFightPower();
                    }
                }
            }
        }
        return power;
    }

    public int getInitialTitanPower(WarriorType wType) {
        int power = 0, startLevel = 0;
        Map<Integer, List<TitanConf>> titanMap = ConfigManager.getInstance().getTitanConfMap();
        for (Integer titanType : titanMap.keySet()) {
            if (titanType.intValue() != wType.id()) {
                continue;
            }
            TitanConf tConf = titanMap.get(titanType).get(0);
            int initGid = tConf.getGid();
            WarriorConf wConf = WarriorConfManager.getInstance().getWarriorConf(initGid);
            if (wConf != null) {
                power = power + ((int) wConf.getPower());
                TitanAdvanceConf advConf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(wConf.getWtype(), startLevel);
                if (advConf != null) {
                    power = power + advConf.getFightPower().get(0);
                    int firstSkillGid = advConf.getActivateSkill().get(0);
                    PassiveSpellConf skillConf = TitanConfManager.getInstance().getTitanSkill(firstSkillGid, startLevel);
                    if (skillConf != null ) {
                        power += skillConf.getFightPower();
                    }
                }
            }
        }
        return power;
    }
    
    public int getAllTitanPower(long userId) {
    	List<Titan> titans = this.getTitans(userId);
    	int power = 0;
    	for(Titan titan : titans) {
            if (titan.getStatus() == TitanStatus.active) {
                power += getTitanPower(titan);
            }
    	}
        return power;
    }
    
    public List<Integer> getTitanPowrList(long userId){
    	List<Titan> titans = this.getTitans(userId);
    	List<Integer> titanPowerList = Lists.newArrayList();
    	for(Titan titan : titans) {
    		int power = getTitanPower(titan);
    		titanPowerList.add(titan.getGid());
    		titanPowerList.add(power);
    	}
    	
    	return titanPowerList;
    }
    
    public int getTitanSkinStarCollectPower(Titan titan) {
    	int power = 0;
    	List<TitanSkin> skinList = getTitanSkinsByType(titan.getUserId(), titan.getType());
		int starCount = 0;
		for(TitanSkin skin: skinList) {
			if(skin != null) {
				starCount += skin.getLevel();
			}
		}
		TitanSkinStarConf starConf = ConfigManager.getInstance().getTitanSkinStarConfMap().get(titan.getType());
		if(starConf != null) {
			for(int i =1;i <= starCount;i++) {
				TitanSkinStarLevelConf levelConf = starConf.geTitanSkinStarLevelConf(i);
	    		if(levelConf != null) {
	    			power += levelConf.getPower();
	    		}
			}
		}
		
		return power;
    }
    
    public int getTitanSkinTotalStar(Titan titan) {
    	List<TitanSkin> skinList = getTitanSkinsByType(titan.getUserId(), titan.getType());
		int starCount = 0;
		for(TitanSkin skin: skinList) {
			if(skin != null) {
				starCount += skin.getLevel();
			}
		}
		return starCount;
    }
    
    public int getTitanSkinPower(TitanSkin skin) {
    	int power = 0;
    	TitanSkinConf skinConf = ConfigManager.getInstance().getTitanSkinConfMap().get(skin.getGid());
    	if(skinConf != null) {
    		TitanSkinLevelConf levelConf = skinConf.geTitanSkinLevelConf(skin.getLevel());
    		if(levelConf != null) {
    			power += levelConf.getPower();
    		}
    	}
    	return power;
    }

    public int getTitanPower(long userId, int titanGid) {
        Titan titan = getTitanByGid(userId, titanGid);
        if (titan == null) {
            return -1;
        }
        return getTitanPower(titan);
    }
    
    public int getTitanPower(Titan titan) {
    	int power = 0;
    	
    	 WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(titan.getGid());
         if (conf != null) {
             power = power + ((int) conf.getPower());
             TitanAdvanceConf advConf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(conf.getWtype(), titan.getAdvanceLevel());
             if (advConf != null) {
                 power = power + advConf.getFightPower().get(titan.getAdvanceStage());
             }
         }

         List<TitanSkill> skills = Lists.newArrayList();
         skills.addAll(this.getInUseActiveTitanSkills(titan.getUserId(), titan.getType()));
         skills.addAll(this.getInUsePassiveTitanSkills(titan.getUserId(), titan.getType()));
         for (TitanSkill skill : skills) {
             PassiveSpellConf skillConf = TitanConfManager.getInstance().getTitanSkill(skill.getGid(), skill.getLevel());
             if (skillConf != null ) {
                 power += skillConf.getFightPower();
             }
             int star = getTitanSkillStar(titan.getUserId(), skill.getGid());
             if (star > 0) {
                 TitanSkillStarConf starConf = ConfigManager.getInstance().getTitanSkillStarConfMap().get(skill.getGid());
                 if (starConf != null) {
                     TitanSkillStarLevelConf starLvConf = starConf.getLevelConfByStar(star);
                     if (starLvConf != null && skill.getLevel() >= Math.max(0, starLvConf.getRequireSkillLevel() - 1)) {
                         power += starLvConf.getFightPower();
                     }
                 }
             }
         }
         List<TitanSkin> skins = getTitanSkinsByType(titan.getUserId(), titan.getType());
         for(TitanSkin skin : skins) {
        	 if(skin != null) {
        		 power += getTitanSkinPower(skin);
        	 }
         }
         power += getTitanSkinStarCollectPower(titan);
         
         //泰坦装备战力
         List<TitanEquipPart> equipParts = TitanService.instance.getEquipPartsByTitanType(titan.getUserId(), titan.getType());
         for(TitanEquipPart part : equipParts) {
        	 TitanEquipPartsLevelConf levelConf = TitanConfManager.getInstance().getEquipPartsLevelConf(part.getGid(), part.getLevel());
        	 power += levelConf.getPower();
         }
         
         List<TitanEquipSkill> equipSkills = TitanService.instance.getEquipSkillsByTitanType(titan.getUserId(), titan.getType());
         for(TitanEquipSkill equipSkill : equipSkills) {
        	 TitanEquipSkillsLevelConf lvConf = TitanConfManager.getInstance().getEquipSkillLevelConf(equipSkill.getGid(), equipSkill.getLevel());
        	 power += lvConf.getPower();
         }
         return power;
    }

    public void titanToBattle(Titan titan,long troopId) {
        if (titan == null || titan.getStatus() != TitanStatus.active || !titan.isIdle()) {
            return;
        }
        titan.setTroopId(troopId);
        this.updateTitan(titan);
    }

    public void titanBack(long userId, long troopId) {
    	  List<Titan> titans = getTitans(userId);
    	  for(Titan titan : titans) {
    		  if(titan != null && titan.getTroopId() == troopId) {
    			  titan.setTroopId(0);
    			  this.updateTitan(titan);
    		  }
    	  }
    }

    public boolean soldiersConstainsTitan(Map<Integer, Integer> soldiers) {
        for (Integer gid : soldiers.keySet()) {
            if (GlobalType.isTitan(gid)) {
                return true;
            }
        }
        return false;
    }

    public void checkTroopUseTitanStamina(UserInfo user, TroopInfo troopInfo, MarchType marchType, long destNodeId) {
        List<Titan> titans = this.getTitans(user.getId());
        if(titans.size() == 0)
        	return;
        
        MapNode destNode = MapNodeManager.getInstance().getMapNodeRead(destNodeId);
        boolean needCost = false;
        switch (marchType) {
        case attack:
        case rally:
        case joinRally:
            needCost = destNode.isCity() || destNode.isAllianceNode();
            break;
        default:
            break;
        }
    	for(Titan titan : titans) {
    		if(troopInfo.getSoldiers().containsKey(titan.getGid())) {
    			 Assertion.isTrue(titan.getStatus() == TitanStatus.active, RPCErrorType.ErrorDataError, "user %d titan is not active, troop %d", user.getId(), titan.getTroopId());
    			 Assertion.isTrue(titan.isIdle(), RPCErrorType.ErrorDataError, "user %d titan is already in use, troop %d", user.getId(), titan.getTroopId());
    			 if(needCost) {
    				 TitanService.instance.refreshStamina(user);
    				 Assertion.isTrue(titan.getStamina() >= GlobalConf.instance.getTitanMarchingStaminaMin(), RPCErrorType.ErrorDataError, "user %d titan %d stamina not enough, current %d", user.getId(), titan.getGid(),titan.getStamina());
    			 }
    			 
	             titanToBattle(titan, troopInfo.getId());
    		}
    	}
           
    }


    public String getSpyPetName(long userId) {
//        Pet pet = this.getPet(userId);
//        if (pet != null && pet.getGid() > 0) {
//            return pet.getName();
//        }
        return "";
    }

    public List<SpyTitan> getSpyTitanList(long userId) {
        return getSpyTitanList(userId, 0L);
    }

    public List<SpyTitan> getSpyTitanList(long userId, long troopId) {
        List<SpyTitan> ret = Lists.newArrayList();
        List<Titan> titans = this.getTitans(userId);
        for(Titan titan : titans) {
        	if(titan.getStatus() == TitanStatus.active && titan.getTroopId() == troopId) {
        		SpyTitan spyTitan = new SpyTitan();
        		spyTitan.type = titan.getType();
        		spyTitan.advanceLv = titan.getAdvanceLevel();
        		spyTitan.gid = titan.getGid();
        		ret.add(spyTitan);
        	}
        }
        return ret;
    }

    public List<Integer> getSpyPetSkillList(long userId) {
//        UserInfo user = AccountService.instance.getUserInfo(userId);
//        List<Integer> ret = Lists.newArrayList();
//        List<ViewPetSkill> skills = this.createPetSkillView(user);
//        for (ViewPetSkill skill : skills) {
//            if (skill.active) {
//                ret.add(skill.gid);
//                ret.add(skill.level);
//            }
//        }
//        return ret;
    	return null;
    }

	public void activeTitan(UserInfo user, int type) {
		Titan titan = this.getTitan(user.getId(),type);
        if (titan == null || titan.getStatus() == TitanStatus.active) {
            return;
        }
        Assertion.isTrue(titan!= null && titan.getStatus() == TitanStatus.inactive,RPCErrorType.ErrorDataError, "titan already active %d", type);
        
        Map<Integer, List<TitanConf>> titanMap = ConfigManager.getInstance().getTitanConfMap();
        List<TitanConf> titanConfs = titanMap.get(type);
        TitanConf titanConf = titanConfs.get(0);
        int needCityLv = titanConf.getActiveCityLv();
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        Assertion.notNull(worldUser,RPCErrorType.ErrorDataError, "worldUser is null");
        Assertion.isTrue(worldUser.getCityLevel() >= needCityLv, RPCErrorType.ErrorCityLevelLimit, "city level error! required %d , current %d",
        		needCityLv, worldUser.getCityLevel());
        
        if (titanConf.isCostActiveType()) {
            List<Reward> costItem = titanConf.getCostItem();
            List<Reward> realCost = Lists.newArrayList();
            for(Reward reward : costItem) {
                realCost.add(new Reward(reward.getId(), reward.getLevel()-1, reward.getCount()));
            }
            
            RewardService.getInstance().pay(user, realCost);
        } else {
            Assertion.isTrue(titan.getFinishTime() > 0, RPCErrorType.ErrorDataError, "titan not in active countdown type %d", type);
            Assertion.isTrue(Time.nowInt() >= titan.getFinishTime(), "titan active countdown %d now %d", titan.getFinishTime(), Time.nowInt());
        }
        
        titan.setStatus(TitanStatus.active);
        this.checkUserTitanSkill(user, titan);
        UserStatisticService.instance.refreshTitan(user.getId());
        updateTitan(titan);
        
        CityService.instance.refreshUserEffects(user);
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.ActiveTitan, titan.getType());
	}
	
	public void activeTitanCountdown(UserInfo user, int type) {
	    Titan titan = this.getTitan(user.getId(),type);
        if (titan == null || titan.getStatus() == TitanStatus.active) {
            return;
        }
        Assertion.isTrue(titan!= null && titan.getStatus() == TitanStatus.inactive,RPCErrorType.ErrorDataError, "titan already active %d", type);
        Map<Integer, List<TitanConf>> titanMap = ConfigManager.getInstance().getTitanConfMap();
        List<TitanConf> titanConfs = titanMap.get(type);
        TitanConf titanConf = titanConfs.get(0);
        int needCityLv = titanConf.getActiveCityLv();
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        Assertion.notNull(worldUser,RPCErrorType.ErrorDataError, "worldUser is null");
        Assertion.isTrue(worldUser.getCityLevel() >= needCityLv, RPCErrorType.ErrorCityLevelLimit, "city level error! required %d , current %d",
                needCityLv, worldUser.getCityLevel());
        Integer activeTime = titanConf.getActiveTime();
        Assertion.notNull(activeTime, RPCErrorType.ErrorDataError, "titan not countdown active type %d", type);
        Assertion.isTrue(titan.getFinishTime() == 0, RPCErrorType.ErrorDataError, "titan already in countdown %d", type);
        titan.setFinishTime(Time.nowInt() + titanConf.getActiveTime());
        // 旧的ABtest引导，现废弃
//        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
//        if (userInfoExt != null && userInfoExt.getTutorialIndex() > 0) {
//            RewardService.getInstance().pay(user, GlobalConf.instance.getTitanOpenCost());
//        }
        updateTitan(titan);
        CommonResponse.getUpdate(user.getId()).titans = ViewService.instance.createAllTitanView(user.getId());
	}
	
	/**
	 * 购买泰坦经验卡
	 * @param user
	 * @param type
	 */
	public void buyTitanStamina(UserInfo user, int type) {
		Titan titan = this.getTitan(user.getId(),type);
		Assertion.notNull(titan, RPCErrorType.ErrorDataError, "titan is null type %d",type);
		UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
		
    	if(userInfoExt!=null && !Time.isSameDay(userInfoExt.getGoldBuyTitanStaminaTime(), Time.nowLong())) {
    		List<Titan> titanList = this.getTitans(user.getId());
    		for(Titan t : titanList) {
		   		t.setGoldBuyStaminaCount(0);
		   		this.updateTitan(t);
	       	}
    	}
		
		int currentBuyCount = titan.getGoldBuyStaminaCount();
		Assertion.isTrue(GlobalConf.instance.getTitanStaminaBuyCount() > currentBuyCount, RPCErrorType.ErrorDataError, "buy count max %d",currentBuyCount);
		
		int costMojo = 300;
		if(currentBuyCount >= GlobalConf.instance.getTitanStaminaCost().size()) {
			costMojo = GlobalConf.instance.getTitanStaminaCost().get(GlobalConf.instance.getTitanStaminaCost().size() - 1);
		}else {
			costMojo = GlobalConf.instance.getTitanStaminaCost().get(currentBuyCount);
		}
		
		titan.setStamina(titan.getStamina() + 50);
		titan.setGoldBuyStaminaCount(titan.getGoldBuyStaminaCount() + 1);
		this.updateTitan(titan);
		
		
		RewardService.getInstance().pay(user, GlobalType.mojo.id(), costMojo);
		userInfoExt.setGoldBuyTitanStaminaTime(Time.nowLong());
		AccountExtService.instance.update(userInfoExt);
	}

	/**
	 * 重置泰坦技能
	 * @param user
	 * @param skillGid
	 */
	public void resetSkill(UserInfo user, int skillGid) {
		TitanSkill skill = getTitanSkillByGid(user.getId(), skillGid);
        List<Reward> totalCost = Lists.newArrayList();
        for(int i = 0 ; i < skill.getLevel(); i ++) {
        	TitanPassiveSpellConf levelConf = TitanConfManager.getInstance().getTitanSkill(skill.getGid(), i);
        	List<Reward> costItem = levelConf.getCostItem();
        	totalCost.addAll(costItem);
        }
        
        List<Reward> realCost = RewardUtil.combine(totalCost);
        List<Reward> itemReturns = Lists.newArrayList();
        for(Reward reward : realCost) {
        	itemReturns.add(new Reward(reward.getId(), reward.getLevel()-1, (int)(reward.getCount()*GlobalConf.instance.getTitanSkillReturn())));
        }
        
        skill.setLevel(0);
        RewardService.getInstance().giveRewards(user, itemReturns);
        
        Titan titan = TitanService.instance.getTitan(user.getId(), skill.getTitanType());
        if(titan != null) {
        	this.updateTitan(titan);
        }
        
        this.updateTitanSkill(skill);
        CityService.instance.refreshUserEffects(user);
        UserStatisticService.instance.refreshTitan(user.getId());
	}

	
	public AllianceChat shareTitan(UserInfo user, int type) {
		Titan titan = getTitan(user.getId(), type);
		Assertion.notNull(titan, RPCErrorType.ErrorDataError, "shareTitan is null userId: %d,type : %d",user.getId(),type);
		AllianceChat chatMsg = ChatService.instance.addShareTitanMessage(user, new TitanShareInfo(titan));
		return chatMsg;
	}
	
    public AllianceChat shareTitan(UserInfo user, RPCTitanShare.Request request) {
        Titan titan = getTitan(user.getId(), request.type);
        Assertion.notNull(titan, RPCErrorType.ErrorDataError, "shareTitan is null userId: %d,type : %d", user.getId(), request.type);
        TitanShareInfo titanShareInfo = new TitanShareInfo(titan);
        titanShareInfo.setEquipGid(request.equipGid);
        AllianceChat chatMsg = ChatService.instance.addShareTitanMessage(user, titanShareInfo);
        return chatMsg;
    }
	
	public AllianceChat shareTitanSkin(UserInfo user, int gid) {
		TitanSkin titanSkin = getTitanSkinsByGid(user.getId(), gid);
		Assertion.notNull(titanSkin, RPCErrorType.ErrorDataError, "shareTitanSkin is null userId: %d,type : %d",user.getId(), gid);
		Titan titan = getTitan(user.getId(), titanSkin.getTitanType());
        Assertion.notNull(titan, RPCErrorType.ErrorDataError, "shareTitanSkin is null userId: %d, type : %d",user.getId(), titanSkin.getTitanType());
        TitanShareInfo titanShareInfo = new TitanShareInfo(titan);
        titanShareInfo.setTitanSkin(titanSkin);
        AllianceChat chatMsg = ChatService.instance.addShareTitanSkinMessage(user, titanShareInfo);
		return chatMsg;
	}
    
    public AllianceChat shareTitanSkin(UserInfo user, RPCTitanSkinShare.Request request) {
        TitanSkin titanSkin = getTitanSkinsByGid(user.getId(), request.gid);
        Assertion.notNull(titanSkin, RPCErrorType.ErrorDataError, "shareTitanSkin is null userId: %d,type : %d",user.getId(), request.gid);
        Titan titan = getTitan(user.getId(), titanSkin.getTitanType());
        Assertion.notNull(titan, RPCErrorType.ErrorDataError, "shareTitanSkin is null userId: %d, type : %d",user.getId(), titanSkin.getTitanType());
        TitanShareInfo titanShareInfo = new TitanShareInfo(titan);
        titanShareInfo.setTitanSkin(titanSkin);
        titanShareInfo.setEquipGid(request.equipGid);
        int skinTotalStar = getTitanSkinTotalStar(titan);
        titanShareInfo.setSkinTotalStar(skinTotalStar);
        AllianceChat chatMsg = ChatService.instance.addShareTitanSkinMessage(user, titanShareInfo);
        return chatMsg;
    }
	
	public void paySuccess(UserInfo user, int type) {
	    Titan titan = getTitan(user.getId(), type);
	    titan.setFinishTime(Time.nowInt());
	    activeTitan(user, type);
	}
	
	public void titanSkinCompose(UserInfo user, int gid) {
		TitanSkinConf titanSkinConf = ConfigManager.getInstance().getTitanSkinConfMap().get(gid);
		Assertion.notNull(titanSkinConf, RPCErrorType.ErrorDataError, "titanSkinConf is null %d",gid);
		TitanSkinLevelConf minSkinLevelConf = titanSkinConf.getMinLevelConf();
		
		Titan titan = this.getTitan(user.getId(),minSkinLevelConf.getTitanType());
        Assertion.isTrue(titan!= null , "titan is null %d",minSkinLevelConf.getTitanType());
        
        int costGid = minSkinLevelConf.getItemGid();
        int costCount = minSkinLevelConf.getItemNum();
        
        RewardService.getInstance().pay(user, costGid, costCount, 0);
         
        
        TitanSkin skin = new TitanSkin();
        skin.setGid(gid);
        skin.setLevel(0);
        skin.setUserId(user.getId());
        skin.setTitanType(minSkinLevelConf.getTitanType());
        
        TitanService.instance.createTitanSkin(skin);
        CityService.instance.refreshUserEffects(user);
        UserStatisticService.instance.refreshTitan(user.getId());
        CommonResponse.addUpdateView(titan.getUserId(), ViewService.instance.createTitanView(titan));
	}

	public List<TitanSkin> getTitanSkinsByType(long userId, int type) {
		List<TitanSkin> result = Lists.newArrayList();
		List<TitanSkin> titanSkins = getTitanSkins(userId);
		for(TitanSkin skin : titanSkins) {
			if(skin.getTitanType() == type) {
				result.add(skin);
			}
		}
		return result;
	}
	
	public TitanSkin getTitanSkinsByGid(long userId, int gid) {
		List<TitanSkin> titanSkins = getTitanSkins(userId);
		for(TitanSkin skin : titanSkins) {
			if(skin.getGid() == gid) {
				return skin;
			}
		}
		return null;
	}
	
	public List<TitanSkin> getTitanSkins(long userId){
		return this.findByOwnerId(TitanSkin.class, userId);
	}

	public List<Integer> getTitanBattleExtraEffect(long userId) {
	    List<Integer> ret = Lists.newArrayList();
	    UserInfo user = AccountService.instance.getUserInfo(userId);
	    Map<Integer, Integer> effects = getTitanSkinEffects(user);
	    for (Entry<Integer, Integer> entry : effects.entrySet()) {
	        int gid = entry.getKey();
	        int value = entry.getValue();
	        if (IdEnum.tryGet(TechEffectType.class, gid) == null) {
                ret.add(gid);
                ret.add(value);
            }
	    }
	    effects = getTitanSkinStarEffects(user);
	    for (Entry<Integer, Integer> entry : effects.entrySet()) {
            int gid = entry.getKey();
            int value = entry.getValue();
            if (IdEnum.tryGet(TechEffectType.class, gid) == null) {
                ret.add(gid);
                ret.add(value);
            }
        }
	    return ret;
	}
	
	public Map<Integer, Integer> getTitanSkinEffects(UserInfo user) {
		Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
		
		List<TitanSkin> skins = getTitanSkins(user.getId());
		for(TitanSkin skin: skins) {
			Map<Integer,Integer> skinEffectsMap = getSkinEffectMap(skin);
			effects = GameUtility.add(effects, skinEffectsMap);
		}
    	return effects;
	}

	private Map<Integer, Integer> getSkinEffectMap(TitanSkin skin) {
		Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
		if(skin != null) {
			TitanSkinConf conf = ConfigManager.getInstance().getTitanSkinConfMap().get(skin.getGid());
			TitanSkinLevelConf levelConf = conf.geTitanSkinLevelConf(skin.getLevel());
			if(levelConf != null) {
				effects = GameUtility.convertIntListToMap(levelConf.getAttributeEffect());
			}
		}
		return effects;
	}
	
	private Map<Integer, Integer> getSkinStarEffectMap(Titan titan) {
		Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
		List<TitanSkin> skinList = getTitanSkinsByType(titan.getUserId(), titan.getType());
		int starCount = 0;
		for(TitanSkin skin: skinList) {
			if(skin != null) {
				starCount += skin.getLevel();
			}
		}
		TitanSkinStarConf starConf = ConfigManager.getInstance().getTitanSkinStarConfMap().get(titan.getType());
		
		for(int i=1;i<=starCount;i++) {
			TitanSkinStarLevelConf levelConf = starConf.geTitanSkinStarLevelConf(i);
			if(levelConf != null) {
				effects = GameUtility.add(effects, GameUtility.convertIntListToMap(levelConf.getAttributeEffect()));
			}
		}
		return effects;
	}
	
	/**
	 * 泰坦皮肤总星数效果值
	 * @param user
	 * @return
	 */
	public Map<Integer, Integer> getTitanSkinStarEffects(UserInfo user) {
		Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
		List<Titan> titans = getTitans(user.getId());
		for(Titan titan : titans) {
			if(titan != null && titan.getStatus() == TitanStatus.active) {
				Map<Integer,Integer> titanStarEffects = getSkinStarEffectMap(titan);
				effects = GameUtility.add(effects, titanStarEffects);
			}
		}
    	return effects;
	}

	/**
	 * 穿戴泰坦皮肤
	 * @param user
	 * @param skinGid
	 * @param titanType
	 */
	public void titanSkinWear(UserInfo user, int skinGid, int titanType) {
		Titan titan = getTitan(user.getId(), titanType);
		Assertion.notNull(titan, RPCErrorType.ErrorDataError, "user %d titan is null type %d",user.getId(),titanType);
		TitanSkin skin = getTitanSkinsByGid(user.getId(), skinGid);
		if(skinGid > 0) {//如果传的gid大于0 再去判断是否存在此皮肤 如果=0代表卸下
			Assertion.notNull(skin, RPCErrorType.ErrorDataError, "user %d titanSkin is null skinGid %d",user.getId(),skinGid);
		}
		titan.setWearSkin(skinGid);
		this.updateTitan(titan);
		WorldUserManager.getInstance().refreshUser(user.getId());
	}

	/**
	 * 泰坦皮肤升级
	 * @param user
	 * @param skinGid
	 */
	public void titanSkinStarUp(UserInfo user, int skinGid) {
		TitanSkin skin = getTitanSkinsByGid(user.getId(), skinGid);
		Assertion.notNull(skin, RPCErrorType.ErrorDataError, "user %d titanSkin is null skinGid %d",user.getId(),skinGid);
		TitanSkinConf skinConf = ConfigManager.getInstance().getTitanSkinConfMap().get(skinGid);
		TitanSkinLevelConf nextLevelConf = skinConf.geTitanSkinLevelConf(skin.getLevel() + 1);
		Assertion.notNull(nextLevelConf, RPCErrorType.ErrorDataError, "user %d titanSkin %d is maxLevel ",user.getId(),skinGid);
		
		Reward cost = new Reward(nextLevelConf.getItemGid(), nextLevelConf.getItemNum());
		RewardService.getInstance().pay(user, cost);
		
		skin.setLevel(skin.getLevel() + 1);
		this.updateTitanSkin(skin);
		
		CityService.instance.refreshUserEffects(user);
		UserStatisticService.instance.refreshTitan(user.getId());
		Titan titan = getTitan(skin.getUserId(), skin.getTitanType());
		if(titan != null) {
			CommonResponse.addUpdateView(titan.getUserId(), ViewService.instance.createTitanView(titan));
		}
	}

	public void titanSkinExchange(UserInfo user, int oldGid, int targetGid, int count) {
		Reward cost = new Reward(oldGid, count);
		RewardService.getInstance().pay(user, cost);
		Reward exChangeReward = new Reward(targetGid,count);
		RewardService.getInstance().giveReward(user, exChangeReward);
	}
	
	public double getTitanBattleReduce(Map<Integer, Integer> soliders, long userId) {
		UserInfo userInfo = AccountService.instance.getUserInfo(userId);
		if(userInfo == null)
			return 0;
		int maxLevel = 0;
		Map<Integer, Integer> userSolidersMap = ArmyService.instance.getMineWarSolider(userInfo);
		if(userSolidersMap != null) {
			for(Integer gid : userSolidersMap.keySet()) {
				if(GlobalType.isTitan(gid) || GlobalType.isFighter(gid))
					continue;
				WarriorConf conf = ConfigManager.getInstance().getWarriorConfMap().get(gid);
				int level = conf.getLevel();
				if(level > maxLevel) {
					maxLevel = level;
				}
			}
		}
		LoggerService.debug("getTitanBattleReduce user :{},maxLevel:{}",userId,maxLevel);
		int reduceSoliderLv = GlobalConf.instance.getTitanBattleReduceMap().get(maxLevel + 1);
		
		int reduceSoliderPop = 0;
		for(Entry<Integer,Integer> entry : soliders.entrySet()) {
			int gid = entry.getKey();
			int count = entry.getValue();
			if(GlobalType.isTitan(gid) || GlobalType.isFighter(gid))
				continue;
			WarriorConf conf = ConfigManager.getInstance().getWarriorConfMap().get(gid);
			int level = conf.getLevel();
			if(level + 1 <= reduceSoliderLv) {
				reduceSoliderPop += WarriorConfManager.getInstance().getWarriorPopulation(gid) * count;
			}
		}
		
		int troopLimit = TroopService.instance.getTroopSoliderCountLimit(userInfo, BattleService.instance.serverInCrossWar());
		
		double reducePopPer = ((double)reduceSoliderPop) / troopLimit;
		
		double reducePer = 1 - Math.min(1, reducePopPer/0.3)*0.8;
		LoggerService.debug("getTitanBattleReduce user:{}, reduceSoliderPop:{} , troopLimit:{},reducePer :{}",userId,reduceSoliderPop,troopLimit,reducePer);
		return reducePer;
	}

    public double getTitanPopReduce(Map<Integer, Integer> soldiers) {
        int pop = WarriorConfManager.getInstance().getWarriorPopulation(soldiers);
        List<Integer> lst = GlobalConf.instance.getTitanPopReduce();
        if (lst == null || lst.size() == 0 || lst.size() % 2 != 0) {
            return 0;
        }
        int reduce = 0;
        for (int i = 0; i < lst.size(); i += 2) {
            if (pop >= lst.get(i)) {
                reduce = lst.get(i + 1);
            } else {
                break;
            }
        }
        return 1 - reduce / ConstantConfig.base_percent_value;
    }
	
	
	public List<TitanEquip> getEquipsByType(long userId, int type) {
		List<TitanEquip> result = Lists.newArrayList();
		List<TitanEquip> titanEquips = getEquips(userId);
		for(TitanEquip equip : titanEquips) {
			if(equip.getTitanType() == type) {
				result.add(equip);
			}
		}
		return result;
	}
	
	public TitanEquip getEquipByGid(long userId, int gid) {
		List<TitanEquip> titanEquips = getEquips(userId);
		for(TitanEquip equip : titanEquips) {
			if(equip.getGid() == gid) {
				return equip;
			}
		}
		return null;
	}
	
	public List<TitanEquip> getEquips(long userId){
		return this.findByOwnerId(TitanEquip.class, userId);
	}
	
	public TitanEquipPart getEquipPartByGid(long userId,int gid) {
		List<TitanEquipPart> parts = getEquipParts(userId);
		for(TitanEquipPart part : parts) {
			if(part.getGid() == gid) {
				return part;
			}
		}
		
		return null;
	}
	
	public List<TitanEquipPart> getEquipParts(long userId){
		return this.findByOwnerId(TitanEquipPart.class, userId);
	}
	
	public List<TitanEquipPart> getEquipPartsByTitanType(long userId, int type) {
		List<TitanEquipPart> result = Lists.newArrayList();
		List<TitanEquipPart> titanEquipParts = getEquipParts(userId);
		for(TitanEquipPart equipPart : titanEquipParts) {
			if(equipPart.getTitanType() == type) {
				result.add(equipPart);
			}
		}
		return result;
	}
	
	
	public List<TitanEquipSkill> getEquipSkillsByTitanType(long userId, int type) {
		List<TitanEquipSkill> result = Lists.newArrayList();
		List<TitanEquipSkill> titanEquipSkills = getEquipSkills(userId);
		for(TitanEquipSkill equipSkill : titanEquipSkills) {
			if(equipSkill.getTitanType() == type) {
				result.add(equipSkill);
			}
		}
		return result;
	}
	
	public TitanEquipSkill getEquipSkillByGid(long userId,int gid) {
		List<TitanEquipSkill> skills = getEquipSkills(userId);
		for(TitanEquipSkill skill : skills) {
			if(skill.getGid() == gid) {
				return skill;
			}
		}
		
		return null;
	}
	
	
	
	public List<TitanEquipSkill> getEquipSkills(long userId){
		return this.findByOwnerId(TitanEquipSkill.class, userId);
	}
	
	public void createTitanEquip(TitanEquip titanEquip) {
        this.storageManager.create(titanEquip);
        CommonResponse.addCreateView(titanEquip.getUserId(), ViewService.instance.createTitanEquipView(titanEquip));
    }
	
	public void createTitanEquipPart(TitanEquipPart titanEquipPart) {
        this.storageManager.create(titanEquipPart);
        CommonResponse.addCreateView(titanEquipPart.getUserId(), ViewService.instance.createTitanEquipPartView(titanEquipPart));
    }
	
	public void updateEquipPart(TitanEquipPart part) {
        this.storageManager.update(part);
        CommonResponse.addUpdateView(part.getUserId(), ViewService.instance.createTitanEquipPartView(part));
    }
	
	public void createTitanEquipSkill(TitanEquipSkill titanEquipSkill) {
        this.storageManager.create(titanEquipSkill);
        CommonResponse.addCreateView(titanEquipSkill.getUserId(), ViewService.instance.createTitanEquipSkillView(titanEquipSkill));
    }
	
	public void updateEquipSkill(TitanEquipSkill equipSkill) {
        this.storageManager.update(equipSkill);
        CommonResponse.addUpdateView(equipSkill.getUserId(), ViewService.instance.createTitanEquipSkillView(equipSkill));
    }
	
	
	public void checkTitanEquip(UserInfo user) {
        List<Titan> titans = TitanService.instance.findByOwnerId(Titan.class, user.getId());
        for(Titan titan : titans) {
        	createEquipAndPars(titan);
        	
        }
    }
	
	public void createEquipAndPars(Titan titan) {
		WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(titan.getGid());
    	int advanceLevel = titan.getAdvanceLevel();
		for(int lv = 0; lv <= advanceLevel; lv++) {
			TitanAdvanceConf advanceConf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(warriorConf.getWtype(), lv);
			if(advanceConf != null && advanceConf.getEquipGid() > 0) {
				if(lv < advanceLevel ||(lv == advanceLevel && titan.getAdvanceStage() >= advanceConf.getEquipUnlock())) {
					TitanEquip titanEquip = getEquipByGid(titan.getUserId(), advanceConf.getEquipGid());
    				if(titanEquip == null) {
    					titanEquip = new TitanEquip();
    					titanEquip.setGid(advanceConf.getEquipGid());
    					titanEquip.setUserId(titan.getUserId());
    					titanEquip.setTitanType(titan.getType());
    					
    					this.createTitanEquip(titanEquip);
    					
    					List<TitanEquipPartsConf> partsConfs = TitanConfManager.getInstance().getEquipPartsConfs(advanceConf.getEquipGid());
    					for(TitanEquipPartsConf conf : partsConfs) {
    						TitanEquipPart part = getEquipPartByGid(titan.getUserId(), conf.getGid());
    						if(part == null) {
    							part = new TitanEquipPart();
    							part.setGid(conf.getGid());
    							part.setEquipGid(advanceConf.getEquipGid());
    							part.setTitanType(titan.getType());
    							part.setUserId(titan.getUserId());
    							part.setLevel(1);
    							
    							createTitanEquipPart(part);
    						}
    					}
    					
    					createEquipSkill(titan.getUserId(),advanceConf.getEquipGid());
    				}
				}
				
			}
		}
	}
	
	
	
	public void upgradeEquipPart(UserInfo user, int partGid) {
		
		TitanEquipPart part = getEquipPartByGid(user.getId(), partGid);
		
		Assertion.notNull(part, RPCErrorType.ErrorDataError, "user %d upgrade titan equip part %d is null",user.getId(),partGid);
		int curLevel = part.getLevel();
		int maxLevel = TitanConfManager.getInstance().getEquipPartMaxLevel(partGid);
		Assertion.isTrue(curLevel < maxLevel, RPCErrorType.ErrorDataError, "user %d upgrade titan part %d ,part level %d >max level %d ", user.getId(), partGid, curLevel,
                maxLevel);
		
		TitanEquipPartsLevelConf levelConf = TitanConfManager.getInstance().getEquipPartsLevelConf(partGid, curLevel);
		
		List<Reward> costItem = levelConf.getCostItem();
        List<Reward> realCost = Lists.newArrayList();
        for(Reward reward : costItem) {
        	realCost.add(new Reward(reward.getId(), reward.getLevel()-1, reward.getCount()));
        }
        RewardService.getInstance().pay(user, realCost);
        
        TitanLog titanLog = new TitanLog();
        titanLog.setUserId(user.getId());
        titanLog.setEquipPartPreLv(curLevel);
        part.setLevel(curLevel + 1);
        
        this.updateEquipPart(part);
        
        titanLog.setEquipPartAfterLv(curLevel + 1);
        titanLog.setName("upgrade_titan_equipPart");
        titanLog.setUserId(user.getId());
        titanLog.setType(levelConf.getTitanType());
        titanLog.setOperateTime(Time.nowInt());
        titanLog.setGid(partGid);
        TitanService.instance.createTitanLog(titanLog);
        
        CityService.instance.refreshUserEffects(user);
        UserStatisticService.instance.refreshTitan(user.getId());
        Titan titan = getTitan(user.getId(), part.getTitanType());
        CommonResponse.addUpdateView(titan.getUserId(), ViewService.instance.createTitanView(titan));
    }

	/**
	 * 	先创建出来0级的技能 表示未激活
	 * @param userId
	 * @param equipGid
	 */
	private void createEquipSkill(long userId,int equipGid) {
		TitanEquipSkillsConf skillsConf = TitanConfManager.getInstance().getEquipSkillsConf(equipGid);
		TitanEquipSkill skill = getEquipSkillByGid(userId, skillsConf.getGid());
		TitanEquipSkillsLevelConf firstLevelConf = skillsConf.getLevelConfs().get(0);
		if(skill == null) {
			skill = new TitanEquipSkill();
			skill.setEquipGid(equipGid);
			skill.setUserId(userId);
			skill.setGid(skillsConf.getGid());
			skill.setTitanType(firstLevelConf.getTitanType());
			skill.setLevel(firstLevelConf.getLevel());
			
			createTitanEquipSkill(skill);
		}
	}
	
	public int getEquipPartsLvSum(long userId,int equipGid) {
		int lvSum = 0;
		List<TitanEquipPart> equipParts = getEquipParts(userId);
		for(TitanEquipPart part : equipParts) {
			if(part.getEquipGid() == equipGid) {
				lvSum += part.getLevel();
			}
		}
		
		return lvSum;
	}

	public void upgradeEquipSkill(UserInfo user, int gid) {
		TitanEquipSkill skill = getEquipSkillByGid(user.getId(), gid);
		
		Assertion.notNull(skill, RPCErrorType.ErrorDataError, "user %d upgrade titan equip skill %d is null",user.getId(),gid);
		int curLevel = skill.getLevel();
		int maxLevel = TitanConfManager.getInstance().getEquipSkillMaxLevel(gid);
		Assertion.isTrue(curLevel < maxLevel, RPCErrorType.ErrorDataError, "user %d upgrade titan skill %d , level %d >max level %d ", user.getId(), gid, curLevel,
                maxLevel);
		
		TitanEquipSkillsConf conf = ConfigManager.getInstance().getTitanEquipSkillsConfMap().get(gid);
		TitanEquipSkillsConf skillsConf = TitanConfManager.getInstance().getEquipSkillsConf(conf.getEquipGid());
		
		
		
		TitanEquipSkillsLevelConf curLevelConf = skillsConf.geTitanEquipSkillLevelConf(skill.getLevel());
		int needPartsLv = curLevelConf.getNeedLv();
		int sumLv = getEquipPartsLvSum(user.getId(), conf.getEquipGid());
		
		Assertion.isTrue(sumLv >= needPartsLv, RPCErrorType.ErrorDataError, "user %d upgrade titan skill %d , sumparts level not enough cur :%d need %d ", user.getId(), gid, sumLv,
				needPartsLv);
		
		List<Reward> costItem = curLevelConf.getCostItem();
        List<Reward> realCost = Lists.newArrayList();
        for(Reward reward : costItem) {
        	realCost.add(new Reward(reward.getId(), reward.getLevel()-1, reward.getCount()));
        }
        RewardService.getInstance().pay(user, realCost);
        
        skill.setLevel(curLevel + 1);
        
        this.updateEquipSkill(skill);
        
        TitanLog titanLog = new TitanLog();
        titanLog.setUserId(user.getId());
        titanLog.setEquipSkillPreLv(curLevel);
        
        titanLog.setEquipSkillAfterLv(curLevel + 1);
        titanLog.setName("upgrade_titan_equipSkill");
        titanLog.setUserId(user.getId());
        titanLog.setType(curLevelConf.getTitanType());
        titanLog.setOperateTime(Time.nowInt());
        titanLog.setGid(gid);
        TitanService.instance.createTitanLog(titanLog);
        
        CityService.instance.refreshUserEffects(user);
        UserStatisticService.instance.refreshTitan(user.getId());
        
        Titan titan = getTitan(user.getId(), skill.getTitanType());
        CommonResponse.addUpdateView(titan.getUserId(), ViewService.instance.createTitanView(titan));
	}

    public boolean titanLevelMax(long userId) {
        List<Titan> titanList = TitanService.instance.getTitans(userId);
        if (titanList.size() < 2) {
            return false;
        }
        boolean titanLevelMax = true;
        for (Titan titan : titanList) {
            WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(titan.getGid());
            int maxLevel = TitanConfManager.getInstance().getTitanMaxLevel(warriorConf.getWtype());
            int oldLevel = warriorConf.getLevel();
            if (oldLevel < maxLevel) {
                titanLevelMax = false;
                break;
            }
        }
        return titanLevelMax;
    }

    public boolean titanEquipPartMax(long userId) {
        List<Titan> titans = TitanService.instance.getTitans(userId);
        if (titans.size() < 2) {
            return false;
        }
        boolean titanEquipPartMax = true;
        for(Titan titan : titans) {
            List<TitanEquipPart> parts = TitanService.instance.getEquipPartsByTitanType(userId, titan.getType());
            if (parts.size() == 0) {
                titanEquipPartMax = false;
                break;
            }
            for (TitanEquipPart part : parts) {
                int curLevel = part.getLevel();
                int maxLevel = TitanConfManager.getInstance().getEquipPartMaxLevel(part.getGid());
                if (curLevel < maxLevel) {
                    titanEquipPartMax = false;
                    break;
                }
            }
        }
        return titanEquipPartMax;
    }

    public boolean titanEquipSkillMax(long userId) {
        List<Titan> titans = TitanService.instance.getTitans(userId);
        if (titans.size() < 2) {
            return false;
        }
        boolean titanEquipSkillMax = true;
        Map<Integer, TitanEquipSkillsConf> skillsConfMap = ConfigManager.getInstance().getTitanEquipSkillsConfMap();
        for (TitanEquipSkillsConf skillsConf : skillsConfMap.values()) {
            TitanEquipSkill skill = TitanService.instance.getEquipSkillByGid(userId, skillsConf.getGid());
            if (skill == null || skill.getLevel() < skillsConf.getMaxLevelConf().getLevel()) {
                titanEquipSkillMax = false;
                break;
            }
        }
        return titanEquipSkillMax;
    }

    public boolean titanSkillMax(long userId) {
        List<Titan> titans = TitanService.instance.getTitans(userId);
        if (titans.size() < 2) {
            return false;
        }
        Map<Integer, List<TitanPassiveSpellConf>> map = ConfigManager.getInstance().getTitanSpellMap();
        int maxLevel = 0;
        for (int gid : map.keySet()) {
            maxLevel = map.get(gid).size();
            break;
        }
        boolean titanSkillMax = true;
        List<TitanSkill> list = queryTitanSkills(userId);
        for (TitanSkill skill : list) {
            if (GlobalType.isTitanSkillNotOpen(skill.getGid())) {
                continue;
            }
            if (skill.getLevel() < maxLevel - 1) {
                titanSkillMax = false;
                break;
            }
        }
        return titanSkillMax;
    }

    public boolean titanUpgradeMax(long userId) {
        List<Titan> titans = TitanService.instance.getTitans(userId);
        if (titans.size() < 2) {
            return false;
        }
        boolean titanUpgradeMax = true;
        for(Titan titan : titans) {
            WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(titan.getGid());
            int maxLevel = TitanConfManager.getInstance().getTitanMaxAdvance(warriorConf.getWtype());
            int curStage = titan.getAdvanceStage();
            TitanAdvanceConf currConf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(warriorConf.getWtype(), titan.getAdvanceLevel());
            if (titan.getAdvanceLevel() < maxLevel || curStage < currConf.getRankNum()) {
                titanUpgradeMax = false;
                break;
            }
        }
        return titanUpgradeMax;
    }

    // ==================== AOZ 1.3.885: Titan Battle Skill Star-Up (RPC 20067) ====================

    private volatile boolean titanSkillStarTableReady = false;
    private final ConcurrentHashMap<Long, ConcurrentHashMap<Integer, Integer>> titanSkillStarCache =
            new ConcurrentHashMap<Long, ConcurrentHashMap<Integer, Integer>>();

    private JdbcTemplate getTitanJdbcTemplate() {
        try {
            return (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void ensureTitanSkillStarTable() {
        if (titanSkillStarTableReady) {
            return;
        }
        synchronized (this) {
            if (titanSkillStarTableReady) {
                return;
            }
            JdbcTemplate tpl = getTitanJdbcTemplate();
            if (tpl == null) {
                return;
            }
            try {
                tpl.execute(
                        "CREATE TABLE IF NOT EXISTS user_titan_skill_star (" +
                        "  user_id BIGINT NOT NULL," +
                        "  skill_gid INT NOT NULL," +
                        "  star INT NOT NULL DEFAULT 0," +
                        "  updated_at BIGINT NOT NULL DEFAULT 0," +
                        "  PRIMARY KEY (user_id, skill_gid)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
                titanSkillStarTableReady = true;
            } catch (Throwable e) {
                LoggerService.error("[TitanSkillStar] ensure table failed", e);
            }
        }
    }

    private ConcurrentHashMap<Integer, Integer> getOrLoadUserSkillStars(long userId) {
        ConcurrentHashMap<Integer, Integer> cached = titanSkillStarCache.get(userId);
        if (cached != null) {
            return cached;
        }
        ConcurrentHashMap<Integer, Integer> loaded = new ConcurrentHashMap<Integer, Integer>();
        ensureTitanSkillStarTable();
        JdbcTemplate tpl = getTitanJdbcTemplate();
        if (tpl != null && titanSkillStarTableReady) {
            try {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> rows = tpl.queryForList(
                        "SELECT skill_gid, star FROM user_titan_skill_star WHERE user_id = ?",
                        new Object[] { userId });
                if (rows != null) {
                    for (Map<String, Object> row : rows) {
                        int sgid = ((Number) row.get("skill_gid")).intValue();
                        int star = ((Number) row.get("star")).intValue();
                        loaded.put(sgid, star);
                    }
                }
            } catch (Throwable e) {
                LoggerService.error("[TitanSkillStar] load failed uid={}", userId, e);
            }
        }
        ConcurrentHashMap<Integer, Integer> prev = titanSkillStarCache.putIfAbsent(userId, loaded);
        return (prev != null) ? prev : loaded;
    }

    public int getTitanSkillStar(long userId, int skillGid) {
        if (userId <= 0 || skillGid <= 0) {
            return 0;
        }
        Integer val = getOrLoadUserSkillStars(userId).get(skillGid);
        return (val != null) ? val.intValue() : 0;
    }

    private void saveTitanSkillStar(long userId, int skillGid, int newStar) {
        getOrLoadUserSkillStars(userId).put(skillGid, newStar);
        ensureTitanSkillStarTable();
        JdbcTemplate tpl = getTitanJdbcTemplate();
        if (tpl != null && titanSkillStarTableReady) {
            long now = System.currentTimeMillis() / 1000L;
            tpl.update(
                    "INSERT INTO user_titan_skill_star (user_id, skill_gid, star, updated_at) " +
                    "VALUES (?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE star = VALUES(star), updated_at = VALUES(updated_at)",
                    new Object[] { userId, skillGid, newStar, now });
        }
    }

    public int starUpTitanSkill(UserInfo user, int skillGid) {
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "user is null");
        TitanSkill skill = getTitanSkillByGid(user.getId(), skillGid);
        if (skill == null) {
            checkTitanStatus(user);
            skill = getTitanSkillByGid(user.getId(), skillGid);
        }
        Assertion.notNull(skill, RPCErrorType.ErrorDataError,
                "user %d titan skill %d not found", user.getId(), skillGid);
        Titan titan = getTitan(user.getId(), skill.getTitanType());
        Assertion.notNull(titan, RPCErrorType.ErrorDataError,
                "user %d titan type %d not found", user.getId(), skill.getTitanType());

        TitanSkillStarConf starConf = ConfigManager.getInstance().getTitanSkillStarConfMap().get(skillGid);
        Assertion.notNull(starConf, RPCErrorType.ErrorDataError,
                "titan skill %d does not support star up", skillGid);

        int curStar = getTitanSkillStar(user.getId(), skillGid);
        int maxStar = starConf.getMaxStar();
        Assertion.isTrue(curStar < maxStar, RPCErrorType.ErrorDataError,
                "user %d titan skill %d already max star %d", user.getId(), skillGid, maxStar);

        TitanSkillStarLevelConf nextConf = starConf.getLevelConfByStar(curStar + 1);
        Assertion.notNull(nextConf, RPCErrorType.ErrorDataError,
                "titan skill %d next star %d conf missing", skillGid, curStar + 1);

        int reqSkillLv0 = Math.max(0, nextConf.getRequireSkillLevel() - 1);
        Assertion.isTrue(skill.getLevel() >= reqSkillLv0, RPCErrorType.ErrorDataError,
                "user %d titan skill %d level %d < required %d for star %d",
                user.getId(), skillGid, skill.getLevel(), reqSkillLv0, curStar + 1);

        TitanSkillStarLevelConf curConf = starConf.getLevelConfByStar(curStar);
        if (curConf != null && curConf.getStarCost() != null && !curConf.getStarCost().isEmpty()) {
            List<Reward> realCost = Lists.newArrayList();
            boolean hasAllItems = true;
            int totalItemCount = 0;
            for (Reward reward : curConf.getStarCost()) {
                int itemLv = Math.max(0, reward.getLevel() - 1);
                realCost.add(new Reward(reward.getId(), itemLv, reward.getCount()));
                totalItemCount += reward.getCount();
                ItemInfo owned = ItemService.instance.getItem(user.getId(), reward.getId(), itemLv);
                if (owned == null || owned.getCount() < reward.getCount()) {
                    hasAllItems = false;
                }
            }
            if (hasAllItems) {
                RewardService.getInstance().pay(user, realCost);
            } else {
                // 兼容沙盒模式：背包改造液不足时回退扣金币（每件 5 金币，封顶 500）
                int sandboxMojo = Math.min(500, Math.max(10, totalItemCount * 5));
                if (user.getMojoAndFreeMojo() >= sandboxMojo) {
                    RewardService.getInstance().pay(user, GlobalType.mojo.id(), sandboxMojo);
                    LoggerService.info("[TitanSkillStar] sandbox mojo fallback uid={} sgid={} mojo={}",
                            user.getId(), skillGid, sandboxMojo);
                } else {
                    // 走标准道具校验报错
                    RewardService.getInstance().pay(user, realCost);
                }
            }
        }

        int newStar = curStar + 1;
        saveTitanSkillStar(user.getId(), skillGid, newStar);

        CityService.instance.refreshUserEffects(user);
        UserStatisticService.instance.refreshTitan(user.getId());
        CommonResponse.addUpdateView(user.getId(), ViewService.instance.createTitanView(titan));
        CommonResponse.addUpdateView(user.getId(), ViewService.instance.createTitanSkillView(skill));

        TitanLog titanLog = new TitanLog();
        titanLog.setName("star_up_titan_skill");
        titanLog.setUserId(user.getId());
        titanLog.setGid(titan.getGid());
        titanLog.setType(titan.getType());
        titanLog.setBeforeSkillLevel(curStar);
        titanLog.setAfterSkillLevel(newStar);
        titanLog.setOperateTime(Time.nowInt());
        createTitanLog(titanLog);

        LoggerService.info("[TitanSkillStar] uid={} titanType={} sgid={} star {} -> {}",
                user.getId(), titan.getType(), skillGid, curStar, newStar);
        return newStar;
    }

}
