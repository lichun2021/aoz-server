package com.camelgames.doomsdayserver.rpc.filter;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.Constants;
import com.camelgames.doomsdayserver.ServerProtocol;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCLogin;
import com.camelgames.doomsdayserver.rpc.RPCFilter;
import com.camelgames.doomsdayserver.rpc.RPCToken;
import com.camelgames.doomsdayserver.rpc.RPCTokenManager;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SSOService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewWhiteList;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.MathUtils;

public class TokenFilter implements RPCFilter {

    private RPCTokenManager tokenManager;

    public RPCTokenManager getTokenManager() {
        return tokenManager;
    }

    public void setTokenManager(RPCTokenManager tokenManager) {
        this.tokenManager = tokenManager;
    }

    @Override
    public void before(RequestContext context) {
        if (context.getHttpRequest() != null) {
            String servletPath = context.getHttpRequest().getServletPath();
            if ((StringUtils.equals(servletPath, Constants.http_test_uri_prefix) || StringUtils.equals(servletPath, Constants.stream_test_uri_prefix))) {
                return;
            }
        }

        if (context.getCurrentRequest() instanceof ForwardableRequestMessage) {
            if (((ForwardableRequestMessage) context.getCurrentRequest()).isForwardRequest()) {
                return;
            }
        }

        if (context.getCrossForwardRequest() != null) {
            if (!GSService.instance.serverIsValid(ConstantConfig.server_id)) {
                throw RPCExceptions.error(RPCErrorType.ErrorCloseServer);
            }
            return;
        }
        String tokenId = context.getCurrentRequest().commonRequest.token;
        if (!StringUtils.isEmpty(tokenId)) {
            if (context.getCurrentRequest() instanceof RPCLogin.Request) {
                RPCLogin.Request request = (RPCLogin.Request) context.getCurrentRequest();
                if (isResourceUpdate(tokenId, request.channel, request.clientVersion)) {
                    throw RPCExceptions.error(RPCErrorType.ErrorDownloadResource);
                }
            }
        }
        RPCToken token = context.getToken();
        if (token == null && !StringUtils.isEmpty(tokenId)) {
            token = tokenManager.getToken(tokenId);
            context.setToken(token);
        }
        if (token != null) {
            if (!token.hasProperty(ServerProtocol.key)) {
                throw RPCExceptions.error(RPCErrorType.ErrorTokenInvalid);
            }

            long uid = MathUtils.parseLong(token.getProperty(ServerProtocol.key));
            if (!WorldUserManager.getInstance().isLocalUser(uid)) {
                throw RPCExceptions.error(RPCErrorType.ErrorTokenInvalid);
            }
            UserInfo uInfo = AccountService.instance.getUserInfo(uid);
            if (uInfo != null) {
                if (isResourceUpdate(tokenId, uInfo.getLoginChannel(), uInfo.getClientVersion())) {
                    if (context.getIoSession() != null) {
                        context.getIoSession().removeAttribute("token");
                    }
                    tokenManager.removeToken(tokenId);
                    throw RPCExceptions.error(RPCErrorType.ErrorDownloadResource);
                }
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorTokenInvalid);
            }
            if (!GSService.instance.serverIsValid(ConstantConfig.server_id)) {
                String ip = AccountExtService.instance.getUserIp(uInfo.getId());
                ViewWhiteList white = SSOService.instance.getWhitList(uInfo, ip);
                if (white == null || white.status != GSService.instance.getServerStatus(ConstantConfig.server_id)) {
                    LoggerService.debug("refuse by white list: id={} name={} deviceId={} ip={}", uInfo != null ? uInfo.getId() : "", uInfo != null ? uInfo.getName() : "", uInfo != null ? uInfo
                            .getDeviceId() : "", ip);
                    throw RPCExceptions.error(RPCErrorType.ErrorCloseServer);
                }
                LoggerService.debug("pass by white list: id={} name={} deviceId={} ip={}", uInfo != null ? uInfo.getId() : "", uInfo != null ? uInfo.getName() : "", uInfo != null ? uInfo
                        .getDeviceId() : "", ip);
            }
            Assertion.isTrue(!BanService.instance.isBanUserId(uInfo.getId()) || BanService.instance.isIgnoreAction(context.getCurrentRequest().getAction()), RPCErrorType.ErrorBanUser,
                    "user %d is ban ", uInfo != null ? uInfo.getId() : "");
        }
        if (context.getRpcMethod().isNeedAuth()) {
            if (context.getRpcMethod().isInternal() && StringUtils.equals(context.getRpcMethod().getInternalToken(), tokenId)) {
                return;
            }
            if (token == null) {
                throw RPCExceptions.error(RPCErrorType.ErrorTokenInvalid);
            } else {
                // 检查token的有效性
                long uid = MathUtils.parseLong(token.getProperty(ServerProtocol.key));
                UserInfo uInfo = AccountService.instance.getUserInfo(uid);
                if (uInfo == null) {
                    tokenManager.removeToken(tokenId);
                    throw RPCExceptions.error(RPCErrorType.ErrorTokenInvalid, "token uid invalid " + token);
                } else if (StringUtils.isEmpty(uInfo.getToken())) {
                    uInfo.setToken(tokenId);
                    AccountService.instance.update(uInfo);
                } else if (!uInfo.getToken().equalsIgnoreCase(tokenId)) {
                    tokenManager.removeToken(tokenId);
                    throw RPCExceptions.error(RPCErrorType.ErrorTokenInvalid, "token is multi userToken:" + uInfo.getToken() + ",clientToken:" + tokenId);
                }
            }
        }
    }

    private boolean isResourceUpdate(String token, String channe, String clientVersion) {
        if (token != null && token.length() > 36) {
            int version = Integer.parseInt(token.substring(36, token.length()));
            int currentVersion = SSOService.instance.getBundleVersion(channe, clientVersion);
            if (currentVersion >= 0 && version != currentVersion) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void after(RequestContext context) {

    }

}
