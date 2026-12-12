package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.WallInfo;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.WallService;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.tools.Time;

public class LoginCheckCityBurnEvent extends ScheduleEvent {

    private long userId;

    public LoginCheckCityBurnEvent(long userId) {
        super(Time.Second * 15);
        this.userId = userId;
    }

    @Override
    public void exec() {
        try {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (!user.isLocalUser()) {
                return;
            }
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(user.getCityNodeId());
            if (mapNode.isCity() && mapNode.getUserId() == user.getId()) {
                WallInfo wall = WallService.instance.getWallInfo(user);
                if (wall == null) {
                    return;
                }
                CityNode cityNode = (CityNode) mapNode;
                if (cityNode.isBurning() && !wall.isBurning()) {
                    cityNode.setBurning(false);
                    cityNode.needSync();
                    cityNode.update();
                }
            }
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error " + e.getMessage());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}
