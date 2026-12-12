package com.camelgames.activityserver.api.filter;

import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.activityserver.api.JSONRPCFilter;
import com.camelgames.activityserver.api.JSONRequestContext;
import com.camelgames.activityserver.configs.ErrorConstants;
import com.camelgames.activityserver.GameError;

public class TokenFilter implements JSONRPCFilter {

    @Override
    public void before(JSONRequestContext context) {
        Map params = context.getHttpParams();
        String token = String.valueOf(params.get("token"));
        if (context.getRpcMethod().isNeedAuth()) {
            if (context.getRpcMethod().isInternal() && StringUtils.equals(context.getRpcMethod().getInternalToken(), token)) {
                return;
            } else {
                throw new GameError(ErrorConstants.error_need_login, "token is valid");
            }
        }

    }

    @Override
    public void after(JSONRequestContext context) {

    }

}
