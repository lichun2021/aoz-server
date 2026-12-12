package com.camelgames.alliancebattleserver.rpc.filter;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.Constants;
import com.camelgames.alliancebattleserver.messagepack.messages.rpc.RPCAlliBattleHeartBeat;
import com.camelgames.alliancebattleserver.messagepack.messages.rpc.RPCCrossServerHeartBeat;
import com.camelgames.alliancebattleserver.rpc.RPCFilter;
import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.world.WorldServerManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherEnterAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherSyncAlliBattle;
import com.camelgames.rpc.RPCAction;

public class SyncFilter implements RPCFilter {

    @Override
    public void before(RequestContext context) {
        if (context.getCurrentRequest() instanceof RPCCrossServerHeartBeat.Request) {
            return;
        }

        if (context.getCurrentRequest() instanceof AlliBattleRequestMessage) {
            if (context.getHttpRequest() != null) {
                String servletPath = context.getHttpRequest().getServletPath();
                if ((StringUtils.equals(servletPath, Constants.http_request_uri_prefix) || StringUtils.equals(servletPath, Constants.http_test_uri_prefix)) && ConstantConfig.is_allow_test_api) {
                    return;
                }

            }

            if (context.getCurrentRequest() instanceof RPCAlliBattleHeartBeat.Request) {
                return;
            }

            AlliBattleRequestMessage requqestMessage = (AlliBattleRequestMessage) context.getCurrentRequest();
            if (isWacherAction(context.getCurrentRequest().getAction())) {
                long watchWarId = getWatchWarId(context.getCurrentRequest());
                WorldServerManager.instance.setOnline(requqestMessage.fromServerId, context.getIoSession());
                context.setCurrentWatcher(requqestMessage.userId);
                context.setCurrentServer(requqestMessage.fromServerId);
                context.setCurrentWarId(watchWarId);
            } else {
                WorldServerManager.instance.setOnline(requqestMessage.fromServerId, context.getIoSession());
                if (requqestMessage.userId != null) {
                    long userId = requqestMessage.userId;
                    context.setCurrentUser(userId);
                }
            }
        } else {
            RequestMessage msg = context.getCurrentRequest();
            Assertion.isTrue(false, "error request:%s", msg == null ? "null" : msg.toString());
        }

    }

    private long getWatchWarId(RequestMessage currentRequest) {
        if (currentRequest instanceof RPCWatcherEnterAlliBattle.Request) {
            return ((RPCWatcherEnterAlliBattle.Request) currentRequest).warId;
        } else if (currentRequest instanceof RPCWatcherSyncAlliBattle.Request) {
            Assertion.notNull(((RPCWatcherSyncAlliBattle.Request) currentRequest).warId, "warId is null");
            return ((RPCWatcherSyncAlliBattle.Request) currentRequest).warId;
        } else {
            return 0;
        }
    }

    private boolean isWacherAction(int action) {
        return action == RPCAction.watcherEnterAlliBattle.id() || action == RPCAction.watcherSyncAlliBattle.id();
    }

    @Override
    public void after(RequestContext context) {
        // TODO Auto-generated method stub

    }

}
