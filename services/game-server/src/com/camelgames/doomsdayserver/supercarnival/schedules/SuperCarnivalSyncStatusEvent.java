package com.camelgames.doomsdayserver.supercarnival.schedules;

import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCarnivalWarStatus;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalActivityManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;

public class SuperCarnivalSyncStatusEvent extends ScheduleEvent {

    public static Set<String> syncSet = Sets.newHashSet();

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        long now = Time.nowLong();
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war == null) {
            return;
        }
        boolean sync = false;
        String fightKey = "war_id" + war.getId() + "_fight";
        if (war.isFight() && war.getStartTime() <= now && now <= war.getStartTime() + Time.Minute && !syncSet.contains(fightKey)) {
            syncSet.add(fightKey);
            sync = true;
        }
        String finishKey = "war_id" + war.getId() + "_fight";
        if (war.isFinish() && war.getFinishTime() <= now && now <= war.getFinishTime() + Time.Minute && !syncSet.contains(finishKey)) {
            syncSet.add(finishKey);
            sync = true;
        }
        if (!sync) {
            return;
        }
        List<Long> allUsers = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUsers) {
            ViewSuperCarnivalWarStatus viewWar = SuperCarnivalService.instance.getStatusView();
            if (viewWar != null) {
                CommonResponse.getUpdate(userId).superCarnivalWarStatus = viewWar;
            }
            List<ActivityExhibitionItem> viewAct = SuperCarnivalActivityManager.instance.getValidActivityExhibitionItems(userId);
            for (ActivityExhibitionItem item : viewAct) {
                CommonResponse.addUpdateView(userId, item);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
