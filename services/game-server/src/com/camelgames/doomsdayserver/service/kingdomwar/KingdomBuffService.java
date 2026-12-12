package com.camelgames.doomsdayserver.service.kingdomwar;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomBuff;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.schedule.FinishKingdomBuffEvent;
import com.camelgames.doomsdayserver.schedule.LoadKingdomBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarOfficerManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalOfficerManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class KingdomBuffService {
    
    private List<KingdomBuff> buffs = Lists.newArrayList();

    public static KingdomBuffService instance;
    protected GameStorageManager storageManager;

    public KingdomBuffService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(KingdomBuff t) {
        this.storageManager.create(t);
    }

    public void delete(KingdomBuff t) {
        this.storageManager.delete(t);
    }

    public void update(KingdomBuff t) {
        this.storageManager.update(t);
    }

    public List<KingdomBuff> findAllBuff() {
        return this.storageManager.getDbTool().findAll(KingdomBuff.class);
    }
    
    public List<KingdomBuff> findAllBuffFromCache() {
        return this.buffs;
    }
    
    public KingdomBuff findBuff(int gid) {
        return this.storageManager.get(KingdomBuff.class, gid);
    }
    
    public Map<Integer, Integer> getTechEffectMap(List<KingdomBuff> buffs) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        if (buffs == null) {
            return map;
        }
        for (KingdomBuff buff : buffs) {
            if (buff.isTakeEffect()) {
                ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(buff.getGid(), buff.getLevel());
                GameUtility.addAnyValue(map, levelConf.getEffects2());
                GameUtility.addAnyValue(map, levelConf.getEffects3());
            }
        }
        return map;
    }
    
    public List<KingdomBuff> findAllBuff(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if(user == null) {
            return Lists.newArrayList();
        }
        List<KingdomBuff> buffs = Lists.newArrayList();
        if (user.getFromServerId() == ConstantConfig.server_id) {
            return this.buffs;
        } else {
            SpaceWar stWar = SpaceWarService.instance.getCurrentWar();
            if (stWar != null && stWar.isFight()) {
                buffs = SpaceWarOfficerManager.instance.getKingdomBuff();
            }
            SuperCarnivalWar scWar = SuperCarnivalService.instance.getCurrentWar();
            if (scWar != null && scWar.isFight()) {
                buffs = SuperCarnivalOfficerManager.instance.getKingdomBuff();
            }
        }
        return buffs;
    }
    
    public void addKingdomBuff(int gid, int level, long time) {
        Assertion.isTrue(GlobalType.isServerEffectSkin(gid), "not kingdom buff gid! gid=%d", gid);
        List<KingdomBuff> buffs = this.findAllBuff();
        KingdomBuff buff = null;
        for (KingdomBuff b : buffs) {
            if (b.getGid() == gid) {
                buff = b;
            } else if (GlobalType.isServerEffectSkin(b.getGid()) && GlobalType.isServerEffectSkin(gid)) {
                b.setDefaultSkin(false);
                this.update(b);
            }
        }
        if (buff == null) {
            buff = new KingdomBuff();
            buff.setGid(gid);
            buff.setLevel(level);
            buff.setDefaultSkin(true);
            buff.setExpireTime(Time.nowLong() + time);
            this.create(buff);
        } else {
            buff.setExpireTime(Time.nowLong() + time);
            buff.setDefaultSkin(true);
            this.update(buff);
        }
        this.loadKingdomBuffs();
        ScheduleEventManager.instance.submit(new FinishKingdomBuffEvent(buff.getGid(), buff.getExpireTime()));
        List<Long> users = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : users) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            CityService.instance.refreshUserEffects(user);
        }
    }
    
    public void onBootstrap() {
        this.loadKingdomBuffs();
        for (KingdomBuff buff : buffs) {
            ScheduleEventManager.instance.submit(new FinishKingdomBuffEvent(buff.getGid(), buff.getExpireTime()));
        }
        ScheduleEventManager.instance.submitWithFixedDelay(new LoadKingdomBuffEvent(), Time.Minute, 5 * Time.Second);
    }
    
    public void loadKingdomBuffs() {
        this.buffs = this.findAllBuff();
    }
    
}
