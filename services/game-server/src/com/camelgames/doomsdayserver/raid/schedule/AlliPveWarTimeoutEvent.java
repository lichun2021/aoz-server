package com.camelgames.doomsdayserver.raid.schedule;

import com.camelgames.doomsdayserver.LockFailedException;
import com.camelgames.doomsdayserver.raid.AlliancePveWarService;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class AlliPveWarTimeoutEvent extends ScheduleEvent {
    private long warId;

    public AlliPveWarTimeoutEvent(long warId, long finishTime) {
        super(finishTime - Time.nowLong() + Time.Second*2);
        this.warId = warId;
    }

    @Override
    public void exec() {
        // 结算
        LoggerService.debug("AllianceWarFinishEvent warId:{} finish", warId);
        AlliancePveWarService.instance.warTimeout(warId);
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
            ScheduleEventManager.instance.submit(new AlliPveWarTimeoutEvent(warId, Time.nowLong() + 10 * Time.Second));
        } else {
            // 其他异常,打印日志,将war从内存移除
            LoggerService.error("timeout error warId:{} force remove", warId, e);

            // 打印当前城堡占领情况
//            AllianceRaid alliWar = AllianceRaidService.instance.getRaidById(warId);
            
            //TODO 异常结算暂时没有处理
          
        }
    }


}
