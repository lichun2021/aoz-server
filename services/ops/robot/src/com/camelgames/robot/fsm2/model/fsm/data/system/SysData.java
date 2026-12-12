package com.camelgames.robot.fsm2.model.fsm.data.system;

import akka.actor.AbstractActor;
import akka.actor.ActorRef;
import akka.pattern.Patterns;
import com.camelgames.robot.fsm2.constant.Constant;
import com.camelgames.robot.fsm2.model.fsm.RobotSystem;
import com.camelgames.robot.fsm2.model.fsm.User;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.fsm2.model.fsm.event.SysCommand;
import com.camelgames.robot.fsm2.model.fsm.event.UserRegister;
import com.camelgames.robot.fsm2.util.DatabaManager;
import com.google.common.collect.Maps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import scala.concurrent.Await;
import scala.concurrent.Future;
import scala.concurrent.duration.Duration;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class SysData {

    private final AbstractActor.ActorContext context;
    Map<Long, ActorRef> users = new ConcurrentHashMap<>();

    private final Logger log;

    private RobotSystem.SysState state = RobotSystem.SysState.idle;

    // 当前正在执行的指令
    public SysCommand command = null;
    private final Map<Long, NextCommand> nextCommand = Maps.newHashMap();

    public class NextCommand {
        private Class clazz = null;
        private boolean isSent = false;

        public NextCommand(Class clazz) {
            this.clazz = clazz;
        }

        public void setSent(boolean sent) {
            isSent = sent;
        }
    }

    // 已回复消息的玩家数量
    private final Map<Long, Integer> userCommRequestCount = Maps.newConcurrentMap();
    private final Map<Long, Integer> userCommResponseCount = Maps.newConcurrentMap();

    public NextCommand getNextCommand(long userId) {
        return nextCommand.get(userId);
    }

    public boolean hasNextCommand() {
        return !nextCommand.isEmpty();
    }

    public void setNextCommand(long userId, Class nextCommand) {
        this.nextCommand.put(userId, new NextCommand(nextCommand));
    }

    public void clearNextCommand() {
        this.nextCommand.clear();
    }

    public void clearCount() {
        this.userCommRequestCount.clear();
        this.userCommResponseCount.clear();
    }

    public void addRequestCount(long userId, int count) {
        this.userCommRequestCount.put(userId, count + this.userCommRequestCount.getOrDefault(userId, Constant.DEFAULT0.id()));
    }

    public void addResponseCount(long userId, int count) {
        this.userCommResponseCount.put(userId, count + this.userCommResponseCount.getOrDefault(userId, Constant.DEFAULT0.id()));
    }

    public boolean isCommandComplete() {
        if (!isAllUserCommandComplete()) {
            return false;
        }
        for (Long userId : this.userCommRequestCount.keySet()) {
            if (!isResponseComplete(userId)) {
                return false;
            }
        }
        return true;
    }

    // 玩家消息已经全部返回
    private boolean isResponseComplete(long userId) {
        return Objects.equals(this.userCommRequestCount.getOrDefault(userId, Constant.DEFAULT0.id()), this.userCommResponseCount.getOrDefault(userId, 0));
    }

    private boolean isAllUserCommandComplete() {
        return this.userCommRequestCount.size() == getUsers().size() && this.userCommResponseCount.size() == getUsers().size();
    }

    public RobotSystem.SysState getState() {
        return state;
    }

    public void setState(RobotSystem.SysState state) {
        this.state = state;
    }

    public Map<Long, ActorRef> getUsers() {
        return users;
    }

    public SysData(AbstractActor.ActorContext context) {
        this.context = context;
        log = LoggerFactory.getLogger(context.getClass());
    }

    public void register(UserData user, boolean isLocal) {
        ActorRef actorRef = context.actorOf(User.props(user.getId()), "fsm_user$" + user.getId());
        users.put(user.getId(), actorRef);
        user.setSysRef(context.self());
        user.setSelf(actorRef);
        UserRegister userRegister = new UserRegister();
        userRegister.setData(user);
        // actorRef.tell(userRegister, getSelf());
        // 方便起见在这里给玩家塞点金条---需要改成批量执行
        String sql01 = "UPDATE `user_info` SET `mojo` = `mojo` + ? WHERE `id` = ? AND `mojo` <= ?";
        int i01 = DatabaManager.getDBTool(user.getServerId(), isLocal).executeUpdate(sql01, new Object[] {5000000, user.getId(), 1000000});
        String sql02 = "UPDATE `user_army` SET `soldier_map` = '33620027,50000,33620005,100000' WHERE `user_id` = ?";
        int i02 = DatabaManager.getDBTool(user.getServerId(), isLocal).executeUpdate(sql02, new Object[] {user.getId()});
        try {
            Future<Object> future = Patterns.ask(actorRef, userRegister, Constant.TIMEOUT.id());
            Object response = Await.result(future, Duration.create(Constant.TIMEOUT.id(), TimeUnit.SECONDS));
            log.info("register user " + user.getId() + " successful. update mojo=" + i01 + " update army=" + i02 + ". response:" + response);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
