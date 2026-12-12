package com.camelgames.doomsdayserver.giveflower;

import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

import java.util.List;

public class GiveFlowerTickerService {

    public static GiveFlowerTickerService instance = new GiveFlowerTickerService();

    public void sendGiveFlowerTicker(ViewGiveFlowerTicker viewGiveFlowerTicker) {
        try {
            List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : allUser) {
                CommonResponse.getUpdate(userId).giveFlowerTicker = Lists.newArrayList(viewGiveFlowerTicker);
                LoggerService.debug("send give flower ticker user={}, viewTicker={}", userId, viewGiveFlowerTicker);
            }
        } catch (Exception e) {
            LoggerService.error("send give flower ticker error", e);
        }
    }
}