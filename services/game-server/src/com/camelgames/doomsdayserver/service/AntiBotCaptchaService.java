package com.camelgames.doomsdayserver.service;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserAntiBotCaptcha;
import com.camelgames.doomsdayserver.bean.UserAntiBotCaptchaLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetCaptcha;
import com.camelgames.doomsdayserver.rpc.RPCTokenManager;
import com.camelgames.doomsdayserver.schedule.FinishAntiBotCountDown;
import com.camelgames.doomsdayserver.schedule.PushAntiBotCaptchaEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.RamCache;
import com.camelgames.tools.Time;
import com.github.cage.Cage;

/**
 * aoz这边新开发的反机器人脚本进攻的验证码服务
 * 
 * @author ocean
 *
 */
public class AntiBotCaptchaService {
    public static AntiBotCaptchaService instance;

    private Cage cage = new Cage();

    RamCache cache = new RamCache("anti_bot_captcha");

    public static class BotActionRecord {
        private long userId;
        private long refreshTime;
        private AtomicInteger attackAllianceNodeCount;

        public BotActionRecord(long userId) {
            this.userId = userId;
            attackAllianceNodeCount = new AtomicInteger();
        }

        public long getUserId() {
            return userId;
        }

        public void setUserId(long userId) {
            this.userId = userId;
        }

        public long getRefreshTime() {
            return refreshTime;
        }

        public void setRefreshTime(long refreshTime) {
            this.refreshTime = refreshTime;
        }

        public void clear() {
            attackAllianceNodeCount.set(0);
        }

        public int addAttackAllianceNodeCount(int addCount) {
            return attackAllianceNodeCount.addAndGet(addCount);
        }

        public int getAttackAllianceNodeCount() {
            return attackAllianceNodeCount.intValue();
        }
    }

    public AntiBotCaptchaService() {
        instance = this;
        cache.setDefaultxLifeTime(Time.Hour * 6);
    }

    private GameStorageManager storageManager;

    public void create(UserAntiBotCaptcha t) {
        this.storageManager.create(t);
    }

    public void delete(UserAntiBotCaptcha t) {
        this.storageManager.delete(t);
    }

    public void update(UserAntiBotCaptcha t) {
        this.storageManager.update(t);
    }

    public UserAntiBotCaptcha getUserCaptcha(long userId) {
        UserAntiBotCaptcha captcha = this.storageManager.getCross(UserAntiBotCaptcha.class, userId);
        if (captcha == null) {
            captcha = new UserAntiBotCaptcha();
            captcha.setUserId(userId);
            captcha.setCount(0);
            captcha.setCaptchaToken(null);
            captcha.setRefreshTime(Time.nowInt());
            this.create(captcha);
        } else if (!Time.isSameDay(Time.nowLong(), captcha.getRefreshTime()) && captcha.getCount() > 0) {
            captcha.setRefreshTime(Time.nowInt());
            captcha.setCount(0);
            this.update(captcha);
        }
        return captcha;
    }

    public boolean isInCaptcha(long userId) {
        UserAntiBotCaptcha captcha = this.storageManager.getCross(UserAntiBotCaptcha.class, userId);
        return captcha != null && captcha.hasCaptchaToken();
    }

    public boolean checkCaptcha(long userId, String captchaToken) {
        UserAntiBotCaptcha captcha = this.getUserCaptcha(userId);
        boolean ret = !captcha.hasCaptchaToken() || StringUtils.equalsIgnoreCase(captcha.getCaptchaToken(), captchaToken.trim());
        if (ret) {
            if (captcha.hasCaptchaToken()) {
                this.storageManager.getDbTool()
                        .save(new UserAntiBotCaptchaLog(userId, WorldUserManager.getInstance().getUserRead(userId).getName(),
                                UserAntiBotCaptchaLog.EVENT_CHECK_SUCCESS));
            }
            captcha.setCaptchaToken(null);
            this.update(captcha);
            WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(userId);
            worldUser.setInCaptcha(false);
            worldUser.update();
        } else {
            this.storageManager.getDbTool()
                    .save(new UserAntiBotCaptchaLog(userId, WorldUserManager.getInstance().getUserRead(userId).getName(),
                            UserAntiBotCaptchaLog.EVENT_CHECK_SUCCESS));
        }
        return ret;
    }

    public RPCGetCaptcha.Response refreshCaptcha(long userId) {
        UserAntiBotCaptcha captcha = this.getUserCaptcha(userId);
        String token = cage.getTokenGenerator().next();
        if (token.length() > 6) {
            token = token.substring(0, 6);
        }
        captcha.setCaptchaToken(token);
        this.update(captcha);
        this.storageManager.getDbTool()
                .save(new UserAntiBotCaptchaLog(userId, WorldUserManager.getInstance().getUserRead(userId).getName(), UserAntiBotCaptchaLog.EVENT_REFRESH));

        return generateCaptchaMessage(userId);
    }

    private int computeCountDownInSeconds(UserAntiBotCaptcha captcha) {
        long countDownInMills = captcha.getLastCaptchaTime() + GlobalConf.instance.getAntiBotCaptchaCountDown() - Time.nowLong();
        return Math.max(0, (int) (countDownInMills / 1000)) + 1;
    }

    public RPCGetCaptcha.Response generateCaptchaMessage(long userId) {
        UserAntiBotCaptcha captcha = this.getUserCaptcha(userId);
        if (!captcha.hasCaptchaToken()) {
            return null;
        } else {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            try {
                cage.draw(captcha.getCaptchaToken(), output);
            } catch (IOException e) {
                LoggerService.error("create captcha error!user=" + userId + ", token=" + captcha.getCaptchaToken(), e);
                return null;
            }

            RPCGetCaptcha.Response response = new RPCGetCaptcha.Response();
            response.captchaImg = output.toByteArray();
            response.countDown = computeCountDownInSeconds(captcha);
            ViewService.instance.fillResponseMessage(response);
            return response;
        }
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
            out.close();
        } catch (IOException e) {
            LoggerService.error("create captcha error, " + e.getMessage());
        }

    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public BotActionRecord testGetActionRecord(long userId) {
        return (BotActionRecord) this.cache.get(new Long(userId).toString());
    }
    public void recordAttackAllianceNode(long userId, int attackCount) {
        if (!SystemConfigService.instance.enableAntiBotCaptcha()) {
            return;
        }
        WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(userId);
        if (worldUser.isInCaptcha()) {
            return;
        }

        BotActionRecord record = (BotActionRecord) this.cache.get(new Long(userId).toString());
        if (record == null) {
            record = new BotActionRecord(userId);
            cache.set(new Long(userId).toString(), record);
        }
        long timeNow = Time.nowLong();
        if (timeNow / Time.Hour != record.getRefreshTime() / Time.Hour) {
            record.setRefreshTime(timeNow);
            record.clear();
        }
        if (record.addAttackAllianceNodeCount(attackCount) >= GlobalConf.instance.getAntiBotAttackAllianceNodeCount()) {
            UserAntiBotCaptcha captcha = this.getUserCaptcha(userId);
            if (captcha.getCount() < GlobalConf.instance.getMaxAntiBotCaptchaDayCount()) {
                long randomDelay = ((int) (5 + 5 * Math.random())) * Time.Second;
                String token = cage.getTokenGenerator().next();
                if (token.length() > 6) {
                    token = token.substring(0, 6);
                }
                captcha.setCaptchaToken(token);
                captcha.setCount(captcha.getCount() + 1);
                captcha.setRefreshTime(timeNow);
                captcha.setLastCaptchaTime(Time.nowLong() + randomDelay);
                this.update(captcha);
                ScheduleEventManager.instance.submit(new PushAntiBotCaptchaEvent(userId, randomDelay));
                ScheduleEventManager.instance.submit(new FinishAntiBotCountDown(userId, (computeCountDownInSeconds(captcha) + 5) * Time.Second));
                this.storageManager.getDbTool().save(new UserAntiBotCaptchaLog(userId, worldUser.getName(), UserAntiBotCaptchaLog.EVENT_CREATE_TOKEN));

                worldUser.setInCaptcha(true);
                worldUser.update();
                record.clear();
            }
        }
    }

    public void checkCaptchaCountDown(long userId) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(userId);
        if (!worldUser.isInCaptcha()) {
            return;
        }
        UserAntiBotCaptcha captcha = this.getUserCaptcha(userId);
        if (!captcha.hasCaptchaToken()) {
            worldUser.setInCaptcha(false);
            worldUser.update();
            return;
        }
        long t = captcha.getLastCaptchaTime() + GlobalConf.instance.getAntiBotCaptchaCountDown() - Time.nowLong();
        if (t > 0) {
            ScheduleEventManager.instance.submit(new FinishAntiBotCountDown(userId, t + 1));
        } else {
            LoggerService.error("reach antibot captcha count down!user={}", userId);
            RPCTokenManager tokenManager = GameStorageManager.getInstance().getTokenManager();
            UserInfo user = AccountService.instance.getUserInfo(userId);
            tokenManager.removeToken(user.getToken());
            this.storageManager.getDbTool()
                    .save(new UserAntiBotCaptchaLog(userId, WorldUserManager.getInstance().getUserRead(userId).getName(), UserAntiBotCaptchaLog.EVENT_KICKOUT));
        }
    }

    public void processLogin(UserInfo user) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        if (!worldUser.isInCaptcha()) {
            return;
        }
        UserAntiBotCaptcha captcha = this.getUserCaptcha(user.getId());
        if (!captcha.hasCaptchaToken()) {
            worldUser.setInCaptcha(false);
            worldUser.update();
            return;
        }

        long randomDelayInSecond = ((int) (5 + 5 * Math.random()));
        ScheduleEventManager.instance.submit(new PushAntiBotCaptchaEvent(user.getId(), randomDelayInSecond * Time.Second));
        ScheduleEventManager.instance
                .submit(new FinishAntiBotCountDown(user.getId(),
                        (randomDelayInSecond + 5 + Math.max(computeCountDownInSeconds(captcha), GlobalConf.instance.getAntiBotMinLoginCountDownInSeconds()))
                                * Time.Second));
    }
}