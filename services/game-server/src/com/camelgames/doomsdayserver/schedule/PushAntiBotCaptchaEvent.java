package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetCaptcha;
import com.camelgames.doomsdayserver.service.AntiBotCaptchaService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class PushAntiBotCaptchaEvent extends ScheduleEvent {
    private long userId;

    public PushAntiBotCaptchaEvent(long userId, long delay) {
        super(delay);
        this.userId = userId;
    }

    @Override
    public void exec() {
        RPCGetCaptcha.Response response = AntiBotCaptchaService.instance.generateCaptchaMessage(userId);
        if (response != null) {
            response.countDown = Math.max(response.countDown, GlobalConf.instance.getAntiBotMinLoginCountDownInSeconds()); //每次登录以后，重新发送的倒计时有一个最小时间
            LoggerService.debug("send antibot captcha!user={}, captcha={}", userId, AntiBotCaptchaService.instance.getUserCaptcha(userId).getCaptchaToken());
            WorldMessageManager.instance.send(userId, response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + userId;
    }
}
