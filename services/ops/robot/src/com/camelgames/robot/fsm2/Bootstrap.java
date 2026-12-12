package com.camelgames.robot.fsm2;

import akka.actor.ActorRef;
import akka.actor.ActorSystem;
import akka.pattern.Patterns;
import com.camelgames.robot.configs.ConfigManager;
import com.camelgames.robot.fsm2.constant.Constant;
import com.camelgames.robot.fsm2.model.fsm.RobotSystem;
import com.camelgames.robot.fsm2.model.fsm.data.Reply;
import com.camelgames.robot.fsm2.model.fsm.event.SysBuildingOperationSender;
import com.camelgames.robot.fsm2.model.fsm.event.SysCommand;
import com.camelgames.robot.fsm2.model.fsm.event.SysGetState;
import com.camelgames.robot.fsm2.model.fsm.event.SysLoadUser;
import com.camelgames.robot.fsm2.model.fsm.event.SysLunch;
import com.camelgames.robot.fsm2.model.fsm.event.SysTestUserLoginSSO;
import com.camelgames.robot.fsm2.util.DatabaManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import scala.concurrent.Await;
import scala.concurrent.Future;
import scala.concurrent.duration.Duration;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class Bootstrap {

    public static final ActorSystem sys = ActorSystem.create("super-sys");
    public static final ActorRef robot = sys.actorOf(RobotSystem.props(), "fsm_robot");
    public static final Logger log = LoggerFactory.getLogger(sys.getClass());

    static {
        try {
            DatabaManager.init();
            ConfigManager.getInstance().init();
            log.info("init config finished ...");
        } catch (Exception e) {
            e.printStackTrace();
            sys.terminate();
        }
    }

    static {
        // JdbcDBTool sso = DatabaManager.getDBTool(DatabaManager.local_sso);
        // String sql = "select id from user_account limit 100";
        // List<Map> list = sso.getList(sql, new Object[] {});
        // System.err.println(list.toString());
    }

    public static void main(String[] args) {
        // 发送指令
        // List<Class<? extends SysCommand>> commands = Lists.newArrayList();
        List<Class<? extends SysCommand>> basicCommands = Lists.newArrayList(SysLunch.class, SysLoadUser.class, SysTestUserLoginSSO.class);
        basicCommands.forEach(Bootstrap::execute);
        // commands.add(SysTimedAttack.class);
        // commands.add(SysJoinAlliance.class);
        // commands.add(SysStartMarch.class);
        List<Class<? extends SysCommand>> commands = Lists.newArrayList();
        // commands.addAll(Lists.newArrayList(SysSwQueryInfo.class, SysSwQueryAlliRank.class, SysSwQueryUserRank.class, SysSwQueryRecord.class, SysSwQueryRecordRank.class));
        // , SysUseItem.class, SysUseItem.class, SysUseItem.class, SysUseItem.class
        // commands.addAll(Lists.newArrayList(SysSwQueryInfo.class, SysSwJoin.class, SysSwEnterWildMap.class, SysSwStartMarch.class, SysUseItem.class));// 进攻据点
        // commands.addAll(Lists.newArrayList(SysSwQueryInfo.class, SysSwJoin.class, SysSwEnterWildMap.class, SysRecallMarch.class, SysUseItem.class)); // 撤兵
        commands.forEach(Bootstrap::execute);
        // commands.addAll(Lists.newArrayList(SysSwSyncMapData.class, SysSwSyncBattleField.class));
        // commands.add(SysBuildingOperation.class);
        // commands.add(SysSyncMapThumbnail.class);
        // long stop = Time.getDateTime1("2023-12-20 19:05:00");
        // stop = Time.nowLong() + 3 * Time.Minute;
        // while (Time.nowLong() < stop) {
        //     long begin = Time.nowLong();
        //     commands.forEach(Bootstrap::execute);
        //     log.info("cost " + (Time.nowLong() - begin) + "ms");
        // }
    }

    private static void execute(Class<? extends SysCommand> command) {
        SysCommand cmd = CommandManager.get(command);
        try {
            // 注: FSM里的replying可以搭配ask使用，如果tell，replying会报错
            // cmd = new com.camelgames.robot.fsm2.model.fsm.event.SysGetState();
            Future<Object> future = Patterns.ask(robot, cmd, Constant.TIMEOUT.id());
            log.info("ask [" + cmd.getClass().getSimpleName() + "]");
            Reply reply = (Reply) Await.result(future, Duration.create(Constant.TIMEOUT.id(), TimeUnit.SECONDS));
            if (reply.hasExtraCommand()) {
                execute(reply.getExtraCommand());
                log.info("execute recursion received: " + reply.toString());
            }
            log.info("execute received: " + reply.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        waiting(cmd);
    }

    private static void waiting(SysCommand cmd) {
        // 等RobotSys指令全部执行完毕
        try {
            Thread.sleep(Time.Second);
            while (true) {
                Future<Object> future = Patterns.ask(robot, new SysGetState(), Constant.TIMEOUT.id());
                // log.info("ask [" + SysGetState.class.getSimpleName() + "]");
                Reply reply = (Reply) Await.result(future, Duration.create(Constant.TIMEOUT.id(), TimeUnit.SECONDS));
                // log.info("received: " + reply.toString());
                if (reply.getState().equals(RobotSystem.SysState.run_wait_command)) {
                    if (cmd.getClass().equals(SysBuildingOperationSender.class) && reply.hasExtraCommand()) {
                        log.info("exec extra command [" + reply.getExtraCommand().getSimpleName() + "] start");
                        execute(reply.getExtraCommand());
                        log.info("exec extra command [" + reply.getExtraCommand().getSimpleName() + "] end");
                    } else {
                        log.info("[" + cmd.getClass().getSimpleName() + "] success, exec next command...");
                        break;
                    }
                }
                log.info("waiting [" + cmd.getClass().getSimpleName() + "] response...");
                Thread.sleep(500L);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
