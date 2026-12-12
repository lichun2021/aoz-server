package com.camelgames.legendwarserver.service;

import com.camelgames.doomsdayserver.AK;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.CityBattleRole;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopScene;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.SpyActiveMail;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.IntervalConfManager;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.NpcConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAddMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendQuickFightBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWVoid;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewArmy;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapCity;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapDefenceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapMarchTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRallyTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReinforceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.service.battle.LegendBattleService;
import com.camelgames.legendwarserver.world.LegendActNode;
import com.camelgames.legendwarserver.world.LegendBattle;
import com.camelgames.legendwarserver.world.LegendCityNode;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.LegendMarchingTroop;
import com.camelgames.legendwarserver.world.LegendNpc1Node;
import com.camelgames.legendwarserver.world.LegendNpc9Node;
import com.camelgames.legendwarserver.world.WorldLegendAlliance;
import com.camelgames.legendwarserver.world.WorldLegendAllianceManager;
import com.camelgames.legendwarserver.world.WorldLegendBattleManager;
import com.camelgames.legendwarserver.world.WorldLegendMapManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class LegendViewService {

    public static LegendViewService instance = new LegendViewService();

    public ViewUserSimple createSimplestUserInfoView(long userId) {
        if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER || userId == UserInfo.ADMIN_USER) {
            return null;
        }
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        if (user == null)
            return null;
        ViewUserSimple message = new ViewUserSimple();
        message.id = user.getId();
        message.icon = user.getSystemIcon();
        message.customIcon = user.getCustomIcon();
        message.level = user.getUserLevel();
        message.name = user.getName();
        message.language = user.getLanguage().id();
        message.cityLevel = user.getCityLevel();
        if (user.hasAlliance())  {
            WorldLegendAlliance alliance = WorldLegendAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            message.allianceId = alliance.getId();
            message.allianceShortName = alliance.getShortName();
        } else {
            message.allianceId = 0L;
        }
//        message.battlePet = LegendPetService.instance.getPetBattleInfo(user.getId());
        return message;
    }

    public ViewUserSimple createBattleUserView(long userId, CityBattleRole cityBattleRole, Long fighterId) {
        ViewUserSimple viewUserSimple = createBattleUserView(userId, cityBattleRole);
        Map<Integer, Integer> battleTech = GameUtility.convertIntListToMap(viewUserSimple.battleTechs);
        battleTech = GameUtility.add(battleTech, LegendFighterService.instance.getFighterEffects(userId, fighterId));
        viewUserSimple.battleTechs = GameUtility.convertMapToIntList(battleTech);
        viewUserSimple.fighterBattleInfo = LegendFighterService.instance.getFighterSkillEffect(userId, fighterId, GameEnums.FighterSkillType.active);
        viewUserSimple.fighterAdvanceLevel = LegendFighterService.instance.getFighterAdvanceLevel(userId, fighterId);
        viewUserSimple.fighterSkinGid = LegendFighterService.instance.getFighterSkinGid(userId, fighterId);
        return viewUserSimple;
    }

    public ViewUserSimple createBattleUserView(long userId, CityBattleRole cityBattleRole) {
        if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER || userId == UserInfo.ADMIN_USER) {
            return null;
        }
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        if (user == null)
            return null;
        ViewUserSimple userView = new ViewUserSimple();
        userView.id = user.getId();
        userView.icon = user.getSystemIcon();
        userView.customIcon = user.getCustomIcon();
        userView.level = user.getUserLevel();
        userView.name = user.getName();
        if (user.hasAlliance()) {
            WorldLegendAlliance alliance = WorldLegendAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            userView.allianceShortName = alliance.getShortName();
        }
        userView.armySourceId = user.getBattleArmySourceId();
        userView.x = LegendMapNode.idToX(LegendCityNodeService.instance.getCityNode(user.getId()));
        userView.y = LegendMapNode.idToY(LegendCityNodeService.instance.getCityNode(user.getId()));
        if(cityBattleRole == CityBattleRole.attacker) {
        	userView.battleTechs = LegendBattleService.instance.getAttackOtherCityBattleEffects(userId);
        }else if(cityBattleRole == CityBattleRole.defenceSelf) {
        	userView.battleTechs = LegendBattleService.instance.getDefenceSelfCityBattleEffects(userId);
        }else {
        	userView.battleTechs = LegendBattleService.instance.getBattleEffects(userId);
        }
//        userView.battlePet = LegendPetService.instance.getPetBattleInfo(userId);
//        userView.battleWarriorMagicSkills = user.getMagics();
        userView.titanBattleInfo = LegendTitanService.instance.getTitanBattleInfo(userId);
        userView.titanSkinInfo = LegendTitanService.instance.getTitanSkinBattleInfo(userId);
        userView.armamentSkillBattleInfo = user.getArmamentBattleInfo();
        return userView;
    }

    public ViewUserSimple createSimpleUserInfoView(long userId) {
        ViewUserSimple message = createSimplestUserInfoView(userId);
        if (message != null) {
            WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
            message.power = user.getPower();
        }
        return message;
    }

    public ViewUserSimple createNpcView(long userId) {
        ViewUserSimple simple = new ViewUserSimple();
        simple.id = userId;
        return simple;
    }

    public ViewUserSimple createUserInfoView(long userId) {
        ViewUserSimple message = createSimpleUserInfoView(userId);
        if (message != null) {
            WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
            message.language = user.getLanguage().id();
            if (user.hasAlliance()) {
                WorldLegendAlliance alliance = WorldLegendAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                message.allianceRank = user.getAllianceRank();
                message.allianceFullName = alliance.getName();
                message.allianceFlag = alliance.getAllianceCustomFlagStr();
            }
        }
        return message;
    }

    public ViewArmy createArmyViewById(long userid) {
        ViewArmy message = new ViewArmy();
        Map<Integer, Integer> soldiers = LegendArmyService.instance.getUserArmySoldiers(userid);
        Map<Integer, Integer> woundeds = LegendArmyService.instance.getUserArmyWoundeds(userid);
        message.soldiers = GameUtility.convertMapToIntList(soldiers);
        message.wounded = GameUtility.convertMapToIntList(woundeds);
        return message;
    }

    public List<ViewTroop> createAllTroopView(long uid, long warId) {
        List<LegendWarTroop> list = LegendTroopService.instance.getTroopInfoList(uid);
        LegendUserInfo userInfo = LegendService.instance.findLegendUser(uid);
        LegendMapNode toNode = LegendMapNodeManager.getInstance(warId).getMapNodeRead(LegendCityNodeService.instance.getCityNode(userInfo.getId()));
        if (toNode.getDefendTroops() != null) {
            List<LegendWarTroop> reinforce = LegendTroopService.instance.getReinforcingTroops(toNode);
            for (LegendWarTroop t : reinforce) {
                if (t.getUserId() != uid)
                    continue; // 别人驻防的部队,在玩家登录时,不会下发给玩家自己
                list.addAll(reinforce);
            }
        }
        List<ViewTroop> result = new ArrayList<ViewTroop>();
        for (LegendWarTroop troop : list) {
            result.add(createTroopView(troop));
        }
        return result;
    }

    public ViewTroop createTroopView(LegendWarTroop troopInfo) {
        ViewTroop troopMessage = new ViewTroop();
        buildTroopView(troopInfo, troopMessage);
        return troopMessage;
    }

    public ViewRallyTroop createRallyTroopView(LegendWarTroop troopInfo) {
        ViewRallyTroop troopMessage = new ViewRallyTroop();
        buildTroopView(troopInfo, troopMessage);
        return troopMessage;
    }

    public ViewWatcher createWatcherView(long watcherId, LegendWarTroop troopInfo) {
        if (LegendBattleService.instance.isEnemy(watcherId, troopInfo.getUserId())) {
            return createWatcherViewEnemy(watcherId, troopInfo);
        }
        return createWatcherViewFriend(watcherId, troopInfo);
    }

    private ViewWatcher createWatcherViewEnemy(long watcherId, LegendWarTroop troopInfo) {
        ViewWatcher troopMessage = new ViewWatcher();
        troopMessage.id = troopInfo.getId();

        WorldLegendUser worldUser = WorldLegendUserManager.getInstance().getUserRead(troopInfo.getUserId());

        int towerLevel = worldUser.getTowerLevel() + 1;
        troopMessage.fromUser = createSimplestUserInfoView(troopInfo.getUserId());
        if (towerLevel >= 9) {
            troopMessage.fromUser.cityLevel = worldUser.getCityLevel();
        }

        troopMessage.marchType = troopInfo.getMarchType().id();
        troopMessage.troopStatus = troopInfo.getStatus().id();

        if (towerLevel >= 5) {
            troopMessage.timeleft = troopInfo.getTimeLeft() / 1000;
            troopMessage.totalTime = troopInfo.getTotalTime() / 1000;
        }

        if (towerLevel >= 6) {
            LegendMapNode fromNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
            troopMessage.fromX = fromNode.x();
            troopMessage.fromY = fromNode.y();
        }

        LegendMapNode toNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        troopMessage.toNodeType = toNode.getTypeId();
        troopMessage.toX = toNode.x();
        troopMessage.toY = toNode.y();

        int soliderCount = 0;
        for (int num : troopInfo.getSoldiers().values())
            soliderCount += num;
        if (towerLevel >= 14) {
            troopMessage.soliderCount = soliderCount;
            troopMessage.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());
        } else if (towerLevel >= 11) {
            troopMessage.solidersInterval = IntervalConfManager.convertToTroopInterval(troopInfo.getSoldiers());
            troopMessage.soliderCountInterval = IntervalConfManager.toTroopInterval(soliderCount);
        } else if (towerLevel >= 7) {
            troopMessage.soliderCountInterval = IntervalConfManager.toTroopInterval(soliderCount);
        }

        if (towerLevel >= 22) { // 学院科技
            troopMessage.academyTechs = SpyActiveMail.getAcademyTechEffectList(worldUser.getAcademyTechs());
        }

        if (towerLevel >= 25) { // 角色科技
            troopMessage.userTechs = SpyActiveMail.getUserTechEffectList(worldUser.getUserTechs());
            troopMessage.farmUserTechCount = SpyActiveMail.getUserTechCount(worldUser.getUserTechs(), 1);
            troopMessage.battleUserTechCount = SpyActiveMail.getUserTechCount(worldUser.getUserTechs(), 2);
            troopMessage.equipTechs = worldUser.getEquipTechs();
        }

        if (LegendPetService.instance.soldiersConstainsPet(troopInfo.getSoldiers())) {
            if (towerLevel >= 20) {// 20.向己方行军的神兽等级与进阶情况
                List<Integer> list = LegendPetService.instance.getSpyPetList(troopInfo.getUserId());
                if (list.size() > 0) {
                    troopMessage.pet = list;
                    troopMessage.petName = LegendPetService.instance.getSpyPetName(troopInfo.getUserId());
                }
            }
            if (towerLevel >= 27) {// 27.向己方行军中神兽等级与技能情况
                List<Integer> list = LegendPetService.instance.getSpyPetSkillList(troopInfo.getUserId());
                if (list.size() > 0)
                    troopMessage.petSkills = list;
            }
        }
        if (troopInfo.isRallyTroop()) {
            troopMessage.leaderTroopId = troopInfo.getLeaderRallyTroopId();
        }
        return troopMessage;
    }

    private ViewWatcher createWatcherViewFriend(long watcherId, LegendWarTroop troopInfo) {
        ViewWatcher troopMessage = new ViewWatcher();
        troopMessage.id = troopInfo.getId();

        WorldLegendUser wu = WorldLegendUserManager.getInstance().getUserRead(troopInfo.getUserId());
        troopMessage.fromUser = createSimplestUserInfoView(troopInfo.getUserId());
        troopMessage.fromUser.cityLevel = wu.getCityLevel();

        troopMessage.marchType = troopInfo.getMarchType().id();
        troopMessage.troopStatus = troopInfo.getStatus().id();

        troopMessage.timeleft = troopInfo.getTimeLeft() / 1000;
        troopMessage.totalTime = troopInfo.getTotalTime() / 1000;

        LegendMapNode fromNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        troopMessage.fromX = fromNode.x();
        troopMessage.fromY = fromNode.y();

        LegendMapNode toNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        troopMessage.toNodeType = toNode.getTypeId();
        troopMessage.toX = toNode.x();
        troopMessage.toY = toNode.y();

        int soliderCount = 0;
        for (int num : troopInfo.getSoldiers().values())
            soliderCount += num;
        troopMessage.soliderCount = soliderCount;

        troopMessage.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());

        // 学院科技
        troopMessage.academyTechs = SpyActiveMail.getAcademyTechEffectList(wu.getAcademyTechs());
        // 角色科技
        troopMessage.userTechs = SpyActiveMail.getUserTechEffectList(wu.getUserTechs());
        troopMessage.farmUserTechCount = SpyActiveMail.getUserTechCount(wu.getUserTechs(), 1);
        troopMessage.battleUserTechCount = SpyActiveMail.getUserTechCount(wu.getUserTechs(), 2);

        troopMessage.equipTechs = wu.getEquipTechs();

        if (LegendPetService.instance.soldiersConstainsPet(troopInfo.getSoldiers())) {
            List<Integer> petlist = LegendPetService.instance.getSpyPetList(troopInfo.getUserId());
            if (petlist.size() > 0) {
                troopMessage.pet = petlist;
                troopMessage.petName = LegendPetService.instance.getSpyPetName(troopInfo.getUserId());
            }
            List<Integer> petskilllist = LegendPetService.instance.getSpyPetSkillList(troopInfo.getUserId());
            if (petskilllist.size() > 0)
                troopMessage.petSkills = petskilllist;
        }
        if (wu.getBadgeTechs().size() > 0) {
            troopMessage.badgeBuffs = wu.getBadgeTechs();
        }

//        troopMessage.statues = StatueConfManager.toList(wu.getStatues());
        return troopMessage;
    }

    private void buildTroopView(LegendWarTroop troopInfo, ViewTroop troopMessage) {
        troopMessage.fromUser = createSimplestUserInfoView(troopInfo.getUserId());
        LegendMapNode toNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        if (toNode.getUserId() != UserInfo.NO_USER && toNode.getUserId() != UserInfo.NPC_USER) {
            troopMessage.toUser = createSimplestUserInfoView(toNode.getUserId());
        }
        troopMessage.fromX = LegendMapNode.idToX(troopInfo.getFromNodeId());
        troopMessage.fromY = LegendMapNode.idToY(troopInfo.getFromNodeId());
        troopMessage.toX = LegendMapNode.idToX(troopInfo.getToNodeId());
        troopMessage.toY = LegendMapNode.idToY(troopInfo.getToNodeId());
        if (!toNode.isEmpty()) {
            troopMessage.targetNodeGid = toNode.getGid();
        }
        troopMessage.id = troopInfo.getId();
        troopMessage.marchType = troopInfo.getMarchType().id();
        if (troopInfo.getMarchType() == MarchType.attackActMonster) {
            troopMessage.marchType = MarchType.npc.id();
        }
        if (troopInfo.isRallyPartnerInRallyMarching()) {
            troopMessage.status = TroopStatus.rallying.id(); // 不这么处理，客户端不会把参与集结的那个对列给隐藏
        } else {
            troopMessage.status = troopInfo.getStatus().id();
        }
        troopMessage.timeleft = troopInfo.getTimeLeft() / 1000;
        troopMessage.totalTime = troopInfo.getTotalTime() / 1000;
        troopMessage.withdraw = LegendTroopService.instance.isWithdraw(troopInfo);
        troopMessage.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());
        troopMessage.fighterId = troopInfo.getFighterId();
        troopMessage.power = (long)troopInfo.getPower();
        troopMessage.resource = GameUtility.convertMapToIntList(troopInfo.getResources());
        troopMessage.scene = TroopScene.LegendWar.id();
        if ((troopInfo.isRallyPartner() || troopInfo.isRallyLeader()) && !troopMessage.withdraw) {
            troopMessage.leaderTroopId = troopInfo.getLeaderRallyTroopId();
        }
    }

    public ViewMapCity createMapCityView(WorldLegendUser user) {
        ViewMapCity data = new ViewMapCity();
        data.id = user.getId();
        data.name = user.getName();
        data.level = user.getCityLevel();
        data.allianceId = user.getAllianceId();
        if (user.hasAlliance()) {
            WorldLegendAlliance alliance = WorldLegendAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            data.allianceId = alliance.getId();
            data.allianceShortName = alliance.getShortName();
        }
        if (user.getWinNum() > 1) {
            data.winNum = user.getWinNum();
        }
        data.isOtherServer = user.getServerId();
        if (user.getKingdomMemberGid() > 0) {
            data.kingdomMemberGid = user.getKingdomMemberGid();
        }
        if(user.getQueen() > 0) {
        	data.kingdomQueen = true;
        }
//        if (user.getMarchEffect() > 0) {
//            data.marchSkin = user.getMarchEffect();
//        }
//        if (user.getKingdomHelperGid() > 0) {
//            data.kingdomHelperGid = user.getKingdomHelperGid();
//        }
        return data;
    }

    public ViewMapDefenceTroop createDefenceTroopView(long troopId, long userId, long nodeId) {
        ViewMapDefenceTroop data = new ViewMapDefenceTroop();
        WorldLegendUser city = WorldLegendUserManager.getInstance().getUserRead(userId);
        if (city != null) {
            data.id = troopId;
            data.city = createMapCityView(city);
            data.x = LegendMapNode.idToX(nodeId);
            data.y = LegendMapNode.idToY(nodeId);
        }
        return data;
    }

    public ViewMapMarchTroop createMarchingTroopView(LegendMarchingTroop troop) {
        WorldLegendUser troopUser = WorldLegendUserManager.getInstance().getUserRead(troop.getUserId());
        ViewMapMarchTroop data = new ViewMapMarchTroop();
        data.id = troop.getId();
        data.totalTime = (int) (troop.getMarchTime() / 1000);
        data.timeleft = ((int) (troop.getEndMarchTime() - Time.nowLong()) / 1000);
        if (troop.isUpdateForSpeedUp()) {
            data.isSpeedup = 1;
        } else {
            // data.city = createMapCityView(troopUser);
            data.city = createMapCityViewByTroop(troop, troopUser);
            data.toX = LegendMapNode.idToX(troop.getTo());
            data.toY = LegendMapNode.idToY(troop.getTo());
            data.fromX = LegendMapNode.idToX(troop.getFrom());
            data.fromY = LegendMapNode.idToY(troop.getFrom());
            data.marchingType = troop.getMarchType();
            data.fighterAdvanceLevel = troop.getFighterAdvanceLevel();
            data.fighterSkinGid = troop.getFighterSkinGid();
            if(troop.getMarchType() != MarchType.spy){
                data.formationData = troop.getFormationData();
                data.power = troop.getPower();
            }
            data.withdraw = troop.isWithdrawing();
            data.blackLandIntersection = troop.getBlacklandIntersectPoints();
            LegendMapNode fromNode = LegendMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.getFrom());
            if (fromNode != null) {
                long fromUserId = fromNode.getUserId();
                if (fromUserId != UserInfo.NO_USER && fromUserId != UserInfo.NPC_USER) {
                    WorldLegendUser fromUser = WorldLegendUserManager.getInstance().getUserRead(fromUserId);
                    if (fromUser.hasAlliance()) {
                        data.fromAllianceId = fromUser.getAllianceId();
                    } else {
                        data.fromUserId = fromUserId;
                    }
                }

                data.fromNodeType = fromNode.getTypeId();
            }

            LegendMapNode toNode = LegendMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.getTo());
            if (toNode != null) {
                long toUserId = toNode.getUserId();
                if (toUserId != UserInfo.NO_USER && toUserId != UserInfo.NPC_USER) {
                    WorldLegendUser toUser = WorldLegendUserManager.getInstance().getUserRead(toUserId);
                    if (toUser.hasAlliance()) {
                        data.toAllianceId = toUser.getAllianceId();
                    } else {
                        data.toUserId = toUserId;
                    }
                }

                data.toNodeType = toNode.getTypeId();
            }
        }
        
        if (troopUser.getMarchEffect() > 0) {
            data.marchSkin = troopUser.getMarchEffect();
        }
        data.titanSkinInfo = troopUser.getTitanSkinInfo();
        return data;
    }

    private ViewMapCity createMapCityViewByTroop(LegendMarchingTroop troop, WorldLegendUser user) {
        return createMapCityView(user);
    }

    public RPCLWSyncMapData.Response createUpdateTroopMessage(LegendMarchingTroop troop) {
        RPCLWSyncMapData.Response response = new RPCLWSyncMapData.Response();
        ViewMapData mapData = new ViewMapData();
        response.mapData = mapData;
        mapData.getTroops().add(createMarchingTroopView(troop));
        mapData.additive = true;
        fillResponseMessage(response);
        return response;
    }

    public void fillResponseMessage(ResponseMessage reponse) {
        reponse.success = true;
        reponse.sid = 0;
    }

    public RPCLWSyncMapData.Response createMapNodeMessage(LegendMapNode node) {
        RPCLWSyncMapData.Response response = new RPCLWSyncMapData.Response();
        ViewMapData mapData = new ViewMapData();
        response.mapData = mapData;
        ViewMapNode viewNode = createMapNodeView(node);
        if (viewNode != null)
            mapData.getNodes().add(viewNode);
        mapData.additive = true;
        mapData.syncSingleNodeId = node.getId();
        fillResponseMessage(response);
        return response;
    }

    public ViewMapNode createRemoveMapNodeView(LegendMapNode node) {
        ViewMapNode data = new ViewMapNode();
        data.x = node.x();
        data.y = node.y();
        data.id = node.getViewId();
        data.type = null;
        return data;
    }

    public RPCLWSyncMapData.Response createRemoveMapNodeMessage(LegendMapNode node) {
        RPCLWSyncMapData.Response response = new RPCLWSyncMapData.Response();
        ViewMapData mapData = new ViewMapData();
        response.mapData = mapData;
        ViewMapNode data = createRemoveMapNodeView(node);
        mapData.getNodes().add(data);
        mapData.additive = true;
        fillResponseMessage(response);
        return response;
    }

    public RPCLWSyncMapData.Response createRemoveTroopMessage(LegendMarchingTroop troop) {
        RPCLWSyncMapData.Response response = new RPCLWSyncMapData.Response();
        ViewMapData mapData = new ViewMapData();
        response.mapData = mapData;
        mapData.getRemovedTroopIds().add(troop.getId());
        mapData.additive = true;
        fillResponseMessage(response);
        return response;
    }

    public ViewMapData createViewportMapData(long viewportNodeId, long warId) {
        List<LegendMarchingTroop> troops = WorldLegendMapManager.instance.findTroopInViewport(viewportNodeId, warId);
        List<LegendMapNode> nodes = WorldLegendMapManager.instance.findValidMapNodeInViewport(viewportNodeId, warId);
        ViewMapData mapData = new ViewMapData();
        for (LegendMarchingTroop troop : troops) {
            if (Time.nowLong() - troop.getEndMarchTime() > 300000) {
                LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troop.getId());
                if (troopInfo == null) {
                    LoggerService.debug("found invalid marching troop {}", troop.getId());
                    continue;
                }
            }
            mapData.getTroops().add(createMarchingTroopView(troop));
        }
        for (LegendMapNode node : nodes) {
            ViewMapNode viewNode = createMapNodeView(node);
            if (viewNode != null)
                mapData.getNodes().add(viewNode);
        }
        mapData.additive = false;
        Rect rect = WorldLegendMapManager.instance.getViewportRect(viewportNodeId);
        mapData.x = (int) rect.left;
        mapData.y = (int) rect.top;
        mapData.width = (int) (rect.right - rect.left);
        mapData.height = (int) (rect.bottom - rect.top);
        return mapData;
    }

    public ViewMapCity createAllianceBuildingView(WorldLegendAlliance alliance) {
        ViewMapCity ret = new ViewMapCity();
        ret.allianceId = alliance.getId();
        ret.allianceShortName = alliance.getShortName();
        return ret;
    }

    public ViewMapNode createMapNodeView(LegendMapNode node) {
        if (node.isBlock()) {
            return null;
        }
        try {
            ViewMapNode data = new ViewMapNode();
            data.x = node.x();
            data.y = node.y();
            data.id = node.getViewId();
            data.type = node.getType() == null ? null : node.getGid();
            if (node.getType() == null) {
                data.type = null;
            } else {
                switch (node.getType()) {
                case mapCity:
                    WorldLegendUser city = WorldLegendUserManager.getInstance().getUserRead(node.getUserId());
                    if (city.getCityNodeId() != node.getId()) {
                        LoggerService.debug("found error city node, node {} user {} user city node {}", node.getId(), city.getId(), city.getCityNodeId());
                        return null;
                    }
                    LegendCityNode cityNode = (LegendCityNode) node;
                    data.city = createMapCityView(city);
                    data.level = cityNode.getLevel();
                    if (((LegendCityNode) node).isBurning()) {
                        data.burning = true;
                    }
                    data.expireTime = cityNode.getLeftTime();
                    data.cityEffect = city.getCityEffect();
                    data.cityDecorationEffect = city.getCityDecorationEffect();
                    data.titleEffect = city.getTitleEffect();
                    break;
                case mapNpc9: {
                    LegendNpc9Node npcNode = (LegendNpc9Node) node;
                    data.level = npcNode.getLevel();
                    if (!node.getDefendTroops().isEmpty()) {
                        data.defenceTroops = Lists.newArrayList();
                        data.defenceTroops.add(createDefenceTroopView(node.getFirstDefenceTroop(), node.getFirstDefenceUser(), node.getId()));
                    }
                    if (npcNode.hasProtect()) {
                        data.expireTime = npcNode.getLeftTime();
                    }
                }
                    break;
                case mapNpc1: {
                    LegendNpc1Node npcNode = (LegendNpc1Node) node;
                    data.level = npcNode.getLevel();
                }
                    break;
                case mapLegendNpc: {
                    LegendActNode actNode = (LegendActNode) node;
                    data.level = actNode.getLevel();
                    data.totalHp = LegendNpcService.instance.getNpcTotalHp(actNode.getGid(), actNode.getLevel());
                    NpcConf npc = NpcConfManager.getInstance().getNpcConfig(actNode.getGid(), actNode.getLevel());
                    WarriorConf wconf = WarriorConfManager.getInstance().getWarriorConf(npc.getSoldierGid());
                    data.leftHp = (int) (wconf.getHp() * actNode.getHp());
                    if (actNode.isInBattle()) {
                        List<Long> battleUsers = Lists.newArrayList();
                        LegendBattle battle = WorldLegendBattleManager.getInstance(node.getWarId()).getBattleRead(node.getBattleId());
                        for (BattleTroopData troopData : battle.getCurrentJoinedTroopDataList()) {
                            if (troopData.userId == UserInfo.NPC_USER)
                                continue;
                            battleUsers.add(troopData.userId);
                        }
                        data.battleUsers = battleUsers;
                    }
                }
                default:
                    break;
                }
                if (!node.getWaitingAttackTroops().isEmpty()) {
                    data.waitingAttackUsers = new ArrayList<ViewUserSimple>();
                    for (Entry<Long, Long> entry : node.getWaitingAttackTroops().entrySet()) {
                        ViewUserSimple userView = LegendViewService.instance.createSimplestUserInfoView(entry.getValue());
                        data.waitingAttackUsers.add(userView);
                    }
                }
                if (node.isInBattle()) {
                    LegendBattle battle = WorldLegendBattleManager.getInstance(node.getWarId()).getBattleRead(node.getBattleId());
                    if (battle != null && !battle.isQuickFight()) {
                        data.inBattle = true;
                        data.battleId = battle.getId();
                    }
                }
            }

            data.fog = node.hasFog();
            data.shield = node.hasProtect();
            data.inAlliBattle = false;
            return data;
        } catch (Exception e) {
            LoggerService.error("createMapNodeView error, node {} type {}", node.getId(), node.getType());
            LoggerService.debug("createMapNodeView error, node " + node.getId() + " type " + node.getType(), e);
            return null;
        }
    }

    public RPCAddMarchingTroop.Response createAddMarchingTroopMessage(BattleTroopData troopData, LegendMapNode mapNode) {
        RPCAddMarchingTroop.Response msg = new RPCAddMarchingTroop.Response();
        msg.marchingTroop = troopData;
        msg.battleId = mapNode.getBattleId();
        fillResponseMessage(msg);
        return msg;
    }

    public RPCGetBattleResult.Response createGetBattleResultMessage(long battleId, boolean attackerWin) {
        RPCGetBattleResult.Response msg = new RPCGetBattleResult.Response();
        msg.attackerWin = attackerWin;
        msg.battleId = battleId;
        fillResponseMessage(msg);
        return msg;
    }

    public RPCSendQuickFightBattleResult.Response createSendQuickFightBattleResult(long troopId, boolean attackerWin) {
        RPCSendQuickFightBattleResult.Response msg = new RPCSendQuickFightBattleResult.Response();
        msg.troopId = troopId;
        msg.attackerWin = attackerWin;
        fillResponseMessage(msg);
        return msg;
    }

    public RPCRetreatBattle.Response createRetreatBattleMessage(BattleRetreatUser data, LegendMapNode mapNode) {
        RPCRetreatBattle.Response response = new RPCRetreatBattle.Response();
        response.user = data;
        response.battleId = mapNode.getBattleId();
        fillResponseMessage(response);
        return response;
    }

    public RPCDeleteMarchingTroop.Response createDeleteMarchingTroopMessage(long troopId, long battleId) {
        RPCDeleteMarchingTroop.Response msg = new RPCDeleteMarchingTroop.Response();
        msg.troopId = troopId;
        msg.battleId = battleId;
        fillResponseMessage(msg);
        return msg;
    }

    public ViewReinforceTroop createReinforceTroopMessage(long id, long userId, String userName, Map<Integer, Integer> soldiers) {
        ViewReinforceTroop msg = new ViewReinforceTroop();
        msg.id = id;
        msg.userId = userId;
        msg.userName = userName;
        msg.soldiers = GameUtility.convertMapToIntList(soldiers);
        return msg;
    }

    public List<ViewReinforceTroop> createAllReinforceToopMessage(List<LegendWarTroop> troops) {
        List<ViewReinforceTroop> result = new ArrayList<ViewReinforceTroop>();
        for (LegendWarTroop troop : troops) {
            LegendUserInfo frieds = LegendService.instance.findLegendUser(troop.getUserId());
            result.add(createReinforceTroopMessage(troop.getId(), troop.getUserId(), frieds.getName(), troop.getSoldiers()));
        }
        return result;
    }

    public ViewAlliance createAllianceSimplestView(WorldLegendAlliance alliance) {
        ViewAlliance view = new ViewAlliance();
        view.id = alliance.getId();
        view.name = alliance.getName();
        view.shortName = alliance.getShortName();
        view.flag = alliance.getAllianceCustomFlagStr();
        return view;
    }

    public ViewAlliance createAllianceSimpleView(WorldLegendAlliance alliance) {
        ViewAlliance view = createAllianceSimplestView(alliance);
        if (alliance.getChiefId() != 0) {
            view.chiefInfo = createSimpleUserInfoView(alliance.getChiefId());
        }
        view.memberCount = alliance.getMemberCount();
        view.power = alliance.getPower();
        view.language = alliance.getLanguage().id();
        return view;
    }

    public ViewUserSimple createAllianceMemberView(long userId) {
        ViewUserSimple userView = this.createSimplestUserInfoView(userId);
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        userView.power = user.getPower();
        userView.lastOnlineTime = (int) (Time.nowLong() / 1000 - user.getLastSyncTime());
        userView.allianceRank = user.getAllianceRank();
        return userView;
    }

    public List<ViewRallyTroop> createAllRallyTroopView(long uid) {
        List<LegendWarTroop> list = LegendTroopService.instance.getTroopInfoList(uid);
        List<ViewRallyTroop> ret = new ArrayList<ViewRallyTroop>();
        for (LegendWarTroop troopInfo : list) {
            if (troopInfo.isRallyPartnerInWaiting() || troopInfo.isRallyPartnerInRallyMarching() || troopInfo.isRallyPartnerInBattle()) {
                LegendWarTroop leaderTroop = LegendRallyService.instance.getLeaderTroop(troopInfo);
                if (leaderTroop != null) {
                    ret.add(createRallyTroopView(leaderTroop));
                }
            }
        }
        return ret;
    }

    public RPCLWVoid.Response createReinforceSoldierLimitErrorResponse(LegendUserInfo user) {
        RPCLWVoid.Response response = new RPCLWVoid.Response();
        response.success = false;
        response.error = RPCErrorType.ErrorReinforceSoldierLimit.id();
        return response;
    }

    public List<ViewSkill> createViewSkills(long userId) {
        List<ViewSkill> ret = Lists.newArrayList();
        return ret;
    }


    public ViewMapData createViewportMapThumbnail(WorldLegendUser user, List<Integer> viewIndexes) {
        int length = 10;
        List<LegendMapNode> nodes = new ArrayList<>();
        for (int viewIndex : viewIndexes) {
            int indexX = viewIndex % 100; //3
            int indexY = viewIndex / 100; //1
            int left = Math.max(indexX * length, 0);
            int bottom = Math.max(indexY * length, 0);
            int right = left + length;
            int top = bottom + length;
            LoggerService.debug("createViewportMapThumbnail {} rect [{}, {}, {}, {}]", viewIndex, left, bottom, right, top);
            if (right > WorldLegendMapManager.instance.getMapWidth() || top > WorldLegendMapManager.instance.getMapHeight()) {
                continue;
            }
            LoggerService.debug("createViewportMapThumbnail 2 {}", viewIndex);
            for (int x = left; x < right; x++) {
                for (int y = bottom; y < top; y++) {
                    LegendMapNode node = LegendMapNodeManager.getInstance(user.getJoinWarId()).getMapNodeRead(LegendMapNode.toId(x, y));
                    if (!node.isBlock() && !node.isEmpty() && !nodes.contains(node)) {
                        nodes.add(node);
                    }
                }
            }
        }
        ViewMapData mapData = new ViewMapData();
        LoggerService.debug("createViewportMapThumbnail 3 nodes {}", nodes.size());
        for (LegendMapNode node : nodes) {
            LoggerService.debug("createViewportMapThumbnail 4 node {} {}", node.getId(), node.getType());
            if (node.isCity()) {
                Integer[] viewNode = createMapNodeThumbnail(user, node);
                if (viewNode != null)
                    mapData.getSimpleCities().addAll(Arrays.asList(viewNode));
            } else if (node.isLegendMonster()) {
                Integer[] viewNode = createMapNodeThumbnail(user, node);
                if (viewNode != null)
                    mapData.getActivityMonster().addAll(Arrays.asList(viewNode));
            }
        }
        return mapData;
    }

    public Integer[] createMapNodeThumbnail(WorldLegendUser user, LegendMapNode node) {
        if (node.isBlock()) {
            return null;
        }
        try {
            int ak = AK.encryptXY(node.x(), node.y());
            if (node.getType() == null) {
                return null;
            } else {
                switch (node.getType()) {
                    case mapCity: {
                        WorldLegendUser city = WorldLegendUserManager.getInstance().getUserRead(node.getUserId());
                        if (city.getCityNodeId() != node.getId()) {
                            if (! node.isDeleted()) {
                                LoggerService.debug("found error city node, node {} user {} user city node {}", node.getId(), city.getId(), city.getCityNodeId());
                            } else {
                                LoggerService.debug("found error city node, node {} user {} user city node {}, city node is deleting", node.getId(), city.getId(),
                                        city.getCityNodeId());
                            }
                            return null;
                        }
                        int level = node.getLevel();
                        int allianceRelation = 0;
                        if (user != null) {
                            if (node.getUserId() == user.getId()) {
                                allianceRelation = 1;
                            } else if (user.hasAlliance() && user.getAllianceId() == city.getAllianceId()) {
                                WorldLegendAlliance wa = WorldLegendAllianceManager.getInstance().getAllianceRead(city.getAllianceId());
                                if (wa.getChiefId() == city.getId()) {
                                    allianceRelation = 2;
                                } else {
                                    allianceRelation = 3;
                                }
                            } else if (user.getServerId() != city.getServerId()) {
                                // 敌对关系
                                allianceRelation = 4;
                            }
                        }
                        int view = (((ak << 9) | level) << 3) | allianceRelation;
                        int cityEffect = 0;
                        if (city.getCityEffect() > 0) {
                            cityEffect = city.getCityEffect();
                        } else if (GlobalType.isCitySkinTitleEffect(city.getTitleEffect())) {
                            cityEffect = city.getTitleEffect();
                        } else {
                            int kingdomMemberGid = city.getKingdomMemberGid();
                            if (kingdomMemberGid == GlobalType.kingdomKing.id()) {
                                cityEffect = kingdomMemberGid;
                            }
                        }
                        return new Integer[] { view, cityEffect };
                    }
                    case mapLegendNpc: {
                        LegendActNode actNode = (LegendActNode) node;
                        int level = actNode.getLevel();
                        int view = (ak << 9) | level;
                        return new Integer[] { view };
                    }
                    default:
                        return null;
                }
            }
        } catch (Exception e) {
            LoggerService.error("createMapNodeThumbnail error, node {} type {}", node.getId(), node.getType());
            LoggerService.debug("createMapNodeThumbnail error, node " + node.getId() + " type " + node.getType(), e);
            return null;
        }
    }
}
