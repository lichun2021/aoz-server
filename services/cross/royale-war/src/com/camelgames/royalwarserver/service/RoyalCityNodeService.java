package com.camelgames.royalwarserver.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.BurningBuild;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.bean.mail.SpyEquip;
import com.camelgames.doomsdayserver.bean.mail.SpyFighter;
import com.camelgames.doomsdayserver.bean.mail.SpyHero;
import com.camelgames.doomsdayserver.bean.mail.SpyTitan;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.RoyalWarConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighter;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReinforceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitan;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanEquipSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanSkill;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarInspire;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWEnterData;
import com.camelgames.royalwarserver.GameStorageManager;
import com.camelgames.royalwarserver.bean.RoyalUserInfo;
import com.camelgames.royalwarserver.bean.RoyalWarArmy;
import com.camelgames.royalwarserver.bean.RoyalWarFighter;
import com.camelgames.royalwarserver.bean.RoyalWarFighterSkill;
import com.camelgames.royalwarserver.bean.RoyalWarFighterSkin;
import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.bean.RoyalWarTitan;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.schedule.RoyalBurnToMoveCityEvent;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEventManager;
import com.camelgames.royalwarserver.world.RoyalCityNode;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.WorldRoyalEntity;
import com.camelgames.royalwarserver.world.WorldRoyalMapManager;
import com.camelgames.royalwarserver.world.WorldRoyalMapRegionManager;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RoyalCityNodeService {
    public static RoyalCityNodeService instance;

    protected GameStorageManager storageManager;

    private static TypeReference<List<SpyHero>> heroListType = new TypeReference<List<SpyHero>>(){
    };

    private static TypeReference<List<SpyEquip>> equipListType = new TypeReference<List<SpyEquip>>(){
    };

    private static TypeReference<List<SpyTitan>> titanListType = new TypeReference<List<SpyTitan>>(){
    };

    private static TypeReference<List<SpyFighter>> fighterListType = new TypeReference<List<SpyFighter>>() {
    };

    public RoyalCityNodeService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public long getCityNode(long userId) {
        RoyalWarNodeCity army = getCity(userId);
        if (army == null)
            return -1;
        return army.getNodeId();
    }

    public RoyalWarNodeCity getCity(long userId) {
        return this.storageManager.get(RoyalWarNodeCity.class, userId);
    }

    public void updateCityOnly(RoyalWarNodeCity ent) {
        this.storageManager.update(ent);
        WorldRoyalUserManager.getInstance().refreshUser(ent.getUserId());
    }

    public void updateCity(RoyalWarNodeCity ent) {
        updateCityOnly(ent);

        RoyalWarArmy army = RoyalArmyService.instance.getArmyWithoutLock(ent.getUserId());
        if (army != null) {
            RoyalArmyService.instance.updateViewRWUserData(ent.getUserId());
        }
    }

    public void deleteCity(RoyalWarNodeCity ent) {
        this.storageManager.delete(ent);
        WorldRoyalUserManager.getInstance().refreshUser(ent.getUserId());
    }

    public void deleteCity(RoyalCityNode city) {
        RoyalWarNodeCity cityNode = RoyalCityNodeService.instance.getCity(city.getUserId());
        if (cityNode != null) {
            this.deleteCity(cityNode);
        }
        city.delete();
        city.unSync();
    }

    public void createCity(RoyalWarNodeCity ent) {
        this.storageManager.create(ent);
        WorldRoyalUserManager.getInstance().refreshUser(ent.getUserId());
    }

    public boolean hasAggressTroop(long userId) {
        boolean aggress = false;
        List<RoyalWarTroop> troops = RoyalTroopService.instance.getTroopInfoList(userId);
        for (RoyalWarTroop troop : troops) {
            if (RoyalTroopService.instance.isWithdraw(troop))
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

    public List<RoyalWarNodeCity> getCityList(long warId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + RoyalWarNodeCity.EntryTableName + " where war_id=" + warId, RoyalWarNodeCity.class,
                new Object[] {});
    }

    public RoyalWarNodeCity joinWar(ViewRWEnterData enterData, RoyalWar war) {
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(enterData.userId);
        if (city != null) {
            LoggerService.error("war {} user {} city not clear", war.getId(), city.getUserId());
            RoyalMapNode node = RoyalMapNodeManager.getInstance(city.getWarId(), city.getBattleField()).getMapNodeWrite(city.getNodeId());
            if (node != null) {
                node.delete();
            }
            RoyalCityNodeService.instance.deleteCity(city);
            city = null;
        }
        RoyalWarStatus status = war.getStatus();

        int protectTime = ConfigManager.getInstance().getRoyalWarStageConfs().get(RoyalWarStatus.getFight(status) - 1).getShieldDuration();
        RoyalBuffService.instance.initShield(enterData.warId, enterData.userId, protectTime * Time.Second);

        int battleField = war.initBattleField(enterData.viewUser.serverId);
        Assertion.isTrue(battleField > WorldRoyalEntity.NoBattleField, RPCErrorType.ErrorDataError,
                "user %d server %d error battle field", enterData.userId, enterData.viewUser.serverId);


        long cityNodeId = WorldRoyalMapRegionManager.getInstance(enterData.warId, battleField).getRandomCityNodeId();
        if (city == null) {
            city = new RoyalWarNodeCity();
            city.setUserId(enterData.userId);
            city.setWarId(enterData.warId);
            city.setBattleField(battleField);
            city.setMaxHp(enterData.maxHp);
            city.setCurHp(enterData.maxHp);
            city.setNodeId(cityNodeId);
            createCity(city);
        }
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


        List<ViewTitan> viewTitans = enterData.titans;
        LoggerService.debug("Royalwar join user:{},titans:{}",enterData.userId,viewTitans.size());
        for(ViewTitan viewTitan : viewTitans) {
            if(viewTitan.status == 1) {
                RoyalWarTitan titan = RoyalTitanService.instance.getTitan(enterData.userId, viewTitan.type);
                if(titan == null) {
                    titan = new RoyalWarTitan();
                    titan.setUserId(enterData.userId);
                    titan.setType(viewTitan.type);
                    titan.setWearSkin(viewTitan.wearSkin);
                    RoyalTitanService.instance.createTitan(titan);
                    LoggerService.debug("Royalwar join create Titan user:{},titanType:{}",enterData.userId,viewTitan.type);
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

                RoyalTitanService.instance.updateTitan(titan);
            }
        }

        List<ViewFighter> viewFighters = enterData.fighters;
        if (viewFighters != null) {
            for (ViewFighter fighter : enterData.fighters) {
                if (fighter.status == 1) {
                    RoyalWarFighter rwFighter = RoyalFighterService.instance.getFighter(enterData.userId, fighter.id);
                    if (rwFighter == null) {
                        rwFighter = new RoyalWarFighter();
                        rwFighter.setUserId(enterData.userId);
                        rwFighter.setGameFighterId(fighter.id);
                        rwFighter.setNumber(fighter.number);
                        rwFighter.setGid(fighter.gid);
                        rwFighter.setLevel(fighter.level);
                        rwFighter.setName(fighter.name);
                        rwFighter.setAdvance(fighter.advance);
                        rwFighter.setAdvanceNum(fighter.advanceNum);
                        rwFighter.setSkinGid(fighter.skinGid);
                        RoyalFighterService.instance.createFighter(rwFighter);
                    } else {
                        rwFighter.setGid(fighter.gid);
                        rwFighter.setLevel(fighter.level);
                        rwFighter.setName(fighter.name);
                        rwFighter.setAdvance(fighter.advance);
                        rwFighter.setAdvanceNum(fighter.advanceNum);
                        rwFighter.setTroopId(0);
                        rwFighter.setSkinGid(fighter.skinGid);
                        RoyalFighterService.instance.updateFighter(rwFighter);
                    }
                }
            }

            List<ViewFighterSkill> fighterSkills = enterData.fighterSkills;
            if (fighterSkills != null) {
                for (ViewFighterSkill fighterSkill : fighterSkills) {
                    RoyalWarFighterSkill rwFighterSkill = RoyalFighterService.instance.getFighterSkill(enterData.userId, fighterSkill.gid);
                    if (rwFighterSkill == null) {
                        rwFighterSkill = new RoyalWarFighterSkill();
                        rwFighterSkill.setUserId(enterData.userId);
                        rwFighterSkill.setGid(fighterSkill.gid);
                        rwFighterSkill.setLevel(fighterSkill.level);
                        RoyalFighterService.instance.createFighterSkill(rwFighterSkill);
                    } else {
                        rwFighterSkill.setLevel(fighterSkill.level);
                        RoyalFighterService.instance.updateFightSkill(rwFighterSkill);
                    }
                }
            }

            List<ViewFighterSkin> fighterSkins = enterData.fighterSkins;
            if (fighterSkins != null) {
                for (ViewFighterSkin fighterSkin : fighterSkins) {
                    RoyalWarFighterSkin rwFighterSkin = RoyalFighterService.instance.getFighterSkin(enterData.userId, fighterSkin.fighterId, fighterSkin.skinGid);
                    if (rwFighterSkin == null) {
                        rwFighterSkin = new RoyalWarFighterSkin();
                        rwFighterSkin.setUserId(enterData.userId);
                        rwFighterSkin.setFighterId(fighterSkin.fighterId);
                        rwFighterSkin.setSkinGid(fighterSkin.skinGid);
                        rwFighterSkin.setLevel(fighterSkin.skinLevel);
                        RoyalFighterService.instance.createFighterSkin(rwFighterSkin);
                    } else {
                        rwFighterSkin.setLevel(fighterSkin.skinLevel);
                        RoyalFighterService.instance.updateFightSkin(rwFighterSkin);
                    }
                }
            }
        }

        this.updateCity(city);

        RoyalMapNodeManager.getInstance(city.getWarId(), city.getBattleField()).createCityNode(cityNodeId, city.getWarId(),
                city.getBattleField(), enterData.userId, enterData.cityLevel, city.getMaxHp(), city.getCurHp(), true);
        RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(city.getUserId(), city.getWarId());
        flagUser.setPassOutStatus(status);
        flagUser.setBattleField(battleField);
        RoyalWarFlagService.instance.updateFlag(flagUser);
        WorldRoyalUserManager.getInstance().refreshUser(city.getUserId());
        RoyalWarInspire inspire = RoyalService.instance.getOrCreateInspire(city.getUserId(), city.getWarId());
        if (inspire != null) {
            inspire.setEffects(RoyalWarConfManager.getInstance().inspireInitLv());
            inspire.setInspireCount(0);
            inspire.setInspireTotalCount(0);
            inspire.setStatus(status);
            RoyalService.instance.update(inspire);
        }
        return city;
    }
    
    public BurningBuild damage(RoyalUserInfo user) {
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(user.getId());
        city.damage();
        RoyalCityNode cityNode = (RoyalCityNode) RoyalMapNodeManager.getInstance(city.getWarId(),city.getBattleField()).getMapNodeWrite(RoyalCityNodeService.instance.getCityNode(user.getId()));
        cityNode.setCurHp(city.getCurHp());
        cityNode.update();

        if (city.getCurHp() < city.getMaxHp() / 3) {
            RoyalScheduleEventManager.instance.submit(new RoyalBurnToMoveCityEvent(user.getId()));
        }
        RoyalCityNodeService.instance.updateCity(city);

        return BurningBuild.of(city.getCurHp(), city.getMaxHp(), 0);
    }
    
    public void burnToMove(long userId, long warId, RoyalWarStatus status,int battleField) {
        long to = WorldRoyalMapRegionManager.getInstance(warId,battleField).getRandomCityNodeId();
        WorldRoyalMapManager.instance.moveTo(userId, CityMoveType.BurnToMove, to, battleField,true);
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(userId);
        city.resetWallHp();
        RoyalCityNodeService.instance.updateCity(city);
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(city.getWarId(),battleField).getMapNodeWrite(RoyalCityNodeService.instance.getCityNode(userId));
        if (mapNode.isCity()) {
            RoyalCityNode cityNode = (RoyalCityNode) mapNode;
            cityNode.setCurHp(city.getCurHp());
            cityNode.needSync();
            cityNode.update();
        }
        LoggerService.debug("burn to move {}", userId);
    }


    public void processLogin(ViewRWEnterData enterData) {
        RoyalWarNodeCity city = getCity(enterData.userId);
        if (city != null) {
            city.setCityLevel(enterData.cityLevel);
            city.setTowerLevel(enterData.towerLevel);
            city.setMaxReinforce(enterData.maxReinforce);
            city.setMaxRallyTroop(enterData.maxRallyTroop);
            city.setMaxRallySolider(enterData.maxRallySolider);
            Map<Integer, Integer> battleEffects = GameUtility.convertIntListToMap(enterData.battleEffects);
            RoyalWarInspire inspire = RoyalService.instance.getOrCreateInspire(enterData.userId, enterData.warId);
            battleEffects = GameUtility.add(battleEffects, RoyalWarConfManager.getInstance().getInspireEffect(inspire.getEffects()));
            city.setBuffs(battleEffects);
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
            this.updateCity(city);
        }
    }
    
    public void recoverHp(long uid, int hp) {
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(uid);
        city.deltaHp(hp);
        this.updateCity(city);
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(city.getWarId(),city.getBattleField()).getMapNodeWrite(city.getNodeId());
        if (mapNode.isCity()) {
            RoyalCityNode cityNode = (RoyalCityNode) mapNode;
            cityNode.setCurHp(city.getCurHp());
            cityNode.needSync();
            cityNode.update();
        }
    }
    
    public List<ViewReinforceTroop> getReinforceTroops(long userId) {
        RoyalWarNodeCity user = RoyalCityNodeService.instance.getCity(userId);
        List<ViewReinforceTroop> result = new ArrayList<ViewReinforceTroop>();
        RoyalMapNode city = RoyalMapNodeManager.getInstance(user.getWarId(),user.getBattleField()).getMapNodeRead(user.getNodeId());
        if (city.getDefendTroops().size() > 0) {
            List<RoyalWarTroop> troops = RoyalTroopService.instance.getReinforcingTroops(city);
            result = RoyalViewService.instance.createAllReinforceToopMessage(troops);
        }
        return result;
    }
    
    public boolean hasNoBattleTroop(long userId) {
        List<RoyalWarTroop> troops = RoyalTroopService.instance.getTroopInfoList(userId);
        for (RoyalWarTroop troop : troops) {
            if (troop.getStatus() == TroopStatus.battle || troop.getStatus() == TroopStatus.waitingAttack) {
                return false;
            }
        }
        return true;
    }

}
