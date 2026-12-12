package com.camelgames.legendwarserver.service;

import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.bean.LegendWarBuff;
import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.schedule.LegendFinishCityBuffEvent;
import com.camelgames.legendwarserver.schedule.LegendScheduleEventManager;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.legendwarserver.world.WorldLegendWar;
import com.camelgames.legendwarserver.world.WorldLegendWarManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class LegendBuffService {

    public static LegendBuffService instance;

    private GameStorageManager storageManager;

    public LegendBuffService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createBuff(LegendWarBuff buff) {
        this.storageManager.create(buff);
        WorldLegendUserManager.getInstance().refreshUser(buff.getUserId());
        LegendScheduleEventManager.instance.submit(new LegendFinishCityBuffEvent(buff));
    }

    public void updateBuff(LegendWarBuff buff) {
        this.storageManager.update(buff);
        WorldLegendUserManager.getInstance().refreshUser(buff.getUserId());
        LegendScheduleEventManager.instance.submit(new LegendFinishCityBuffEvent(buff));
    }

    public void deleteBuff(LegendWarBuff buff, boolean syncData) {
        this.storageManager.delete(buff);
        WorldLegendUserManager.getInstance().refreshUser(buff.getUserId());
        if (syncData) {
            LegendArmyService.instance.updateViewLWUserData(buff.getUserId());
        }
    }

    public void processLogin(long userId) {
        WorldLegendUser wu = WorldLegendUserManager.getInstance().getUserRead(userId);
        if (wu.getJoinWarId() > 0) {
            WorldLegendWar war = WorldLegendWarManager.getInstance().getWarRead(wu.getJoinWarId());
            if (war != null && war.inFight()) {
                List<LegendWarBuff> buffs = this.findBuffs(war.getId(), userId, war.getStatus());
                for (LegendWarBuff buff : buffs) {
                    if (buff.isExpired()) {
                        this.deleteBuff(buff, true);
                    } else {
                        LegendScheduleEventManager.instance.submit(new LegendFinishCityBuffEvent(buff));
                    }
                }
            }
        }
    }

    public List<LegendWarBuff> findBuffs(long warId, long userId) {
        List<LegendWarBuff> ret = Lists.newArrayList();
        WorldLegendWar war = WorldLegendWarManager.getInstance().getWarRead(warId);
        if (war != null) {
            List<LegendWarBuff> list = this.storageManager.query(LegendWarBuff.class, userId);
            for (LegendWarBuff buff : list) {
                if (buff.getWarId() == warId && buff.getStatus() == war.getStatus()) {
                    ret.add(buff);
                }
            }
        }
        return ret;
    }

    public LegendWarBuff findBuff(long warId, LegendWarStatus status, long userId, int gid, int level) {
        List<LegendWarBuff> list = this.findBuffs(warId, userId);
        for (LegendWarBuff buff : list) {
            if (buff.getStatus() == status && buff.getGid() == gid && buff.getLevel() == level) {
                return buff;
            }
        }
        return null;
    }

    public long getFog(long warId, long userId) {
        long fog = 0;
        WorldLegendWar war = WorldLegendWarManager.getInstance().getWarRead(warId);
        if (war != null) {
            LegendWarBuff item = this.findBuff(warId, war.getStatus(), userId, GlobalType.itemLWFog.id(), 0);
            if (item != null) {
                fog = item.getExpireTime();
            }
        }
        return fog;
    }

    public long getShield(long warId, long userId) {
        long shield = 0;
        WorldLegendWar war = WorldLegendWarManager.getInstance().getWarRead(warId);
        if (war != null) {
            LegendWarBuff item = this.findBuff(warId, war.getStatus(), userId, GlobalType.itemLWProtect.id(), 0);
            if (item != null) {
                shield = item.getExpireTime();
            }
        }
        return shield;
    }

    public void initShield(long warId, long userId) {
        LegendWar war = LegendService.instance.findLegendWar(warId);
        if (war != null && war.inFight()) {
            LegendWarBuff buff = this.findBuff(warId, war.getStatus(), userId, GlobalType.itemLWProtect.id(), 0);
            if (buff == null) {
                buff = new LegendWarBuff();
                buff.setUserId(userId);
                buff.setWarId(warId);
                buff.setGid(GlobalType.itemLWProtect.id());
                buff.setLevel(0);
                buff.setCount(1);
                buff.setStatus(war.getStatus());
                buff.setExpireTime(Time.nowLong() + GlobalConf.instance.getLegendWarCityProtectTime() * Time.Second);
                this.createBuff(buff);
            }
        }
    }

    public void removeShield(long userId) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(userId);
        if (city != null && city.getWarId() > 0) {
            LegendWar war = LegendService.instance.findLegendWar(city.getWarId());
            if (war != null && war.inFight()) {
                LegendWarBuff buff = this.findBuff(war.getId(), war.getStatus(), userId, GlobalType.itemLWProtect.id(), 0);
                if (buff != null) {
                    this.deleteBuff(buff, true);
                }
            }
            WorldLegendUserManager.getInstance().refreshUser(userId);
            LegendMapNodeManager.getInstance(city.getWarId()).syncCityNodeView(userId);
        }
    }

    public List<Integer> findTimeBuffs(long warId, long userId) {
        List<Integer> ret = Lists.newArrayList();
        WorldLegendWar war = WorldLegendWarManager.getInstance().getWarRead(warId);
        if (war != null && war.inFight()) {
            List<LegendWarBuff> buffs = this.findBuffs(warId, userId, war.getStatus());
            for (LegendWarBuff buff : buffs) {
                if (getBubbleBuffGidList().contains(buff.getGid())) {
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
        WorldLegendWar war = WorldLegendWarManager.getInstance().getWarRead(warId);
        if (war != null && war.inFight()) {
            List<LegendWarBuff> buffs = this.findBuffs(warId, userId, war.getStatus());
            for (LegendWarBuff buff : buffs) {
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

    public List<LegendWarBuff> findBuffs(long warId, long userId, LegendWarStatus status) {
        List<LegendWarBuff> ret = Lists.newArrayList();
        List<LegendWarBuff> items = this.storageManager.query(LegendWarBuff.class, userId);
        for (LegendWarBuff item : items) {
            if (item.getWarId() == warId && item.getStatus() == status) {
                ret.add(item);
            }
        }
        return ret;
    }

    public int getTroopSoldierLimitPercent(long userId) {
        int effectValue = 0;
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        if (user.getJoinWarId() > 0) {
            WorldLegendWar war = WorldLegendWarManager.getInstance().getWarRead(user.getJoinWarId());
            List<LegendWarBuff> items = this.findBuffs(war.getId(), userId, war.getStatus());
            for (LegendWarBuff item : items) {
                if (item.getExpireTime() <= Time.nowLong()) {
                    continue;
                }
                int effectGid = ItemConfManager.getInstance().getItemConf(item.getGid()).getEffectGid();
                if (effectGid == TechEffectType.troopSoldierLimitPercent.id()) {
                    effectValue += ItemConfManager.getInstance().getItemLevelConf(item.getGid(), item.getLevel()).getEffectValue1() * item.getCount();
                }
            }
        }
        return effectValue;
    }

    public Map<Integer, Integer> getItemBattleEffects(long userId, long warId) {
        Map<Integer, Integer> map = Maps.newHashMap();
        if (warId > 0) {
            List<TechEffectType> techs = Lists.newArrayList(TechEffectType.battleAtt, TechEffectType.battleDef, TechEffectType.battleHp);
            for (TechEffectType tech : techs) {
                int effectValue = 0;
                WorldLegendWar war = WorldLegendWarManager.getInstance().getWarRead(warId);
                List<LegendWarBuff> items = this.findBuffs(war.getId(), userId, war.getStatus());
                for (LegendWarBuff item : items) {
                    if (item.getExpireTime() <= Time.nowLong()) {
                        continue;
                    }
                    int effectGid = ItemConfManager.getInstance().getItemConf(item.getGid()).getEffectGid();
                    if (effectGid == tech.id()) {
                        effectValue += ItemConfManager.getInstance().getItemLevelConf(item.getGid(), item.getLevel()).getEffectValue1() * item.getCount();
                    }
                }
                if (effectValue > 0)
                    map.put(tech.id(), effectValue);
            }
        }
        return map;
    }

    public void useBuff(long userId, int gid, int level, int count) {
        WorldLegendWar war = LegendService.instance.getCurrentWar(userId);
        if (war == null || !war.inFight()) {
            LoggerService.error("legend_war reward item error user {} not join war", userId);
            return;
        }
        LegendWarBuff item = this.findBuff(war.getId(), war.getStatus(), userId, gid, level);
        long duration = ItemConfManager.getInstance().getItemLevelConf(gid, level).getDuration() * count * Time.Second;
        if (item == null) {
            item = new LegendWarBuff();
            item.setUserId(userId);
            item.setWarId(war.getId());
            item.setStatus(war.getStatus());
            item.setGid(gid);
            item.setLevel(level);
            item.setExpireTime(Time.nowLong() + duration);
            item.setCount(1);
            this.createBuff(item);
        } else {
        	
            if (getBubbleBuffGidList().contains(gid)) {
                long endTime = 0l;
                switch (war.getStatus()) {
                case Fight1:
                    endTime = war.getFight1End();
                    break;
                case Fight2:
                    endTime = war.getFight2End();
                    break;
                case Fight3:
                    endTime = war.getFight3End();
                    break;
                case Fight4:
                    endTime = war.getFight4End();
                    break;
                default:
                    break;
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
            LegendMapNodeManager.getInstance(war.getId()).syncCityNodeView(userId);
        }
        LegendArmyService.instance.updateViewLWUserData(userId);
    }

    public List<Integer> getBubbleBuffGidList() {
        return Lists.newArrayList(GlobalType.itemLWFog.id(), GlobalType.itemLWProtect.id());
    }

    public List<Integer> getBattleBuffGidList() {
        return Lists.newArrayList(GlobalType.itemLWHpPlus.id(), GlobalType.itemLWAttackPlus.id(), GlobalType.itemLWExpansionTeam.id());
    }

    public List<Integer> getFogOrProtectGidList() {
        return Lists.newArrayList(GlobalType.itemLWProtect.id(), GlobalType.itemLWFog.id());
    }

}
