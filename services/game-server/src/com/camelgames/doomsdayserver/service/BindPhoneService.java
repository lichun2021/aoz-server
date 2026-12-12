package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.VerificationCodeConstants;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.ServerBindPhone;
import com.camelgames.doomsdayserver.bean.UserBindPhone;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGSGetUserBindDevice;
import com.camelgames.doomsdayserver.schedule.BindUserPhoneEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BindPhoneService {
    public static String phone_channel_name = "cell";
    ExecutorService theadPool = Executors.newSingleThreadExecutor();
    public static BindPhoneService instance;
    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public BindPhoneService() {
        instance = this;
    }

    // 异步任务如果失败需要通知用户没有成功发送验证码
    public void addSendVerificationCodeTask(long userId) {
        BindUserPhoneEvent event = new BindUserPhoneEvent(userId);
        ScheduleEventManager.instance.submitOutLinkEvent(event);
    }

    public boolean isPhoneChannel(String channel) {
        return phone_channel_name.equalsIgnoreCase(channel);
    }

    public UserBindPhone getOrCreateUserBindPhone(long userId) {
        UserBindPhone phone = storageManager.getCross(UserBindPhone.class, userId);
        if (phone == null) {
            phone = new UserBindPhone();
            phone.setUserId(userId);
            createBindPhone(phone);
        }
        return phone;
    }

    private void createBindPhone(UserBindPhone phone) {
        storageManager.create(phone);
    }

    public void checkCode(long userId, String checkCode) {
        Assertion.isTrue(checkCode != null, RPCErrorType.ErrorChannelPhoneWrongCode, "userId:%d,code:%s", userId, checkCode);
        checkCode = checkCode.trim();
        Assertion.isTrue(VerificationCodeConstants.checkCodeValid(checkCode), RPCErrorType.ErrorChannelPhoneWrongCode, "userId:%d,code:%s", userId, checkCode);

        UserBindPhone bindPhone = BindPhoneService.instance.getOrCreateUserBindPhone(userId);
        Assertion.isTrue(bindPhone.hasVerificationCode(checkCode), RPCErrorType.ErrorChannelPhoneWrongCode, "userId:%d,code:%s,getCode:%s", userId, checkCode, bindPhone.getCodeStr());
        bindPhone.clearVerificationCode();
        update(bindPhone);
    }

    public void update(UserBindPhone bindPhone) {
        storageManager.update(bindPhone);

    }

    public void assertionSamePhone(String userPhone, String channelUId) {
        VerificationCodeConstants.checkPhone(userPhone);
        VerificationCodeConstants.checkPhone(channelUId);
        Assertion.isTrue(userPhone.equalsIgnoreCase(channelUId), RPCErrorType.ErrorChannelPhoneBindError, "bindphone:%s,channelUid:%s", userPhone, channelUId);
    }

    public RPCGSGetUserBindDevice.Response getBindDeviceResponse(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RPCGSGetUserBindDevice.Response response = new RPCGSGetUserBindDevice.Response();
        if (!AccountService.instance.isBindChannel(user, BindPhoneService.phone_channel_name)) {
            return response;
        }

        response.registerDevice = user.getDeviceId();
        UserBindPhone bindPhone = BindPhoneService.instance.getOrCreateUserBindPhone(userId);
        if (StringUtils.isNotBlank(bindPhone.getBindDeviceId())) {
            response.bindDevice = bindPhone.getBindDeviceId();
        }
        return response;

    }

    public UserBindPhone findBindPhoneOnly(long userId) {
        return storageManager.getCross(UserBindPhone.class, userId);
    }

    public void createServerBindPhone(ServerBindPhone phone) {
        this.storageManager.create(phone);
    }

    public void updateServerBindPhone(ServerBindPhone phone) {
        this.storageManager.update(phone);
    }

    public ServerBindPhone findServerBindPhone(String phoneNum) {
        List<ServerBindPhone> list = this.storageManager.getDbTool()
                .queryList("select * from " + ServerBindPhone.EntryTableName + " where phone='" + phoneNum + "'", ServerBindPhone.class, new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }

    public void checkServerBindPhone(UserInfo user, String phone) {
        ServerBindPhone serverBindPhone = BindPhoneService.instance.findServerBindPhone(phone);
        if (serverBindPhone == null) {
            serverBindPhone = new ServerBindPhone();
            serverBindPhone.setPhone(phone);
            BindPhoneService.instance.createServerBindPhone(serverBindPhone);
        }
        if (!Time.isSameDay(Time.nowLong(), serverBindPhone.getBindTime())) {
            serverBindPhone.setBindNum(0);
            serverBindPhone.setBindTime(Time.nowLong());
            BindPhoneService.instance.updateServerBindPhone(serverBindPhone);
        }
        Assertion.isTrue(serverBindPhone.getBindNum() < GlobalConf.instance.getServerBindPhoneLimit(), RPCErrorType.ErrorBindPhoneDailyLimit,
                "user %d server bind phone %s daily limit", user.getId(), phone);
    }

    public void sendServerBindPhone(UserInfo user, String phone) {
        ServerBindPhone serverBindPhone = BindPhoneService.instance.findServerBindPhone(phone);
        if (serverBindPhone == null) {
            serverBindPhone = new ServerBindPhone();
            serverBindPhone.setPhone(phone);
            BindPhoneService.instance.createServerBindPhone(serverBindPhone);
        }
        if (!Time.isSameDay(Time.nowLong(), serverBindPhone.getBindTime())) {
            serverBindPhone.setBindNum(0);
            serverBindPhone.setBindTime(Time.nowLong());
        }
        serverBindPhone.setBindNum(serverBindPhone.getBindNum() + 1);
        BindPhoneService.instance.updateServerBindPhone(serverBindPhone);
    }

}
