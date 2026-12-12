package com.camelgames.legendwarserver.service;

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
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighter;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWEnterData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReinforceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitan;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanEquipSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanSkill;
import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.bean.LegendWarArmy;
import com.camelgames.legendwarserver.bean.LegendWarFighter;
import com.camelgames.legendwarserver.bean.LegendWarFighterSkill;
import com.camelgames.legendwarserver.bean.LegendWarFighterSkin;
import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.bean.LegendWarTitan;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.schedule.LegendBurnToMoveCityEvent;
import com.camelgames.legendwarserver.schedule.LegendScheduleEventManager;
import com.camelgames.legendwarserver.world.LegendCityNode;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.WorldLegendMapManager;
import com.camelgames.legendwarserver.world.WorldLegendMapRegionManager;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

public class LegendCityNodeService {

    public static LegendCityNodeService instance;

    protected GameStorageManager storageManager;
    
    private static TypeReference<List<SpyHero>> heroListType = new TypeReference<List<SpyHero>>(){
    };
	    
    private static TypeReference<List<SpyEquip>> equipListType = new TypeReference<List<SpyEquip>>(){
    };
    
    private static TypeReference<List<SpyTitan>> titanListType = new TypeReference<List<SpyTitan>>(){
    };

    private static TypeReference<List<SpyFighter>> fighterListType = new TypeReference<List<SpyFighter>>() {
    };

    public LegendCityNodeService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public long getCityNode(long userId) {
        LegendWarNodeCity army = getCity(userId);
        if (army == null)
            return -1;
        return army.getNodeId();
    }

    public LegendWarNodeCity getCity(long userId) {
        return this.storageManager.get(LegendWarNodeCity.class, userId);
    }

    public void createCity(LegendWarNodeCity ent) {
        this.storageManager.create(ent);
        WorldLegendUserManager.getInstance().refreshUser(ent.getUserId());
    }
    
    public void updateCityOnly(LegendWarNodeCity ent) {
        this.storageManager.update(ent);
        WorldLegendUserManager.getInstance().refreshUser(ent.getUserId());
    }

    public void updateCity(LegendWarNodeCity ent) {
        updateCityOnly(ent);

        LegendWarArmy army = LegendArmyService.instance.getArmyWithoutLock(ent.getUserId());
        if (army != null) {
            LegendArmyService.instance.updateViewLWUserData(ent.getUserId());
        }
    }

    public void deleteCity(LegendWarNodeCity ent) {
        this.storageManager.delete(ent);
        WorldLegendUserManager.getInstance().refreshUser(ent.getUserId());
    }

    public void burnToMove(long userId) {
        WorldLegendMapManager.instance.moveTo(userId, CityMoveType.BurnToMove, null);
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(userId);
        if(city == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",userId);
        }
        city.resetWallHp();
        LegendCityNodeService.instance.updateCity(city);
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeWrite(LegendCityNodeService.instance.getCityNode(userId));
        if (mapNode.isCity()) {
            LegendCityNode cityNode = (LegendCityNode) mapNode;
            cityNode.setCurHp(city.getCurHp());
            cityNode.needSync();
            cityNode.update();
        }
        LoggerService.debug("burn to move {}", userId);
    }

    public BurningBuild damage(LegendUserInfo user) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(user.getId());
        if(city == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",user.getId());
        }
        city.damage();
        LegendCityNode cityNode = (LegendCityNode) LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeWrite(LegendCityNodeService.instance.getCityNode(user.getId()));
        cityNode.setCurHp(city.getCurHp());
        cityNode.update();

        if (city.getCurHp() < city.getMaxHp() / 3) {
        	LegendBurnToMoveCityEvent burnToMoveCityEvent = new LegendBurnToMoveCityEvent(user.getId());
        	LegendScheduleEventManager.instance.submit(burnToMoveCityEvent);
        }
        LegendCityNodeService.instance.updateCity(city);

        return BurningBuild.of(city.getCurHp(), city.getMaxHp(), 0);
    }

    public List<ViewReinforceTroop> getReinforceTroops(long userId) {
        LegendWarNodeCity user = LegendCityNodeService.instance.getCity(userId);
        List<ViewReinforceTroop> result = new ArrayList<ViewReinforceTroop>();
        if(user == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",userId);
        }
        LegendMapNode city = LegendMapNodeManager.getInstance(user.getWarId()).getMapNodeRead(user.getNodeId());
        if (city.getDefendTroops().size() > 0) {
            List<LegendWarTroop> troops = LegendTroopService.instance.getReinforcingTroops(city);
            result = LegendViewService.instance.createAllReinforceToopMessage(troops);
        }
        return result;
    }

    public void recoverHp(long uid, int hp) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(uid);
        if(city == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",uid);
        }
        city.deltaHp(hp); 
        this.updateCity(city);
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeWrite(city.getNodeId());
        if (mapNode.isCity()) {
            LegendCityNode cityNode = (LegendCityNode) mapNode;
            cityNode.setCurHp(city.getCurHp());
            cityNode.needSync();
            cityNode.update();
        }
    }

    public List<LegendWarNodeCity> getCityList(long warId) {
    	return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + LegendWarNodeCity.EntryTableName +" where war_id=" + warId, LegendWarNodeCity.class, new Object[] {});
    }

    public LegendWarNodeCity joinWar(ViewLWEnterData enterData) {
        if (enterData.firstJoin) {
            LegendBuffService.instance.initShield(enterData.warId, enterData.userId);
        }
        long cityNodeId = WorldLegendMapRegionManager.getInstance(enterData.warId).getNewCityNodeId();
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(enterData.userId);
        if (city == null) {
            city = new LegendWarNodeCity();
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
        city.setBadgeTechs(enterData.badgeTechs);
        city.setMagics(enterData.magics);
        city.setPetName(enterData.petName);
        city.setPetGid(enterData.petGid);
        city.setPetAdvanceLevel(enterData.petAdvanceLevel);
        city.setPetSkill(GameUtility.convertIntListToMap(enterData.petSkill));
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
        city.setArtifacts(enterData.artifacts);
        city.setExcellentEquips(enterData.excellentEquips);
        
        city.setHeros(JSON.parseObject(enterData.heros, heroListType));
        city.setEquips(JSON.parseObject(enterData.equips, equipListType));
        city.setTitans(JSON.parseObject(enterData.spyTitans, titanListType));
        city.setFighters(JSON.parseObject(enterData.spyFighters, fighterListType));
        city.setArmamentBattleInfo(enterData.armamentBattleInfo);
       
        
        List<ViewTitan> viewTitans = enterData.titans;
        for(ViewTitan viewTitan : viewTitans) {
        	if(viewTitan.status == 1) {
        		LegendWarTitan titan = LegendTitanService.instance.getTitan(enterData.userId, viewTitan.type);
        		if(titan == null) {
        			titan = new LegendWarTitan();
        			titan.setUserId(enterData.userId);
        			titan.setType(viewTitan.type);
        			titan.setWearSkin(viewTitan.wearSkin);
        			LegendTitanService.instance.createTitan(titan);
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
    			
    			LegendTitanService.instance.updateTitan(titan);
        	}
        }

        List<ViewFighter> viewFighters = enterData.fighters;
        if (viewFighters != null) {
            for (ViewFighter fighter : enterData.fighters) {
                if (fighter.status == 1) {
                    LegendWarFighter exFighter = LegendFighterService.instance.getFighter(enterData.userId, fighter.id);
                    if (exFighter == null) {
                        exFighter = new LegendWarFighter();
                        exFighter.setUserId(enterData.userId);
                        exFighter.setGameFighterId(fighter.id);
                        exFighter.setNumber(fighter.number);
                        exFighter.setGid(fighter.gid);
                        exFighter.setLevel(fighter.level);
                        exFighter.setName(fighter.name);
                        exFighter.setAdvance(fighter.advance);
                        exFighter.setAdvanceNum(fighter.advanceNum);
                        exFighter.setSkinGid(fighter.skinGid);
                        LegendFighterService.instance.createFighter(exFighter);
                    } else {
                        exFighter.setGid(fighter.gid);
                        exFighter.setLevel(fighter.level);
                        exFighter.setName(fighter.name);
                        exFighter.setAdvance(fighter.advance);
                        exFighter.setAdvanceNum(fighter.advanceNum);
                        exFighter.setTroopId(0);
                        exFighter.setSkinGid(fighter.skinGid);
                        LegendFighterService.instance.updateFighter(exFighter);
                    }
                }
            }

            List<ViewFighterSkill> fighterSkills = enterData.fighterSkills;
            if (fighterSkills != null) {
                for (ViewFighterSkill fighterSkill : fighterSkills) {
                    LegendWarFighterSkill exFighterSkill = LegendFighterService.instance.getFighterSkill(enterData.userId, fighterSkill.gid);
                    if (exFighterSkill == null) {
                        exFighterSkill = new LegendWarFighterSkill();
                        exFighterSkill.setUserId(enterData.userId);
                        exFighterSkill.setGid(fighterSkill.gid);
                        exFighterSkill.setLevel(fighterSkill.level);
                        LegendFighterService.instance.createFighterSkill(exFighterSkill);
                    } else {
                        exFighterSkill.setLevel(fighterSkill.level);
                        LegendFighterService.instance.updateFightSkill(exFighterSkill);
                    }
                }
            }

            List<ViewFighterSkin> fighterSkins = enterData.fighterSkins;
            if (fighterSkins != null) {
                for (ViewFighterSkin fighterSkin : fighterSkins) {
                    LegendWarFighterSkin lwFighterSkin = LegendFighterService.instance.getFighterSkin(enterData.userId, fighterSkin.fighterId, fighterSkin.skinGid);
                    if (lwFighterSkin == null) {
                        lwFighterSkin = new LegendWarFighterSkin();
                        lwFighterSkin.setUserId(enterData.userId);
                        lwFighterSkin.setFighterId(fighterSkin.fighterId);
                        lwFighterSkin.setSkinGid(fighterSkin.skinGid);
                        lwFighterSkin.setLevel(fighterSkin.skinLevel);
                        LegendFighterService.instance.createFighterSkin(lwFighterSkin);
                    } else {
                        lwFighterSkin.setLevel(fighterSkin.skinLevel);
                        LegendFighterService.instance.updateFightSkin(lwFighterSkin);
                    }
                }
            }
        }

        this.updateCity(city);
        long fog = LegendBuffService.instance.getFog(enterData.warId, enterData.userId);
        long shield = LegendBuffService.instance.getShield(enterData.warId, enterData.userId);

        LegendMapNodeManager.getInstance(city.getWarId()).createCityNode(cityNodeId, city.getWarId(), enterData.userId, enterData.cityLevel, city.getMaxHp(), city.getCurHp(), fog, shield, true);
        return city;
    }

    public void leaveWar(long userId) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(userId);
        if(city == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",userId);
        }
        LegendMapNode node = LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeWrite(city.getNodeId());
        Assertion.isTrue(city.getUserId() == node.getUserId(), RPCErrorType.ErrorDataError, "user %d city %d leave war error, node user %d id %d, gid %d", userId, city.getNodeId(), node.getUserId(),
                node.getId(), node.getGid());
        node.needSync();
        node.delete();

        city.leaveWar();
        city.setWarId(0l);
        this.deleteCity(city);
    }

    public boolean hasAggressTroop(long userId) {
        boolean aggress = false;
        List<LegendWarTroop> troops = LegendTroopService.instance.getTroopInfoList(userId);
        for (LegendWarTroop troop : troops) {
            if (LegendTroopService.instance.isWithdraw(troop))
                continue;
            if (troop.getStatus() == TroopStatus.battle || troop.getStatus() == TroopStatus.waitingAttack) {
                aggress = true;
                break;
            }
            if (troop.getMarchType() == MarchType.spy || troop.getMarchType() == MarchType.attack || troop.getMarchType() == MarchType.joinRally || troop.getMarchType() == MarchType.rally) {
                aggress = true;
                break;
            }
        }
        return aggress;
    }

    public void processLogin(ViewLWEnterData enterData) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(enterData.userId);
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
            city.setStatues(enterData.statues);
            city.setHeros(JSON.parseObject(enterData.heros, heroListType));
            city.setEquips(JSON.parseObject(enterData.equips, equipListType));
            city.setTitans(JSON.parseObject(enterData.spyTitans, titanListType));
            city.setFighters(JSON.parseObject(enterData.spyFighters, fighterListType));
            this.updateCity(city);
        }
    }

}
