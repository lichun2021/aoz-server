package com.camelgames.doomsdayserver.expeditionwar.schedules;

import java.util.List;

import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionStarManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDbToolManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionStar;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class UpdateExpeditionStarEvent extends ScheduleEvent {

    public UpdateExpeditionStarEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (Bootstrap.isStarted()) {
            int starId = ExpeditionStarManager.getStarId(ConstantConfig.server_id);
            JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getWriteDbTool();
            List<ExpeditionStar> stars = dbTool.queryList("select * from " + ExpeditionStar.EntryTableName + " where id=" + starId, ExpeditionStar.class, new Object[] {});
            for (ExpeditionStar star : stars) {
                if (star.getWinUser() == null) {
                    continue;
                }
                if (star.getWinUser().serverId != ConstantConfig.server_id) {
                    continue;
                }
                if (!WorldUserManager.getInstance().isLocalUser(star.getWinUser().id)) {
                    continue;
                }
                WorldUser user = WorldUserManager.getInstance().getUserRead(star.getWinUser().id);
                if (user == null) {
                    continue;
                }
                boolean needUpdate = false;
                if (user.getCustomIcon() != star.getWinUser().customIcon) {
                    star.getWinUser().customIcon = user.getCustomIcon();
                    needUpdate = true;
                }
                if (user.getSystemIcon() != star.getWinUser().icon) {
                    star.getWinUser().icon = user.getSystemIcon();
                    needUpdate = true;
                }
                if (!user.getName().equals(star.getWinUser().name)) {
                    star.getWinUser().name = user.getName();
                    needUpdate = true;
                }
                if (needUpdate) {
                    dbTool.update(star);
                }
            }
        }
    }

}
