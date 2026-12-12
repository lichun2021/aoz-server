package com.camelgames.alliancebattleserver.schedule;

import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.doomsdayserver.LockFailedException;
import com.camelgames.tools.Time;

public class AllianceWarTimeoutEvent extends ScheduleEvent {
    private long warId;

    public AllianceWarTimeoutEvent(long warId, long finishTime) {
        super(finishTime - Time.nowLong());
        this.warId = warId;
    }

    @Override
    public void exec() {
        // 结算
        LoggerService.debug("AllianceWarFinishEvent warId:{} finish", warId);
        AllianceWarService.instance.warTimeout(warId);
    }

    @Override
    public String getId() {
        return getClass().getSimpleName() + "_" + warId;
    }

    @Override
    public void onFailed(Throwable e) {
        // 只处理 LockFailedException 这种异常, 锁定节点失败 尝试再次执行timeout事件
        if (e instanceof LockFailedException) {
            // 尝试10秒后再次执行
            ScheduleEventManager.instance.submit(new AllianceWarTimeoutEvent(warId, Time.nowLong() + 10 * Time.Second));
        } else {
            AllianceWarService.instance.forceRemoveAllianceWar(warId);
        }
    }

}
