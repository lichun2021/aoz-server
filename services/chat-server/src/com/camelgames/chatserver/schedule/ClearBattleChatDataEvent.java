package com.camelgames.chatserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatComment;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatLike;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatServerConfig;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTip;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopic;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;

public class ClearBattleChatDataEvent extends ScheduleEvent {

    public ClearBattleChatDataEvent() {
        super(Time.Minute * 10);
    }

    @Override
    public void exec() {
        try {
            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
            if (isMinBattleServerId(dbTool)) {
                long expireTime = Time.nowLong() - Time.Week;

                List<Long> expireTopics = dbTool.getJdbcTemplate().queryForList("select id from " + BattleChatTopic.EntryTableName + " where change_time<" + expireTime, Long.class);
                if (expireTopics.size() > 0) {
                    dbTool.executeUpdate("delete from " + BattleChatTopic.EntryTableName + " where id in (" + GameUtility.convertListToString(expireTopics) + ")", new Object[] {});
                    dbTool.executeUpdate("delete from " + BattleChatComment.EntryTableName + " where topic_id in (" + GameUtility.convertListToString(expireTopics) + ")", new Object[] {});
                    dbTool.executeUpdate("delete from " + BattleChatLike.EntryTableName + " where topic_id in (" + GameUtility.convertListToString(expireTopics) + ")", new Object[] {});
                    dbTool.executeUpdate("delete from " + BattleChatTip.EntryTableName + " where topic_id in (" + GameUtility.convertListToString(expireTopics) + ")", new Object[] {});
                }
            }
        } catch (Throwable e) {
            LoggerService.error("update ClearBattleChatDataEvent error", e);
        } finally {
            ScheduleEventManager.instance.submit(new ClearBattleChatDataEvent());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public boolean isMinBattleServerId(JdbcDBTool dbTool) {
        List<Integer> servers = dbTool.getJdbcTemplate().queryForList("select id from " + BattleChatServerConfig.EntryTableName + " where status=1", Integer.class);
        int min = GameUtility.min(servers);
        return min == ConstantConfig.server_id;
    }

}
