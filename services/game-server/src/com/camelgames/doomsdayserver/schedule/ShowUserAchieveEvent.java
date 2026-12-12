package com.camelgames.doomsdayserver.schedule;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.AchieveRank;
import com.camelgames.doomsdayserver.bean.UserAchieve;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCShowAchieve;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class ShowUserAchieveEvent extends ScheduleEvent {

    private long userId;

    public ShowUserAchieveEvent(long userId, long delay) {
        super(delay);
        this.userId = userId;
    }

    @Override
    public void exec() {
        if (!WorldUserManager.getInstance().isLocalUser(userId))
            return;
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (!wu.isOnline())
            return;
        List<UserAchieve> achs = UserAchieveService.instance.findAchieves(userId);

        List<Integer> showGids = Lists.newArrayList();
        for (UserAchieve ach : achs) {
            if (ach.isDisplay())
                continue;
            if (!ach.isReward(AchieveRank.Five) && ach.getCurrent(AchieveRank.Five) < ach.getTarget(AchieveRank.Five))
                continue;
            ach.setDisplay(true);
            UserAchieveService.instance.update(ach);
            showGids.add(ach.getCate().id());
        }
        if (showGids.size() == 0)
            return;
        Collections.shuffle(showGids);

        RPCShowAchieve.Response resp = new RPCShowAchieve.Response();
        resp.gid = showGids.get(0);
        resp.success = true;
        resp.sid = 0;

        WorldMessageManager.instance.send(userId, resp);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}
