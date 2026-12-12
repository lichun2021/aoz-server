package com.camelgames.robot.fsm2.model.fsm.event;

import com.camelgames.robot.fsm2.model.fsm.data.Reply;

public interface Command {

    // 执行任务
    void exec();

    String id();

}
