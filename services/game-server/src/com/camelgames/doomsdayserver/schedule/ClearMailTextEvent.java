package com.camelgames.doomsdayserver.schedule;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.world.MailManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class ClearMailTextEvent extends ScheduleEvent {

    /**
     * key: 表名字
     * 
     * value: 邮件中title id为0的最大值
     * 
     * 这个表主要用于过滤那些没有titleid=0的邮件类型，以便能够快速查询
     */
    private Map<String, Long> lastNoTextTitleIdMap = new HashMap<String, Long>();
    private Map<String, Long> lastNoTExtContentIdMap = new HashMap<String, Long>();

    @SuppressWarnings("rawtypes")
    @Override
    public void exec() {
        LoggerService.debug("clear mail text event running!");
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();

            Set<Long> set1 = Sets.newHashSet();
            List<Map> resultMap = dbTool.getList("select id from " + MailText.EntryTableName, new Object[] {});
            for (Map row : resultMap) {
                set1.add(((Number) row.get("id")).longValue());
            }

            Set<Long> set2 = Sets.newHashSet();
            List<String> tableNames = Lists.newArrayList(MailManager.MailEntryTableNameMap.values());
            tableNames.add(BroadcastMail.EntryTableName);
            for (String tableName : tableNames) {
                long maxId = dbTool.getJdbcTemplate().queryForLong("select max(id) from " + tableName);
                resultMap = dbTool.getList("select distinct title from " + tableName + " where id > ? and title <> ?",
                        new Object[] { getLastNoTextId(tableName, lastNoTextTitleIdMap), MailText.NO_TEXT });
                if (resultMap.size() == 0) {
                    lastNoTextTitleIdMap.put(tableName, maxId);
                }
                for (Map subRow : resultMap) {
                    set2.add(((Number) subRow.get("title")).longValue());
                }

                resultMap = dbTool.getList("select distinct content from " + tableName + " where id > ? and content <> ?",
                        new Object[] { getLastNoTextId(tableName, lastNoTExtContentIdMap), MailText.NO_TEXT });
                if (resultMap.size() == 0) {
                    lastNoTExtContentIdMap.put(tableName, maxId);
                }
                for (Map subRow : resultMap) {
                    set2.add(((Number) subRow.get("content")).longValue());
                }
            }
            set2.remove(MailText.NO_TEXT);

            Set<Long> difference = Sets.difference(set1, set2);
            int maxCount = 50000;
            int count = 0;
            for (long textId : difference) {
                TextService.instance.delete(MailText.class, -1, textId);
                count++;
                if (count >= maxCount) {
                    break;
                }
            }
            if (count > 0) {
                LoggerService.debug("Clear Mail Text Event, clear {} textId", count);
            }

        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    private long getLastNoTextId(String tableName, Map<String, Long> map) {
        Long value = map.get(tableName);
        return value != null ? value.longValue() : 0;
    }

}
