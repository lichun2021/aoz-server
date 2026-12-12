package com.camelgames.doomsdayserver.cross;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.tools.Time;

public class AlliBattleLiveOpenManager {

    public static AlliBattleLiveOpenManager instance = new AlliBattleLiveOpenManager();

    private boolean openLive = false;

    public void onBootstrap() {
        loadFromDB();

        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                loadFromDB();
            }

            @Override
            public String getId() {
                return "AlliBattleLiveOpenManager";
            }
        }, Time.Minute, Time.Minute / 2);
    }

    private void loadFromDB() {
        openLive = GameStorageManager.getInstance().getActivityDBTool().getJdbcTemplate().queryForInt("select count(1) from server_open_alli_battle_live where min_server_id="
                + ConstantConfig.server_id) > 0;
    }

    public int getOpenLiveFlag() {
        return openLive ? 1 : 0;
    }

}
