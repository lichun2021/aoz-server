package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserBadgeBuff;
import com.camelgames.doomsdayserver.bean.UserBadgeItem;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.configs.BadgeConf;
import com.camelgames.doomsdayserver.configs.BadgeConfManager;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCActiveBadge;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBadgeGuide;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpgradeBadge;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserBadgeBuffService;
import com.camelgames.doomsdayserver.service.UserBadgeItemService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;

@RPCAnnotation
public class BadgeHandler {

    @RPCMethodAnnotation
    public RPCActiveBadge.Response activeBadge(RequestContext context, RPCActiveBadge.Request request) {
        UserInfo user = context.getUser();
        BadgeConf badgeConf = BadgeConfManager.getBadgeLevelConf(request.gid, 0);
        Assertion.notNull(badgeConf, RPCErrorType.ErrorDataError, "user %d badge buff %d conf error", user.getId(), request.gid);
        UserBadgeBuff buff = UserBadgeBuffService.instance.getUserBadgeBuff(user.getId(), request.gid);
        Assertion.isNull(buff, RPCErrorType.ErrorDataError, "user %d already have badge buff %d", user.getId(), request.gid);
        RewardService.getInstance().pay(user, badgeConf.getLevelUpStuff());
        
        buff = new UserBadgeBuff();
        buff.setUserId(user.getId());
        buff.setGid(badgeConf.getGid());
        buff.setLevel(badgeConf.getLevel());
        UserBadgeBuffService.instance.create(buff);

        WorldUserManager.getInstance().refreshUser(user.getId());
        UserStatisticService.instance.refreshBadge(user);
        CityService.instance.refreshUserEffects(user);
        RPCActiveBadge.Response resp = new RPCActiveBadge.Response();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCUpgradeBadge.Response upgradeBadge(RequestContext context, RPCUpgradeBadge.Request request) {
        UserInfo user = context.getUser();

        UserBadgeBuff buff = UserBadgeBuffService.instance.getUserBadgeBuff(user.getId(), request.gid);
        Assertion.notNull(buff, RPCErrorType.ErrorDataError, "user %d already have badge buff %d", user.getId(), request.gid);

        BadgeConf levelConf = null;
        for (BadgeConf temp : ConfigManager.getInstance().getBadgeConfList()) {
            if (temp.getGid() == request.gid && temp.getLevel() == buff.getLevel() + 1) {
                levelConf = temp;
            }
        }
        Assertion.notNull(levelConf, RPCErrorType.ErrorDataError, "user %d badge buff %d not exists", user.getId(), request.gid);
        RewardService.getInstance().pay(user, levelConf.getLevelUpStuff());

        buff.setLevel(levelConf.getLevel());
        UserBadgeBuffService.instance.update(buff);
        CityService.instance.refreshUserEffects(user);
        WorldUserManager.getInstance().refreshUser(user.getId());
        UserStatisticService.instance.refreshBadge(user);

        RPCUpgradeBadge.Response resp = new RPCUpgradeBadge.Response();
        return resp;
    }
    
    @RPCMethodAnnotation
    public void badgeGuide(RequestContext context, RPCBadgeGuide.Request request) {
        UserInfo user = context.getUser();
        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
        userInfoExt.setBadgeGuide(true);
        AccountExtService.instance.update(userInfoExt);
        CommonResponse.getUpdate(user.getId()).badgeGuide = userInfoExt.isBadgeGuide();
    }

}
