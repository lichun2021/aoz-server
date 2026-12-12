package com.camelgames.doomsdayserver.raid.schedule;

import com.camelgames.doomsdayserver.LockFailedException;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveBattleLogic;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldAllianceRaid;
import com.camelgames.doomsdayserver.world.WorldAllianceRaidManager;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

public class AlliPveHeaderCaptureEvent extends ScheduleEvent {
    boolean isWin;
    long nodeId;
    long warId;

    public AlliPveHeaderCaptureEvent(boolean isWin, long nodeId, long warId) {
        this.isWin = isWin;
        this.nodeId = nodeId;
        this.warId = warId;
    }

    public AlliPveHeaderCaptureEvent(boolean isWin, long nodeId, long warId, long delay) {
        super(delay);
        this.isWin = isWin;
        this.nodeId = nodeId;
        this.warId = warId;
    }

    @Override
    public void exec() {
        WorldAllianceRaid worldRaid = WorldAllianceRaidManager.getInstance().getWriteRaid(warId);
        if (worldRaid == null || worldRaid.isFinish()) {
            LoggerService.debug("pvewar {} is not in fight", warId);
            return;
        }

        LoggerService.debug("AlliPveHeaderCaptureEvent isWin:{},nodeId:{},warId:{}", isWin, nodeId, warId);
        BattleFieldMapNode node = AlliPveBattleLogic.instance.getReadNode(nodeId);
        if (node == null) {
            LoggerService.debug("pvewar {} is null nodeId:{}", warId, nodeId);
            return;
        }
        AlliPveBattleLogic.instance.headQurarterCapture(isWin, node);
    }

    @Override
    public void onFailed(Throwable e) {
        // 只处理 LockFailedException 这种异常, 锁定节点失败 尝试再次执行timeout事件
        if (e instanceof LockFailedException) {
            // 尝试10秒后再次执行
            ScheduleEventManager.instance.submit(new AlliPveHeaderCaptureEvent(isWin, nodeId, warId, 10 * Time.Second));
        } else {
            try {
                // 其他错误强制关闭副本,打印错误日志到db 方便运营查询和补偿
                WorldAllianceRaid worldRaid = WorldAllianceRaidManager.getInstance().getWriteRaid(warId);
                if (worldRaid == null || worldRaid.isFinish()) {
                    LoggerService.debug("AlliPveHeaderCaptureEvent-onfailed pvewar {} is not in fight", warId);
                    return;
                }
                LoggerService.debug("AlliPveHeaderCaptureEvent exception warId:{}", warId);
                BattleFieldMapNode node = AlliPveBattleLogic.instance.getReadNode(nodeId);
                AlliPveBattleLogic.instance.headQurarterCaptureForFailed(isWin, node);
            } catch (Exception newException) {
                if (newException instanceof LockFailedException) {
                    ScheduleEventManager.instance.submitOnCommit(new AlliPveHeaderCaptureEvent(isWin, nodeId, warId, 10 * Time.Second));
                }
                throw RPCExceptions.unknow();
            }
        }

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + warId;
    }

}
