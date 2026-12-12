package com.camelgames.robot.fsm2.model.fsm;

import akka.actor.Props;
import com.camelgames.robot.fsm2.model.fsm.data.system.SysData;
import com.camelgames.robot.fsm2.model.fsm.event.Response;
import com.camelgames.robot.fsm2.model.fsm.event.ResponseToSys;
import com.camelgames.robot.fsm2.model.fsm.event.SysBuildingOperation;
import com.camelgames.robot.fsm2.model.fsm.event.SysBuildingOperationSender;
import com.camelgames.robot.fsm2.model.fsm.event.SysChState;
import com.camelgames.robot.fsm2.model.fsm.event.SysCommand;
import com.camelgames.robot.fsm2.model.fsm.event.SysGetState;
import com.camelgames.robot.fsm2.model.fsm.event.SysLoadUser;
import com.camelgames.robot.fsm2.model.fsm.event.SysLunch;

import java.util.Arrays;

public class RobotSystem extends AbstractModelFSM<RobotSystem.SysState, SysData> {

    public static Props props() {
        return Props.create(RobotSystem.class, RobotSystem::new);
    }

    public enum SysState {
        unknown, idle, run_wait_command, wait_response, shutdown
    }

    public SysData data = new SysData(getContext());

    {
        dsl();
    }

    @Override
    void dsl() {
        startWith(SysState.idle, data);
        when(SysState.idle,
                matchEvent(SysLunch.class, SysData.class, (command, sysData) -> {
                    command.process(sysData, getSelf());
                    return goTo(SysState.run_wait_command).replying(command.reply("run success"));
                }));
        when(SysState.run_wait_command,
                matchEvent(SysCommand.class, SysData.class, (command, sysData) -> {
                    sysData.setState(stateName());
                    command.process(sysData, getSelf());
                    if (command instanceof SysGetState || command instanceof SysLoadUser) {
                        if (data.hasNextCommand()) {
                            // 这里先不clear，不然可能无法返回下面的指令
                            data.clearNextCommand();
                            return stay().using(sysData).replying(((SysGetState) command).reply("SysGetState with next command", SysBuildingOperationSender.class, SysState.run_wait_command));
                        }
                        return stay().using(sysData).replying(command.reply(""));
                    } else if (command instanceof SysBuildingOperation) {
                        // 这个操作后边必须有自动补充的SysBuildingOperationSender指令
                        return stay().using(sysData).replying(((SysBuildingOperation) command).reply("", SysBuildingOperationSender.class));
                    } else {
                        return goTo(SysState.wait_response).using(sysData).replying(command.reply("run_wait_command"));
                    }
                }));
        when(SysState.wait_response,
                matchEvent(Arrays.asList(SysGetState.class, ResponseToSys.class), SysData.class, (command, sysData) -> {
                    sysData.setState(stateName());
                    SysCommand sysCommand = null;
                    if (SysGetState.class.equals(command.getClass())) {
                        sysCommand = (SysGetState) command;
                        sysCommand.process(sysData, getSelf());
                        if (stateName().equals(SysState.run_wait_command) && data.hasNextCommand()) {
                            // 这里的代码似乎走不进来，挪到上面了
                            data.clearNextCommand();
                            return stay().using(sysData).replying(((ResponseToSys) command).reply("SysGetState with next command", SysBuildingOperationSender.class));
                        }
                        return stay().using(sysData).replying(sysCommand.reply("SysGetState"));
                    } else if (ResponseToSys.class.equals(command.getClass())) {
                        long userId = ((ResponseToSys) command).getUserId();
                        sysCommand = (ResponseToSys) command;
                        sysCommand.process(sysData, getSelf());
                        sysData.addResponseCount(userId, 1);
                        if (sysData.isCommandComplete()) {
                            sysData.clearCount();
                            if (((ResponseToSys) command).hasNextRequest()) {
                                data.setNextCommand(userId, SysBuildingOperationSender.class);
                                return goTo(SysState.run_wait_command).using(sysData);
                                // return goTo(SysState.run_wait_command).using(sysData).replying(((ResponseToSys) command).reply("", SysBuildingOperationSender.class));
                            }
                            return goTo(SysState.run_wait_command).using(sysData);
                        }
                        return stay().using(sysData);
                        // if (sysData.isResponseComplete(userId)) {
                        //     sysData.clearCount(userId);
                        //     if (sysData.isAllUserCommandComplete()) {
                        //         return goTo(SysState.run_wait_command).using(sysData);
                        //     }
                        // } else {
                        //     return stay().using(sysData);
                        // }
                    }
                    return stay().using(sysData).replying(sysCommand.reply("null command"));
                }));
        whenUnhandled(matchAnyEvent((reply, sysData) -> {
            System.err.println("$$$$$$$$$$$$$$$$$$$$$$ data=" + reply.toString() + ", msg=" + sysData.toString() + "--- class:" + reply.getClass().getSimpleName() + "--- msg class-" + sysData.getClass().getSimpleName());
            return stay();
        }));
        initialize();
    }

}
