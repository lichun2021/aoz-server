package com.camelgames.robot.fsm;

import akka.actor.AbstractFSM;
import akka.actor.ActorRef;
import akka.actor.Props;
import com.camelgames.robot.enums.LoginStat;
import com.camelgames.robot.fsm.message.ConnectSSO;
import com.camelgames.robot.fsm.message.ConnectTCP;
import com.camelgames.robot.fsm.message.InitUserInfo;
import com.camelgames.robot.fsm.message.Login;
import com.camelgames.robot.fsm.message.LoginTcpResponse;
import com.camelgames.robot.fsm.message.PrepareData;
import com.camelgames.robot.player.PlayerInfo;
import com.camelgames.robot.player.UserData;

public class UserLogin extends AbstractFSM<LoginStat, UserData> {

    public static Props props(ActorRef robot) {
        return Props.create(UserLogin.class, () -> new UserLogin(robot));
    }
    // akka fsm state

    // akka fsm state-data
    private enum Uninitialized implements UserData {
        EMPTY
    }

    private final ActorRef robot;

    public UserLogin(ActorRef robot) {
        this.robot = robot;
        DSL();
    }

    // Within the body of the actor a DSL is used for declaring the state machine:
    private void DSL() {
        startWith(LoginStat.PrepareLoginInfo, new PlayerInfo(null, null));
        when(LoginStat.PrepareLoginInfo,
                matchEvent(PrepareData.class, PlayerInfo.class, (prepareData, playerInfo) -> {
                    prepareData.begin(this, playerInfo);
                    return goTo(LoginStat.WaitConnectSSO).using(playerInfo);
                }));
        when(LoginStat.WaitConnectSSO,
                matchEvent(ConnectSSO.class, PlayerInfo.class, (connectSSO, playerInfo) -> {
                    connectSSO.connect(this, playerInfo);
                    return goTo(LoginStat.WaitLogin).using(playerInfo);
                }));
        when(LoginStat.WaitLogin,
                matchEvent(ConnectTCP.class, PlayerInfo.class, (connectTCP, playerInfo) -> {
                    connectTCP.connect(this, playerInfo);
                    return goTo(LoginStat.WaitLoginTcpResponse).using(playerInfo);
                }));
        when(LoginStat.WaitLoginTcpResponse,
                matchEvent(LoginTcpResponse.class, PlayerInfo.class, (connectSSO, playerInfo) -> {

                    return goTo(LoginStat.LoginSuccess);
                }));
        when(LoginStat.LoginSuccess,
                matchEvent(InitUserInfo.class, PlayerInfo.class, (connectSSO, playerInfo) -> {

                    return goTo(LoginStat.Login);
                }));
        when(LoginStat.Login,
                matchEvent(Login.class, PlayerInfo.class, (connectSSO, playerInfo) -> {

                    return stay();
                }));
        initialize();
    }
}
