package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class LoginCheckZombiePetExploreEvent extends ScheduleEvent {

    private long userId;

    public LoginCheckZombiePetExploreEvent(long userId) {
        super(Time.Minute);
        this.userId = userId;
    }

    @Override
    public void exec() {
        try {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                return;
            }
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<Map> resultMap = dbTool.getList("select id, user_id, gid, explore_end_time, explore_status from zombie_pet where id>0 and explore_status = 1 and user_id=?", new Object[] { userId });
            for (Map resultItem : resultMap) {
                long id = ((Number) resultItem.get("id")).longValue();
                long userId = ((Number) resultItem.get("user_id")).longValue();
                int finishTime = ((Number) resultItem.get("explore_end_time")).intValue();
                int gid = ((Number) resultItem.get("gid")).intValue();

                ScheduleEvent event = new FinishZombiePetExploreEvent(userId, gid, finishTime * Time.Second);
                if (ScheduleEventManager.instance.hasFuture(event.getId()))
                    continue;
                ScheduleEventManager.instance.submit(event);
            }
        } catch (Exception e) {
            LoggerService.debug(getId() + "  error ");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + userId;
    }

}
