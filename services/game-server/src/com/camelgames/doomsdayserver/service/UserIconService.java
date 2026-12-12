package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;
import java.util.Random;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserIllegalIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.RefreshCrossMineUserBaseEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Maps;


public class UserIconService {

    public static UserIconService instance;

    protected GameStorageManager storageManager;

    public UserIconService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserIcon icon) {
        this.storageManager.create(icon);
    }

    public void update(UserIcon icon) {
        this.storageManager.update(icon);
    }

    public void delete(UserIcon icon) {
        this.storageManager.delete(icon);
    }

    public UserIcon findById(long id) {
        return this.storageManager.getCross(UserIcon.class, id);
    }

    public void processLogin(UserInfo user) {
        UserIconService.instance.findUserIcon(user.getId());
    }

    public UserIcon findUserIcon(long userId) {
        UserIcon icon = UserIconService.instance.findById(userId);
        if (icon == null) {
            icon = new UserIcon();
            icon.setUserId(userId);
            Random r = new Random();
            icon.setSystemIcon(r.nextInt(GlobalConf.instance.getInitialPic()) + 1);
            UserIconService.instance.create(icon);
        }
        return icon;
    }

    public void setSystemIcon(long userId, long iconId) {
        UserIcon icon = UserIconService.instance.findById(userId);
        if (icon != null) {
            OperateLogService.instance.recordIconLog(icon.getUserId(), 6, icon.getCustomIcon(), 0, 0);
            icon.setSystemIcon(iconId);
            icon.setCustomIcon(UserIcon.NO_ICON);
            UserIconService.instance.update(icon);

            WorldUserManager.getInstance().refreshUser(userId);

            CommonResponse.getUpdate(icon.getUserId()).userInfo = ViewService.instance.createUserInfoView(icon.getUserId());
            if (CrossMineLocalService.instance.checkFarmCrossMineCityLevel(userId)) {
                ScheduleEventManager.instance.submit(new RefreshCrossMineUserBaseEvent(userId));
            }
        }
    }

    public int getIconBox(long userId) {
        UserIcon icon = UserIconService.instance.findById(userId);
        if (icon != null) {
            return icon.getIconBox();
        }
        return UserIcon.DEFAULT_ICON_BOX;

    }
    
    //todo
    public void clearIconBoxSkinBuff(long userId) {
        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
        for (CityBuff buff : buffs) {
            if (GlobalType.isIconBoxSkin(buff.getGid()) && buff.isDefaultSkin()) {
                buff.setDefaultSkin(false);
                CityBuffService.instance.update(buff);
            }
        }
    }

//    public int getIconBoxTip(long userId) {
//        UserIcon icon = UserIconService.instance.findById(userId);
//        return icon != null && icon.getTips().size() > 0 ? 1 : 0;
//    }
    
    public int getIconBoxTip(long userId) {
        UserIcon icon = UserIconService.instance.findById(userId);
        if (icon == null) {
            return 0;
        }
        for (int c : icon.getTips()) {
            if (GlobalType.isIconBoxSkin(c)) {
                return 1;
            }
        }
        return 0;
    }
    
    public void addIconBoxTip(long userId, int gid) {
        UserIcon icon = UserIconService.instance.findById(userId);
        if (icon != null && !icon.hasTip(gid)) {
            icon.addTip(gid);
            this.update(icon);
            CommonResponse.getUpdate(userId).iconBoxTip = this.getIconBoxTip(userId);
        }
    }

    public void removeIconBoxTip(long userId, int gid) {
        UserIcon icon = UserIconService.instance.findById(userId);
        if (icon != null && icon.removeTip(gid)) {
            this.update(icon);
            CommonResponse.getUpdate(userId).iconBoxTip = this.getIconBoxTip(userId);
        }
    }

    public void createIllegalIcon(long userId, long iconId, int mojo) {
        UserIllegalIcon icon = new UserIllegalIcon();
        icon.setUserId(userId);
        icon.setIconId(iconId);
        icon.setMojo(mojo);
        this.storageManager.create(icon);
    }

    public Map<Long, UserIllegalIcon> getIllegalMap(String iconIdStr) {
        Map<Long, UserIllegalIcon> map = Maps.newHashMap();
        if (!StringUtils.isEmpty(iconIdStr)) {
            List<UserIllegalIcon> list = GameStorageManager.getInstance().getDbTool().queryList(
                    "select * from " + UserIllegalIcon.EntryTableName + " where icon_id in (" + iconIdStr + ")", UserIllegalIcon.class, new Object[] {});
            for (UserIllegalIcon l : list) {
                map.put(l.getIconId(), l);
            }
        }
        return map;
    }

    public void addChatSkinTip(long userId, int gid) {
        if (!GlobalType.isChatSkin(gid)) {
            return;
        }
        UserIcon icon = UserIconService.instance.findById(userId);
        if (icon != null && !icon.hasTip(gid)) {
            icon.addTip(gid);
            this.update(icon);
            CommonResponse.getUpdate(userId).chatSkinTip = this.getChatSkinTip(userId);
        }
    }
    
    public int getChatSkinTip(long userId) {
        UserIcon icon = UserIconService.instance.findById(userId);
        if (icon == null) {
            return 0;
        }
        for (int c : icon.getTips()) {
            if (GlobalType.isChatSkin(c)) {
                return 1;
            }
        }
        return 0;
    }
    
    public void removeChatSkinTip(long userId, int gid) {
        UserIcon icon = UserIconService.instance.findById(userId);
        if (icon != null && GlobalType.isChatSkin(gid) && icon.removeTip(gid)) {
            this.update(icon);
            CommonResponse.getUpdate(userId).chatSkinTip = this.getChatSkinTip(userId);
        }
    }
}
