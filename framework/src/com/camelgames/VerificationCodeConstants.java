package com.camelgames;

import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VerificationCodeConstants {

    private static final String verification_code_url = "http://124.172.234.157:8180/service.asmx/SendMessageStr";
    private static final String verification_code_sig = "【旭日之城】您的验证码是：%s，请勿与他人分享";
    private static final String verification_code_sig1 = "【文明重启者】您的验证码是：%s，请勿与他人分享";
    private static final String verification_code_sig2 = "【守望新纪元】您的验证码是：%s，请勿与他人分享";
    private static final String verification_code_id = "300";
    private static final String verification_code_name = "XRZC";
    private static final String verification_code_pwd = "8888";

    public static void checkPhone(String phone) {
        Assertion.isTrue(StringUtils.isNotBlank(phone), RPCErrorType.ErrorChannelPhoneBindError, "phone is null");
        // Pattern p = Pattern.compile("^(\\+86|86){0,1}\\d{11}$");
        // Matcher m = p.matcher(phone);
        // Assertion.isTrue(m.matches(), RPCErrorType.ErrorChannelPhoneBindError,
        // "phone:%s", phone);
    }

    public static boolean isPhoneCN(String phone) {
        Pattern p = Pattern.compile("^(\\+86|86){0,1}\\d{11}$");
        Matcher m = p.matcher(phone);
        return m.matches();
    }

    public static boolean checkCodeValid(String code) {
        Pattern p = Pattern.compile("^\\d+$");
        Matcher m = p.matcher(code);
        return m.matches();
    }

    public static String getRandomCode() {
        StringBuilder sb = new StringBuilder();
        for (int index = 0; index < 6; index++) {
            sb.append(ServerUtility.randomInt(10));
        }
        return sb.toString();
    }

    public static String sendSMSCode(String verificationCode, String loginChannel, String phone, Map<Object, Object> paramsMap) {
        paramsMap.put("Id", verification_code_id);
        paramsMap.put("Name", verification_code_name);
        paramsMap.put("Psw", verification_code_pwd);
        if (ChannelUtil.camel_google_zhaoz.equals(loginChannel)) {
            paramsMap.put("Message", String.format(verification_code_sig2, verificationCode));
        } else if (ChannelUtil.camel_google_cn_wenming.equals(loginChannel)) {
            paramsMap.put("Message", String.format(verification_code_sig1, verificationCode));
        } else {
            paramsMap.put("Message", String.format(verification_code_sig, verificationCode));
        }

        paramsMap.put("Phone", phone);
        paramsMap.put("Timestamp", Time.nowInt() + "");
        String ret = ServerUtility.sendGet(verification_code_url, paramsMap);
        return ret;
    }

    /**
     * 手机号不走境外的域名地址,不能以/结尾,
     *
     * 游戏服配置在activity.server_valve表的bind_phone_url字段
     *
     * 单点配置在sso.system_config表, name=bind_phone_url 的value字段中
     */
    public static String phoneSvr_send_verified_code(String phoneSvrUrl, String channelUserId, String loginChannel, Long userId, String code) {
        String host = phoneSvrUrl + "/api_test/send_verified_code";
        Map<Object, Object> param = Maps.newHashMap();
        param.put("channel_user_id", channelUserId);
        param.put("login_channel", loginChannel);
        param.put("user_id", userId);
        param.put("code", code);
        return ServerUtility.sendGet(host, param);
    }

    /**
     * 手机号不走境外的域名地址,不能以/结尾,
     *
     * 游戏服配置在activity.server_valve表的bind_phone_url字段
     *
     * 单点配置在sso.system_config表, name=bind_phone_url 的value字段中
     */
    public static String phoneSvr_get_channel_user_id(String phoneSvrUrl, String cell) {
        String uuid = null;
        try {
            String host = phoneSvrUrl + "/api_test/get_channel_user_id";
            Map<Object, Object> param = Maps.newHashMap();
            param.put("phone", cell);
            String ret = ServerUtility.sendGet(host, param);
            uuid = (String) JsonUtils.fromStringToMap(ret).get("channel_user_id");
        } catch (Exception exp) {

        }
        return uuid;
    }

    /**
     * 抖音云包token验证用户登录
     * @param phoneSvrUrl
     * @param douyinToken
     * @return mobile
     */
    public static String phoneSvr_douyin_verify_user(String phoneSvrUrl, String douyinToken) {
        String mobile = null;
        try {
            String host = phoneSvrUrl + "/api_test/douyin_verify_user";
            Map<Object, Object> param = Maps.newHashMap();
            param.put("dy_t", douyinToken);
            String ret = ServerUtility.sendGet(host, param);
            mobile = (String) JsonUtils.fromStringToMap(ret).get("m");
        } catch (Exception exp) {

        }
        return mobile;
    }

    /**
     * 抖音云包用户登录账号查找已创建的游戏id
     * @param phoneSvrUrl
     * @param mobile
     * @return
     */
    public static String phoneSvr_douyin_mobile_to_user(String phoneSvrUrl, String mobile) {
        String userId = null;
        try {
            String host = phoneSvrUrl + "/api_test/douyin_mobile_to_user";
            Map<Object, Object> param = Maps.newHashMap();
            param.put("m", mobile);
            String ret = ServerUtility.sendGet(host, param);
            userId = (String) JsonUtils.fromStringToMap(ret).get("uid");
        } catch (Exception exp) {
        }
        return userId;
    }

    /**
     * 抖音云包用户账户绑定
     * @param phoneSvrUrl
     * @param userId
     * @param mobile
     */
    public static String phoneSvr_douyin_bind_user(String phoneSvrUrl, long userId, String mobile) {
        String channelUserId = "";
        try {
            String host = phoneSvrUrl + "/api_test/douyin_bind_user";
            Map<Object, Object> param = Maps.newHashMap();
            param.put("m", mobile);
            param.put("user_id", userId);
            String ret = ServerUtility.sendGet(host, param);
            channelUserId = (String) JsonUtils.fromStringToMap(ret).get("channel_user_id");
        } catch (Exception exp) {

        }
        return channelUserId;
    }
}
