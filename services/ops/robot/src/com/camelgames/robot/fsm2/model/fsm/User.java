package com.camelgames.robot.fsm2.model.fsm;

import akka.actor.AbstractActor;
import akka.actor.ActorRef;
import akka.actor.Props;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.fsm2.model.fsm.event.SysBuildingOperationSender;
import com.camelgames.robot.fsm2.model.fsm.event.UserBuildingOperation;
import com.camelgames.robot.fsm2.model.fsm.event.UserCommand;
import com.camelgames.robot.fsm2.model.fsm.event.UserLogin;
import com.camelgames.robot.fsm2.model.fsm.event.UserRegister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import scala.PartialFunction;
import scala.runtime.BoxedUnit;

/**
 * 对玩家建模，用于模拟玩家在客户端的数据以及玩家对客户端的操作
 */
public class User extends AbstractModelFSM<User.UserState, UserData> {

    public final Logger log = LoggerFactory.getLogger(this.getClass());

    enum UserState {
        idle, loginServer, online
    }

    public static Props props(long id) {
        return Props.create(User.class, id);
    }

    private AbstractActor.ActorContext context;
    private final long id;
    private ActorRef actorRef;

    private User(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public ActorRef getActorRef() {
        return actorRef;
    }

    {
        dsl();
    }

    @Override
    void dsl() {
        startWith(UserState.idle, new UserData());
        when(UserState.idle,
                matchEvent(UserRegister.class, UserData.class, (command, data) -> {
                    command.exec(data);
                    return goTo(UserState.loginServer).using(data).replying(command.reply("UserRegister success. user auth key=" + command.getData().getAuthKey()));
                }));
        when(UserState.loginServer,
                matchEvent(UserLogin.class, UserData.class, (command, data) -> {
                    command.exec(data);
                    return goTo(UserState.online).using(data);
                }));
        when(UserState.online,
                matchEvent(UserCommand.class, UserData.class, (command, data) -> {
                    command.exec(data);
                    // log.info(command.reply("").toString());
                    if (command instanceof UserBuildingOperation) {
                        // 这条命令准备RPC请求, 下一条命令执行升级操作
                        return stay().using(data).replying(((UserBuildingOperation)command).reply("", SysBuildingOperationSender.class));
                    }
                    return stay().using(data);
                }));
    }

    // @Override
    // public PartialFunction<Object, BoxedUnit> receive() {
    //     return super.receive();
    // }
}
