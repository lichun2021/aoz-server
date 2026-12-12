package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.CityService;

public abstract class AbsMarchSkinProcessor extends AbsSkinProcessor {

    @Override
    protected boolean isTargetGid(int gid) {
        return GlobalType.isMarchSkin(gid);
    }

    @Override
    protected void onUsed(UserInfo user) {
        CityService.instance.refreshUserEffects(user);
        CityService.instance.syncEnterWildMap(user.getId());
    }
}
