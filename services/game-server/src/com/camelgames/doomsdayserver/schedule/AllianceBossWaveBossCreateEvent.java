package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.AllianceBossState;
import com.camelgames.doomsdayserver.configs.AllianceBossConfManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;
import com.camelgames.tools.Time;

//联盟boss指定波数怪物创建
public class AllianceBossWaveBossCreateEvent extends ScheduleEvent {
    long allianceId;
    int exeCount;
    private static int max_exe_count = 3;

    public AllianceBossWaveBossCreateEvent(long delay, long allianceId) {
        super(delay);
        this.allianceId = allianceId;
        this.exeCount = 0;
        LoggerService.debug("AllianceBossWaveBossCreateEvent allianceId:{},delay:{}", allianceId, delay);
    }

    public AllianceBossWaveBossCreateEvent(long delay, long allianceId, int exeCount) {
        super(delay);
        this.allianceId = allianceId;
        this.exeCount = exeCount;
        LoggerService.debug("AllianceBossWaveBossCreateEvent allianceId:{},delay:{},exeCount:{}", allianceId, delay, exeCount);
    }

    @Override
    public String getId() {
        return getEventId(allianceId);
    }

    public static String getEventId(long id) {
        return String.format("%s%d", AllianceBossWaveBossCreateEvent.class.getName(), id);
    }

    @Override
    public void exec() {
        if (this.exeCount >= max_exe_count) {
            LoggerService.error("AllianceBossWaveBossCreateEvent allianceId:{},exeCount:{} create bossWave error", allianceId, exeCount);
            return;
        }

        LoggerService.debug("AllianceBossWaveBossCreateEvent-execute allianceId:{},exeTime:{}", allianceId, Time.nowLong());
        AllianceBossState allianceBossState = AllianceBossService.instance.createWaveBoss(allianceId);
        if (allianceBossState != null && allianceBossState.isValid() && !AllianceBossConfManager.instance.isBeyondMaxWave(allianceBossState.getWave())) {
            long now = Time.nowLong();
            long delay = allianceBossState.getNextWaveTime() - now;
            if (delay > 0) {
                ScheduleEventManager.instance.submit(new AllianceBossWaveBossCreateEvent(delay, allianceId, this.exeCount++));
            } else {
                LoggerService.error("AllianceBossWaveBossCreateEvent allianceId:{},nextWaveTime:{} waveTime error", allianceId, allianceBossState.getNextWaveTime());
            }
        }
    }

    @Override
    public void onFailed(Throwable e) {
        AllianceBossState allianceBossState = AllianceBossService.instance.getCurrentAllianceBossState(allianceId);
        if (allianceBossState.isValid() && !AllianceBossConfManager.instance.isBeyondMaxWave(allianceBossState.getWave())) {
            long delay = 5 * 1000L;
            ScheduleEventManager.instance.submit(new AllianceBossWaveBossCreateEvent(delay, allianceId, this.exeCount++));
        }
    }

}
