package com.camelgames.doomsdayserver.service;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GeoIp;
import com.camelgames.doomsdayserver.bean.UserCaptcha;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetCaptcha;
import com.camelgames.doomsdayserver.schedule.PushCaptchaEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.github.cage.Cage;
import com.google.common.collect.Lists;

/**
 * 来自wao的验证码机制，aoz完全重写，所以废弃掉
 *
 */
@Deprecated
public class CaptchaService {
    public static CaptchaService instance;

    private Cage cage = new Cage();

    public CaptchaService() {
        instance = this;
    }

    private GameStorageManager storageManager;

    public void create(UserCaptcha t) {
        this.storageManager.create(t);
    }

    public void delete(UserCaptcha t) {
        this.storageManager.delete(t);
    }

    public void update(UserCaptcha t) {
        this.storageManager.update(t);
    }

    public UserCaptcha getUserCaptcha(long userId) {
        return this.storageManager.getCross(UserCaptcha.class, userId);
    }

    public boolean isInCaptcha(long userId) {
        UserCaptcha captcha = this.getUserCaptcha(userId);
        if (captcha == null)
            return false;

        if (TutorialService.instance.isFinishForceStep(userId))
            return StringUtils.isNotEmpty(captcha.getCaptchaToken());
        return false;
    }

    public void checkPushCaptcha(long userId) {
        if (ConstantConfig.enable_captcha && TutorialService.instance.isFinishForceStep(userId)) {
            final UserInfo user = AccountService.instance.getUserInfo(userId);
            UserCaptcha captcha = this.getUserCaptcha(userId);
            if (captcha == null) {
                captcha = new UserCaptcha();
                captcha.setId(userId);
                this.create(captcha);
            }
            String ip = AccountExtService.instance.getUserIp(userId);
            boolean needCaptcha = isInCaptcha(userId);
            if (!needCaptcha) {
                int createAccountDay = (Time.nowInt() - user.getCreateTime()) / (3600 * 24) + 1;
                int userCaptchaDay = captcha.getCaptchaLastPushDay();
                if (!PaymentService.instance.isPaid(userId) && GeoIp.instance.isFromCountry(ip, "CN") && !Time.isSameDay(Time.nowLong(), captcha.getLastCaptchaTime() * 1000L)) {
                    for (int day : SystemConfigService.instance.getCaptchaPushDay()) {
                        if (userCaptchaDay < day && createAccountDay >= day) {
                            needCaptcha = true;
                            break;
                        }
                    }
                }
            }
            if (needCaptcha) {
                ScheduleEventManager.instance.submit(new PushCaptchaEvent(userId));
            }
        }
    }

    public boolean checkCaptcha(long userId, String captchaToken) {
        UserCaptcha captcha = this.getUserCaptcha(userId);
        boolean ret = StringUtils.isEmpty(captcha.getCaptchaToken()) || StringUtils.equalsIgnoreCase(captcha.getCaptchaToken(), captchaToken.trim());
        if (ret && !StringUtils.isEmpty(captcha.getCaptchaToken())) {
            captcha.setCaptchaToken(null);
            for (int day : SystemConfigService.instance.getCaptchaPushDay()) {
                if (captcha.getCaptchaLastPushDay() < day) {
                    captcha.setCaptchaLastPushDay(day);
                    break;
                }
            }
            captcha.setLastCaptchaTime(Time.nowInt());
            update(captcha);
            WorldUserManager.getInstance().refreshUser(userId);
        }
        return ret;
    }

    public RPCGetCaptcha.Response generateCapcha(long userId) {
        UserCaptcha captcha = this.getUserCaptcha(userId);
        String token = cage.getTokenGenerator().next();
        if (token.length() > 6) {
            token = token.substring(0, 6);
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            cage.draw(token, output);
        } catch (IOException e) {
            LoggerService.error("create captcha error, " + e.getMessage());
            return null;
        }
        captcha.setCaptchaToken(token);
        update(captcha);
        WorldUserManager.getInstance().refreshUser(userId);
        RPCGetCaptcha.Response response = new RPCGetCaptcha.Response();
        response.captchaImg = output.toByteArray();
        ViewService.instance.fillResponseMessage(response);
        return response;
    }

    public static void main(String[] argv) {
        Cage cage = new Cage();
        String token = cage.getTokenGenerator().next().substring(0, 6);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            cage.draw(token, output);
            FileOutputStream out = new FileOutputStream("test.jpg");
            out.write(output.toByteArray());
            out.flush();
        } catch (IOException e) {
            LoggerService.error("create captcha error, " + e.getMessage());
        }

    }

    public void checkCaptchaOnSyncFilter(final long userId, int action) {
        if (WorldUserManager.getInstance().isInCaptcha(userId)) {
            List<Integer> whitelistAction = Lists.newArrayList(RPCAction.getCaptcha.id(), RPCAction.checkCaptcha.id(), RPCAction.sync.id(), RPCAction.updateAccount.id());
            if (!whitelistAction.contains(action)) {
                ScheduleEventManager.instance.submitOnCommit(new PushCaptchaEvent(userId));
                throw RPCExceptions.error(RPCErrorType.ErrorDropRequest);
            }
        }
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
}