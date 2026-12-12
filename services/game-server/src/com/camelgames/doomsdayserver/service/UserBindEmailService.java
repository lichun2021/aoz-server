package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;

import com.alipay.api.internal.util.StringUtils;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserBindEmail;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.BindEmailMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.internalrpc.RPCEMailBindSendVerify;
import com.camelgames.messages.internalrpc.RPCEmailUnbindSendVerify;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;

public class UserBindEmailService {

    public static UserBindEmailService instance;

    protected GameStorageManager storageManager;

    public UserBindEmailService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserBindEmail email) {
        this.storageManager.create(email);
    }

    public void update(UserBindEmail email) {
        this.storageManager.update(email);
        CommonResponse.getUpdate(email.getUserId()).bindEmailTip = this.getBindEmailTip(email.getUserId());
    }

    public void delete(UserBindEmail email) {
        this.storageManager.delete(email);
    }

    public UserBindEmail findEmail(long userId) {
        return this.storageManager.getCross(UserBindEmail.class, userId);
    }

    public void processLogin(UserInfo user) {
        refreshBindEmail(user);
        checkActiveMail(user.getId());
    }

    public void refreshBindEmail(UserInfo user) {
        UserBindEmail email = this.findEmail(user.getId());
        if (email == null) {
            email = new UserBindEmail();
            email.setUserId(user.getId());
            this.create(email);
        }
        if (ConstantConfig.taiqiCN) {
            return;
        }
        if (CityService.instance.getCityLevel(user.getId()) >= GlobalConf.instance.getEmailGreaterThanLvl() && !Strings.isNullOrEmpty(this.getBindEmailStr())) {
            sendRemindMail(user.getId());
        }
    }

    public void sendRemindMail(long userId) {
        if (ConstantConfig.taiqiCN) {
            return;
        }
        UserBindEmail email = this.findEmail(userId);
        if (email != null && !email.hasBind() && !Time.isSameWeek(Time.nowLong(), email.getRemindTime())) {
            BindEmailMail mail = new BindEmailMail();
            mail.setReceiver(userId);
            mail.setUserId(userId);
            mail.setMailType(MailType.BindEmail);
            mail.setValue1("1");
            MailService.instance.createNewMail(mail);

            email.setRemindTime(Time.nowLong());
            this.update(email);
        }
    }

    public int getBindEmailTip(long userId) {
        UserBindEmail email = this.findEmail(userId);
        return email != null && email.hasBind() ? 1 : 0;
    }

    public int getBindEmailCount(String emailAddr) {
        return GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + UserBindEmail.EntryTableName + " where email_addr='" + emailAddr + "'");
    }

    public void activeBindEmail(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "user %d is null", userId);
        Assertion.isTrue(user.isLocalUser(), RPCErrorType.ErrorDataError, "user %d not local user", userId);
        UserBindEmail email = UserBindEmailService.instance.findEmail(user.getId());
        email.setEmailAddr(email.getActiveEmailAddr());
        email.setActiveEmailAddr("");
        email.setActiveTime(0);
        UserBindEmailService.instance.update(email);
        checkActiveMail(userId);
    }

    public void unbindEmail(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "user %d is null", userId);
        Assertion.isTrue(user.isLocalUser(), RPCErrorType.ErrorDataError, "user %d not local user", userId);
        UserBindEmail email = UserBindEmailService.instance.findEmail(user.getId());
        email.setEmailAddr("");
        email.setFrozenTime(0);
        UserBindEmailService.instance.update(email);
    }

    public boolean sendBindEmail(long userId, String email) {
        try {
            RPCEMailBindSendVerify.Request request = new RPCEMailBindSendVerify.Request();
            request.uid = userId;
            request.email = email;
            RPCEMailBindSendVerify.Response response = GameUtility.call(this.getBindEmailStr(), request, RPCEMailBindSendVerify.Response.class);
            if (response.success) {
                LoggerService.debug("send bind email verify result={}", response.toString());
            } else {
                LoggerService.error("send bind email verify result={}", response.toString());
            }
            return response.success;
        } catch (Exception e) {
            LoggerService.error("send bind email verify error, uid=" + userId, e);
            return false;
        }
    }

    public boolean sendUnbindEmail(long userId, String email) {
        try {
            RPCEmailUnbindSendVerify.Request request = new RPCEmailUnbindSendVerify.Request();
            request.uid = userId;
            request.email = email;
            RPCEmailUnbindSendVerify.Response response = GameUtility.call(this.getBindEmailStr(), request, RPCEmailUnbindSendVerify.Response.class);
            if (response.success) {
                LoggerService.debug("send unbind email verify result={}", response.toString());
            } else {
                LoggerService.error("send unbind email verify result={}", response.toString());
            }
            return response.success;
        } catch (Exception e) {
            LoggerService.error("send unbind email verify error, uid=" + userId, e);
            return false;
        }
    }

    private String bindEmailStr = "";

    public void onBootstrap() {
        if (ConstantConfig.taiqiCN) {
            return;
        }
        checkParam();

        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {

            @Override
            public void exec() {
                checkParam();
            }

            @Override
            public String getId() {
                return UserBindEmailService.class.getSimpleName();
            }

        }, Time.Minute, Time.Minute);
    }

    public void checkParam() {
        String str = "";
        List<Map> resultItems = GameStorageManager.getInstance().getActivityDBTool().getList("select * from server_bind_email where server_id=" + ConstantConfig.server_id, new Object[] {});
        for (Map resultItem : resultItems) {
            str = resultItem.get("bind_email").toString();
        }
        this.bindEmailStr = str;
    }

    public String getBindEmailStr() {
        return bindEmailStr;
    }

    private void checkActiveMail(long userId) {
        if (ConstantConfig.taiqiCN) {
            return;
        }
        UserBindEmail email = UserBindEmailService.instance.findEmail(userId);
        if (email.hasBind() && !email.hasReward()) {
            BindEmailMail mail = new BindEmailMail();
            mail.setReceiver(userId);
            mail.setUserId(userId);
            mail.setMailType(MailType.BindEmail);
            mail.setValue1("2");
            mail.setValue2(email.getEmailAddr());
            email.setRewardTime(Time.nowLong());
            mail.setReward(RewardUtil.toList(GlobalConf.instance.getEmailFirstReward()));
            MailService.instance.createRewardMail(mail);
            this.update(email);
            CommonResponse.getUpdate(userId).bindEmailRewardRemind = false;
        }
    }

    public int supportBindEmail() {
        if (ConstantConfig.taiqiCN) {
            return 0;
        }
        return StringUtils.isEmpty(bindEmailStr) ? 0 : 1;
    }

    public Boolean bindEmailRewardRemind(long userId) {
        if (ConstantConfig.taiqiCN) {
            return null;
        }

        UserBindEmail email = UserBindEmailService.instance.findEmail(userId);
        if (!email.hasReward()) {
            return true;
        } else {
            return false;
        }
    }

}
