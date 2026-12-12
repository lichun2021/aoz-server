package com.camelgames.doomsdayserver.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceReparation;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserProtect;
import com.camelgames.doomsdayserver.bean.UserProtectLog;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.bean.mail.UserProtectMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.UserProtectConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.service.activity.common.SlaughterCarnivalActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class UserProtectService {

    public static UserProtectService instance;

    protected GameStorageManager storageManager;

    public UserProtectService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends EntryObject> void create(T t) {
        this.storageManager.create(t);
    }

    public <T extends EntryObject> void delete(T t) {
        this.storageManager.delete(t);
    }

    public <T extends EntryObject> void update(T t) {
        this.storageManager.update(t);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }

    public UserProtect findUserProtect(long userId, int index) {
        UserProtect ret = null;
        List<UserProtect> protects = this.findByOwnerId(UserProtect.class, userId);
        for (UserProtect protect : protects) {
            if (protect.getIndex() == index) {
                ret = protect;
                break;
            }
        }
        if (ret == null) {
            ret = new UserProtect();
            ret.setUserId(userId);
            ret.setIndex(index);
            this.create(ret);
        }
        return ret;
    }

    public void recordDefenceLog(long userId, Map<Long, PvpUser> defenderMap) {
        if (SlaughterCarnivalActivityManager.instance.getCurrentActivity() != null) {
            return;
        }
        PvpUser pvpUser = defenderMap.get(userId);
        if (pvpUser == null)
            return;

        int cityLevel = CityService.instance.getCityLevel(userId);
        UserProtectLog log = new UserProtectLog();
        log.setUserId(userId);
        log.setLevel(cityLevel);

        int death = 0;
        for (int v : pvpUser.getDeaths().values())
            death += v;
        log.setDeath(death);

        int wounded = 0;
        for (int v : pvpUser.getWounded().values())
            wounded += v;
        log.setWounded(wounded);

        this.create(log);

        boolean needClear = false;
        List<Integer> gids = Lists.newArrayList(UserProtect.ProtectLevel4, UserProtect.ProtectLevel3, UserProtect.ProtectLevel2, UserProtect.ProtectLevel1);
        for (int protectLevel : gids) {
            if (recordProtectLevel(userId, protectLevel)) {
                needClear = true;
                break;
            }
        }

        if (needClear) {
            List<UserProtectLog> logs = this.findByOwnerId(UserProtectLog.class, userId);
            for (UserProtectLog temp : logs) {
                this.delete(temp);
            }
        }
    }

    /**
     * 规则判断:
     * 
     * 第1条, 第2条 统计玩家最近两小时内的伤兵和死兵历史记录
     * 
     * 3,4只计算死兵，不计算伤兵(没用)
     * 
     * 第3条, 单场战斗防守战斗中超出医院救治的伤兵达到3W 假设当前医院上限是5000, 已经存在2000伤兵， 战斗后伤兵是超过33000，发送邮件
     * 
     * 第4条, 单场战斗防守战斗中超出医院救治的伤兵达到医院容量的2倍以上 假设当前医院上限是5000,
     * 已经存在2000伤兵，战斗后伤兵超过10000，发送邮件
     * 
     * 第5条, 16级以上被攻击强制迁城, 发送邮件
     * 
     */
    private boolean recordProtectLevel(long userId, int protectLevel) {
        UserInfo user = AccountService.instance.getUserInfo(userId);

        UserProtectConf conf = ConfigManager.getInstance().getUserProtectConfMap().get(protectLevel);

        long now = Time.nowLong();
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();

        String sql = "select sum(death + wounded) from " + UserProtectLog.EntryTableName + " where user_id=" + userId + " and log_time>=" + (now - conf.getDuration() * Time.Minute)
                + " and log_time<=" + now + " and level>= " + conf.getMinLvl() + " and level<=" + conf.getMaxLvl();
        int death = dbTool.getJdbcTemplate().queryForInt(sql);
        int targetCount = conf.getTargetCount();
        if (protectLevel == UserProtect.ProtectLevel4) {
            int hospitalCapacity = CityService.instance.getHospitalCapacity(user);
            targetCount = hospitalCapacity * conf.getTargetCount();
        } else if (protectLevel == UserProtect.ProtectLevel3) {
            targetCount = CityService.instance.getHospitalCapacityLeft(user, false) + conf.getTargetCount();
        }

        if (death < targetCount) {
            return false;
        }

        UserProtect protect = findUserProtect(userId, protectLevel);

        if (conf.getCompensationTimes() <= protect.getTimes()) {
            return false;
        }

        int cityLevel = CityService.instance.getCityLevel(userId);
        if (cityLevel < conf.getMinLvl() || cityLevel > conf.getMaxLvl()) {
            return false;
        }

        Mails.sendUserProtectMail(userId, protectLevel);

        protect.addCompensationTimes();
        this.update(protect);

        return true;
    }
    
    public void sendReparation(UserInfo userInfo,long peparationUserId){
        AllianceReparation reparation = UserProtectService.instance.getCurdayAllianceReparation(peparationUserId);
        if(!reparation.isHelped(userInfo.getId())){
        	reparation.addHelper(userInfo.getId());
        }
    }
    
    private UserProtectConf getUserProtectConfByCityLevelRange(int cityLevel){
        Map<Integer, UserProtectConf> map = ConfigManager.getInstance().getUserProtectConfMap();
        for(Entry<Integer, UserProtectConf> entry:map.entrySet()){
            UserProtectConf conf = entry.getValue();
            if(conf.getType() != 1){
                continue;
            }
            if (cityLevel >= conf.getMinLvl() && cityLevel <= conf.getMaxLvl()) {
                return conf;
            }
        }
        return null;
    }
    
    /**
     * 规则判断:
     * 
     * 被攻击伤亡比大于一定程度,补偿
     * 
     */
    public void protectReparation(UserInfo user, Map<Integer, Integer> deaths, Map<Integer, Integer> woundeds, long attackerId) {
        if (SlaughterCarnivalActivityManager.instance.getCurrentActivity() != null) {
            return;
        }
    	int cityLevel = CityService.instance.getCityLevel(user.getId());
    	UserProtectConf conf = getUserProtectConfByCityLevelRange(cityLevel);
        if (conf == null) {
            return;
        }
    	
        //发过老补偿就不再发了
        long now = Time.nowInt();
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        String sql = "select count(1) from " + UserProtectMail.EntryTableName + " where user_id=" + user.getId() 
                + " and send_time>=" + (now - (conf.getDuration() * Time.Minute)/1000) + " and send_time<=" + now;
        int num = dbTool.getJdbcTemplate().queryForInt(sql);
        if(num > 0){
            return;
        }
        
        int reparationNum = getUserAllianceReparationCount(user.getId(),conf);
        if(reparationNum >= conf.getCompensationTimes()){
            return;
        }
        int powerAfterBattle = UserStatisticService.instance.computeTroopPower(user);
        int lossPower = WarriorConfManager.getInstance().getWarriorPower(deaths);
        lossPower += WarriorConfManager.getInstance().getWarriorPower(woundeds);
        
        if (lossPower < conf.getReparationPower()) {
        	return;
        }
        if (lossPower * 1.0 / (lossPower + powerAfterBattle) >= conf.getTargetCount() * 1.0 / 100) {
        	//触发补偿
        	AllianceReparation reparation = this.getCurdayAllianceReparation(user.getId());
        	if(reparation == null){
        		reparation = new AllianceReparation();
        		reparation.setAllianceId(user.getAllianceId());
        		reparation.setUserId(user.getId());
        		reparation.setCreateTime(Time.nowLong());
        		reparation.setCityLevel(cityLevel);
        		this.create(reparation);
        		
        		List<BuildingProduction> deathProduceList = new ArrayList<BuildingProduction>();
        		for(Entry<Integer, Integer> entry:deaths.entrySet()){
        			BuildingProduction production = new BuildingProduction(entry.getKey(), entry.getValue());
        			deathProduceList.add(production);
        		}
        		List<BuildingProduction> woundedProduceList = new ArrayList<BuildingProduction>();
        		for(Entry<Integer, Integer> entry:woundeds.entrySet()){
        			BuildingProduction production = new BuildingProduction(entry.getKey(), entry.getValue());
        			woundedProduceList.add(production);
        		}
        		int deathTime = WarriorConfManager.getInstance().calcRecuteFinishTime(deathProduceList);
        		int woundedTime = WarriorConfManager.getInstance().calcFinishTime(woundedProduceList);
    	        //woundedTime还有医院等级的影响，HospitalOperator
        		Building building = CityService.instance.getBuilding(user, GlobalType.cityHospital.id());
        		if(building != null){
        			woundedTime = CityService.instance.getAllUpRecruit(user, building.getGid(), building.getLevel(), woundedTime);
        		}
        		
        		List<Reward> deathCost = WarriorConfManager.getInstance().calcWarriorCost(deathProduceList, 0);
    	        float offs = CityService.instance.getUserEffectValue(user, TechEffectType.woundedConsumption) / ConstantConfig.base_percent_value;
    	        List<Reward> woundedCost = WarriorConfManager.getInstance().calcHospitalCost(woundedProduceList, (1 - GlobalConf.instance.getCureConsumPercent() / ConstantConfig.base_percent_value));
    	        woundedCost = RewardUtil.multiRewards(woundedCost, 1 - offs);
    	        deathCost.addAll(woundedCost);
    	        
    	        Mails.sendUserReparationMail(user, conf,deathTime,woundedTime,deathCost,attackerId);
        	}
        }
        
    }
    
    public AllianceReparation getCurdayAllianceReparation(long userId) {
    	List<AllianceReparation> list = storageManager.query(AllianceReparation.class, userId);
        for (AllianceReparation help : list) {
            if (Time.isSameDay(help.getCreateTime(), Time.nowLong())) {//获取今天的补偿信息
                return help;
            }
        }
        return null;
    }
    
    public int getUserAllianceReparationCount(long userId,UserProtectConf conf) {
        int count = 0;
        List<AllianceReparation> list = storageManager.query(AllianceReparation.class, userId);
        for (AllianceReparation reparation : list) {
            int cityLevel = reparation.getCityLevel();
            if (cityLevel >= conf.getMinLvl() || cityLevel <= conf.getMaxLvl()) {
                count++;
            }
        }
        return count;
    }
    
    public AllianceReparation getLastAllianceReparation(long userId) {
    	List<AllianceReparation> list = storageManager.query(AllianceReparation.class, userId);
    	AllianceReparation reparation = null;
    	for (AllianceReparation help : list) {
    		if(reparation == null){
    			reparation = help;
    		}
            if (help.getCreateTime() > reparation.getCreateTime()) {
            	reparation =  help;
            }
        }
        return reparation;
    }
    
    public void recordBurnToMove(long userId) {
        if (SlaughterCarnivalActivityManager.instance.getCurrentActivity() != null) {
            return;
        }
        UserProtect protect = findUserProtect(userId, UserProtect.ProtectLevel5);
        UserProtectConf conf = ConfigManager.getInstance().getUserProtectConfMap().get(UserProtect.ProtectLevel5);
        if (conf.getCompensationTimes() <= protect.getTimes())
            return;

        int cityLevel = CityService.instance.getCityLevel(userId);
        if (cityLevel < conf.getMinLvl() || cityLevel > conf.getMaxLvl())
            return;

        Mails.sendUserProtectMail(userId, UserProtect.ProtectLevel5);

        protect.addCompensationTimes();
        this.update(protect);
    }

}
