package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.PetService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class FinishedPetIncubateEvent extends ScheduleEvent {

    private long userId;

    public FinishedPetIncubateEvent(long userId, int finishTime) {
        super(finishTime * Time.Second - Time.nowLong());
        this.userId = userId;
    }

    @Override
    public void exec() {
        if (WorldUserManager.getInstance().isLocalUser(userId)) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            PetService.instance.finishedIncubatePet(user);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}