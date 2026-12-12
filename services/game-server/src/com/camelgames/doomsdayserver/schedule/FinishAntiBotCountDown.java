package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.AntiBotCaptchaService;

public class FinishAntiBotCountDown extends ScheduleEvent {
    private long userId;

    public FinishAntiBotCountDown(long userId, long delay) {
        super(delay);
        this.userId = userId;
    }

    @Override
    public void exec() {
        AntiBotCaptchaService.instance.checkCaptchaCountDown(userId);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + userId;
    }
}
