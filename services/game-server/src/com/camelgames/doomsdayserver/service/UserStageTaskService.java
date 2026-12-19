package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameEnums.AchieveRank;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameEnums.TitanStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AcademyTech;
import com.camelgames.doomsdayserver.bean.Army;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.DefenceTowerTech;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.HeroOfficer;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.UserAchieve;
import com.camelgames.doomsdayserver.bean.UserDonateInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.bean.UserPveInfo;
import com.camelgames.doomsdayserver.bean.UserRefugee;
import com.camelgames.doomsdayserver.bean.UserStageTask;
import com.camelgames.doomsdayserver.bean.UserStageTaskNew;
import com.camelgames.doomsdayserver.bean.UserStageTaskRecord;
import com.camelgames.doomsdayserver.bean.UserTask;
import com.camelgames.doomsdayserver.bean.UserTowerDefenceLevel;
import com.camelgames.doomsdayserver.bean.VehicleTech;
import com.camelgames.doomsdayserver.bean.items.EquipInfo;
import com.camelgames.doomsdayserver.bean.minigame.UserMiniGame;
import com.camelgames.doomsdayserver.bean.newminigame.UserNewMiniGame;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.PetConf;
import com.camelgames.doomsdayserver.configs.ProsperConf;
import com.camelgames.doomsdayserver.configs.ProsperConfManager;
import com.camelgames.doomsdayserver.configs.StageTaskConf;
import com.camelgames.doomsdayserver.configs.UserTaskConf;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.service.minigame.UserMiniGameService;
import com.camelgames.doomsdayserver.service.newminigame.UserNewMiniGameService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class UserStageTaskService {

    public static UserStageTaskService instance;

    protected GameStorageManager storageManager;

    public UserStageTaskService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createTask(UserStageTaskNew stageTask) {
        this.storageManager.create(stageTask);
    }

    public void updateTask(UserStageTaskNew stageTask) {
        this.storageManager.update(stageTask);
    }

    public void deleteTask(UserStageTaskNew stageTask) {
        this.storageManager.delete(stageTask);
    }

    public List<UserStageTaskNew> findStageTaskNews(long userId) {
        List<UserStageTaskNew> list = this.storageManager.query(UserStageTaskNew.class, userId);
        Collections.sort(list, new Comparator<UserStageTaskNew>() {
            @Override
            public int compare(UserStageTaskNew o1, UserStageTaskNew o2) {
                return Integer.compare(o1.getTaskId(), o2.getTaskId());
            }
        });
        return list;
    }
    
    public List<UserStageTask> findStageTasks(long userId) {
        List<UserStageTask> list = this.storageManager.query(UserStageTask.class, userId);
        Collections.sort(list, new Comparator<UserStageTask>() {
            @Override
            public int compare(UserStageTask o1, UserStageTask o2) {
                return Integer.compare(o1.getTaskId(), o2.getTaskId());
            }
        });
        return list;
    }
    
    public UserStageTaskRecord findStageTaskRecord(long userId,int type) {
        List<UserStageTaskRecord> list = this.storageManager.query(UserStageTaskRecord.class, userId);
        for(UserStageTaskRecord record:list){
            if(record.getTaskType() == type){
                return record;
            }
        }
        return null;
    }

    public List<UserStageTaskRecord> findStageTaskRecords(long userId) {
        List<UserStageTaskRecord> list = new ArrayList<UserStageTaskRecord>();
        list = this.storageManager.query(UserStageTaskRecord.class, userId);
        return list;
    }
    
    public void processLogin(UserInfo user) {
        initNewTaskByUserId(user.getId());
        
        int curGroupId = this.getCurGroupId(user.getId());
        boolean curTaskAllReward = this.curTaskAllReward(user.getId());
        if(curGroupId == 0 || curTaskAllReward){
            curGroupId++;
        }
        Map<Integer, StageTaskConf> confMap = this.findGroupTaskConf(AccountExtService.instance.getUserTutorialIndex(user.getId()), curGroupId);
        if(confMap.isEmpty()){
            return;
        }
        
        Set<Integer> initTaskIds = Sets.newHashSet(confMap.keySet());
        Set<UserStageTaskNew> updateTasks = Sets.newHashSet();
        List<UserStageTaskNew> tasks = this.findStageTaskNews(user.getId());
        for (UserStageTaskNew task : tasks) {
            if (confMap.containsKey(task.getTaskId())) {
                StageTaskConf conf = confMap.get(task.getTaskId());
                initTaskIds.remove(task.getTaskId());
                if(conf.getConfVersion() > task.getConfVersion()){
                    updateTasks.add(task);
                }
            } else {
                this.deleteTask(task);
            }
        }
        for (int taskId : initTaskIds) {
            initStageTask(user, taskId, false,null);
        }
        for(UserStageTaskNew task : updateTasks){
            initStageTask(user, task.getTaskId(), true, task);
        }

        checkTaskValue(user);
    }

    private void checkTaskValue(UserInfo user) {
        List<UserStageTaskNew> tasks = this.findStageTaskNews(user.getId());
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        for (UserStageTaskNew t: tasks) {
            if (!t.isTaskRewards()) {
                StageTaskConf conf = ConfigManager.getInstance().getStageTaskConfMap(ext.getTutorialIndex()).get(t.getTaskId());
                if (conf == null) {
                    continue;
                }
                switch (conf.getTaskType()) {
                case StartUpgradeTech:
                case StartUpgradeTechForGuide: {
                    long current = t.getCurrentValue();
                    long academyCurrent = this.getAcademyTechInitValue(user, conf.getTargetGid());
                    if (academyCurrent > current) {
                        t.setCurrentValue(academyCurrent);
                        this.updateTask(t);
                        LoggerService.debug("stage task processLogin ,find and correct wrong stage task value!user={}, task={}, old value={}, new value={}",
                                user.getId(), t.getTaskId(), current, academyCurrent);
                    }
                }
                    break;
                case StartVehicleTech: {
                    long current = t.getCurrentValue();
                    long vehicleCurrent = this.getVehicleTechInitValue(user, conf.getTargetGid());
                    if (vehicleCurrent > current) {
                        t.setCurrentValue(vehicleCurrent);
                        this.updateTask(t);
                        LoggerService.debug("stage task processLogin ,find and correct wrong stage task value!user={}, task={}, old value={}, new value={}",
                                user.getId(), t.getTaskId(), current, vehicleCurrent);
                    }
                }
                    break;
                case DefenceTowerLevel: {
                    long current = t.getCurrentValue();
                    long defenceTowerDisplayLevel = this.getDefenceTowerDisplayLevel(user, conf.getTargetGid());
                    if (current == 0 && defenceTowerDisplayLevel >= conf.getTargetCount()) {
                        t.setCurrentValue(1);
                        this.updateTask(t);
                        LoggerService.debug("stage task processLogin ,find and correct wrong stage task value!user={}, task={}, old value={}, new value={}",
                                user.getId(), t.getTaskId(), current, 1);

                    }
                }
                    break;
                case UpgradeHeroLevel: {
                    List<HeroInfo> heros = HeroService.instance.getUserHeros(user.getId());
                    int maxLevel = 0;
                    for (HeroInfo h : heros) {
                        if (h.getLevel() > maxLevel) {
                            maxLevel = h.getLevel();
                        }
                    }
                    maxLevel += 1;
                    long current = t.getCurrentValue();
                    if (maxLevel > t.getCurrentValue()) {
                        t.setCurrentValue(maxLevel);
                        this.updateTask(t);
                        LoggerService.debug("stage task processLogin ,find and correct wrong stage task value!user={}, task={}, old value={}, new value={}",
                                user.getId(), t.getTaskId(), current, 1);
                    }
                }
                    break;      
                case UpgradeBuilding: {
                    Building maxLvlBuild = CityService.instance.getMaxLevelBuilding(user, conf.getTargetGid());
                    long old = t.getCurrentValue();
                    long current = maxLvlBuild == null ? 0 : maxLvlBuild.getLevel() + 1;
                    if (old < current) {
                        t.setCurrentValue(current);
                        this.updateTask(t);
                        LoggerService.debug("stage task processLogin ,find and correct wrong stage task value!user={}, task={}, old value={}, new value={}",
                            user.getId(), t.getTaskId(), old, current);
                    }
                }
                    break;
                default:
                    break;
                }
            }
        }
    }

    private void initStageTask(UserInfo user, int taskId, boolean isUpdate, UserStageTaskNew upTask) {
        StageTaskConf conf = ConfigManager.getInstance().getStageTaskConfMap(AccountExtService.instance.getUserTutorialIndex(user.getId())).get(taskId);
        UserStageTaskNew task = null;
        if(isUpdate && upTask != null){
            task = upTask;
        }else {
            task = new UserStageTaskNew();
        }
        task.setUserId(user.getId());
        task.setTaskId(conf.getTaskId());
        task.setGroupId(conf.getGroupId());
        task.setConfVersion(conf.getConfVersion());
       
        int current = 0;
        switch (conf.getTaskType()) {
        case UpgradeHeroLevel:{
            List<HeroInfo> heroList = HeroService.instance.getUserHeros(user.getId());
            int max = 0;
            for (HeroInfo heroInfo : heroList) {
                if((heroInfo.getLevel()+1) > max){
                    max = heroInfo.getLevel() + 1;
                }
                if(max >= conf.getTargetCount()){
                    break;
                }
            }
            current = max;
        }
            break;
        case BuildGSJQTower:{
            DefenceTowerTech tech = DefenceTowerService.instance.getDefenceTowerTech(user.getId());
            current =  tech.getLevel(16842784) > -1 ? 1 : 0;
        }
            break;
        case ActiveVehicleSecond :{
            VehicleTech tech = VehicleTechService.instance.getVehicleTech(user.getId());
            int level = tech.getLevel(83951618);
            if(level >= 0){
                current += 1;
            }else{
                current = 0;
            }
        }
            break;
        case ActiveVehicleThird :{
            VehicleTech tech = VehicleTechService.instance.getVehicleTech(user.getId());
            int level = tech.getLevel(83951619);
            if(level >= 0){
                current += 1;
            }else{
                current = 0;
            }
        }
            break;
        case AllianceBuild:{
            UserStageTaskRecord record = this.findStageTaskRecord(user.getId(),StageTaskType.AllianceBuild.id());
            if(record != null){
                current = record.getRecord();
            }else{
                current = 0;
            }
        }
            break;
        case UpgradeBuilding: {
            Building maxLvlBuild = CityService.instance.getMaxLevelBuilding(user, conf.getTargetGid());
            current = maxLvlBuild == null ? 0 : maxLvlBuild.getLevel() + 1;
        }
            break;
        case TotalRecruitInfantry:
        case TotalRecruitCavalry:
        case TotalRecruitArcher:
        case ZombieSoldierRecruit:
        {
            for (UserTaskConf utconf : ConfigManager.getInstance().getUserTaskConfMap().values()) {
                if (utconf.getRequireType() == conf.getTaskType().id()) {
                    UserTask ut = UserTaskService.instance.findLine(user.getId(), utconf.getTaskLine());
                    if (ut != null) {
                        current = ut.getTarget();
                    }
                    break;
                }
            }
            int buildingGid = 0;
            if (conf.getTaskType() == StageTaskType.TotalRecruitInfantry) {
                buildingGid = GlobalType.cityBarracks.id();
            } else if (conf.getTaskType() == StageTaskType.TotalRecruitCavalry) {
                buildingGid = GlobalType.cityMachineBarrack.id();
            } else if (conf.getTaskType() == StageTaskType.TotalRecruitArcher) {
                buildingGid = GlobalType.cityHightechBarrack.id();
            } else if (conf.getTaskType() == StageTaskType.ZombieSoldierRecruit) {
                buildingGid = GlobalType.zombiePetBuilding.id();
            }
            current += getProducingPopulation(user, buildingGid);
        }
            break;
        case RecruitSoldier:{
            current = this.getAchieveRecruitSoliderPopulation(user.getId());
        }
            break;
        case AttackCityWin: {
            for (UserTaskConf utconf : ConfigManager.getInstance().getUserTaskConfMap().values()) {
                if (utconf.getRequireType() == conf.getTaskType().id()) {
                    UserTask ut = UserTaskService.instance.findLine(user.getId(), utconf.getTaskLine());
                    if (ut != null) {
                        current = ut.getTarget();
                    }
                    break;
                }
            }
        }
            break;
        case HaveBuilding: {
            current = CityService.instance.getBuildings(user, conf.getTargetGid()).size();
        }
            break;
        case ActiveUserTech: {
            current = UserTechService.instance.getDefaultTech(user.getId()).size() / 2;
        }
            break;
        case ActiveAcademyTech: {
            current = AcademyTechService.instance.getTech(user.getId()).size() / 2;
        }
            break;
        case JoinAlliance: {
            if (user.hasAlliance()) {
                current = 1;
            }
        }
            break;
        case AllianceHelp:
        {
            current = 0;
        }
            break;
        case RallyRunis: {
            UserStageTaskRecord record = this.findStageTaskRecord(user.getId(), StageTaskType.RallyRunis.id());
            if(record != null){
                current = record.getRecord();
            }else{
                current = 0;
            }
        }
            break;
        case RecruitSpecifySolider: {
            Army army = ArmyService.instance.getUserArmy(user.getId());
            for (Entry<Integer, Integer> ent : army.getSoldierMap().entrySet()) {
                if (ent.getKey() == conf.getTargetGid()) {
                    current = ent.getValue();
                }
            }
        }
            break;
        case KillSpecifyLevelCountMonster: {
            UserPveInfo pveInfo = NpcService.instance.getUserPveInfo(user);
            //一般服务器内部的level数据是显示数据-1，例如显示等级为1，服务器保存为0
            // conf.getTargetLevel() 的数值是显示数据, 例如，数值为8表示需要击杀8级怪物
            // pveInfo.getMonsterLevel() 表示的是玩家当前可以进攻的怪物在服务器中存储的等级，数值为8表示玩家可以进攻9级怪物，也就是玩家针对8级怪物至少完成了1次击杀
            // 所以判断的时候直接用pveInfo.getMonsterLevel() >= conf.getTargetLevel()
            current = pveInfo != null && pveInfo.getMonsterLevel() >= conf.getTargetLevel() ? 1 : 0;
        }
            break;
        case ProsperLevelUpgrade:{
            current = 0;
            UserRefugee refugee = RefugeeService.instance.findRefugee(user.getId());
            if(refugee != null){
                ProsperConf proConf = ProsperConfManager.instance.getConfByCount(refugee.getCount());
                if(proConf != null){
                    current = proConf.getLevel();
                }
            }
            
        }
        break;
        case DefenceTower: {
            UserTowerDefenceLevel userLevel = TowerDefenceService.instance.findTowerDefenceLevel(user.getId(), conf.getTargetLevel());
            if (userLevel != null) {
                current =1;
            }else{
                current = 0;
            }
        }
            break;
        case UseHeroNum: {
            HeroOfficer heroOfficer = HeroService.instance.getHeroOfficer(user.getId());
            current = heroOfficer.getValidHeros().size();
        }
            break;
        case UpStarHero: {
            UserStageTaskRecord record = this.findStageTaskRecord(user.getId(), StageTaskType.UpStarHero.id());
            if(record != null){
                current = record.getRecord();
            }else{
                current = 0;
            }
        }
            break;
        case PetExplore: {
            UserStageTaskRecord record = this.findStageTaskRecord(user.getId(), StageTaskType.PetExplore.id());
            if(record != null){
                current = record.getRecord();
            }else{
                current = 0;
            }
        }
            break;
        case PetCureLevel: {
            int level = ZombiePetService.instance.getZombiePetMaxHealthLevel(user.getId());
            if (conf.getTargetLevel() <= (level+1)) {
                current = 1;
            }else{
                current = 0;
            }
            
        }
            break;
        case BuildingTargetLevelUp: {
            Building maxLvlBuild = CityService.instance.getMaxLevelBuilding(user, conf.getTargetGid());
            if(maxLvlBuild != null && (maxLvlBuild.getLevel()+1) >= conf.getTargetLevel()){
                current = 1;
            }else{
                if(CityService.instance.stageTaskUpLevelBuilding(user, conf.getTargetGid(), conf.getTargetLevel())){
                    current = 1;
                }else{
                    current = 0;
                }
            }
        }
            break;
        case OilProduction: {
            int total = CityService.instance.getGetResBuildTotalEffect(user.getId(), GlobalType.cityOilMine);
            if (total > 0) {
                current = total;
            }else{
                current = 0;
            }
        }
            break;
        case FoodProduction: {
            int total = CityService.instance.getGetResBuildTotalEffect(user.getId(), GlobalType.cityFoodMine);
            if (total > 0) {
                current = total;
            }else{
                current = 0;
            }
        }
            break;
        case FarmIron: {
            UserStageTaskRecord record = this.findStageTaskRecord(user.getId(), StageTaskType.FarmIron.id());
            if(record != null){
                current = record.getRecord();
            }else{
                current = 0;
            }
            
        }
            break;
        case IronProduction: {
            int total = CityService.instance.getGetResBuildTotalEffect(user.getId(), GlobalType.cityIronMine);
            if (total > 0) {
                current = total;
            }else{
                current = 0;
            }
        }
            break;
        case CureWounded: {
            current = 0;
        }
            break;
        case Power: {
            current = WorldUserManager.getInstance().getUserRead(user.getId()).getPower();
        }
            break;
        case GatherResources: {
            UserStageTaskRecord record = this.findStageTaskRecord(user.getId(), StageTaskType.GatherResources.id());
            if(record != null){
                current = record.getRecord();
            }else{
                current = 0;
            }
        }
            break;
        case StartUpgradeTech:
        case StartUpgradeTechForGuide: {
            current = this.getAcademyTechInitValue(user, conf.getTargetGid());
        }
            break;
        case StartVehicleTech: {
            current = getVehicleTechInitValue(user, conf.getTargetGid());
        }
            break;
        case DefenceTowerLevel: {
            current = this.getDefenceTowerDisplayLevel(user, conf.getTargetGid()) >= conf.getTargetLevel() ? 1 : 0;
        }
            break;
        case ProduceEquip: {
            current = 0;
            List<EquipInfo> equips = EquipService.instance.findEquipList(user.getId());
            if(equips.size() > 0){
                current = 1;
            }
            
        }
            break;
        case MaterialCompound: {
            current = 0;
        }
            break;
        case TDEndless: {
            UserStageTaskRecord record = this.findStageTaskRecord(user.getId(), StageTaskType.TDEndless.id());
            if(record != null){
                current = record.getRecord();
            }else{
                current = 0;
            }
        }
            break;
        case BuildingPower: {
            UserPowerStatistic ups = UserStatisticService.instance.getPowerStatByUid(user.getId());
            if(ups != null){
                current = ups.getBuilding();
            }else{
                current = 0;
            }
        }
            break;
        case HeroPower: {
            UserPowerStatistic ups = UserStatisticService.instance.getPowerStatByUid(user.getId());
            if(ups != null){
                current = ups.getHero();
            }else{
                current = 0;
            }
        }
            break;
        case TechnologyPower: {
            UserPowerStatistic ups = UserStatisticService.instance.getPowerStatByUid(user.getId());
            if(ups != null){
                current = ups.getAcademyTech();
            }else{
                current = 0;
            }
        }
            break;
        case EquipPower: {
            UserPowerStatistic ups = UserStatisticService.instance.getPowerStatByUid(user.getId());
            if(ups != null){
                current = ups.getEquip();
            }else{
                current = 0;
            }
        }
            break;
        case RuinsResidentExplore: {
            UserStageTaskRecord record = this.findStageTaskRecord(user.getId(), StageTaskType.RuinsResidentExplore.id());
            if(record != null){
                current = record.getRecord();
            }else{
                current = 0;
            }
        }
            break;
        case RuinsTechnologyExplore: {
            UserStageTaskRecord record = this.findStageTaskRecord(user.getId(), StageTaskType.RuinsTechnologyExplore.id());
            if(record != null){
                current = record.getRecord();
            }else{
                current = 0;
            }
        }
            break;
        case RuinsHallExplore: {
            UserStageTaskRecord record = this.findStageTaskRecord(user.getId(), StageTaskType.RuinsHallExplore.id());
            if(record != null){
                current = record.getRecord();
            }else{
                current = 0;
            }
        }
            break;
        case RecruitCommonHero: {
            current = 0;
        }
            break;
        case RecruitSeniorHero: {
            current = 0;
        }
            break;
        case ActiveTitan:{
        	int type = conf.getTargetGid();
        	Titan titan = TitanService.instance.getTitan(user.getId(), type);
        	if(titan != null && titan.getStatus() == TitanStatus.active) {
        		current = 1;
        	}else {
				current = 0;
			}
        }
        	break;
        case UpgradeTitanLevel:{
        	int maxLv = 0;
        	List<Titan> titans = TitanService.instance.getTitans(user.getId());
        	if(titans.size() > 0) {
        		for(Titan titan : titans) {
        			WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(titan.getGid());
        			if(warriorConf.getLevel()+1 > maxLv) {
        				maxLv = warriorConf.getLevel() + 1;
        			}
        			if(maxLv >= conf.getTargetCount()) {
        				break;
        			}
        		}
        	}
        	current = maxLv;
        }
        	break;
            case MiniGameLevel: {
                UserMiniGame userMiniGame = UserMiniGameService.instance.getUserMineGame(user.getId());
                if (userMiniGame != null) {
                    int baseLv = 10100;
                    int maxV = 0;
                    for (Integer miniGameV : userMiniGame.getLvStarMap().keySet()) {
                        int value = miniGameV - baseLv;
                        if (value > maxV) {
                            maxV = value;
                        }
                    }

                    if (maxV >= conf.getTargetLevel()) {
                        current += 1;
                    }
                }
            }
            break;
            case NewMiniGameLevel: {
                UserNewMiniGame userNewMiniGame = UserNewMiniGameService.instance.getUserNewMineGame(user.getId());
                if (userNewMiniGame != null) {
                    int maxLv = 0;
                    List<Integer> finished = userNewMiniGame.getFinishedTask();
                    for (Integer level : finished) {
                        if (level > maxLv) {
                            maxLv = level;
                        }
                    }
                    if (maxLv >= conf.getTargetLevel()) {
                        current = 1;
                    }
                }
            }
            break;
            case TLOUSLevel:
            case TLOZBlock: {
                if (com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.instance != null) {
                    int maxLv = com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.instance.getTlousMainMaxStage(user.getId());
                    if (maxLv >= conf.getTargetLevel()) {
                        current = 1;
                    }
                }
            }
            break;

        default:
            break;
        }
        task.setCurrentValue(current);
        if(isUpdate){
            this.updateTask(task);
        }else {
            this.createTask(task);
        }
    }

    private int getProducingPopulation(UserInfo user, int gid) {
        List<Building> buildings = CityService.instance.getBuildings(user, gid);
        int pop = 0;
        for (Building b : buildings) {
            if (b.isProducing()) {
                for (BuildingProduction p : b.getProduction()) {
                    pop += WarriorConfManager.getInstance().getWarriorPopulation(p.getProductionType()) * p.getProductionCount();
                }
            }
        }
        return pop;
    }

    private int getDefenceTowerDisplayLevel(UserInfo user, int gid) {
        DefenceTowerTech tech = DefenceTowerService.instance.getDefenceTowerTech(user.getId());
        int level = tech.getLevel(gid);

        Building building = CityService.instance.getBuilding(user, GlobalType.cityWall.id());
        if (building != null && building.isProducing()) {
            for (BuildingProduction bp : building.getProduction()) {
                if (bp.getProductionType() == gid && bp.getProductionCount() > level) {
                    level = bp.getProductionCount();
                }
            }
        }
        return level + 1; //显示数值比实际数值+1
    }

    private int getVehicleTechInitValue(UserInfo user, int gid) {
        int current = 0;
        VehicleTech tech = VehicleTechService.instance.getVehicleTech(user.getId());
        if (tech != null) {
            current = tech.getLevel(gid) + 1;
        }
        Building building = CityService.instance.getBuilding(user, GlobalType.cityVehicleFactory.id());
        if (building != null && building.isProducing()) {
            for (BuildingProduction bp : building.getProduction()) {
                if (bp.getProductionType() == gid) {
                    current = Math.max(current, bp.getProductionCount() + 1); //科技数值是从0开始的
                }
            }
        }
        return current;
    }

    private int getAcademyTechInitValue(UserInfo user, int gid) {
        int current = 0;
        AcademyTech tech = AcademyTechService.instance.getAcademyTech(user.getId());
        if(tech != null){
            current = tech.getLevel(gid) + 1;
        }
        Building building = CityService.instance.getBuilding(user, GlobalType.cityAcademy.id());
        if (building != null && building.isProducing()) {
            for (BuildingProduction bp : building.getProduction()) {
                if (bp.getProductionType() == gid) {
                    current = Math.max(current, bp.getProductionCount() + 1); //科技数值是从0开始的
                }
            }
        }
        return current;
    }

    public void recordStageTask(long userId, StageTaskType taskType, int param1) {
        recordStageTask(userId, taskType, param1, 0);
    }

    public void recordStageTask(long userId, StageTaskType taskType, int param1, int param2) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        List<UserStageTaskNew> tasks = this.findStageTaskNews(userId);
        if(isPreRecordType(taskType.id())){
            //先尝试一次转换initState,有可能触发   离线并且没有initState的玩家
            initNewTaskByUserId(userId);
            preRecordStageTaskValue(userId, taskType, param1);
        }

        Map<Integer, StageTaskConf> stageTaskConfMap = ConfigManager.getInstance()
                .getStageTaskConfMap(AccountExtService.instance.getUserTutorialIndex(userId));

        for (UserStageTaskNew task : tasks) {
            StageTaskConf conf = stageTaskConfMap.get(task.getTaskId());
            if (conf == null || conf.getTaskType() != taskType) {
                continue;
            }
            if (task.isComplete(conf.getTargetCount()) || task.isTaskRewards() || task.isGroupRewards()) {
                continue;
            }
            
            long current = task.getCurrentValue();
            switch (conf.getTaskType()) {
            case UpgradeHeroLevel:{
                if (param1 + 1 > current) {
                    current = param1 + 1;
                }
            }
                break;
            case BuildGSJQTower:{
                current += param1; 
            }
                break;
            case ActiveVehicleSecond :{
                current += 1;
            }
                break;
            case ActiveVehicleThird :{
                current += 1;
            }
                break;
            case AllianceBuild:{
                current += param1;
            }
                break;
            case UpgradeBuilding: {
                if (conf.getTargetGid() == param1) {
                    Building maxLvlBuild = CityService.instance.getMaxLevelBuilding(user, param1);
                    current = maxLvlBuild == null ? 0 : maxLvlBuild.getLevel() + 1;
                }
            }
                break;
            case TotalRecruitInfantry:
            case TotalRecruitCavalry:
            case TotalRecruitArcher:
            case RecruitSoldier:
            case ZombieSoldierRecruit:
            case AttackCityWin:
            case AllianceHelp:
            {
                current += param1;
            }
                break;
            case RallyRunis: {
                 current = param1;
            }
                break;
            case HaveBuilding: {
                current = CityService.instance.getBuildings(user, conf.getTargetGid()).size();
            }
                break;
            case ActiveUserTech: {
                current = UserTechService.instance.getDefaultTech(user.getId()).size() / 2;
            }
                break;
            case ActiveAcademyTech: {
                current = AcademyTechService.instance.getTech(user.getId()).size() / 2;
            }
                break;
            case JoinAlliance: {
                if (user.hasAlliance()) {
                    current = 1;
                }
            }
                break;
            case RecruitSpecifySolider: {
                if (conf.getTargetGid() == param1) {
                    current += param2;
                }
            }
                break;
            case KillSpecifyLevelCountMonster: {
                if (conf.getTargetLevel() <= param1 + 1) {
                    current += 1;
                }
            }
                break;
            case ProsperLevelUpgrade:{
                current = 6;
            }
                break;
            case DefenceTower: {
                if (conf.getTargetLevel() <= param1) {
                    current =1;
                }
            }
                break;
            case UseHeroNum: {
                current = param1;
            }
                break;
            case UpStarHero: {
                current += 1;
            }
                break;
            case PetExplore: {
                current +=1;
            }
                break;
            case PetCureLevel: {
                if (conf.getTargetLevel() <= (param1+1)) {
                    current = 1;
                }
            }
                break;
            case BuildingTargetLevelUp: {
                if (conf.getTargetGid() == param1 && conf.getTargetLevel() <= (param2+1)) {
                    current = 1;
                }
            }
                break;
            case OilProduction: {
                current = param2;
            }
                break;
            case FoodProduction: {
                current = param2;
            }
                break;
            case FarmIron: {
                current += param1;
            }
                break;
            case IronProduction: {
                current = param2;
            }
                break;
            case CureWounded: {
                current += param1;
            }
                break;
            case Power: {
                current = WorldUserManager.getInstance().getUserRead(userId).getPower();
            }
                break;
            case GatherResources: {
                current += param1;
            }
                break;
            case StartUpgradeTech: {
                if (conf.getTargetGid() == param1) {
                    current = param2+1;
                }
            }
                break;
            case StartUpgradeTechForGuide: {
                if (conf.getTargetGid() == param1) {
                    current = param2+1;
                }
            }
                break;
            case StartVehicleTech: {
                if (conf.getTargetGid() == param1) {
                    current = param2+1;
                }
            }
                break;
            case DefenceTowerLevel: {
                if (conf.getTargetGid() == param1 && conf.getTargetLevel() <= (param2+1)) {
                    current = 1;
                }
            }
                break;
            case ProduceEquip: {
                current = 1;
            }
                break;
            case MaterialCompound: {
                current = 1;
            }
                break;
            case TDEndless: {
                current = 1;
            }
                break;
            case BuildingPower: {
                current = param1;
            }
                break;
            case HeroPower: {
                current = param1;
            }
                break;
            case TechnologyPower: {
                current = param1;
            }
                break;
            case EquipPower: {
                current = param1;
            }
                break;
            case RuinsResidentExplore: {
                current = 1;
            }
                break;
            case RuinsTechnologyExplore: {
                current = 1;
            }
                break;
            case RuinsHallExplore: {
                current = 1;
            }
                break;
            case RecruitCommonHero: {
                current += param1;
            }
                break;
            case RecruitSeniorHero: {
                current += param1;
            }
                break;
            case ActiveTitan :{
            	if(conf.getTargetGid() == param1) {
            		current = 1;
            	}
            }
            	break;
            case UpgradeTitanLevel :{
            	int maxLv = 0;
            	List<Titan> titans = TitanService.instance.getTitans(user.getId());
            	if(titans.size() > 0) {
            		for(Titan titan : titans) {
            			WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(titan.getGid());
            			if(warriorConf.getLevel()+1 > maxLv) {
            				maxLv = warriorConf.getLevel() + 1;
            			}
            			if(maxLv >= conf.getTargetCount()) {
            				break;
            			}
            		}
            	}
            	current = maxLv;
            }
            	break;
                case MiniGameLevel: {
                    int value = param1 - 10100;


                    if (value >= conf.getTargetLevel()) {
                        current += 1;

                    }
                }
                break;
                case NewMiniGameLevel:
                case TLOUSLevel:
                case TLOZBlock: {
                    if (param1 >= conf.getTargetLevel()) {
                        current = 1;
                    }
                }
                break;
            default:
                break;
            }

            if (current != task.getCurrentValue()) {
                task.setCurrentValue(current);
                this.updateTask(task);
            }
        }
        if(!tasks.isEmpty()){
            tryUpdateStageTaskFlag(user.getId());
        }
    }

    public void preRecordStageTaskValue(long userId, StageTaskType taskType,int param) {
        if(isPreRecordType(taskType.id())){
            List<StageTaskConf> list = ConfigManager.getInstance().getStageTaskTypetoMap(AccountExtService.instance.getUserTutorialIndex(userId))
                    .get(taskType.id());
            if(list == null || list.isEmpty()){
                return;
            }
            UserStageTaskRecord record = this.findStageTaskRecord(userId,taskType.id());
            if(record == null){
                record = new UserStageTaskRecord();
                record.setUserId(userId);
                record.setInitState(0);
                record.setTaskType(taskType.id());
                record.setRecord(0);
                if(taskType.id() == StageTaskType.AllianceBuild.id()){
                    UserDonateInfo donateInfo = AllianceService.instance.getUserDonate(userId);
                    if(donateInfo != null){
                        record.setRecord(donateInfo.getScore());
                    }
                }
                this.storageManager.create(record);
            }
            int oldValue = record.getRecord();
            record.setRecord(oldValue+param);
            this.storageManager.update(record);
        }
        
    }
    
    public boolean isPreRecordType(int type){
        if(type == StageTaskType.FarmIron.id() || type == StageTaskType.UpStarHero.id() || type == StageTaskType.AllianceBuild.id()
                || type == StageTaskType.RallyRunis.id() || type == StageTaskType.PetExplore.id()
                || type == StageTaskType.GatherResources.id() || type == StageTaskType.TDEndless.id() 
                || type == StageTaskType.RuinsResidentExplore.id() || type == StageTaskType.RuinsTechnologyExplore.id()
                || type == StageTaskType.RuinsHallExplore.id()){
            return true;
        }
        return false;
    }
    
    public int getPetLevel(int gid) {
        for (List<PetConf> l : ConfigManager.getInstance().getPetConfMap().values()) {
            for (PetConf c : l) {
                if (c.getGid() == gid)
                    return c.getLevel() + 1;
            }
        }
        return 0;
    }

    private int getAchieveRecruitSoliderPopulation(long userId) {
        UserAchieve achieve = UserAchieveService.instance.findAchieve(userId, AchieveCate.RecruitSoldier);
        if (achieve == null) {
            LoggerService.error("init stage task soldier, can not find achieve data!user={}", userId);
            return 0;
        }
        long maxCount = 0;
        for (AchieveRank rank : AchieveRank.values()) {
            maxCount = Math.max(maxCount, achieve.getCurrent(rank));
        }
        return (int) maxCount;
    }
    
    public void recordResourceProductionByUpgradeBuild(long userId, GlobalType buildType) {
        StageTaskType type = null;
        if (buildType == GlobalType.cityFoodMine) {
            type = StageTaskType.FoodProduction;
        } else if (buildType == GlobalType.cityOilMine) {
            type = StageTaskType.OilProduction;
        }else if (buildType == GlobalType.cityIronMine) {
            type = StageTaskType.IronProduction;
        }  
        if (type != null){
            int total = CityService.instance.getGetResBuildTotalEffect(userId, buildType);
            if (total > 0) {
                recordStageTask(userId, type, 0, total);
            }
        }
    }
    
    public Map<Integer, StageTaskConf> findGroupTaskConf(int tutorialIndex, int groupId) {
        Map<Integer, StageTaskConf> confs = ConfigManager.getInstance().getStageTaskConfMap(tutorialIndex);
        Map<Integer, StageTaskConf> curGroupConfs = Maps.newHashMap();
        for (StageTaskConf conf : confs.values()) {
            if (conf.getGroupId() == groupId) {
                curGroupConfs.put(conf.getTaskId(), conf);
            }
        }
        return curGroupConfs;
    }

    public int findMaxGroupId(int tutorialIndex) {
        int maxGroupId = 0;
        Map<Integer, StageTaskConf> confs = ConfigManager.getInstance().getStageTaskConfMap(tutorialIndex);
        for (StageTaskConf conf : confs.values()) {
            if (conf.getGroupId() > maxGroupId) {
                maxGroupId = conf.getGroupId();
            }
        }
        return maxGroupId;
    }

    public int getFinishNum(int tutorialIndex, int curGroupId) {
        int num = 0;
        Map<Integer, StageTaskConf> confs = ConfigManager.getInstance().getStageTaskConfMap(tutorialIndex);
        for (StageTaskConf conf : confs.values()) {
            if (conf.getGroupId() < curGroupId) {
                num++;
            }
        }
        return num;
    }
    public int getCurGroupId(long userId){
        List<UserStageTaskNew> tasks = this.findStageTaskNews(userId);
        int curGroupId = 0;
        for (UserStageTaskNew task : tasks) {
            curGroupId = task.getGroupId();
            break;
        }
        return curGroupId;
    }
    public List<UserStageTaskNew> findCurrentGroupTask(long userId) {
        List<UserStageTaskNew> tasks = this.findStageTaskNews(userId);
        
        return tasks;
    }

    public boolean curTaskAllReward(long userId){
        List<UserStageTaskNew> tasks = this.findStageTaskNews(userId);
        boolean allReward = true;
        for(UserStageTaskNew task:tasks){
            if (!task.isTaskRewards() || !task.isGroupRewards()) {
                allReward = false;
                break;
            }
        }
        return allReward;
    }
    public void openNextGroupTask(long userId){
        List<UserStageTaskNew> tasks = this.findStageTaskNews(userId);
        boolean allReward = true;
        for(UserStageTaskNew task:tasks){
            if (!task.isTaskRewards() || !task.isGroupRewards()) {
                allReward = false;
                break;
            }
        }
        int curGroupId = this.getCurGroupId(userId);
        if(allReward){
            int tutorialIndex = AccountExtService.instance.getUserTutorialIndex(userId);
            Map<Integer, StageTaskConf> confMap = this.findGroupTaskConf(tutorialIndex, curGroupId + 1);
            if(confMap.isEmpty()){
                return;
            }
            Set<Integer> initTaskIds = Sets.newHashSet(confMap.keySet());
            UserInfo user = AccountService.instance.getUserInfo(userId);
            for (int taskId : initTaskIds) {
                initStageTask(user, taskId, false,null);
            }
            int maxGroupId = this.findMaxGroupId(tutorialIndex);
            for(UserStageTaskNew task:this.findStageTaskNews(userId)){
                if(task.getGroupId() == maxGroupId){
                    continue;
                }
                if(task.getGroupId() != curGroupId){
                    continue;
                }
                UserStageTask userStageTask = new UserStageTask();
                userStageTask.setUserId(user.getId());
                userStageTask.setTaskId(task.getTaskId());
                userStageTask.setGroupId(task.getGroupId());
                userStageTask.setConfVersion(task.getConfVersion());
                userStageTask.setCurrentValue(task.getCurrentValue());
                userStageTask.setTargetValue(task.getCurrentValue());
                userStageTask.setGuide(true);
                userStageTask.setTaskRewards(true);
                userStageTask.setGroupRewards(true);
                this.storageManager.create(userStageTask);
                this.deleteTask(task);
            }
        }
    }
    public List<Integer> getStageTaskFlag(long userId) {
        if (!GlobalConf.instance.getStageTaskCondition().isEmpty()) {
            // 如果没有完成玩家任务1051,不开启阶段任务
            int firstIdx = GlobalConf.instance.getStageTaskCondition().get(0);
            if (firstIdx > 0) {
                for (int idx = 0; idx < GlobalConf.instance.getStageTaskCondition().size(); idx++) {
                    if (idx == 0) {
                        continue;
                    }
                    int normalTaskId = GlobalConf.instance.getStageTaskCondition().get(idx);
                    UserTaskConf normalTaskConf = ConfigManager.getInstance().getUserTaskConfMap().get(normalTaskId);
                    if (normalTaskConf == null) {
                        return Lists.newArrayList(-1);
                    }
                    UserTask normalTask = UserTaskService.instance.findLine(userId, normalTaskConf.getTaskLine());
                    if (normalTask == null) {
                        return Lists.newArrayList(-1);
                    }
                    if (normalTask.getTarget() < normalTaskConf.getTargetCount()) {
                        return Lists.newArrayList(-1);
                    }
                }
            }
        }
        // 如果全部阶段任务都完成了,关闭阶段任务
        boolean groupAllRewards = true;
        List<UserStageTaskNew> allTasks = this.findStageTaskNews(userId);
        int tutorialIndex = AccountExtService.instance.getUserTutorialIndex(userId);
        for (UserStageTaskNew task : allTasks) {
            if (task.getGroupId() != this.findMaxGroupId(tutorialIndex)) {
                groupAllRewards = false;
                break;
            }
            if ((!task.isTaskRewards()) || !task.isGroupRewards()) {
                groupAllRewards = false;
                break;
            }
        }
        if (groupAllRewards) {
            return Lists.newArrayList(-1);
        }

        List<Integer> ret = Lists.newArrayList();
        List<UserStageTaskNew> tasks = this.findCurrentGroupTask(userId);
        boolean unlock = false;
        Map<Integer, StageTaskConf> stageTaskConfMap = ConfigManager.getInstance().getStageTaskConfMap(tutorialIndex);
        for (UserStageTaskNew task : tasks) {
            StageTaskConf conf = stageTaskConfMap.get(task.getTaskId());
            if (conf != null) {
                unlock = CityService.instance.getCityLevel(userId) >= conf.getCityLevel();
                break;
            }
        }
        if (unlock) {
            int groupId = 0;
            int finishNum = 0;
            int totalNum = tasks.size();
            int unreward = 0;
            for (UserStageTaskNew task : tasks) {
                StageTaskConf conf = stageTaskConfMap.get(task.getTaskId());
                if (conf == null) {
                    continue;
                }
                if (task.isComplete(conf.getTargetCount())) {
                    finishNum += 1;
                }
                if (task.isComplete(conf.getTargetCount()) && !task.isTaskRewards()) {
                    unreward += 1;
                }
                groupId = task.getGroupId();
            }

            boolean allCompleteTip = true;
            for (UserStageTaskNew task : tasks) {
                StageTaskConf conf = stageTaskConfMap.get(task.getTaskId());
                if (conf == null) {
                    continue;
                }
                if (!task.isComplete(conf.getTargetCount()) || task.isGroupRewards()) {
                    allCompleteTip = false;
                }
            }
            if (allCompleteTip) {
                unreward += 1;
            }
            ret.add(groupId);
            ret.add(finishNum);
            ret.add(totalNum);
            ret.add(unreward);
        } else {
            ret.add(0);
        }
        return ret;
    }

    public void tryUpdateStageTaskFlag(long userId) {
        CommonResponse.getUpdate(userId).stageTaskFlag = this.getStageTaskFlag(userId);
    }
    
    public void recordFarmResource(long userId, int resourceGid, int value) {
        if (GlobalType.food.id() == resourceGid) {
            
        } else if (GlobalType.oil.id() == resourceGid) {
            
        } else if (GlobalType.rareEarth.id() == resourceGid) {
            recordStageTask(userId, StageTaskType.FarmRareEarth, value);
        } else if (GlobalType.iron.id() == resourceGid) {
            recordStageTask(userId, StageTaskType.FarmIron, value);
        }
    }

    /**
     * 城堡等级                                     不推章节
     * 5、6、7            1,2,3,4
     * 8、9、10           1~19
     * 11、12            1~27
     * 13、14            1~31
     * 15                1~36
     * 17~35             1~37
     * 
     * 步骤：
     * 1、准备数据
     * 2、执行洗数据sql，备份、清理
     * 3、更新新配置、维护代码
     * 4、检查
     */
    //洗数据的代码，已经废弃不用了
    @Deprecated
    public void onceUpdateTask(){
        if(!SystemConfigService.instance.isStageTaskUpdateOpen()){
            return;
        }
        
        long time = System.currentTimeMillis();
        if(SystemConfigService.instance.getStageTaskVersion() != 0){
            return;
        }
        
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        try {
            //dbTool.executeUpdate("delete from " + UserStageTask.EntryTableName,new Object[] {});
            /**dbTool.executeUpdate("delete from " + UserStageTask.EntryTableName + " where user_id in (" 
               + "select u.id as id, b.level as citylevel  from user_info u, user_building b where and u.id=b.user_id and b.gid=? and b.level>=? )" ,
               new Object[] {GlobalType.cityMajorCity.id(), 3});*/
        } catch (Exception exp) {
            
        }
        
        List<UserStageTask> stageTasks = new ArrayList<UserStageTask>();
        List<Map> resultMap = dbTool.getList(
                "select u.id as id, b.level as citylevel  from user_info u, user_building b where u.id=b.user_id and b.gid=? and b.level>=? ",
                new Object[] { GlobalType.cityMajorCity.id(), 4 });
        for (Map row : resultMap) {
            long id = ((Number) row.get("id")).longValue();
            int level = ((Number) row.get("citylevel")).intValue()+1;
            if(level <= 7){//1,2,3
                Map<Integer, StageTaskConf> confMap = ConfigManager.getInstance().getStageTaskConfMap(0);
                for (Entry<Integer, StageTaskConf> entry : confMap.entrySet()) {
                    StageTaskConf conf = entry.getValue();
                    if(conf.getGroupId() > 4){
                        continue;
                    }
                    UserStageTask task = new UserStageTask();
                    task.setUserId(id);
                    task.setTaskId(conf.getTaskId());
                    task.setGroupId(conf.getGroupId());
                    task.setTargetValue(conf.getTargetCount());
                    task.setConfVersion(conf.getConfVersion());
                    task.setCurrentValue(conf.getTargetCount());
                    task.setGroupRewards(true);
                    task.setTaskRewards(true);
                    task.setGuide(true);
                    //this.createTask(task);
                    stageTasks.add(task);
                }
            }else if(level <= 10){//1~19
                Map<Integer, StageTaskConf> confMap = ConfigManager.getInstance().getStageTaskConfMap(0);
                for (Entry<Integer, StageTaskConf> entry : confMap.entrySet()) {
                    StageTaskConf conf = entry.getValue();
                    if(conf.getGroupId() > 19){
                        continue;
                    }
                    UserStageTask task = new UserStageTask();
                    task.setUserId(id);
                    task.setTaskId(conf.getTaskId());
                    task.setGroupId(conf.getGroupId());
                    task.setTargetValue(conf.getTargetCount());
                    task.setConfVersion(conf.getConfVersion());
                    task.setCurrentValue(conf.getTargetCount());
                    task.setGroupRewards(true);
                    task.setTaskRewards(true);
                    task.setGuide(true);
                    //this.createTask(task);
                    stageTasks.add(task);
                }
            }else if(level <= 12){//1~27
                Map<Integer, StageTaskConf> confMap = ConfigManager.getInstance().getStageTaskConfMap(0);
                for (Entry<Integer, StageTaskConf> entry : confMap.entrySet()) {
                    StageTaskConf conf = entry.getValue();
                    if(conf.getGroupId() > 27){
                        continue;
                    }
                    UserStageTask task = new UserStageTask();
                    task.setUserId(id);
                    task.setTaskId(conf.getTaskId());
                    task.setGroupId(conf.getGroupId());
                    task.setTargetValue(conf.getTargetCount());
                    task.setConfVersion(conf.getConfVersion());
                    task.setCurrentValue(conf.getTargetCount());
                    task.setGroupRewards(true);
                    task.setTaskRewards(true);
                    task.setGuide(true);
                    //this.createTask(task);
                    stageTasks.add(task);
                }
            }else if(level <= 14){//1~31
                Map<Integer, StageTaskConf> confMap = ConfigManager.getInstance().getStageTaskConfMap(0);
                for (Entry<Integer, StageTaskConf> entry : confMap.entrySet()) {
                    StageTaskConf conf = entry.getValue();
                    if(conf.getGroupId() > 31){
                        continue;
                    }
                    UserStageTask task = new UserStageTask();
                    task.setUserId(id);
                    task.setTaskId(conf.getTaskId());
                    task.setGroupId(conf.getGroupId());
                    task.setTargetValue(conf.getTargetCount());
                    task.setConfVersion(conf.getConfVersion());
                    task.setCurrentValue(conf.getTargetCount());
                    task.setGroupRewards(true);
                    task.setTaskRewards(true);
                    task.setGuide(true);
                    //this.createTask(task);
                    stageTasks.add(task);
                }
            }else if(level <= 15){//1~36
                Map<Integer, StageTaskConf> confMap = ConfigManager.getInstance().getStageTaskConfMap(0);
                for (Entry<Integer, StageTaskConf> entry : confMap.entrySet()) {
                    StageTaskConf conf = entry.getValue();
                    if(conf.getGroupId() > 36){
                        continue;
                    }
                    UserStageTask task = new UserStageTask();
                    task.setUserId(id);
                    task.setTaskId(conf.getTaskId());
                    task.setGroupId(conf.getGroupId());
                    task.setTargetValue(conf.getTargetCount());
                    task.setConfVersion(conf.getConfVersion());
                    task.setCurrentValue(conf.getTargetCount());
                    task.setGroupRewards(true);
                    task.setTaskRewards(true);
                    task.setGuide(true);
                    //this.createTask(task);
                    stageTasks.add(task);
                }
            }else if(level <= 35){//1~37
                Map<Integer, StageTaskConf> confMap = ConfigManager.getInstance().getStageTaskConfMap(0);
                for (Entry<Integer, StageTaskConf> entry : confMap.entrySet()) {
                    StageTaskConf conf = entry.getValue();
                    UserStageTask task = new UserStageTask();
                    task.setUserId(id);
                    task.setTaskId(conf.getTaskId());
                    task.setGroupId(conf.getGroupId());
                    task.setTargetValue(conf.getTargetCount());
                    task.setConfVersion(conf.getConfVersion());
                    task.setCurrentValue(conf.getTargetCount());
                    task.setGroupRewards(true);
                    task.setTaskRewards(true);
                    task.setGuide(true);
                    //this.createTask(task);
                    stageTasks.add(task);
                }
            }
            
        }
        
        String sql = "INSERT INTO `user_stage_task` (user_id,task_id,group_id,cur_val,tar_val,guide,task_r,group_r,conf_version) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);";
        
        //this.insertBatch(sql, stageTasks);
        this.analyseSqlAndInsert(stageTasks);
        SystemConfigService.instance.updateStageTaskVersion();
        long cost = System.currentTimeMillis() - time;
        LoggerService.debug("init new stage task cost time:"+cost);
    }
    
    public boolean analyseSqlAndInsert(List<UserStageTask> stageTasks) {
        StringBuffer buffer = new StringBuffer();
        String sql = "INSERT INTO `user_stage_task` (user_id,task_id,group_id,cur_val,tar_val,guide,task_r,group_r,conf_version) "
                + "VALUES";
        buffer.append(sql);
        buffer.append(" ");
        JdbcTemplate jdbcTemplate = GameStorageManager.getInstance().getDbTool().getJdbcTemplate();
        
//        try {
//            File file = new File("logs/user_stage_task.sql");
//            if (file.exists()) {
//                file.delete();
//            }
//            file.createNewFile();
//            FileWriter fWriter = new FileWriter(file,true);
//            BufferedWriter bufferedWriter = new BufferedWriter(fWriter);
            
            for(int i =0;i<stageTasks.size();i++){
                UserStageTask stageTask = stageTasks.get(i);
                buffer.append("(");
                buffer.append(stageTask.getUserId() + ",");
                buffer.append(stageTask.getTaskId() + ",");
                buffer.append(stageTask.getGroupId() + ",");
                buffer.append(stageTask.getCurrentValue() + ",");
                buffer.append(stageTask.getTargetValue() + ",");
                buffer.append((stageTask.isGuide()==true?1:0) + ",");
                buffer.append((stageTask.isTaskRewards()==true?1:0) + ",");
                buffer.append((stageTask.isGroupRewards()==true?1:0) + ",");
                buffer.append(stageTask.getConfVersion());
                buffer.append(")");
                if((i == (stageTasks.size()-1))){
                    buffer.append(";");
                    jdbcTemplate.execute(buffer.toString());
                }else{
                    if(i%1000 == 0){
                        buffer.append(";");
                        jdbcTemplate.execute(buffer.toString());
                        buffer = new StringBuffer();
                        //buffer.append("\r\n");
                        buffer.append(sql);
                        buffer.append(" ");
                    }else{
                        buffer.append(",");
                    }
                }
                
            }
//            String analyseSql = buffer.toString();
//            
//            bufferedWriter.write(analyseSql);
//            bufferedWriter.newLine();
//            bufferedWriter.flush();
//            bufferedWriter.close();
//        } catch (FileNotFoundException e) {
//            e.printStackTrace();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
        
        return true;
    }
    
    public void onceInitNewTask(){
        if(!SystemConfigService.instance.isStageTaskInitNewOpen()){
            return;
        }
        
        long time = System.currentTimeMillis();
        if(SystemConfigService.instance.getStageTaskInitNewVersion() != 0){
            return;
        }
        
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        
        String sql = "INSERT INTO `user_stage_task_new` (user_id,task_id,group_id,cur_val,guide,task_r,group_r,conf_version) "
                + "VALUES";
        List<Map> alreadyInitMap = dbTool.getList(
                "SELECT user_id FROM user_stage_task_record WHERE init_state = 1",
                new Object[] {});
        List<Long> alreadyInitUsers = Lists.newArrayList();
        for (Map row : alreadyInitMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            alreadyInitUsers.add(userId);
        }
        StringBuilder builder = null;
        Map<Long,Integer> deleteGroupId = Maps.newHashMap();
        
        List<Map> resultMaxMap = dbTool.getList(
                "SELECT user_id,group_id FROM user_stage_task WHERE task_r=1 AND group_r = 1 AND group_id = 37 GROUP BY user_id",
                new Object[] {});
        
        for (Map row : resultMaxMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            int curGroupId = ((Number) row.get("group_id")).intValue();
            if(alreadyInitUsers.contains(userId)){
                continue;
            }
            List<Map> stageTaskMap = dbTool.getList(
                    "SELECT * FROM user_stage_task WHERE user_id = ? AND group_id = ?;",
                    new Object[] {userId, curGroupId});
            int i= 0;
            builder = new StringBuilder();
            builder.append(sql);
            for(Map stageTaskRow : stageTaskMap){
                long uid = ((Number) stageTaskRow.get("user_id")).longValue();
                int taskId = ((Number) stageTaskRow.get("task_id")).intValue();
                int groupId = ((Number) stageTaskRow.get("group_id")).intValue();
                long currentValue = ((Number) stageTaskRow.get("cur_val")).longValue();
                String guide = stageTaskRow.get("guide").toString();
                String taskRewards = stageTaskRow.get("task_r").toString();
                String groupRewards = stageTaskRow.get("group_r").toString();
                int confVersion = ((Number) stageTaskRow.get("conf_version")).intValue();
                
                builder.append(" ");
                builder.append("(");
                builder.append(uid + ",");
                builder.append(taskId + ",");
                builder.append(groupId + ",");
                
                builder.append(currentValue + ",");
                builder.append((guide.equals("true")?1:0) + ",");
                builder.append((taskRewards.equals("true")?1:0) + ",");
                builder.append((groupRewards.equals("true")?1:0) + ",");
                builder.append(confVersion);
                builder.append(")");
                if((i == (stageTaskMap.size()-1))){
                    builder.append(";");
                }else{
                    builder.append(",");
                }
                i++;
            }
            deleteGroupId.put(userId, curGroupId);
            if(builder.length() > 0){
                dbTool.getJdbcTemplate().execute(builder.toString());
            }
        }
        
        List<Map> resultMap = dbTool.getList(
                "SELECT user_id,MIN(group_id) AS cur_group_id FROM user_stage_task WHERE task_r=0 OR group_r = 0 GROUP BY user_id",
                new Object[] {});
        
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            int curGroupId = ((Number) row.get("cur_group_id")).intValue();
            if(alreadyInitUsers.contains(userId)){
                continue;
            }
            List<Map> stageTaskMap = dbTool.getList(
                    "SELECT * FROM user_stage_task WHERE user_id = ? AND group_id = ?;",
                    new Object[] {userId, curGroupId});
            int i= 0;
            builder = new StringBuilder();
            builder.append(sql);
            for(Map stageTaskRow : stageTaskMap){
                long uid = ((Number) stageTaskRow.get("user_id")).longValue();
                int taskId = ((Number) stageTaskRow.get("task_id")).intValue();
                int groupId = ((Number) stageTaskRow.get("group_id")).intValue();
                long currentValue = ((Number) stageTaskRow.get("cur_val")).longValue();
                String guide = stageTaskRow.get("guide").toString();
                String taskRewards = stageTaskRow.get("task_r").toString();
                String groupRewards = stageTaskRow.get("group_r").toString();
                int confVersion = ((Number) stageTaskRow.get("conf_version")).intValue();
                
                builder.append(" ");
                builder.append("(");
                builder.append(uid + ",");
                builder.append(taskId + ",");
                builder.append(groupId + ",");
                
                builder.append(currentValue + ",");
                builder.append((guide.equals("true")?1:0) + ",");
                builder.append((taskRewards.equals("true")?1:0) + ",");
                builder.append((groupRewards.equals("true")?1:0) + ",");
                builder.append(confVersion);
                builder.append(")");
                if((i == (stageTaskMap.size()-1))){
                    builder.append(";");
                }else{
                    builder.append(",");
                }
                i++;
            }
            deleteGroupId.put(userId, curGroupId);
            if(builder.length() > 0){
                dbTool.getJdbcTemplate().execute(builder.toString());
            }
        }
        long initNewCostTime = System.currentTimeMillis()-time;
        LoggerService.debug("initUserStageTask init new cost time:"+initNewCostTime);
        
        List<Map> initRecordMap = dbTool.getList(
                "SELECT user_id,task_id,cur_val FROM user_stage_task WHERE task_id IN(29040,32030,32040,33030,36040);",
                new Object[] {});
        for(Map initRow : initRecordMap){
            long uid = ((Number) initRow.get("user_id")).longValue();
            long taskId = ((Number) initRow.get("task_id")).intValue();
            long currentValue = ((Number) initRow.get("cur_val")).longValue();
            if(alreadyInitUsers.contains(uid)){
                continue;
            }
            
            int taskType = 0;
            if(taskId == 29040){
                taskType = StageTaskType.UpStarHero.id();
            }else if(taskId == 32030){
                taskType = StageTaskType.TotalRecruitInfantry.id();
            }else if(taskId == 32040){
                taskType = StageTaskType.TotalRecruitArcher.id();
            }else if(taskId == 33030){
                taskType = StageTaskType.TotalRecruitCavalry.id();
            }else if(taskId == 36040){
                taskType = StageTaskType.FarmIron.id();
            }
            if(taskType == 0){
                continue;
            }
            UserStageTaskRecord record = this.findStageTaskRecord(uid,taskType);
            if(record == null){
                record = new UserStageTaskRecord();
                record.setUserId(uid);
                record.setInitState(0);
                record.setTaskType(taskType);
                record.setRecord(0);
                this.storageManager.create(record);
            }else{
                int oldValue = record.getRecord();
                if(currentValue > oldValue){
                    record.setRecord((int) currentValue);
                    this.storageManager.update(record);
                }
            }
        }
        long initRecordCostTime = System.currentTimeMillis()-time;
        LoggerService.debug("initUserStageTask init record cost time:"+initRecordCostTime);
        for(Entry<Long, Integer> entry:deleteGroupId.entrySet()){
            dbTool.executeUpdate("delete from " + UserStageTask.EntryTableName + " where user_id = ? AND group_id >= ?", new Object[] {entry.getKey(),entry.getValue()});
        }
        SystemConfigService.instance.updateStageTaskInitNewVersion();
        long totalCostTime = System.currentTimeMillis()-time;
        LoggerService.debug("initUserStageTask and record total cost time:"+totalCostTime);
        
    }
    
    public int oldFindCurrentGroupId(long userId) {
        List<UserStageTask> tasks = this.findStageTasks(userId);
        int currentGroup = 0;
        for (UserStageTask task : tasks) {
            if (!task.isTaskRewards() || !task.isGroupRewards()) {
                currentGroup = task.getGroupId();
                break;
            }
        }
        return currentGroup;
    }
    
    public void initNewTaskByUserId(long userId){
        //用StageTaskType.UpStarHero.id()这个类型的record的initState来判断
        UserStageTaskRecord initRecord = this.findStageTaskRecord(userId,StageTaskType.UpStarHero.id());
        if(initRecord == null){
            initRecord = new UserStageTaskRecord();
            initRecord.setUserId(userId);
            initRecord.setInitState(0);
            initRecord.setTaskType(StageTaskType.UpStarHero.id());
            initRecord.setRecord(0);
            this.storageManager.create(initRecord);
        }
        if(initRecord.getInitState() == 1){
            return;
        }
        initRecord.setInitState(1);
        this.storageManager.update(initRecord);
        backupStageData(userId);
        int currentGroupId = this.oldFindCurrentGroupId(userId);
        if(currentGroupId == 0){
            currentGroupId = findMaxGroupId(AccountExtService.instance.getUserTutorialIndex(userId));
        }
        List<UserStageTask> tasks = this.findStageTasks(userId);
        for(UserStageTask task:tasks){
            int taskType = 0;
            if(task.getTaskId() == 29040){
                taskType = StageTaskType.UpStarHero.id();
            }else if(task.getTaskId() == 32030){
                taskType = StageTaskType.TotalRecruitInfantry.id();
            }else if(task.getTaskId() == 32040){
                taskType = StageTaskType.TotalRecruitArcher.id();
            }else if(task.getTaskId() == 33030){
                taskType = StageTaskType.TotalRecruitCavalry.id();
            }else if(task.getTaskId() == 36040){
                taskType = StageTaskType.FarmIron.id();
            }else if(task.getTaskId() == 34030){
                taskType = StageTaskType.AllianceBuild.id();
            }
            if(taskType != 0){
                UserStageTaskRecord record = this.findStageTaskRecord(task.getUserId(),taskType);
                if(record == null){
                    record = new UserStageTaskRecord();
                    record.setUserId(task.getUserId());
                    record.setInitState(0);
                    record.setTaskType(taskType);
                    record.setRecord((int) task.getCurrentValue());
                    this.storageManager.create(record);
                }else{
                    int oldValue = record.getRecord();
                    if(task.getCurrentValue() > oldValue){
                        record.setRecord((int) task.getCurrentValue());
                        this.storageManager.update(record);
                    }
                }
            }
            if(task.getGroupId() == currentGroupId){
                UserStageTaskNew taskNew = new UserStageTaskNew();
                taskNew.setUserId(task.getUserId());
                taskNew.setTaskId(task.getTaskId());
                taskNew.setGroupId(task.getGroupId());
                taskNew.setConfVersion(task.getConfVersion());
                taskNew.setCurrentValue(task.getCurrentValue());
                taskNew.setGuide(task.isGuide());
                taskNew.setTaskRewards(task.isTaskRewards());
                taskNew.setGroupRewards(task.isGroupRewards());
                this.createTask(taskNew);
                this.storageManager.delete(task);
            }
            if(task.getGroupId() > currentGroupId){
                this.storageManager.delete(task);
            }
        }
        
    }

    private void backupStageData(long userId) {
        try {
            //用try catch的原因是避免备份错误对业务逻辑造成影响，备份仅仅只是一个保险措施
            int count = this.storageManager.getDbTool().executeUpdate("insert into user_stage_task_bk2 select * from user_stage_task where user_id=?",
                    new Object[] { userId });
            LoggerService.debug("backup user {} stage task data!record count={}", userId, count);
        } catch (Exception e) {
            LoggerService.error("backup stage data error!user=" + userId, e);
        }

    }
}
