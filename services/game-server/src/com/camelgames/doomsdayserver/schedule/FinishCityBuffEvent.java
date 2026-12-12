package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

import java.util.List;

public class FinishCityBuffEvent extends ScheduleEvent {

    private long userId;
    private int gid;
    private long finishTime;

    public FinishCityBuffEvent(long userId, int gid, long finishTime) {
        super(finishTime - Time.nowLong());
        this.userId = userId;
        this.gid = gid;
        this.finishTime = finishTime;
    }

    @Override
    public void exec() {
        MapNodeManager.getInstance().lockUser(userId);
        CityBuff buff = CityBuffService.instance.findBuff(userId, GlobalType.get(gid));
        if (buff != null && buff.isPermanentSkin())
            return;

        UserInfo user = AccountService.instance.getUserInfo(userId);
        boolean isExpire = false;
        if (user != null) {
            if (buff != null && buff.getExpireTime() == finishTime) {
                isExpire = true;
                CityBuffService.instance.delete(buff);
            }
            if (gid == GlobalType.itemFog.id() || gid == GlobalType.itemProtect.id()
                    || GlobalType.isCitySkin(gid) || GlobalType.isCityDecoration(gid) || GlobalType.isTitleSkin(gid)
                    || gid == TechEffectType.weak.id()
                    || gid == TechEffectType.defenceWeak.id()) {
                MapNodeManager.getInstance().syncCityNodeView(user);
            }

            CityService.instance.refreshUserEffects(user);
        } else {
            if (buff != null) {
                isExpire = true;
                CityBuffService.instance.delete(buff);
            }
        }
        if (isExpire) {
            // 头像框已过期, 自动删除玩家没有点过的红点
            UserIcon userIcon = UserIconService.instance.findUserIcon(user.getId());
            if (userIcon.hasTip(this.gid)) {
                userIcon.removeTip(this.gid);
                UserIconService.instance.update(userIcon);
            }
        }
        checkIconBoxSkin();
        if (GlobalType.isChatSkin(this.gid)) {
            WorldUserManager.getInstance().refreshUser(userId);
            CommonResponse.updateUserSimpleView(userId);
            CommonResponse.getUpdate(userId).chatSkinList = CityService.instance.getViewChatSkin(user);
        }
    }

    private void checkIconBoxSkin() {
        if (!GlobalType.isIconBoxSkin(this.gid)) {
            return;
        }
        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
        for (CityBuff buff : buffs) {
            if (GlobalType.isIconBoxSkin(buff.getGid()) && buff.isDefaultSkin()) {
                return;
            }
        }
        CityBuff defBuff = null;
        for (CityBuff buff : buffs) {
            if (GlobalType.isIconBoxSkin(buff.getGid())) {
                if (defBuff == null) {
                    defBuff = buff;
                } else {
                    if (defBuff.getExpireTime() >= buff.getExpireTime()) {
                        defBuff = buff;
                    }
                }
            }
        }
        if (defBuff != null) {
            defBuff.setDefaultSkin(true);
            CityBuffService.instance.update(defBuff);
        }
        WorldUserManager.getInstance().refreshUser(userId);
        CommonResponse.updateUserSimpleView(userId);
        CommonResponse.getUpdate(userId).iconBoxList = UserAchieveService.instance.getIconBoxs(userId);
    }

    @Override
    public String getId() {
        return getId(this.userId, this.gid, this.finishTime);
    }

    public static String getId(long userId, int gid, long finishTime) {
        return FinishCityBuffEvent.class.getSimpleName() + "_" + userId + "_" + gid + "_" + finishTime;
    }
}
