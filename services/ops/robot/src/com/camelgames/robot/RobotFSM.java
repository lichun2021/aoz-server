package com.camelgames.robot;

import akka.actor.AbstractFSM;
import akka.actor.ActorRef;
import akka.actor.ActorSystem;
import akka.actor.Props;
import com.camelgames.robot.fsm.UserLogin;
import com.camelgames.robot.fsm.message.ConnectSSO;
import com.camelgames.robot.fsm.message.PrepareData;
import com.camelgames.robot.fsm.message.system.Idle;
import com.camelgames.robot.fsm.message.system.LunchSystem;
import com.camelgames.robot.player.PlayerInfo;
import com.camelgames.robot.util.DBTool;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.Map;
import java.util.Set;

public class RobotFSM extends AbstractFSM<RobotFSM.State, RobotFSM.Users> {

    public static Props props() {
        return Props.create(RobotFSM.class, RobotFSM::new);
    }

    public enum State {
        lunch,
        idle
    }

    public static class Users {
        public final Set<ActorRef> users;

        public Users(Set<ActorRef> users) {
            this.users = users;
        }
    }

    // private static final ActorSystem system = ActorSystem.create("robot-fsm-system");

    private RobotFSM() {
        startWith(State.lunch, new Users(Sets.newHashSet()));
        when(State.lunch,
                matchEvent(LunchSystem.class, Users.class, ((command, users) -> {
                    command.init();
                    System.out.println("init db");
                    return goTo(State.idle);
                })));
        when(State.idle,
                matchEvent(Idle.class, Users.class, ((userLogin, users) -> {
                    return stay();
                })));
        initialize();
    }

    public static void main(String[] args) throws Exception {
        DBTool.initDbs();
        ActorSystem system = ActorSystem.create("robot-fsm-system");
        ActorRef robot = system.actorOf(RobotFSM.props(), "robot");
        Map<Long, PlayerInfo> players = Maps.newHashMap();
        // robot.tell(new LunchSystem(), ActorRef.noSender());
        ActorRef user = system.actorOf(UserLogin.props(robot));
        user.tell(new PrepareData(47215646l), user);
        user.tell(new ConnectSSO(), user);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
