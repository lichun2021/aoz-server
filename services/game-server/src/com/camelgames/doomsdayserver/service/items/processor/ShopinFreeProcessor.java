package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserShopin;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.UserSeaShopService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.rpc.RPCErrorType;

public class ShopinFreeProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserShopin shopin = UserSeaShopService.instance.findUserShopin(userId);
        Assertion.notNull(shopin, RPCErrorType.ErrorDataError, "user %d store building level not enough", userId);
        Assertion.isTrue(shopin.getTotalNum() >= count, RPCErrorType.ErrorShopinFreeDailyLimit, "user %d shopin max item today", userId);
        Assertion.isTrue(shopin.getTotalNum() >= count + shopin.getFreeNum(), RPCErrorType.ErrorShopinFreeDailyLimit, "user %d shopin max item today", userId);
        shopin.setFreeNum(shopin.getFreeNum() + count);
        UserSeaShopService.instance.updateUserShopin(shopin);
        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemShopinFree;
    }

}
