package com.camelgames.robot.fsm2;

import com.camelgames.robot.fsm2.model.fsm.event.SysCommand;

public class CommandManager {

    public static SysCommand get(Class<? extends SysCommand> command) {
        SysCommand sysCommand = null;
        try {
            sysCommand = (SysCommand) Class.forName(command.getTypeName()).getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sysCommand;
    }
}
