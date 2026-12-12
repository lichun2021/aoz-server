package com.camelgames.expeditionwarserver.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.BurningBuild;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.bean.mail.SpyEquip;
import com.camelgames.doomsdayserver.bean.mail.SpyFighter;
import com.camelgames.doomsdayserver.bean.mail.SpyHero;
import com.camelgames.doomsdayserver.bean.mail.SpyTitan;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWEnterData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighter;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReinforceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitan;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanEquipSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanSkill;
import com.camelgames.expeditionwarserver.GameStorageManager;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarArmy;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarFighter;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarFighterSkill;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarFighterSkin;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTitan;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.schedule.ExpeditionBurnToMoveCityEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionScheduleEventManager;
import com.camelgames.expeditionwarserver.world.ExpeditionCityNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMapManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMapRegionManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

public class ExpeditionCityNodeService {
	
	 private static TypeReference<List<SpyHero>> heroListType = new TypeReference<List<SpyHero>>(){
     };
	    
     private static TypeReference<List<SpyEquip>> equipListType = new TypeReference<List<SpyEquip>>(){
     };

     private static TypeReference<List<SpyTitan>> titanListType = new TypeReference<List<SpyTitan>>(){
     };

     private static TypeReference<List<SpyFighter>> fighterListType = new TypeReference<List<SpyFighter>>(){
     };

     
    public static ExpeditionCityNodeService instance;

    protected GameStorageManager storageManager;

    public ExpeditionCityNodeService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public long getCityNode(long userId) {
        ExpeditionWarNodeCity army = getCity(userId);
        if (army == null)
            return -1;
        return army.getNodeId();
    }

    public ExpeditionWarNodeCity getCity(long userId) {
        return this.storageManager.get(ExpeditionWarNodeCity.class, userId);
    }

    public void createCity(ExpeditionWarNodeCity ent) {
        this.storageManager.create(ent);
        WorldExpeditionUserManager.getInstance().refreshUser(ent.getUserId());
    }

    public void updateCityOnly(ExpeditionWarNodeCity ent) {
        this.storageManager.update(ent);
        WorldExpeditionUserManager.getInstance().refreshUser(ent.getUserId());
    }

    public void updateCity(ExpeditionWarNodeCity ent) {
        updateCityOnly(ent);

        ExpeditionWarArmy army = ExpeditionArmyService.instance.getArmyWithoutLock(ent.getUserId());
        if (army != null) {
            ExpeditionArmyService.instance.updateViewEWUserData(ent.getUserId());
        }
    }

    public void deleteCity(ExpeditionWarNodeCity ent) {
        this.storageManager.delete(ent);
        WorldExpeditionUserManager.getInstance().refreshUser(ent.getUserId());
    }

    public void burnToMove(long userId) {
        WorldExpeditionMapManager.instance.moveTo(userId, CityMoveType.BurnToMove, null);
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(userId);
        city.resetWallHp();
        ExpeditionCityNodeService.instance.updateCity(city);
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(city.getWarId()).getMapNodeWrite(ExpeditionCityNodeService.instance.getCityNode(userId));
        if (mapNode.isCity()) {
            ExpeditionCityNode cityNode = (ExpeditionCityNode) mapNode;
            cityNode.setCurHp(city.getCurHp());
            cityNode.needSync();
            cityNode.update();
        }
        LoggerService.debug("burn to move {}", userId);
    }

    public BurningBuild damage(ExpeditionUserInfo user) {
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(user.getId());
        city.damage();
        ExpeditionCityNode cityNode = (ExpeditionCityNode) ExpeditionMapNodeManager.getInstance(city.getWarId()).getMapNodeWrite(ExpeditionCityNodeService.instance.getCityNode(user.getId()));
        cityNode.setCurHp(city.getCurHp());
        cityNode.update();

        if (city.getCurHp() < city.getMaxHp() / 3) {
        	ExpeditionBurnToMoveCityEvent burnToMoveCityEvent = new ExpeditionBurnToMoveCityEvent(user.getId());
        	ExpeditionScheduleEventManager.instance.submit(burnToMoveCityEvent);
            new ExpeditionBurnToMoveCityEvent(user.getId()).exec();
        }
        ExpeditionCityNodeService.instance.updateCity(city);

        return BurningBuild.of(city.getCurHp(), city.getMaxHp(), 0);
    }

    public List<ViewReinforceTroop> getReinforceTroops(long userId) {
        ExpeditionWarNodeCity user = ExpeditionCityNodeService.instance.getCity(userId);
        List<ViewReinforceTroop> result = new ArrayList<ViewReinforceTroop>();
        ExpeditionMapNode city = ExpeditionMapNodeManager.getInstance(user.getWarId()).getMapNodeRead(user.getNodeId());
        if (city.getDefendTroops().size() > 0) {
            List<ExpeditionWarTroop> troops = ExpeditionTroopService.instance.getReinforcingTroops(city);
            result = ExpeditionViewService.instance.createAllReinforceToopMessage(troops);
        }
        return result;
    }

    public void recoverHp(long uid, int hp) {
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(uid);
        city.deltaHp(hp);
        this.updateCity(city);
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(city.getWarId()).getMapNodeWrite(city.getNodeId());
        if (mapNode.isCity()) {
            ExpeditionCityNode cityNode = (ExpeditionCityNode) mapNode;
            cityNode.setCurHp(city.getCurHp());
            cityNode.needSync();
            cityNode.update();
        }
    }

    public List<ExpeditionWarNodeCity> getCityList(long warId) {
    	return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + ExpeditionWarNodeCity.EntryTableName +" where war_id=" + warId, ExpeditionWarNodeCity.class, new Object[] {});
    }

    public ExpeditionWarNodeCity joinWar(ViewEWEnterData enterData) {
        if (ExpeditionWarFlagService.instance.isFirstJoinWar(enterData.warId, enterData.userId)) {
            ExpeditionBuffService.instance.initShield(enterData.warId, enterData.userId);
        }
        long cityNodeId = WorldExpeditionMapRegionManager.getInstance(enterData.warId).getNewCityNodeId();
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(enterData.userId);
        if (city == null) {
            city = new ExpeditionWarNodeCity();
            city.setUserId(enterData.userId);
            city.setWarId(enterData.warId);
            city.setMaxHp(enterData.maxHp);
            city.setCurHp(enterData.maxHp);
            city.setNodeId(cityNodeId);
            createCity(city);
        }
        city.setWarId(enterData.warId);
        city.setWarId(enterData.warId);
        city.setCityLevel(enterData.cityLevel);
        city.setTowerLevel(enterData.towerLevel);
        city.setMaxReinforce(enterData.maxReinforce);
        city.setMaxRallyTroop(enterData.maxRallyTroop);
        city.setMaxRallySolider(enterData.maxRallySolider);
        city.setBuffs(GameUtility.convertIntListToMap(enterData.battleEffects));
        city.setAcademyTechs(enterData.academyTechs);
        city.setUserTechs(enterData.userTechs);
        city.setEquipTechs(enterData.equipTechs);
        if (enterData.marchEffect != null) {
            city.setMarchEffect(enterData.marchEffect);
        }
        if (enterData.cityEffect != null) {
            city.setCityEffect(enterData.cityEffect);
        }
        if (enterData.cityDecorationEffect != null) {
            city.setCityDecorationEffect(enterData.cityDecorationEffect);
        }
        if (enterData.titleEffect != null) {
            city.setTitleEffect(enterData.titleEffect);
        }
        
        city.setHeros(JSON.parseObject(enterData.heros, heroListType));
        city.setEquips(JSON.parseObject(enterData.equips, equipListType));
        city.setTitans(JSON.parseObject(enterData.spyTitans, titanListType));
        city.setFighters(JSON.parseObject(enterData.spyFighters, fighterListType));
        city.setArmamentBattleInfo(enterData.armamentBattleInfo);
        
        List<ViewTitan> viewTitans = enterData.titans;
        for(ViewTitan viewTitan : viewTitans) {
        	if(viewTitan.status == 1) {
        		ExpeditionWarTitan titan = ExpeditionTitanService.instance.getTitan(enterData.userId, viewTitan.type);
        		if(titan == null) {
        			titan = new ExpeditionWarTitan();
        			titan.setUserId(enterData.userId);
        			titan.setType(viewTitan.type);
        			titan.setWearSkin(viewTitan.wearSkin);
        			ExpeditionTitanService.instance.createTitan(titan);
        		}
        		titan.setGid(viewTitan.gid);
    			titan.setName(viewTitan.name);
    			titan.setAdvanceLevel(viewTitan.advanceLevel);
    			titan.setType(viewTitan.type);
    			titan.setWearSkin(viewTitan.wearSkin);
    			titan.setTroopId(0);
    			List<Integer> skills = Lists.newArrayList();
    			for(ViewTitanSkill viewTitanSkill : viewTitan.activeSkills) {
    				if(viewTitanSkill.active) {
    					skills.add(viewTitanSkill.gid);
        				skills.add(viewTitanSkill.level);
    				}
    			}
    			for(ViewTitanEquipSkill viewTitanEquipSkill : viewTitan.equipSkills) {
    				if(viewTitanEquipSkill.level >= 0) {
    					skills.add(viewTitanEquipSkill.gid);
    					skills.add(viewTitanEquipSkill.level);
    				}
    			}
    			titan.setSkills(skills);
    			
    			ExpeditionTitanService.instance.updateTitan(titan);
        	}
        }

        List<ViewFighter> viewFighters = enterData.fighters;
        if (viewFighters != null) {
            for (ViewFighter fighter : enterData.fighters) {
                if (fighter.status == 1) {
                    ExpeditionWarFighter exFighter = ExpeditionFighterService.instance.getFighter(enterData.userId, fighter.id);
                    if (exFighter == null) {
                        exFighter = new ExpeditionWarFighter();
                        exFighter.setUserId(enterData.userId);
                        exFighter.setGameFighterId(fighter.id);
                        exFighter.setNumber(fighter.number);
                        exFighter.setGid(fighter.gid);
                        exFighter.setLevel(fighter.level);
                        exFighter.setName(fighter.name);
                        exFighter.setAdvance(fighter.advance);
                        exFighter.setAdvanceNum(fighter.advanceNum);
                        exFighter.setSkinGid(fighter.skinGid);
                        ExpeditionFighterService.instance.createFighter(exFighter);
                    } else {
                        exFighter.setGid(fighter.gid);
                        exFighter.setLevel(fighter.level);
                        exFighter.setName(fighter.name);
                        exFighter.setAdvance(fighter.advance);
                        exFighter.setAdvanceNum(fighter.advanceNum);
                        exFighter.setTroopId(0);
                        exFighter.setSkinGid(fighter.skinGid);
                        ExpeditionFighterService.instance.updateFighter(exFighter);
                    }
                }

                List<ViewFighterSkill> fighterSkills = enterData.fighterSkills;
                if (fighterSkills != null) {
                    for (ViewFighterSkill fighterSkill : fighterSkills) {
                        ExpeditionWarFighterSkill exFighterSkill = ExpeditionFighterService.instance.getFighterSkill(enterData.userId, fighterSkill.gid);
                        if (exFighterSkill == null) {
                            exFighterSkill = new ExpeditionWarFighterSkill();
                            exFighterSkill.setUserId(enterData.userId);
                            exFighterSkill.setGid(fighterSkill.gid);
                            exFighterSkill.setLevel(fighterSkill.level);
                            ExpeditionFighterService.instance.createFighterSkill(exFighterSkill);
                        } else {
                            exFighterSkill.setLevel(fighterSkill.level);
                            ExpeditionFighterService.instance.updateFightSkill(exFighterSkill);
                        }
                    }
                }

                List<ViewFighterSkin> fighterSkins = enterData.fighterSkins;
                if (fighterSkins != null) {
                    for (ViewFighterSkin fighterSkin : fighterSkins) {
                        ExpeditionWarFighterSkin ewFighterSkin = ExpeditionFighterService.instance.getFighterSkin(enterData.userId, fighterSkin.fighterId, fighterSkin.skinGid);
                        if (ewFighterSkin == null) {
                            ewFighterSkin = new ExpeditionWarFighterSkin();
                            ewFighterSkin.setUserId(enterData.userId);
                            ewFighterSkin.setFighterId(fighterSkin.fighterId);
                            ewFighterSkin.setSkinGid(fighterSkin.skinGid);
                            ewFighterSkin.setLevel(fighterSkin.skinLevel);
                            ExpeditionFighterService.instance.createFighterSkin(ewFighterSkin);
                        } else {
                            ewFighterSkin.setLevel(fighterSkin.skinLevel);
                            ExpeditionFighterService.instance.updateFightSkin(ewFighterSkin);
                        }
                    }
                }
            }
        }
        
        this.updateCity(city);
        
        long fog = ExpeditionBuffService.instance.getFog(enterData.warId, enterData.userId);
        long shield = ExpeditionBuffService.instance.getShield(enterData.warId, enterData.userId);

        ExpeditionMapNodeManager.getInstance(city.getWarId()).createCityNode(cityNodeId, city.getWarId(), enterData.userId, enterData.cityLevel, city.getMaxHp(), city.getCurHp(), fog, shield, true);
        return city;
    }

    public void leaveWar(long userId) {
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(userId);
        ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(city.getWarId()).getMapNodeWrite(city.getNodeId());
        Assertion.isTrue(city.getUserId() == node.getUserId(), RPCErrorType.ErrorDataError, "user %d city %d leave war error, node user %d id %d, gid %d", userId, city.getNodeId(), node.getUserId(),
                node.getId(), node.getGid());
        node.needSync();
        node.delete();

        city.leaveWar();
        city.setWarId(0l);
        this.deleteCity(city);
    }

    public boolean hasNoBattleTroop(long userId) {
        List<ExpeditionWarTroop> troops = ExpeditionTroopService.instance.getTroopInfoList(userId);
        for (ExpeditionWarTroop troop : troops) {
            if (troop.getStatus() == TroopStatus.battle || troop.getStatus() == TroopStatus.waitingAttack) {
                return false;
            }
        }
        return true;
    }

    public boolean hasAggressTroop(long userId) {
        boolean aggress = false;
        List<ExpeditionWarTroop> troops = ExpeditionTroopService.instance.getTroopInfoList(userId);
        for (ExpeditionWarTroop troop : troops) {
            if (ExpeditionTroopService.instance.isWithdraw(troop))
                continue;
            if (troop.getStatus() == TroopStatus.battle || troop.getStatus() == TroopStatus.waitingAttack) {
                aggress = true;
                break;
            }
            if (troop.getMarchType() == MarchType.joinRally || troop.getMarchType() == MarchType.rally) {
                aggress = true;
                break;
            }
            if (troop.getMarchType() == MarchType.attack) {
                ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.getToNodeId());
                if (mapNode.isExpeditionMine()) {
                    if (mapNode.hasDefencing()) {
                        WorldExpeditionUser troopUser = WorldExpeditionUserManager.getInstance().getUserRead(troop.getUserId());
                        WorldExpeditionUser defUser = WorldExpeditionUserManager.getInstance().getUserRead(mapNode.getFirstDefenceUser());
                        if (defUser != null && defUser.getServerId() == troopUser.getServerId()) {
                            aggress = false;
                        } else {
                            aggress = true;
                        }
                    } else {
                        aggress = false;
                    }
                } else {
                    aggress = true;
                }
            }
        }
        return aggress;
    }

    public void processLogin(ViewEWEnterData enterData) {
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(enterData.userId);
        if (city != null) {
            city.setCityLevel(enterData.cityLevel);
            city.setTowerLevel(enterData.towerLevel);
            city.setMaxReinforce(enterData.maxReinforce);
            city.setMaxRallyTroop(enterData.maxRallyTroop);
            city.setMaxRallySolider(enterData.maxRallySolider);
            city.setBuffs(GameUtility.convertIntListToMap(enterData.battleEffects));
            city.setAcademyTechs(enterData.academyTechs);
            city.setUserTechs(enterData.userTechs);
            city.setEquipTechs(enterData.equipTechs);
            city.setBadgeTechs(enterData.badgeTechs);
            city.setMagics(enterData.magics);
            city.setCityEffect(enterData.cityEffect);
            city.setCityDecorationEffect(enterData.cityDecorationEffect);
            city.setMarchEffect(enterData.marchEffect);
            city.setTitleEffect(enterData.titleEffect);
            city.setArtifacts(enterData.artifacts);
            city.setExcellentEquips(enterData.excellentEquips);
            city.setStatues(enterData.statues);
            city.setHeros(JSON.parseObject(enterData.heros, heroListType));
            city.setEquips(JSON.parseObject(enterData.equips, equipListType));
            city.setTitans(JSON.parseObject(enterData.spyTitans, titanListType));
            city.setFighters(JSON.parseObject(enterData.spyFighters, fighterListType));
            this.updateCity(city);
        }
    }

}
