package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.FighterSkillType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.crossmine.CrossMineDataManager;
import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineLocalUser;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCAdjustMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCCrossMineBuyAttackCount;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCHarvestMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCListMineNodes;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCOccupyMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCQueryMineRegion;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCQueryNewsFeed;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCRobMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCViewMineNode;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.CheckCrossMineAttackEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.ArmamentService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UraniumCardService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

import java.util.List;
import java.util.Map;

@RPCAnnotation
public class CrossMineGameHandler {
    @RPCMethodAnnotation
    public RPCQueryMineRegion.Response queryMineRegion(RequestContext context, RPCQueryMineRegion.Request request) {
        request.toServerId = CrossMineDataManager.instance.getMineServerId();
        routeToBattleSvr(context.getUser(), request);
        RPCQueryMineRegion.Response response = new RPCQueryMineRegion.Response();
        response.dropResp = true;
        return response;
    }

    @RPCMethodAnnotation
    public RPCListMineNodes.Response listMineNodes(RequestContext context, RPCListMineNodes.Request request) {
        request.toServerId = CrossMineDataManager.instance.getMineServerId();
        routeToBattleSvr(context.getUser(), request);
        RPCListMineNodes.Response response = new RPCListMineNodes.Response();
        response.dropResp = true;
        return response;
    }

    @RPCMethodAnnotation
    public RPCViewMineNode.Response viewMineNode(RequestContext context, RPCViewMineNode.Request request) {
        request.toServerId = CrossMineDataManager.instance.getMineServerId();
        request.allianceId = context.getUser().getAllianceId();
        routeToBattleSvr(context.getUser(), request);
        RPCViewMineNode.Response response = new RPCViewMineNode.Response();
        response.dropResp = true;
        return response;
    }

    @RPCMethodAnnotation
    public void buyAttackCount(RequestContext context, RPCCrossMineBuyAttackCount.Request request) {
        int mineServer = CrossMineDataManager.instance.getMineServerId();
        Assertion.isTrue(mineServer > 0, RPCErrorType.ErrorAllianceBattleServerMaintain, "server not open, can not buy attack count");
        UserInfo user = context.getUser();
        CrossMineLocalService.instance.buyAttackCount(user, request.cost);
    }

    @RPCMethodAnnotation
    public RPCOccupyMineNode.Response occupyMineNode(RequestContext context, RPCOccupyMineNode.Request request) {
        request.toServerId = CrossMineDataManager.instance.getMineServerId();
        Assertion.isTrue(request.toServerId > 0, "can not find cross mine server!");

        UserInfo user = context.getUser();
        CrossMineLocalUser crossMineLocalUser = CrossMineLocalService.instance.prepareAttackMine(user, request.soldiers);
        request.effects = BattleService.instance.getCrossMineBattleEffects(user.getId());
        request.msgUUID = crossMineLocalUser.getAttackUUID();
        request.sendTimestamp = Time.nowLong();
        request.user = createCrossMineUserView(user);
        Map<Integer, Integer> soldierMap = GameUtility.convertIntListToMap(request.soldiers);

        boolean gidAndCounLimit = ArmyService.instance.checkMineSoliders(user, soldierMap);
        Assertion.isTrue(gidAndCounLimit, RPCErrorType.ErrorTroopSoliderLimit, "occupyMineNode : userArmy not enough soldier ");

        request.soldierPop = WarriorConfManager.getInstance().getWarriorPopulation(soldierMap);
        int titanPower = 0;
        List<Titan> titans = TitanService.instance.getTitans(user.getId());
        for(Titan titan : titans) {
        	if(soldierMap.containsKey(titan.getGid())) {
        		titanPower += TitanService.instance.getTitanPower(titan);
        	}
        }

        int fighterPower = 0;
        Long fighterId = request.fighterId;
        if (fighterId != null) {
            List<Fighter> fighters = FighterService.instance.getActiveFighters(user.getId());
            for (Fighter fighter : fighters) {
                if (soldierMap.containsKey(fighter.getGid()) && fighter.getId() == fighterId) {
                    fighterPower += FighterService.instance.getFighterPower(fighter);
                }
            }
        }
        request.power = WarriorConfManager.getInstance().getWarriorPowerWithoutTitanAndFighter(soldierMap);
        request.power += titanPower;
        request.power += fighterPower;
        
        request.titanBattleInfo = TitanService.instance.getTitanBattleInfo(user.getId());
        request.titanSkinInfo = TitanService.instance.getTitanSkinBattleInfo(user.getId());
        request.armamentBattleInfo = ArmamentService.instance.getSkillBattleInfo(user.getId());
        request.fighterTech = GameUtility.convertMapToIntList(FighterService.instance.getFighterEffects(user.getId(), request.fighterId));
        request.fighterBattleInfo = FighterService.instance.getFighterSkillEffect(user.getId(), request.fighterId, FighterSkillType.active);
        request.fighterAdvanceLevel = FighterService.instance.getFighterAdvanceLevel(user.getId(), request.fighterId);
        request.fighterSkinGid = FighterService.instance.getFighterSkinGid(user.getId(), request.fighterId);

        boolean success = routeToBattleSvr(context.getUser(), request);
        //在prepareAttackMine会要修改CrossMineLocalUser的内容，所以如果传输出错，需要回滚
        Assertion.isTrue(success, RPCErrorType.ErrorAllianceBattleServerMaintain, "route to center server error!");
        FighterService.instance.checkFighterCount(user, GameUtility.convertIntListToMap(request.soldiers), fighterId);
        ScheduleEventManager.instance
                .submit(new CheckCrossMineAttackEvent(user.getId(), crossMineLocalUser.getAttackUUID(), CrossMineLocalUser.ERROR_RECOVER_TIMEOUT));
        RPCOccupyMineNode.Response response = new RPCOccupyMineNode.Response();
        response.dropResp = true;
        return response;
    }

    @RPCMethodAnnotation
    public RPCRobMineNode.Response robMineNode(RequestContext context, RPCRobMineNode.Request request) {
        request.toServerId = CrossMineDataManager.instance.getMineServerId();
        Assertion.isTrue(request.toServerId > 0, "can not find cross mine server!");

        UserInfo user = context.getUser();
        CrossMineLocalUser crossMineLocalUser = CrossMineLocalService.instance.prepareAttackMine(user, request.soldiers);
        request.effects = BattleService.instance.getCrossMineBattleEffects(user.getId());
        request.titanBattleInfo = TitanService.instance.getTitanBattleInfo(user.getId());
        request.titanSkinInfo = TitanService.instance.getTitanSkinBattleInfo(user.getId());
        request.armamentBattleInfo = ArmamentService.instance.getSkillBattleInfo(user.getId());
        request.fighterTech = GameUtility.convertMapToIntList(FighterService.instance.getFighterEffects(user.getId(), request.fighterId));
        request.fighterBattleInfo = FighterService.instance.getFighterSkillEffect(user.getId(), request.fighterId, FighterSkillType.active);
        request.fighterAdvanceLevel = FighterService.instance.getFighterAdvanceLevel(user.getId(), request.fighterId);
        request.fighterSkinGid = FighterService.instance.getFighterSkinGid(user.getId(), request.fighterId);
        request.msgUUID = crossMineLocalUser.getAttackUUID();
        request.sendTimestamp = Time.nowLong();
        request.user = createCrossMineUserView(user);
        Map<Integer, Integer> soldierMap = GameUtility.convertIntListToMap(request.soldiers);

        boolean gidAndCounLimit = ArmyService.instance.checkMineSoliders(user, soldierMap);
        Assertion.isTrue(gidAndCounLimit, RPCErrorType.ErrorTroopSoliderLimit, "robMineNode: userArmy not enough soldier ");

        request.soldierPop = WarriorConfManager.getInstance().getWarriorPopulation(soldierMap);
        request.power = WarriorConfManager.getInstance().getWarriorPower(soldierMap, user.getId(), request.fighterId);

        boolean success = routeToBattleSvr(context.getUser(), request);
        //在prepareAttackMine会要修改CrossMineLocalUser的内容，所以如果传输出错，需要回滚
        Assertion.isTrue(success, RPCErrorType.ErrorAllianceBattleServerMaintain, "route to center server error!");
        FighterService.instance.checkFighterCount(user, GameUtility.convertIntListToMap(request.soldiers), request.fighterId);
        ScheduleEventManager.instance
                .submit(new CheckCrossMineAttackEvent(user.getId(), crossMineLocalUser.getAttackUUID(), CrossMineLocalUser.ERROR_RECOVER_TIMEOUT));
        RPCRobMineNode.Response response = new RPCRobMineNode.Response();
        response.dropResp = true;
        return response;
    }

    @RPCMethodAnnotation
    public RPCAdjustMineNode.Response adjustMineNode(RequestContext context, RPCAdjustMineNode.Request request) {
        request.toServerId = CrossMineDataManager.instance.getMineServerId();
        Assertion.isTrue(request.toServerId > 0, "can not find cross mine server!");
        UserInfo user = context.getUser();
        request.effects = BattleService.instance.getCrossMineBattleEffects(user.getId());
        request.titanBattleInfo = TitanService.instance.getTitanBattleInfo(user.getId());
        request.titanSkinInfo = TitanService.instance.getTitanSkinBattleInfo(user.getId());
        request.armamentBattleInfo = ArmamentService.instance.getSkillBattleInfo(user.getId());
        request.fighterTech = GameUtility.convertMapToIntList(FighterService.instance.getFighterEffects(user.getId(), request.fighterId));
        request.fighterBattleInfo = FighterService.instance.getFighterSkillEffect(user.getId(), request.fighterId, FighterSkillType.active);
        request.fighterAdvanceLevel = FighterService.instance.getFighterAdvanceLevel(user.getId(), request.fighterId);
        request.fighterSkinGid = FighterService.instance.getFighterSkinGid(user.getId(), request.fighterId);
        request.user = createCrossMineUserView(user);
        Map<Integer, Integer> soldierMap = GameUtility.convertIntListToMap(request.soldiers);
        TroopService.instance.checkTroopSoldierCountLimit(user, soldierMap, false, true);
        FighterService.instance.checkFighterCount(user, GameUtility.convertIntListToMap(request.soldiers), request.fighterId);

        boolean gidAndCounLimit = ArmyService.instance.checkMineSoliders(user, soldierMap);
        Assertion.isTrue(gidAndCounLimit, RPCErrorType.ErrorTroopSoliderLimit, "adjustMineNode : userArmy not enough soldier ");

        request.soldierPop = WarriorConfManager.getInstance().getWarriorPopulation(soldierMap);
        int titanPower = 0;
        List<Titan> titans = TitanService.instance.getTitans(user.getId());
        for(Titan titan : titans) {
        	if(soldierMap.containsKey(titan.getGid())) {
        		titanPower += TitanService.instance.getTitanPower(titan);
        	}
        }
        int fighterPower = 0;
        Long fighterId = request.fighterId;
        if (fighterId != null) {
            List<Fighter> fighters = FighterService.instance.getActiveFighters(user.getId());
            for (Fighter fighter : fighters) {
                if (soldierMap.containsKey(fighter.getGid()) && fighter.getId() == fighterId) {
                    fighterPower += FighterService.instance.getFighterPower(fighter);
                }
            }
        }
        request.power = WarriorConfManager.getInstance().getWarriorPowerWithoutTitanAndFighter(soldierMap);
        request.power += titanPower;
        request.power += fighterPower;

        boolean success = routeToBattleSvr(context.getUser(), request);
        Assertion.isTrue(success, RPCErrorType.ErrorAllianceBattleServerMaintain, "route to center server error!");
        RPCAdjustMineNode.Response response = new RPCAdjustMineNode.Response();
        response.dropResp = true;
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryNewsFeed.Response queryNewsFeed(RequestContext context, RPCQueryNewsFeed.Request request) {
        RPCQueryNewsFeed.Response response = new RPCQueryNewsFeed.Response();
        long startId = request.startId != null ? request.startId : 0;
        UserInfo user = context.getUser();
        response.newsFeed = CrossMineDataManager.instance.queryNewsFeedView(user.getId(), startId);
        return response;
    }

    @RPCMethodAnnotation
    public RPCHarvestMineNode.Response harvestMineNode(RequestContext context, RPCHarvestMineNode.Request request) {
        request.toServerId = CrossMineDataManager.instance.getMineServerId();
        request.sendTimestamp = Time.nowLong();
        Assertion.isTrue(request.toServerId > 0, "can not find cross mine server!");
        boolean success = routeToBattleSvr(context.getUser(), request);
        Assertion.isTrue(success, RPCErrorType.ErrorAllianceBattleServerMaintain, "route to center server error!");
        RPCHarvestMineNode.Response response = new RPCHarvestMineNode.Response();
        response.dropResp = true;
        return response;
    }

    private ViewUserSimple createCrossMineUserView(UserInfo user) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        if (worldUser == null) {
            return null;
        }
        ViewUserSimple view = new ViewUserSimple();
        view.id = worldUser.getId();
        view.name = worldUser.getName();
        view.allianceId = worldUser.getAllianceId();
        view.icon = worldUser.getSystemIcon();
        view.customIcon = worldUser.getCustomIcon();
        view.serverId = worldUser.getFromServerId();
        view.cityLevel = worldUser.getCityLevel();
        view.uraniumCardTakeEffect = UraniumCardService.instance.isTakeEffect(user);

        if (user.hasAlliance()) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            if (worldAlliance != null) {
                view.allianceFullName = worldAlliance.getName();
                view.allianceShortName = worldAlliance.getShortName();
            }
        }

        return view;
    }

    private static boolean routeToBattleSvr(UserInfo user, CrossRequestMessage request) {
        request.userId = user.getId();
        request.fromServerId = ConstantConfig.server_id;
        boolean active = CrossServerProxy.instance.isActive(request.toServerId);
        boolean success = CrossServerProxy.instance.sendMessage(request);
        if (!success) {
            LoggerService.debug("routeMsg error crossmine server:{},userId:{},sid:{},request:{} inactive:{}", request.toServerId, user.getId(),
                    request.commonRequest.sid, request, active);
            WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid,
                    request.getAction(), Time.nowLong(), RPCErrorType.ErrorAllianceBattleServerMaintain));
        }
        return success;
    }

}
