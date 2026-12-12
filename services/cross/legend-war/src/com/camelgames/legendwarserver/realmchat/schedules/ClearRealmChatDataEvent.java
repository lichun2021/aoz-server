package com.camelgames.legendwarserver.realmchat.schedules;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.legendwarserver.realmchat.RealmChatService;
import com.camelgames.legendwarserver.schedule.LegendScheduleEvent;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ClearRealmChatDataEvent extends LegendScheduleEvent {

    public ClearRealmChatDataEvent() {
        super();
    }

    @Override
    public void exec() {
//        if (LegendService.instance.isMinBattleServerId()) {
//            long expireTime = Time.nowLong() - Time.Week * 2;
//
//            JdbcDBTool dbTool = RealmChatService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
//            List<Long> expireTopics = dbTool.getJdbcTemplate().queryForList("select id from " + RealmTopic.EntryTableName + " where change_time<" + expireTime, Long.class);
//            if (expireTopics.size() > 0) {
//                dbTool.executeUpdate("delete from " + RealmTopic.EntryTableName + " where id in (" + GameUtility.convertListToString(expireTopics) + ")", new Object[] {});
//                dbTool.executeUpdate("delete from " + RealmComment.EntryTableName + " where topic_id in (" + GameUtility.convertListToString(expireTopics) + ")", new Object[] {});
//                dbTool.executeUpdate("delete from " + RealmTopicLike.EntryTableName + " where topic_id in (" + GameUtility.convertListToString(expireTopics) + ")", new Object[] {});
//            }
//        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
