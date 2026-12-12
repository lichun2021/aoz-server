package com.camelgames.expeditionwarserver.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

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
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ExpeditionWarItemConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.IntervalConfManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAddMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendQuickFightBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWVoid;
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
import com.camelgames.expeditionwarserver.bean.ExpeditionWarBuff;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarPrepareAllianceBuff;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarPrepareAllianceSkill;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.service.battle.ExpeditionBattleService;
import com.camelgames.expeditionwarserver.world.ExpeditionBattle;
import com.camelgames.expeditionwarserver.world.ExpeditionCityNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.ExpeditionMarchingTroop;
import com.camelgames.expeditionwarserver.world.ExpeditionMineNode;
import com.camelgames.expeditionwarserver.world.WorldExpeditionAlliance;
import com.camelgames.expeditionwarserver.world.WorldExpeditionAllianceManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionBattleManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMapManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWar;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWarManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class ExpeditionViewService {

    public static ExpeditionViewService instance = new ExpeditionViewService();

    public ViewUserSimple createSimplestUserInfoView(long userId) {
        if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER || userId == UserInfo.ADMIN_USER) {
            return null;
        }
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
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
        if (user.hasAlliance()) {
            WorldExpeditionAlliance alliance = WorldExpeditionAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            message.allianceId = alliance.getId();
            message.allianceShortName = alliance.getShortName();
        } else {
            message.allianceId = 0L;
        }
        message.battlePet = ExpeditionPetService.instance.getPetBattleInfo(user.getId());
        return message;
    }

    public ViewUserSimple createBattleUserView(long userId, CityBattleRole cityBattleRole, Long fighterId,List<Integer> itemGids) {
        ViewUserSimple viewUserSimple = createBattleUserView(userId, cityBattleRole);
        Map<Integer, Integer> battleTech = GameUtility.convertIntListToMap(viewUserSimple.battleTechs);
        battleTech = GameUtility.add(battleTech, ExpeditionFighterService.instance.getFighterEffects(userId, fighterId));
        viewUserSimple.battleTechs = GameUtility.convertMapToIntList(battleTech);
        viewUserSimple.fighterBattleInfo = ExpeditionFighterService.instance.getFighterSkillEffect(userId, fighterId, GameEnums.FighterSkillType.active);
        viewUserSimple.fighterAdvanceLevel = ExpeditionFighterService.instance.getFighterAdvanceLevel(userId, fighterId);
        viewUserSimple.fighterSkinGid = ExpeditionFighterService.instance.getFighterSkinGid(userId, fighterId);
        if(itemGids != null && itemGids.size() > 0) {
        	if(itemGids.get(0) > 0) {
        		viewUserSimple.expeditionItems = itemGids;
        	}
        }
        return viewUserSimple;
    }

    public ViewUserSimple createBattleUserView(long userId, CityBattleRole cityBattleRole) {
        if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER || userId == UserInfo.ADMIN_USER) {
            return null;
        }
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        if (user == null)
            return null;
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(userId);
        if(city == null)
        	return null;
        ViewUserSimple userView = new ViewUserSimple();
        userView.id = user.getId();
        userView.icon = user.getSystemIcon();
        userView.customIcon = user.getCustomIcon();
        userView.level = user.getUserLevel();
        userView.name = user.getName();
        if (user.hasAlliance()) {
            WorldExpeditionAlliance alliance = WorldExpeditionAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            userView.allianceShortName = alliance.getShortName();
        }
        userView.armySourceId = user.getBattleArmySourceId();
        userView.x = ExpeditionMapNode.idToX(ExpeditionCityNodeService.instance.getCityNode(user.getId()));
        userView.y = ExpeditionMapNode.idToY(ExpeditionCityNodeService.instance.getCityNode(user.getId()));
        if(cityBattleRole == CityBattleRole.attacker) {
        	userView.battleTechs = ExpeditionBattleService.instance.getAttackOtherCityBattleEffects(userId);
        }else if(cityBattleRole == CityBattleRole.defenceSelf) {
        	userView.battleTechs = ExpeditionBattleService.instance.getDefenceSelfCityBattleEffects(userId);
        }else {
        	userView.battleTechs = ExpeditionBattleService.instance.getBattleEffects(userId);
        }
        userView.battlePet = ExpeditionPetService.instance.getPetBattleInfo(userId);
        userView.battleWarriorMagicSkills = user.getMagics();
        userView.titanBattleInfo = ExpeditionTitanService.instance.getTitanBattleInfo(userId);
        userView.titanSkinInfo = ExpeditionTitanService.instance.getTitanSkinBattleInfo(userId);
        userView.armamentSkillBattleInfo = user.getArmamentBattleInfo();
        
        
        List<ExpeditionWarBuff> userBuffs = ExpeditionBuffService.instance.findBuffs(city.getWarId(), userId);
		List<Integer> buffs = Lists.newArrayList();
    	for(ExpeditionWarBuff buff : userBuffs) {
    		int buffGid = buff.getGid();
    		if(buffGid != GlobalType.itemEWAttackScore.id()) {
    			continue;
    		}
    		ExpeditionWarItemConf itemConf = ConfigManager.getInstance().getExpeditionItemConfMap().get(buffGid);
    		if(itemConf != null) {
    			userView.battleTechs = GameUtility.add(userView.battleTechs, itemConf.getEffect());
    		}
    		buffs.add(buffGid);
    		LoggerService.debug("createBattleUserView user:{},buff:{},count:{}",userView.id,buff.getId(),buff.getCount());
    	}
    	if(user.hasAlliance()) {
    		ExpeditionWarPrepareAllianceBuff allianceBuff = ExpeditionService.instance.getExpeditionWarPrepareAllianceBuff(user.getAllianceId(), city.getWarId());
    		if(allianceBuff != null) {
    			userView.battleTechs = GameUtility.add(userView.battleTechs, allianceBuff.getBuff());
    			LoggerService.debug("createBattleUserView allianceBuff alli:{} user:{},buff:{}",user.getAllianceId(),userView.id,allianceBuff.getBuff());
    		}
    		
    		ExpeditionWarPrepareAllianceSkill skill = ExpeditionService.instance.getExpeditionWarPrepareAllianceSkill(user.getAllianceId(), city.getWarId(), GlobalType.ewAllianceSkill.id());
    		if(skill != null) {
    			userView.battleTechs = GameUtility.add(userView.battleTechs, skill.getSkillBuff());
    			buffs.add(GlobalType.ewAllianceSkill.id());
    		}
    	}
    	userView.expeditionBattleBuffs = buffs;
        return userView;
    }

    public ViewUserSimple createSimpleUserInfoView(long userId) {
        ViewUserSimple message = createSimplestUserInfoView(userId);
        if (message != null) {
            WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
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
            WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
            message.language = user.getLanguage().id();
            if (user.hasAlliance()) {
                WorldExpeditionAlliance alliance = WorldExpeditionAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                message.allianceRank = user.getAllianceRank();
                message.allianceFullName = alliance.getName();
                message.allianceFlag = alliance.getAllianceCustomFlagStr();
            }
        }
        return message;
    }

    public ViewArmy createArmyViewById(long userid) {
        ViewArmy message = new ViewArmy();
        Map<Integer, Integer> soldiers = ExpeditionArmyService.instance.getUserArmySoldiers(userid);
        Map<Integer, Integer> woundeds = ExpeditionArmyService.instance.getUserArmyWoundeds(userid);
        message.soldiers = GameUtility.convertMapToIntList(soldiers);
        message.wounded = GameUtility.convertMapToIntList(woundeds);
        return message;
    }

    public List<ViewTroop> createAllTroopView(long uid, long warId) {
        List<ExpeditionWarTroop> list = ExpeditionTroopService.instance.getTroopInfoList(uid);
        ExpeditionUserInfo userInfo = ExpeditionService.instance.findExpeditionUser(uid);
        ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(ExpeditionCityNodeService.instance.getCityNode(userInfo.getId()));
        if (toNode.getDefendTroops() != null) {
            List<ExpeditionWarTroop> reinforce = ExpeditionTroopService.instance.getReinforcingTroops(toNode);
            for (ExpeditionWarTroop t : reinforce) {
                if (t.getUserId() != uid)
                    continue; // 别人驻防的部队,在玩家登录时,不会下发给玩家自己
                list.addAll(reinforce);
            }
        }
        List<ViewTroop> result = new ArrayList<ViewTroop>();
        for (ExpeditionWarTroop troop : list) {
            result.add(createTroopView(troop));
        }
        return result;
    }

    public ViewTroop createTroopView(ExpeditionWarTroop troopInfo) {
        ViewTroop troopMessage = new ViewTroop();
        buildTroopView(troopInfo, troopMessage);
        return troopMessage;
    }

    public ViewRallyTroop createRallyTroopView(ExpeditionWarTroop troopInfo) {
        ViewRallyTroop troopMessage = new ViewRallyTroop();
        buildTroopView(troopInfo, troopMessage);
        return troopMessage;
    }

    public ViewWatcher createWatcherView(long watcherId, ExpeditionWarTroop troopInfo) {
        if (ExpeditionBattleService.instance.isEnemy(watcherId, troopInfo.getUserId())) {
            return createWatcherViewEnemy(watcherId, troopInfo);
        }
        return createWatcherViewFriend(watcherId, troopInfo);
    }

    private ViewWatcher createWatcherViewEnemy(long watcherId, ExpeditionWarTroop troopInfo) {
        ViewWatcher troopMessage = new ViewWatcher();
        troopMessage.id = troopInfo.getId();

        WorldExpeditionUser worldUser = WorldExpeditionUserManager.getInstance().getUserRead(troopInfo.getUserId());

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
            ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
            troopMessage.fromX = fromNode.x();
            troopMessage.fromY = fromNode.y();
        }

        ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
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

//        if (ExpeditionPetService.instance.soldiersConstainsPet(troopInfo.getSoldiers())) {
//            if (towerLevel >= 20) {// 20.向己方行军的神兽等级与进阶情况
//                List<Integer> list = ExpeditionPetService.instance.getSpyPetList(troopInfo.getUserId());
//                if (list.size() > 0) {
//                    troopMessage.pet = list;
//                    troopMessage.petName = ExpeditionPetService.instance.getSpyPetName(troopInfo.getUserId());
//                }
//            }
//            if (towerLevel >= 27) {// 27.向己方行军中神兽等级与技能情况
//                List<Integer> list = ExpeditionPetService.instance.getSpyPetSkillList(troopInfo.getUserId());
//                if (list.size() > 0)
//                    troopMessage.petSkills = list;
//            }
//        }
//        if (towerLevel >= 28) { // 28.向己方行军部队的神器信息
//            if (worldUser.getArtifacts().size() > 0)
//                troopMessage.artifacts = worldUser.getArtifacts();
//            troopMessage.statues = StatueConfManager.toList(worldUser.getStatues());
//        }
//        if (towerLevel >= 29) { // 29.向己方行军的纹章装备情况与等级
//            if (worldUser.getBadgeTechs().size() > 0)
//                troopMessage.badgeBuffs = worldUser.getBadgeTechs();
//            if (worldUser.getExcellentEquips().size() > 0)
//                troopMessage.excellentEquips = worldUser.getExcellentEquips();
//        }
//
//        if (towerLevel >= 32) {
//            if (worldUser.getMagics().size() > 0) {
//                troopMessage.warriorMagics = worldUser.getMagics();
//            }
//        }

        if (troopInfo.isRallyTroop()) {
            troopMessage.leaderTroopId = troopInfo.getLeaderRallyTroopId();
        }
        return troopMessage;
    }

    private ViewWatcher createWatcherViewFriend(long watcherId, ExpeditionWarTroop troopInfo) {
        ViewWatcher troopMessage = new ViewWatcher();
        troopMessage.id = troopInfo.getId();

        WorldExpeditionUser wu = WorldExpeditionUserManager.getInstance().getUserRead(troopInfo.getUserId());
        troopMessage.fromUser = createSimplestUserInfoView(troopInfo.getUserId());
        troopMessage.fromUser.cityLevel = wu.getCityLevel();

        troopMessage.marchType = troopInfo.getMarchType().id();
        troopMessage.troopStatus = troopInfo.getStatus().id();

        troopMessage.timeleft = troopInfo.getTimeLeft() / 1000;
        troopMessage.totalTime = troopInfo.getTotalTime() / 1000;

        ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        troopMessage.fromX = fromNode.x();
        troopMessage.fromY = fromNode.y();

        ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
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

        if (ExpeditionPetService.instance.soldiersConstainsPet(troopInfo.getSoldiers())) {
            List<Integer> petlist = ExpeditionPetService.instance.getSpyPetList(troopInfo.getUserId());
            if (petlist.size() > 0) {
                troopMessage.pet = petlist;
                troopMessage.petName = ExpeditionPetService.instance.getSpyPetName(troopInfo.getUserId());
            }
            List<Integer> petskilllist = ExpeditionPetService.instance.getSpyPetSkillList(troopInfo.getUserId());
            if (petskilllist.size() > 0)
                troopMessage.petSkills = petskilllist;
        }
        if (wu.getBadgeTechs().size() > 0) {
            troopMessage.badgeBuffs = wu.getBadgeTechs();
        }

        return troopMessage;
    }

    private void buildTroopView(ExpeditionWarTroop troopInfo, ViewTroop troopMessage) {
        troopMessage.fromUser = createSimplestUserInfoView(troopInfo.getUserId());
//        if (ExpeditionPetService.instance.soldiersConstainsPet(troopInfo.getSoldiers())) {
//            WorldExpeditionUser troopUser = WorldExpeditionUserManager.getInstance().getUserRead(troopInfo.getUserId());
//            if (troopUser != null && !Strings.isNullOrEmpty(troopUser.getPetName())) {
//                troopMessage.fromUser.battlePetName = troopUser.getPetName();
//            }
//        }
        ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        if (toNode.getUserId() != UserInfo.NO_USER && toNode.getUserId() != UserInfo.NPC_USER) {
            troopMessage.toUser = createSimplestUserInfoView(toNode.getUserId());
        }
        troopMessage.fromX = ExpeditionMapNode.idToX(troopInfo.getFromNodeId());
        troopMessage.fromY = ExpeditionMapNode.idToY(troopInfo.getFromNodeId());
        troopMessage.toX = ExpeditionMapNode.idToX(troopInfo.getToNodeId());
        troopMessage.toY = ExpeditionMapNode.idToY(troopInfo.getToNodeId());
        if (!toNode.isEmpty()) {
            troopMessage.targetNodeGid = toNode.getGid();
        }
        troopMessage.id = troopInfo.getId();
        troopMessage.marchType = troopInfo.getMarchType().id();
        if (troopInfo.isRallyPartnerInRallyMarching()) {
            troopMessage.status = TroopStatus.rallying.id(); // 不这么处理，客户端不会把参与集结的那个对列给隐藏
        } else {
            troopMessage.status = troopInfo.getStatus().id();
        }
        troopMessage.timeleft = troopInfo.getTimeLeft() / 1000;
        troopMessage.totalTime = troopInfo.getTotalTime() / 1000;
        troopMessage.withdraw = ExpeditionTroopService.instance.isWithdraw(troopInfo);
        troopMessage.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());
        troopMessage.fighterId = troopInfo.getFighterId();
        troopMessage.power = (long) troopInfo.getPower();
        troopMessage.resource = GameUtility.convertMapToIntList(troopInfo.getResources());
        troopMessage.scene = TroopScene.ExpeditionWar.id();
        if ((troopInfo.isRallyPartner() || troopInfo.isRallyLeader()) && !troopMessage.withdraw) {
            troopMessage.leaderTroopId = troopInfo.getLeaderRallyTroopId();
        }
    }

    public ViewMapCity createMapCityView(WorldExpeditionUser user) {
        ViewMapCity data = new ViewMapCity();
        data.id = user.getId();
        data.name = user.getName();
        data.level = user.getCityLevel();
        data.allianceId = user.getAllianceId();
        if (user.hasAlliance()) {
            WorldExpeditionAlliance alliance = WorldExpeditionAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            data.allianceId = alliance.getId();
            data.allianceShortName = alliance.getShortName();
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
        WorldExpeditionUser city = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        if (city != null) {
            data.id = troopId;
            data.city = createMapCityView(city);
            data.x = ExpeditionMapNode.idToX(nodeId);
            data.y = ExpeditionMapNode.idToY(nodeId);
        }
        return data;
    }

    public ViewMapMarchTroop createMarchingTroopView(ExpeditionMarchingTroop troop) {
        WorldExpeditionUser troopUser = WorldExpeditionUserManager.getInstance().getUserRead(troop.getUserId());
        ViewMapMarchTroop data = new ViewMapMarchTroop();
        data.id = troop.getId();
        data.totalTime = (int) (troop.getMarchTime() / 1000);
        data.timeleft = ((int) (troop.getEndMarchTime() - Time.nowLong()) / 1000);
        if (troop.isUpdateForSpeedUp()) {
            data.isSpeedup = 1;
        } else {
            // data.city = createMapCityView(troopUser);
            data.city = createMapCityViewByTroop(troop, troopUser);
            data.toX = ExpeditionMapNode.idToX(troop.getTo());
            data.toY = ExpeditionMapNode.idToY(troop.getTo());
            data.fromX = ExpeditionMapNode.idToX(troop.getFrom());
            data.fromY = ExpeditionMapNode.idToY(troop.getFrom());
            data.marchingType = troop.getMarchType();
            data.fighterAdvanceLevel = troop.getFighterAdvanceLevel();
            data.fighterSkinGid = troop.getFighterSkinGid();
            if(troop.getMarchType() != MarchType.spy){
            	data.formationData = troop.getFormationData();
                data.power = troop.getPower();
            }
            data.withdraw = troop.isWithdrawing();
            data.blackLandIntersection = troop.getBlacklandIntersectPoints();
            ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.getFrom());
            if (fromNode != null) {
                long fromUserId = fromNode.getUserId();
                if (fromUserId != UserInfo.NO_USER && fromUserId != UserInfo.NPC_USER) {
                    WorldExpeditionUser fromUser = WorldExpeditionUserManager.getInstance().getUserRead(fromUserId);
                    if (fromUser.hasAlliance()) {
                        data.fromAllianceId = fromUser.getAllianceId();
                    } else {
                        data.fromUserId = fromUserId;
                    }
                }

                data.fromNodeType = fromNode.getTypeId();
            }

            ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.getTo());
            if (toNode != null) {
                long toUserId = toNode.getUserId();
                if (toUserId != UserInfo.NO_USER && toUserId != UserInfo.NPC_USER) {
                    WorldExpeditionUser toUser = WorldExpeditionUserManager.getInstance().getUserRead(toUserId);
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

    private ViewMapCity createMapCityViewByTroop(ExpeditionMarchingTroop troop, WorldExpeditionUser user) {
        return createMapCityView(user);
    }

    public RPCEWSyncMapData.Response createUpdateTroopMessage(ExpeditionMarchingTroop troop) {
        RPCEWSyncMapData.Response response = new RPCEWSyncMapData.Response();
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

    public RPCEWSyncMapData.Response createMapNodeMessage(ExpeditionMapNode node) {
        RPCEWSyncMapData.Response response = new RPCEWSyncMapData.Response();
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

    public ViewMapNode createRemoveMapNodeView(ExpeditionMapNode node) {
        ViewMapNode data = new ViewMapNode();
        data.x = node.x();
        data.y = node.y();
        data.id = node.getViewId();
        data.type = null;
        return data;
    }

    public RPCEWSyncMapData.Response createRemoveMapNodeMessage(ExpeditionMapNode node) {
        RPCEWSyncMapData.Response response = new RPCEWSyncMapData.Response();
        ViewMapData mapData = new ViewMapData();
        response.mapData = mapData;
        ViewMapNode data = createRemoveMapNodeView(node);
        mapData.getNodes().add(data);
        mapData.additive = true;
        fillResponseMessage(response);
        return response;
    }

    public RPCEWSyncMapData.Response createRemoveTroopMessage(ExpeditionMarchingTroop troop) {
        RPCEWSyncMapData.Response response = new RPCEWSyncMapData.Response();
        ViewMapData mapData = new ViewMapData();
        response.mapData = mapData;
        mapData.getRemovedTroopIds().add(troop.getId());
        mapData.additive = true;
        fillResponseMessage(response);
        return response;
    }

    public ViewMapData createViewportMapData(long viewportNodeId, long warId) {
        List<ExpeditionMarchingTroop> troops = WorldExpeditionMapManager.instance.findTroopInViewport(viewportNodeId, warId);
        List<ExpeditionMapNode> nodes = WorldExpeditionMapManager.instance.findValidMapNodeInViewport(viewportNodeId, warId);
        ViewMapData mapData = new ViewMapData();
        for (ExpeditionMarchingTroop troop : troops) {
            if (Time.nowLong() - troop.getEndMarchTime() > 300000) {
                ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troop.getId());
                if (troopInfo == null) {
                    LoggerService.debug("found invalid marching troop {}", troop.getId());
                    continue;
                }
            }
            mapData.getTroops().add(createMarchingTroopView(troop));
        }
        for (ExpeditionMapNode node : nodes) {
            ViewMapNode viewNode = createMapNodeView(node);
            if (viewNode != null)
                mapData.getNodes().add(viewNode);
        }
        mapData.additive = false;
        Rect rect = WorldExpeditionMapManager.instance.getViewportRect(viewportNodeId);
        mapData.x = (int) rect.left;
        mapData.y = (int) rect.top;
        mapData.width = (int) (rect.right - rect.left);
        mapData.height = (int) (rect.bottom - rect.top);
        return mapData;
    }

    public ViewMapCity createAllianceBuildingView(WorldExpeditionAlliance alliance) {
        ViewMapCity ret = new ViewMapCity();
        ret.allianceId = alliance.getId();
        ret.allianceShortName = alliance.getShortName();
        return ret;
    }

    public ViewMapNode createMapNodeView(ExpeditionMapNode node) {
        if (node.isBlock()) {
            return null;
        }
        WorldExpeditionWar currentWar = WorldExpeditionWarManager.getInstance().getWarRead(node.getWarId());
        if (currentWar == null) {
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
                    WorldExpeditionUser city = WorldExpeditionUserManager.getInstance().getUserRead(node.getUserId());
                    if (city.getCityNodeId() != node.getId()) {
                        LoggerService.debug("found error city node, node {} user {} user city node {}", node.getId(), city.getId(), city.getCityNodeId());
                        return null;
                    }
                    ExpeditionCityNode cityNode = (ExpeditionCityNode) node;
                    data.city = createMapCityView(city);
                    data.level = cityNode.getLevel();
                    if (((ExpeditionCityNode) node).isBurning()) {
                        data.burning = true;
                    }
                    data.expireTime = cityNode.getExpireLeftTime();
                    data.cityEffect = city.getCityEffect();
                    data.cityDecorationEffect = city.getCityDecorationEffect();
                    data.titleEffect = city.getTitleEffect();
                    break;
                case mapExpeditionBaseTower:
                case mapExpeditionWatchTower:
                case mapExpeditionBuffTower:
                    if (!node.getDefendTroops().isEmpty()) {
                        data.defenceTroops = Lists.newArrayList();
                        data.defenceTroops.add(createDefenceTroopView(node.getFirstDefenceTroop(), node.getFirstDefenceUser(), node.getId()));
                    }
                    break;
                case mapExpeditionMine:
                	if (!node.getDefendTroops().isEmpty()) {
                        data.defenceTroops = Lists.newArrayList();
                        data.defenceTroops.add(createDefenceTroopView(node.getFirstDefenceTroop(), node.getFirstDefenceUser(), node.getId()));
                    }
                	ExpeditionMineNode mineNode = (ExpeditionMineNode) node;
                	data.expireTime = mineNode.getExpireLeftTime();
                	break;
                default:
                    break;
                }
                if (!node.getWaitingAttackTroops().isEmpty()) {
                    data.waitingAttackUsers = new ArrayList<ViewUserSimple>();
                    for (Entry<Long, Long> entry : node.getWaitingAttackTroops().entrySet()) {
                        ViewUserSimple userView = ExpeditionViewService.instance.createSimplestUserInfoView(entry.getValue());
                        data.waitingAttackUsers.add(userView);
                    }
                }
                if (node.isInBattle()) {
                    ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(node.getWarId()).getBattleRead(node.getBattleId());
                    if (battle != null && !battle.isQuickFight()) {
                        data.inBattle = true;
                        data.battleId = battle.getId();
                    }
                }
            }

            data.fog = node.hasFog();
            data.shield = node.hasProtect();
            data.inAlliBattle = false;
            data.towerBuffs = node.getNodeBuffs(currentWar.getWarStatus());
            data.expireTime = node.getExpireLeftTime();
            return data;
        } catch (Exception e) {
            LoggerService.error("createMapNodeView error, node {} type {}", node.getId(), node.getType());
            LoggerService.debug("createMapNodeView error, node " + node.getId() + " type " + node.getType(), e);
            return null;
        }
    }

    public RPCAddMarchingTroop.Response createAddMarchingTroopMessage(BattleTroopData troopData, ExpeditionMapNode mapNode) {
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

    public RPCRetreatBattle.Response createRetreatBattleMessage(BattleRetreatUser data, ExpeditionMapNode mapNode) {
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

    public List<ViewReinforceTroop> createAllReinforceToopMessage(List<ExpeditionWarTroop> troops) {
        List<ViewReinforceTroop> result = new ArrayList<ViewReinforceTroop>();
        for (ExpeditionWarTroop troop : troops) {
            ExpeditionUserInfo frieds = ExpeditionService.instance.findExpeditionUser(troop.getUserId());
            result.add(createReinforceTroopMessage(troop.getId(), troop.getUserId(), frieds.getName(), troop.getSoldiers()));
        }
        return result;
    }

    public ViewAlliance createAllianceSimplestView(WorldExpeditionAlliance alliance) {
        ViewAlliance view = new ViewAlliance();
        view.id = alliance.getId();
        view.name = alliance.getName();
        view.shortName = alliance.getShortName();
        view.flag = alliance.getAllianceCustomFlagStr();
        return view;
    }

    public ViewAlliance createAllianceSimpleView(WorldExpeditionAlliance alliance) {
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
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        userView.power = user.getPower();
        userView.lastOnlineTime = (int) (Time.nowLong() / 1000 - user.getLastSyncTime());
        userView.allianceRank = user.getAllianceRank();
        return userView;
    }

    public List<ViewRallyTroop> createAllRallyTroopView(long uid) {
        List<ExpeditionWarTroop> list = ExpeditionTroopService.instance.getTroopInfoList(uid);
        List<ViewRallyTroop> ret = new ArrayList<ViewRallyTroop>();
        for (ExpeditionWarTroop troopInfo : list) {
            if (troopInfo.isRallyPartnerInWaiting() || troopInfo.isRallyPartnerInRallyMarching() || troopInfo.isRallyPartnerInBattle()) {
                ExpeditionWarTroop leaderTroop = ExpeditionRallyService.instance.getLeaderTroop(troopInfo);
                if (leaderTroop != null) {
                    ret.add(createRallyTroopView(leaderTroop));
                }
            }
        }
        return ret;
    }

    public RPCEWVoid.Response createReinforceSoldierLimitErrorResponse(ExpeditionUserInfo user) {
        RPCEWVoid.Response response = new RPCEWVoid.Response();
        response.success = false;
        response.error = RPCErrorType.ErrorReinforceSoldierLimit.id();
        return response;
    }

    public List<ViewSkill> createViewSkills(long userId) {
        List<ViewSkill> ret = Lists.newArrayList();
        return ret;
    }

    public ViewMapData createViewportMapThumbnail(WorldExpeditionUser user, List<Integer> viewIndexes) {
        int length = 10;
        List<ExpeditionMapNode> nodes = new ArrayList<>();
        for (int viewIndex : viewIndexes) {
            int indexX = viewIndex % 100;
            int indexY = viewIndex / 100;
            int left = Math.max(indexX * length, 0);
            int bottom = Math.max(indexY * length, 0);
            int right = left + length;
            int top = bottom + length;
            LoggerService.debug("ew user {} createViewportMapThumbnail {} rect [{}, {}, {}, {}]", user.getId(), viewIndex, left, bottom, right, top);
            if (right > WorldExpeditionMapManager.instance.getMapWidth() || top > WorldExpeditionMapManager.instance.getMapHeight()) {
                continue;
            }
            LoggerService.debug("ew user {} createViewportMapThumbnail 2 {}", user.getId(), viewIndex);
            for (int x = left; x < right; x++) {
                for (int y = bottom; y < top; y++) {
                    ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(user.getJoinWarId()).getMapNodeRead(ExpeditionMapNode.toId(x, y));
                    if (!node.isBlock() && !node.isEmpty() && !nodes.contains(node)) {
                        nodes.add(node);
                    }
                }
            }
        }
        ViewMapData mapData = new ViewMapData();
        LoggerService.debug("ew user {} createViewportMapThumbnail 3 nodes {}", user.getId(), nodes.size());
        for (ExpeditionMapNode node : nodes) {
            LoggerService.debug("ew user {} createViewportMapThumbnail 4 node {} {} user {} ({}, {})", user.getId(), node.getId(), node.getType(), node.getUserId(), ExpeditionMapNode.idToX(node.getId()), ExpeditionMapNode.idToY(node.getId()));
            Integer[] viewNode = createMapNodeThumbnail(user, node);
            if (viewNode == null) {
                continue;
            }
            if (node.isCity()) {
                mapData.getSimpleCities().addAll(Arrays.asList(viewNode));
            } else if (node.isExpeditionMine() || node.isExpeditionBaseTower() || node.isExpeditionBuffTower() || node.isExpeditionWatchTower()) {
                mapData.getMineNodes().addAll(Arrays.asList(viewNode));
            }
        }
        LoggerService.debug("ew user {} createViewportMapThumbnail 5 mapData {}", user.getId(), mapData.toString());
        return mapData;
    }

    public Integer[] createMapNodeThumbnail(WorldExpeditionUser user, ExpeditionMapNode node) {
        if (node.isBlock()) {
            return null;
        }
        try {
            int ak = AK.encryptXY(node.x(), node.y());
            if (node.getType() == null) {
                return null;
            }
            switch (node.getType()) {
                case mapCity: {
                    WorldExpeditionUser city = WorldExpeditionUserManager.getInstance().getUserRead(node.getUserId());
                    if (city.getCityNodeId() != node.getId()) {
                        if (! node.isDeleted()) {
                            LoggerService.debug("ew user {} found error city node, node {} user {} user city node {}", user.getId(), node.getId(), city.getId(), city.getCityNodeId());
                        } else {
                            LoggerService.debug("ew user {} found error city node, node {} user {} user city node {}, city node is deleting", user.getId(), node.getId(), city.getId(), city.getCityNodeId());
                        }
                        return null;
                    }
                    int level = node.getLevel();
                    int allianceRelation = 0;
                    if (user != null) {
                        if (node.getUserId() == user.getId()) {
                            allianceRelation = 1;
                        } else if (user.hasAlliance() && user.getAllianceId() == city.getAllianceId()) {
                            WorldExpeditionAlliance wa = WorldExpeditionAllianceManager.getInstance().getAllianceRead(city.getAllianceId());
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
                case mapExpeditionMine:
                case mapExpeditionBaseTower:
                case mapExpeditionWatchTower:
                case mapExpeditionBuffTower:{
                    ExpeditionMineNode mineNode = (ExpeditionMineNode) node;
                    int allianceRelation = 0;
                    if (user != null && mineNode.getUserId() > 0) {
                        WorldExpeditionUser nodeUser = WorldExpeditionUserManager.getInstance().getUserRead(mineNode.getUserId());
                        if (user.hasAlliance() && user.getAllianceId() == nodeUser.getAllianceId()) {
                            allianceRelation = 1;
                        } else if ((user.hasAlliance() && user.getAllianceId() != nodeUser.getAllianceId())) {
                            allianceRelation = 2;
                        }
                    }
                    int view = (ak << 2) | allianceRelation;
                    return new Integer[] { view };
                }
                default: {
                    return null;
                }
            }
        } catch (Exception e) {
            LoggerService.error("ew user {} createMapNodeThumbnail error, node {} type {}", user.getId(), node.getId(), node.getType());
            LoggerService.debug("ew user " + user.getId() + " createMapNodeThumbnail error, node " + node.getId() + " type " + node.getType(), e);
            return null;
        }
    }
}
