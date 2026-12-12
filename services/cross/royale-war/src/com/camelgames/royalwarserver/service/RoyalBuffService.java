package com.camelgames.royalwarserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.RoyalWarItemConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.WarPlaneSpellType;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.royalwarserver.GameStorageManager;
import com.camelgames.royalwarserver.bean.RoyalWarBuff;
import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.schedule.RoyalFinishCityBuffEvent;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEventManager;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.WorldRoyalUser;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.royalwarserver.world.WorldRoyalWar;
import com.camelgames.royalwarserver.world.WorldRoyalWarManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class RoyalBuffService {
    public static RoyalBuffService instance;

    private GameStorageManager storageManager;

    public RoyalBuffService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public long getShield(long warId, long userId) {
        long shield = 0;
        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(warId);
        if (war != null) {
            RoyalWarBuff item = this.findBuff(warId,  userId, GlobalType.itemRWProtect.id(), 0);
            if (item != null) {
                shield = item.getExpireTime();
            }
        }
        return shield;
    }

    public void removeShield(long userId) {
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(userId);
        if (city != null && city.getWarId() > 0) {
            RoyalWar war = RoyalService.instance.findRoyalWar(city.getWarId());
            if (war != null && war.inFight()) {
                RoyalWarBuff buff = this.findBuff(war.getId(),  userId, GlobalType.itemRWProtect.id(), 0);
                if (buff != null) {
                    this.deleteBuff(buff, true);
                }
            }

            WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserWrite(userId);
            user.setShield(0);
            user.update();

            RoyalMapNodeManager.getInstance(city.getWarId(), city.getBattleField()).syncCityNodeView(city.getWarId(), city.getBattleField(), userId);
        }
    }

    public long getFog(long warId, long userId) {
        long fog = 0;
        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(warId);
        if (war != null) {
            RoyalWarBuff item = this.findBuff(warId, userId, GlobalType.itemRWFog.id(), 0);
            if (item != null) {
                fog = item.getExpireTime();
            }
        }
        return fog;
    }

//    public Map<Integer, Integer> getItemBattleEffects(long userId, long warId) {
//        Map<Integer, Integer> map = Maps.newHashMap();
//        if (warId > 0) {
//            List<TechEffectType> techs = Lists.newArrayList(TechEffectType.battleAtt, TechEffectType.battleDef, TechEffectType.battleHp);
//            for (TechEffectType tech : techs) {
//                int effectValue = 0;
//                WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(warId);
//                List<RoyalWarBuff> items = this.findBuffs(war.getId(), userId, war.getStatus());
//                for (RoyalWarBuff item : items) {
//                    if (item.getExpireTime() <= Time.nowLong()) {
//                        continue;
//                    }
//                    int effectGid = ItemConfManager.getInstance().getItemConf(item.getGid()).getEffectGid();
//                    if (effectGid == tech.id()) {
//                        effectValue += ItemConfManager.getInstance().getItemLevelConf(item.getGid(), item.getLevel()).getEffectValue1() * item.getCount();
//                    }
//                }
//                if (effectValue > 0)
//                    map.put(tech.id(), effectValue);
//            }
//        }
//        return map;
//    }
    
    public Map<Integer, Integer> getSpecialItemBattleEffects(long userId, long warId) {
        Map<Integer, Integer> map = Maps.newHashMap();
        if (warId > 0) {
        	WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(warId);
        	List<RoyalWarBuff> buffs = this.findBuffs(war.getId(), userId);
        	for(RoyalWarBuff buff : buffs) {
        		if (buff.getExpireTime() <= Time.nowLong()) {
                    continue;
                }
        		if(buff.getGid() == GlobalType.itemRW1.id() || buff.getGid() == GlobalType.itemRW6.id()) {
        			RoyalWarItemConf itemConf = ConfigManager.getInstance().getRoyalWarItemConfs().get(buff.getGid());
        			List<Integer> effects = itemConf.getEffect();
        			map = GameUtility.add(map, GameUtility.convertIntListToMap(effects));
        		}
        	}
        	
        }
        return map;
    }

    public List<RoyalWarBuff> findBuffs(long warId, long userId) {
        List<RoyalWarBuff> ret = Lists.newArrayList();
        List<RoyalWarBuff> items = this.storageManager.query(RoyalWarBuff.class, userId);
        for (RoyalWarBuff item : items) {
            if (item.getWarId() == warId) {
                 ret.add(item);
            }
        }
        return ret;
    }
    

    public RoyalWarBuff findBuff(long warId, long userId, int gid, int level) {
        List<RoyalWarBuff> list = this.findBuffs(warId, userId);
        for (RoyalWarBuff buff : list) {
            if (buff.getGid() == gid && buff.getLevel() == level) {
                return buff;
            }
        }
        return null;
    }
    
    public void deleteBuff(RoyalWarBuff buff, boolean syncData) {
        this.storageManager.delete(buff);
        WorldRoyalUserManager.getInstance().refreshUser(buff.getUserId());
        if (syncData) {
            RoyalArmyService.instance.updateViewRWUserData(buff.getUserId());
        }
    }

    public List<Integer> getBubbleBuffGidList() {
        return Lists.newArrayList(GlobalType.itemRWFog.id(), GlobalType.itemRWProtect.id());
    }
    
    public List<Integer> getNeedSyncBuffList(){
    	return Lists.newArrayList(GlobalType.itemRWFog.id(), GlobalType.itemRWProtect.id(),GlobalType.itemRW1.id(),GlobalType.itemRW3.id(),GlobalType.itemRW6.id());
    }

    public List<Integer> getBattleBuffGidList() {
//        return Lists.newArrayList(GlobalType.itemLWHpPlus.id(), GlobalType.itemLWAttackPlus.id(), GlobalType.itemLWExpansionTeam.id());
        return Lists.newArrayList();
    }
    
    public void useBuff(long userId, int gid, int level, int count) {
        WorldRoyalWar war = RoyalService.instance.getCurrentWar(userId);
        if (war == null || !war.inFight()) {
            LoggerService.error("royalWarReward item error user {} not join war", userId);
            return;
        }
        RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(userId, war.getId());
        if (flagUser == null || flagUser.getBattleField() == 0) {
            LoggerService.error("royalWarReward flagUser error user {} flag user null", userId);
            return;
        }
        RoyalWarBuff item = this.findBuff(war.getId(),userId, gid, level);
        long duration = ItemConfManager.getInstance().getItemLevelConf(gid, level).getDuration() * count * Time.Second;
        if (item == null) {
            item = new RoyalWarBuff();
            item.setUserId(userId);
            item.setWarId(war.getId());
            item.setGid(gid);
            item.setLevel(level);
            item.setExpireTime(Time.nowLong() + duration);
            item.setCount(1);
            item.setStatus(war.getStatus());
            this.createBuff(item);
        } else {
            if (getBubbleBuffGidList().contains(gid)) {
                long endTime = 0l;
                if (war.isFight1()) {
                    endTime = war.getFight1End();
                } else if (war.isFight2()) {
                    endTime = war.getFight2End();
                } else if (war.isFight3()) {
                    endTime = war.getFight3End();
                }

                endTime = endTime * Time.Second;
                Assertion.isTrue(item.getExpireTime() <= endTime, RPCErrorType.ErrorDataError, "user %d war %d item protect or fog use too much", userId, war.getId());
            }
            item.setExpireTime(Math.max(Time.nowLong(), item.getExpireTime()) + duration);
            if (getBattleBuffGidList().contains(gid)) {
                item.setCount(item.getCount() + 1);
            }
            this.updateBuff(item);
        }
        if (getBubbleBuffGidList().contains(item.getGid())) {
            RoyalMapNodeManager.getInstance(war.getId(),flagUser.getBattleField()).syncCityNodeView(war.getId(), flagUser.getBattleField(), userId);
        }
        RoyalArmyService.instance.updateViewRWUserData(userId);
    }
    
    public void useBattleBuff(long userId, int gid, int level, int count) {
        WorldRoyalWar war = RoyalService.instance.getCurrentWar(userId);
        if (war == null || !war.inFight()) {
            LoggerService.error("royalWarReward item error user {} not join war", userId);
            return;
        }
        RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(userId, war.getId());
        if (flagUser == null || flagUser.getBattleField() == 0) {
            LoggerService.error("royalWarReward flagUser error user {} flag user null", userId);
            return;
        }
        RoyalWarBuff item = this.findBuff(war.getId(), userId, gid, level);
        RoyalWarItemConf itemConf = ConfigManager.getInstance().getRoyalWarItemConfs().get(gid);
        
        long duration = itemConf.getMinutes() * Time.Minute;
        if (item == null) {
            item = new RoyalWarBuff();
            item.setUserId(userId);
            item.setWarId(war.getId());
            item.setGid(gid);
            item.setLevel(level);
            item.setExpireTime(Time.nowLong() + duration);
            item.setCount(1);
            this.createBuff(item);
        } else {
            item.setExpireTime(Time.nowLong() + duration);
            if (getBattleBuffGidList().contains(gid)) {
                item.setCount(item.getCount() + 1);
            }
            this.updateBuff(item);
        }
        RoyalMapNodeManager.getInstance(war.getId(),flagUser.getBattleField()).syncCityNodeView(war.getId(), flagUser.getBattleField(), userId);
        RoyalArmyService.instance.updateViewRWUserData(userId);
    }

    public void initShield(long warId, long userId, long protectTime) {
        long expireTime = Time.nowLong() + protectTime;
        RoyalWar war = RoyalService.instance.findRoyalWar(warId);
        if (war != null && war.inFight()) {
            RoyalWarBuff buff = this.findBuff(warId,userId, GlobalType.itemRWProtect.id(), 0);
            if (buff == null) {
                buff = new RoyalWarBuff();
                buff.setUserId(userId);
                buff.setWarId(warId);
                buff.setStatus(war.getStatus());
                buff.setGid(GlobalType.itemRWProtect.id());
                buff.setLevel(0);
                buff.setCount(1);
                buff.setExpireTime(expireTime);
                this.createBuff(buff);
            }
        }
    }

    public void createBuff(RoyalWarBuff buff) {
        this.storageManager.create(buff);
        WorldRoyalUserManager.getInstance().refreshUser(buff.getUserId());
        RoyalScheduleEventManager.instance.submit(new RoyalFinishCityBuffEvent(buff));
    }

    public void updateBuff(RoyalWarBuff buff) {
        this.storageManager.update(buff);
        WorldRoyalUserManager.getInstance().refreshUser(buff.getUserId());
        RoyalScheduleEventManager.instance.submit(new RoyalFinishCityBuffEvent(buff));
    }
    
    public int getTroopSoldierLimitPercent(long userId) {
        int effectValue = 0;
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
        if (user.getJoinWarId() > 0) {
            WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(user.getJoinWarId());
            if (war != null) {
                List<RoyalWarBuff> items = this.findBuffs(war.getId(), userId);
                for (RoyalWarBuff item : items) {
                    if (item.getExpireTime() <= Time.nowLong()) {
                        continue;
                    }
                    ItemConf itemConf = ItemConfManager.getInstance().getItemConf(item.getGid());
                    if(itemConf == null)
                    	continue;
                    int effectGid = ItemConfManager.getInstance().getItemConf(item.getGid()).getEffectGid();
                    if (effectGid == TechEffectType.troopSoldierLimitPercent.id()) {
                        effectValue += ItemConfManager.getInstance().getItemLevelConf(item.getGid(), item.getLevel()).getEffectValue1() * item.getCount();
                    }
                }
            }
        }
        return effectValue;
    }

    public List<Integer> findTimeBuffs(long warId, long userId) {
        List<Integer> ret = Lists.newArrayList();
        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(warId);
        if (war != null && war.inFight()) {
            List<RoyalWarBuff> buffs = this.findBuffs(warId, userId);
            for (RoyalWarBuff buff : buffs) {
                if (getBubbleBuffGidList().contains(buff.getGid()) || buff.getGid() == GlobalType.itemRW3.id()) {
                    ret.add(buff.getGid());
                    ret.add(buff.getLevel());
                    ret.add(buff.getTimeLeft());
                }
            }
        }
        return ret;
    }

    public List<Integer> findAttackBuffs(long warId, long userId) {
        List<Integer> ret = Lists.newArrayList();
        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(warId);
        if (war != null && war.inFight()) {
            List<RoyalWarBuff> buffs = this.findBuffs(warId, userId);
            for (RoyalWarBuff buff : buffs) {
                if (getBattleBuffGidList().contains(buff.getGid())) {
                    ret.add(buff.getGid());
                    ret.add(buff.getLevel());
                    ret.add(buff.getCount());
                    ret.add(ItemConfManager.getInstance().getItemLevelConf(buff.getGid(), buff.getLevel()).getEffectValue1() * buff.getCount());
                }
            }
        }
        return ret;
    }

    public void processLogin(long userId) {
        WorldRoyalUser wu = WorldRoyalUserManager.getInstance().getUserRead(userId);
        if (wu.getJoinWarId() > 0) {
            WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(wu.getJoinWarId());
            if (war != null && war.inFight()) {
                List<RoyalWarBuff> buffs = this.findBuffs(war.getId(), userId);
                for (RoyalWarBuff buff : buffs) {
                    if (buff.isExpired()) {
                        this.deleteBuff(buff, true);
                    } else {
                        RoyalScheduleEventManager.instance.submit(new RoyalFinishCityBuffEvent(buff));
                    }
                }
            }
        }
    }
}
