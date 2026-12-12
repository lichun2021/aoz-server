package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.tools.Time;

public class FinishProtectCityOfflineEvent extends ScheduleEvent {

    public static final int FiveMinuteLeft = 5;
    public static final int ZeroMinuteLeft = 0;

    private long userId;
    private int leftMinute;

    public FinishProtectCityOfflineEvent(long userId, long finishTime, int leftMinute) {
        super(finishTime - leftMinute * Time.Minute - Time.nowLong());
        this.userId = userId;
        this.leftMinute = leftMinute;
    }

    @Override
    public void exec() {
        if (leftMinute == FiveMinuteLeft) {
            OfflineMsgService.instance.recordMessage(userId, NoticeType.PeaceShieldWillExpire, FiveMinuteLeft);
        } else {
            OfflineMsgService.instance.recordMessage(userId, NoticeType.PeaceShieldExpired, ZeroMinuteLeft);
        }
    }

    @Override
    public String getId() {
        return getEventId(userId, leftMinute);
    }

    public static String getEventId(long userId, int leftMinute) {
        return FinishProtectCityOfflineEvent.class.getSimpleName() + "_" + userId + "_" + GlobalType.itemProtect.id() + "_" + leftMinute;
    }

}
