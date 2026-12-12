package com.camelgames.robot;

import akka.actor.typed.ActorRef;
import akka.actor.typed.ActorSystem;
import akka.actor.typed.javadsl.AskPattern;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.robot.msg.Msg;
import com.camelgames.robot.player.PlayerInfo;
import com.camelgames.robot.player.reqmsg.AllianceDonate;
import com.camelgames.robot.player.reqmsg.GracefulLogin;
import com.camelgames.robot.player.rspmsg.QueryPlayerInfoRsp;
import com.camelgames.robot.sys.SystemActor;
import com.camelgames.robot.sys.reqmsg.QueryPlayerRefReq;
import com.camelgames.robot.sys.reqmsg.RegisterPlayer;
import com.camelgames.robot.sys.rspmsg.QueryPlayerRefRsp;
import com.camelgames.robot.util.AllianceStrategy;
import com.camelgames.robot.util.DBTool;
import com.camelgames.robot.util.PlayerStrategy;
import com.camelgames.robot.util.ServerUrl;
import com.camelgames.rpc.RPCAction;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletionStage;

public class RobotMain {

    public static final ActorSystem<Msg> sys = ActorSystem.create(SystemActor.create(), "robot-system");

    public static void main(String[] args) throws Exception {
        DBTool.initDbs();
        ConfigManager.testInit();
        ConfigManager.getInstance().init();

//        List<PlayerStrategy> strategies = new ArrayList<>();
//        strategies.add(new PlayerStrategy(20l));
//        doSSO(strategies);
//        doLogin(strategies);
        List<Long> aids = Lists.newArrayList(554815l, 570196l);
        List<AllianceStrategy> allianceStrategies = new ArrayList<>();
        aids.forEach(aid -> {
            allianceStrategies.add(new AllianceStrategy(aid));
        });
        doAlliance(allianceStrategies);
    }

    public static void doSSO(PlayerStrategy strategy) throws Exception {
        String url = ServerUrl.getUrlPrefix(ServerUrl.SSO);
        String authKey = (String) DBTool.getDBTool(DBTool.SSO).getJdbcTemplate().queryForList("select auth_key from doomsday_sso.user_account where id=" + strategy.playerId)
                .stream().map(l -> ((Map) l).get("auth_key").toString()).findAny().get();
        Map<Object, Object> data = ImmutableMap.<Object, Object> builder()//
                .put("ch", "camel_google_dev") //
                .put("dev_id", UUID.randomUUID().toString())//
                .put("au_k", authKey).put("v", "3.0.27").build();
        String jsonStr = GameUtility.sendGet(url + RPCAction.ssoGetServerList.name(), data);
        Map jsonMap = JsonUtils.fromStringToMap(jsonStr);
        String serverUrl = (String) jsonMap.get("s_url");
        String au_k = (String) jsonMap.get("au_k");
        System.out.println(" serverUrl=" + serverUrl + " auth_key=" + au_k);
        strategy.serverUrl = serverUrl;
        strategy.authKey = au_k;
        sys.tell(new RegisterPlayer(strategy));
    }

    private static void doSSO(List<PlayerStrategy> strategies) throws Exception {
        for (PlayerStrategy strategy : strategies) {
            doSSO(strategy);
            Thread.sleep(500);
        }
    }

    public static void doLogin(PlayerStrategy strategy) throws Exception {
        long useTime = Time.nowLong();
        while (true) {
            Thread.sleep(10);
            ActorRef<Msg> playerRef = getPlayerRef(strategy.playerId);

            CompletionStage<QueryPlayerInfoRsp> loginResult = AskPattern.ask(playerRef, replyTo -> new GracefulLogin(replyTo), Duration.ofSeconds(5), sys.scheduler());
            PlayerInfo playerInfo = loginResult.toCompletableFuture().get().player;
            if (playerInfo.getStrategy().isLogicSucc()) {
                System.out.println(strategy.playerId + " 登录成功, use time=" + (Time.nowLong() - useTime));
                break;
            }
        }
    }

    private static void doLogin(List<PlayerStrategy> strategies) throws Exception {
        for (PlayerStrategy strategy : strategies) {
            doLogin(strategy);
        }
    }

    private static void doAlliance(List<AllianceStrategy> strategies) throws Exception {
        for (AllianceStrategy strategy : strategies) {
            List<Map> allianceMembers =
                    DBTool.getDBTool(DBTool.Game6).getJdbcTemplate().queryForList("select user_id from alliance_member where alliance_id=" + strategy.allianceId);
            List<PlayerStrategy> playerStrategies = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                Map allianceMember = allianceMembers.get(i);
                playerStrategies.add(new PlayerStrategy((Long) allianceMember.get("user_id")));
            }
            strategy.allianceMemberList = playerStrategies;
            strategy.run();
        }
    }

    public static ActorRef<Msg> getPlayerRef(long playerId) throws Exception {
        CompletionStage<QueryPlayerRefRsp> playerRefsResult = AskPattern.ask(sys, replyTo -> new QueryPlayerRefReq(playerId, replyTo), Duration.ofSeconds(3), sys.scheduler());
        return playerRefsResult.toCompletableFuture().get().playerRef;
    }

    public static void doDonate(PlayerStrategy strategy) throws Exception {
        ActorRef<Msg> playerRef = RobotMain.getPlayerRef(strategy.playerId);
        CompletionStage<QueryPlayerInfoRsp> result = AskPattern.ask(playerRef, replyTo -> new AllianceDonate(strategy, replyTo), Duration.ofSeconds(5),
                RobotMain.sys.scheduler());
        PlayerInfo player = result.toCompletableFuture().get().player;
        System.out.println("player " + player.getId() + " donate 请求完成，刷新mojo次数");
        int serverId = player.getServerId();
        String sql = "update user_donate set mojo_times=15 where user_id=" + player.getId() + ";";
        DBTool.getDBTool(DBTool.Game6).executeUpdate(sql, new Object[] {});
    }

}
