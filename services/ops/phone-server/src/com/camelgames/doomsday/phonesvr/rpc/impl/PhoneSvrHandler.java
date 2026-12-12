package com.camelgames.doomsday.phonesvr.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.VerificationCodeConstants;
import com.camelgames.doomsday.phonesvr.bean.Phone;
import com.camelgames.doomsday.phonesvr.bean.DouyinUser;
import com.camelgames.doomsday.phonesvr.bean.Verified_code_log;
import com.camelgames.doomsday.phonesvr.rpc.RequestContext;
import com.camelgames.doomsday.phonesvr.service.LoggerService;
import com.camelgames.doomsday.phonesvr.service.PhoneSvrService;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.messages.internalrpc.RPCCheckStatus;
import com.camelgames.messages.internalrpc.RPCDouyinBindUser;
import com.camelgames.messages.internalrpc.RPCDouyinMobileToUser;
import com.camelgames.messages.internalrpc.RPCDouyinVerifyUser;
import com.camelgames.messages.internalrpc.RPCget_channel_user_id;
import com.camelgames.messages.internalrpc.RPCget_phone;
import com.camelgames.messages.internalrpc.RPCsend_verified_code;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.MathUtils;
import org.apache.commons.lang.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RPCAnnotation
public class PhoneSvrHandler {

    @RPCMethodAnnotation
    public RPCget_channel_user_id.Response get_channel_user_id(RequestContext context, RPCget_channel_user_id.Request request) throws Exception {
        Assertion.isTrue(StringUtils.isNotBlank(request.phone), RPCErrorType.ErrorChannelPhoneBindError, "phone is null");
        Assertion.isTrue(VerificationCodeConstants.isPhoneCN(request.phone), RPCErrorType.ErrorChannelPhoneBindError, "phone:%s", request.phone);

        Phone phone = PhoneSvrService.instance.findPhoneByPhoneNumber(request.phone);
        if (phone == null) {
            phone = new Phone();
            phone.setPhone(request.phone);
            phone.setChannel_user_id(UUID.randomUUID().toString());
            PhoneSvrService.instance.createPhone(phone);
        }

        RPCget_channel_user_id.Response resp = new RPCget_channel_user_id.Response();
        resp.channel_user_id = phone.getChannel_user_id();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCget_phone.Response get_phone(RequestContext context, RPCget_phone.Request request) throws Exception {
        Phone phone = PhoneSvrService.instance.findPhoneByChannelUserId(request.channel_user_id);
        Assertion.notNull(phone, RPCErrorType.ErrorDataError, "channel_user_id {} not have phone", request.channel_user_id);
        RPCget_phone.Response resp = new RPCget_phone.Response();
        resp.phone = phone.getPhone();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCsend_verified_code.Response send_verified_code(RequestContext context, RPCsend_verified_code.Request request) throws Exception {
        Phone phone = PhoneSvrService.instance.findPhoneByChannelUserId(request.channel_user_id);
        Assertion.notNull(phone, RPCErrorType.ErrorDataError, "channel_user_id {} not have phone", request.channel_user_id);

        Map<Object, Object> paramsMap = new HashMap<Object, Object>();
        String ret = VerificationCodeConstants.sendSMSCode(request.code, request.loginChannel, phone.getPhone(), paramsMap);

        Verified_code_log log = new Verified_code_log();
        log.setPhone(phone.getPhone());
        log.setChannel_user_id(phone.getChannel_user_id());
        log.setUser_id(request.userId);
        log.setVerification_code(request.code);
        log.setResponse(ret);
        PhoneSvrService.instance.createVerified_code_log(log);

        Assertion.isTrue(!StringUtils.isEmpty(ret), RPCErrorType.ErrorDataError, "");
        String[] arr = ret.split(",");
        for (String str : arr) {
            if (str.indexOf("State") >= 0 || str.indexOf("state") >= 0) {
                String[] stArr = str.split(":");
                int value = MathUtils.parseInt(stArr[1]);
                Assertion.isTrue(value == 1, RPCErrorType.ErrorDataError, "BindUserPhoneEvent-error userId:{},phone:{} chuid:{}", request.userId, phone.getPhone(), phone.getChannel_user_id());
                break;
            }
        }

        RPCsend_verified_code.Response resp = new RPCsend_verified_code.Response();
        resp.code = request.code;
        resp.channel_user_id = phone.getChannel_user_id();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCheckStatus.Response checkServerStatus(RequestContext content, RPCCheckStatus.Request request) {
        RPCCheckStatus.Response resp = new RPCCheckStatus.Response();
        resp.statusOK = true;
        return resp;
    }


    @RPCMethodAnnotation
    public RPCDouyinVerifyUser.Response douyinVerifyUser(RequestContext context, RPCDouyinVerifyUser.Request request) throws Exception {
        String mobile = PhoneSvrService.instance.getDouyinMobile(request.douyinToken);
        RPCDouyinVerifyUser.Response resp = new RPCDouyinVerifyUser.Response();
        resp.mobile = mobile;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDouyinMobileToUser.Response findDouyinUser(RequestContext context, RPCDouyinMobileToUser.Request request) throws Exception {
        DouyinUser user = PhoneSvrService.instance.findDouyinUserByMobile(request.mobile);
        LoggerService.debug("findDouyinUser by mobile {} user {}", request.mobile, user != null ? user.getUserId() : -1);
        RPCDouyinMobileToUser.Response resp = new RPCDouyinMobileToUser.Response();
        if (user != null) {
            resp.userId = String.valueOf(user.getUserId());
        }
        return resp;
    }


    @RPCMethodAnnotation
    public RPCDouyinBindUser.Response bindDouyinUser(RequestContext context, RPCDouyinBindUser.Request request) throws Exception {
        DouyinUser user = PhoneSvrService.instance.findDouyinUserById(request.userId);
        RPCDouyinBindUser.Response resp = new RPCDouyinBindUser.Response();
        if (user == null) {
            user = new DouyinUser();
            user.setUserId(request.userId);
            user.setMobile(request.mobile);
            PhoneSvrService.instance.create(user);
        }
        Phone phone = PhoneSvrService.instance.findPhoneByPhoneNumber(request.mobile);
        if (phone == null) {
            phone = new Phone();
            phone.setPhone(request.mobile);
            phone.setChannel_user_id(UUID.randomUUID().toString());
            PhoneSvrService.instance.createPhone(phone);
        }
        resp.channelUserId = phone.getChannel_user_id();
        return resp;
    }

}
