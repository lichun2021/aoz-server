package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.bean.BundleConfig;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserBindChannel;
import com.camelgames.doomsdayserver.bean.UserBindPhone;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserIdfa;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCLogin;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.messages.internalrpc.RPCSSOAuthenticate;
import com.camelgames.messages.internalrpc.RPCSSOBindChannel;
import com.camelgames.messages.internalrpc.RPCSSOChangeServerKingInfo;
import com.camelgames.messages.internalrpc.RPCSSOCheckServer;
import com.camelgames.messages.internalrpc.RPCSSOCreateAlliance;
import com.camelgames.messages.internalrpc.RPCSSOCreateNewUser;
import com.camelgames.messages.internalrpc.RPCSSOFindAllianceServerInfo;
import com.camelgames.messages.internalrpc.RPCSSOFindUserServerInfo;
import com.camelgames.messages.internalrpc.RPCSSOGetAdjacentServerIds;
import com.camelgames.messages.internalrpc.RPCSSOGetAppsiToken;
import com.camelgames.messages.internalrpc.RPCSSOGetAuthKey;
import com.camelgames.messages.internalrpc.RPCSSOGetRecommendServer;
import com.camelgames.messages.internalrpc.RPCSSOGetServerInfo;
import com.camelgames.messages.internalrpc.RPCSSOGetUserCountByDevice;
import com.camelgames.messages.internalrpc.RPCSSOGetUserInfo;
import com.camelgames.messages.internalrpc.RPCSSOReviewPop;
import com.camelgames.messages.internalrpc.RPCSSOSearchUser;
import com.camelgames.messages.internalrpc.RPCSSOSetUserName;
import com.camelgames.messages.internalrpc.RPCSSOTransferServer;
import com.camelgames.messages.internalrpc.RPCSSOUnBindChannel;
import com.camelgames.messages.internalrpc.RPCSSOUpdateAccount;
import com.camelgames.messages.internalrpc.RPCSSOUpdateReviewPop;
import com.camelgames.messages.view.ViewBindChannel;
import com.camelgames.messages.view.ViewBundleConfig;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.messages.view.ViewWhiteList;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.ServerUtility;
import com.google.common.base.Strings;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class SSOService {
    public static SSOService instance;

    public SSOService() {
        instance = this;
    }

    private List<ViewWhiteList> whiteList = new ArrayList<ViewWhiteList>();

    private List<BundleConfig> bundleList = new ArrayList<BundleConfig>();

    public int maintaimTime = 0;

    private int maintenanceShieldTime = 0;

    private int maintenanceShieldUpdateTime = 0;

    public <T extends BaseResponseMessage> T callSSO(BaseRequestMessage request, Class<T> responseClass) {
        T result = GameUtility.call(ConstantConfig.sso_server_url, request, responseClass);
        return result;
    }

    public UserInfo authenticate(RPCLogin.Request request, String ip, String loginDeviceId, AtomicBoolean newUser, Map<String, Object> statusMap, boolean isCSharpClient) {
        String authKey = request.authKey.trim();
        GameLanguage language = request.language == null ? GameLanguage.en_US : IdEnum.get(GameLanguage.class, request.language);

        RPCSSOAuthenticate.Request authRequest = new RPCSSOAuthenticate.Request();
        authRequest.authKey = authKey;
        authRequest.serverId = ConstantConfig.server_id;
        authRequest.language = language.id();
        if (!Strings.isNullOrEmpty(request.channel)) {
            authRequest.loginChannel = request.channel;
        }

        RPCSSOAuthenticate.Response response = callSSO(authRequest, RPCSSOAuthenticate.Response.class);
        GameStorageManager.getInstance().getMysqlStorageProvider().clearUser(response.user.id);
        UserInfo userInfo = AccountService.instance.getUserInfo(response.user.id);
        boolean update = false;

        if (userInfo == null) {
            Assertion.isFalse(BanService.instance.isBanUserId(response.user.id), RPCErrorType.ErrorBanUser, "user %d is ban ", response.user.id);
            userInfo = AccountService.instance.createUser(response.user.id, response.user.name, language, request.channel, request.countryCode);
            update = true;
            newUser.set(true);
        }
        if (!StringUtils.isEmpty(response.user.ip)) {
            ip = response.user.ip;
        }
        if (!StringUtils.equals(AccountExtService.instance.getUserIp(userInfo.getId()), ip) && !StringUtils.isEmpty(ip)) {
            AccountExtService.instance.updateUserIp(userInfo.getId(), ip);
        }
        if (StringUtils.isNotEmpty(request.channel) && !StringUtils.equals(request.channel, userInfo.getLoginChannel())) {
            userInfo.setLoginChannel(request.channel);
            AccountService.instance.update(userInfo);
        }
        if (StringUtils.isNotEmpty(request.deviceId) && StringUtils.isEmpty(userInfo.getDeviceId())) {
            userInfo.setDeviceId(request.deviceId);
            AccountService.instance.update(userInfo);
        }
        if (StringUtils.isNotEmpty(request.deviceModel)) {
            userInfo.setDeviceModel(request.deviceModel);
            AccountService.instance.update(userInfo);
        }

        if (!StringUtils.equals(userInfo.getName(), response.user.name)) {
            update = true;
        }
        if (StringUtils.isEmpty(userInfo.getCountryCode()) && !StringUtils.isEmpty(request.countryCode)) {
            userInfo.setCountryCode(request.countryCode);
            AccountService.instance.update(userInfo);
            update = true;
        }
        if (response.user.cityLevel != CityService.instance.getCityLevel(userInfo.getId())) {
            update = true;
        }
        UserIcon userIcon = UserIconService.instance.findUserIcon(response.user.id);
        if (userIcon.getSystemIcon() != response.user.icon) {
            update = true;
        }
        if (userIcon.getCustomIcon() != response.user.customIcon) {
            update = true;
        }
        if (userInfo.hasAlliance()) {
            AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(userInfo.getAllianceId());
            if (!StringUtils.equals(allianceInfo.getShortName(), response.user.allianceShortName)) {
                update = true;
            }
        }
        if (!StringUtils.equals(userInfo.getClientVersion(), request.clientVersion)) {
            userInfo.setClientVersion(request.clientVersion);
            update = true;
        }

        if (userInfo.getRegisterIpCountry() == null) {
            userInfo.setRegisterIpCountry(response.user.countryCode);
            update = true;
        }

        if (!StringUtils.equals(userInfo.getIpCountry(), response.user.countryCode)) {
            userInfo.setIpCountry(response.user.countryCode);
            update = true;
        }

        if (update) {
            updateUserAccount(response.user.id);
        }
        if (!StringUtils.isEmpty(response.user.subChannel)) {
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userInfo.getId());
            if (ext != null && !StringUtils.equals(ext.getSubChannel(), response.user.subChannel)) {
                ext.setSubChannel(response.user.subChannel);
                AccountExtService.instance.update(ext);
            }
        }

        if (response.user.bindChannels != null) {
            AccountService.instance.checkBindChannelFromSSOUser(response.user);
        }
        // 检查设备是否可信，新设备N天内默认不可信
        UserDeviceService.instance.checkTrustDevice(userInfo.getId(), response.registerDeviceId, loginDeviceId);
        
        if (response.ssoServerId != null && response.ssoUserId != null) {
            AccountExtService.instance.updateSsoUserServer(userInfo.getId(), response.ssoServerId, response.ssoUserId);
        }

        statusMap.put("inheritStatus", response.inheritStatus == null ? 0 : response.inheritStatus);
        statusMap.put("inheritPi", Strings.isNullOrEmpty(response.inheritPi) ? "" : response.inheritPi);
        if (newUser.get()) {
            String minClientVersion = GlobalConf.instance.getAbtestClientVersion();
            if (!StringUtils.isEmpty(minClientVersion) && ServerUtility.compare(request.clientVersion, minClientVersion) >= 0) {
                int tutorialIndex = 0;
                // 根据包体或者国家地区开启新前期  不会和原AB-test同时配置
                boolean haveCode = SystemConfigService.instance.getNewTutorialCountry().contains(userInfo.getCountryCode());
                boolean haveChan = SystemConfigService.instance.getNewTutorialChannel().contains(userInfo.getLoginChannel());
                boolean newCond = haveCode || haveChan;
                if (newCond) {
                    tutorialIndex = 1;
                }
                // 新增活动库可配置包体走老前期的开关，和system_conf的包体开关互斥
                if (!newCond && ValveManager.instance.getNewTutorialChannel().containsKey(userInfo.getLoginChannel())) {
                    newCond = true;
                    int indexStatus = ValveManager.instance.getNewTutorialChannel().get(userInfo.getLoginChannel());
                    if (indexStatus == 0) {
                        tutorialIndex = 0;
                    } else if (indexStatus == 1) {
                        tutorialIndex = (int) (userInfo.getId() % 2) == 0 ? 0 : 1;
                    } else {
                        tutorialIndex = 1;
                    }
                }
                // 原AB-test（对齐 1.3.673 客户端 ABTestIndex==1 避免 guide301/Uncharted 断档）
                int tutorialIndexStatus = SystemConfigService.instance.getTutorialIndexStatus();
                if (!newCond && tutorialIndexStatus > 0) {
                    if (tutorialIndexStatus == 1) {
                        tutorialIndex = (int) (userInfo.getId() % 2) == 0 ? 0 : 1;
                    } else {
                        tutorialIndex = 1;
                    }
                }
                UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userInfo.getId());
                if (ext != null) {
                    ext.setTutorialIndex(tutorialIndex);
                    AccountExtService.instance.update(ext);
                }
            }
        }
        UserCityCodeService.instance.checkTrustCity(userInfo.getId(), ip);

        if (response.isDMAAgree != null && response.isDMAAgree == 1 && !userInfo.isAgreeGdpr()) {
            userInfo.setAgreeGdpr(true);
            AccountService.instance.update(userInfo);
        }

        return userInfo;
    }

    public void checkServer() {
        RPCSSOCheckServer.Request request = new RPCSSOCheckServer.Request();
        request.serverId = ConstantConfig.server_id;
        request.url = ConstantConfig.server_url;
        RPCSSOCheckServer.Response response = callSSO(request, RPCSSOCheckServer.Response.class);
        if (!response.ok) {
            throw RPCExceptions.unknow("check server failed");
        }
        updateBundleConfigs(response.bundles);
        GSService.instance.setServers(response.servers);
        this.setWhiteList(response.whiteList);
        maintaimTime = response.errorTime;
        maintenanceShieldTime = response.shieldTime;
        maintenanceShieldUpdateTime = response.shieldTimeLastUpdateTime;
    }

    public void updateBundleConfigs(List<ViewBundleConfig> bundleViews) {
        List<BundleConfig> newBundles = new ArrayList<BundleConfig>();
        if (bundleViews != null && bundleViews.size() > 0) {
            for (ViewBundleConfig conf : bundleViews) {
                BundleConfig bundleConfig = new BundleConfig();
                bundleConfig.fromMessage(conf);
                newBundles.add(bundleConfig);
            }
        }
        if (newBundles.size() > 0) {
            bundleList = newBundles;
        }
        LoggerService.debug("load from sso the resource size = " + newBundles.size());
    }

    public void updateUserAccount(long userId) {
        try {
            RPCSSOUpdateAccount.Request request = new RPCSSOUpdateAccount.Request();
            request.user = ViewService.instance.createSimplestUserInfoView(userId);
            UserInfo userInfo = AccountService.instance.getUserInfo(userId);
            request.user.countryCode = userInfo.getCountryCode();
            request.user.cityLevel = CityService.instance.getCityLevel(userId);
            callSSO(request, null);
        } catch (Exception e) {
            LoggerService.error("update user " + userId + " to sso failed ", e);
        }
    }

    public boolean setUserName(long userId, String newName) {
        boolean success = true;
        try {
            RPCSSOSetUserName.Request request = new RPCSSOSetUserName.Request();
            request.userId = userId;
            request.name = newName;
            callSSO(request, null);
        } catch (Exception exp) {
            success = false;
            if (exp instanceof RPCError) {
                RPCError rpcError = (RPCError) exp;
                if (rpcError.getCode() == RPCErrorType.ErrorHttpReturnError.id()) {
                    LoggerService.error(exp.getMessage(), exp);
                } else {
                    LoggerService.debug("set user name error! user={} , newName={}, sso error code={}", userId, newName, rpcError.getCode());
                }
            } else {
                LoggerService.error(exp.getMessage(), exp);
            }
        }
        return success;
    }

    public List<ViewUserSimple> searchUser(String keyword, int startNum) {
        RPCSSOSearchUser.Request request = new RPCSSOSearchUser.Request();
        request.searchKey = keyword;
        request.startNum = startNum;
        RPCSSOSearchUser.Response response = callSSO(request, RPCSSOSearchUser.Response.class);
        return response.userList;
    }

    public ViewServerInfo findUserServer(long userId) {
        RPCSSOFindUserServerInfo.Request request = new RPCSSOFindUserServerInfo.Request();
        request.userId = userId;
        RPCSSOFindUserServerInfo.Response response = callSSO(request, RPCSSOFindUserServerInfo.Response.class);
        return response.serverInfo;
    }

    public ViewServerInfo findAllianceServer(long allianceId) {
        RPCSSOFindAllianceServerInfo.Request request = new RPCSSOFindAllianceServerInfo.Request();
        request.allianceId = allianceId;
        RPCSSOFindAllianceServerInfo.Response response = callSSO(request, RPCSSOFindAllianceServerInfo.Response.class);
        return response.serverInfo;
    }

    public ViewServerInfo findServer(int serverId) {
        RPCSSOGetServerInfo.Request request = new RPCSSOGetServerInfo.Request();
        request.serverId = serverId;
        RPCSSOGetServerInfo.Response response = callSSO(request, RPCSSOGetServerInfo.Response.class);
        return response.serverInfo;
    }

    public List<Integer> getAdjacentServerIds(int serverId, int count) {
        RPCSSOGetAdjacentServerIds.Request request = new RPCSSOGetAdjacentServerIds.Request();
        request.serverId = serverId;
        request.count = count;
        RPCSSOGetAdjacentServerIds.Response response = callSSO(request, RPCSSOGetAdjacentServerIds.Response.class);
        return response.serverIds;
    }

    public RPCSSOGetUserInfo.Response getUserInfo(List<Long> userIds) {
        RPCSSOGetUserInfo.Request request = new RPCSSOGetUserInfo.Request();
        request.ids = new ArrayList<Long>();
        for (long userId : userIds) {
            request.ids.add(userId);
        }
        RPCSSOGetUserInfo.Response response = callSSO(request, RPCSSOGetUserInfo.Response.class);
        return response;
    }

    public long createAlliance(String shortName) {
        RPCSSOCreateAlliance.Request request = new RPCSSOCreateAlliance.Request();
        request.allianceShortName = shortName;
        request.serverId = ConstantConfig.server_id;
        RPCSSOCreateAlliance.Response response = callSSO(request, RPCSSOCreateAlliance.Response.class);
        return response.allianceId;
    }

    public String getUserAppsiToken(long userId, String channel) {
        RPCSSOGetAppsiToken.Request request = new RPCSSOGetAppsiToken.Request();
        request.userId = userId;
        request.channel = channel;
        RPCSSOGetAppsiToken.Response response = callSSO(request, RPCSSOGetAppsiToken.Response.class);
        return response.idToken;
    }

    public void bindChannel(UserInfo userInfo, String channel, String channelUserId) {
        Assertion.isTrue(!StringUtils.isEmpty(channel) && !StringUtils.isEmpty(channelUserId),
                "bind failed!channel or channleId is null! channel=%s, channelId=%s", channel, channelUserId);

        RPCSSOBindChannel.Request request = new RPCSSOBindChannel.Request();
        request.channel = channel;
        request.channelUId = channelUserId;
        request.userId = userInfo.getId();
        List<UserBindChannel> bindList = AccountService.instance.getBindChannel(userInfo.getId());
        for (UserBindChannel bindChannel : bindList) {
            Assertion.isFalse(StringUtils.equalsIgnoreCase(bindChannel.getChannel(), request.channel), RPCErrorType.ErrorChannelUserIsBind,
                    "bind failed is binded %d %s %s", userInfo.getId(), channel, channelUserId);
        }
        List<UserBindChannel> userBinds = AccountService.instance.getBindChannelUser(channel, channelUserId);
        if (userBinds.size() > 1) {
            AccountService.instance.checkBindChannelByChannels(userBinds);
            userBinds = AccountService.instance.getBindChannelUser(channel, channelUserId);
        }
        Assertion.isTrue(userBinds.size() < 2, RPCErrorType.ErrorTooManyChannelBind, "too many channel bind %d %s %s", userInfo.getId(), channel,
                channelUserId);

        RPCSSOBindChannel.Response response = callSSO(request, RPCSSOBindChannel.Response.class);
        Assertion.isTrue(response.success, RPCErrorType.ErrorDataError, "bind failed %d %s %s", userInfo.getId(), channel, channelUserId);
        LoggerService.debug("bindchannel from sso user=" + userInfo.getId() + " ch=" + channel + " result:" + response.toString());
        AccountService.instance.bindChannel(userInfo, channel, channelUserId);
//        AccountExtService.instance.tryToSendBindChannelReward(AccountExtService.instance.findUserInfoExt(userInfo.getId()));
        AccountExtService.instance.tryToSendBindChannelReward(AccountExtService.instance.findUserInfoExt(userInfo.getId()), channel);
        
        CommonResponse.getUpdate(userInfo.getId()).userInfo = ViewService.instance.createUserInfoView(userInfo.getId());
    }

    public void unBindChannel(UserInfo userInfo, String channel) {
        // 手机渠道解绑要清空绑定
        if (BindPhoneService.instance.isPhoneChannel(channel)) {
            UserBindPhone bindPhone = BindPhoneService.instance.getOrCreateUserBindPhone(userInfo.getId());
            bindPhone.clearBindDeviceId();
            bindPhone.clearVerfiedPhone();
            BindPhoneService.instance.update(bindPhone);
        }

        RPCSSOUnBindChannel.Request request = new RPCSSOUnBindChannel.Request();
        request.userId = userInfo.getId();
        request.channelName = channel;
        RPCSSOBindChannel.Response response = callSSO(request, RPCSSOBindChannel.Response.class);
        Assertion.notNull(response, "unbind channel error,call sso result is null,user %d", request.userId);
        boolean isRemove = true;
        LoggerService.debug("unbindchannel from sso user=" + userInfo.getId() + " ch=" + channel + " result:" + response.toString());
        if (response.user.bindChannels != null) {
            for (ViewBindChannel bindChannel : response.user.bindChannels) {
                if (StringUtils.equals(bindChannel.channel, channel)) {
                    isRemove = false;
                    break;
                }
            }
        }
        if (isRemove) {
            AccountService.instance.unbindChannel(userInfo, channel);
        }
    }

    public RPCSSOGetAuthKey.Response getUserAuthKey(long userId, String channel, String channelUserId, Integer serverId, String channelAppId, List<String> oldChannelAppIds) {
        Assertion.isFalse(StringUtils.isEmpty(channel) && StringUtils.isEmpty(channelUserId), RPCErrorType.ErrorChannelUserNotBind, "channel user is not bind channel %s chUId %s", channel,
                channelUserId);
        RPCSSOGetAuthKey.Request request = new RPCSSOGetAuthKey.Request();
        request.channel = channel;
        request.channelUId = channelUserId;
        request.serverId = serverId;
        request.userId = userId;
        request.channelAppId = channelAppId;
        request.oldChannelAppIds = oldChannelAppIds;
        RPCSSOGetAuthKey.Response response = callSSO(request, RPCSSOGetAuthKey.Response.class);
        Assertion.notNull(response, "get user auth key error,call sso result is null,channel =%s channelUId = %", channel, channelUserId);
        return response;
    }

    public void transferServer(long userId, int serverId, String ip) {
        RPCSSOTransferServer.Request request = new RPCSSOTransferServer.Request();
        request.fromServerId = ConstantConfig.server_id;
        request.toServerId = serverId;
        request.userId = userId;
        request.ip = ip;
        RPCSSOTransferServer.Response response = callSSO(request, RPCSSOTransferServer.Response.class);
        Assertion.notNull(response, "transfer user failed, user {} server {}", userId, serverId);
        Assertion.isTrue(response.success, "call sso to transfer user failed, user {} server {}", userId, serverId);
    }

    public int getBundleVersion(String channel, String version) {
        if (channel == null) {
            return -1;
        }
        BundleConfig bundleConfig = BundleConfig.getBundleConfig(bundleList, channel, version, ConstantConfig.server_id);
        if (bundleConfig == null) {
            bundleConfig = BundleConfig.getBundleConfig(bundleList, channel, version);
        }
        if (bundleConfig == null) {
            return -1;
        } else {
            return bundleConfig.getBundleVersion();
        }
    }

    public RPCSSOCreateNewUser.Response createNewUser(long userId, Integer chooseServerId, int inheritStatus, String inheritPi) {
        RPCSSOCreateNewUser.Request request = new RPCSSOCreateNewUser.Request();
        request.userId = userId;
        request.chooseServerId = chooseServerId;
        request.inheritStatus = inheritStatus;
        request.inheritPi = inheritPi;
        RPCSSOCreateNewUser.Response response = callSSO(request, RPCSSOCreateNewUser.Response.class);
        Assertion.notNull(response, "create new user  error,call sso result is null,user =%s", userId);
        Assertion.isTrue(response.success, IdEnum.get(RPCErrorType.class, response.error), "create new user  error,call sso result failed,user =%s", userId);
        return response;
    }

    public boolean changeServerKing(int serverId, String kingName, String kingdomName, Integer flagIcon, Integer kingdomIcon, Boolean queen, Integer occupiedServer) {
        RPCSSOChangeServerKingInfo.Request request = new RPCSSOChangeServerKingInfo.Request();
        request.serverId = serverId;
        request.kingName = kingName;
        request.kingdomName = kingdomName;
        request.flagIcon = flagIcon;
        request.kingdomIcon = kingdomIcon;
        request.kingdomQueen = queen;
        request.occupiedServer = occupiedServer;
        try {
            RPCSSOChangeServerKingInfo.Response response = callSSO(request, RPCSSOChangeServerKingInfo.Response.class);
            Assertion.notNull(response, "change sso server king info error,call sso result is null,user =%s", serverId);
            if (response.serverInfo != null && response.serverInfo.serverId == serverId) {
                GSService.instance.updateServer(response.serverInfo);
                return true;
            }
        } catch (Exception e) {
            LoggerService.error("change sso server king info error:", e);
        }
        return false;
    }

    /******
     * 白名单处理
     * 
     ********/

    public List<ViewWhiteList> getWhiteList() {
        return whiteList;
    }

    public void setWhiteList(List<ViewWhiteList> whiteList) {
        if (whiteList != null) {
            this.whiteList = whiteList;
        }
    }

    public ViewWhiteList getViewWhiteList(long userId, String userName, String deviceId, String ip) {
        for (ViewWhiteList whiteUser : whiteList) {
            if (userId > 0 && whiteUser.userId > 0 && userId == whiteUser.userId) {
                return whiteUser;
            }
            if (!StringUtils.isEmpty(userName) && !StringUtils.isEmpty(whiteUser.name) && StringUtils.equals(userName, whiteUser.name)) {
                return whiteUser;
            }
            if (!StringUtils.isEmpty(deviceId) && !StringUtils.isEmpty(whiteUser.deviceId) && StringUtils.equals(deviceId, whiteUser.deviceId)) {
                return whiteUser;
            }
            if (!StringUtils.isEmpty(ip) && !StringUtils.isEmpty(whiteUser.ip) && StringUtils.equals(ip, whiteUser.ip)) {
                return whiteUser;
            }
        }
        return null;
    }

    public ViewWhiteList getWhitList(String deviceId, String ip) {
        return getViewWhiteList(0, null, deviceId, ip);
    }

    public ViewWhiteList getWhitList(UserInfo account) {
        return getViewWhiteList(account.getId(), account.getName(), account.getDeviceId(), null);
    }

    public ViewWhiteList getWhitList(UserInfo account, String ip) {
        return getViewWhiteList(account.getId(), account.getName(), account.getDeviceId(), ip);
    }

    /**
     * 弹板评分机制
     */
    public boolean isReviewPop(long userId) {
        try {
            RPCSSOReviewPop.Request request = new RPCSSOReviewPop.Request();
            request.userId = userId;

            RPCSSOReviewPop.Response response = callSSO(request, RPCSSOReviewPop.Response.class);
            return response.reviewPop;
        } catch (Exception e) {
            LoggerService.error("call sso review pop error", e);
        }
        return true;
    }

    public void updateReviewPop(long userId) {
        try {
            RPCSSOUpdateReviewPop.Request request = new RPCSSOUpdateReviewPop.Request();
            request.userId = userId;

            callSSO(request, null);
        } catch (Exception e) {
            LoggerService.error("call sso update review pop error", e);
        }
    }

    public int getMaintenanceShieldTime() {
        return maintenanceShieldTime;
    }

    public int getMaintenanceShieldUpdateTime() {
        return maintenanceShieldUpdateTime;
    }

    public int getUserCountByDeviceId(String deviceId) {
        RPCSSOGetUserCountByDevice.Request request = new RPCSSOGetUserCountByDevice.Request();
        request.deviceId = deviceId;
        RPCSSOGetUserCountByDevice.Response response = callSSO(request, RPCSSOGetUserCountByDevice.Response.class);
        return response.count;
    }

    public void bindIdfa(long userId, String idfa, String googleId) {
        UserIdfa userIdfa = AccountService.instance.getUserIdfa(userId);
        if (userIdfa == null) {
            AccountService.instance.createUserIdfa(userId, idfa, googleId);
        } else if (StringUtils.isNotBlank(googleId) && !StringUtils.equals(userIdfa.getGoogleId(), googleId)) {
            userIdfa.setGoogleId(googleId);
            AccountService.instance.updateIdfa(userIdfa);
        }
    }
    
    public RPCSSOGetRecommendServer.Response getRecommendServer(long userId) {
        RPCSSOGetRecommendServer.Request request = new RPCSSOGetRecommendServer.Request();
        request.userId = userId;
        RPCSSOGetRecommendServer.Response response = callSSO(request, RPCSSOGetRecommendServer.Response.class);
        Assertion.notNull(response, "sso get recommend server error,call sso result is null,user =%s", userId);
        Assertion.isTrue(response.success, IdEnum.get(RPCErrorType.class, response.error), "sso get recommend server error,call sso result failed,user =%s", userId);
        return response;
    }
}
