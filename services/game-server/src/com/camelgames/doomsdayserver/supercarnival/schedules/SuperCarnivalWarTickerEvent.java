package com.camelgames.doomsdayserver.supercarnival.schedules;

import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.schedule.FinishSuperCarnivalWarOfflineMsgEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;

public class SuperCarnivalWarTickerEvent extends ScheduleEvent {

    /**
     * 已经发送过tick的激战狂欢warId
     */
    public static Set<Long> tickWarIds = Sets.newHashSet();

    /**
     * 已经发送过推送的激战狂欢warId
     */
    public static Set<Long> offlineWarIds = Sets.newHashSet();

    public SuperCarnivalWarTickerEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        long now = Time.nowLong();
        for (SuperCarnivalWar war : SuperCarnivalService.instance.getWarMap().values()) {
            if (!tickWarIds.contains(war.getId())) {
                if (war.getFinishTime() - 10 * Time.Minute < now && now <= war.getFinishTime()) {
                    tickWarIds.add(war.getId());

                    sendTick();
                }
            }

            if (offlineWarIds.contains(war.getId())) {
                if (now - 5 * Time.Minute <= war.getStartTime() && war.getStartTime() <= now) {
                    sendOfflineMsg();
                    offlineWarIds.add(war.getId());
                }

            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    private void sendOfflineMsg() {
        List<Long> userIds = AccountService.instance.findSpaceWarOfflineMsgUsers();
        ScheduleEventManager.instance.submit(new FinishSuperCarnivalWarOfflineMsgEvent(0, userIds));
    }

    public static void sendTick() {
        ViewTicker ticker = new ViewTicker();
        ticker.type = TickerNoticeType.SuperCarnivalWarWillEnd.id();
        KingdomWarService.instance.addTicker(ticker);
    }

}
