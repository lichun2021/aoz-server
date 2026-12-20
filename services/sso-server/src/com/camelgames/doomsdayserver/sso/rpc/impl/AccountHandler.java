package com.camelgames.doomsdayserver.sso.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.ChannelUtil;
import com.camelgames.Constants;
import com.camelgames.VerificationCodeConstants;
import com.camelgames.doomsdayserver.sso.ConstantConfig;
import com.camelgames.doomsdayserver.sso.bean.AllianceInfo;
import com.camelgames.doomsdayserver.sso.bean.DouyinUserSms;
import com.camelgames.doomsdayserver.sso.bean.FbBindChannel;
import com.camelgames.doomsdayserver.sso.bean.MergeRealmSms;
import com.camelgames.doomsdayserver.sso.bean.PCBundleUrl;
import com.camelgames.doomsdayserver.sso.bean.PushToken;
import com.camelgames.doomsdayserver.sso.bean.SSOCreateUser;
import com.camelgames.doomsdayserver.sso.bean.ServerInfo;
import com.camelgames.doomsdayserver.sso.bean.UpgradeConfig;
import com.camelgames.doomsdayserver.sso.bean.UserAccount;
import com.camelgames.doomsdayserver.sso.bean.UserAccountSms;
import com.camelgames.doomsdayserver.sso.bean.UserBindChannel;
import com.camelgames.doomsdayserver.sso.bean.UserBindVNIdCard;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCGetCBundleUrl;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCGetPCBundlerUrl;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCGetServerList;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCSSOCBundleError;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCSSOConfirmDMA;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCSsoGetChAuthKeyFromServerMerge;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCSsoSendVertifyCodeFromServerMerge;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCTaiqiListServers;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCTaiqiSelectServer;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCVNBanshuAuth;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCVNBanshuBind;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCVNBanshuCreate;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCVNBanshuLogin;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCVNBanshuVerify;
import com.camelgames.doomsdayserver.sso.messagepack.view.ViewTaiqiServerInfo;
import com.camelgames.doomsdayserver.sso.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.sso.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.sso.rpc.RequestContext;
import com.camelgames.doomsdayserver.sso.service.AccountService;
import com.camelgames.doomsdayserver.sso.service.BundleService;
import com.camelgames.doomsdayserver.sso.service.DestroyIosService;
import com.camelgames.doomsdayserver.sso.service.FBChannelUidService;
import com.camelgames.doomsdayserver.sso.service.GeoIp;
import com.camelgames.doomsdayserver.sso.service.IpManager;
import com.camelgames.doomsdayserver.sso.service.LoggerService;
import com.camelgames.doomsdayserver.sso.service.ServerManager;
import com.camelgames.doomsdayserver.sso.service.SystemConfigService;
import com.camelgames.doomsdayserver.sso.service.WhitelistService;
import com.camelgames.doomsdayserver.sso.service.crypto.CryptoService;
import com.camelgames.doomsdayserver.sso.service.proxy.ProxyManager;
import com.camelgames.messages.internalrpc.RPCDouyinQuerySMS;
import com.camelgames.messages.internalrpc.RPCDouyinQueryUser;
import com.camelgames.messages.internalrpc.RPCSSOAuthenticate;
import com.camelgames.messages.internalrpc.RPCSSOBindChannel;
import com.camelgames.messages.internalrpc.RPCSSOCheckUserBindIDCard;
import com.camelgames.messages.internalrpc.RPCSSOCreateAlliance;
import com.camelgames.messages.internalrpc.RPCSSOCreateNewMonitorUser;
import com.camelgames.messages.internalrpc.RPCSSOCreateNewUser;
import com.camelgames.messages.internalrpc.RPCSSODestroyIos;
import com.camelgames.messages.internalrpc.RPCSSOFindAllianceServerInfo;
import com.camelgames.messages.internalrpc.RPCSSOFindUserServerInfo;
import com.camelgames.messages.internalrpc.RPCSSOGetAdjacentServerIds;
import com.camelgames.messages.internalrpc.RPCSSOGetAppsiToken;
import com.camelgames.messages.internalrpc.RPCSSOGetAuthKey;
import com.camelgames.messages.internalrpc.RPCSSOGetRecommendServer;
import com.camelgames.messages.internalrpc.RPCSSOGetServerInfo;
import com.camelgames.messages.internalrpc.RPCSSOGetUserCountByDevice;
import com.camelgames.messages.internalrpc.RPCSSOGetUserInfo;
import com.camelgames.messages.internalrpc.RPCSSOGetUserInfoFromIconServer;
import com.camelgames.messages.internalrpc.RPCSSOInviteByUser;
import com.camelgames.messages.internalrpc.RPCSSOMergeQuerySMS;
import com.camelgames.messages.internalrpc.RPCSSOMergeQueryUser;
import com.camelgames.messages.internalrpc.RPCSSOReviewPop;
import com.camelgames.messages.internalrpc.RPCSSOSearchUser;
import com.camelgames.messages.internalrpc.RPCSSOSetUserName;
import com.camelgames.messages.internalrpc.RPCSSOUnBindChannel;
import com.camelgames.messages.internalrpc.RPCSSOUpdateAccount;
import com.camelgames.messages.internalrpc.RPCSSOUpdateReviewPop;
import com.camelgames.messages.internalrpc.RPCSSOVNAuth;
import com.camelgames.messages.internalrpc.RPCSSOVNAuthCreate;
import com.camelgames.messages.internalrpc.RPCSSOVNVerify;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.messages.view.ViewWhiteList;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.camelgames.tools.checkout.Base64;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RPCAnnotation
public class AccountHandler {
    @RPCMethodAnnotation
    public RPCSSOVNAuth.Response getVNAuth(RequestContext context, RPCSSOVNAuth.Request request) {
        UserBindVNIdCard info = AccountService.instance.findByAuthKey(request.authKey);
        RPCSSOVNAuth.Response resp = new RPCSSOVNAuth.Response();
        if (info != null) {
            resp.authName = info.getName();
            resp.verify = info.isVerify();
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSSOAuthenticate.Response authenticate(RequestContext context, RPCSSOAuthenticate.Request request) throws Exception {
        UserAccount account = AccountService.instance.getUserAccountByAuthKey(request.authKey);
        if (account == null && ConstantConfig.is_allow_test_api) {
            account = AccountService.instance.getUserAccountByUserName(request.authKey);
        }
        if (account == null || account.getServerId() != request.serverId) {
            throw RPCExceptions.error(RPCErrorType.ErrorUserNotExist);
        }
        if (request.language > 0 && request.language != account.getLanguage()) {
            account.setLanguage(request.language);
        }
        long timeNow = Time.nowLong();
        if (account.getLastLoginTime() == 0) {
            AccountService.instance.updateNewlyIncreasedUser(account.getId(), timeNow);
        }
        account.setLastLoginTime(timeNow);
        AccountService.instance.updateAccount(account);

        AccountService.instance.updateUserIncreaseChannel(account.getId(), request.loginChannel);
        RPCSSOAuthenticate.Response response = new RPCSSOAuthenticate.Response();
        response.user = AccountService.instance.createUserView(account);
        String[] ipAndCountryCode = IpManager.instance.getUserIpAndCountryCode(account.getId());
        response.user.ip = ipAndCountryCode[0];
        response.user.countryCode = ipAndCountryCode[1];
        if (StringUtils.contains(account.getChannel(), "taiqi")) {
            response.user.subChannel = account.getBindChannel();
        }
        response.user.idCardCheckStatus = AccountService.instance.getIdCardCheckPass(account);
        response.registerDeviceId = account.getRegisterDeviceId();
        SSOCreateUser ssoCreateUser = AccountService.instance.findSSOCreateUser(account.getId());
        if (ssoCreateUser != null) {
            response.ssoServerId = ssoCreateUser.getSsoServerId();
            response.ssoUserId = ssoCreateUser.getSsoUserId();
        }
        response.channelTaiqi = account.getChannelTaiqi();
//      { // 老账号创建新号,继承实名认证状态逻辑
//          InheritBindIdCard inherit = AccountService.instance.getInheritBindIdCard(account.getId());
//          if (inherit != null) {
//              response.inheritStatus = inherit.getInheritStatus();
//              response.inheritPi = inherit.getInheritPi();
//          } else {
//              response.inheritStatus = 0;
//              response.inheritPi = "";
//          }
//      }
        { // 老账号创建新号,不继承实名认证状态逻辑
            response.inheritStatus = 0;
            response.inheritPi = "";
        }
        response.isDMAAgree = AccountService.instance.findDeviceDma(account.getRegisterDeviceId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOGetUserInfo.Response getUserInfo(RequestContext context, RPCSSOGetUserInfo.Request request) throws Exception {
        RPCSSOGetUserInfo.Response response = new RPCSSOGetUserInfo.Response();
        response.users = new ArrayList<ViewUserSimple>();
        for (long userId : request.ids) {
            UserAccount account = AccountService.instance.getUserAccount(userId);
            ViewUserSimple view = AccountService.instance.createUserView(account);
            response.users.add(view);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOGetUserInfoFromIconServer.Response getUserInfoFromIconServer(RequestContext context, RPCSSOGetUserInfoFromIconServer.Request request) throws Exception {
        UserAccount account = AccountService.instance.getUserAccount(request.id);
        RPCSSOGetUserInfoFromIconServer.Response response = new RPCSSOGetUserInfoFromIconServer.Response();
        response.user = AccountService.instance.createUserView(account);
        response.server = ServerManager.instance.getServerInfo(account.getServerId()).getView();
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOGetUserCountByDevice.Response getUserCountByDevice(RequestContext context, RPCSSOGetUserCountByDevice.Request request) throws Exception {
        RPCSSOGetUserCountByDevice.Response response = new RPCSSOGetUserCountByDevice.Response();
        response.count = AccountService.instance.getUserAccountCountByDeviceId(request.deviceId);
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetPCBundlerUrl.Response getPCBundleUrl(RequestContext context, RPCGetPCBundlerUrl.Request request) {
        RPCGetPCBundlerUrl.Response resp = new RPCGetPCBundlerUrl.Response();
        PCBundleUrl pbu = BundleService.instance.getPCBundleUrl(request.region);
        Assertion.notNull(pbu, RPCErrorType.ErrorDataError, "pc bundle url init error");
        resp.url = pbu.getUrl();
        resp.size = pbu.getSize();
        return resp;
    }

    private Object[] findAccount(String taiqiToken, String channel, String authKey, String idfa, String deviceId, String douyinToken, String oaid) {
        Object[] result = new Object[4];
        String taiqiUserId = null;
        UserAccount account = null;
        int banshuServerId= 9999;
        int banshuVNServerId = 9998;
        String subChannel = null;
        String douyinMobile = null;
        if (StringUtils.isNotEmpty(taiqiToken)) {
            taiqiToken = taiqiToken.replace(" ", "+");
            taiqiUserId = AccountService.instance.getTaiqiUserId(taiqiToken);
            if (taiqiUserId != null) {
                account = AccountService.instance.getUserAccountByTaiqiUserId(taiqiUserId);
            }
            try {
                Map data = JsonUtils.fromStringToMap(new String(Base64.decode(taiqiToken), StandardCharsets.UTF_8));
                String channelId = data.get("cid").toString();
                subChannel = "taiqi-" + channelId;
            } catch (Exception e) {
                LoggerService.error("update taiqi bindchannel error. taqiuser=" + taiqiUserId + " taiqiToken=" + taiqiToken, e);
                throw new RuntimeException(e);
            }
            if (AccountService.instance.isBlockTaiqiSubChannelLogin(channel, subChannel)) {
                throw RPCExceptions.error(RPCErrorType.ErrorLoginFailed);
            }
        }
        if (taiqiUserId == null) {
            if (StringUtils.isNotEmpty(authKey)) {
                account = AccountService.instance.getUserAccountByAuthKey(authKey);
                if (account == null && ConstantConfig.is_allow_test_api) {
                    account = AccountService.instance.getUserAccountByUserName(authKey);
                }
            }
            if (account == null) {
                if (StringUtils.isNotEmpty(idfa)) {
                    account = AccountService.instance.getUserAccountByIdfa(idfa, channel);
                }
            }
            if (account == null) {
                if (StringUtils.isNotEmpty(oaid)) {
                    account = AccountService.instance.getUserAccountByOaid(oaid, channel);
                }
            }
            if (account == null) {
                if (StringUtils.isNotEmpty(douyinToken)) {
                    douyinToken = douyinToken.replace(" ", "+");
                    douyinMobile = VerificationCodeConstants.phoneSvr_douyin_verify_user(SystemConfigService.instance.getBindPhoneUrl(), douyinToken);
                    if (douyinMobile == null) {
                        LoggerService.error("phoneSvr_douyin_verify_user error {}", douyinToken);
                        throw RPCExceptions.error(RPCErrorType.ErrorInvokeError);
                    }
                    String userId = VerificationCodeConstants.phoneSvr_douyin_mobile_to_user(SystemConfigService.instance.getBindPhoneUrl(), douyinMobile);
                    LoggerService.debug("phoneSvr_douyin_mobile_to_user mobile {} userId {}", douyinMobile, userId != null ? userId : -1);
                    if (userId != null) {
                        account = AccountService.instance.getUserAccount(Long.valueOf(userId));
                    }
                }
            }

            if (account == null) {
                if (StringUtils.isNotEmpty(deviceId)) {
                    account = AccountService.instance.getUserAccountByDeviceId(deviceId, channel);
                }
            }
            /*
             * taiqi的包和我们的官方包同时装时，deviceId是一样的，官方包会把taiqi的用户，直接洗过来，所以现有的用户不处理，
             * 如果是用非taiqi包登陆taiqi的用户，就建一个新号
             */

            if (!StringUtils.equals(channel, "camel_taiqi") && account != null && StringUtils.equals(account.getChannel(), "camel_taiqi") && !StringUtils.contains(
                    ConstantConfig.taiqi_sb_whitelist, String.valueOf(account.getId()))) {
                account = null;
            }
            /*
             * 非版署服的账号，不可以登录版署服，直接在版署服创建新号*/
            if (ConstantConfig.is_allow_test_api && StringUtils.equals(channel, "camel_banshu") && account != null && account.getServerId() != banshuServerId) {
                account = null;
            }
            if (ConstantConfig.is_allow_test_api && StringUtils.equals(channel, "camel_banshu_vn") && account != null && account.getServerId() != banshuVNServerId) {
                account = null;
            }
        }
        return new Object[] { account, taiqiUserId, subChannel, douyinMobile };
    }

    private String parseString(String str) {
        return str != null ? str : "null";
    }

    @RPCMethodAnnotation
    public RPCGetCBundleUrl.Response getCBundleUrl(RequestContext context, RPCGetCBundleUrl.Request request) {
        RPCGetCBundleUrl.Response resp = new RPCGetCBundleUrl.Response();
        String ip = context.getIp();
        if (request.douyinExtInfo != null) {
            Map<String, Object> map = JsonUtils.fromStringToMap(request.douyinExtInfo);
            if (map.containsKey("ip") && StringUtils.isNotEmpty((String) map.get("ip"))) {
                ip = (String) map.get("ip");
            }
        }
        String ipCountryCode = GeoIp.instance.getCountryCode(ip);
        LoggerService.debug("GetCBundleUrl channel=" + parseString(request.channel) + ", version=" + parseString(request.version) + ", authKey=" + parseString(request.authKey)
                + ", idfa=" + parseString(request.idfa) + ", deviceId=" + parseString(request.deviceId) + ", userId=" + parseString(request.userId) + ", ip=" + parseString(ip) +
                ", countryCode=" + parseString(ipCountryCode));
        resp.countryCode = ipCountryCode;
        resp.isDMA = Constants.isDMAForGoogle(ipCountryCode);
        Object[] result = findAccount(request.taiqiToken, request.channel, request.authKey, request.idfa, request.deviceId, request.douyinToken, request.oaid);
        UserAccount account = result[0] != null ? (UserAccount) result[0] : null;
        String taiqiUserId = result[1] != null ? (String) result[1] : null;
        String subChannel = result[2] != null ? (String) result[2] : null;
        String version = request.version != null ? request.version : "1.3.73";

        int serverId = -1;
        Long accountId = null;
        if (account == null) {
            ViewWhiteList white = WhitelistService.instance.getWhitList(request.deviceId, ip);
            int status = white != null ? white.status : ServerInfo.STATUS_OK;
            ServerInfo serverInfo = ServerManager.instance.getSuggestServer(request.channel, subChannel, version, ipCountryCode, status);
            if (serverInfo == null) {
                if (taiqiUserId != null) {
                    LoggerService.debug("taiqi whitelist error. taqiuser=" + taiqiUserId + " channelId=" + subChannel + " ip=" + ip + " taiqiToken=" + request.taiqiToken);
                    throw RPCExceptions.error(RPCErrorType.ErrorInvalidServer);
                } else {
//                    resp.bundleUrlList = new ArrayList<>();
//                    resp.bundleUrlList.add("http://d1ta2hbjaun00f.cloudfront.net/hybrid/24/");
//                    resp.bundleUrlList.add("http://aozbundle.alioss.ageofzorigins.cn/aoz_res/hybrid/24/");
//                    resp.bundleUrlList.add("http://bundle.tw.aliyunhncdn.camelgames-aoz.com/hybrid/24/");
//                    return resp;
                    throw RPCExceptions.error(RPCErrorType.ErrorCloseServer);
                }
            }
            if (StringUtils.equals(request.channel, "camel_taiqi") && StringUtils.isNotEmpty(request.taiqiToken) && AccountService.instance.isBlockTaiqiSubChannelRegister(request.channel,
                    subChannel)) {
                throw RPCExceptions.error(RPCErrorType.ErrorCloseServer);
            }
            serverId = serverInfo.getId();
        } else {
            serverId = account.getServerId();
            accountId = account.getId();
        }
        resp.isDMAAgree = AccountService.instance.findDeviceDma(request.deviceId);
        resp.advanceDMA = SystemConfigService.instance.isAdvanceDMA();
        if (request.userId != null) {
            UserAccount inputAccount = null;
            try {
                accountId = Long.valueOf(request.userId);
                inputAccount = AccountService.instance.getUserAccount(accountId);
            } catch (Exception e) {
                accountId = null;
                inputAccount = null;
            }

            if (inputAccount != null) {
                serverId = inputAccount.getServerId();
            }
        }
        resp.openLog = SystemConfigService.instance.getUserOpenLog(serverId, accountId != null ? accountId : -1);
        BundleService.instance.addCBundleConfig(resp, accountId, serverId, request.channel, ipCountryCode, version);
        resp.isEnc = SystemConfigService.instance.isEncGetServerList(accountId, serverId);
        return resp;
    }

    @RPCMethodAnnotation
    public void logCBundleError(RequestContext context, RPCSSOCBundleError.Request request) {
        AccountService.instance.createCBundleError(context.getIp(), request.channel, request.deviceId, request.deviceModel, request.clientVersion, request.errorText,
                request.type, request.logUserId);
    }

    @RPCMethodAnnotation
    public RPCGetServerList.Response getServerList(RequestContext context, RPCGetServerList.Request request) throws Exception {
        boolean isEnc = request.isEnc;
        if (isEnc) {
            request = CryptoService.instance.toRequest(request.enc);
            LoggerService.debug("enc-log req-enc {} decrypted request: {}", isEnc, request.toString());
        }
        String ip = context.getIp();
        if (request.douyinExtInfo != null) {
            Map<String, Object> map = JsonUtils.fromStringToMap(URLDecoder.decode(request.douyinExtInfo, "UTF-8"));
            if (map.containsKey("ip") && StringUtils.isNotEmpty((String) map.get("ip"))) {
                ip = (String) map.get("ip");
            }
        }
        String countryCode = GeoIp.instance.getCountryCode(ip);
        boolean isCreate = false;
        Object[] result = findAccount(request.taiqiToken, request.channel, request.authKey, request.idfa, request.deviceId, request.douyinToken, request.oaid);
        UserAccount account = result[0] != null ? (UserAccount) result[0] : null;
        String taiqiUserId = result[1] != null ? (String) result[1] : null;
        String subChannel = result[2] != null ? (String) result[2] : null;
        String douyinMobile = result[3] != null ? (String) result[3] :null;

        if (account == null) {
            ViewWhiteList white = WhitelistService.instance.getWhitList(request.deviceId, ip);
            int status = white != null ? white.status : ServerInfo.STATUS_OK;
            ServerInfo serverInfo = ServerManager.instance.getSuggestServer(request.channel, subChannel, request.clientVersion, countryCode, status);
            if (serverInfo == null) {
                if (taiqiUserId != null) {
                    LoggerService.debug("taiqi whitelist error. taqiuser=" + taiqiUserId + " channelId=" + subChannel + " ip=" + ip + " taiqiToken=" + request.taiqiToken);
                    throw RPCExceptions.error(RPCErrorType.ErrorInvalidServer);
                } else {
                    throw RPCExceptions.error(RPCErrorType.ErrorCloseServer);
                }

            }
            if (!IpManager.instance.checkCreateIp(ip)) {
                LoggerService.ipError(ip);
                LoggerService.debug("getServerList checkCreateIp code (17) ip=" + ip);
                //  throw RPCExceptions.error(RPCErrorType.ErrorCreateUserTimeLimit);
            }
            if (StringUtils.equals(request.channel, "camel_google_taiqi") && StringUtils.isNotEmpty(request.taiqiToken) && AccountService.instance.isBlockTaiqiSubChannelRegister(request.channel,
                    subChannel)) {
                throw RPCExceptions.error(RPCErrorType.ErrorCloseServer);
            }
            account = AccountService.instance.createAccount(serverInfo.getId(), request.deviceId, request.channel, ip);
            isCreate = true;
            if (taiqiUserId != null && account != null) {
                AccountService.instance.createTaiqiUser(account.getId(), taiqiUserId);
                if (StringUtils.isNotEmpty(request.taiqiToken) && subChannel != null) {
                    account.setBindChannel(subChannel);
                    AccountService.instance.updateAccount(account);
                }
            }
            if (StringUtils.isNotEmpty(request.douyinToken) && account != null) {
                String channelUserId = VerificationCodeConstants.phoneSvr_douyin_bind_user(SystemConfigService.instance.getBindPhoneUrl(), account.getId(), douyinMobile);
                if (StringUtils.isEmpty(channelUserId)) {
                    LoggerService.error("phoneSvr_douyin_bind_user error token {} userId {} mobile {}", request.douyinToken, account.getId(), douyinMobile);
                    throw RPCExceptions.error(RPCErrorType.ErrorInvokeError);
                }
                AccountService.instance.bindChannel(account, "cell", channelUserId);
            }
        }
        if (account == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorLoginFailed);
        }

        UpgradeConfig upgradeConfig = BundleService.instance.getUpgradeConfig(request.channel, account.getLanguage(), request.clientVersion, countryCode);
        int status = upgradeConfig != null ? upgradeConfig.getStatus(request.clientVersion) : UpgradeConfig.NORMAL;
        RPCGetServerList.Response response = new RPCGetServerList.Response();
        response.createNew = isCreate;
        if (status != UpgradeConfig.NORMAL) {
            LoggerService.debug("GetServiceList has UpgradeConfig, account {} channel {} language {} clientVersion {} countryCode {}",
                    account.getId(), request.channel, account.getLanguage(), request.clientVersion, countryCode);
            LoggerService.debug("GetServiceList has UpgradeConfig = {}", upgradeConfig.toString());
        }
        if (status == UpgradeConfig.MUST_UPGRADE) {
            response.clientDownloadUrl = upgradeConfig.getUrl();
            RPCError error = RPCExceptions.error(RPCErrorType.ErrorMustUpgrade);
            error.setResponseMessage(response);
            throw error;
        } else if (status == UpgradeConfig.NEED_UPGRADE) {
            response.clientDownloadUrl = upgradeConfig.getUrl();
        }
        account.setLoginDeviceId(request.deviceId);
        if (!StringUtils.isEmpty(request.idfa)) {
            AccountService.instance.updateIdfa(account.getId(), request.idfa);
        }
        if (!StringUtils.isEmpty(request.oaid)) {
            AccountService.instance.updateOaid(account.getId(), request.oaid);
        }
        account.setChannel(request.channel);
        AccountService.instance.updateAccount(account);
        if (isCreate) {
            AccountService.instance.saveNewlyIncreasedUser(account.getId(), account.getRegisterChannel());
        }

        boolean serverMerge = false;
        if (request.clientVersion != null && !request.clientVersion.isEmpty() && ServerUtility.compare(request.clientVersion, "1.2.115") >= 0) {
            serverMerge = AccountService.instance.getMergeServerStatus().contains(account.getServerId());
        }
        
        ServerInfo serverInfo = ServerManager.instance.getServerInfo(account.getServerId());
        if (serverMerge) {
            LoggerService.debug("ssoGetServerList user {} server {} in merge", account.getId(), account.getServerId());
        } else {
            LoggerService.debug("ssoGetServerList user {} server {} hostValid {} ok {}", account.getId(), account.getServerId(), serverInfo.isHostValid(), serverInfo.isOK());
            if (!serverInfo.isHostValid()) {
                throw RPCExceptions.error(RPCErrorType.ErrorCloseServer);
            }
            if (!serverInfo.isOK()) {
                ViewWhiteList white = WhitelistService.instance.getWhitList(account, ip);
                if (white == null) {
                    white = WhitelistService.instance.getWhitList(request.deviceId, ip);
                }
                if (white == null || white.status != serverInfo.getStatus()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorCloseServer);
                }
                LoggerService.debug("pass by white list: id={} name={} deviceId={} ip={}", account.getId(), account.getName(), account.getLoginDeviceId(), ip);
            }
        }
        
        response.id = account.getId();

        if (countryCode == null) {
            countryCode = account.getCountryCode();
        }

        boolean ipv6 = !Strings.isNullOrEmpty(request.ipv6) && Integer.parseInt(request.ipv6) == 1 && !Strings.isNullOrEmpty(request.channel)
                && request.channel.contains("ios");
        AccountService.instance.updateIPV6User(account.getId(), ipv6);
        response.serverUrl = ProxyManager.instance.getServerUrl(account, countryCode, ip, serverInfo, ipv6);

        if (ProxyManager.ipv6Compatible(response.serverUrl)) {
            response.serverUrlIPV6 = null;
        } else {
            response.serverUrlIPV6 = ProxyManager.instance.getUSBackupUrl(serverInfo);
        }

        response.serverUrlList = ProxyManager.instance.getServerUrlList(account, countryCode, serverInfo, ipv6);

        LoggerService.debug("user {} ip {} countryCode {} ipv6 {} serverList {} server {} server_ipv6 {} ", account.getId(), ip, countryCode, ipv6, response.serverUrlList, response.serverUrl,
                response.serverUrlIPV6);

        AccountService.instance.setUserLastServerUrl(account.getId(), response.serverUrl);
        AccountService.instance.setLastGetServerListTime(account.getId());
        AccountService.instance.updateUserAccessSSO(account.getId());
        response.serverHttpUrl = serverInfo.getHostInfo().getServerHttpUrl();
        response.uploadIconHttpUrl = ConstantConfig.uploadIconHttpUrl;
        response.downloadIconHttpUrl = ConstantConfig.downloadIconHttpUrl;
        if (StringUtils.equals(countryCode, "CN")) {
            String cnDownloadIconUrl = SystemConfigService.instance.getString("cn_download_icon_http_url");
            if (!StringUtils.isEmpty(cnDownloadIconUrl)) {
                response.downloadIconHttpUrl = cnDownloadIconUrl;
            }
        }
        response.taiqiUserId = taiqiUserId;
        response.paymentUrl = serverInfo.getHostInfo().getTaiqiPaymentUrl();
        boolean lz4 = request.lz4 != null && request.lz4.intValue() == 1;
        boolean nomfd = request.nomfd != null && request.nomfd.intValue() == 1;
        BundleService.instance.addBundleConfig(response, account.getId(), account.getServerId(), request.channel, request.clientVersion, request.manifestMD5,
                request.bundleType, countryCode, lz4, nomfd);

        boolean checkBundleDownload = SystemConfigService.instance.isCheckBundleDownload(request.bundleType);
        if (checkBundleDownload) {
            checkBundleDownload = serverInfo.isCheckBundleDownload();
        }
        response.checkBundleDownload = checkBundleDownload;

        LoggerService.debug(
                "user {} server {} bundleType {} channel {} countryCode {} bundleUrl {} soundUrl {} checkBundleDownload {} lz4 {} bundleManifestDataMd5 {}",
                account.getId(), account.getServerId(), request.bundleType, request.channel, countryCode, response.bundleUrlList,
                response.downloadSoundHttpUrlList,
                checkBundleDownload, lz4, response.bundleManifestDataMd5);
        response.authKey = account.getAuthKey();
        if (StringUtils.contains(subChannel, "taiqi-")) {
            response.extra0 = subChannel.replace("taiqi-", "");
        }
        IpManager.instance.recordIp(ip, countryCode, account.getId(), account.getServerId());
        if (isCreate && !StringUtils.isEmpty(request.gamePoint)) {
            AccountService.instance.checkAndSetUserPoint(account.getId(), request.gamePoint);
        }
        response.gc = true;
        response.bundleSize = SystemConfigService.instance.getBundleSize(account.getServerId());
        response.userNewVerRes = SystemConfigService.instance.getUserNewVerRes(account.getServerId());
        response.openLog = SystemConfigService.instance.getUserOpenLog(account.getServerId(), account.getId());
        response.att = SystemConfigService.instance.isAtt();
        response.skad = SystemConfigService.instance.isSkad();
        response.isServerMerge = serverMerge;
        if (ChannelUtil.isVNChannel(request.channel) || ChannelUtil.isDevChannle(request.channel)) {
            response.VNIdcardSvrUrl = ConstantConfig.vnIdcardSvrUrl;
        }
        response.nosmobe = SystemConfigService.instance.isOpenNosmobe();
        response.cleanLuaTable = AccountService.instance.isUserCleanLuaTable(account.getId(), account.getServerId());
        if (isEnc) {
            response.success = true;
            String enc = CryptoService.instance.encrypt(isEnc, "AES_DYN", response);
            response = new RPCGetServerList.Response();
            // response.enc = URLEncoder.encode(enc, "UTF-8");
            response.enc = enc;
        }
        return response;
    }

    @RPCMethodAnnotation
    public void updateAccount(RequestContext context, RPCSSOUpdateAccount.Request request) {
        ViewUserSimple userView = request.user;
        UserAccount userAccount = AccountService.instance.getUserAccount(userView.id);
        if (!StringUtils.isEmpty(userView.name)) {
            userAccount.setName(userView.name);
        }
        if (userView.allianceId != null && userView.allianceId > 0) {
            userAccount.setAllianceId(userView.allianceId);
            AllianceInfo allianceInfo = AccountService.instance.getAlliance(userView.allianceId);
            if (allianceInfo != null && !StringUtils.equals(allianceInfo.getShortName(), userView.allianceShortName)) {
                AccountService.instance.updateAlliance(userView.allianceId, userView.allianceShortName);
            }
        } else {
            userAccount.setAllianceId(AllianceInfo.NO_ALLIANCE);
        }
        if (!StringUtils.isEmpty(userView.name)) {
            userAccount.setName(userView.name);
        }
        if (!StringUtils.isEmpty(userView.countryCode)) {
            userAccount.setCountryCode(userView.countryCode);
        }
        if (userView.icon != null) {
            userAccount.setSystemIcon(userView.icon);
        }
        if (userView.customIcon != null) {
            userAccount.setCustomIcon(userView.customIcon);
        }
        if (userView.cityLevel != null) {
            userAccount.setCityLevel(userView.cityLevel);
            /**if (userView.cityLevel == 4) {
                AccountService.instance.updateAccountLevel5Time(userAccount.getId(), userAccount.getRegisterTime(), Time.nowLong());
            }*/
            AccountService.instance.updateAccountLevelAndTime(userAccount.getId(), userView.cityLevel, userAccount.getRegisterTime(), Time.nowLong());
        }
        AccountService.instance.updateAccount(userAccount);
        
        PushToken pushToken = AccountService.instance.getPushToken(userAccount.getId());
        if(pushToken == null){
            pushToken = new PushToken();
            pushToken.setUserId(userAccount.getId());
            pushToken.setApnToken(request.apnToken);
            pushToken.setGcmToken(request.gcmToken);
            AccountService.instance.createPushToken(pushToken);
        }else{
            if(!StringUtils.equals(pushToken.getApnToken(),request.apnToken)|| !StringUtils.equals(pushToken.getGcmToken(), request.gcmToken)){
                pushToken.setApnToken(request.apnToken);
                pushToken.setGcmToken(request.gcmToken);
                AccountService.instance.updatePushToken(pushToken);
            }
        }
    }

    private static final String EMOJI_RANGE_REGEX = "[\uD83C\uDF00-\uD83D\uDDFF]|[\uD83D\uDE00-\uD83D\uDE4F]|[\uD83D\uDE80-\uD83D\uDEFF]|[\u2600-\u26FF]|[\u2700-\u27BF]";
    private static final Pattern PATTERN = Pattern.compile(EMOJI_RANGE_REGEX);

    /**
     * Finds and removes emojies from @param input
     * 
     * @param input
     *            the input string potentially containing emojis (comes as
     *            unicode stringfied)
     * @return input string with emojis replaced
     */
    public static String eraseEmojis(String input) {
        if (Strings.isNullOrEmpty(input)) {
            return input;
        }
        Matcher matcher = PATTERN.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(sb, "");
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    @RPCMethodAnnotation
    public void confirmDMA(RequestContext context, RPCSSOConfirmDMA.Request request) {
        AccountService.instance.updateDeviceDMA(request.deviceId, request.agree);
    }

    @RPCMethodAnnotation
    public void setUserName(RequestContext context, RPCSSOSetUserName.Request request) {

        String name = request.name;
        name = name.replace("%", "");
        name = eraseEmojis(name);
        Assertion.isTrue(!AccountService.instance.isBlockName(name), RPCErrorType.ErrorDataError, "use %d new name %s is block name", request.userId,
                name);
        UserAccount userAccount = AccountService.instance.getUserAccount(request.userId);
        userAccount.setName(name);

        AccountService.instance.updateAccount(userAccount);
    }

    @RPCMethodAnnotation
    public RPCSSOSearchUser.Response searchUserList(RequestContext context, RPCSSOSearchUser.Request request) {
        List<ViewUserSimple> searchList = AccountService.instance.searchUser(request.searchKey, request.startNum);
        RPCSSOSearchUser.Response response = new RPCSSOSearchUser.Response();
        response.userList = searchList;
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOFindUserServerInfo.Response findUserServer(RequestContext context, RPCSSOFindUserServerInfo.Request request) {
        UserAccount account = AccountService.instance.getUserAccount(request.userId);
        ServerInfo serverInfo = ServerManager.instance.getServerInfo(account.getServerId());
        RPCSSOFindUserServerInfo.Response response = new RPCSSOFindUserServerInfo.Response();
        response.serverInfo = serverInfo.getView();
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOFindAllianceServerInfo.Response findAllianceServer(RequestContext context, RPCSSOFindAllianceServerInfo.Request request) {
        AllianceInfo allianceInfo = AccountService.instance.getAlliance(request.allianceId);
        ServerInfo serverInfo = ServerManager.instance.getServerInfo(allianceInfo.getServerId());
        RPCSSOFindAllianceServerInfo.Response response = new RPCSSOFindAllianceServerInfo.Response();
        response.serverInfo = serverInfo.getView();
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOGetServerInfo.Response findServer(RequestContext context, RPCSSOGetServerInfo.Request request) {
        ServerInfo serverInfo = ServerManager.instance.getServerInfo(request.serverId);
        RPCSSOGetServerInfo.Response response = new RPCSSOGetServerInfo.Response();
        response.serverInfo = serverInfo.getView();
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOGetAdjacentServerIds.Response getAdjacentServerIds(RequestContext context, RPCSSOGetAdjacentServerIds.Request request) {
        RPCSSOGetAdjacentServerIds.Response response = new RPCSSOGetAdjacentServerIds.Response();
        response.serverIds = ServerManager.instance.getAdjacentServers(request.serverId, request.count);
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOCreateAlliance.Response createAlliance(RequestContext context, RPCSSOCreateAlliance.Request request) {
        AllianceInfo allianceInfo = AccountService.instance.createAlliance(request.serverId, request.allianceShortName);
        RPCSSOCreateAlliance.Response response = new RPCSSOCreateAlliance.Response();
        response.allianceId = allianceInfo.getId();
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOGetAppsiToken.Response getSignInToken(RequestContext context, RPCSSOGetAppsiToken.Request request) {
        long userId = request.userId;
        String idToken = AccountService.instance.getUserPCToken(userId, request.channel);
        RPCSSOGetAppsiToken.Response response = new RPCSSOGetAppsiToken.Response();
        response.idToken = idToken;
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOBindChannel.Response bindChannel(RequestContext context, RPCSSOBindChannel.Request request) throws Exception {
        UserAccount account = AccountService.instance.getUserAccount(request.userId);
        AccountService.instance.bindChannel(account, request.channel, request.channelUId);
        AccountService.instance.updateSSOCreateUser(account, request.channel, request.channelUId);
        RPCSSOBindChannel.Response response = new RPCSSOBindChannel.Response();
        response.user = AccountService.instance.createUserView(account);
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOUnBindChannel.Response unbindChannel(RequestContext context, RPCSSOUnBindChannel.Request request) throws Exception {
        UserAccount account = AccountService.instance.getUserAccount(request.userId);
        if (!StringUtils.isEmpty(request.channelName)) {
            AccountService.instance.unbindChannel(account, request.channelName);
        }
        AccountService.instance.updateAccount(account);
        RPCSSOUnBindChannel.Response response = new RPCSSOUnBindChannel.Response();
        response.user = AccountService.instance.createUserView(account);
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOGetAuthKey.Response getAuthKey(RequestContext context, RPCSSOGetAuthKey.Request request) throws Exception {
        String channel = request.channel;
        String channelUserId = request.channelUId;
        Integer serverId = request.serverId;
        Long userId = request.userId;
        List<UserAccount> relateAccounts = new ArrayList<UserAccount>();
        if (StringUtils.equals(channelUserId, "-1") && StringUtils.equals(channel, "fb")) {
            if (userId != null && userId != -1) {
                UserAccount account = AccountService.instance.getUserAccount(userId);
                UserBindChannel bindChannel = AccountService.instance.getBindChannel(account.getId(), channel);
                if (bindChannel != null) {
                    channelUserId = bindChannel.getChannelUid();
                }
                if (account != null && StringUtils.isNotEmpty(account.getLoginDeviceId())) {
                    List<UserAccount> deviceAccounts = AccountService.instance.getUserAccountsByDeviceId(account.getLoginDeviceId());
                    if (deviceAccounts != null) {
                        relateAccounts.addAll(deviceAccounts);
                    }
                }
                if (account != null) {
                    String idfa = AccountService.instance.getUserAccountIdfa(account.getId());
                    List<UserAccount> idfaAccounts = AccountService.instance.getUserAccountsByIdfa(idfa);
                    if (idfaAccounts != null) {
                        relateAccounts.addAll(idfaAccounts);
                    }
                }
            }
        }
        List<UserBindChannel> userBindChannels = AccountService.instance.getBindChannelUser(channel, channelUserId, serverId);
        String channelAppId = request.channelAppId;
        List<String> oldChannelAppIds = request.oldChannelAppIds;
        if ("fb".equals(channel) && !StringUtils.isEmpty(channelAppId) && oldChannelAppIds != null && !StringUtils.equals(channelUserId, "-1")) {
            FbBindChannel fbBindChannel = AccountService.instance.getFbBindChannel(channelAppId, channelUserId);
            if (fbBindChannel == null) {
                List<String> fbConnectUids = FBChannelUidService.instance.getConnectChannelUids(channelAppId, channelUserId, oldChannelAppIds);
                for (String fbUid : fbConnectUids) {
                    List<UserBindChannel> fbConnectBindChannels = AccountService.instance.getBindChannelUser(channel, fbUid, serverId);
                    userBindChannels.addAll(fbConnectBindChannels);
                    for (UserBindChannel ch : fbConnectBindChannels) {
                        AccountService.instance.createUserBindChannel(ch.getUserId(), channel, channelUserId);
                    }
                }
                AccountService.instance.createFbBindChannel(channelAppId, channelUserId);
            }
        }
        
        List<Long> userIds = new ArrayList<Long>();
        for (UserBindChannel bc : userBindChannels) {
            if (!userIds.contains(bc.getUserId())) {
                userIds.add(bc.getUserId());
            }
        }
        

        if (relateAccounts != null) {
            for (UserAccount account : relateAccounts) {
                if (!userIds.contains(account.getId())) {
                    UserBindChannel bindChannel = AccountService.instance.getBindChannel(account.getId(), "fb");
                    if (bindChannel != null) {
                        userIds.add(bindChannel.getUserId());
                    }
                }
            }
        }
        List<Integer> mergeServerIds = AccountService.instance.getMergeServerStatus();
        RPCSSOGetAuthKey.Response response = new RPCSSOGetAuthKey.Response();
        response.users = new ArrayList<ViewUserSimple>();
        for (long id : userIds) {
            UserAccount account = AccountService.instance.getUserAccount(id);
            if (DestroyIosService.instance.isLeave(account.getId())) {
                continue;
            }
            ViewUserSimple view = AccountService.instance.createUserView(account);
            view.authKey = account.getAuthKey();
            view.mergeSvrStatus = mergeServerIds.contains(view.serverId) ? 1 : 0;
            view.registerChannel = account.getRegisterChannel();
            response.users.add(view);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOCreateNewUser.Response createNewUser(RequestContext context, RPCSSOCreateNewUser.Request request) throws Exception {
        RPCSSOCreateNewUser.Response response = new RPCSSOCreateNewUser.Response();
        long oldUserId = request.userId;
        UserAccount account = AccountService.instance.getUserAccount(oldUserId);
        if (account == null) {
            LoggerService.error("create new user error old id=" + oldUserId);
        } else {
            String ip = IpManager.getInstance().getUserIp(oldUserId);
            //String countryCode = GeoIp.instance.getCountryCode(ip);

            if (!StringUtils.isEmpty(ip) && !IpManager.instance.checkCreateIp(ip)) {
                LoggerService.ipError(context.getIp());
                throw RPCExceptions.error(RPCErrorType.ErrorCreateUserTimeLimit);
            }
            
            if (request.chooseServerId != null) {
                Assertion.isTrue(getRecommendServer(account.getId()).containsKey(request.chooseServerId), RPCErrorType.ErrorDataError, "user %d create new user with choose server %d error", account.getId(),
                        request.chooseServerId);
            }
            int newServerId = request.chooseServerId != null ? request.chooseServerId : account.getServerId();
            //ServerInfo currentServer = ServerManager.instance.getServerInfo(account.getServerId());
            //ZoneConfig zoneInfo = ServerManager.instance.getZone(currentServer.getZoneId());

            /*
            if (StringUtils.equals(account.getChannel(), "camel_google_taiqi")) {
                if (AccountService.instance.isBlockTaiqiSubChannelRegister(account.getChannel(), account.getBindChannel())) {
                    throw RPCExceptions.error(RPCErrorType.ErrorCreateUserTimeLimit);
                }
                ServerInfo serverInfo = ServerManager.instance.getSuggestServer(account.getChannel(), account.getBindChannel(), zoneInfo.getBaseVersion(), account.getCountryCode(), currentServer
                        .getStatus());
                if (currentServer.getGroupId() != 1 && serverInfo.getGroupId() != 1) {
                    newServerId = serverInfo.getId();
                }
            } else if ((account.isCN() || StringUtils.equals(countryCode, "CN"))) {
                if (currentServer.getGroupId() == 0) {
                    ServerInfo serverInfo = ServerManager.instance.getSuggestServer(account.getChannel(), null, zoneInfo.getBaseVersion(), "CN", currentServer.getStatus());
                    newServerId = serverInfo.getId();
                }
            } else if ((account.isVN() || StringUtils.equals(countryCode, "VN"))) {
                if (currentServer.getGroupId() == 0) {
                    ServerInfo serverInfo = ServerManager.instance.getSuggestServer(account.getChannel(), null, zoneInfo.getBaseVersion(), "VN", currentServer.getStatus());
                    newServerId = serverInfo.getId();
                }
            }
            */
            UserAccount newAccount = AccountService.instance.createAccount(newServerId, account.getRegisterDeviceId(), account.getChannel(), ip);
            if (StringUtils.equals(newAccount.getChannel(), "camel_google_taiqi")) {
                AccountService.instance.exchangeTaiqiUser(account.getId(), newAccount.getId());
                newAccount.setBindChannel(account.getBindChannel());
                AccountService.instance.updateAccount(newAccount);
            }
            AccountService.instance.saveSSOCreateUser(newAccount.getId(), account.getServerId(), account.getId());
            response.authKey = newAccount.getAuthKey();
            response.userId = newAccount.getId();
            response.serverId = newServerId;
            AccountService.instance.createInheritBindIdCard(oldUserId, newAccount.getId(), request.inheritStatus, request.inheritPi);
        }

        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOCreateNewMonitorUser.Response createNewMonitorUser(RequestContext context, RPCSSOCreateNewMonitorUser.Request request) throws Exception {
        RPCSSOCreateNewMonitorUser.Response response = new RPCSSOCreateNewMonitorUser.Response();
        long oldUserId = request.userId;
        String deviceId = request.deviceId;
        ViewWhiteList white = WhitelistService.instance.getViewWhiteList(oldUserId, "", deviceId, "");
        if (white == null) {
            LoggerService.error("create new user error old id=" + oldUserId);
        } else {
            UserAccount newAccount = AccountService.instance.createAccount(request.serverId, deviceId, "camel_google", null);
            response.authKey = newAccount.getAuthKey();
            response.userId = newAccount.getId();
        }

        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOReviewPop.Response reviewPop(RequestContext context, RPCSSOReviewPop.Request request) throws Exception {
        UserAccount account = AccountService.instance.getUserAccount(request.userId);
        RPCSSOReviewPop.Response response = new RPCSSOReviewPop.Response();
        if (account.getLoginDeviceId() == null || account.getLoginDeviceId().trim().isEmpty()) {
            response.reviewPop = account.isReviewPop();
        } else {
            response.reviewPop = AccountService.instance.isReviewPop(account.getLoginDeviceId());
        }
        return response;
    }

    @RPCMethodAnnotation
    public void updateReviewPop(RequestContext context, RPCSSOUpdateReviewPop.Request request) throws Exception {
        if (request.userId != null)
            AccountService.instance.updateReviewPop(request.userId);
    }

    @RPCMethodAnnotation
    public RPCSSOCheckUserBindIDCard.Response checkUserBindIdentity(RequestContext context, RPCSSOCheckUserBindIDCard.Request request) throws Exception {
        RPCSSOCheckUserBindIDCard.Response response = new RPCSSOCheckUserBindIDCard.Response();
        response.status = AccountService.instance.bindUserIdCard(request.userId, request.name, request.cardNumber);
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCTaiqiListServers.Response taiqiListServers(RequestContext context, RPCTaiqiListServers.Request request) throws Exception {
        String taiqiUserId = null;
        RPCTaiqiListServers.Response response = new RPCTaiqiListServers.Response();
        if (StringUtils.isNotEmpty(request.taiqiToken)) {
            request.taiqiToken = request.taiqiToken.replace(" ", "+");
            taiqiUserId = AccountService.instance.getTaiqiUserId(request.taiqiToken);

            String channelTaiqi = null;
            if (taiqiUserId != null) {
                try {
                    Map data = JsonUtils.fromStringToMap(new String(Base64.decode(request.taiqiToken), StandardCharsets.UTF_8));
                    String channelId = data.get("cid").toString();
                    String channelAid = data.get("aid").toString();
                    channelTaiqi = request.channel + "_" + channelId + "_" + channelAid;
                } catch (Exception e) {
                    LoggerService.error("taiqiListServer get taiqi channel  error. taqiuser=" + taiqiUserId + " taiqiToken=" + request.taiqiToken, e);
                    throw new RuntimeException(e);
                }

                final Map<Integer, UserAccount> accountMap = AccountService.instance.getTaiqiOriginalServerUserMap(taiqiUserId);
                
                UpgradeConfig upgradeConfig = BundleService.instance.getUpgradeConfig(request.channel, request.language, request.clientVersion, "");
                int status = upgradeConfig != null ? upgradeConfig.getStatus(request.clientVersion) : UpgradeConfig.NORMAL;

                if (status == UpgradeConfig.MUST_UPGRADE) {
                    response.clientDownloadUrl = upgradeConfig.getUrl();
                    RPCError error = RPCExceptions.error(RPCErrorType.ErrorMustUpgrade);
                    error.setResponseMessage(response);
                    throw error;
                } else if (status == UpgradeConfig.NEED_UPGRADE) {
                    response.clientDownloadUrl = upgradeConfig.getUrl();
                }
                
                ViewWhiteList white = WhitelistService.instance.getWhitList("", context.getIp()); //白名单用来选择还没有开放的服务器，方便测试
                boolean needHidden = white != null;

                List<ServerInfo> servers = ServerManager.instance.getTaiqiZoneServerList(request.channel, channelTaiqi, request.clientVersion, needHidden);

                response.servers = new ArrayList<ViewTaiqiServerInfo>();
                for (ServerInfo serverInfo : servers) {
                    if (!serverInfo.isHostValid()) {
                        continue;
                    }
                    ViewTaiqiServerInfo viewServerInfo = new ViewTaiqiServerInfo();
                    viewServerInfo.serverId = serverInfo.getId();
                    viewServerInfo.status = serverInfo.getStatus();
                    UserAccount userAccount = accountMap.get(serverInfo.getId());
                    if(userAccount != null){
                        viewServerInfo.user = AccountService.instance.createUserView(userAccount);
                        viewServerInfo.lastLoginTime = userAccount.getLastLoginTime();
                        accountMap.remove(serverInfo.getId());
                    }
                    response.servers.add(viewServerInfo);
                }

                for (Entry<Integer, UserAccount> entry : accountMap.entrySet()) {
                    int originalServerId = entry.getKey();
                    UserAccount userAccount = entry.getValue();
                    ServerInfo serverInfo = ServerManager.instance.getMergeTargetServer(originalServerId);
                    if (serverInfo == null) {
                        continue;
                    }

                    if (!serverInfo.isHostValid()) {
                        continue;
                    }
                    ViewTaiqiServerInfo viewServerInfo = new ViewTaiqiServerInfo();
                    viewServerInfo.serverId = originalServerId;
                    viewServerInfo.status = serverInfo.getStatus();
                    viewServerInfo.user = AccountService.instance.createUserView(userAccount);
                    viewServerInfo.lastLoginTime = userAccount.getLastLoginTime();
                    response.servers.add(viewServerInfo);
                }

                Collections.sort(response.servers, new Comparator<ViewTaiqiServerInfo>() {
                    @Override
                    public int compare(ViewTaiqiServerInfo s1, ViewTaiqiServerInfo s2) {
                        if (s1.serverId == s2.serverId) {
                            return 0;
                        }
                        if (s1.user == null && s2.user != null) {
                            return -1;
                        }

                        if (s1.user != null && s2.user == null) {
                            return 1;
                        }

                        if (s1.user != null && s2.user != null) {
                            if (s1.lastLoginTime < s2.lastLoginTime) {
                                return -1;
                            } else if (s1.lastLoginTime > s2.lastLoginTime) {
                                return 1;
                            }
                        }
                        return s1.serverId < s2.serverId ? -1 : 1;
                    }
                });

                try {
                    Map data = JsonUtils.fromStringToMap(new String(Base64.decode(request.taiqiToken), StandardCharsets.UTF_8));
                    String channelAid = data.get("aid") != null ? data.get("aid").toString() : null;
                    if (channelAid == null) {
                        LoggerService.debug("can not find taiqi aid! taiqiToken={}", request.taiqiToken);
                    } else {
                        List<String> msgList = AccountService.instance.queryTaiqiZizhiMsg(channelAid);
                        if (msgList == null) {
                            LoggerService.debug("can not find taiqi zizhi msg! channel Aid={}", channelAid);
                        } else {
                            response.zizhi = msgList;
                        }
                    }
                } catch (Exception e) {
                    LoggerService.error("query taiqi subchannel zizhi error! taqiuser=" + taiqiUserId + " taiqiToken=" + request.taiqiToken, e);
                }

            }else{
                throw RPCExceptions.error(RPCErrorType.ErrorLoginFailed);
            }
        }else{
            throw RPCExceptions.error(RPCErrorType.ErrorLoginFailed);
        }
        
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCTaiqiSelectServer.Response taiqiSelectServer(RequestContext context, RPCTaiqiSelectServer.Request request) throws Exception {
        UserAccount account = null;
        String countryCode = GeoIp.instance.getCountryCode(context.getIp());
        String taiqiUserId = null;
        String subChannel = null;
        boolean isCreate = false;
        RPCTaiqiSelectServer.Response response = new RPCTaiqiSelectServer.Response();
        if (StringUtils.isNotEmpty(request.taiqiToken)) {
            request.taiqiToken = request.taiqiToken.replace(" ", "+");
            taiqiUserId = AccountService.instance.getTaiqiUserId(request.taiqiToken);
            String channelTaiqi = null;
            if (taiqiUserId != null) {
                try {
                    Map data = JsonUtils.fromStringToMap(new String(Base64.decode(request.taiqiToken), StandardCharsets.UTF_8));
                    String channelId = data.get("cid").toString();
                    String channelAid = data.get("aid").toString();
                    subChannel = "taiqi-" + channelId;
                    channelTaiqi = request.channel + "_" + channelId + "_" + channelAid;
                } catch (Exception e) {
                    LoggerService.error("update taiqi bindchannel error. taqiuser=" + taiqiUserId + " taiqiToken=" + request.taiqiToken, e);
                    throw new RuntimeException(e);
                }

                UpgradeConfig upgradeConfig = BundleService.instance.getUpgradeConfig(request.channel, 0, request.clientVersion, "");
                if (upgradeConfig == null) {
                    upgradeConfig = BundleService.instance.getUpgradeConfig(channelTaiqi, 0, request.clientVersion, "");
                }
                int status = upgradeConfig != null ? upgradeConfig.getStatus(request.clientVersion) : UpgradeConfig.NORMAL;

                if (status == UpgradeConfig.MUST_UPGRADE) {
                    response.clientDownloadUrl = upgradeConfig.getUrl();
                    RPCError error = RPCExceptions.error(RPCErrorType.ErrorMustUpgrade);
                    error.setResponseMessage(response);
                    throw error;
                }

                if (AccountService.instance.isBlockTaiqiSubChannelLogin(request.channel, subChannel)) {
                    throw RPCExceptions.error(RPCErrorType.ErrorLoginFailed);
                }
                
                Map<Integer, UserAccount> accountMap = AccountService.instance.getTaiqiOriginalServerUserMap(taiqiUserId);
                account = accountMap.get(request.serverId);
                if (account == null) {
                    ServerInfo serverInfo = ServerManager.instance.getMergeTargetServer(request.serverId);
                    if (serverInfo == null) {
                        LoggerService.debug("taiqi whitelist error. taqiuser=" + taiqiUserId + " channelId=" + subChannel + " ip=" + context.getIp() + " taiqiToken=" + request.taiqiToken);
                        throw RPCExceptions.error(RPCErrorType.ErrorInvalidServer);
                    }
                    if (serverInfo.getId() != request.serverId) {
                        LoggerService.error("taiqi select server error. select merged server! taqiuser=" + taiqiUserId + " channelId=" + subChannel + " ip="
                                + context.getIp() + " taiqiToken=" + request.taiqiToken + " request serverId=" + request.serverId + " realServerId="
                                + serverInfo.getId());
                        throw RPCExceptions.error(RPCErrorType.ErrorInvalidServer);
                    }
                    if (!IpManager.instance.checkCreateIp(context.getIp())) {
                        LoggerService.ipError(context.getIp());
                        LoggerService.debug("getServerList checkCreateIp code (17) ip=" + context.getIp());
                        //  throw RPCExceptions.error(RPCErrorType.ErrorCreateUserTimeLimit);
                    }
                    if (StringUtils.equals(request.channel, "camel_google_taiqi") && StringUtils.isNotEmpty(request.taiqiToken) && AccountService.instance.isBlockTaiqiSubChannelRegister(request.channel,
                            subChannel)) {
                        throw RPCExceptions.error(RPCErrorType.ErrorCloseServer);
                    }
                    account = AccountService.instance.createAccount(serverInfo.getId(), request.deviceId, request.channel, null);
                    account.setRegisterChannelTaiqi(channelTaiqi);
                    isCreate = true;
                    if (taiqiUserId != null && account != null) {
                        AccountService.instance.createTaiqiUserNew(account.getId(), taiqiUserId);
                        if (StringUtils.isNotEmpty(request.taiqiToken) && subChannel != null) {
                            account.setBindChannel(subChannel);
                            AccountService.instance.updateAccount(account);
                        }
                    }
                }
                if (account == null) {
                    throw RPCExceptions.error(RPCErrorType.ErrorLoginFailed);
                }

                response.createNew = isCreate;
                /*
                UpgradeConfig upgradeConfig = BundleService.instance.getUpgradeConfig(request.channel, account.getLanguage(), request.clientVersion,
                        countryCode);
                int status = upgradeConfig != null ? upgradeConfig.getStatus(request.clientVersion) : UpgradeConfig.NORMAL;
                
                if (status == UpgradeConfig.MUST_UPGRADE) {
                    RPCError error = RPCExceptions.error(RPCErrorType.ErrorMustUpgrade);
                    error.setResponseMessage(response);
                    throw error;
                } else if (status == UpgradeConfig.NEED_UPGRADE) {
                    
                }
                */
                account.setLoginDeviceId(request.deviceId);
                if (!StringUtils.isEmpty(request.idfa)) {
                    AccountService.instance.updateIdfa(account.getId(), request.idfa);
                }
                account.setChannel(request.channel);
                account.setChannelTaiqi(channelTaiqi);
                AccountService.instance.updateAccount(account);
                if (isCreate) {
                    AccountService.instance.saveNewlyIncreasedUser(account.getId(), account.getRegisterChannel());
                }

                ServerInfo serverInfo = ServerManager.instance.getServerInfo(account.getServerId());
                if (!serverInfo.isHostValid()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorCloseServer);
                }
                if (!serverInfo.isOK()) {
                    ViewWhiteList white = WhitelistService.instance.getWhitList(account, context.getIp());
                    if (white == null) {
                        white = WhitelistService.instance.getWhitList(request.deviceId, context.getIp());
                    }
                    if (white == null || white.status != serverInfo.getStatus()) {
                        throw RPCExceptions.error(RPCErrorType.ErrorCloseServer);
                    }
                    LoggerService.debug("pass by white list: id={} name={} deviceId={} ip={}", account.getId(), account.getName(), account.getLoginDeviceId(), context.getIp());
                }
                response.id = account.getId();

                String ip = context.getIp();
                if (countryCode == null) {
                    countryCode = account.getCountryCode();
                }

                boolean ipv6 = !Strings.isNullOrEmpty(request.ipv6) && Integer.parseInt(request.ipv6) == 1 && !Strings.isNullOrEmpty(request.channel)
                        && request.channel.contains("ios");
                AccountService.instance.updateIPV6User(account.getId(), ipv6);
                response.serverUrl = ProxyManager.instance.getServerUrl(account, countryCode, ip, serverInfo, ipv6);

                if (ProxyManager.ipv6Compatible(response.serverUrl)) {
                    response.serverUrlIPV6 = null;
                } else {
                    response.serverUrlIPV6 = ProxyManager.instance.getUSBackupUrl(serverInfo);
                }

                LoggerService.debug("user {} ip {} countryCode {} server {} server_ipv6 {} ipv6 {} ", account.getId(), ip, countryCode, response.serverUrl,
                        response.serverUrlIPV6, ipv6);

                AccountService.instance.setUserLastServerUrl(account.getId(), response.serverUrl);
                AccountService.instance.setLastGetServerListTime(account.getId());
                response.serverHttpUrl = serverInfo.getHostInfo().getServerHttpUrl();
                response.uploadIconHttpUrl = ConstantConfig.uploadIconHttpUrl;
                response.downloadIconHttpUrl = ConstantConfig.downloadIconHttpUrl;
                if (StringUtils.equals(countryCode, "CN")) {
                    String cnDownloadIconUrl = SystemConfigService.instance.getString("cn_download_icon_http_url");
                    if (!StringUtils.isEmpty(cnDownloadIconUrl)) {
                        response.downloadIconHttpUrl = cnDownloadIconUrl;
                    }
                }
                response.taiqiUserId = taiqiUserId;
                response.paymentUrl = serverInfo.getHostInfo().getTaiqiPaymentUrl();
                boolean lz4 = request.lz4 != null && request.lz4.intValue() == 1;
                BundleService.instance.addTaiqiBundleConfig(response, account.getServerId(), request.channel, request.clientVersion, request.manifestMD5,
                        request.bundleType, countryCode, channelTaiqi, lz4);

                boolean checkBundleDownload = SystemConfigService.instance.isCheckBundleDownload(request.bundleType);
                if (checkBundleDownload) {
                    checkBundleDownload = serverInfo.isCheckBundleDownload();
                }
                response.checkBundleDownload = checkBundleDownload;

                LoggerService.debug("user {} server {} bundleType {} channel {} countryCode {} bundleUrl {} checkBundleDownload {}", account.getId(),
                        account.getServerId(), request.bundleType, request.channel, countryCode, response.bundleUrl, checkBundleDownload);
                response.authKey = account.getAuthKey();
                if (StringUtils.contains(subChannel, "taiqi-")) {
                    response.extra0 = subChannel.replace("taiqi-", "");
                }
                
                response.gc = true;
                response.bundleSize = SystemConfigService.instance.getBundleSize(account.getServerId());
            }else{
                throw RPCExceptions.error(RPCErrorType.ErrorLoginFailed);
            }
            try {
                Map data = JsonUtils.fromStringToMap(new String(Base64.decode(request.taiqiToken), StandardCharsets.UTF_8));
                String channelId = data.get("cid").toString();
                subChannel = "taiqi-" + channelId;
            } catch (Exception e) {
                LoggerService.error("update taiqi bindchannel error. taqiuser=" + taiqiUserId + " taiqiToken=" + request.taiqiToken, e);
                throw new RuntimeException(e);
            }
            if (AccountService.instance.isBlockTaiqiSubChannelLogin(request.channel, subChannel)) {
                throw RPCExceptions.error(RPCErrorType.ErrorLoginFailed);
            }
        }else{
            throw RPCExceptions.error(RPCErrorType.ErrorLoginFailed);
        }
        
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCSSOGetRecommendServer.Response ssoGetRecommendServer(RequestContext context, RPCSSOGetRecommendServer.Request request) throws Exception {
        RPCSSOGetRecommendServer.Response resp = new RPCSSOGetRecommendServer.Response();
        resp.list = Lists.newArrayList(getRecommendServer(request.userId).values());
        return resp;
    }
    
    private Map<Integer, ViewServerInfo> getRecommendServer(long userId) {
        UserAccount account = AccountService.instance.getUserAccount(userId);
        ServerInfo currentServer = ServerManager.instance.getServerInfo(account.getServerId());
        
        List<ViewServerInfo> recommendList = Lists.newArrayList();
        
        List<ServerInfo> serverList = ServerManager.instance.getServersByZoneId(currentServer.getZoneId());
        for (ServerInfo server : serverList) {
            if (!server.isOK() || !server.isHostValid()) {
                continue;
            }
            if (account.isMajiaClientUser() || account.isArabClientUser()) {
                if (server.isCNGroup()) {
                    recommendList.add(server.getView());
                }
            } else {
                if (ChannelUtil.isCNClient(account.getRegisterChannel())) {
                    if (server.isCNGroup()) {
                        recommendList.add(server.getView());
                    }
                } else {
                    if (!server.isCNGroup()) {
                        recommendList.add(server.getView());
                    }
                }
            }
        }
        Collections.sort(recommendList, new Comparator<ViewServerInfo>() {
            @Override
            public int compare(ViewServerInfo arg0, ViewServerInfo arg1) {
                return Integer.compare(arg1.serverId, arg0.serverId);
            }
        });
        recommendList = recommendList.size() >= 2 ? recommendList.subList(0, 2) : recommendList;
        Map<Integer, ViewServerInfo> map = Maps.newLinkedHashMap();
        for (ViewServerInfo view : recommendList) {
            map.put(view.serverId, view);
        }
        if (currentServer.isOK()) {
            if ((ChannelUtil.isCNClient(account.getRegisterChannel()) && currentServer.isCNGroup())
                    || (!ChannelUtil.isCNClient(account.getRegisterChannel()) && !currentServer.isCNGroup())) {
                map.put(currentServer.getId(), currentServer.getView());
            }
        }
        return map;
    }
    
    @Deprecated
    @RPCMethodAnnotation
    public RPCVNBanshuAuth.Response vnBanshuAuth(RequestContext context, RPCVNBanshuAuth.Request request) throws Exception {
        UserAccount account = AccountService.instance.getUserAccountByAuthKey(request.authKey);
        if (account == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorUserNotExist);
        }
        UserBindVNIdCard info = AccountService.instance.findByAuthKey(request.authKey);
        RPCVNBanshuAuth.Response resp = new RPCVNBanshuAuth.Response();
        resp.name = info != null ? info.getName() : "";
        return resp;
    }
    
    @RPCMethodAnnotation
    public void vnBanshuCreate(RequestContext context, RPCVNBanshuCreate.Request request) throws Exception {
//        Assertion.isTrue(ChannelUtil.isVNChannel(request.channel), RPCErrorType.ErrorUserNotExist, "channel %s error", request.channel != null ? request.channel : "null");
        String regex = "^[a-z0-9A-Z]{1,10}$";
        if (request.name == null || !request.name.matches(regex)) {
            throw RPCExceptions.error(RPCErrorType.ErrorVNBanshuName);
        }
        if (request.password == null || !request.password.matches(regex)) {
            throw RPCExceptions.error(RPCErrorType.ErrorVNBanshuPassword);
        }
        if (Strings.isNullOrEmpty(request.authKey)) {
            throw RPCExceptions.error(RPCErrorType.ErrorVNBanshuEmptyAuthKey);
        }
        if (AccountService.instance.findByName(request.name) != null) {
            throw RPCExceptions.error(RPCErrorType.ErrorVNBanshuDuplicateName);
        }
        UserBindVNIdCard info = AccountService.instance.findByAuthKey(request.authKey);
        if (info != null) {
            throw RPCExceptions.error(RPCErrorType.ErrorVNBanshuDuplicateCreate);
        }
        info = new UserBindVNIdCard();
        info.setAuthKey("");
        info.setName(request.name);
        info.setPassword(request.password);
        info.setAuthKey(request.authKey);
        info.setEmail(request.email);
        info.setPhone(request.phone);
        AccountService.instance.createVNBanshuIdCard(info);
    }
    
    @RPCMethodAnnotation
    public RPCSSOVNAuthCreate.Response vnAuthCreate(RequestContext context, RPCSSOVNAuthCreate.Request request) {
        RPCSSOVNAuthCreate.Response response = new RPCSSOVNAuthCreate.Response();
        String regex = "^[a-z0-9A-Z]{1,10}$";
        if (request.name == null || !request.name.matches(regex)) {
            throw RPCExceptions.error(RPCErrorType.ErrorVNBanshuName);
        }
        if (request.password == null || !request.password.matches(regex)) {
            throw RPCExceptions.error(RPCErrorType.ErrorVNBanshuPassword);
        }
        UserAccount user = AccountService.instance.getUserAccount(request.userId);
        if (user == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorUserNotExist);
        }
        UserBindVNIdCard info = AccountService.instance.findByName(request.name);
        if (info != null) {
            throw RPCExceptions.error(RPCErrorType.ErrorVNBanshuDuplicateName);
        }
        info = AccountService.instance.findByAuthKey(user.getAuthKey());
        if (info != null) {
            throw RPCExceptions.error(RPCErrorType.ErrorVNBanshuDuplicateCreate);
        }
        info = new UserBindVNIdCard();
        info.setAuthKey("");
        info.setName(request.name);
        info.setPassword(request.password);
        info.setAuthKey(user.getAuthKey());
        info.setEmail(request.email);
        info.setPhone(request.phone);
        AccountService.instance.createVNBanshuIdCard(info);
        response.createSucc = true;
        return response;
    }
    
    @Deprecated
    @RPCMethodAnnotation
    public RPCVNBanshuBind.Response vnBanshuBind(RequestContext context, RPCVNBanshuBind.Request request) throws Exception {
        if (request.name == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorVNBanshuName);
        }
        if (StringUtils.isEmpty(request.authKey)) {
            throw RPCExceptions.error(RPCErrorType.ErrorVNBanshuName);
        }
        UserBindVNIdCard info = AccountService.instance.findByName(request.name);
        if (info == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorUserNotExist);
        }
        info.setAuthKey(request.authKey);
        AccountService.instance.updateVNBanshuIdCard(info);
        RPCVNBanshuBind.Response resp = new RPCVNBanshuBind.Response();
        resp.authKey = info.getAuthKey();
        resp.verify = info.isVerify();
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCVNBanshuLogin.Response vnBanshuLogin(RequestContext context, RPCVNBanshuLogin.Request request) throws Exception {
        UserBindVNIdCard info = AccountService.instance.findByName(request.name);
        if (info == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorUserNotExist);
        }
//        Assertion.isTrue(ChannelUtil.isVNChannel(request.channel), RPCErrorType.ErrorUserNotExist, "channel %s error", request.channel != null ? request.channel : "null");
        UserAccount account = AccountService.instance.getUserAccountByAuthKey(info.getAuthKey());
        if (account == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorUserNotExist);
        }
        if (!request.name.equals(info.getName()) || !request.password.equals(info.getPassword())) {
            throw RPCExceptions.error(RPCErrorType.ErrorVNBanshuLogin);
        }
        RPCVNBanshuLogin.Response resp = new RPCVNBanshuLogin.Response();
        resp.verify = info.isVerify();
        resp.authKey = info.getAuthKey();
        resp.email = info.getEmail();
        resp.phone = info.getPhone();
        return resp;
    }
    
    @RPCMethodAnnotation
    public void vnBanshuVerify(RequestContext context, RPCVNBanshuVerify.Request request) throws Exception {
        UserBindVNIdCard info = AccountService.instance.findByName(request.name);
        if (info == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorUserNotExist);
        }
        info.setVerify(request.verify);
        AccountService.instance.updateVNBanshuIdCard(info);
    }

    @RPCMethodAnnotation
    public RPCSSOVNVerify.Response vnVerify(RequestContext context, RPCSSOVNVerify.Request request) {
        UserAccount account = AccountService.instance.getUserAccount(request.userId);
        if (account == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorUserNotExist);
        }
        UserBindVNIdCard info = AccountService.instance.findByAuthKey(account.getAuthKey());
        if (info == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorUserNotExist);
        }
        info.setVerify(request.verify);
        AccountService.instance.updateVNBanshuIdCard(info);
        RPCSSOVNVerify.Response resp = new RPCSSOVNVerify.Response();
        resp.verifySucc = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSsoGetChAuthKeyFromServerMerge.Response ssoGetChAuthKeyFromServerMerge(RequestContext context, RPCSsoGetChAuthKeyFromServerMerge.Request request) {
        UserAccount user = AccountService.instance.getUserAccount(request.userId);
        Assertion.isTrue(AccountService.instance.getMergeServerStatus().contains(user.getServerId()), RPCErrorType.ErrorDataError, "user %d server %d must in merge status", user.getId(), user
                .getServerId());

        if (request.channel.contentEquals("cell")) {
            UserAccountSms sms = AccountService.instance.findSms(user.getId());
            Assertion.isTrue(sms != null && sms.getExpireTime() >= Time.nowInt() && sms.getVertifyCode().contentEquals(request.verificationCode), RPCErrorType.ErrorDataError,
                    "user %d server %d vertify code error", user.getId(), user.getServerId());
        }

        List<UserAccount> bindAccounts = AccountService.instance.searchUserByChannelFromAccount(request.channel, request.channelUId);
        List<Integer> mergeServerIds = AccountService.instance.getMergeServerStatus();
        RPCSsoGetChAuthKeyFromServerMerge.Response resp = new RPCSsoGetChAuthKeyFromServerMerge.Response();
        for (UserAccount bindAcc : bindAccounts) {
            ViewUserSimple view = AccountService.instance.createUserView(bindAcc);
            view.authKey = bindAcc.getAuthKey();
            view.mergeSvrStatus = mergeServerIds.contains(view.serverId) ? 1 : 0;
            resp.users.add(view);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public void ssoSendVertifyCodeFromServerMerge(RequestContext context, RPCSsoSendVertifyCodeFromServerMerge.Request request) {
        UserAccount user = AccountService.instance.getUserAccount(request.userId);
        Assertion.isTrue(AccountService.instance.getMergeServerStatus().contains(user.getServerId()), RPCErrorType.ErrorDataError, "user %d server %d must in merge status", user.getId(), user
                .getServerId());

        String phone = request.phone;
        if (VerificationCodeConstants.isPhoneCN(phone)) { // 合服时切号,如果玩家发过来手机号,服务器做兼容性的转换逻辑, 客户端不做任何处理
            phone = VerificationCodeConstants.phoneSvr_get_channel_user_id(SystemConfigService.instance.getBindPhoneUrl(), phone);
        }

        UserAccountSms sms = AccountService.instance.findSms(user.getId());
        if (sms == null) {
            sms = new UserAccountSms();
            sms.setUserId(user.getId());
            AccountService.instance.createSms(sms);
        }
        Assertion.isTrue(sms.getExpireTime() < Time.nowInt(), RPCErrorType.ErrorDataError, "user %d sms code not expire", user.getId());
        VerificationCodeConstants.checkPhone(phone);

        String verificationCode = VerificationCodeConstants.getRandomCode();

        String ret = VerificationCodeConstants.phoneSvr_send_verified_code(SystemConfigService.instance.getBindPhoneUrl(), phone, user.getChannel(), user.getId(), verificationCode);
        LoggerService.debug("BindUserPhoneEvent userId:{},ret:({}),params:({})", user.getId(), ret);

        sms.setPhone(phone);
        sms.setExpireTime(Time.nowInt() + 60 * 1000);
        sms.setVertifyCode(verificationCode);
        AccountService.instance.updateSms(sms);
    }

    @RPCMethodAnnotation
    public RPCSSOMergeQueryUser.Response ssoMergeQueryUser(RequestContext context, RPCSSOMergeQueryUser.Request request) {
        UserAccount user = AccountService.instance.getUserAccount(request.userId);

        List<Integer> mergeServerIds = AccountService.instance.getMergeServerStatus();
        Assertion.isTrue(mergeServerIds.contains(user.getServerId()), RPCErrorType.ErrorDataError, "user {} not allow to use this method", user.getId());

        String channelUserId = request.channelUId;
        if (request.channel.equals("cell") && VerificationCodeConstants.isPhoneCN(channelUserId)) { // 合服时切号,如果玩家发过来手机号,服务器做兼容性的转换逻辑, 客户端不做任何处理
            channelUserId = VerificationCodeConstants.phoneSvr_get_channel_user_id(SystemConfigService.instance.getBindPhoneUrl(), channelUserId);
        }

        if (request.channel.equals("cell") && Strings.isNullOrEmpty(request.verificationCode)) {
            Assertion.isTrue(false, RPCErrorType.ErrorBindNoValidDevice, "user {} must bind {} {}", user.getId(), request.channel, channelUserId);
        }

        if (request.channel.equals("cell")) {
            List<MergeRealmSms> list = AccountService.instance.findMergeRealmSmsList(user.getId());
            boolean exist = false;
            for (MergeRealmSms l : list) {
                if (l.getPhone().equals(channelUserId.trim()) && l.getVertifyCode().equals(request.verificationCode) && l.getExpireTime() >= Time.nowLong()) {
                    exist = true;
                }
            }
            Assertion.isTrue(exist, RPCErrorType.ErrorDataError, "user {} must use write vertifyCode {} {}", user.getId(), request.channel, channelUserId);
        }

        RPCSSOMergeQueryUser.Response resp = new RPCSSOMergeQueryUser.Response();
        resp.users = new ArrayList<>();
        List<UserBindChannel> bindChannels = AccountService.instance.getBindChannelUser(request.channel, channelUserId);
        for (UserBindChannel c : bindChannels) {
            UserAccount account = AccountService.instance.getUserAccount(c.getUserId());
            ViewUserSimple view = AccountService.instance.createUserView(account);
            view.authKey = account.getAuthKey();
            view.mergeSvrStatus = mergeServerIds.contains(view.serverId) ? 1 : 0;
            ServerInfo serverInfo = ServerManager.instance.getServerInfo(view.serverId);
            if (serverInfo.isCNGroup()) {
                view.cnServerId = serverInfo.getCnServerId();
            }
            resp.users.add(view);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSSOMergeQuerySMS.Response ssoMergeQuerySMS(RequestContext context, RPCSSOMergeQuerySMS.Request request) {
        UserAccount user = AccountService.instance.getUserAccount(request.userId);

        String phone = request.cellNum.trim();
        if (VerificationCodeConstants.isPhoneCN(phone)) { // 合服时切号,如果玩家发过来手机号,服务器做兼容性的转换逻辑, 客户端不做任何处理
            phone = VerificationCodeConstants.phoneSvr_get_channel_user_id(SystemConfigService.instance.getBindPhoneUrl(), phone);
        }

        List<Integer> mergeServerIds = AccountService.instance.getMergeServerStatus();
        Assertion.isTrue(mergeServerIds.contains(user.getServerId()), RPCErrorType.ErrorDataError, "user {} not allow to use this method", user.getId());

        VerificationCodeConstants.checkPhone(phone);

        List<MergeRealmSms> list = AccountService.instance.findMergeRealmSmsList(user.getId());
        int smsCnt = 0;
        for (MergeRealmSms l : list) {
            if (Time.isSameDay(Time.nowLong(), l.getCreateTime())) {
                smsCnt += 1;
            }
        }
        Assertion.isTrue(smsCnt < 5, RPCErrorType.ErrorBindPhoneDailyLimit, "user {} bind phone num {}", user.getId(), smsCnt);

        String vertifyCode = VerificationCodeConstants.getRandomCode();
        Map<Object, Object> paramsMap = new HashMap<>();
        String ret = VerificationCodeConstants.phoneSvr_send_verified_code(SystemConfigService.instance.getBindPhoneUrl(), phone, user.getChannel(), user.getId(), vertifyCode);
        Assertion.isFalse(StringUtils.isEmpty(ret), RPCErrorType.ErrorDataError, "user {} send phone {} code {} error", user.getId(), request.cellNum.trim(), vertifyCode);

        MergeRealmSms sms = new MergeRealmSms();
        sms.setUserId(user.getId());
        sms.setPhone(phone);
        sms.setVertifyCode(vertifyCode);
        sms.setCreateTime(Time.nowLong());
        sms.setExpireTime(Time.nowLong() + Time.Minute * 10);
        AccountService.instance.createMergeRealmSms(sms);

        RPCSSOMergeQuerySMS.Response resp = new RPCSSOMergeQuerySMS.Response();
        return resp;
    }


    @RPCMethodAnnotation
    public RPCDouyinQuerySMS.Response douyinQuerySMS(RequestContext context, RPCDouyinQuerySMS.Request request) {
        String phone = request.cellNum.trim();
        if (VerificationCodeConstants.isPhoneCN(phone)) { // 合服时切号,如果玩家发过来手机号,服务器做兼容性的转换逻辑, 客户端不做任何处理
            phone = VerificationCodeConstants.phoneSvr_get_channel_user_id(SystemConfigService.instance.getBindPhoneUrl(), phone);
        }

        VerificationCodeConstants.checkPhone(phone);
        String userId = VerificationCodeConstants.phoneSvr_douyin_mobile_to_user(SystemConfigService.instance.getBindPhoneUrl(), request.cellNum);
        Assertion.isTrue(StringUtils.isNotEmpty(userId), RPCErrorType.ErrorDataError, "phone num %s not found douyin user", request.cellNum);
        UserAccount account = AccountService.instance.getUserAccount(Long.valueOf(userId));
        Assertion.notNull(account, RPCErrorType.ErrorDataError, "user %d is null", userId);

        List<DouyinUserSms> list = AccountService.instance.findDouyinUserSmsList(phone);
        int smsCnt = 0;
        for (DouyinUserSms l : list) {
            if (Time.isSameDay(Time.nowLong(), l.getCreateTime())) {
                smsCnt += 1;
            }
        }

        Assertion.isTrue(smsCnt < 5, RPCErrorType.ErrorBindPhoneDailyLimit, "phone {} bind phone num {}", request.cellNum, smsCnt);

        String vertifyCode = VerificationCodeConstants.getRandomCode();
        Map<Object, Object> paramsMap = new HashMap<>();
        String ret = VerificationCodeConstants.phoneSvr_send_verified_code(SystemConfigService.instance.getBindPhoneUrl(), phone, account.getChannel(), account.getId(), vertifyCode);
        Assertion.isFalse(StringUtils.isEmpty(ret), RPCErrorType.ErrorDataError, "user {} send phone {} code {} error", account.getId(), request.cellNum.trim(), vertifyCode);

        DouyinUserSms sms = new DouyinUserSms();
        sms.setPhone(phone);
        sms.setVertifyCode(vertifyCode);
        sms.setCreateTime(Time.nowLong());
        sms.setExpireTime(Time.nowLong() + Time.Minute * 10);
        AccountService.instance.createDouyinUserSms(sms);

        RPCDouyinQuerySMS.Response resp = new RPCDouyinQuerySMS.Response();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDouyinQueryUser.Response ssoMergeQueryUser(RequestContext context, RPCDouyinQueryUser.Request request) {
        String channelUserId = request.channelUId; // 手机号
        if (request.channel.equals("cell") && VerificationCodeConstants.isPhoneCN(channelUserId)) {
            channelUserId = VerificationCodeConstants.phoneSvr_get_channel_user_id(SystemConfigService.instance.getBindPhoneUrl(), channelUserId);
        }

        if (request.channel.equals("cell") && Strings.isNullOrEmpty(request.verificationCode)) {
            Assertion.isTrue(false, RPCErrorType.ErrorBindNoValidDevice, "phone {} must bind {} {}", request.channelUId, request.channel, channelUserId);
        }

        if (request.channel.equals("cell")) {
            List<DouyinUserSms> list = AccountService.instance.findDouyinUserSmsList(channelUserId);
            boolean exist = false;
            for (DouyinUserSms l : list) {
                if (l.getPhone().equals(channelUserId.trim()) && l.getVertifyCode().equals(request.verificationCode) && l.getExpireTime() >= Time.nowLong()) {
                    exist = true;
                }
            }
            Assertion.isTrue(exist, RPCErrorType.ErrorDataError, "phone {} must use write vertifyCode {} {}", request.channelUId, request.channel, channelUserId);
        }
        RPCDouyinQueryUser.Response resp = new RPCDouyinQueryUser.Response();
        String userId = VerificationCodeConstants.phoneSvr_douyin_mobile_to_user(SystemConfigService.instance.getBindPhoneUrl(), request.channelUId);
        Assertion.isTrue(StringUtils.isNotEmpty(userId), RPCErrorType.ErrorDataError, "phone num %s not found douyin user", request.channelUId);
        UserAccount account = AccountService.instance.getUserAccount(Long.valueOf(userId));
        Assertion.notNull(account, RPCErrorType.ErrorDataError, "user %d is null", userId);
        ViewUserSimple view = AccountService.instance.createUserView(account);
        view.authKey = account.getAuthKey();
        ServerInfo serverInfo = ServerManager.instance.getServerInfo(view.serverId);
        if (serverInfo.isCNGroup()) {
            view.cnServerId = serverInfo.getCnServerId();
        }
        resp.user = view;
        return resp;
    }



    @RPCMethodAnnotation
    public RPCSSODestroyIos.Response ssoDestroyIos(RequestContext context, RPCSSODestroyIos.Request request) throws Exception {
        DestroyIosService.instance.createLeaveLog(request.destroyUserId);

        UserAccount userAccount = AccountService.instance.getUserAccount(request.destroyUserId);
        userAccount.setName("Commander" + userAccount.getId());
        AccountService.instance.updateAccount(userAccount);

        RPCSSODestroyIos.Response response = new RPCSSODestroyIos.Response();
        response.destroyUserId = request.destroyUserId;
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOInviteByUser.Response ssoInviteByUser(RequestContext context, RPCSSOInviteByUser.Request request) {
        RPCSSOInviteByUser.Response response = new RPCSSOInviteByUser.Response();
        boolean isPaidUser = AccountService.instance.isPaidUser(request.userId);
        if (isPaidUser) {
            return response;
        }
        Long inviteByUserId = AccountService.instance.fromInvitationCode(request.inviteCode);
        if (inviteByUserId != null && inviteByUserId != request.userId) {
            boolean isPaidInviteByUser = AccountService.instance.isPaidUser(inviteByUserId);
            if (isPaidInviteByUser) {
                UserAccount userAccount = AccountService.instance.getUserAccount(inviteByUserId);
                response.serverId = userAccount.getServerId();
                response.inviteByUserId = userAccount.getId();
            }
        }
        return response;
    }
}
