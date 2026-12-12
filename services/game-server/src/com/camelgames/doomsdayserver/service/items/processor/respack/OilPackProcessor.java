package com.camelgames.doomsdayserver.service.items.processor.respack;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;

public final class OilPackProcessor extends AbsResLongPackProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemOilPack;
    }

    @Override
    public long getResourcesCount(UserInfo user, int gid) {
        return user.getTotalRes(GlobalType.oil);
    }
}
