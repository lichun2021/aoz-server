package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.messagepack.messages.activity.TurntableActivityMessage;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Maps;

public class FinishTurntableActivityEvent extends ScheduleEvent {

    private long activityId;
    private Map<Integer, Reward> needMap = Maps.newHashMap();

    public FinishTurntableActivityEvent(long activityId, Map<Integer, Reward> needMap) {
        super(0);
        this.activityId = activityId;
        this.needMap = needMap;
    }

    @Override
    public void exec() {
        try {
            List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : allUser) {
                CommonResponse.addDeleteView(userId, TurntableActivityMessage.class, activityId);

                List<ItemInfo> items = ItemService.instance.findByOwnerId(ItemInfo.class, userId);
                for (Reward need : needMap.values()) {
                    for (ItemInfo item : items) {
                        if (item.getGid() == need.getId()) {
                            CommonResponse.addUpdateView(userId, item.toView());
                        }
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error ");
        }
    }

    @Override
    public String getId() {
        return getEventName(this.activityId);
    }

    public static String getEventName(long activityId) {
        return FinishTurntableActivityEvent.class.getSimpleName() + "_" + activityId;
    }

}
