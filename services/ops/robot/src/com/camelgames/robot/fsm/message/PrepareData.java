package com.camelgames.robot.fsm.message;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.robot.fsm.UserLogin;
import com.camelgames.robot.player.PlayerInfo;
import com.camelgames.robot.util.DBTool;
import com.camelgames.robot.util.PlayerStrategy;
import com.camelgames.robot.util.ServerUrl;
import com.camelgames.rpc.RPCAction;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.ImmutableMap;

import java.util.Map;
import java.util.UUID;

public class PrepareData {

    private final long userId;

    public PrepareData(long userId) {
        this.userId = userId;
    }

    public void begin(UserLogin userLogin, PlayerInfo playerInfo) {
        PlayerStrategy strategy = new PlayerStrategy(this.userId);
        String sql = "SELECT auth_key FROM doomsday_sso.user_account WHERE id = " + strategy.playerId;
        String authKey = (String) DBTool.getDBTool(DBTool.SSO).getJdbcTemplate().queryForList(sql).stream()
                .map(l -> ((Map) l).get("auth_key").toString())
                .findAny()
                .get();
        Map<Object, Object> data = ImmutableMap.<Object, Object>builder()
                .put("ch", "camel_google_dev")
                .put("dev_id", UUID.randomUUID().toString())
                .put("au_k", authKey).put("v", "3.0.27").build();
        String jsonStr = GameUtility.sendGet(ServerUrl.getUrlPrefix(ServerUrl.SSO) + RPCAction.ssoGetServerList.name(), data);
        Map jsonMap = JsonUtils.fromStringToMap(jsonStr);
        String serverUrl = (String) jsonMap.get("s_url");
        String au_k = (String) jsonMap.get("au_k");
        System.out.println(" serverUrl=" + serverUrl + " auth_key=" + au_k);
        strategy.serverUrl = serverUrl;
        strategy.authKey = au_k;
        playerInfo.setStrategy(strategy);
        // userLogin.getSender().tell(new RegisterPlayer(strategy), userLogin.getSelf());
    }
}
