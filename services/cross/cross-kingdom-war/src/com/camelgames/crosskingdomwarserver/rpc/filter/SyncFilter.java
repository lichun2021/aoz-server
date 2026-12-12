package com.camelgames.crosskingdomwarserver.rpc.filter;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.Constants;
import com.camelgames.crosskingdomwarserver.rpc.RPCFilter;
import com.camelgames.crosskingdomwarserver.rpc.RequestContext;
import com.camelgames.crosskingdomwarserver.world.WorldServerManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;

public class SyncFilter implements RPCFilter {

    @Override
    public void before(RequestContext context) {
        if (context.getCurrentRequest() instanceof CrossRequestMessage) {
            if (context.getHttpRequest() != null) {
                String servletPath = context.getHttpRequest().getServletPath();
                if ((StringUtils.equals(servletPath, Constants.http_request_uri_prefix) || StringUtils.equals(servletPath, Constants.http_test_uri_prefix)) && ConstantConfig.is_allow_test_api) {
                    return;
                }
            }

            CrossRequestMessage requqestMessage = (CrossRequestMessage) context.getCurrentRequest();
            WorldServerManager.instance.setOnline(requqestMessage.fromServerId, context.getIoSession());
        } else {
            RequestMessage msg = context.getCurrentRequest();
            Assertion.isTrue(false, "error request:%s", msg == null ? "null" : msg.toString());
        }
    }

    @Override
    public void after(RequestContext context) {

    }

}
