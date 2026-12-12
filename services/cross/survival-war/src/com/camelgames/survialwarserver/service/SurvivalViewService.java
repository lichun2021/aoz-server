package com.camelgames.survialwarserver.service;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.CityBattleRole;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopScene;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.mail.SpyActiveMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.IntervalConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarDomainNodeConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarItemConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarMonsterConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarNodeLevelConfig;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAddMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendQuickFightBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWVoid;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewArmy;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapCity;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapDefenceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRallyTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReinforceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapMarchTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapNode;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.survialwarserver.bean.SurvivalWarBuff;
import com.camelgames.survialwarserver.bean.SurvivalWarNodeMonster;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.service.battle.SurvivalBattleService;
import com.camelgames.survialwarserver.world.SurvivalBattle;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
import com.camelgames.survialwarserver.world.SurvivalMarchingTroop;
import com.camelgames.survialwarserver.world.WorldSurvivalAlliance;
import com.camelgames.survialwarserver.world.WorldSurvivalAllianceManager;
import com.camelgames.survialwarserver.world.WorldSurvivalBattleManager;
import com.camelgames.survialwarserver.world.WorldSurvivalMapManager;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.camelgames.survialwarserver.world.WorldSurvivalWar;
import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

public class SurvivalViewService {
    public static SurvivalViewService instance = new SurvivalViewService();

    public ViewUserSimple createSimplestUserInfoView(long userId) {
        return createSimplestUserInfoView(userId, false);
    }

    public ViewUserSimple createSimplestUserInfoView(long userId, boolean battleOptimize) {
        if (userId <= 0) {
            return null;
        }
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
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
            WorldSurvivalAlliance alliance = WorldSurvivalAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            message.allianceId = alliance.getId();
            message.allianceShortName = alliance.getShortName();
            message.swTerrScore = alliance.getTerriScoreList();
        } else {
            message.allianceId = 0L;
        }
        if (!battleOptimize) {
//            message.battlePet = SurvialPetService.instance.getPetBattleInfo(user.getId(), PetDisplay.First, false);
//            message.battlePet2 = SurvialPetService.instance.getPetBattleInfo(user.getId(), PetDisplay.Second, false);
//            message.battlePetSkin = SurvialPetService.instance.getSpyPetSkin(user.getId(), PetDisplay.First);
//            message.battlePetSkin2 = SurvialPetService.instance.getSpyPetSkin(user.getId(), PetDisplay.Second);
        }
        return message;
    }

    public ViewUserSimple createBattleUserView(long userId, CityBattleRole cityBattleRole, Long fighterId,SurvivalMapNode node,boolean isAttack,List<Integer> itemGids) {
        if (userId <= 0) {
        	SurvivalWarNodeMonster monster = SurvivalWarMapService.instance.findMonster(userId * -1);
            int gid = monster.getGid();
            SurvivalWarMonsterConfig conf = ConfigManager.getInstance().getSurvivalWarMonsterConfigMap().get(gid);
            if (conf == null) {
            	return null;
            }
            ViewUserSimple userView = new ViewUserSimple();
            userView.name = conf.getName();
            //节点怪也受buff影响
            List<SurvivalWarBuff> nodeBuffs = SurvivalBuffService.instance.findBuffs(node.getWarId(), node.getId());
    		Map<Integer, Integer> buffMap = Maps.newHashMap();
        	for(SurvivalWarBuff buff : nodeBuffs) {
        		int buffGid = buff.getGid();
        		if(buffGid != GlobalType.itemSurvivalNodeStrengthen.id() && buffGid != GlobalType.itemSurvivalNodeWeak.id()) {
        			continue;
        		}
        		int buffCount = buffMap.containsKey(buffGid) ? buffMap.get(buffGid) : 0;
        		buffCount += 1;
        		SurvivalWarItemConf itemConf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(buffGid);
        		buffCount = Math.min(buffCount, itemConf.getMaxBuffCount());
        		buffMap.put(buffGid, buffCount);
//        		LoggerService.debug("createBattleUserView user:{},buff:{},count:{}",userView.id,buff.getId(),buff.getCount());
        	}
        	userView.survivalNodeBuffs = GameUtility.convertMapToIntList(buffMap);
//        	LoggerService.debug("createBattleUserView user:{},buffMap:{},nodeBuffs:{}",userView.id,buffMap,nodeBuffs.size());
            return userView;
        }
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        if (user == null)
            return null;
        ViewUserSimple userView = new ViewUserSimple();
        userView.id = user.getId();
        userView.icon = user.getSystemIcon();
        userView.customIcon = user.getCustomIcon();
        userView.level = user.getUserLevel();
        userView.name = user.getName();
        Map<Integer, Integer> battleTech =user.getBuffs();
        userView.battleTechs = SurvivalBattleService.instance.getBattleEffects(userId);
        if (user.hasAlliance()) {
            WorldSurvivalAlliance alliance = WorldSurvivalAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            userView.allianceShortName = alliance.getShortName();
            userView.swTerrScore = alliance.getTerriScoreList();
        }
        userView.armySourceId = user.getBattleArmySourceId();
        battleTech = GameUtility.add(battleTech, SurvivalFighterService.instance.getFighterEffects(userId, fighterId));
        
        userView.battleTechs = GameUtility.convertMapToIntList(battleTech);
        userView.titanBattleInfo = SurvivalTitanService.instance.getTitanBattleInfo(userId);
        userView.titanSkinInfo = SurvivalTitanService.instance.getTitanSkinBattleInfo(userId);
        userView.fighterBattleInfo = SurvivalFighterService.instance.getFighterSkillEffect(userId, fighterId, GameEnums.FighterSkillType.active);
        userView.fighterAdvanceLevel = SurvivalFighterService.instance.getFighterAdvanceLevel(userId, fighterId);
        userView.fighterSkinGid = SurvivalFighterService.instance.getFighterSkinGid(userId, fighterId);
        if(!isAttack) {
        	List<SurvivalWarBuff> nodeBuffs = SurvivalBuffService.instance.findBuffs(node.getWarId(), node.getId());
    		Map<Integer, Integer> buffMap = Maps.newHashMap();
        	for(SurvivalWarBuff buff : nodeBuffs) {
        		int buffGid = buff.getGid();
        		if(buffGid != GlobalType.itemSurvivalNodeStrengthen.id() && buffGid != GlobalType.itemSurvivalNodeWeak.id()) {
        			continue;
        		}
        		int buffCount = buffMap.containsKey(buffGid) ? buffMap.get(buffGid) : 0;
        		buffCount += 1;
        		SurvivalWarItemConf conf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(buffGid);
        		buffCount = Math.min(buffCount, conf.getMaxBuffCount());
        		buffMap.put(buffGid, buffCount);
//        		LoggerService.debug("createBattleUserView user:{},buff:{},count:{}",userView.id,buff.getId(),buff.getCount());
        	}
        	userView.survivalNodeBuffs = GameUtility.convertMapToIntList(buffMap);
//        	LoggerService.debug("createBattleUserView user:{},buffMap:{},nodeBuffs:{}",userView.id,buffMap,nodeBuffs.size());
        }
        if(itemGids != null && itemGids.size() > 0) {
        	if(itemGids.get(0) > 0) {
        		userView.survivalItems = itemGids;
        	}
        }
        WorldSurvivalWar worldSurvivalWar = WorldSurvivalWarManager.getInstance().getWarRead(node.getWarId());
        if(worldSurvivalWar != null) {
        	long baseNodeId = worldSurvivalWar.getAllianceBaseNodeId(user.getAllianceId());
        	SurvivalWarDomainNodeConfig domainNodeConfig = ConfigManager.getInstance().getSurvivalWarDomainNodeConfigMap().get(baseNodeId);
        	SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
        	if(domainNodeConfig.getDomainIds().contains(node.getId())) {
        		if(userView.survivalSpecialEffect == null) {
        			userView.survivalSpecialEffect = new ArrayList<>();
        		}
        		userView.survivalSpecialEffect.addAll(constantConf.getDomainEffects());
        	}
//        	LoggerService.debug("createBattleUserView specialEff user:{},baseNodeId:{},fightNode:{},",user.getId(),baseNodeId,node.getId());
        }
        return userView;
    }

    public ViewUserSimple createSimpleUserInfoView(long userId) {
        ViewUserSimple message = createSimplestUserInfoView(userId);
        if (message != null) {
            WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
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
            WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
            message.language = user.getLanguage().id();
            if (user.hasAlliance()) {
                WorldSurvivalAlliance alliance = WorldSurvivalAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                message.allianceRank = user.getAllianceRank();
                message.allianceFullName = alliance.getName();
                message.allianceFlag = alliance.getAllianceCustomFlagStr();
            }
        }
        return message;
    }

    public ViewArmy createArmyViewById(long userid) {
        ViewArmy message = new ViewArmy();
        //        Map<Integer, Integer> soldiers = RoyalArmyService.instance.getUserArmySoldiers(userid);
        //        Map<Integer, Integer> woundeds = RoyalArmyService.instance.getUserArmyWoundeds(userid);
        //        message.soldiers = GameUtility.convertMapToIntList(soldiers);
        //        message.wounded = GameUtility.convertMapToIntList(woundeds);
        return message;
    }

    public List<ViewTroop> createAllTroopView(long uid, long warId) {
        List<SurvivalWarTroop> list = SurvivalTroopService.instance.getTroopInfoList(uid);
//        SurvivalUserInfo userInfo = SurvivalService.instance.findSurvivalUser(uid);
        List<ViewTroop> result = new ArrayList<ViewTroop>();
        for (SurvivalWarTroop troop : list) {
            result.add(createTroopView(troop));
        }
        return result;
    }

    public ViewTroop createTroopView(SurvivalWarTroop troopInfo) {
        ViewTroop troopMessage = new ViewTroop();
        buildTroopView(troopInfo, troopMessage);
        return troopMessage;
    }

    public ViewRallyTroop createRallyTroopView(SurvivalWarTroop troopInfo) {
        ViewRallyTroop troopMessage = new ViewRallyTroop();
        buildTroopView(troopInfo, troopMessage);
        return troopMessage;
    }

    public ViewWatcher createWatcherView(long watcherId, SurvivalWarTroop troopInfo) {
        if (SurvivalBattleService.instance.isEnemy(watcherId, troopInfo.getUserId())) {
            return createWatcherViewEnemy(watcherId, troopInfo);
        }
        return createWatcherViewFriend(watcherId, troopInfo);
    }

    private ViewWatcher createWatcherViewEnemy(long watcherId, SurvivalWarTroop troopInfo) {
        ViewWatcher troopMessage = new ViewWatcher();
        troopMessage.id = troopInfo.getId();

        WorldSurvivalUser worldUser = WorldSurvivalUserManager.getInstance().getUserRead(troopInfo.getUserId());
        WorldSurvivalUser watcherWorldUser = WorldSurvivalUserManager.getInstance().getUserRead(watcherId);

        int towerLevel = watcherWorldUser.getTowerLevel() + 1;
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
            SurvivalMapNode fromNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
//            troopMessage.fromX = fromNode.x();
//            troopMessage.fromY = fromNode.y();
            troopMessage.fromSWNodeId = fromNode.getId();
        }

        SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        troopMessage.toNodeType = GlobalType.mapSurvivalNode.id();
        troopMessage.toSWNodeId = toNode.getId();
//        troopMessage.toX = toNode.x();
//        troopMessage.toY = toNode.y();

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

        //        if (RoyalPetService.instance.soldiersConstainsPet(troopInfo.getSoldiers())) {
        //            if (towerLevel >= 20) {// 20.向己方行军的神兽等级与进阶情况
        //                List<Integer> list = RoyalPetService.instance.getSpyPetList(troopInfo.getUserId());
        //                if (list.size() > 0) {
        //                    troopMessage.pet = list;
        //                    troopMessage.petName = RoyalPetService.instance.getSpyPetName(troopInfo.getUserId());
        //                }
        //            }
        //            if (towerLevel >= 27) {// 27.向己方行军中神兽等级与技能情况
        //                List<Integer> list = RoyalPetService.instance.getSpyPetSkillList(troopInfo.getUserId());
        //                if (list.size() > 0)
        //                    troopMessage.petSkills = list;
        //            }
        //        }
        if (troopInfo.isRallyTroop()) {
            troopMessage.leaderTroopId = troopInfo.getLeaderRallyTroopId();
        }
        return troopMessage;
    }

    private ViewWatcher createWatcherViewFriend(long watcherId, SurvivalWarTroop troopInfo) {
        ViewWatcher troopMessage = new ViewWatcher();
        troopMessage.id = troopInfo.getId();

        WorldSurvivalUser wu = WorldSurvivalUserManager.getInstance().getUserRead(troopInfo.getUserId());
        troopMessage.fromUser = createSimplestUserInfoView(troopInfo.getUserId());
        troopMessage.fromUser.cityLevel = wu.getCityLevel();

        troopMessage.marchType = troopInfo.getMarchType().id();
        troopMessage.troopStatus = troopInfo.getStatus().id();

        troopMessage.timeleft = troopInfo.getTimeLeft() / 1000;
        troopMessage.totalTime = troopInfo.getTotalTime() / 1000;

        SurvivalMapNode fromNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
//        troopMessage.fromX = fromNode.x();
//        troopMessage.fromY = fromNode.y();
        troopMessage.fromSWNodeId = fromNode.getId();

        SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        troopMessage.toNodeType = GlobalType.mapSurvivalNode.id();
//        troopMessage.toX = toNode.x();
//        troopMessage.toY = toNode.y();
        troopMessage.toSWNodeId = toNode.getId();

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

        //        if (RoyalPetService.instance.soldiersConstainsPet(troopInfo.getSoldiers())) {
        //            List<Integer> petlist = RoyalPetService.instance.getSpyPetList(troopInfo.getUserId());
        //            if (petlist.size() > 0) {
        //                troopMessage.pet = petlist;
        //                troopMessage.petName = RoyalPetService.instance.getSpyPetName(troopInfo.getUserId());
        //            }
        //            List<Integer> petskilllist = RoyalPetService.instance.getSpyPetSkillList(troopInfo.getUserId());
        //            if (petskilllist.size() > 0)
        //                troopMessage.petSkills = petskilllist;
        //        }
        //        if (wu.getBadgeTechs().size() > 0) {
        //            troopMessage.badgeBuffs = wu.getBadgeTechs();
        //        }

        //        troopMessage.statues = StatueConfManager.toList(wu.getStatues());
        return troopMessage;
    }

    private void buildTroopView(SurvivalWarTroop troopInfo, ViewTroop troopMessage) {
        troopMessage.fromUser = createSimplestUserInfoView(troopInfo.getUserId());
        SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        SurvivalMapNode fromNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        troopMessage.from = fromNode.getId();
        troopMessage.to = toNode.getId();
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
        troopMessage.withdraw = SurvivalTroopService.instance.isWithdraw(troopInfo);
        troopMessage.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());
        troopMessage.fighterId = troopInfo.getFighterId();
        troopMessage.power = (long) troopInfo.getPower();
        troopMessage.resource = GameUtility.convertMapToIntList(troopInfo.getResources());
        //TODO
        troopMessage.scene = TroopScene.SurvivalWar.id();
        if ((troopInfo.isRallyPartner() || troopInfo.isRallyLeader()) && !troopMessage.withdraw) {
            troopMessage.leaderTroopId = troopInfo.getLeaderRallyTroopId();
        }
//        if (troopInfo.getPathNodes() != null && troopInfo.getPathNodes().size() > 0) {
//            troopMessage.pathNodes = new ArrayList<Integer>();
//            for (int nodeId : troopInfo.getPathNodes()) {
//                troopMessage.pathNodes.add(SurvivalMapNode.idToX(nodeId));
//                troopMessage.pathNodes.add(SurvivalMapNode.idToY(nodeId));
//            }
//        }
    }

    public ViewMapCity createMapCityView(WorldSurvivalUser user) {
        ViewMapCity data = new ViewMapCity();
        data.id = user.getId();
        data.name = user.getName();
        data.level = user.getCityLevel();
        data.allianceId = user.getAllianceId();
        if (user.hasAlliance()) {
            WorldSurvivalAlliance alliance = WorldSurvivalAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            data.allianceId = alliance.getId();
            data.allianceShortName = alliance.getShortName();
        }
//        if (user.getWinNum() > 1) {
//            data.winNum = user.getWinNum();
//        }
        data.isOtherServer = user.getServerId();
        if (user.getKingdomMemberGid() > 0) {
            data.kingdomMemberGid = user.getKingdomMemberGid();
        }
//        if(user.getQueen() > 0) {
//            data.kingdomQueen = true;
//        }
//        if (user.getFireworkEffect() > 0) {
//            data.fireworkSkin = user.getFireworkEffect();
//        }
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
        WorldSurvivalUser city = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        if (city != null) {
            data.id = troopId;
            data.city = createMapCityView(city);
//            data.x = SurvivalMapNode.idToX(nodeId);
//            data.y = SurvivalMapNode.idToY(nodeId);
        }
        return data;
    }

    public ViewSWMapMarchTroop createMarchingTroopView(SurvivalMarchingTroop troop) {
        WorldSurvivalUser troopUser = WorldSurvivalUserManager.getInstance().getUserRead(troop.getUserId());
        ViewSWMapMarchTroop data = new ViewSWMapMarchTroop();
        data.id = troop.getId();
        data.totalTime = (int) (troop.getMarchTime() / 1000);
        data.timeleft = ((int) (troop.getEndMarchTime() - Time.nowLong()) / 1000);
        if (troop.isUpdateForSpeedUp()) {
            data.isSpeedup = 1;
        } else {
            data.from = troop.getFrom();
            data.to = troop.getTo();
            data.marchingType = troop.getMarchType();
            if(troop.getMarchType() != MarchType.spy){
                data.power = troop.getPower();
            }
            data.withdraw = troop.isWithdrawing();
            data.fromUserName = troopUser.getName();
            data.fromAllianceId = troopUser.getAllianceId();
            SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.getTo());
            if (toNode != null) {
                long toAllianceId = toNode.getAllianceId();
                if (toAllianceId != -1) {
                    data.toAllianceId = toAllianceId;
                }
            }
            if(troop.getItemGids() != null && troop.getItemGids().size() > 0) {
                data.itemGids = troop.getItemGids();
            }
        }

        return data;
    }

    private ViewMapCity createMapCityViewByTroop(SurvivalMarchingTroop troop, WorldSurvivalUser user) {
        return createMapCityView(user);
    }

    public RPCSWSyncMapData.Response createUpdateTroopMessage(SurvivalMarchingTroop troop) {
        RPCSWSyncMapData.Response response = new RPCSWSyncMapData.Response();
        ViewSWMapData mapData = new ViewSWMapData();
        response.mapData = mapData;
        mapData.getTroops().add(createMarchingTroopView(troop));
        fillResponseMessage(response);
        return response;
    }

    public void fillResponseMessage(ResponseMessage reponse) {
        reponse.success = true;
        reponse.sid = 0;
    }

    public RPCSWSyncMapData.Response createMapNodeMessage(long watchUserId, SurvivalMapNode node) {
        RPCSWSyncMapData.Response response = new RPCSWSyncMapData.Response();
        ViewSWMapData mapData = new ViewSWMapData();
        response.mapData = mapData;
        ViewSWMapNode viewNode = createMapNodeView(watchUserId, node);
        if (viewNode != null)
            mapData.getNodes().add(viewNode);
        fillResponseMessage(response);
        return response;
    }

    public ViewSWMapNode createRemoveMapNodeView(SurvivalMapNode node) {
        ViewSWMapNode data = new ViewSWMapNode();
        data.id = node.getViewId();
        return data;
    }

    public RPCSWSyncMapData.Response createRemoveMapNodeMessage(SurvivalMapNode node) {
        RPCSWSyncMapData.Response response = new RPCSWSyncMapData.Response();
        ViewSWMapData mapData = new ViewSWMapData();
        response.mapData = mapData;
        ViewSWMapNode data = createRemoveMapNodeView(node);
        mapData.getNodes().add(data);
        fillResponseMessage(response);
        return response;
    }

    public RPCSWSyncMapData.Response createRemoveTroopMessage(SurvivalMarchingTroop troop) {
        RPCSWSyncMapData.Response response = new RPCSWSyncMapData.Response();
        ViewSWMapData mapData = new ViewSWMapData();
        response.mapData = mapData;
        mapData.getRemovedTroopIds().add(troop.getId());
        fillResponseMessage(response);
        return response;
    }

    public ViewSWMapData createSmallMapData(long userId, long warId) {
        return createSmallMapData(userId, warId, true);
    }

    public ViewSWMapData createSmallMapData(long userId, long warId, boolean showRelated) {
        ViewSWMapData mapData = new ViewSWMapData();
        List<SurvivalMapNode> nodes = SurvivalMapNodeManager.getInstance(warId).getMapNodes().values().stream().collect(Collectors.toList());
        for (SurvivalMapNode node : nodes) {
            ViewSWMapNode viewNode = createMapNodeView(userId, node, showRelated);
            if (viewNode != null) {
                mapData.getNodes().add(viewNode);
            }
        }
        return mapData;
    }

    public ViewSWMapData createViewportMapData(long watcherUserId, long viewportNodeId, long warId) {
        List<SurvivalMarchingTroop> troops = WorldSurvivalMapManager.instance.findTroopInViewport(viewportNodeId, warId);
        List<SurvivalMapNode> nodes = WorldSurvivalMapManager.instance.findValidMapNodeInViewport(viewportNodeId, warId);
        ViewSWMapData mapData = new ViewSWMapData();
        for (SurvivalMarchingTroop troop : troops) {
            if (Time.nowLong() - troop.getEndMarchTime() > 300000) {
                SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troop.getId());
                if (troopInfo == null) {
                    LoggerService.debug("found invalid marching troop {}", troop.getId());
                    continue;
                }
            }
            mapData.getTroops().add(createMarchingTroopView(troop));
        }
        for (SurvivalMapNode node : nodes) {
            ViewSWMapNode viewNode = createMapNodeView(watcherUserId, node);
            if (viewNode != null) {
                mapData.getNodes().add(viewNode);
            }
        }
        mapData.nodeId = viewportNodeId;
        return mapData;
    }

    public ViewMapCity createAllianceBuildingView(WorldSurvivalAlliance alliance) {
        ViewMapCity ret = new ViewMapCity();
        ret.allianceId = alliance.getId();
        ret.allianceShortName = alliance.getShortName();
        return ret;
    }

    public ViewSWMapNode createMapNodeView(long watchUserId, SurvivalMapNode node) {
        return createMapNodeView(watchUserId, node, false);
    }

    public ViewSWMapNode createMapNodeView(long watchUserId, SurvivalMapNode node, boolean showRelated) {
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(watchUserId);
        try {
            ViewSWMapNode data = new ViewSWMapNode();
            data.id = node.getId();
            data.id = node.getViewId();
            data.level = node.getLevel();
            data.alliance = node.getAllianceId();
            if (node.isInBattle()) {
                SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(node.getWarId()).getBattleRead(node.getBattleId());
                if (battle != null && !battle.isQuickFight()) {
                    long attackUserId = battle.getFirstAttackerId();
                    WorldSurvivalUser attacker = WorldSurvivalUserManager.getInstance().getUserRead(attackUserId);
                    long defendUserId = battle.getFirstDefenderId();
                    WorldSurvivalUser defender = WorldSurvivalUserManager.getInstance().getUserRead(defendUserId);
                    boolean aib = (attacker != null && attacker.getAllianceId() == user.getAllianceId()) || (defender != null && defender.getAllianceId() == user.getAllianceId());
                    if (!showRelated) {
                        data.inBattle = true;
                        data.battleId = battle.getId();
                        data.allianceInBattle = aib;
                    } else {
                        if (aib) {
                            data.inBattle = true;
                            data.battleId = battle.getId();
                        }
                    }
                }
            }
            data.buffs = new ArrayList<>(); // TODO
            List<SurvivalWarBuff> buffs = SurvivalBuffService.instance.findBuffs(node.getWarId(), node.getId());
            for(SurvivalWarBuff buff : buffs) {
            	data.buffs.add(buff.getGid());
            	data.buffs.add(buff.getExpireTimeInt());
            }
            if (node.isSpyActive(user.getAllianceId()) || node.getAllianceId() == user.getAllianceId()) {
                 if (node.isSurvivalMonster()) {
                     SurvivalWarNodeLevelConfig conf = ConfigManager.getInstance().getSurvivalWarNodeLevelConfigMap().get(node.getLevel());
                     if (conf != null) {
                         data.defenders = conf.getSoldiers().size();
                     }
                 } else {
                     data.defenders = node.getDefendTroops().size();
                 }
            }
            if (node.isSpyActive(user.getAllianceId())) {
                data.spyTime = (int) (node.getSpyTime(user.getAllianceId()) / Time.Second);
            }
            data.hasDefend = node.hasDefencing(user.getId());

            if (watchUserId > 0) {
                addTroopCountInfo(watchUserId, node, data);
            }

            return data;
        } catch (Exception e) {
            LoggerService.error("createMapNodeView error, node {}", node.getId());
            LoggerService.debug("createMapNodeView error, node " + node.getId(), e);
            return null;
        }
    }

    private void addTroopCountInfo(long viewUserId, SurvivalMapNode node, ViewSWMapNode data) {
        Map<Long, Integer> troopCountMap = node.getTroopCountMap();
        if (troopCountMap != null) {
            WorldSurvivalUser viewUser = WorldSurvivalUserManager.getInstance().getUserRead(viewUserId);
            if (viewUser != null) {
                long id = viewUser.hasAlliance() ? viewUser.getAllianceId() : -viewUserId;
                long nodeOwnerId = node.getAllianceId();
                if (id == nodeOwnerId || troopCountMap.containsKey(id)) {
                    data.defenceMarchingCount = troopCountMap.get(nodeOwnerId);
                    int attackCount = 0;
                    for (Entry<Long, Integer> entry : troopCountMap.entrySet()) {
                        if (entry.getKey() != nodeOwnerId) {
                            attackCount += entry.getValue();
                        }
                    }
                    if (attackCount != 0) {
                        data.attackMarchingCount = attackCount;
                    }
                }
            }
        }
    }

    public RPCAddMarchingTroop.Response createAddMarchingTroopMessage(BattleTroopData troopData, SurvivalMapNode mapNode) {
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

    public RPCRetreatBattle.Response createRetreatBattleMessage(BattleRetreatUser data, SurvivalMapNode mapNode) {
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

    public List<ViewReinforceTroop> createAllReinforceToopMessage(List<SurvivalWarTroop> troops) {
        List<ViewReinforceTroop> result = new ArrayList<ViewReinforceTroop>();
        for (SurvivalWarTroop troop : troops) {
            SurvivalUserInfo frieds = SurvivalService.instance.findSurvivalUser(troop.getUserId());
            result.add(createReinforceTroopMessage(troop.getId(), troop.getUserId(), frieds.getName(), troop.getSoldiers()));
        }
        return result;
    }

    public ViewAlliance createAllianceSimplestView(WorldSurvivalAlliance alliance) {
        ViewAlliance view = new ViewAlliance();
        view.id = alliance.getId();
        view.name = alliance.getName();
        view.shortName = alliance.getShortName();
        view.flag = alliance.getAllianceCustomFlagStr();
        view.serverId = alliance.getServerId();
        return view;
    }

    public ViewAlliance createAllianceSimpleView(WorldSurvivalAlliance alliance) {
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
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        userView.power = user.getPower();
        userView.lastOnlineTime = (int) (Time.nowLong() / 1000 - user.getLastSyncTime());
        userView.allianceRank = user.getAllianceRank();
        return userView;
    }

    //    public List<ViewRallyTroop> createAllRallyTroopView(long uid) {
    //        List<RoyalWarTroop> list = RoyalTroopService.instance.getTroopInfoList(uid);
    //        List<ViewRallyTroop> ret = new ArrayList<ViewRallyTroop>();
    //        for (RoyalWarTroop troopInfo : list) {
    //            if (troopInfo.isRallyPartnerInWaiting() || troopInfo.isRallyPartnerInRallyMarching() || troopInfo.isRallyPartnerInBattle()) {
    //                RoyalWarTroop leaderTroop = RoyalRallyService.instance.getLeaderTroop(troopInfo);
    //                if (leaderTroop != null) {
    //                    ret.add(createRallyTroopView(leaderTroop));
    //                }
    //            }
    //        }
    //        return ret;
    //    }

    public RPCLWVoid.Response createReinforceSoldierLimitErrorResponse(SurvivalUserInfo user) {
        RPCLWVoid.Response response = new RPCLWVoid.Response();
        response.success = false;
        response.error = RPCErrorType.ErrorReinforceSoldierLimit.id();
        return response;
    }

    public List<ViewSkill> createViewSkills(long userId) {
        List<ViewSkill> ret = Lists.newArrayList();
        return ret;
    }

//    public ViewCityBuff createViewCityBuff(SurvivalWarBuff effect) {
//        ViewCityBuff vce = new ViewCityBuff();
//        vce.id = effect.getId();
//        vce.gid = effect.getGid();
//        vce.level = effect.getLevel();
//        vce.expireTime = effect.getExpireTime() > 0 ? effect.getExpireTimeInt() : -1;
//
//        if(effect.getFromUserName() != null){
//            vce.fromUserName = effect.getFromUserName();
//            if(effect.getFromAllianceName() != null){
//                vce.fromAllianceName = effect.getFromAllianceName();
//            }
//            //            vce.effectValue = effect.getEffectValue();
//        }
//        return vce;
//    }

}
