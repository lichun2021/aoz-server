package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.AutomaticKillMonster;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.tools.Time;

public class AutoSMOffLineNoticeEvent extends ScheduleEvent {

    @Override
    public void exec() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        //user_info表的last_sync_time有几分钟延迟
        String sql = "SELECT a.user_id FROM " + AutomaticKillMonster.EntryTableName + " a," + UserInfo.EntryTableName + " u where a.auto_state = 1 and a.user_id = u.id and " + Time.nowInt()
                + " - u.last_sync_time >= 900 and " + Time.nowInt() + " - u.last_sync_time < 960 ";
        List<Long> list = dbTool.getJdbcTemplate().queryForList(sql, Long.class);
        for (Long userId : list) {
            OfflineMsgService.instance.recordMessage(userId, NoticeType.autoSMOffLineNotice, null);

        }
        if (list.size() > 0) {
            LoggerService.debug("AutoSMOffLineNotice userlist:" + list.toString());
        }
    }

    @Override
    public String getId() {
        return AutoSMOffLineNoticeEvent.class.getSimpleName();
    }

}
