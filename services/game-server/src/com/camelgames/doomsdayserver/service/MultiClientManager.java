package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewIosFilterCode;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class MultiClientManager {

    public static MultiClientManager instance = new MultiClientManager();

    private List<String> androidFilterCode = Lists.newArrayList();
    private List<ViewIosFilterCode> iosFilterCode = Lists.newArrayList();
    private List<String> androidComputerFilterCode = Lists.newArrayList();

    public void onBootstrap() {
        loadFromDb();

        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {

            @Override
            public void exec() {
                loadFromDb();
            }

            @Override
            public String getId() {
                return MultiClientManager.class.getSimpleName();
            }

        }, Time.Second * 5, Time.Second * 5);
    }

    private void loadFromDb() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
        this.androidFilterCode = dbTool.getJdbcTemplate().queryForList("select distinct filter_code from multi_client where server_id in (" + ConstantConfig.server_id + ", -1)", String.class);

        Map<Integer, ViewIosFilterCode> iosFilterMap = Maps.newHashMap();
        List<Map> resultItems = dbTool.getList("select group_id, filter_code from multi_client_ios where server_id in (" + ConstantConfig.server_id + ", -1)", new Object[] {});
        for (Map resultItem : resultItems) {
            int groupId = ((Number) resultItem.get("group_id")).intValue();
            String groupStr = resultItem.get("filter_code").toString();
            ViewIosFilterCode v = iosFilterMap.get(groupId);
            if (v == null) {
                v = new ViewIosFilterCode();
                iosFilterMap.put(groupId, v);
            }
            v.addFilter(groupStr);
        }

        this.iosFilterCode = Lists.newArrayList(iosFilterMap.values());
        this.androidComputerFilterCode = dbTool.getJdbcTemplate().queryForList("select distinct filter_code from multi_client_computor where server_id in (" + ConstantConfig.server_id + ", -1)",
                String.class);
    }

    public List<String> getAndroidFilterCode() {
        return Lists.newArrayList(androidFilterCode);
    }

    public List<ViewIosFilterCode> getIosFilterCode() {
        return Lists.newArrayList(iosFilterCode);
    }

    public List<String> getAndroidComputerFilterCode() {
        return Lists.newArrayList(androidComputerFilterCode);
    }

}
