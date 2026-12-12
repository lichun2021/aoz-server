package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCityBuff;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.FinishProtectCityOfflineEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class CityBuffService {

    public static CityBuffService instance;

    protected GameStorageManager storageManager;

    public CityBuffService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(CityBuff t) {
        this.storageManager.create(t);
        CommonResponse.addCreateView(t.getUserId(), ViewService.instance.createViewCityBuff(t));
        WorldUserManager.getInstance().refreshUser(t.getUserId());

        CityBuffService.instance.startFinishProtectCityOfflineEvent(t);
        addCityBuffLog(t, "create");
        OfflineMsgODManager.tryPushCreateBuffExpireMsg(t.getUserId(), t.getGid(), t.getExpireTime());
    }

    public CityBuff createBuff(long userId, int gid, int level, long expireTime) {
        CityBuff newBuff = new CityBuff();
        newBuff.setUserId(userId);
        newBuff.setGid(gid);
        newBuff.setLevel(level);
        newBuff.setExpireTime(expireTime);
        CityBuffService.instance.create(newBuff);
        return newBuff;
    }

    public void delete(CityBuff t) {
        this.storageManager.delete(t);
        WorldUserManager.getInstance().refreshUser(t.getUserId());
        CommonResponse.addDeleteView(t.getUserId(), ViewCityBuff.class, t.getId());

        if (t.getGid() == GlobalType.itemProtect.id()) {
            this.removeFinishProtectCityOfflineEvent(t.getUserId());
        }

        addCityBuffLog(t, "delete");
    }

    public void update(CityBuff t) {
        this.storageManager.update(t);
        WorldUserManager.getInstance().refreshUser(t.getUserId());
        CommonResponse.addUpdateView(t.getUserId(), ViewService.instance.createViewCityBuff(t));

        CityBuffService.instance.startFinishProtectCityOfflineEvent(t);
        addCityBuffLog(t, "update");
        OfflineMsgODManager.tryPushCreateBuffExpireMsg(t.getUserId(), t.getGid(), t.getExpireTime());
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }

    public List<CityBuff> findAllExpireBuff() {
        return this.storageManager.getMysqlStorageProvider().getDbTool()
                .queryList("select * from " + CityBuff.EntryTableName + " where expire_time<" + new Long(Time.nowLong() - 15 * Time.Second).toString(),
                        CityBuff.class, new Object[] {});
    }

    public void createUser(UserInfo user) {
        // 创建玩家时,需要生效的城市增益效果,如开启保护罩
        for (Reward reward : GlobalConf.instance.getInitUserCityBuff()) {
            long expireTime = Time.nowLong() + ItemConfManager.getInstance().getItemLevelConf(reward.getId(), reward.getLevel()).getDuration() * reward.getCount() * Time.Second;
            createBuff(user.getId(), reward.getId(), reward.getLevel(), expireTime);
        }
        // 新号资源保护，10级城堡移除
        CityBuff buff = createBuff(user.getId(), GlobalType.itemResourceProtect.id(), 0, -1);
        buff.setPermanentSkin(true);
        update(buff);
        MapNodeManager.getInstance().syncCityNodeView(user);
    }

    public void processLogin(UserInfo user) {
        removeExpireBuff(user);
        MapNodeManager.getInstance().syncCityNodeView(user);
    }

    public void removeResourceProtect(UserInfo user) {
        if (user != null) {
            CityBuff buff = this.findBuff(user.getId(), GlobalType.itemResourceProtect);
            if (buff != null) {
                this.delete(buff);
            }
        }
    }

    public void startFinishProtectCityOfflineEvent(CityBuff buff) {
        if (buff.getGid() == GlobalType.itemProtect.id()) {
            ScheduleEventManager.instance.submit(new FinishProtectCityOfflineEvent(buff.getUserId(), buff.getExpireTime(), FinishProtectCityOfflineEvent.FiveMinuteLeft));
            ScheduleEventManager.instance.submit(new FinishProtectCityOfflineEvent(buff.getUserId(), buff.getExpireTime(), FinishProtectCityOfflineEvent.ZeroMinuteLeft));
        }
    }

    public void removeFinishProtectCityOfflineEvent(long userId) {
        ScheduleEventManager.instance.cancelFuture(FinishProtectCityOfflineEvent.getEventId(userId, FinishProtectCityOfflineEvent.FiveMinuteLeft));
        ScheduleEventManager.instance.cancelFuture(FinishProtectCityOfflineEvent.getEventId(userId, FinishProtectCityOfflineEvent.ZeroMinuteLeft));
    }

    /**
     * 删除已过期的城市增益效果
     * 
     * 这个检查主要也是防止跨服过程中没有正确生成FinishCityBuffEvent，所以需要进行额外检查
     */
    public void removeExpireBuff(UserInfo user) {
        if (user != null) {
            List<CityBuff> effects = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
            for (CityBuff buff : effects) {
                if (buff != null && !buff.isTakeEffect()) {
                    ScheduleEventManager.instance.submit(new FinishCityBuffEvent(user.getId(), buff.getGid(), buff.getExpireTime()));
                }
            }
        }
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo user) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        List<CityBuff> effects = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
        for (CityBuff e : effects) {
            if (e.isTakeEffect()) {
                if(e.getGid() == TechEffectType.weak.getId() || e.getGid() == TechEffectType.defenceWeak.getId()){
                    GameUtility.addAnyValue(map, e.getGid(), e.getEffectValue());
                } else if (GlobalType.isCitySkin(e.getGid()) || GlobalType.isMarchSkin(e.getGid()) || GlobalType.isTitleSkin(e.getGid()) || GlobalType.isCityDecoration(e.getGid())) {
                    if (e.isDefaultSkin()) {
                        ItemConf itemConf = ItemConfManager.getInstance().getItemConf(e.getGid());
                        if (itemConf == null) {
                            LoggerService.error("CityBuffService.getTechEffectMap, can not find item conf!user={}, gid={}", user.getId(), e.getGid());
                        } else {
                            ItemLevelConf levelConf = itemConf.getLevelConf(e.getLevel());
                            GameUtility.addAnyValue(map, levelConf.getEffects2());
                            GameUtility.addAnyValue(map, levelConf.getEffects3());
                        }
                    }
                } else {
                    ItemConf itemConf = ItemConfManager.getInstance().getItemConf(e.getGid());
                    Assertion.isTrue(itemConf != null, "can not find item type, gid=%d", e.getGid());
                    int effectGid = itemConf.getEffectGid();
                    ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(e.getGid(), e.getLevel());
                    int effectValue = levelConf.getEffectValue1();
                    if (effectValue != 0) {
                        GameUtility.addAnyValue(map, effectGid, effectValue);
                    }
                    String effectValue2 = levelConf.getEffectValue2();
                    if (StringUtils.isNotEmpty(effectValue2)) {
                        Map<Integer, Integer> effect = GameUtility.convertStringToIntMap(effectValue2);
                        for (Entry<Integer, Integer> entry : effect.entrySet()) {
                            GameUtility.addAnyValue(map, entry.getKey(), entry.getValue());
                        }
                    }
                }
               
            }
        }
        return map;
    }
    /**
     * 仅用于城市增益道具
     */
    public int getTechEffectValue(UserInfo user, TechEffectType type) {
        int effectValue = 0;
        List<CityBuff> effects = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
        for (CityBuff e : effects) {
            if (e.isTakeEffect()) {
                if(GlobalType.isHeroSkillCityBuff(e.getGid())){
                    effectValue += e.getEffectValue();
                }else{
                    int effectGid = ItemConfManager.getInstance().getItemConf(e.getGid()).getEffectGid();
                    if (effectGid == type.id()) {
                        effectValue += ItemConfManager.getInstance().getItemLevelConf(e.getGid(), e.getLevel()).getEffectValue1();
                    }  
                }
            }
        }

        return effectValue;
    }

    public CityBuff findByEffect(UserInfo user, TechEffectType type) {
        CityBuff ret = null;
        List<CityBuff> effects = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
        for (CityBuff e : effects) {
            int effectGid = ItemConfManager.getInstance().getItemConf(e.getGid()).getEffectGid();
            if (effectGid == type.id()) {
                ret = e;
                break;
            }
        }
        return ret;
    }

    public void removeProtect(long userId) {
        CityBuff protect = findBuff(userId, GlobalType.itemProtect);
        if (protect != null) {
            CityBuffService.instance.delete(protect);
        }

        this.removeFinishProtectCityOfflineEvent(userId);
    }

    public boolean hasProtect(long userId) {
        CityBuff buff = findBuff(userId, GlobalType.itemProtect);
        return buff != null && buff.isTakeEffect();
    }

    public boolean hasFog(long userId) {
        CityBuff buff = findBuff(userId, GlobalType.itemFog);
        return buff != null && buff.isTakeEffect();
    }

    /**
     * 此方法在取cityBuff类型是GlobalType.itemBuildQueue的时候慎重使用,有脏数据的情况出现结果不对;
     * 其他方法暂不确定,获取buff还是按照用户获取然后针对特性取userBuff
     * @param userId
     * @param item
     * @return CityBuff
     */
    public CityBuff findBuff(long userId, GlobalType item) {
        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);

        for (CityBuff buff : buffs) {
            if (buff.getGid() == item.id()) {
                return buff;
            }
        }
        return null;
    }

    public boolean isVipActive(long userId) {
        boolean active = false;
        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
        for (CityBuff buff : buffs) {
            if (buff.getGid() == GlobalType.itemVipActive.id() && buff.isTakeEffect()) {
                active = true;
            }
        }
        return active;
    }

    public void increaseVipTime(UserInfo user, long duration) {
        CityBuff vipActiveBuff = null;
        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
        for (CityBuff buff : buffs) {
            if (buff.getGid() == GlobalType.itemVipActive.id()) {
                vipActiveBuff = buff;
                break;
            }
        }

        if (vipActiveBuff == null) {
            vipActiveBuff = createBuff(user.getId(), GlobalType.itemVipActive.id(), 0, Time.nowLong() + duration);
        } else {
            vipActiveBuff.setExpireTime(vipActiveBuff.getExpireTime() + duration);
            this.update(vipActiveBuff);
        }

        ScheduleEventManager.instance.submit(new FinishCityBuffEvent(user.getId(), vipActiveBuff.getGid(), vipActiveBuff.getExpireTime()));

        CityService.instance.refreshUserEffects(user);
    }

    private void addCityBuffLog(CityBuff buff, String desc) {
        try {
            RewardLog log = new RewardLog(buff.getGid(), buff.getLevel(), 0, String.valueOf(buff.getExpireTime()), desc);
            log.setLogName("city_buff");
            RequestContext.addRewardLog(buff.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add city buff log error");
        }
    }

    public void addRemoveShieldLog(long userId, String desc) {
        if (CityBuffService.instance.hasProtect(userId)) {
            try {
                RewardLog log = new RewardLog(0, 0, 0, desc);
                log.setLogName("remove_shield");
                RequestContext.addRewardLog(userId, log);
            } catch (Exception e) {
                LoggerService.error("add remove shield log error");
            }
        }
    }

    public void addTitleSkinBuff(long userId, GlobalType titleType) {
        Assertion.isTrue(GlobalType.isTitleSkin(titleType.getId()), "not title skin ! gid=%d", titleType.getId());
        ItemService.instance.getUsableItemProcessor(titleType).use(userId, titleType.id(), 0, 1);
    }

    public void addTitleSkinBuff(UserInfo user, GlobalType titleType) {
        Assertion.isTrue(GlobalType.isTitleSkin(titleType.getId()), "not title skin ! gid=%d", titleType.getId());
        ItemService.instance.getUsableItemProcessor(titleType).use(user.getId(), titleType.id(), 0, 1);
    }

    public void addTitleSkinBuff(UserInfo user, GlobalType titleType, int level) {
        Assertion.isTrue(GlobalType.isTitleSkin(titleType.getId()), "not title skin ! gid=%d", titleType.getId());
        MapNodeManager.getInstance().lockUser(user.getId());
        ItemService.instance.getUsableItemProcessor(titleType).use(user.getId(), titleType.id(), level, 1);
    }

    public void clearPresidentAndGovernorBuff(int gid) {
        Assertion.isTrue(gid == GlobalType.itemTitleGovernor.id() || gid == GlobalType.itemTitlePresident.id(), "id %d error! id must be president or governor",
                gid);
        List<CityBuff> buffs = this.storageManager.getDbTool().getList("select * from " + CityBuff.EntryTableName + " where gid=?", new Object[] { gid },
                CityBuff.class);
        for (CityBuff b : buffs) {
            if (WorldUserManager.getInstance().isLocalUser(b.getUserId())) {
                CityBuff buff = this.findBuff(b.getUserId(), IdEnum.get(GlobalType.class, gid));
                if (buff != null) {
                    this.delete(buff);
                }
            }
        }
    }

}
