package com.camelgames.robot.fsm.message;

import com.camelgames.robot.fsm.UserLogin;
import com.camelgames.robot.player.PlayerInfo;
import com.camelgames.robot.util.DBTool;

public class ConnectSSO {

    public ConnectSSO() {
    }

    public void connect(UserLogin userLogin, PlayerInfo player) {
        int code = DBTool.getDBTool(DBTool.SSO).executeUpdate("update ip_count set ip='192.160.29.18', ip_country_code='US' where user_id=" + player.getStrategy().playerId, new Object[] {});
        System.out.println("ssoGetServerList auth_key=" + player.getStrategy().authKey + " server_url=" + player.getStrategy().serverUrl + ", code = " + code);
    }
}
