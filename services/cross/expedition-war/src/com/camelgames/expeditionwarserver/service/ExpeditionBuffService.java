package com.camelgames.expeditionwarserver.service;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ExpeditionWarItemConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.expeditionwarserver.GameStorageManager;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarBuff;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarPrepareAllianceSkill;
import com.camelgames.expeditionwarserver.schedule.ExpeditionFinishCityBuffEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionScheduleEventManager;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWar;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWarManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class ExpeditionBuffService {

    public static ExpeditionBuffService instance;

    private GameStorageManager storageManager;

    public ExpeditionBuffService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createBuff(ExpeditionWarBuff buff) {
        this.storageManager.create(buff);
        WorldExpeditionUserManager.getInstance().refreshUser(buff.getUserId());
        ExpeditionScheduleEventManager.instance.submit(new ExpeditionFinishCityBuffEvent(buff));
    }

    public void updateBuff(ExpeditionWarBuff buff) {
        this.storageManager.update(buff);
        WorldExpeditionUserManager.getInstance().refreshUser(buff.getUserId());
        ExpeditionScheduleEventManager.instance.submit(new ExpeditionFinishCityBuffEvent(buff));
    }

    public void deleteBuff(ExpeditionWarBuff buff, boolean syncData) {
        this.storageManager.delete(buff);
        WorldExpeditionUserManager.getInstance().refreshUser(buff.getUserId());
        if (syncData) {
            ExpeditionArmyService.instance.updateViewEWUserData(buff.getUserId());
        }
    }

    public void leaveWar(long warId, long userId) {
        List<ExpeditionWarBuff> buffs = this.findBuffs(warId, userId);
        for (ExpeditionWarBuff buff : buffs) {
            deleteBuff(buff, false);
        }
    }

    public void processLogin(long userId) {
        WorldExpeditionUser wu = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        if (wu.getJoinWarId() > 0) {
            WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(wu.getJoinWarId());
            if (war != null && war.inFight()) {
                List<ExpeditionWarBuff> buffs = this.findBuffs(war.getId(), userId, war.getWarStatus());
                for (ExpeditionWarBuff buff : buffs) {
                    if (buff.isExpired()) {
                        this.deleteBuff(buff, true);
                    } else {
                        ExpeditionScheduleEventManager.instance.submit(new ExpeditionFinishCityBuffEvent(buff));
                    }
                }
            }
        }
    }

    public List<ExpeditionWarBuff> findBuffsByWarId(long warId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + ExpeditionWarBuff.EntryTableName + " where war_id=" + warId, ExpeditionWarBuff.class,
                new Object[] {});
    }

    public List<ExpeditionWarBuff> findBuffs(long warId, long userId) {
        List<ExpeditionWarBuff> ret = Lists.newArrayList();
        WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(warId);
        if (war != null) {
            List<ExpeditionWarBuff> list = this.storageManager.query(ExpeditionWarBuff.class, userId);
            for (ExpeditionWarBuff buff : list) {
                if (buff.getWarId() == warId && buff.getStatus() == war.getWarStatus()) {
                    ret.add(buff);
                }
            }
        }
        return ret;
    }

    public ExpeditionWarBuff findBuff(long warId, ExpeditionWarStatus status, long userId, int gid, int level) {
        List<ExpeditionWarBuff> list = this.findBuffs(warId, userId);
        for (ExpeditionWarBuff buff : list) {
            if (buff.getStatus() == status && buff.getGid() == gid && buff.getLevel() == level) {
                return buff;
            }
        }
        return null;
    }

    public long getFog(long warId, long userId) {
        long fog = 0;
        WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(warId);
        if (war != null) {
            ExpeditionWarBuff item = this.findBuff(warId, war.getWarStatus(), userId, GlobalType.itemEWFog.id(), 0);
            if (item != null) {
                fog = item.getExpireTime();
            }
        }
        return fog;
    }

    public long getShield(long warId, long userId) {
        long shield = 0;
        WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(warId);
        if (war != null) {
            ExpeditionWarBuff item = this.findBuff(warId, war.getWarStatus(), userId, GlobalType.itemEWProtect.id(), 0);
            if (item != null) {
                shield = item.getExpireTime();
            }
        }
        return shield;
    }

    public void removeShield(long userId) {
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(userId);
        if (city != null && city.getWarId() > 0) {
            ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(city.getWarId());
            if (war != null && war.inFight()) {
                ExpeditionWarBuff buff = this.findBuff(war.getId(), war.getWarStatus(), userId, GlobalType.itemEWProtect.id(), 0);
                if (buff != null) {
                    this.deleteBuff(buff, true);
                }
            }
            WorldExpeditionUserManager.getInstance().refreshUser(userId);
            ExpeditionMapNodeManager.getInstance(city.getWarId()).syncCityNodeView(userId);
        }
    }

    public List<Integer> findBubbleBuffs(long warId, long userId, long allianceId) {
        List<Integer> ret = Lists.newArrayList();
        WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(warId);
        if (war != null && war.inFight()) {
            List<ExpeditionWarBuff> buffs = this.findBuffs(warId, userId, war.getWarStatus());
            for (ExpeditionWarBuff buff : buffs) {
                if (getBubbleBuffGids().contains(buff.getGid()) || buff.getGid() == GlobalType.itemEWAttackScore.id()) {
                    ret.add(buff.getGid());
                    ret.add(buff.getLevel());
                    ret.add(buff.getTimeLeft());
                }
            }

            // 增加可能存在的联盟备战技能buff
            List<ExpeditionWarPrepareAllianceSkill> allianceSkill = ExpeditionService.instance.getExpeditionWarPrepareAllianceSkill(allianceId, warId);
            if (!allianceSkill.isEmpty()) {
                ExpeditionWarPrepareAllianceSkill skill = allianceSkill.get(0);
                if (Time.nowLong() < skill.getExpireTime()) {
                    ret.add(skill.getSkillGid());
                    ret.add(0);
                    ret.add(skill.getTimeLeft());
                }
            }
        }
        return ret;
    }

    public List<ExpeditionWarBuff> findBuffs(long warId, long userId, ExpeditionWarStatus status) {
        List<ExpeditionWarBuff> ret = Lists.newArrayList();
        List<ExpeditionWarBuff> items = this.storageManager.query(ExpeditionWarBuff.class, userId);
        for (ExpeditionWarBuff item : items) {
            if (item.getWarId() == warId && item.getStatus() == status) {
                ret.add(item);
            }
        }
        return ret;
    }

    public int getTroopSoldierLimitPercent(long userId) {
        int effectValue = 0;
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        if (user.getJoinWarId() > 0) {
            WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(user.getJoinWarId());
            List<ExpeditionWarBuff> items = this.findBuffs(war.getId(), userId, war.getWarStatus());
            for (ExpeditionWarBuff item : items) {
                if (item.getExpireTime() <= Time.nowLong()) {
                    continue;
                }
                ItemConf itemConf = ItemConfManager.getInstance().getItemConf(item.getGid());
                if(itemConf != null) {
                	 int effectGid = ItemConfManager.getInstance().getItemConf(item.getGid()).getEffectGid();
                     if (effectGid == TechEffectType.troopSoldierLimitPercent.id()) {
                         effectValue += ItemConfManager.getInstance().getItemLevelConf(item.getGid(), item.getLevel()).getEffectValue1() * item.getCount();
                     }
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
                WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(warId);
                List<ExpeditionWarBuff> items = this.findBuffs(war.getId(), userId, war.getWarStatus());
                for (ExpeditionWarBuff item : items) {
                    if (item.getExpireTime() <= Time.nowLong()) {
                        continue;
                    }
                    ItemConf itemConf = ItemConfManager.getInstance().getItemConf(item.getGid());
                    if(itemConf != null) {
                    	int effectGid = itemConf.getEffectGid();
                    	if (effectGid == tech.id()) {
                            effectValue += ItemConfManager.getInstance().getItemLevelConf(item.getGid(), item.getLevel()).getEffectValue1() * item.getCount();
                        }
                    }
                }
                if (effectValue > 0)
                    map.put(tech.id(), effectValue);
            }
        }
        return map;
    }

    public void useBuff(long userId, int gid, int level, int count) {
        WorldExpeditionWar war = ExpeditionService.instance.getCurrentWar(userId);
        if (war == null || !war.inFight()) {
            LoggerService.error("expedition_war reward item error user {} not join war", userId);
            return;
        }
        ExpeditionWarBuff item = this.findBuff(war.getId(), war.getWarStatus(), userId, gid, level);
        long duration = ItemConfManager.getInstance().getItemLevelConf(gid, level).getDuration() * count * Time.Second;
        if (item == null) {
            item = new ExpeditionWarBuff();
            item.setUserId(userId);
            item.setWarId(war.getId());
            item.setStatus(war.getWarStatus());
            item.setGid(gid);
            item.setLevel(level);
            item.setExpireTime(Time.nowLong() + duration);
            item.setCount(1);
            this.createBuff(item);
        } else {
            item.setExpireTime(Math.max(Time.nowLong(), item.getExpireTime()) + duration);
            this.updateBuff(item);
        }
        if (getBubbleBuffGids().contains(item.getGid())) {
            ExpeditionMapNodeManager.getInstance(war.getId()).syncCityNodeView(userId);
        }
        ExpeditionArmyService.instance.updateViewEWUserData(userId);
    }
    
    //新增远征道具不在通用道具表中
    public void useEWItemBuff(long userId, int gid, int level, int count) {
        WorldExpeditionWar war = ExpeditionService.instance.getCurrentWar(userId);
        if (war == null || !war.inFight()) {
            LoggerService.error("expedition_war reward item error user {} not join war", userId);
            return;
        }
        ExpeditionWarBuff item = this.findBuff(war.getId(), war.getWarStatus(), userId, gid, level);
        ExpeditionWarItemConf itemConf = ConfigManager.getInstance().getExpeditionItemConfMap().get(gid);
        long duration = itemConf.getMinutes() * Time.Minute;
        if (item == null) {
            item = new ExpeditionWarBuff();
            item.setUserId(userId);
            item.setWarId(war.getId());
            item.setStatus(war.getWarStatus());
            item.setGid(gid);
            item.setLevel(level);
            item.setExpireTime(Time.nowLong() + duration);
            item.setCount(1);
            this.createBuff(item);
        } else {
            item.setExpireTime(Math.max(Time.nowLong(), item.getExpireTime()) + duration);
            this.updateBuff(item);
        }
        if (getBubbleBuffGids().contains(item.getGid())) {
            ExpeditionMapNodeManager.getInstance(war.getId()).syncCityNodeView(userId);
        }
        ExpeditionArmyService.instance.updateViewEWUserData(userId);
    }

    public List<Integer> getBubbleBuffGids() {
        return Lists.newArrayList(GlobalType.itemEWProtect.id(), GlobalType.itemEWFog.id());
    }

    public void initShield(long warId, long userId) {
        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
        if (war != null && war.inFight()) {
            ExpeditionWarBuff buff = this.findBuff(war.getId(), war.getWarStatus(), userId, GlobalType.itemEWProtect.id(), 0);
            if (buff == null) {
                buff = new ExpeditionWarBuff();
                buff.setUserId(userId);
                buff.setWarId(warId);
                buff.setGid(GlobalType.itemEWProtect.id());
                buff.setLevel(0);
                buff.setCount(1);
                buff.setStatus(war.getWarStatus());
                buff.setExpireTime(Time.nowLong() + GlobalConf.instance.getExpeditionWarCityProtectTime() * Time.Second);
                this.createBuff(buff);
            }
        }
    }

}
