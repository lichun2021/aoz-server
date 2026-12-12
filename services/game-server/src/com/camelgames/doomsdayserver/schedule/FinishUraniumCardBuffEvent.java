package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FadeCardService;

public class FinishUraniumCardBuffEvent extends ScheduleEvent {

    private long userId;
    
    public FinishUraniumCardBuffEvent(long userId, long delay) {
        super(delay);
        this.userId = userId;
    }
    
    @Override
    public void exec() {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        CityService.instance.refreshUserEffects(user);
        CommonResponse.getUpdate(user.getId()).monthCard = FadeCardService.instance.getAllMonthCards(user);
    }
    
    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}
