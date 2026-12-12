package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.AlliMissionType;
import com.camelgames.doomsdayserver.bean.Matrix;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserBattleStatistic;
import com.camelgames.doomsdayserver.bean.UserBattleStatistic.UserBattleStatType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerRecord;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.bean.UserTutorStat;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf.OpenPowerImproveTask;
import com.camelgames.doomsdayserver.bean.items.EquipInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.DiamondConf;
import com.camelgames.doomsdayserver.configs.EnergyConf;
import com.camelgames.doomsdayserver.configs.EnergyConf.EnergyLevelConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossUpdateUserPower;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.common.UserPromoteTaskActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceMissionService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleManager;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class UserStatisticService {
    public static UserStatisticService instance;
    private GameStorageManager storageManager;

    public UserStatisticService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public UserPowerStatistic createPowerStat(long uid) {
        UserPowerStatistic power = new UserPowerStatistic();
        power.setUserId(uid);
        storageManager.create(power);
        return power;
    }
    
    public UserPowerRecord createPowerRecord(long uid) {
        UserPowerRecord record = new UserPowerRecord();
        record.setUserId(uid);
        storageManager.create(record);
        return record;
    }

    public UserBattleStatistic createBattleStat(long uid) {
        UserBattleStatistic battle = new UserBattleStatistic();
        battle.setUserId(uid);
        storageManager.create(battle);
        return battle;
    }
    
    public void update(UserPowerStatistic stat, boolean needUpdate) {
        storageManager.update(stat);
        if (needUpdate) {
            CommonResponse.getMessage(stat.getUserId()).getUpdate().powerStat = ViewService.instance.createUserPowerStatMsg(stat.getUserId());
            WorldUserManager.getInstance().refreshUser(stat.getUserId());
            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(stat.getUserId(), TaskTypeEnum.POWER_UP_TO_XXX.id(),  stat.getPower());
        }
    }

    public void create(UserPowerStatistic stat) {
        storageManager.create(stat);
    }

    public void update(UserBattleStatistic battle) {
        storageManager.update(battle);
        CommonResponse.getMessage(battle.getUserId()).getUpdate().battleStat = ViewService.instance.createUserBattleStatMsg(battle.getUserId());
    }

    public void create(UserBattleStatistic battle) {
        storageManager.create(battle);
    }
    
    public UserPowerRecord getPowerRecordByUid(long uid) {
        UserPowerRecord record = storageManager.getCross(UserPowerRecord.class, uid);
        if (record == null) {
            try {
                record = createPowerRecord(uid);
            } catch (Exception e) {
                LoggerService.error("concurrent create error!user=" + uid, e);
                return null;
            }
        }
        return record;
    }

    public UserPowerStatistic getPowerStatByUid(long uid) {
        UserPowerStatistic stat = storageManager.getCross(UserPowerStatistic.class, uid);
        if (stat == null)
            stat = createPowerStat(uid);
        return stat;
    }

    public UserBattleStatistic getBattleStatByUid(long uid) {
        UserBattleStatistic battle = storageManager.getCross(UserBattleStatistic.class, uid);
        if (battle == null)
            battle = createBattleStat(uid);
        return battle;
    }

    public void processLogin(UserInfo user) {
        refreshPower(user);
        addPowerLog(user);
        OperateLogService.instance.addPowerLog(user);
    }

    public void refreshPower(UserInfo user) {
        refreshTroop(user);
        refreshBuilding(user);
        refreshAcademyTech(user);
        refreshDefence(user);
        refreshEquip(user);
        refreshLord(user);
        refreshTitan(user.getId());
        refreshBadge(user);
        refreshHero(user);
        refreshZombireGenePower(user.getId());
        refreshArmament(user.getId());
        refreshDecorate(user.getId());
        refreshFighter(user);
    }

    public void refreshAfterBattle(UserInfo user) {
        final long userId = user.getId();
        ScheduleEventManager.instance.submit(new ScheduleEvent(Time.Second * 3) {
            @Override
            public void exec() {
                MapNodeManager.getInstance().lockUser(userId);
                UserInfo user = AccountService.instance.getUserInfo(userId);
                refreshTroop(user);
                refreshDefence(user);
            }

            @Override
            public String getId() {
                return "refreshAfterBattle_" + userId;
            }
        });
    }

    public int computeTroopPower(UserInfo user) {
        double newPower = 0;
        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(user.getId());
       
        for (TroopInfo troop : troops) {
        	Map<Integer,Integer> solidersWithoutTitanAndFighter = Maps.newHashMap();
            for(Entry<Integer, Integer> entry : troop.getSoldiers().entrySet()) {
            	if(!GlobalType.isTitan(entry.getKey()) && !GlobalType.isFighter(entry.getKey())) {
            		solidersWithoutTitanAndFighter.put(entry.getKey(), entry.getValue());
            	}
            }
            newPower += WarriorConfManager.getInstance().getDoubleWarriorPower(solidersWithoutTitanAndFighter);
        }
        newPower += ArmyService.instance.getUserArmyFightPower(user);
        return (int) newPower;
    }

    public void refreshTroop(UserInfo user) {
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        int oldPower = ups.getPower();
        int newPower = computeTroopPower(user);
        ups.setTroop(newPower);
        int change = ups.getPower() - oldPower;
        update(ups, change != 0);
        recordPowerChange(user, change, false);
        refreshTroopRecord(user);
    }
    
    public void refreshTroopRecord(UserInfo user) {
        UserPowerRecord upr = getPowerRecordByUid(user.getId());
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        if (upr != null && ups.getTroop() > upr.getTroop()) {
            upr.setTroop(ups.getTroop());
            storageManager.update(upr);
        }
    }

    public void refreshBuilding(UserInfo user) {
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        int oldPower = ups.getPower();
        int oldBuilding = ups.getBuilding();
        refreshBuildingRecord(user);
        OpenPowerImproveActivityService.instance.initActRank(user, OpenPowerImproveTask.building);
        int newPower = CityService.instance.getUserBuildingPower(user);
        ups.setBuilding(newPower);
        int change = ups.getPower() - oldPower;
        update(ups, change != 0);
        recordPowerChange(user, change, false);
        int buildingChange = ups.getBuilding() - oldBuilding;
        CycleGroupRankActManager.instance.recordPower(user, buildingChange);
        SuperCycleManager.instance.recordPower(user, buildingChange);
        RandomTaskService.instance.recordPowerChange(user.getId(), change);
        refreshBuildingRecord(user);
        if (change > 0) {
            UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(user, UserPromoteActiveTaskType.power, change);
            UserRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.PowerUp, change);
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.BuildingPower, newPower);
            OpenPowerImproveActivityService.instance.updateScore(user, OpenPowerImproveTask.building);
        }
        UserRealmExciteService.instance.recordBuildOrResearchPowerUp(user);
    }
    
    public void refreshBuildingRecord(UserInfo user) {
        UserPowerRecord upr = getPowerRecordByUid(user.getId());
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        if (upr != null && ups.getBuilding() > upr.getBuilding()) {
            upr.setBuilding(ups.getBuilding());
            storageManager.update(upr);
        }
    }

    public void refreshAcademyTech(UserInfo user) {
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        int oldPower = ups.getPower();
        int oldAcademyTech = ups.getAcademyTech();
        int newPower = AcademyTechService.instance.getUserAcademyTechPower(user) + VehicleTechService.instance.getUserVehicleTechPower(user)
                + RefugeeService.instance.getUserProsperPower(user);
        ups.setAcademyTech(newPower);
        int change = ups.getPower() - oldPower;
        update(ups, change != 0);
        recordPowerChange(user, change, false);
        int changeAcademyTech = ups.getAcademyTech() - oldAcademyTech;
        if (changeAcademyTech > 0) {
            CycleGroupRankActManager.instance.recordPower(user, changeAcademyTech);
            SuperCycleManager.instance.recordPower(user, changeAcademyTech);
        }
        RandomTaskService.instance.recordPowerChange(user.getId(), change);
        if(change > 0) {
            UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(user, UserPromoteActiveTaskType.power, change);
            UserRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.PowerUp, change);
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.TechnologyPower, newPower);
        }
        UserRealmExciteService.instance.recordBuildOrResearchPowerUp(user);
        refreshAcademyTechRecord(user);
    }

    public void refreshAcademyTechRecord(UserInfo user) {
        UserPowerRecord upr = getPowerRecordByUid(user.getId());
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        if (upr != null && ups.getAcademyTech() > upr.getAcademyTech()) {
            upr.setAcademyTech(ups.getAcademyTech());
            storageManager.update(upr);
        }
    }
    
    public void refreshHero(UserInfo user) {
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        refreshHeroRecord(user);
        OpenPowerImproveActivityService.instance.initActRank(user, OpenPowerImproveTask.hero);
        int oldPower = ups.getPower();
        int newHeroPower = HeroService.instance.getHeroPower(user);
        ups.setHero(newHeroPower);
        int change = ups.getPower() - oldPower;
        update(ups, change != 0);
        recordPowerChange(user, change, false);
        RandomTaskService.instance.recordPowerChange(user.getId(), change);
        RankingManager.instance.recordRanking(RankInfoType.HeroPower, user.getId());
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.HeroPower, newHeroPower);
        refreshHeroRecord(user);
        OpenPowerImproveActivityService.instance.updateScore(user, OpenPowerImproveTask.hero);
    }
    
    public void refreshHeroRecord(UserInfo user) {
        UserPowerRecord upr = getPowerRecordByUid(user.getId());
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        if (upr != null && ups.getHero() > upr.getHero()) {
            upr.setHero(ups.getHero());
            storageManager.update(upr);
        } 
    }

//    public void refreshHeroSkin(UserInfo user) {
//        refreshHeroRecord(user);
//        UserPowerStatistic ups = getPowerStatByUid(user.getId());
//        int oldPower = ups.getPower();
//        int newPower = HeroService.instance.getHeroPower(user);
//        ups.setHero(newPower);
//        int change = ups.getPower() - oldPower;
//        update(ups, change != 0);
//        recordPowerChange(user, change, false);
//        RankingManager.instance.recordRanking(RankInfoType.heroSkin, user.getId());
//        RandomTaskService.instance.recordPowerChange(user.getId(), change);
//        refreshHeroRecord(user);
//    }

    public void refreshDefence(UserInfo user) {
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        int oldPower = ups.getPower();
        int newPower = ArmyService.instance.getUserPuppetPower(user);
        ups.setDefence(newPower);
        int change = ups.getPower() - oldPower;
        update(ups, change != 0);
        recordPowerChange(user, change, false);
        RandomTaskService.instance.recordPowerChange(user.getId(), change);
        refreshDefenceRecord(user);
    }
    
    public void refreshDefenceRecord(UserInfo user) {
        UserPowerRecord upr = getPowerRecordByUid(user.getId());
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        if (upr != null && ups.getDefence() > upr.getDefence()) {
            upr.setDefence(ups.getDefence());
            storageManager.update(upr);
        } 
    }

    public void refreshEquip(UserInfo user) {
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        int oldPower = ups.getPower();
        refreshEquipRecord(user);
        OpenPowerImproveActivityService.instance.initActRank(user, OpenPowerImproveTask.equip);
        int newPower = 0;
        List<Long> wears = EquipService.instance.getWearEquipIds(user.getId());
        for (long equipId : wears) {
            EquipInfo equip = EquipService.instance.findById(user.getId(), equipId);
            if (equip != null) {
                newPower += ConfigManager.getInstance().getEquipConfMap().get(equip.getGid()).getEquipLevelConf(equip.getLevel()).getFightPower();
                if(equip.getDiamond0() > 0){
                    DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(equip.getDiamond0());
                    newPower += diamondConf.getFightPower();
                }
                if(equip.getDiamond1() > 0){
                    DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(equip.getDiamond1());
                    newPower += diamondConf.getFightPower();
                }
                if(equip.getDiamond2() > 0){
                    DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(equip.getDiamond2());
                    newPower += diamondConf.getFightPower();
                }
            }
        }
        Matrix matrix = MatrixService.instance.findById(user.getId());
        if (matrix != null) {
            for (int i = 0; i < matrix.getLevels().size(); i++) {
                int level = matrix.getLevels().get(i);
                EnergyConf conf = ConfigManager.getInstance().getEnergyConfList().get(i);
                if (level >= -1) {
                    newPower += conf.getFightPower();
                }
                if (level >= 0) {
                    EnergyLevelConf lvConf = conf.getLevelConf().get(level);
                    newPower += lvConf.getFightPower();
                }
            }
        }
        
        
        ups.setEquip(newPower);
        update(ups, ups.getPower() != oldPower);

        recordPowerChange(user, ups.getPower() - oldPower, true);
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.EquipPower, newPower);
        refreshEquipRecord(user);
        OpenPowerImproveActivityService.instance.updateScore(user, OpenPowerImproveTask.equip);
    }
    
    public void refreshEquipRecord(UserInfo user) {
        UserPowerRecord upr = getPowerRecordByUid(user.getId());
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        if (upr != null && ups.getEquip() > upr.getEquip()) {
            upr.setEquip(ups.getEquip());
            storageManager.update(upr);
        } 
    }

    public void refreshLord(UserInfo user) {
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        int oldPower = ups.getPower();
        int newPower = ConfigManager.getInstance().getUserLevelConfMap().get(user.getLevel()).getFightPower();
        ups.setPure(newPower);
        int change = ups.getPower() - oldPower;
        update(ups, change != 0);
        recordPowerChange(user, change, false);
        RandomTaskService.instance.recordPowerChange(user.getId(), change);
        refreshLordRecord(user);
    }
    
    public void refreshLordRecord(UserInfo user) {
        UserPowerRecord upr = getPowerRecordByUid(user.getId());
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        if (upr != null && ups.getPure() > upr.getPure()) {
            upr.setPure(ups.getPure());
            storageManager.update(upr);
        } 
    }

    private void recordPowerChangeLocal(UserInfo user, int growPower, boolean changeEquip) {
        WorldUserManager.getInstance().refreshUser(user.getId());
        CommonResponse.getUpdate(user.getId()).userInfo = ViewService.instance.createSimpleUserInfoView(user.getId());
        if (!changeEquip) {// 穿,卸装备不计入战力统计相关任务
            UserTaskService.instance.recordPower(user.getId());
            if (user.hasAlliance()) {
                AllianceMissionService.instance.recordMissionValue(user.getId(), user.getAllianceId(), AlliMissionType.PowerUp, growPower);
            }
        }
        RankingManager.instance.recordRanking(RankInfoType.UserPower, user.getId());

        if (user.hasAlliance()) {
            WorldAllianceManager.getInstance().deltaAlliancePower(user.getAllianceId(), growPower);
        }
        OpenPowerActService.instance.refreshPower(user.getId());
//        CommonResponse.updateUserSimpleView(user.getId());
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.Power, 0);
    }

    private void recordPowerChange(UserInfo user, int growPower, boolean changeEquip) {
        if (growPower == 0)
            return;

        if (user.isLocalUser()) {
            recordPowerChangeLocal(user, growPower, changeEquip);
        } else {
            WorldUserManager.getInstance().refreshUser(user.getId());
            if (user.hasAlliance())
                WorldAllianceManager.getInstance().deltaAlliancePower(user.getAllianceId(), growPower);
            crossRecordPowerChange(user, growPower);
        }
    }

    private void crossRecordPowerChange(UserInfo user, int growPower) {
        if (user.getFromServerId() == 0) {
            return;
        }
        RPCCrossUpdateUserPower.Request request = new RPCCrossUpdateUserPower.Request();
        request.fromServerId = ConstantConfig.server_id;
        request.userId = user.getId();
        request.toServerId = user.getFromServerId();
        request.power = growPower;
        GSService.instance.sendCrossRequest(request);
    }

    public void crossUpdateUserPower(RPCCrossUpdateUserPower.Request request) {
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        if (!user.isLocalUser()) {
            LoggerService.error("cross update cycle group data error, user is not local {}", request.toString(), new RuntimeException());
        }
        recordPowerChangeLocal(user, request.power, false);
    }

    public int getUserPower(long userId) {
        UserPowerStatistic ups = getPowerStatByUid(userId);
        return ups.getPower();
    }

    public void refreshPet(long userId) {
        //        UserInfo user = AccountService.instance.getUserInfo(userId);
        //        UserPowerStatistic ups = getPowerStatByUid(userId);
        //        int oldPower = ups.getPower();
        //        int oldPet = ups.getPet();
        //        int newPower = PetService.instance.getPetPower(user);
        //        ups.setPet(newPower);
        //        update(ups);
        //        int change = ups.getPower() - oldPower;
        //        recordPowerChange(user, change, false);
        //        int petChange = ups.getPet() - oldPet;
        //        CycleGroupRankActManager.instance.recordPower(user, petChange);
        //        RandomTaskService.instance.recordPowerChange(userId, change);
    }
    
    public void refreshTitan(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserPowerStatistic ups = getPowerStatByUid(userId);
        refreshTitanRecord(userId);
        OpenPowerImproveActivityService.instance.initActRank(user, OpenPowerImproveTask.titan);
        
        int oldPower = ups.getPower();
        int newPower = TitanService.instance.getAllTitanPower(userId);
        ups.setPet(newPower);
        int change = ups.getPower() - oldPower;
        update(ups, change != 0);
        recordPowerChange(user, change, false);
        RankingManager.instance.recordRanking(RankInfoType.titanPower, user.getId());
        RandomTaskService.instance.recordPowerChange(userId, change);
        refreshTitanRecord(userId);
        OpenPowerImproveActivityService.instance.updateScore(user, OpenPowerImproveTask.titan);
    }

    public void refreshTitanRecord(long userId) {
        UserPowerRecord upr = getPowerRecordByUid(userId);
        UserPowerStatistic ups = getPowerStatByUid(userId);
        if (upr != null && ups.getPet() > upr.getPet()) {
            upr.setPet(ups.getPet());
            storageManager.update(upr);
        } 
    }
    
    public void refreshZombireGenePower(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserPowerStatistic ups = getPowerStatByUid(userId);
        int oldPower = ups.getPower();
        int newPower = ZombiePetService.instance.getGenePower(userId);
        ups.setZombieGenePower(newPower);
        int change = ups.getPower() - oldPower;        
        update(ups, change != 0);
        recordPowerChange(user, change, false);
        RandomTaskService.instance.recordPowerChange(userId, change);
        refreshZombireGenePowerRecord(userId);
    }
    
    public void refreshZombireGenePowerRecord(long userId) {
        UserPowerRecord upr = getPowerRecordByUid(userId);
        UserPowerStatistic ups = getPowerStatByUid(userId);
        if (upr != null && ups.getZombieGenePower() > upr.getZombieGenePower()) {
            upr.setZombieGenePower(ups.getZombieGenePower());
            storageManager.update(upr);
        }
    }
    
    public void refreshDecorate(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserPowerStatistic ups = getPowerStatByUid(userId);
        int oldPower = ups.getPower();
        int newPower = DecorateService.instance.getDecoratePower(userId);
        ups.setDecorate(newPower);
        int change = ups.getPower() - oldPower;
        update(ups, change != 0);
        recordPowerChange(user, change, false);
        RandomTaskService.instance.recordPowerChange(userId, change);
        refreshDecorateRecord(userId);
    }
    
    public void refreshDecorateRecord(long userId) {
        UserPowerRecord upr = getPowerRecordByUid(userId);
        UserPowerStatistic ups = getPowerStatByUid(userId);
        if (upr != null && ups.getDecorate() > upr.getDecorate()) {
            upr.setDecorate(ups.getDecorate());
            storageManager.update(upr);
        }
    }
    
    public void refreshArmament(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserPowerStatistic ups = getPowerStatByUid(userId);
        int oldPower = ups.getPower();
        int newPower = ArmamentService.instance.getAllArmamentPower(user);
        ups.setArmament(newPower);
        int change = ups.getPower() - oldPower;
        update(ups, change != 0);
        recordPowerChange(user, change, false);
        RandomTaskService.instance.recordPowerChange(userId, change);
        refreshArmamentRecord(userId);
    }
    
    public void refreshArmamentRecord(long userId) {
        UserPowerRecord upr = getPowerRecordByUid(userId);
        UserPowerStatistic ups = getPowerStatByUid(userId);
        if (upr != null && ups.getArmament() > upr.getArmament()) {
            upr.setArmament(ups.getArmament());
            storageManager.update(upr);
        }
    }

    public void recordUserStat(long userId, UserBattleStatType st) {
        UserBattleStatistic ubs = UserStatisticService.instance.getBattleStatByUid(userId);
        ubs.addBattleStat(st, 1);
        UserStatisticService.instance.update(ubs);
    }

    public void refreshBadge(UserInfo user) {
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        int oldPower = ups.getPower();
        int newPower = UserBadgeBuffService.instance.getBadgePower(user.getId());
        ups.setBadge(newPower);
        int change = ups.getPower() - oldPower;
        update(ups, change != 0);

        recordPowerChange(user, change, false);
        RandomTaskService.instance.recordPowerChange(user.getId(), change);
        refreshBadgeRecord(user);
    }
    
    public void refreshBadgeRecord(UserInfo user) {
        UserPowerRecord upr = getPowerRecordByUid(user.getId());
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        if (upr != null && ups.getBadge() > upr.getBadge()) {
            upr.setBadge(ups.getBadge());
            storageManager.update(upr);
        }
    }

    public void refreshFighter(UserInfo user) {
        refreshFighterRecord(user.getId());
        UserPowerStatistic ups = getPowerStatByUid(user.getId());
        int oldPower = ups.getPower();
        int newPower = FighterService.instance.getAllFighterPower(user.getId());
        newPower += FighterService.instance.getAllFighterSkinPower(user.getId());
        ups.setFighter(newPower);
        int change = ups.getPower() - oldPower;
        update(ups, change != 0);
        recordPowerChange(user, change, false);
        RankingManager.instance.recordRanking(RankInfoType.fighterPower, user.getId());
        RandomTaskService.instance.recordPowerChange(user.getId(), change);
        refreshFighterRecord(user.getId());
    }

    public void refreshFighterRecord(long userId) {
        UserPowerRecord upr = getPowerRecordByUid(userId);
        UserPowerStatistic ups = getPowerStatByUid(userId);
        if (upr != null && ups.getFighter() > upr.getFighter()) {
            upr.setFighter(ups.getFighter());
            storageManager.update(upr);
        }
    }
    
    public void create(UserTutorStat t) {
        this.storageManager.create(t);
    }


    /**
     * 新手引导step点记录,计入gs库
     *
     * @param userId
     * @param group
     * @param step
     */
    public void tutorRecord(long userId, String group, String step) {
        UserTutorStat stat = new UserTutorStat();
        stat.setUserId(userId);
        stat.setGroupValueStr(group == null ? "" : group);
        stat.setStep(step);
        stat.setCreateTime(Time.nowLong());
        create(stat);
    }

    public void addPowerLog(UserInfo user) {
        try {
            UserPowerStatistic ups = getPowerStatByUid(user.getId());
            if (ups != null) {
                RewardLog log = new RewardLog(ups.getPower(), 0, 0, String.valueOf("troop:" + ups.getTroop() + ",building:" + ups.getBuilding()),
                        String.valueOf("academyTech:" + ups.getAcademyTech() + ", defence:" + ups.getDefence()),
                        String.valueOf("equip:" + ups.getEquip() + ",pure:" + ups.getPure()),
                        String.valueOf("pet:" + ups.getPet() + ",badge:" + ups.getBadge()) + ",hero:" + ups.getHero() + ",zombieGene:" + ups.getZombieGenePower());
                log.setLogName("login_power");
                RequestContext.addRewardLog(ups.getUserId(), log);
            }
        } catch (Exception e) {
            LoggerService.error("add login power log error");
        }
    }

}