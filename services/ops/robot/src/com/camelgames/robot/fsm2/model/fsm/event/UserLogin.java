package com.camelgames.robot.fsm2.model.fsm.event;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCLogin;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.util.ServerUrl;
import com.camelgames.rpc.RPCAction;
import com.camelgames.tools.JsonUtils;

import java.util.ArrayList;
import java.util.Map;

public class UserLogin extends UserCommand {

    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData data) {
        // 登录单点
        String url = isLocal() ? ServerUrl.getUrlPrefix(ServerUrl.LOCAL_SSO) : ServerUrl.getUrlPrefix(ServerUrl.SSO);
        String jsonStr = GameUtility.sendGet(url + RPCAction.ssoGetServerList.name(), data.getData());
        Map jsonMap = JsonUtils.fromStringToMap(jsonStr);
        String serverUrl = (String) jsonMap.get("s_url");
        String au_k = (String) jsonMap.get("au_k");
        // System.out.println(" serverUrl=" + serverUrl + " auth_key=" + au_k);
        data.setAuthKey2(au_k);
        data.setServerUrl(serverUrl);
        // 创建TCP
        UserData.TCP tcp = new UserData.TCP();
        tcp.createSession(data.getServerUrl(), data.getSelf());
        data.setTcp(tcp);
        // 登录游戏服
        RPCLogin.Request request = new RPCLogin.Request();
        request.authKey = data.getAuthKey2();
        // login.channel = "camel_google_dev";
        request.channel = data.getData().get("ch").toString();
        request.language = GameEnums.GameLanguage.zh_CN.id();
        request.mailIds = new ArrayList<>(0);
        request.clientVersion = "1.3.678";
        request.commonRequest.confVersion = 1;
        request.countryCode = "CN";
        data.getTcp().sendMessage(this, request);
        // RPCGetAllianceInfo.Request request = new RPCGetAllianceInfo.Request();
    }
}
