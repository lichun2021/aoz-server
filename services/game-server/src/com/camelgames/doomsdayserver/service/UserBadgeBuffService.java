package com.camelgames.doomsdayserver.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserBadgeBuff;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.configs.BadgeConf;
import com.camelgames.doomsdayserver.configs.BadgeConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBadgeBuff;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class UserBadgeBuffService {

    public static UserBadgeBuffService instance;

    private GameStorageManager storageManager;

    public UserBadgeBuffService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserBadgeBuff buff) {
        this.storageManager.create(buff);
        CommonResponse.addCreateView(buff.getUserId(), buff.toViewBadgeBuff());
    }

    public void update(UserBadgeBuff buff) {
        this.storageManager.update(buff);
        CommonResponse.addUpdateView(buff.getUserId(), buff.toViewBadgeBuff());
    }

    public void delete(UserBadgeBuff buff) {
        this.storageManager.delete(buff);
    }

    public List<UserBadgeBuff> getAllBadgeBuffs(long userId) {
        return this.storageManager.query(UserBadgeBuff.class, userId);
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo user) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        List<UserBadgeBuff> buffs = this.getAllBadgeBuffs(user.getId());
        for (UserBadgeBuff buff : buffs) {
            BadgeConf conf = BadgeConfManager.getBadgeLevelConf(buff.getGid(), buff.getLevel());
            if (conf != null) {
                List<Integer> effects = conf.getEffects();
                for (int i = 0; i < effects.size(); i += 2) {
                    GameUtility.addAnyValue(map, effects.get(i), effects.get(i + 1));
                }
            }
        }
        return map;
    }

    public int getTechEffectValue(UserInfo user, TechEffectType type) {
        int count = 0;
        List<UserBadgeBuff> buffs = this.getAllBadgeBuffs(user.getId());
        for (UserBadgeBuff buff : buffs) {
            BadgeConf conf = BadgeConfManager.getBadgeLevelConf(buff.getGid(), buff.getLevel());
            if (conf != null) {
                count += conf.getEffect(type.id());
            }
        }
        return count;
    }

    public List<ViewBadgeBuff> getBadgeBuffViews(long userId) {
        List<ViewBadgeBuff> list = Lists.newArrayList();
        List<UserBadgeBuff> badges = this.getAllBadgeBuffs(userId);
        for (UserBadgeBuff temp : badges) {
            list.add(temp.toViewBadgeBuff());
        }
        return list;
    }

    public int getBadgePower(long userId) {
        int power = 0;
        List<UserBadgeBuff> buffs = this.getAllBadgeBuffs(userId);
        for (UserBadgeBuff buff : buffs) {
            BadgeConf conf = BadgeConfManager.getBadgeLevelConf(buff.getGid(), buff.getLevel());
            if (conf != null) {
                power += conf.getFightPower();
            }
        }
        return power;
    }

    public UserBadgeBuff getUserBadgeBuff(long userId, int gid) {
        Set<Integer> pos = BadgeConfManager.getBadgeGidByPos(gid);

        List<UserBadgeBuff> buffs = getAllBadgeBuffs(userId);
        for (UserBadgeBuff buff : buffs) {
            if (pos.contains(buff.getGid())) {
                return buff;
            }
        }
        return null;
    }
    
    public void checkUserBadgeBuffInit(long userId, int gid) {
        UserBadgeBuff buff = getUserBadgeBuff(userId, gid);
        if (buff == null) {
            buff = new UserBadgeBuff();
            buff.setUserId(userId);
            buff.setGid(gid);
            buff.setLevel(0);
            create(buff);
            
            UserInfo user = AccountService.instance.getUserInfo(userId);
            CityService.instance.refreshUserEffects(user);
            WorldUserManager.getInstance().refreshUser(user.getId());
            UserStatisticService.instance.refreshBadge(user);
            
        }
    }

    public List<Integer> getSpyBadgeBuffList(long userId) {
        List<Integer> ret = Lists.newArrayList();
        List<UserBadgeBuff> badges = this.getAllBadgeBuffs(userId);
        for (UserBadgeBuff temp : badges) {
            ret.add(temp.getGid());
            ret.add(temp.getLevel());
        }
        return ret;
    }

    public void checkBadgeOpenMail(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        if (CityService.instance.getCityLevel(user.getId()) >= GlobalConf.instance.getBadgeCityLevel() && ext != null && !ext.isSendBadgeStartMail()) {
            Mails.sendBadgeOpenMail(user.getId());
            ext.setSendBadgeStartMail(true);
            AccountExtService.instance.update(ext);
        }
    }

}
