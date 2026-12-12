package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class LoginCheckResourceMineEvent extends ScheduleEvent {

    private long userId;

    public LoginCheckResourceMineEvent(long userId) {
        super(Time.Minute);
        this.userId = userId;
    }

    @Override
    public void exec() {
        try {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                return;
            }
            int now = Time.nowInt();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<Map> resultMap = dbTool.getList("select id from " + Building.EntryTableName + " where user_id=? and status=? and finish_time>? and gid in (?,?,?,?)", new Object[] { userId,
                    BuildingStatus.idle.id(), now, GlobalType.cityIronMine.id(), GlobalType.cityFoodMine.id(), GlobalType.cityRareEarthMine.id(), GlobalType.cityOilMine.id() });
            if (resultMap.size() > 0) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                for (Map resultItem : resultMap) {
                    long id = ((Number) resultItem.get("id")).longValue();
                    Building build = CityService.instance.getBuildingById(user, id);
                    if (build.getFinishTime() > now) {
                        build.setFinishTime(Time.nowInt());
                        CityService.instance.update(build);
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.debug(getId() + " error ");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + userId;
    }

}
