package com.camelgames.robot.fsm.message.system;

import com.camelgames.robot.util.DBTool;

public class LunchSystem implements Command {

    public void init() throws Exception {
        DBTool.initDbs();
    }
}
