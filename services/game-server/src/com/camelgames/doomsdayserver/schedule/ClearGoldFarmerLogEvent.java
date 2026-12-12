package com.camelgames.doomsdayserver.schedule;

import java.text.SimpleDateFormat;
import java.util.Date;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.goldfarmer.GoldFarmerAlli;
import com.camelgames.doomsdayserver.bean.goldfarmer.GoldFarmerCollect;
import com.camelgames.doomsdayserver.bean.goldfarmer.GoldFarmerLocate;
import com.camelgames.doomsdayserver.bean.goldfarmer.GoldFarmerMarch;
import com.camelgames.doomsdayserver.bean.goldfarmer.GoldFarmerName;
import com.camelgames.doomsdayserver.bean.goldfarmer.GoldFarmerRob;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ClearGoldFarmerLogEvent extends ScheduleEvent {

    public ClearGoldFarmerLogEvent(long delay) {
        super(Time.startOfDay(Time.nowLong()) + Time.Day - Time.nowLong()
                + (long) (Math.random() * (5 * Time.Minute)));
    }

    public ClearGoldFarmerLogEvent() {

    }
    
    private int getNowDateId(long time) {
        return Integer.parseInt(new SimpleDateFormat("yyyyMMdd").format(new Date(time)).replace("-", ""));
    }

    @Override
    public void exec() {
        long now = Time.nowLong();
        LoggerService.debug("clear gold farmer log start : " + now);
        long time = now - 190 * Time.Day;
        int dateId = getNowDateId(time);
        LoggerService.debug("clear gold farmer log before " + dateId);
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        dbTool.executeUpdate("delete from " + GoldFarmerAlli.EntryTableName + " where date_id < " + dateId, new Object[] {});
        dbTool.executeUpdate("delete from " + GoldFarmerCollect.EntryTableName + " where date_id < " + dateId, new Object[] {});
        dbTool.executeUpdate("delete from " + GoldFarmerLocate.EntryTableName + " where date_id < " + dateId, new Object[] {});
        dbTool.executeUpdate("delete from " + GoldFarmerMarch.EntryTableName + " where date_id < " + dateId, new Object[] {});
        dbTool.executeUpdate("delete from " + GoldFarmerName.EntryTableName + " where date_id < " + dateId, new Object[] {});
        dbTool.executeUpdate("delete from " + GoldFarmerRob.EntryTableName + " where date_id < " + dateId, new Object[] {});
        
        LoggerService.debug("clear gold farmer log end : " + Time.nowLong());
        LoggerService.debug("clear gold farmer log total : " + (Time.nowLong() - now));
    }
    
    @Override
    public void onFailed(Throwable e) {
        ScheduleEventManager.instance.submit(new ClearGoldFarmerLogEvent(0));
    }

}
