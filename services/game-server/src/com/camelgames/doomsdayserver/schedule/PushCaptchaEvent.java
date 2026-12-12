package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetCaptcha;
import com.camelgames.doomsdayserver.service.CaptchaService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class PushCaptchaEvent extends ScheduleEvent {
    private long userId;

    public PushCaptchaEvent(long userId) {
        super((long) (3000 + 5000 * Math.random()));
        this.userId = userId;
    }

    @Override
    public void exec() {
        RPCGetCaptcha.Response response = CaptchaService.instance.generateCapcha(userId);
        WorldMessageManager.instance.send(userId, response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + userId;
    }
}
