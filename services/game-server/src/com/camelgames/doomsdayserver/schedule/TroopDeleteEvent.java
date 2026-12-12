package com.camelgames.doomsdayserver.schedule;

import java.text.SimpleDateFormat;
import java.util.Date;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.TroopInfoDelete;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.tools.Time;

public class TroopDeleteEvent extends ScheduleEvent {

    @Override
    public void exec() {
        long dateId = getDateId(Time.nowLong() - 2 * Time.Day);
        GameStorageManager.getInstance().getDbTool().getJdbcTemplate()
                .execute("delete from " + TroopInfoDelete.EntryName + " where date_id<" + dateId + " and id>0");
    }

    @Override
    public String getId() {
        return TroopDeleteEvent.class.getSimpleName();
    }

    public static void deleteTroop(TroopInfo troop) {
        if (troop.getUserId() >= 100 && troop.getSoldiers().size() > 0) {
            long now = Time.nowLong();
            TroopInfoDelete d = new TroopInfoDelete();
            d.setUserId(troop.getUserId());
            d.setTroopId(troop.getId());
            d.setDateId(getDateId(now));
            d.setServerId(ConstantConfig.server_id);
            d.setDeleteTime(now);
            TroopService.instance.getStorageManager().create(d);
        }
    }

    private static int getDateId(long time) {
        return Integer.parseInt(new SimpleDateFormat("yyyyMMdd").format(new Date(time)).replace("-", ""));
    }

}