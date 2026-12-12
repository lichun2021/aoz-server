package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class LoginCheckBuildingStartEvent extends ScheduleEvent {

    private long userId;

    public LoginCheckBuildingStartEvent(long userId) {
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
            List<Map> resultMap = dbTool.getList("select id, user_id, finish_time, status from user_building where id>0 and status in (?,?,?,?) and user_id=?", new Object[] { BuildingStatus.producing
                    .id(), BuildingStatus.construct.id(), BuildingStatus.upgrading.id(), BuildingStatus.demolishing.id(), userId });
            for (Map resultItem : resultMap) {
                long id = ((Number) resultItem.get("id")).longValue();
                long userId = ((Number) resultItem.get("user_id")).longValue();
                int finishTime = ((Number) resultItem.get("finish_time")).intValue();
                BuildingStatus status = IdEnum.get(BuildingStatus.class, (Integer) resultItem.get("status"));

                ScheduleEvent event = new FinishBuildingEvent(userId, id, finishTime, status);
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
