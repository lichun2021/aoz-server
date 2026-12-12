package com.camelgames.doomsdayserver.service.building;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameEnums.BuildQueueType;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.ServerEnums.TutorialType;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserDailyTaskLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.BuildingConf;
import com.camelgames.doomsdayserver.configs.BuildingConf.BuildingLevelConf;
import com.camelgames.doomsdayserver.configs.BuildingConfManager;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ResourceMineManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReinforceTroop;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishBuildingEvent;
import com.camelgames.doomsdayserver.schedule.STWarSyncWorldUserEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.UraniumMonsterCreateEvent;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.BuildQueueService;
import com.camelgames.doomsdayserver.service.CastleUpgradeActivityService;
import com.camelgames.doomsdayserver.service.CheaterService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.CollectHeroActivityService;
import com.camelgames.doomsdayserver.service.DrawService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.FadeCardService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.InCityTDService;
import com.camelgames.doomsdayserver.service.InCityWarActivityService;
import com.camelgames.doomsdayserver.service.InviteService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.OfflineMsgPushManager;
import com.camelgames.doomsdayserver.service.OpenServerActivityService;
import com.camelgames.doomsdayserver.service.RandomTaskService;
import com.camelgames.doomsdayserver.service.RemKillService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SSOService;
import com.camelgames.doomsdayserver.service.SurpriseBoxService;
import com.camelgames.doomsdayserver.service.TowerDefenceService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.TutorialService;
import com.camelgames.doomsdayserver.service.UraniumMonsterService;
import com.camelgames.doomsdayserver.service.UraniumWishCardActivityService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.UserBindEmailService;
import com.camelgames.doomsdayserver.service.UserBindIDCardService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.doomsdayserver.service.UserLandService;
import com.camelgames.doomsdayserver.service.UserMarketDataService;
import com.camelgames.doomsdayserver.service.UserPveChapterService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.UserSeaShopService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.UserTaskService;
import com.camelgames.doomsdayserver.service.WallService;
import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.LuckyDrawActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceHelpService;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.UserReviewPopManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

public class BuildingOperator {
    protected Building building;
    public static int fault_torlent_time = 5;

    public static int activeMagicCrystalOreCityLevel = ConfUtil.getDataLevel(30);

    public static BuildingOperator wrapBuildingOperator(UserInfo user, long id) {
        Building build = CityService.instance.getBuildingById(user, id);
        Assertion.notNull(build, RPCErrorType.ErrorDataError, " CityService.speedUpBuilding not found UserBuilding userid=[%d] buildId=[%d]", user.getId(), id);

        BuildingLevelConf conf = BuildingConfManager.getInstance().getBuildingLvConfByGid(build.getGid(), build.getLevel());
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, " CityService.speedUpBuilding not found UserBuilding.NextUpgrade userid=[%d] buildId=[%d] gid=[%d] buildingLv=[%d]", user.getId(), id,
                build.getGid(), build.getLevel());
        return wrapBuildingOperator(build);
    }

    public static BuildingOperator wrapBuildingOperator(Building build) {
        Assertion.notNull(build, "%s build should not be null", BuildingOperator.class.getSimpleName());

        int gid = build.getGid();
        BuildingConf buildingConf = BuildingConfManager.getInstance().getBuildingConfByGid(gid);
        Assertion.notNull(buildingConf, "%s GID %d not exist", BuildingOperator.class.getSimpleName(), gid);
        if (IdEnum.tryGet(GlobalType.class, gid) == null) {
            LoggerService.logCheat("error gid {} {}", gid, build.getUserId());
            CheaterService.instance.addScriptCheater(build.getUserId());
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "warpBuildingOperator can not found gid=%d", gid);
        }
        BuildingOperator operator = null;
        GlobalType type = GlobalType.get(gid);
        switch (type) {
        case cityFoodMine:
        case cityOilMine:
        case cityIronMine:
        case cityRareEarthMine:
        case cityMagicCrystalOre:
            operator = new ResourceMineOperator();
            break;
        case cityBarracks:
        case cityMachineBarrack:
        case cityHightechBarrack:
        case zombiePetBuilding:
            operator = new BarracksOperator();
            break;
        case cityWall:
            operator = new DefenceTowerOperator();
            break;
        case cityHospital:
            operator = new HospitalOperator();
            break;
        case cityAcademy:
            operator = new AcademyOperator();
            break;
        case citySoulForge:
            operator = new EquipOperator();
            break;
        case cityRedFarm:
            operator = new RedFarmOperator();
            break;
        case cityVehicleFactory:
            operator = new VehicleOperator();
            break;
        case cityDrillField:
            operator = new DrillFieldOperator();
            break;
        default:
            operator = new BuildingOperator();
            break;
        }
        operator.building = build;
        return operator;
    }

    public Building produce(List<BuildingProduction> list, boolean directComplete, boolean useMojo,Long syncEquipId) {
        return doProduce(list, directComplete, useMojo, syncEquipId);
    }

    public boolean checkQueueUsed() {
        return true;
    }

    protected Building doProduce(List<BuildingProduction> list, boolean directComplete, boolean useMojo, Long syncEquipId) {
        throw RPCExceptions.unknow();
    }

    public void speedUp(int time) {
        Assertion.isTrue(building.isProducing() || building.isContruct() || building.isUpgrade() || building.isDemolishing(), RPCErrorType.ErrorDataError,
                "user:%d  buildId:%d  curStatus:%s cannot speed up!", building.getUserId(), building.getId(), building.getStatus().name());
        building.setFinishTime(building.getFinishTime() - time);
        building.setFinishTimeIncreaseColumn();
        CityService.instance.update(building);
        FinishBuildingEvent event = new FinishBuildingEvent(building.getUserId(), building.getId(), building.getFinishTime(), building.getStatus());
        if (building.getTimeLeft() <= 0) {
            event.exec();
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(building.getUserId());
            if(worldUser!=null && worldUser.getCityLevel() >= GlobalConf.instance.getNewguideRecruit()) {
                List<Integer> gids = Lists.newArrayList(GlobalType.cityBarracks.id(), GlobalType.cityMachineBarrack.id(), GlobalType.cityDrillField.id(), GlobalType.cityHightechBarrack.id(),
                        GlobalType.zombiePetBuilding.id());
                if (building.getStatus() == BuildingStatus.harvest && gids.contains(building.getGid())) {
                    BuildingOperator.wrapBuildingOperator(building).harvestProducing();
                }
            }
        } else {
            ScheduleEventManager.instance.submit(event);
        }
    }

    // 升级
    public void harvestUpgrade() {
        if (!building.isUpgrade()) {
            throw RPCExceptions.unknow();
        }
        int nextLevel = building.getLevel() + 1;
        int gid = building.getGid();
        if (!BuildingConfManager.getInstance().isLevelValid(gid, nextLevel)) {
            throw RPCExceptions.unknow("gid :" + gid + ", level:" + nextLevel + " is invalid");
        }

        building.setStatus(BuildingStatus.idle);
        building.setBuildQueue(BuildQueueType.None);
        building.setLevel(nextLevel);
        CityService.instance.update(building);
        if (building.getGid() == GlobalType.cityWall.getId()) {
            WallService.instance.upgradeWall(building.getUserId(), building.getLevel());
        }

        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());
        if (building.getGid() == GlobalType.cityMajorCity.getId()) {
            if (MapNodeManager.getInstance().isCityNode(building.getUserId(), user.getCityNodeId())) {
                CityNode cityNode = (CityNode) MapNodeManager.getInstance().getMapNodeWrite(user.getCityNodeId());
                cityNode.setLevel(building.getLevel());
                cityNode.update();
            }
            CityService.instance.subCityLevel(nextLevel - 1);
            CityService.instance.addCityLevel(nextLevel);
            
            WorldStageService.instance.recordCityLevelChange(nextLevel, nextLevel + 1);
            WorldStageService.instance.checkWorldMissionCanReward(user.getId());
            
            if (CrossKingdomWarService.instance.isCanUserJoinWarInPrepareStage(building.getUserId())) {
                CommonResponse.getUpdate(building.getUserId());
            }

            if (building.getLevel() >= GlobalConf.instance.getNoviceProtectCityLevel()) {
                AccountService.instance.removeNoviceProtect(building.getUserId(), true);
            }
            if (building.getLevel() >= GlobalConf.instance.getResProtectCityLv()) {
                CityBuffService.instance.removeResourceProtect(user);
            }
            if (building.getLevel() == GlobalConf.instance.getWelcomeMailCityLevel()) {
                Mails.sendWelcomeMail1(building.getUserId());
                Mails.sendWelcomeMail2(building.getUserId());
            }
            if (building.getLevel() >= ResourceMineManager.instance.getIronMineUnlockLvl()) {
                CommonResponse.getUpdate(building.getUserId()).iron = user.getTotalRes(GlobalType.iron);
            }
            if (building.getLevel() >= ResourceMineManager.instance.getRareEarthMineUnlockLvl()) {
                CommonResponse.getUpdate(building.getUserId()).rareEarth = user.getTotalRes(GlobalType.rareEarth);
            }
            InviteService.instance.levelUpSuccess(user.getId(), nextLevel);
            
            if(building.getLevel() + 1 == GlobalConf.instance.getUraniumMonsterCityLevel()) {
            	if(UraniumMonsterService.instance.monsterNodeIds.size() == 0) {
            		UraniumMonsterCreateEvent event = new UraniumMonsterCreateEvent();
                    if (!ScheduleEventManager.instance.hasFuture(event.getId())) {
                        ScheduleEventManager.instance.submit(event);
                    }
            	}
            }

            UserReviewPopManager.instance.recordCityLevelUp(user.getId(), nextLevel);
            DrawService.instance.updateLastRefreshTime(user.getId(), building.getLevel());
            if (building.getLevel() == GlobalConf.instance.getRandomTaskOpenLevel()) {
                RandomTaskService.instance.checkAndResetUserRandomTask(user, building.getLevel(), Time.nowInt());
            }
            OpenServerActivityService.instance.recordCityLevel(building.getUserId());
            CommonResponse.getUpdate(building.getUserId()).drawStatus = DrawService.instance.getDrawStatus(building.getUserId());
            RemKillService.instance.trySendRemKillRemindMail(user);

//            TutorialService.instance.tryShowUserTerm(user.getId(), 0l);

            if (building.getLevel() == activeMagicCrystalOreCityLevel) {
                Building cityMagicCrystalOre = CityService.instance.getBuilding(user, GlobalType.cityMagicCrystalOre.id());
                if (cityMagicCrystalOre != null && cityMagicCrystalOre.isIdle()) {
                    cityMagicCrystalOre.setFinishTime(Time.nowInt());
                    CityService.instance.update(cityMagicCrystalOre);
                }
            }
            UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
            if(building.getLevel() >= 14 && userInfoExt != null && userInfoExt.getSendEquipDiamondOpen() == 0){
                Mails.sendEquipDiamondOpen(user.getId(), RewardUtil.from(GlobalConf.instance.getPeripheralOpenMailReward()));
                userInfoExt.setSendEquipDiamondOpen(1);
                AccountExtService.instance.update(userInfoExt);
            }
            
            CastleUpgradeActivityService.instance.refreshCastle(user);
            CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
            UserAchieveService.instance.recordAch(user.getId(), AchieveCate.UpgradeCity, null, null, null);
//            Mails.sendVisitFbMail(user.getId(), building.getLevel());
            UserPveChapterService.instance.tryUpdatePveChaptersData(user.getId());
            
            CityService.instance.createUserMainCityLevelTime(user.getId(), nextLevel, Time.nowInt());
            SSOService.instance.updateUserAccount(user.getId());
            LuckyDrawActivityManager.instance.checkNewCityLevel(user, building.getLevel());
            TowerDefenceService.instance.checkRemindStatus(user.getId());
            SpaceWarService.instance.updateSpaceAlliUserData(user);
            if (user.isCrossWarJumpedOutUser()) {
                ScheduleEventManager.instance.submit(new STWarSyncWorldUserEvent(user.getId()));
            }
            OfflineMsgPushManager.updateUserRecord(user.getId());
            InCityTDService.instance.majorCityUpgrade(user.getId(),nextLevel);
            UserLandService.instance.processCityUpgrade(user.getId(), nextLevel);
            if (building.getLevel() == GlobalConf.instance.getEmailUpgradeToLvl()) {
                UserBindEmailService.instance.sendRemindMail(building.getUserId());
            }
            InCityWarActivityService.instance.processCityUpgrade(user.getId(), nextLevel);
            FighterService.instance.processCityUpgrade(user, nextLevel);
            CollectHeroActivityService.instance.openActivity(user, building.getLevel(), Time.nowLong());
        }
        UserStatisticService.instance.refreshBuilding(user);
        UserTaskService.instance.recordBuildingMaxLvl(building);
        UserTaskService.instance.recordResourceProductionByUpgradeBuild(building.getUserId(), GlobalType.get(building.getGid()));
        CityService.instance.refreshUserEffects(user);
        RankingManager.instance.recordRanking(RankInfoType.UserMajorCityLevel, user.getId());
        AllianceHelpService.instance.tryRemoveAllianceHelpRequest(building);
        UserDailyTaskService.instance.record(user, DailyTaskType.UpgradeBuild, UserDailyTaskLog.DefaultTimes);
        UserStageTaskService.instance.recordStageTask(building.getUserId(), StageTaskType.UpgradeBuilding, building.getGid());
        TutorialService.instance.recordTutorTask(building.getUserId(), TutorialType.UPGRADE_BUILDING, building.getGid(), building.getLevel() + 1);
//        UserStageTaskService.instance.recordStageTask(building.getUserId(), StageTaskType.HasSpecifyLevelCountBuild, building.getGid());
        CityService.instance.checkAndInitInactiveBuilding(user);

        addBuildUpgradeLog(building);
        UserMarketDataService.getInstance().setCityLevel(user.getId(), nextLevel);

        if (building.getGid() == GlobalType.cityStore.id()) {
            CommonResponse.getUpdate(user.getId()).freeShopinTimes = UserSeaShopService.instance.getShopinFreeTimes(user.getId());
        }
        CommonResponse.getUpdate(building.getUserId()).bindIdCardShowPanel = UserBindIDCardService.instance.showUserBindIDCardPanel(building.getUserId());
    }

    public void harvestContruct() {
        if (!building.isContruct()) {
            throw RPCExceptions.unknow();
        }

        building.setStatus(BuildingStatus.idle);
        building.setBuildQueue(BuildQueueType.None);
        CityService.instance.update(building);
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());
        UserStatisticService.instance.refreshBuilding(user);

        UserTaskService.instance.recordBuildingCount(building);
        UserTaskService.instance.recordBuildingMaxLvl(building);
        UserTaskService.instance.recordResourceProductionByUpgradeBuild(building.getUserId(), GlobalType.get(building.getGid()));
        TutorialService.instance.recordTutorTask(building.getUserId(), TutorialType.UPGRADE_BUILDING, building.getGid(), building.getLevel() + 1);
        UserStageTaskService.instance.recordStageTask(building.getUserId(), StageTaskType.HaveBuilding, 0);
        CityService.instance.refreshUserEffects(user);

        RankingManager.instance.recordRanking(RankInfoType.UserMajorCityLevel, user.getId());

        if (building.getGid() == GlobalType.cityMajorCity.id()) {
            WorldUserManager.getInstance().refreshUser(building.getUserId());
        }
        AllianceHelpService.instance.tryRemoveAllianceHelpRequest(building);

        UserDailyTaskService.instance.record(user, DailyTaskType.UpgradeBuild, UserDailyTaskLog.DefaultTimes);
        UserStageTaskService.instance.recordStageTask(building.getUserId(), StageTaskType.UpgradeBuilding, building.getGid());
//        UserStageTaskService.instance.recordStageTask(building.getUserId(), StageTaskType.HasSpecifyLevelCountBuild, building.getGid());
        addBuildUpgradeLog(building);
    }

    public void harvestProducing() {
        if (building.getGid() != GlobalType.cityRedFarm.id() && !building.canHarvest()) {
            LoggerService.logCheat("harvest error user={}, gid={}, id={}, status={}", building.getUserId(), building.getGid(), building.getId(),
                    building.getStatus());
            LoggerService.error("harvest error user={}, gid={}, id={}, status={}", building.getUserId(), building.getGid(), building.getId(),
                    building.getStatus());
            CheaterService.instance.addScriptCheater(building.getUserId());
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        doHarvestProduce();
    }

    protected void doProduceCommon(UserInfo user, int useTime, List<Reward> cost, boolean directComplete, boolean useMojo) {
        building.setFinishTime(Time.nowInt() + useTime);
        building.setStatus(GameEnums.BuildingStatus.producing);
        CityService.instance.update(building);
        if (directComplete) {
            building.setStatus(GameEnums.BuildingStatus.harvest);
            CityService.instance.update(building);
            cost.add(new Reward(GlobalType.mojo.getId(), RewardService.getInstance().getMojoByTime(user, useTime)));
            LoggerService.debug("directComplete produce  time {} cost {}", useTime, RewardUtil.to(cost));
            RewardService.getInstance().payBuyNotEnoughResource(user, cost);
            harvestProducing();
            UserRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.SpeedUp, useTime / 60);

            if (GlobalType.isRecruitBuilding(building.getGid())) {
                AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.recruitmentSpeedUp.id(), useTime / 60);
                EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.recruitmentSpeedUp, useTime / 60);
            } else if (GlobalType.isResearchBuilding(building.getGid())) {
                AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.researchSpeedUp.id(), useTime / 60);
                EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.researchSpeedUp, useTime / 60);
            } else if (GlobalType.isHospitalBuilding(building.getGid())) {
                AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.healingSpeedUp.id(), useTime / 60);
                EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.healingSpeedUp, useTime / 60);
            }
            //黑五加速
            ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), useTime / 60);
            BigHitActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), useTime / 60);
            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), useTime / 60);
            BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            ActivityService.instance.recordAnniCakeTask(user.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            UraniumWishCardActivityService.instance.recordTask(user.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            SurpriseBoxService.getInstance().recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
        } else {
            if (useMojo) {
                RewardService.getInstance().payBuyNotEnoughResource(user, cost);
            } else {
                RewardService.getInstance().pay(user, cost);
            }
            FinishBuildingEvent event = new FinishBuildingEvent(user.getId(), building.getId(), building.getFinishTime(), building.getStatus());
            ScheduleEventManager.instance.submit(event);
        }
    }

    public void cancel() {
        BuildingStatus status = building.getStatus();
        switch (status) {
        case upgrading:
            //cancelUpgrade();
            return;
        //break;
        case construct:
            //cancelContruct();
            return;
        //break;
        case producing:
            cancelProduce();
            break;
        case demolishing:
            cancelDemolishing();
            break;
        default:
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        CityService.instance.addBuildTimeLeftLog(building, "cancel_" + status.name());
    }

    public void demolish() {
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());

        BuildQueueService.instance.checkBuildingBuildQueueNum(user);

        if (building.getGid() == GlobalType.cityEmbassy.getId()) {
            List<ViewReinforceTroop> reinforce = CityService.instance.getReinforceTroops(user);
            List<TroopInfo> troops = TroopService.instance.getReinforceTroops(building.getUserId());
            if (reinforce.size() > 0 || troops.size() > 0) {
                throw RPCExceptions.unknow();
            }
        }
        Assertion.isTrue(building.isIdle(), RPCErrorType.ErrorDataError, "cannot demolish building which status is not idle");

        BuildingConf buildConf = BuildingConfManager.getInstance().getBuildingConfByGid(building.getGid());
        Assertion.isTrue(buildConf.isCanDestory(), RPCErrorType.ErrorDataError, "build %s not allowed to demolish", GlobalType.get(building.getGid()).name());

        BuildingLevelConf lvlConf = BuildingConfManager.getInstance().getBuildingLvConfByGid(building.getGid(), building.getLevel());
        int destroyTime = lvlConf.getDestroyTime();

        int finishTime = Time.nowInt() + destroyTime;
        building.setStatus(BuildingStatus.demolishing);
        building.setFinishTime(finishTime);
        building.setCanRequestHelp(true);
        BuildQueueService.instance.setBuildingQueue(user, building);

        CityService.instance.update(building);

        FinishBuildingEvent event = new FinishBuildingEvent(user.getId(), building.getId(), building.getFinishTime(), building.getStatus());
        ScheduleEventManager.instance.submit(event);
    }

    public void cancelUpgrade() {
        BuildingLevelConf conf = BuildingConfManager.getInstance().getBuildingLvConfByGid(building.getGid(), building.getLevel() + 1);
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());
        Assertion.isTrue(false, RPCErrorType.ErrorDataError, "user %d error", user.getId());
        List<Reward> cost = conf.getBuildCost();
        RewardService.getInstance().giveRewardByOff(user, cost, ConstantConfig.return_reward_off);
        building.setStatus(BuildingStatus.idle);
        building.setBuildQueue(BuildQueueType.None);
        building.setFinishTime(Time.nowInt());
        CityService.instance.update(building);
        AllianceHelpService.instance.tryRemoveAllianceHelpRequest(building);
    }

    public Building upgrade(boolean directComplete, boolean useMojo) {
        Assertion.isTrue(building.isIdle(), RPCErrorType.ErrorDataError, "building not Idle id=[" + building.getId() + "] gid=[" + building.getGid() + "] return");
        UserInfo uInfo = AccountService.instance.getUserInfo(building.getUserId());
        int nextLevel = building.getLevel() + 1;
        int gid = building.getGid();
        if (!BuildingConfManager.getInstance().isLevelValid(gid, nextLevel)) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "gid :" + gid + ", level:" + nextLevel + " is invalid");
        }
        CityService.instance.checkBuildingPreCondition(uInfo, gid, nextLevel);

        BuildingLevelConf conf = BuildingConfManager.getInstance().getBuildingLvConfByGid(gid, nextLevel);
        int useTime = conf.getUseTime();
        float timeOff = CityService.instance.getUserEffectValue(uInfo, TechEffectType.constructionSpeed) / ConstantConfig.base_percent_value;
        useTime = (int) (useTime / (1 + timeOff));

        float engineerTimeOff = CityService.instance.getUserEffectValue(uInfo, TechEffectType.engineerConstructionSpeed) / ConstantConfig.base_percent_value;
        useTime = (int) (useTime / (1 + engineerTimeOff));

        building.setStatus(GameEnums.BuildingStatus.upgrading);
        building.setCanRequestHelp(true);
        if (useTime == 0) {
            directComplete = true;
        }
        if (directComplete) {// 立即完成不占队列
            building.setFinishTime(Time.nowInt());
            building.setBuildQueue(BuildQueueType.None);
            UserRealmTaskService.instance.recordLog(uInfo.getId(), RealmTaskType.SpeedUp, useTime / 60);
            AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.buildingSpeedUp.id(), useTime / 60);
            EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.buildingSpeedUp, useTime / 60);
            //黑五加速
            ConnectLineActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.SPEED_UP.id(), useTime / 60);
            BigHitActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.SPEED_UP.id(), useTime / 60);
            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.SPEED_UP.id(), useTime / 60);
            BuildActivityService.instance.recordTask(uInfo.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            ActivityService.instance.recordAnniCakeTask(uInfo.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            UraniumWishCardActivityService.instance.recordTask(uInfo.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            SurpriseBoxService.getInstance().recordTaskProgress(uInfo.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            ExpeditionWarPrepareService.instance.recordPrepareTask(uInfo.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
        } else {
            building.setFinishTime(Time.nowInt() + useTime);
            BuildQueueService.instance.checkBuildingBuildQueueNum(uInfo);
            BuildQueueService.instance.setBuildingQueue(uInfo, building);
        }

        CityService.instance.update(building);

        UserStageTaskService.instance.recordStageTask(uInfo.getId(), StageTaskType.BuildingTargetLevelUp, gid, nextLevel);
        
        List<Reward> cost = new ArrayList<Reward>(conf.getBuildCost());
        cost = FadeCardService.instance.reduceCost(uInfo, cost);
        if (building.getHistoryFlag() == 1) {
            building.addHistoryRewards(cost);
        }
        if (directComplete) {
            useTime = Math.max(0, useTime - RewardService.getInstance().getUserFreeAccelerationTime(uInfo));
            cost.add(new Reward(GlobalType.mojo, RewardService.getInstance().getMojoByTime(uInfo, useTime)));
            LoggerService.debug("directComplete upgrade  time {} cost {}", useTime, RewardUtil.to(cost));

            if(building.getGid() == GlobalType.cityMajorCity.id()) {

            }

            RewardService.getInstance().payBuyNotEnoughResource(uInfo, cost);
            harvestUpgrade();
        } else {
            if (useMojo) {
                RewardService.getInstance().payBuyNotEnoughResource(uInfo, cost);
            } else {
                RewardService.getInstance().pay(uInfo, cost);
            }
            FinishBuildingEvent event = new FinishBuildingEvent(building.getUserId(), building.getId(), building.getFinishTime(), building.getStatus());
            ScheduleEventManager.instance.submit(event);
        }
        UserStatisticService.instance.refreshBuilding(uInfo);
        return building;
    }

    public void cancelContruct() {
        BuildingLevelConf conf = BuildingConfManager.getInstance().getBuildingLvConfByGid(building.getGid(), building.getLevel());
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());
        List<Reward> cost = conf.getBuildCost();
        RewardService.getInstance().giveRewardByOff(user, cost, ConstantConfig.return_reward_off);
        CityService.instance.delete(building);
    }

    public void cancelProduce() {
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());
        List<Reward> cost = null;
        if (building.getGid() == GlobalType.cityHospital.id()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        } else {
            cost = WarriorConfManager.getInstance().calcWarriorCost(building.getProduction(), 0);
        }

        RewardService.getInstance().giveRewardByOff(user, cost, ConstantConfig.return_reward_off);
        building.clearProduction();
        building.setStatus(GameEnums.BuildingStatus.idle);
        CityService.instance.update(building);
    }

    private void cancelDemolishing() {
        building.setBuildQueue(BuildQueueType.None);
        building.setStatus(BuildingStatus.idle);
        building.setFinishTime(Time.nowInt());
        CityService.instance.update(building);
        AllianceHelpService.instance.tryRemoveAllianceHelpRequest(building);
    }

    protected void doHarvestProduce() {
        throw RPCExceptions.unknow();
    }

    /**
     * 扣除加速MOJO
     */
    public final void paySpeedUp(int time) {
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());
        Reward mojo = new Reward(GlobalType.mojo, RewardService.getInstance().getMojoByTime(user, time));
        RewardService.getInstance().pay(user, mojo);
    }

    public Building getBuilding() {
        return building;
    }

    public void continueProducing() {
        if (this.building.getGid() != GlobalType.cityRedFarm.id()) {
            throw RPCExceptions.unknow();
        }
    }

    private void addBuildUpgradeLog(Building building) {
        try {
            RewardLog log = new RewardLog(building.getGid(), building.getLevel(), 0, String.valueOf(building.getId()));
            log.setLogName("building_upgrade");
            RequestContext.addRewardLog(building.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add building upgrade log error");
        }
    }

    public void active(boolean useMojo) {
        int cityLevel = CityService.instance.getCityLevel(building.getUserId());
        Assertion.isTrue(cityLevel >= activeMagicCrystalOreCityLevel, RPCErrorType.ErrorDataError, "user %d building %d city level limit error", building.getUserId(), building.getGid());
        Assertion.isTrue(this.building.getStatus() == BuildingStatus.inactive, RPCErrorType.ErrorDataError, "user %d building %d gid %d is must be inactive! current status is %s", building
                .getUserId(), building.getId(), building.getGid(), building.getStatus().name());
        this.building.setStatus(BuildingStatus.idle);
        this.building.setFinishTime(Time.nowInt());
        CityService.instance.update(building);
        
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());
        BuildingLevelConf conf = BuildingConfManager.getInstance().getBuildingLvConfByGid(this.building.getGid(), this.building.getLevel());
        if (useMojo) {
            RewardService.getInstance().payBuyNotEnoughResource(user, conf.getBuildCost());
        } else {
            RewardService.getInstance().pay(user, conf.getBuildCost());
        }
        if (this.building.getGid() == GlobalType.cityMagicCrystalOre.id()) {
            CrossMineLocalService.instance.activeBuilding(building.getUserId());
        }
    }

}