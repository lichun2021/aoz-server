package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.world.MapNodeManager;

public abstract class AbsCityDecorationProcessor extends AbsSkinProcessor {

    @Override
    protected boolean isTargetGid(int gid) {
        return GlobalType.isCityDecoration(gid);
    }

    @Override
    protected void onUsed(UserInfo user) {
        CityService.instance.refreshUserEffects(user);
        MapNodeManager.getInstance().syncCityNodeView(user);
    }
}
