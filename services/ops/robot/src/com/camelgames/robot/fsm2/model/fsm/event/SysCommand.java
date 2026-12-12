package com.camelgames.robot.fsm2.model.fsm.event;

import akka.actor.ActorRef;
import cn.hutool.core.util.RandomUtil;
import com.camelgames.robot.fsm2.model.fsm.data.Reply;
import com.camelgames.robot.fsm2.model.fsm.data.system.SysData;

public abstract class SysCommand extends Controller implements Command {

    // 发完指令后等待一段时间, 主要是为了看执行效果
    public static final long WAIT = 000L;

    public void process(SysData sysData, ActorRef sysRef) {
        countUser(sysData);
        exec(sysData, sysRef);
        delay();
    }

    private void countUser(SysData sysData) {
    }

    public abstract void exec(SysData sysData, ActorRef sysRef);

    public static void delay() {
        try {
            Thread.sleep(WAIT);
            // Thread.sleep(RandomUtil.randomLong(400, 600));
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public Reply reply(String message) {
        return new Reply(this.getClass(), message);
    }
}
