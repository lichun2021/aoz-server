package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCShowUserTerm;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class ShowUserTermEvent extends ScheduleEvent {

    private long userId;

    public ShowUserTermEvent(long userId, long delay) {
        super(delay);
        this.userId = userId;
    }

    @Override
    public void exec() {
//        if (TutorialService.instance.showUserTerm(userId)) {
            RPCShowUserTerm.Response response = new RPCShowUserTerm.Response();
            response.success = true;
            response.sid = 0;

            WorldMessageManager.instance.send(userId, response);
//        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}
