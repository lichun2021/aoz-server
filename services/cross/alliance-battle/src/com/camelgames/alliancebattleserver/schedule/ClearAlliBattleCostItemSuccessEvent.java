package com.camelgames.alliancebattleserver.schedule;

import java.util.List;

import com.camelgames.alliancebattleserver.service.ItemRecordService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleCostItemSuccess;
import com.camelgames.tools.Time;

public class ClearAlliBattleCostItemSuccessEvent extends ScheduleEvent {

    private static final long INTERVAL_TIME = Time.Hour;

    public ClearAlliBattleCostItemSuccessEvent() {
        super(INTERVAL_TIME);
    }

    @Override
    public void exec() {
        try {
            List<AlliBattleCostItemSuccess> rows = ItemRecordService.instance.findExpireRecord();
            for (AlliBattleCostItemSuccess row : rows)
                ItemRecordService.instance.deleteSuccessRecord(row);
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        } finally {
            ScheduleEventManager.instance.submit(new ClearAlliBattleCostItemSuccessEvent());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
