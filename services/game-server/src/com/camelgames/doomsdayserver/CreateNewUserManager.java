package com.camelgames.doomsdayserver;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Sets;

public class CreateNewUserManager {

    public static CreateNewUserManager instance = new CreateNewUserManager();

    private Set<String> whiteDeviceSet = Sets.newHashSet();

    public void onBootstrap() {
        loadFromDb();

        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                loadFromDb();
            }

            @Override
            public String getId() {
                return "CreateNewUserManager";
            }
        }, Time.Second * 30, Time.Second * 5);
    }

    private void loadFromDb() {
        Set<String> newWhiteDeviceSet = Sets.newHashSet();
        List<Map> resultItems = GameStorageManager.getInstance().getActivityDBTool().getList("select * from server_create_new_user", new Object[] {});
        for (Map row : resultItems) {
            newWhiteDeviceSet.add(row.get("device_id").toString().trim());
        }
        this.whiteDeviceSet = newWhiteDeviceSet;
    }

    public boolean isDeviceInWhitelist(UserInfoExt ext) {
        return ext != null && !Strings.isNullOrEmpty(ext.getCurrentDeviceId()) ? this.whiteDeviceSet.contains(ext.getCurrentDeviceId()) : false;
    }

}
