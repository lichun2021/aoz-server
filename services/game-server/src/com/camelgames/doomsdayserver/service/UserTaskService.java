package com.camelgames.doomsdayserver.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.SortedSet;

import com.camelgames.UnknownException;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameEnums.TaskStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.TutorialType;
import com.camelgames.doomsdayserver.ServerEnums.UserTaskProcessType;
import com.camelgames.doomsdayserver.ServerEnums.WorldMissionType;
import com.camelgames.doomsdayserver.bean.AcademyTech;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.DefenceTowerTech;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserTask;
import com.camelgames.doomsdayserver.configs.AcademyTechConf.AcademyTechLevelConf;
import com.camelgames.doomsdayserver.configs.AcademyTechConfManager;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.UserTaskConf;
import com.camelgames.doomsdayserver.configs.UserTaskConfManager;
import com.camelgames.doomsdayserver.configs.UserTechConf;
import com.camelgames.doomsdayserver.configs.UserTechConf.UserTechLevelConf;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTask;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.EntryObject;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class UserTaskService {

    public static UserTaskService instance;

    protected GameStorageManager storageManager;

    public UserTaskService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createUser(UserInfo user) {
        checkNewLine(user);
    }

    public void processLogin(UserInfo user) {
        checkNewLine(user);

        // 检查并保证数据库中的ID全部都在配置表中存在，如果配置表中不存在，则删除
        Map<Integer, UserTaskConf> tasksMap = ConfigManager.getInstance().getUserTaskConfMap();
        List<UserTask> tasks = findByOwnerId(UserTask.class, user.getId());
        for (UserTask task : tasks) {
            boolean needUpdate = false;
            Set<Integer> sets = Sets.newHashSet(task.getTasks().keySet());
            for (int id : sets) {
                if (!tasksMap.containsKey(id)) {
                    task.getTasks().remove(id);

                    needUpdate = true;
                }
            }
            if (needUpdate) {
                this.update(task);
            }
        }
    }

    private void checkNewLine(UserInfo user) {
        Map<Integer, UserTaskConf> tasksMap = ConfigManager.getInstance().getUserTaskConfMap();
        Set<Integer> lineInConf = Sets.newHashSet();
        for (UserTaskConf conf : tasksMap.values())
            lineInConf.add(conf.getTaskLine());

        Set<Integer> lineInDb = Sets.newHashSet();
        List<UserTask> tasks = findByOwnerId(UserTask.class, user.getId());
        for (UserTask ut : tasks)
            lineInDb.add(ut.getLine());

        Set<Integer> newAddLine = Sets.difference(lineInConf, lineInDb);
        for (int newLine : newAddLine) {
            UserTask task = new UserTask();
            task.setUserId(user.getId());
            task.setLine(newLine);

            // 初始化所有新增任务的target值
            int target = 0;
            UserTaskConf lineConf = getUserTaskConfByLine(newLine);
            if (lineConf.getRequireType() == UserTaskProcessType.UpgradeBuilding.id()) {
                Building maxLvlBuild = CityService.instance.getMaxLevelBuilding(user, lineConf.getTargetGid());
                target = maxLvlBuild == null ? 0 : maxLvlBuild.getLevel() + 1;
            } else if (lineConf.getRequireType() == UserTaskProcessType.UpgradeTech.id()) {
                AcademyTech tech = AcademyTechService.instance.getAcademyTech(user.getId());
                if (tech.getTechs().containsKey(lineConf.getTargetGid())) {
                    target = tech.getTechs().get(lineConf.getTargetGid()) + 1;
                }
            } else if (lineConf.getRequireType() == UserTaskProcessType.HaveBuilding.id()) {
                target = CityService.instance.getBuildings(user, lineConf.getTargetGid()).size();
            } else if (lineConf.getRequireType() == UserTaskProcessType.KillOtherSolider.id()) {
                target = UserStatisticService.instance.getBattleStatByUid(user.getId()).getKillCountInt();
            } else if (lineConf.getRequireType() == UserTaskProcessType.Power.id()) {
                target = UserStatisticService.instance.getUserPower(user.getId());
            } else if (lineConf.getRequireType() == UserTaskProcessType.HaveSolider.id()) {
//                Map<Integer, Integer> soldiers = ArmyService.instance.getUserArmySoldiers(user.getId());
//                for (Entry<Integer, Integer> entry : soldiers.entrySet()){
//                    target += getSoliderPopulationByBuilding(userId, buildingId);  
//                }
                target += getAllSoliderPopulation(user.getId());
                    
            } else if (lineConf.getRequireType() == UserTaskProcessType.RecruitSpecifySolider.id()) {
//                Map<Integer, Integer> soldierMap = ArmyService.instance.getUserArmySoldiers(user.getId());
//                if (soldierMap.containsKey(lineConf.getTargetGid())){
//                    WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(lineConf.getTargetGid());
//                    int buildingGid = warriorConf.getRecruitBuilding();
//                    target = getSoliderPopulationByBuilding(user.getId(), buildingGid);
//                }
//                target += getAllSoliderPopulation(user.getId());
                target = 0;
            } else if (lineConf.getRequireType() == UserTaskProcessType.TotalRecruitInfantry.id()) {
//                target = getSoliderPopulationByBuilding(user.getId(), GlobalType.cityBarracks.getId());
                target = 0;
            } else if (lineConf.getRequireType() == UserTaskProcessType.TotalRecruitCavalry.id()) {
                target = 0;
            } else if (lineConf.getRequireType() == UserTaskProcessType.TotalRecruitArcher.id()) {
                target = 0;
            } else if (lineConf.getRequireType() == UserTaskProcessType.ZombieSoldierRecruit.id()) {
                target = 0;
            }
            else if (lineConf.getRequireType() == UserTaskProcessType.OilProduction.id()) {
                target = CityService.instance.getGetResBuildTotalEffect(user.getId(), GlobalType.cityOilMine);
            } else if (lineConf.getRequireType() == UserTaskProcessType.FoodProduction.id()) {
                target = CityService.instance.getGetResBuildTotalEffect(user.getId(), GlobalType.cityFoodMine);
            } else if (lineConf.getRequireType() == UserTaskProcessType.IronProduction.id()) {
                target = CityService.instance.getGetResBuildTotalEffect(user.getId(), GlobalType.cityIronMine);
            } else if (lineConf.getRequireType() == UserTaskProcessType.RareEarthProduction.id()) {
                target = CityService.instance.getGetResBuildTotalEffect(user.getId(), GlobalType.cityRareEarthMine);
            }else if(lineConf.getRequireType() == UserTaskProcessType.DefenceTowerLevel.id()){
                DefenceTowerTech tech = DefenceTowerService.instance.getDefenceTowerTech(user.getId());
                
                target = tech.getLevel(lineConf.getTargetGid()) + 1;
            }

            task.setTarget(target);

            UserTaskService.instance.create(task);
        }
    }

//    private int getSoliderNumByType(long userId, WarriorType warriorType) {
//        int num = 0;
//        Map<Integer, Integer> soldiers = ArmyService.instance.getUserArmySoldiers(userId);
//        for (Entry<Integer, Integer> ent : soldiers.entrySet()) {
//            if (WarriorConfManager.getInstance().getWarriorConf(ent.getKey()).getWtype() == warriorType) {
//                num += ent.getValue();
//            }
//        }
//        return num;
//    }
    
//    private int getSoliderNumByBuilding(long userId, int buildingId){
//        int num = 0;
//        Map<Integer, Integer> soldiers = ArmyService.instance.getUserArmySoldiers(userId);
//        for (Entry<Integer, Integer> ent : soldiers.entrySet()) {
//            WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
//            if (warriorConf.getRecruitBuilding() == buildingId) {
//                num += ent.getValue();
//            }
//        }
//        return num;
//    }
    
    private int getSoliderPopulationByBuilding(long userId, int buildingId){
        int num = 0;
        Map<Integer, Integer> soldiers = ArmyService.instance.getUserArmySoldiers(userId);
        for (Entry<Integer, Integer> ent : soldiers.entrySet()) {
            WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
            if (warriorConf.getRecruitBuilding() == buildingId) {
                num += ent.getValue() * WarriorConfManager.getInstance().getWarriorPopulation(ent.getKey()) ;
            }
        }
        return num;
    }
    
    private int getAllSoliderPopulation(long userId){
        int num = 0;
        Map<Integer, Integer> soldiers = ArmyService.instance.getUserArmySoldiers(userId);
        for (Entry<Integer, Integer> ent : soldiers.entrySet()) {
            num += ent.getValue() * WarriorConfManager.getInstance().getWarriorPopulation(ent.getKey()) ;
        }
        return num;
    }

    public UserTaskConf getUserTaskConfByLine(int line) {
        UserTaskConf ret = null;
        for (UserTaskConf conf : ConfigManager.getInstance().getUserTaskConfMap().values()) {
            if (conf.getTaskLine() == line) {
                ret = conf;
                break;
            }
        }
        return ret;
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

    public UserTask findLine(long userId, int line) {
        List<UserTask> tasks = UserTaskService.instance.findByOwnerId(UserTask.class, userId);
        for (UserTask task : tasks) {
            if (task.getLine() == line)
                return task;
        }
        return null;
    }

    /**
     * 攻克其他玩家或营地胜利
     */
    public void recordAttackCityVictory(long userId, MapNode mapNode) {
        if (mapNode.isCity())
            recordTaskTarget(userId, UserTaskProcessType.AttackCityWin, 0, 1);
            UserStageTaskService.instance.recordStageTask(userId, StageTaskType.AttackCityWin, 1);
    }

    /**
     * 消灭其他玩家士兵人口, 不是消灭NPC中的士兵人口
     */
    public void recordKillSolider(long userId, Map<Integer, Integer> map) {
        int soliderNum = 0;//现在记录的是人口
        for (Entry<Integer, Integer> ent : map.entrySet())
            soliderNum += ent.getValue();
        recordTaskTarget(userId, UserTaskProcessType.KillOtherSolider, 0, soliderNum);
    }

    /**
     * 招募士兵
     */
    public void recordAccumulatedSolider(long userId, Map<Integer, Integer> map) {
        Map<Integer, Integer> soliderTypeMap = Maps.newHashMap();
        soliderTypeMap.put(GlobalType.cityBarracks.id(), 0);
        soliderTypeMap.put(GlobalType.cityMachineBarrack.id(), 0);
        soliderTypeMap.put(GlobalType.cityHightechBarrack.id(), 0);
//        soliderTypeMap.put(WarriorType.knight, 0);
//        soliderTypeMap.put(WarriorType.archer, 0);
//        soliderTypeMap.put(WarriorType.mage, 0);

        int soliderTotalPopulation = 0;
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            int soliderPopulation = ent.getValue() * WarriorConfManager.getInstance().getWarriorPopulation(ent.getKey());
            soliderTotalPopulation += soliderPopulation;
            recordTaskTarget(userId, UserTaskProcessType.RecruitSpecifySolider, ent.getKey(), soliderPopulation);
//            recordTaskTarget(userId, UserTaskProcessType.TransTroops, ent.getKey(), ent.getValue());
            UserStageTaskService.instance.recordStageTask(userId, StageTaskType.RecruitSpecifySolider, ent.getKey(), soliderPopulation);
            
            WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
            int buildingGid = warriorConf.getRecruitBuilding();
            if (soliderTypeMap.containsKey(buildingGid)) {
                soliderTypeMap.put(buildingGid, soliderTypeMap.get(buildingGid) + soliderPopulation);
            }
        }
        recordTaskTarget(userId, UserTaskProcessType.HaveSolider, 0, soliderTotalPopulation);
        UserStageTaskService.instance.recordStageTask(userId, StageTaskType.RecruitSoldier, soliderTotalPopulation);
        WorldStageService.instance.recordRecruitSoliderChange(WorldMissionType.recruitSolider, soliderTotalPopulation);
        
        for (Entry<Integer, Integer> ent : soliderTypeMap.entrySet()) {
            if (ent.getValue() == 0)
                continue;
            
            if (ent.getKey() == GlobalType.cityBarracks.id()){
            	recordTaskTarget(userId, UserTaskProcessType.TotalRecruitInfantry, 0, ent.getValue());
//            	UserStageTaskService.instance.recordStageTask(userId, StageTaskType.TotalRecruitInfantry, ent.getValue());
            }
            else if (ent.getKey() == GlobalType.cityMachineBarrack.id()){
            	recordTaskTarget(userId, UserTaskProcessType.TotalRecruitCavalry, 0, ent.getValue());
//            	UserStageTaskService.instance.recordStageTask(userId, StageTaskType.TotalRecruitCavalry, ent.getValue());
            }else if (ent.getKey() == GlobalType.cityHightechBarrack.id()){
            	recordTaskTarget(userId, UserTaskProcessType.TotalRecruitArcher, 0, ent.getValue());
//            	UserStageTaskService.instance.recordStageTask(userId, StageTaskType.TotalRecruitArcher, ent.getValue());            	
            }
        }
    }
    
    /**
     * 招募生化士兵
     */
    public void recordZombieSoldierRecruit(long userId, Map<Integer, Integer> map) {
        int totalPopulation = 0;
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            int population = ent.getValue() * WarriorConfManager.getInstance().getWarriorPopulation(ent.getKey());
            totalPopulation += population;
        }
        recordTaskTarget(userId, UserTaskProcessType.ZombieSoldierRecruit, 0, totalPopulation); // Gid=0, 与以上3个累计任务类似, 仅用UserTaskType确定任务
    }
    
    /**
     * 攻击NPC
     */
    public void recordAttackNpcVictory(long userId, int gid) {
        recordTaskTarget(userId, UserTaskProcessType.AttackNpcWin, gid, 1);
    }
    
    /**
     * 击杀特定等级僵尸
     * @param userId
     * @param level
     */
    public void recordKillLvlMonster(long userId, int level){
        recordTaskTarget(userId, UserTaskProcessType.KillZombie, level+1, 1);
    }
    
    /**
     * 记录使用道具
     * @param userId
     * @param gid
     */
//    public void recordUseItem(long userId, int gid){
//        recordTaskTarget(userId, UserTaskProcessType.UseItem, gid, 1);
//    }
    
    /**
     * 记录升级英雄
     * @param user
     * @param upgradeherolevel
     * @param level
     */
//    public void recordUpgradeHeroLevel(long userId, UserTaskProcessType upgradeherolevel, int level) {
//        recordTaskTarget(userId, UserTaskProcessType.UpgradeHeroLevel, 0, level);
//    }
    
    /**
     * 加入一个联盟
     * @param userId
     * @param joinalliance
     * @param id
     * @param i
     */
//    public void recordJoinAlliance(long userId, StageTaskType joinalliance, int id, int i) {
//        recordTaskTarget(userId, UserTaskProcessType.JoinAlliance, 0, 1);
//    }
    
    /**
     * 记录建造高速机枪
     * @param userId
     */
//    public void recordBuildGSJQ(long userId) {
//        recordTaskTarget(userId, UserTaskProcessType.BuildGSJQTower, 16842784, 1);
//    }
    
    /**
     * 记录科技任务
     */
    public void recordAcademyTech(long userId, int gid, int level) {
        // 注意:level + 1
        int taskTarget = level + 1;
        recordTaskTarget(userId, UserTaskProcessType.UpgradeTech, gid, taskTarget);
    }
    
    public void recordDefenceTowerTech(long userId,int gid,int level){
        int taskTarget = level + 1;
        recordTaskTarget(userId, UserTaskProcessType.DefenceTowerLevel, gid, taskTarget);
    }
    
    /**
     * 扩充 激活车队
     * @param user
     * @param expansion
     * @param gid
     * @param v
     */
//    public void recordVehicleTech(UserInfo user, int gid, int v) {
//        recordTaskTarget(user.getId(), UserTaskProcessType.Expansion, gid, v);
//    }
    
    /**
     * 记录资源援助
     * @param id
     * @param transportresource
     * @param i
     */
//    public void recordTransportResource(long id, int v) {
//        recordTaskTarget(id, UserTaskProcessType.ResourceAssis, 0, v);
//    }
    
    /**
     * 记录联盟捐献
     * @param id
     * @param alliancedonate
     * @param i
     */
//    public void recordAllianceDonate(long id, int v) {
//        recordTaskTarget(id, UserTaskProcessType.AllianceDonate, 0, v);
//    }
//    
    /**
     * 记录联盟帮助
     * @param id
     * @param alliancedonate
     * @param i
     */
//    public void recordAllianceHelp(long id, int v) {
//        recordTaskTarget(id, UserTaskProcessType.AllianceHelp, 0, v);
//    }
    
    /**
     * 记录科技研究次数
     * @param id
     * @param alliancedonate
     * @param i
     */
//    public void recordAcademyTechResearch(long id, int v) {
//        recordTaskTarget(id, UserTaskProcessType.DevelopTech, 0, v);
//    }
    
    /**
     * 记录废墟探险
     * @param userId
     * @param v
     */
//    public void recordRallyRunis(long userId, int v) {
//        recordTaskTarget(userId, UserTaskProcessType.ExploreCityRuins, 0, v);
//    }
    
    /**
     * 记录获得联盟荣誉
     * @param id
     * @param score
     */
//    public void recordUserAllianceHoner(long userId, int score) {
//        recordTaskTarget(userId, UserTaskProcessType.AllianceBuild, 0, score);
//    }
    
    /**
     * 记录废墟挑战波数
     * @param userId
     * @param score
     */
//    public void recordRallyRunisStage(long userId, int score){
//        recordTaskTarget(userId, UserTaskProcessType.RuinsAttack, 0, score);
//    }

    /**
     * 记录建筑物数量,只在创建时调用
     */
    public void recordBuildingCount(Building build) {
        UserInfo userInfo = AccountService.instance.getUserInfo(build.getUserId());
        List<Building> builds = CityService.instance.getBuildings(userInfo, build.getGid());
        recordTaskTarget(build.getUserId(), UserTaskProcessType.HaveBuilding, build.getGid(), builds.size());
    }

    /**
     * 记录建筑物等级
     */
    public void recordBuildingMaxLvl(Building build) throws UnknownException {
        GlobalType gt = GlobalType.get(build.getGid());

        UserInfo userInfo = AccountService.instance.getUserInfo(build.getUserId());
        switch (gt) {
        case cityMajorCity:
        case cityHospital:
        case cityAcademy:
        case cityEmbassy:
        case cityStore:
        case cityWall:
        case cityBarracks:
        case cityOilMine:
        case cityIronMine:
        case cityRareEarthMine:
        case cityFoodMine:
        case cityTrainField:
        case cityFirstAid:
        case citySoulForge:
        case cityWarHall:
        case cityDrillField:
        case cityTower:
        case zombiePetBuilding:
        case cityCommandCenter:
        case cityMachineBarrack:
        case cityHightechBarrack:
        case cityDwelling:
        case cityVehicleFactory:
            Building maxLvlBuild = CityService.instance.getMaxLevelBuilding(userInfo, build.getGid());
            int taskTarget = maxLvlBuild == null ? 0 : maxLvlBuild.getLevel() + 1;
            recordTaskTarget(userInfo.getId(), UserTaskProcessType.UpgradeBuilding, build.getGid(), taskTarget);
            break;
        default:
            break;
        }
        
        UserStageTaskService.instance.tryUpdateStageTaskFlag(userInfo.getId());
    }

    /**
     * 战力值统计
     */
    public void recordPower(long userId) {
        int power = WorldUserManager.getInstance().getUserRead(userId).getPower();
        recordTaskTarget(userId, UserTaskProcessType.Power, 0, power);
    }

    public void recordFarmResource(long userId, int resourceGid, int value) {
        if (GlobalType.food.id() == resourceGid) {
            recordTaskTarget(userId, UserTaskProcessType.FarmFood, 0, value);
            TutorialService.instance.recordTutorTask(userId, TutorialType.FarmFood, 0, value);
            WorldStageService.instance.recordFarmResource(WorldMissionType.farmResource, value);
        } else if (GlobalType.oil.id() == resourceGid) {
            recordTaskTarget(userId, UserTaskProcessType.FarmOil, 0, value);
            WorldStageService.instance.recordFarmResource(WorldMissionType.farmResource, value);
        } else if (GlobalType.rareEarth.id() == resourceGid) {
            recordTaskTarget(userId, UserTaskProcessType.FarmRareEarth, 0, value);
            WorldStageService.instance.recordFarmResource(WorldMissionType.farmResource, value * 10);
        } else if (GlobalType.iron.id() == resourceGid) {
            recordTaskTarget(userId, UserTaskProcessType.FarmIron, 0, value);
            WorldStageService.instance.recordFarmResource(WorldMissionType.farmResource, value * 5);
        }
    }

    public void recordResourceProductionByUpgradeBuild(long userId, GlobalType buildType) {
        
        UserStageTaskService.instance.recordResourceProductionByUpgradeBuild(userId, buildType);
        
        UserTaskProcessType processType = null;
        if (buildType == GlobalType.cityFoodMine) {
            processType = UserTaskProcessType.FoodProduction;
        } else if (buildType == GlobalType.cityOilMine) {
            processType = UserTaskProcessType.OilProduction;
        } else if (buildType == GlobalType.cityIronMine) {
            processType = UserTaskProcessType.IronProduction;
        } else if (buildType == GlobalType.cityRareEarthMine) {
            processType = UserTaskProcessType.RareEarthProduction;
        }
        if (processType == null)
            return;
        int total = CityService.instance.getGetResBuildTotalEffect(userId, buildType);
        if (total > 0) {
            recordTaskTarget(userId, processType, 0, total);
        }
    }

    public void recordResourceProductionByUpgradeUserTech(long userId, int techGid, int techLevel) {
        GlobalType buildType = null;
        UserTechConf techConf = ConfigManager.getInstance().getUserTechConfMap().get(techGid);
        if (techConf != null) {
            UserTechLevelConf lvlConf = techConf.getUserTechLevelConf(techLevel);
            if (lvlConf != null && lvlConf.getTypeCount() != null) {
                if (lvlConf.getTypeCount().type == TechEffectType.foodProductionPercent.id()) {
                    buildType = GlobalType.cityFoodMine;
                } else if (lvlConf.getTypeCount().type == TechEffectType.oilProductionPercent.id()) {
                    buildType = GlobalType.cityOilMine;
                } else if (lvlConf.getTypeCount().type == TechEffectType.rareEarthProductionPercent.id()) {
                    buildType = GlobalType.cityRareEarthMine;
                } else if (lvlConf.getTypeCount().type == TechEffectType.ironProductionPercent.id()) {
                    buildType = GlobalType.cityIronMine;
                }
            }
        }
        if (buildType != null) {
            recordResourceProductionByUpgradeBuild(userId, buildType);
        }
    }

    public void recordResourceProductionByUpgradeAcademyTech(long userId, int techGid, int techLevel) {
        AcademyTechLevelConf lvConf = AcademyTechConfManager.getInstance().getAcademyTechLevelConf(techGid, techLevel);
        GlobalType buildType = null;
        if (lvConf != null && lvConf.getEffect() != null) {
            if (lvConf.hasEffect() && lvConf.getEffect().type == TechEffectType.foodProductionPercent.id()) {
                buildType = GlobalType.cityFoodMine;
            } else if (lvConf.hasEffect() && lvConf.getEffect().type == TechEffectType.oilProductionPercent.id()) {
                buildType = GlobalType.cityOilMine;
            } else if (lvConf.hasEffect() && lvConf.getEffect().type == TechEffectType.rareEarthProductionPercent.id()) {
                buildType = GlobalType.cityRareEarthMine;
            } else if (lvConf.hasEffect() && lvConf.getEffect().type == TechEffectType.ironProductionPercent.id()) {
                buildType = GlobalType.cityIronMine;
            }
        }
        if (buildType != null) {
            recordResourceProductionByUpgradeBuild(userId, buildType);
        }
    }

    /**
     * 只用于记录每条任务线的"任务要求值",即TaskTarget, 不涉及任务状态的修改
     */
    private void recordTaskTarget(long userId, UserTaskProcessType ptype, int v1, int v2) {
        Map<Integer, UserTaskConf> taskMap = ConfigManager.getInstance().getUserTaskConfMap();
        int line = 0;
        for (UserTaskConf conf : taskMap.values()) {
            // 唯一标识玩家任务的两种方式 1.索引 ID 或 2.根据RequireType和TargetGid唯一标识一个玩家任务
            if (ptype.id() == conf.getRequireType() && v1 == conf.getTargetGid()) {
                line = conf.getTaskLine();
                break;
            }
        }

        UserTask task = UserTaskService.instance.findLine(userId, line);
        if (task == null) {
            return;
        }

        Set<ViewTask> oldTasksMap = getNotifyTask(userId);

        int target = ptype.isNeedCumulative() ? task.getTarget() + v2 : Math.max(task.getTarget(), v2);
        task.setTarget(target);

        this.update(task);

        Set<ViewTask> newTasksMap = getNotifyTask(userId);

        Set<ViewTask> diff = Sets.difference(newTasksMap, oldTasksMap);

        for (ViewTask vt : diff) {
            CommonResponse.addUpdateView(userId, vt);
        }

        updateRecommendTask(userId);
    }

    public Set<ViewTask> getNotifyTask(long userId) {
        List<UserTask> tasks = findByOwnerId(UserTask.class, userId);
        Map<Integer, UserTask> taskMaps = Maps.newHashMap();
        for (UserTask task : tasks) {
            taskMaps.put(task.getLine(), task);
        }

        SortedSet<Integer> allTaskIds = Sets.newTreeSet();
        for (Entry<Integer, Collection<Integer>> ent : UserTaskConfManager.instance.lineIdMap.asMap().entrySet()) {
            // 从第一个开始,找每条线中第一个未领取奖励的任务
            UserTask task = taskMaps.get(ent.getKey());
            if (task != null) {
                for (int taskId : ent.getValue()) {
                    if (task.getTasks().containsKey(taskId) && task.getTasks().get(taskId) == TaskStatus.rewarded.id())
                        continue;
                    allTaskIds.add(taskId);
                    break;
                }
            }
        }

        Set<Integer> clientNeedTask = Sets.newHashSet();
        for (int taskId : allTaskIds) {
            // 已经找出来的任务的前置条件是否满足
            UserTaskConf conf = ConfigManager.getInstance().getUserTaskConfMap().get(taskId);
            if (conf.getPreTaskId() == 0) {
                clientNeedTask.add(taskId);
            } else {
                UserTaskConf preTaskConf = ConfigManager.getInstance().getUserTaskConfMap().get(conf.getPreTaskId());
                if (preTaskConf != null) {
                    if (preTaskConf.getTaskLine() != conf.getTaskLine()) {
                        UserTask preTask = taskMaps.get(preTaskConf.getTaskLine());
                        if (preTask != null) {
                            if (preTask.getTarget() >= preTaskConf.getTargetCount()) {
                                clientNeedTask.add(taskId);
                            }
                        }
                    } else {
                        clientNeedTask.add(taskId);
                    }
                } else {
                    clientNeedTask.add(taskId);
                }
            }
        }

        Set<ViewTask> map = Sets.newHashSet();
        for (int taskId : clientNeedTask) {
            ViewTask vt = ViewService.instance.createViewTask(userId, taskId);
            map.add(vt);
        }

        return map;
    }

    public void updateRecommendTask(long userId) {
        int newRecommendTaskId = getRecommendTaskId(userId);
        if (newRecommendTaskId != 0) {
            UserTaskConf conf = ConfigManager.getInstance().getUserTaskConfMap().get(newRecommendTaskId);
            List<UserTask> tasks = findByOwnerId(UserTask.class, userId);
            for (UserTask userTask : tasks) {
                if (userTask.getLine() == conf.getTaskLine()) {
                    ViewTask vt = new ViewTask();
                    vt.id = conf.getTaskId();
                    vt.progress = Math.min(conf.getTargetCount(), userTask.getTarget());
                    if (userTask.getTasks().containsKey(conf.getTaskId())) {
                        if (userTask.getTasks().get(conf.getTaskId()) == TaskStatus.rewarded.id()) {
                            vt.status = TaskStatus.rewarded;
                        } else {
                            vt.status = conf.getTargetCount() > userTask.getTarget() ? TaskStatus.active : TaskStatus.unRewarded;
                        }
                    } else {
                        vt.status = conf.getTargetCount() > userTask.getTarget() ? TaskStatus.active : TaskStatus.unRewarded;
                    }
                    vt.line = conf.getTaskLine();
                    CommonResponse.addUpdateView(userId, vt);
                }
            }
        }
        CommonResponse.getMessage(userId).getUpdate().recommendTaskId = newRecommendTaskId;
    }

    public int getRecommendTaskId(long userId) {
        Map<Integer, UserTaskConf> taskMap = ConfigManager.getInstance().getUserTaskConfMap();

        List<UserTask> tasks = findByOwnerId(UserTask.class, userId);

        Map<Integer, UserTask> map = Maps.newHashMap();
        for (UserTask task : tasks) {
            map.put(task.getLine(), task);
        }

        for (Entry<Integer, Integer> ent : UserTaskConfManager.instance.orderIdMap.entrySet()) {
            int taskId = ent.getValue();

            UserTaskConf conf = taskMap.get(ent.getValue());
            UserTask task = map.get(conf.getTaskLine());

            if (task != null) {
                if (task.getTasks().containsKey(taskId) && task.getTasks().get(taskId) == TaskStatus.rewarded.id()) {
                    continue;
                } else {
                    return conf.getTaskId();
                }
            }
        }

        return 0;
    }

}
