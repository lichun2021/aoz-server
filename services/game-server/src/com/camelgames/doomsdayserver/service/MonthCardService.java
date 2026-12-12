package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.MonthCardInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.MonthCardConf;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.schedule.FinishMonthCardBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class MonthCardService {

    public static MonthCardService instance = new MonthCardService();

    public int getTechEffectValue(UserInfo user, TechEffectType type, MonthCardInfo info) {
        int count = 0;
        if (info != null && info.isTakeEffect()) {
            MonthCardConf conf = PaymentConfManager.instance.getMonthCardConfByChannel(user.getLoginChannel());
            count += conf == null ? 0 : conf.getEffectValue(type);
        }
        return count;
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo user) {
        MonthCardInfo monthInfo = PaymentService.instance.getMonthCardInfo(user.getId());
        if (monthInfo != null && monthInfo.isTakeEffect()) {
            MonthCardConf conf = PaymentConfManager.instance.getMonthCardConfByChannel(user.getLoginChannel());
            return conf.getEffectMap();
        } else {
            return null;
        }
    }

    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<Map> resultMap = dbTool.getList("select user_id,end_time from " + MonthCardInfo.EntryTableName + " where end_time>" + Time.nowLong(), new Object[] {});
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            long endTime = ((Number) row.get("end_time")).longValue();
            ScheduleEventManager.instance.submit(new FinishMonthCardBuffEvent(userId, endTime));
        }

    }

}
