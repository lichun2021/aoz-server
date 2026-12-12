package com.camelgames.alliancebattleserver.schedule;

import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.doomsdayserver.LockFailedException;
import com.camelgames.tools.Time;

public class AllianceWarFinishEvent extends ScheduleEvent {
    private long warId;
    private long attacker;
    private long nodeId;

    public AllianceWarFinishEvent(long warId, long attacker, long nodeId, long delay) {
        super(delay);
        this.warId = warId;
        this.attacker = attacker;
        this.nodeId = nodeId;
    }

    public AllianceWarFinishEvent(long warId, long attacker, long nodeId) {
        this(warId, attacker, nodeId, 0);
    }

    @Override
    public void exec() {
        // 进入结算操作,此时要锁定allianceWar
        AllianceWarService.instance.winWarComplete(warId, true, attacker);
    }

    @Override
    public String getId() {
        return getClass().getSimpleName() + "" + warId;
    }

    @Override
    public void onFailed(Throwable e) {
        // 只处理 LockFailedException 这种异常, 锁定节点失败 尝试再次执行timeout事件
        if (e instanceof LockFailedException) {
            // 尝试10秒后再次执行
            ScheduleEventManager.instance.submit(new AllianceWarFinishEvent(warId, attacker, nodeId, Time.Second * 2));
        } else {
            AllianceWarService.instance.forceRemoveAllianceWar(warId);
        }
    }

}
