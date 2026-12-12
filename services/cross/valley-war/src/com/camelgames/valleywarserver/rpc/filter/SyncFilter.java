package com.camelgames.valleywarserver.rpc.filter;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.Constants;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.valleywarserver.messagepack.messages.rpc.RPCCrossServerHeartBeat;
import com.camelgames.valleywarserver.rpc.RPCFilter;
import com.camelgames.valleywarserver.rpc.RequestContext;
import com.camelgames.valleywarserver.world.WorldServerManager;

public class SyncFilter implements RPCFilter {

    @Override
    public void before(RequestContext context) {
        if (context.getCurrentRequest() instanceof RPCCrossServerHeartBeat.Request) {
            RPCCrossServerHeartBeat.Request requqestMessage = (RPCCrossServerHeartBeat.Request) context.getCurrentRequest();
            WorldServerManager.instance.setOnline(requqestMessage.fromServerId, requqestMessage.connectorId, context.getIoSession());
            return;
        }
        if (context.getCurrentRequest() instanceof CrossRequestMessage) {
            if (context.getHttpRequest() != null) {
                String servletPath = context.getHttpRequest().getServletPath();
                if ((StringUtils.equals(servletPath, Constants.http_request_uri_prefix) || StringUtils.equals(servletPath, Constants.http_test_uri_prefix)) && ConstantConfig.is_allow_test_api) {
                    return;
                }
            }
        }else {
            RequestMessage msg = context.getCurrentRequest();
            Assertion.isTrue(false, "error request:%s", msg == null ? "null" : msg.toString());
        }
    }

    @Override
    public void after(RequestContext context) {

    }

}
