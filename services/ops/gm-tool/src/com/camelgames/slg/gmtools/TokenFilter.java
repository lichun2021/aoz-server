package com.camelgames.slg.gmtools;

import java.io.Serializable;
import java.util.HashMap;

import com.camelgames.api.RPCError;
import com.camelgames.api.RPCFilter;
import com.camelgames.api.RPCToken;
import com.camelgames.api.RPCTokenManager;
import com.camelgames.storage.Context;
import com.camelgames.tools.ApplicationBeanFactory;

public class TokenFilter implements RPCFilter {

    public void before(Context context) {
        RequestContext requestContext = (RequestContext) context;
        if (!requestContext.getRpcMethod().isNeedAuth()  && !requestContext.getRequestParameters().containsKey("token")) {
            return;
        }
        String tokenId = (String) requestContext.getRequestParameters().get("token");
        if (tokenId == null) {
            throw new RPCError(Constants.error_need_login);
        }

        RPCTokenManager rpcTokeManager = (RPCTokenManager) ApplicationBeanFactory.getBean("tokenManager");
        RPCToken token = requestContext.getToken();
        if (token == null) {
            //  token = rpcTokeManager.createToken(tokenId, new HashMap<String,Serializable>());
            token = rpcTokeManager.getToken(tokenId);// token = rpcTokeManager.getToken(tokenId);
             requestContext.setToken(token);
        }
        if (token == null) {
            throw new RPCError(Constants.error_need_login);
        }
    }

    public void after(Context context) {

    }

}
