package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.TutorialType;
import com.camelgames.doomsdayserver.bean.Army;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserLandBlock;
import com.camelgames.doomsdayserver.bean.VehicleTech;
import com.camelgames.doomsdayserver.bean.ZombiePetHospital;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.LandBlockConf;
import com.camelgames.doomsdayserver.configs.LandBlockConfManager;
import com.camelgames.doomsdayserver.configs.VehicleTechConf.VehicleTechLevelConf;
import com.camelgames.doomsdayserver.configs.VehicleTechConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCActiveVehicleTech;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuildingHarvest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuildingOperation;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuildingProduce;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCChangeBuildingProduce;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCChangeSkin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDisableSkinRemind;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFireSoldier;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetChatSkin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetProduction;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCMoveInnerBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOpenLand;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOpenLandFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOpenLandPrepare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRecallUndead;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRemoveChatSkinTip;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateCityEffect;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossUpdateCycleGroupData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossUpdateUserPower;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.GuardianService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OpenServerActivityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TutorialService;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.service.UserLandService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.UserSwitchService;
import com.camelgames.doomsdayserver.service.UserUndeadSoldierService;
import com.camelgames.doomsdayserver.service.VehicleTechService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WallService;
import com.camelgames.doomsdayserver.service.ZombiePetService;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.building.BuildingOperator;
import com.camelgames.doomsdayserver.service.building.RedFarmOperator;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldStageManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.google.common.collect.Maps;

@RPCAnnotation
public class CityHandler {

    @RPCMethodAnnotation
    public void buildingOperation(RequestContext context, RPCBuildingOperation.Request request) {
        UserInfo user = context.getUser();
        UserSwitchService.instance.refreshAcceptHelp(user.getId());
        long id = request.id;
        int gid = request.gid;
        int position = request.position;
        boolean directComplete = request.directComplete;
        boolean useMojo = request.useMojo;
        
        ItemService.instance.useItems(user, request.resItems);
        
        switch (request.type) {
        case create:
	    	if (user.isCrossWarJumpedOutUser()) {
	            CityService.instance.refreshUserEffectsOnly(user);
	        }
            CityService.instance.createBuilding(user, gid, position, directComplete, useMojo);
            break;
        case upgrade:
            CityService.instance.upgradeBuilding(user, id, gid, directComplete, useMojo, true, request.upgradeCode);
            break;
        case outfire:
            WallService.instance.outfire(user, true);
            break;
        case speed_up:
            CityService.instance.speedUpBuilding(user, id);
            break;
        case speed_up_item:
            CityService.instance.speedUpBuildingItem(user, id, request.speedUpItems);
            break;
        case cancel:
            CityService.instance.cancelBuilding(user, id, gid);
            break;
        case demolish:
            CityService.instance.demolishBuilding(user, id, gid);
            break;
        case active:
            CityService.instance.activeBuilding(user, id, gid, useMojo);
            break;
        default:
            break;
        }
    }

    @RPCMethodAnnotation
    public void buildingHarvest(RequestContext context, RPCBuildingHarvest.Request request) {
        CityService.instance.produceHarvestList(context.getUser(), request.id);
    }

    @RPCMethodAnnotation
    public void produce(RequestContext context, RPCBuildingProduce.Request request) {
        UserInfo user = context.getUser();
        Building building = CityService.instance.getBuildingById(user, request.id);
        Assertion.notNull(building, RPCErrorType.ErrorDataError, "Building is null");
        Assertion.isTrue(building.isIdle(), RPCErrorType.ErrorDataError, "Building is not a barrack or Building not Idle id=[" + request.id + "] gid=[" + building.getGid() + "] return");
        List<Integer> prods = request.productionsList;
        if (prods.size() <= 0) {
            LoggerService.debug("productionsList is null return");
            throw RPCExceptions.unknow();
        }

        int zombieProducePop = 0;
        Map<Integer, Integer> soldiers = Maps.newHashMap();
        List<BuildingProduction> produceList = new ArrayList<BuildingProduction>();
        for (int x = 0; x < prods.size(); x = x + 2) {
            produceList.add(new BuildingProduction(prods.get(x), prods.get(x + 1)));
            if(GlobalType.isZombieSolider(prods.get(x))){
                zombieProducePop += WarriorConfManager.getInstance().getWarriorPopulation(prods.get(x)) * prods.get(x + 1);
            }
            if (GlobalType.isBarracks(building.getGid())) {
                Integer gid = prods.get(x);
                soldiers.put(gid, soldiers.getOrDefault(gid, 0) + prods.get(x + 1));
            }
        }
        if (GlobalType.isBarracks(building.getGid())) {
            ArmyService.instance.checkRecruitSoldier(user, soldiers);
        }
        if (building.getGid() == GlobalType.zombiePetBuilding.id()) { // 判断单次招募僵尸兵的数量上限
            int leftCount = GuardianService.instance.getAngleLeftNum(user);
            Assertion.isTrue(zombieProducePop > 0 && zombieProducePop <= leftCount, RPCErrorType.ErrorOverAngleLimitRange, "user %d max lefeCanBuild angle %d, produce angle %d", user.getId(), leftCount,
                    zombieProducePop);
        }
        
        ItemService.instance.useItems(user, request.resItems);
        BuildingOperator op = BuildingOperator.wrapBuildingOperator(building);
        op.produce(produceList, request.directComplete, request.useMojo,request.syncEquipId);
        CityService.instance.addBuildTimeLeftLog(op.getBuilding(), "produce");
    }
    
    @RPCMethodAnnotation
    public void activeVehicleTech(RequestContext context, RPCActiveVehicleTech.Request request){
        UserInfo user = context.getUser();
        Assertion.isTrue(request.gid == 83951618 || request.gid == 83951619 || request.gid == 83951620,RPCErrorType.ErrorDataError,"VehicleTech gid error!");
        VehicleTech tech = VehicleTechService.instance.getVehicleTech(user.getId());
        VehicleTechLevelConf lvConf = VehicleTechConfManager.getInstance().getTechLevelConf(request.gid, 0);
        Assertion.isTrue(tech.getLevel(request.gid) == -1, RPCErrorType.ErrorDataError, "user %d gid %d current level %d, upgrade level %d", user.getId(), request.gid, tech.getLevel(request.gid), tech.getLevel(request.gid));

        for (Reward reward : lvConf.getPreBuildings()) {
            List<Building> buildings = CityService.instance.getBuildings(user, reward.getId());
            boolean ok = false;
            for (Building building : buildings) {
                if (building.getLevel() >= reward.getLevel()) {
                    ok = true;
                    break;
                }
            }
            Assertion.isTrue(ok, RPCErrorType.ErrorDataError, "user %d tech[%d , %d] pre building [%d] not enough %d", user.getId(), request.gid, tech.getLevel(request.gid), reward.getId(), reward.getLevel());
        }
        
        ItemService.instance.useItems(user, request.resItems);
        
        List<Reward> cost = new ArrayList<Reward>(lvConf.getResearchCost());
        if(request.useMojo){
            RewardService.getInstance().payBuyNotEnoughResource(user, cost); 
        }else {
            RewardService.getInstance().pay(user, cost);
        }
       
        Building vehicleBuilding = CityService.instance.getBuilding(user, GlobalType.cityVehicleFactory.getId());
        addActiveVehicleTechLog(user.getId(), request.gid, 0, vehicleBuilding, "harv");
        VehicleTechService.instance.finishResearch(user, request.gid, 0);
        
//        UserTaskService.instance.recordVehicleTech(user, request.gid, 1);
        if(request.gid == 83951618){//第二车队
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.ActiveVehicleSecond, request.gid);
        }else if(request.gid == 83951619){//第三车队
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.ActiveVehicleThird, request.gid);
        }
        
        OpenServerActivityService.instance.recordGatherResourceStarTroopQueue(user.getId());
    }

    private void addActiveVehicleTechLog(long userId, int gid, int level, Building building, String desc) {
        try {
            RewardLog log = new RewardLog(gid, level, 0, String.valueOf(building.getId()), String.valueOf(building.getLevel()), desc);
            log.setLogName("vehicle_tech");
            RequestContext.addRewardLog(building.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add active vehicle_tech log error user=" + userId + ", gid=" + gid);
        }
    }
    
    @RPCMethodAnnotation
    public void changeBuildingProduce(RequestContext context, RPCChangeBuildingProduce.Request request) {
        UserInfo user = context.getUser();

        Building building = CityService.instance.getBuildingById(user, request.id);
        Assertion.notNull(building, RPCErrorType.ErrorDataError, "user %d building %d not exists", user.getId(), request.id);

        List<Integer> prods = request.productionsList;
        Assertion.notNull(prods, RPCErrorType.ErrorDataError, "user %d produceList is null", user.getId());

        if (building.getGid() == GlobalType.cityRedFarm.id()) {
            List<BuildingProduction> produceList = new ArrayList<BuildingProduction>();
            for (int x = 0; x < prods.size(); x = x + 2) {
                produceList.add(new BuildingProduction(prods.get(x), prods.get(x + 1)));
            }
            RedFarmOperator op = (RedFarmOperator) BuildingOperator.wrapBuildingOperator(building);
            op.changeProduce(produceList);
        }
    }

    @RPCMethodAnnotation
    public RPCGetProduction.Response getProdution(RequestContext context, RPCGetProduction.Request request) {
        UserInfo user = context.getUser();
        RPCGetProduction.Response msg = new RPCGetProduction.Response();
        msg.prodList = CityService.instance.getUserResProduceInfo(user);
        return msg;
    }

    @RPCMethodAnnotation
    public void fireSoldier(RequestContext context, RPCFireSoldier.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(request.soldierList);
        for (Entry<Integer, Integer> ent : soldiers.entrySet()) {
            Assertion.isTrue(ent.getValue() > 0, RPCErrorType.ErrorDataError, "user %d fire soldier error", user.getId());
        }

        switch (request.type) {
        case army:
            ArmyService.instance.fireSoldiers(user, soldiers);
            break;
        case wounded:
        	Map<Integer,Integer> normalHospitalMap = CityService.instance.getNormalHospitalMap(user);
        	for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
        		Assertion.isTrue(normalHospitalMap.containsKey(entry.getKey()) && normalHospitalMap.get(entry.getKey()) >= entry.getValue(), RPCErrorType.ErrorDataError, "user %d fire soldier gid %d error need %s", user.getId(),entry.getKey(),GameUtility.convertMapToStringList(normalHospitalMap));
			}
            ArmyService.instance.removeWoundedSoldiers(user, soldiers);
            break;
        case zombieHospitalWounded:
            ZombiePetHospital hospital = ZombiePetService.instance.getZombiePetHospital(user.getId());
            hospital.removeWoundeds(soldiers);
            ZombiePetService.instance.updateZombiePetHospital(hospital);
            CommonResponse.getUpdate(user.getId()).zombieHospital = ViewService.instance.createZombieHospitalView(user.getId());
//        	ArmyService.instance.removeZombieHospitalWoundedSoldiers(user, soldiers);
            break;
        case STWarHospital:
            SpaceWarService.instance.dismissSpaceWarHospitalSoldier(user.getId(), soldiers);
            break;
        default:
            break;
        }

        UserStatisticService.instance.refreshPower(user);
    }

    @RPCMethodAnnotation
    public void openLand(RequestContext context, RPCOpenLand.Request request) {
        //        UserInfo user = context.getUser();
        //
        //        UserLand userLand = UserLandService.instance.findLand(user.getId());
        //
        //        Assertion.isFalse(userLand.lands().contains(request.id), RPCErrorType.ErrorDataError, "user %d alreay open land %d", user.getId(), request.id);
        //
        //        LandConf conf = ConfigManager.getInstance().getLandConfMap().get(request.id);
        //        // 检查前置建筑物等级
        //        int cityLvl = CityService.instance.getMaxLevelBuilding(user, GlobalType.cityMajorCity.id()).getLevel();
        //        Assertion.isTrue(conf.getRequireLvl() <= cityLvl, RPCErrorType.ErrorDataError, "user %d , major city level %d < %d", user.getId(), cityLvl, conf.getRequireLvl());
        //
        //        List<Reward> cost = Lists.newArrayList();
        //        for (int i = 0; i < conf.getBuildCost().size(); i += 2) {
        //            cost.add(new Reward(conf.getBuildCost().get(i), 0, conf.getBuildCost().get(i + 1)));
        //        }
        //        if (request.useMojo != null && request.useMojo) { // 扣钻石
        //            RewardService.getInstance().payBuyNotEnoughResource(user, cost);
        //        } else { // 扣资源
        //            RewardService.getInstance().pay(user, cost);
        //        }
        //
        //        userLand.addLand(conf.getId());
        //
        //        UserLandService.instance.update(userLand);
        //        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.HasLand, 0);
    }

    @RPCMethodAnnotation
    public RPCOpenLandPrepare.Response openLandPrepare(RequestContext context, RPCOpenLandPrepare.Request request) {
        UserInfo user = context.getUser();
        UserLandBlock userLandBlock = UserLandService.instance.findLandblock(user.getId());
        Assertion.isFalse(userLandBlock.containOpenBlock(request.id), RPCErrorType.ErrorDataError, "user %d already open land %d", user.getId(), request.id);
        int cityLevel = CityService.instance.getCityLevel(user.getId());        
        Assertion.isTrue(LandBlockConfManager.instance.canOpenBlock(request.id, cityLevel), RPCErrorType.ErrorDataError,
                "user %d city level %d can not open land %d", user.getId(), cityLevel, request.id);
        RPCOpenLandPrepare.Response response = new RPCOpenLandPrepare.Response();
        response.battle = UserLandService.instance.createLandBlockBattle(user, request.id);
        return response;
    }

    @RPCMethodAnnotation
    public RPCOpenLandFight.Response openLandFight(RequestContext context, RPCOpenLandFight.Request request) {
        RPCOpenLandFight.Response response = new RPCOpenLandFight.Response();
        if (request.win || request.frameCount == null || request.frameCount.intValue() == 0) {
            UserInfo user = context.getUser();
            UserLandBlock userLandBlock = UserLandService.instance.findLandblock(user.getId());
            Assertion.isFalse(userLandBlock.containOpenBlock(request.id), RPCErrorType.ErrorDataError, "user %d already open land %d", user.getId(),
                    request.id);
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            Assertion.isTrue(LandBlockConfManager.instance.canOpenBlock(request.id, cityLevel), RPCErrorType.ErrorDataError,
                    "user %d city level %d can not open land %d", user.getId(), cityLevel, request.id);
            LandBlockConf conf = LandBlockConfManager.instance.getBlockConfById(request.id);
            Assertion.isTrue(WorldStageManager.getInstance().getStageRead().getStageLevel() >= conf.getWorldStage(), RPCErrorType.ErrorDataError,
                    "worldstage %d can not open land %d , need worldstage %d", WorldStageManager.getInstance().getStageRead().getStageLevel(),  request.id, conf.getWorldStage());
//            boolean win = UserLandService.instance.checkBattle(user, request.id.intValue(), request.operations, request.frameCount);
            boolean win = request.win; // 跳过服务器战斗校验
            if (win) {
                userLandBlock.addOpenBlock(request.id);
                UserLandService.instance.update(userLandBlock);
                response.rewards = conf.getCheckPointConf().getAllRewards();
                RewardService.getInstance().giveRewards(user, response.rewards);
                TutorialService.instance.recordTutorTask(user.getId(), TutorialType.STREET_LEVEL_PASS, request.id, 1);
            }
            response.win = win;
        } else {
            response.win = false;
        }
        return response;
    }

    @RPCMethodAnnotation
    public void moveInnerBuilding(RequestContext context, RPCMoveInnerBuilding.Request request) {
        CityService.instance.moveInnerBuilding(context.getUser(), request.oldPos, request.newPos);
    }

    @RPCMethodAnnotation
    public void recallUndead(RequestContext context, RPCRecallUndead.Request request) {
        List<Integer> prods = request.recallList;
        UserInfo user = context.getUser();
        if (prods.size() <= 0) {
            LoggerService.debug("recall soldiers is null return");
            throw RPCExceptions.unknow();
        }
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(prods);
        UserUndeadSoldierService.instance.recallUndeads(user, soldiers);
    }

    @RPCMethodAnnotation(auth = false)
    public void crossUpdateCycleGroupData(RequestContext context, RPCCrossUpdateCycleGroupData.Request request) {
        CycleGroupRankActManager.instance.crossUpdateCycleGroupData(request);
    }

    @RPCMethodAnnotation(auth = false)
    public void crossUpdateUserPower(RequestContext context, RPCCrossUpdateUserPower.Request request) {
        UserStatisticService.instance.crossUpdateUserPower(request);
    }

    @RPCMethodAnnotation
    public RPCGetChatSkin.Response getChatSkin(RequestContext context, RPCGetChatSkin.Request request) {
        RPCGetChatSkin.Response response = new RPCGetChatSkin.Response();
        response.viewChatSkinList = CityService.instance.getViewChatSkin(context.getUser());
        return response;
    }
    
    @RPCMethodAnnotation
    public void removeChatSkinTip(RequestContext context, RPCRemoveChatSkinTip.Request request) {
        UserIconService.instance.removeChatSkinTip(context.getUser().getId(), request.gid);
    }
    
    @RPCMethodAnnotation
    public void changeSkin(RequestContext context, RPCChangeSkin.Request request) {
        UserInfo user = context.getUser();
        boolean citySkin = request.cityEffect != null && request.cityEffect == 0;
        boolean chatSkin = request.cityEffect != null && request.cityEffect == 1;
        boolean titleSkin = request.cityEffect != null && request.cityEffect == 2;
        boolean marchSkin = request.cityEffect != null && request.cityEffect == 3;
        boolean cityDecoration = request.cityEffect != null && request.cityEffect == 4;
        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());

        for (CityBuff buff : buffs) {
            if (citySkin && GlobalType.isCitySkin(buff.getGid())) {
                buff.setDefaultSkin(false);
                CityBuffService.instance.update(buff);
            }
            if (chatSkin && GlobalType.isChatSkin(buff.getGid())) {
                buff.setDefaultSkin(false);
                CityBuffService.instance.update(buff);
            }

            if (titleSkin && GlobalType.isTitleSkin(buff.getGid())) {
                buff.setDefaultSkin(false);
                CityBuffService.instance.update(buff);
            }

            if (marchSkin && GlobalType.isMarchSkin(buff.getGid())) {
                buff.setDefaultSkin(false);
                CityBuffService.instance.update(buff);
            }

            if (cityDecoration && GlobalType.isCityDecoration(buff.getGid())) {
                buff.setDefaultSkin(false);
                CityBuffService.instance.update(buff);
            }
        }
        if (request.gid > 0) {
            CityBuff buff = CityBuffService.instance.findBuff(user.getId(), IdEnum.get(GlobalType.class, request.gid));
            Assertion.isTrue(buff != null && buff.isTakeEffect(), RPCErrorType.ErrorDataError, "user %d city buff %d not take effect", user.getId(),
                    request.gid);
            buff.setDefaultSkin(true);
            CityBuffService.instance.update(buff);
            if (chatSkin) {
                UserIconService.instance.removeChatSkinTip(user.getId(), request.gid);
            }
        }
        WorldUserManager.getInstance().refreshUser(user.getId());
        MapNodeManager.getInstance().syncCityNodeView(user);
        CommonResponse.updateUserSimpleView(user.getId());
        if (citySkin || marchSkin || titleSkin || cityDecoration) {
        	CityService.instance.refreshUserEffects(user);
        }
        
        CityService.instance.syncCitySkinToBattleSvr(user.getId(), request.gid);
        CityService.instance.syncEnterWildMap(user.getId());
        
        if (chatSkin) {
            CommonResponse.getUpdate(user.getId()).chatSkinList = CityService.instance.getViewChatSkin(user);
        }
    }

    @RPCMethodAnnotation
    public void disableSkinRemind(RequestContext context, RPCDisableSkinRemind.Request request) {
        UserInfo user = context.getUser();
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        if (ext != null) {
            if (ext.isSkinRemind()) {
                ext.setSkinRemind(false);
                AccountExtService.instance.update(ext);
            }
        }
        CommonResponse.getUpdate(user.getId()).skinRemind = false;
    }
    
    @RPCMethodAnnotation(auth = false)
    public void updateCityEffect(RequestContext context, RPCUpdateCityEffect.Request request) {
        UserInfo user = AccountService.instance.getUserInfo(request.updateUserId);
        if (user != null) {
            CityService.instance.refreshUserEffects(user);
        }
    }
}