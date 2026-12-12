package com.camelgames.crosslabaserver.schedule;

import com.camelgames.crosslabaserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.messages.internalrpc.RPCLabeGetServersFromSsoServer;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

public class SynServerIdFromSsoEvent extends CrossLabaScheduleEvent {

    public SynServerIdFromSsoEvent() {
        super(0);
    }

    @Override
    public void exec() {
        LoggerService.debug(" >>> begin <<< syn server list open from sso, time int now:{}", Time.nowInt());
        RPCLabeGetServersFromSsoServer.Response response = callSSO(new RPCLabeGetServersFromSsoServer.Request(), RPCLabeGetServersFromSsoServer.Response.class);
        if (!response.ok) {
            throw RPCExceptions.unknow("check server failed");
        }
        GSService.instance.setServers(response.servers);
        LoggerService.debug(" >>> Finish <<< syn server list from sso , time int now:{}, server size:{}", Time.nowInt(),
                response.servers != null ? response.servers.size() : 0);
    }

    public <T extends BaseResponseMessage> T callSSO(BaseRequestMessage request, Class<T> responseClass) {
        T result = GameUtility.call(ConstantConfig.sso_server_url, request, responseClass);
        return result;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
