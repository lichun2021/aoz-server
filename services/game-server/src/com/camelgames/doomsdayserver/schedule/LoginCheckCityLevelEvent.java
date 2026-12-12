package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.InvalidCityNodeManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class LoginCheckCityLevelEvent extends ScheduleEvent {

    private long userId;

    public LoginCheckCityLevelEvent(long userId) {
        super(Time.Second * 10);
        this.userId = userId;
    }

    @Override
    public void exec() {
        try {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                return;
            }
            UserInfo user = AccountService.instance.getUserInfo(userId);

            int cityLevel = CityService.instance.getBuilding(user, GlobalType.cityMajorCity.id()).getLevel();
            MapNode city = MapNodeManager.getInstance().getMapNodeWrite(user.getCityNodeId());
            if (city.isCity() && city.getLevel() != cityLevel && city.getUserId() == userId) {
                CityNode cityNode = (CityNode) city;
                cityNode.setLevel(cityLevel);
                cityNode.update();

                WorldUserManager.getInstance().refreshUser(user.getId());

                RankingManager.instance.recordRanking(RankInfoType.UserMajorCityLevel, user.getId());
            }
            InvalidCityNodeManager.instance.updateUserInfo(user.getId(), cityLevel, user.getAllianceId(), Time.nowInt());
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error " + e.getMessage());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}
