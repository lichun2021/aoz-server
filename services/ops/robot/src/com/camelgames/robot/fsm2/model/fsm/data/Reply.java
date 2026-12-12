package com.camelgames.robot.fsm2.model.fsm.data;

import com.camelgames.robot.fsm2.model.fsm.RobotSystem;
import com.camelgames.robot.fsm2.model.fsm.event.Command;
import com.camelgames.robot.fsm2.model.fsm.event.SysCommand;

/**
 * fsm状态改变后返回的消息
 */
public class Reply<C extends SysCommand, EC extends SysCommand> {
    private final Class<C> command;
    private final String message;
    private final RobotSystem.SysState state;
    private Class<EC> extraCommand;

    public Reply(Class<C> command, String message) {
        this.command = command;
        this.message = message;
        this.state = RobotSystem.SysState.unknown;
    }

    public Reply(Class<C> command, String message, RobotSystem.SysState state) {
        this.command = command;
        this.message = message;
        this.state = state;
    }

    public Reply(Class<C> command, Class<EC> extraCommand, String message) {
        this.command = command;
        this.extraCommand = extraCommand;
        this.message = message;
        this.state = RobotSystem.SysState.unknown;
    }

    public Reply(Class<C> command, Class<EC> extraCommand, String message, RobotSystem.SysState state) {
        this.command = command;
        this.extraCommand = extraCommand;
        this.message = message;
        this.state = state;
    }

    public boolean to(Class command) {
        return this.command.equals(command);
    }

    public RobotSystem.SysState getState() {
        return state;
    }

    public Class<EC> getExtraCommand() {
        return extraCommand;
    }

    public boolean hasExtraCommand() {
        return extraCommand != null;
    }

    @Override
    public String toString() {
        return "Reply{" +
                "command=" + command.getSimpleName() +
                ", message='" + message + '\'' +
                ", sys-state='" + state.name() + '\'' +
                '}';
    }
}
