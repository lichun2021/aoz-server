package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.LoggerService;

public class RefreshCrossMineServerStatus extends ScheduleEvent {

    private List<Long> userIdList;

    //一次广播状态的用户数
    private static final int BROADCAST_USER_COUNT = 100;

    public RefreshCrossMineServerStatus(List<Long> userIds) {
        super(0);
        this.userIdList = userIds;
    }
    @Override
    public void exec() {
        if (userIdList == null) {
            userIdList = CrossMineLocalService.instance.findAllCrossMineUserIds();
            LoggerService.debug("refresh cross mine server event start! find user count= {}", userIdList.size());
        }
        for (int i = 0; i < Math.min(BROADCAST_USER_COUNT, this.userIdList.size()); ++i) {
            long userId = userIdList.get(i);
            if (WorldUserManager.getInstance().isOnline(userId)) {
                boolean mineRemind = CrossMineLocalService.instance.computeMineRemindStatus(userId);
                CommonResponse.getUpdate(userId).mineRemind = mineRemind;
                LoggerService.debug("broadcase cross mine status! user={}, status={}", userId, mineRemind);
            }
        }
        if (userIdList.size() > BROADCAST_USER_COUNT) {
            ScheduleEventManager.instance.submit(new RefreshCrossMineServerStatus(this.userIdList.subList(BROADCAST_USER_COUNT, this.userIdList.size())));
        }
    }
}
