package com.camelgames.robot.fsm.message;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCLogin;
import com.camelgames.robot.fsm.UserLogin;
import com.camelgames.robot.player.PlayerInfo;
import com.google.common.collect.Lists;

public class ConnectTCP {

    private final PlayerInfo player;

    public ConnectTCP(PlayerInfo ref) {
        this.player = ref;
    }

    public void connect(UserLogin userLogin, PlayerInfo playerInfo) {
        player.getTcp().createSession();
        RPCLogin.Request login = new RPCLogin.Request();
        login.authKey = player.getStrategy().authKey;
        login.channel = "camel_google_dev";
        login.language = GameEnums.GameLanguage.zh_CN.id();
        login.mailIds = Lists.newArrayList();
        login.commonRequest.confVersion = 1;
        login.countryCode = "CN";
        player.getTcp().sendMessage(null, login);
        player.log("send RPCLogin.Request");
        System.out.println("send RPCLogin.Request");
    }
}
