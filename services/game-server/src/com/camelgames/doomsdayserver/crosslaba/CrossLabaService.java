package com.camelgames.doomsdayserver.crosslaba;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.tools.Time;

public class CrossLabaService {

    public static CrossLabaService instance = new CrossLabaService();

    public void onBootstrap() {
        loadInitData();

        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                loadInitData();
            }

            @Override
            public String getId() {
                return CrossLabaService.class.getSimpleName();
            }
        }, Time.Second * 5, Time.Minute);
    }

    private void loadInitData() {
        CrossLabaDataManager.instance.loadServerConfigMap();
        CrossLabaDataManager.instance.loadCrossLabaActInfoMap();
    }

}
