package com.camelgames.doomsdayserver.schedule;

import com.camelgames.Assertion;
import com.camelgames.VerificationCodeConstants;
import com.camelgames.doomsdayserver.bean.UserBindPhone;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBindPhone;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.BindPhoneService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.Map;

public class BindUserPhoneEvent extends ScheduleEvent {
    private long userId;

    public BindUserPhoneEvent(long userId) {
        super();
        this.userId = userId;
    }

    @Override
    public void exec() {
        UserBindPhone bindPhone = BindPhoneService.instance.getOrCreateUserBindPhone(userId);
        String phone = bindPhone.getPhone();
        String verificationCode = bindPhone.getVerificationCode();
        VerificationCodeConstants.checkPhone(phone);

        if (!StringUtils.isEmpty(verificationCode)) {
            UserInfo ui = AccountService.instance.getUserInfo(userId);

            Map<Object, Object> p = Maps.newHashMap();
            p.put("channel_user_id", bindPhone.getPhone());
            p.put("login_channel", ui.getLoginChannel());
            p.put("user_id", userId);
            p.put("code", bindPhone.getVerificationCode());
            String ret = VerificationCodeConstants.phoneSvr_send_verified_code(ValveManager.instance.getBindPhoneUrl(), bindPhone.getPhone(), ui.getLoginChannel(), userId, bindPhone
                    .getVerificationCode());
            LoggerService.debug("BindUserPhoneEvent userId:{}, phone:{} ret:({}),params:({})", userId, bindPhone.getPhone(), ret, JsonUtils.toString(p));

            Map retMap = JsonUtils.fromStringToMap(ret);
            Assertion.isTrue((boolean) retMap.getOrDefault("succ", false), "");

            bindPhone.increaseSendCount();
            BindPhoneService.instance.update(bindPhone);

            BindPhoneService.instance.sendServerBindPhone(ui, phone);
        } else {
            // 抛出异常
            Assertion.isTrue(false, RPCErrorType.ErrorDataError, "userId:{},phone:{} vcode is null ", userId, bindPhone.getPhone());
        }
    }

    @Override
    public void onFailed(Throwable e) {
        // 告诉用户获取验证码失败
        WorldUser wUser = WorldUserManager.getInstance().getUserRead(userId);
        if (wUser != null) {
            RPCBindPhone.Response response = new RPCBindPhone.Response();
            response.resCode = 1;
            WorldMessageManager.instance.send(userId, response);
        }
    }

}
