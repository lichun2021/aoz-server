package com.camelgames.doomsdayserver.service.alliance;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceBuff;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AlliancePopularityEffectConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.schedule.FinishAllianceBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AllianceBuffService {
    public static AllianceBuffService instance;
    protected GameStorageManager storageManager;

    public AllianceBuffService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(AllianceBuff t) {
        this.storageManager.create(t);
    }

    public void delete(AllianceBuff t) {
        this.storageManager.delete(t);
    }

    public void update(AllianceBuff t) {
        this.storageManager.update(t);
    }

    public List<AllianceBuff> queryAllianceBuffs(long allianceId) {
        List<AllianceBuff> buffList = this.storageManager.query(AllianceBuff.class, allianceId);
        return buffList;
    }

    public AllianceBuff findBuff(long allianceId, int gid) {
        for (AllianceBuff b : queryAllianceBuffs(allianceId)) {
            if (b.getGid() == gid) {
                return b;
            }
        }
        return null;
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo user) {
        if (user.hasAlliance()) {
            Map<Integer, Integer> map = new HashMap<Integer, Integer>();
            for (AllianceBuff buff: this.queryAllianceBuffs(user.getAllianceId())) {
                if (buff.isTakeEffect()) {
                    ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(buff.getGid(), buff.getLevel());
                    List<Integer> effects = levelConf.getEffects();
                    if (effects != null) {
                        for (int i = 0; i < effects.size(); i += 2) {
                            GameUtility.addAnyValue(map, effects.get(i), effects.get(i + 1));
                        }
                    }
                }
            }
            return map;
        } else {
            return null;
        }
    }
    
    public void asyncAddAllianceBuff(final long allianceId, final int gid, final int level) {
        asyncAddAllianceBuff(allianceId, gid, level, 0);
    }

    public void asyncAddAllianceBuff(final long allianceId, final int gid, final int level, long time) {
        ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        Assertion.isTrue(levelConf != null, "can not find item level conf!allianceId=%d, gid=%d, level=%d", allianceId, gid, level);
        // true走配置里的时间 false指定过期时间
        final boolean confTime;
        if (time <= 0) {
            time = levelConf.getDuration() * Time.Second;
            confTime = true;
        } else {
            confTime = false;
        }
        final long t = time;

        //使用schedule event 的主要原因是因为会锁联盟，担心冲突
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                addAllianceBuff(allianceId, gid, level, t, confTime);
            }
        });
    }
    
    public void addAllianceBuff(long allianceId, int gid, int level, long time) {
        addAllianceBuff(allianceId, gid, level, time, true);
    }

    public void addAllianceBuff(long allianceId, int gid, int level, long time, boolean confTime) {
        WorldAllianceLockManager.getInstance().lockAlliance(allianceId);
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        if (alliance == null) {
            LoggerService.error("add alliance buff failed! can not find alliance!alliance={}", allianceId);
            return;
        }
        Assertion.isTrue(GlobalType.isAllianceCitySkin(gid) || GlobalType.isAllianceFlagSkin(gid) || GlobalType.isAllianceCityEffectSkin(gid)|| GlobalType.isAllianceFlagIconBox(gid), "not alliance buff gid!allianceId=%d, gid=%d", allianceId,
                gid);
        List<AllianceBuff> buffs = this.queryAllianceBuffs(allianceId);
        AllianceBuff buff = null;
        for (AllianceBuff b : buffs) {
            if (b.getGid() == gid) {
                buff = b;
            } else if ((GlobalType.isAllianceCitySkin(b.getGid()) && GlobalType.isAllianceCitySkin(gid))
                    || (GlobalType.isAllianceFlagSkin(b.getGid()) && GlobalType.isAllianceFlagSkin(gid))
                    || (GlobalType.isAllianceCityEffectSkin(b.getGid()) && GlobalType.isAllianceCityEffectSkin(gid))
                    || (GlobalType.isAllianceFlagIconBox(b.getGid()) && GlobalType.isAllianceFlagIconBox(gid))) {
                b.setDefaultSkin(false);
                this.update(b);
            }
        }
        long expTime = confTime ? Time.nowLong() + time : time;
        if (buff == null) {
            buff = new AllianceBuff();
            buff.setAllianceId(allianceId);
            buff.setGid(gid);
            buff.setLevel(level);
            buff.setDefaultSkin(true);
            buff.setExpireTime(expTime);
            this.create(buff);
        } else {
            buff.setExpireTime(expTime);
            buff.setDefaultSkin(true);
            this.update(buff);
        }
        ScheduleEventManager.instance.submit(new FinishAllianceBuffEvent(allianceId, gid, buff.getExpireTime()));
        activeFlagIconBoxBuff(allianceId);
        AllianceService.instance.refreshAllianceMembersEffects(allianceId);
        WorldAllianceManager.getInstance().refreshAlliance(allianceId);
    }

    // 通过联盟声望获取的此类buff, 联盟可能已有多个未过期的, 须让最高等级的生效
    public void activeFlagIconBoxBuff(long allianceId) {
        List<AllianceBuff> allianceBuffs = queryAllianceBuffs(allianceId);
        Map<Integer, Integer> buffLevelMap = Maps.newHashMap();
        for (AllianceBuff allianceBuff : allianceBuffs) {
            if (GlobalType.isAllianceFlagIconBox(allianceBuff.getGid())) {
                allianceBuff.setDefaultSkin(false);
                update(allianceBuff);
                if (allianceBuff.getExpireTime() <= Time.nowLong()) {
                    continue;
                }
                AlliancePopularityEffectConf effectConf = ConfigManager.getInstance().getAlliancePopularityEffectConfMap().get(allianceBuff.getGid());
                if (effectConf == null) {
                    continue;
                }
                buffLevelMap.put(allianceBuff.getGid(), effectConf.getPickEffect().size());
            }
        }
        if (!buffLevelMap.isEmpty()) {
            Map.Entry<Integer, Integer> highLevelBuffEntry = buffLevelMap.entrySet().stream().max(Comparator.comparingInt(Map.Entry::getValue)).get();
            AllianceBuff highLevelBuff = findBuff(allianceId, highLevelBuffEntry.getKey());
            if (highLevelBuff != null) {
                highLevelBuff.setDefaultSkin(true);
                update(highLevelBuff);
            }
        }
    }

    public void changeFlagIconBox(long allianceId, int oldGid) {
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        if (allianceInfo == null) {
            return;
        }
        List<Integer> icon = GameUtility.convertStringToList(allianceInfo.getFlagBuffIcon(), Integer.TYPE);
        allianceInfo.setFlagBuffIcon("");
        AllianceService.instance.update(allianceInfo);
        // 第n档的特效时间到了, 自动切换到n-1档特效
        int order = 0;
        Map<Integer, Integer> orderGidMap = ConfigManager.getInstance().getAlliancePopularityEffectGidOrderByCount();
        for (Map.Entry<Integer, Integer> conf : orderGidMap.entrySet()) {
            if (conf.getValue() == oldGid) {
                order = conf.getKey() - 1;
                break;
            }
        }
        for (; order > 0; order--) {
            Integer nextGid = orderGidMap.get(order);
            AllianceBuff nextBuff = AllianceBuffService.instance.findBuff(allianceId, nextGid);
            if (nextBuff != null && nextBuff.getExpireTime() > Time.nowLong()) {
                nextBuff.setDefaultSkin(true);
                AllianceBuffService.instance.update(nextBuff);
                AlliancePopularityEffectConf conf = ConfigManager.getInstance().getAlliancePopularityEffectConfMap().get(nextBuff.getGid());
                if (conf != null) {
                    int effect = Collections.max(conf.getPickEffect());
                    int color = 1;
                    if (!icon.isEmpty()) {
                        color = icon.get(0);
                    }
                    AllianceService.instance.setAllianceFlagIconBox(allianceId, color, effect);
                    ScheduleEventManager.instance.submit(new FinishAllianceBuffEvent(allianceId, nextBuff.getGid(), nextBuff.getExpireTime()));
                    LoggerService.debug("Alliance {} change flag icon box buff. expired buff {}, activate buff {}", allianceId, oldGid, nextBuff.getGid());
                }
                break;
            }
        }
    }

    public void leaveAlliance(UserInfo userInfo) {
        CityService.instance.refreshUserEffects(userInfo);
    }

    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<AllianceBuff> resultList = dbTool.findAll(AllianceBuff.class);
        for (AllianceBuff b : resultList) {
            ScheduleEventManager.instance.submit(new FinishAllianceBuffEvent(b.getAllianceId(), b.getGid(), b.getExpireTime()));
        }
    }

    public String getAllianceCustomFlag(String flag, long customFlag, int customFlagEffect) {
        if (customFlag != AllianceInfo.NoCustomFlag) {
            int flagEffect = customFlagEffect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect : customFlagEffect;
            return flag + ";" + customFlag + "," + flagEffect;
        }
        return flag;
    }
}
